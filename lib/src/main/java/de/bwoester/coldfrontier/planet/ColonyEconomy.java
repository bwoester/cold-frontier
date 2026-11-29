package de.bwoester.coldfrontier.planet;

import de.bwoester.coldfrontier.accounting.AccountingService;
import de.bwoester.coldfrontier.accounting.PlanetResourceSetMsg;
import de.bwoester.coldfrontier.accounting.ResourceSetMsg;
import de.bwoester.coldfrontier.accounting.TransactionMsg;
import de.bwoester.coldfrontier.buildings.Building;
import de.bwoester.coldfrontier.buildings.BuildingCountersMsg;
import de.bwoester.coldfrontier.buildings.BuildingService;
import de.bwoester.coldfrontier.data.Value;
import de.bwoester.coldfrontier.production.ProductionService;
import de.bwoester.coldfrontier.production.recipe.RecipeProcessing;
import de.bwoester.coldfrontier.progress.ProgressService;
import de.bwoester.coldfrontier.resources.ResourceAmounts;
import de.bwoester.coldfrontier.resources.ResourceType;
import de.bwoester.coldfrontier.time.GameTime;
import de.bwoester.coldfrontier.time.Progression;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

import static de.bwoester.coldfrontier.planet.ColonyEvent.Kind.*;
import static de.bwoester.coldfrontier.planet.ColonyState.Status.*;
import static de.bwoester.coldfrontier.resources.ResourceType.CREDITS;
import static de.bwoester.coldfrontier.resources.ResourceType.WATER;

/**
 * Tracks exact work and settles stock and operating changes for one planet.
 * This keeps decisions about competing demands with the colony while the
 * {@link de.bwoester.coldfrontier.GameTimeCoordinator} orders phases across
 * planets. The economy uses the existing ledger and construction queue and
 * stores fractional progress and facility status separately.
 *
 * <p>On a boundary, {@link #advanceWork} measures the preceding interval with
 * its original rates. The settlement methods then credit earnings and complete
 * construction, supply residents and upkeep, apply shutdowns and start eligible
 * work. For example, a facility completed at a shortage boundary can be
 * selected to shut down even though it contributed nothing to that bill.
 */
public final class ColonyEconomy {
    private final String planetId;
    private final BuildingService buildings;
    private final ProgressService construction;
    private final ProductionService production;
    private final AccountingService accounting;
    private final Value<ColonyState> savedState;
    private final Value<ColonyEvent> audit;
    private final UpkeepShutdownStrategy shutdownStrategy;
    private final EnumMap<ResourceType, GameTime> productionCarry = new EnumMap<>(ResourceType.class);
    private final EnumMap<ResourceType, GameTime> upkeepCarry = new EnumMap<>(ResourceType.class);
    private final List<ColonyState.Facility> facilities = new ArrayList<>();
    private final TreeMap<String, ColonyState.RecipeWork> recipes = new TreeMap<>();
    private Map<ResourceType, Long> earned = Map.of();
    private Map<ResourceType, Long> due = Map.of();
    private UpkeepShutdownStrategy.Shortfall shortfall;
    private long drinkingWater;

    /**
     * Loads the colony's operating snapshot. For an older save, restores the
     * production carry from its hourly numerator and assigns stable IDs to
     * completed buildings in building-type order.
     *
     * @param planetId planet whose ledger holds colony stock
     * @param buildings source of facility definitions and completed building counts
     * @param construction service that measures and completes building work
     * @param production calculator for operating facilities' production rates
     * @param accounting service that posts stock transactions
     * @param legacyRemainder signed production numerators used if no operating snapshot exists
     * @param savedState storage for the colony snapshot
     * @param audit destination for timestamped gameplay outcomes
     * @param shutdownStrategy policy for selecting facilities after a pooled bill fails
     */
    public ColonyEconomy(String planetId, BuildingService buildings, ProgressService construction,
                         ProductionService production, AccountingService accounting, ResourceSetMsg legacyRemainder,
                         Value<ColonyState> savedState, Value<ColonyEvent> audit,
                         UpkeepShutdownStrategy shutdownStrategy) {
        this.planetId = planetId;
        this.buildings = buildings;
        this.construction = construction;
        this.production = production;
        this.accounting = accounting;
        this.savedState = savedState;
        this.audit = audit;
        this.shutdownStrategy = shutdownStrategy;
        if (savedState.isPresent()) {
            ColonyState state = savedState.get();
            productionCarry.putAll(state.productionCarry());
            upkeepCarry.putAll(state.upkeepCarry());
            facilities.addAll(state.facilities());
            state.recipes().forEach(recipe -> recipes.put(recipe.id(), recipe));
        } else {
            legacyRemainder.planetResources().amounts().forEach(this::loadLegacyCarry);
            loadLegacyCarry(CREDITS, legacyRemainder.credits());
            new TreeMap<>(buildings.getBuildings().counters()).forEach((building, count) -> {
                for (long i = 0; i < count; i++) {
                    addFacility(building, OPERATING);
                }
            });
        }
    }

    private void loadLegacyCarry(ResourceType type, long numerator) {
        if (numerator != 0) {
            productionCarry.put(type, GameTime.of(numerator).divide(GameTime.HOUR));
        }
    }

    /**
     * Registers one shared operation for a recipe. The colony starts the first
     * unit when the recipe has capacity and can prepay its inputs. Use a stable
     * ID because competing recipe starts are evaluated in ID order.
     *
     * @param id unique recipe ID within the colony
     * @param processing recipe definition, hourly capacity and output storage limits
     * @param contributors facility type whose operating instances each contribute
     *         the configured rate, or {@code null} to use that rate for the colony
     * @throws IllegalArgumentException if the recipe ID is already registered
     */
    public void registerRecipe(String id, RecipeProcessing processing, Building contributors) {
        var recipe = new ColonyState.RecipeWork(id, processing.recipe(), processing.storageLimits(),
                contributors, processing.operationsPerHour(), null);
        if (recipes.putIfAbsent(id, recipe) != null) {
            throw new IllegalArgumentException("Recipe already registered: " + id);
        }
    }

    /**
     * Adds resident demand during opening system input. It accumulates requests
     * until supply settlement so residents can drink water produced at that same
     * instant before upkeep or recipes can use it.
     *
     * @param units whole water units requested at the current boundary
     * @throws IllegalArgumentException if units is negative
     */
    public void requestDrinkingWater(long units) {
        if (units < 0) {
            throw new IllegalArgumentException("Drinking-water demand must be nonnegative");
        }
        drinkingWater = Math.addExact(drinkingWater, units);
    }

    /**
     * Builds a snapshot of exact carry, facility status and funded recipe work
     * for persistence and inspection. The snapshot copies the collections so
     * later phases can update the colony independently.
     *
     * @return the current operating snapshot
     */
    public ColonyState state() {
        return new ColonyState(productionCarry, upkeepCarry, facilities, List.copyOf(recipes.values()));
    }

    /**
     * Checks whether a facility's operating effects are available. A completed
     * facility only becomes operational during activation after its first
     * supply evaluation.
     *
     * @param facilityId stable colony-local facility ID
     * @return whether the facility exists and is operating
     */
    public boolean isOperating(long facilityId) {
        return facilities.stream().anyMatch(facility -> facility.id() == facilityId && facility.status() == OPERATING);
    }

    /**
     * Stores the current snapshot so the next threshold can be reconstructed
     * from saved work and operating status. The coordinator calls this after
     * settlement or when stopping between events.
     */
    public void save() {
        savedState.set(state());
    }

    /**
     * Finds the nearest construction, production, upkeep or funded recipe
     * threshold at current rates. This gives the coordinator a boundary at
     * which it can settle the changes before integrating another interval.
     *
     * @return elapsed game nanoseconds to the next threshold, or empty if none is due at current rates
     */
    public Optional<GameTime> nextChange() {
        List<GameTime> changes = new ArrayList<>();
        construction.nextCompletion().ifPresent(changes::add);
        productionRates().forEach((type, rate) -> series(productionCarry, type, rate).nextWhole()
                .ifPresent(changes::add));
        upkeepRates().forEach((type, rate) -> series(upkeepCarry, type, rate).nextWhole()
                .ifPresent(changes::add));
        recipes.values().stream().filter(recipe -> recipe.progress() != null)
                .forEach(recipe -> recipeProgress(recipe).nextWhole().ifPresent(changes::add));
        return changes.stream().min(GameTime::compareTo);
    }

    /**
     * Accrues work using the rates in effect over the elapsed interval. The
     * coordinator limits the interval to the next threshold or an earlier
     * checkpoint. Whole outputs and bills are staged for settlement, so
     * player actions at the boundary still see the opening stock.
     *
     * @param elapsed game nanoseconds since the previous clock position
     */
    public void advanceWork(GameTime elapsed) {
        if (elapsed.signum() == 0) {
            return;
        }
        earned = advanceResources(productionRates(), productionCarry, elapsed);
        due = advanceResources(upkeepRates(), upkeepCarry, elapsed);
        construction.advanceConstruction(elapsed);
        recipes.replaceAll((id, recipe) -> {
            if (recipe.progress() == null) {
                return recipe;
            }
            var result = recipeProgress(recipe).advance(elapsed);
            return recipe.withProgress(result.whole() == 0 ? result.carry() : GameTime.ONE);
        });
    }

    /**
     * Credits whole production and completed prepaid recipes to the shared
     * stock, then records completed construction as pending supply. This
     * makes earned output available for same-time demands without adding a
     * new facility's upkeep to the bill already accrued.
     *
     * @param time effective game timestamp for credited work and completions
     */
    public void settleEarnedWork(GameTime time) {
        settleProduction(time);
        recipes.replaceAll((id, recipe) -> {
            if (!GameTime.ONE.equals(recipe.progress())) {
                return recipe;
            }
            var before = stock();
            var after = before.credit(recipe.recipe().outputs(), recipe.storageLimits());
            var credited = PlanetResourceSetMsg.fromResourceAmounts(after)
                    .subtract(PlanetResourceSetMsg.fromResourceAmounts(before)).amounts();
            post("Recipe output", credited, TransactionMsg.TransactionType.INCOME);
            emit(time, RECIPE_COMPLETED, id, credited, Map.of());
            return recipe.withProgress(null);
        });
        construction.pollCompletedBuilding().ifPresent(building -> {
            buildings.addAll(new BuildingCountersMsg(Map.of(building, 1L)));
            var facility = addFacility(building, PENDING_SUPPLY);
            emit(time, CONSTRUCTION_COMPLETED, subject(facility), Map.of(), Map.of());
        });
    }

    private void settleProduction(GameTime time) {
        if (earned.isEmpty()) {
            return;
        }
        var committed = earned;
        if (!transaction("Colony production", committed, TransactionMsg.TransactionType.INCOME)) {
            // A legacy negative net rate must not prevent other earned output being credited.
            var income = new EnumMap<ResourceType, Long>(ResourceType.class);
            committed.forEach((type, amount) -> {
                if (amount > 0) {
                    income.put(type, amount);
                }
            });
            post("Colony production", income, TransactionMsg.TransactionType.INCOME);
            committed = income;
        }
        if (!committed.isEmpty()) {
            emit(time, PRODUCTION, "", committed, Map.of());
        }
        earned = Map.of();
    }

    /**
     * Serves resident drinking water first, then attempts one transaction for
     * the whole pooled upkeep bill. If any resource is missing, no part of the
     * bill is withdrawn. For example, a due bill of one energy and one fuel
     * leaves the fuel untouched if energy is unavailable. The recorded
     * shortfall provides the full due and eligible amounts for the shutdown
     * phase. Missed whole amounts expire and the fractional carry remains.
     *
     * @param time effective game timestamp for supply and upkeep outcomes
     */
    public void settleSupply(GameTime time) {
        if (drinkingWater > 0) {
            long available = stock().amountOf(WATER);
            long supplied = Math.min(available, drinkingWater);
            post("Drinking water", Map.of(WATER, supplied), TransactionMsg.TransactionType.EXPENSE);
            emit(time, DRINKING_WATER, "", Map.of(WATER, drinkingWater), Map.of(WATER, available));
            drinkingWater = 0;
        }
        if (!due.isEmpty()) {
            ResourceAmounts stock = stock();
            var eligible = new EnumMap<ResourceType, Long>(ResourceType.class);
            due.keySet().forEach(type -> eligible.put(type, stock.amountOf(type)));
            if (stock.withdraw(new ResourceAmounts(due)).isPresent()) {
                post("Colony upkeep", due, TransactionMsg.TransactionType.EXPENSE);
                emit(time, UPKEEP_PAID, "", due, eligible);
            } else {
                shortfall = new UpkeepShutdownStrategy.Shortfall(new ResourceAmounts(due), Map.copyOf(eligible));
                emit(time, UPKEEP_SHORTFALL, "", due, eligible);
            }
            due = Map.of();
        }
    }

    /**
     * Applies the strategy's selections after an unpaid bill. The colony filters
     * candidates to facilities that contribute to a deficient resource, validates
     * the returned IDs and changes future operating capacity. Funded recipe
     * work and fractional upkeep remain recorded.
     *
     * @param time effective game timestamp for the selected shutdowns
     * @throws IllegalStateException if the strategy returns an ineligible facility ID
     */
    public void applyShortfall(GameTime time) {
        if (shortfall == null) {
            return;
        }
        var shortage = shortfall;
        var candidates = facilities.stream().filter(facility -> facility.status() != SHUT_DOWN)
                .map(facility -> new UpkeepShutdownStrategy.Candidate(facility, upkeepFor(facility.building())))
                .filter(candidate -> candidate.hourlyUpkeep().amounts().keySet().stream().anyMatch(type ->
                        shortage.due().amountOf(type) > shortage.eligibleStock().getOrDefault(type, 0L)))
                .toList();
        var selected = shutdownStrategy.select(shortage, candidates);
        if (!candidates.stream().map(candidate -> candidate.facility().id()).toList().containsAll(selected)) {
            throw new IllegalStateException("Shutdown strategy selected an ineligible facility");
        }
        facilities.replaceAll(facility -> {
            if (!selected.contains(facility.id())) {
                return facility;
            }
            emit(time, SHUTDOWN, subject(facility), Map.of(), Map.of());
            return facility.withStatus(SHUT_DOWN);
        });
        shortfall = null;
    }

    /**
     * Makes surviving completions operational and starts unfunded recipes that
     * have both capacity and all required inputs. The colony withdraws each
     * recipe's full ingredients from remaining stock before starting its unit
     * at zero progress.
     *
     * @param time effective game timestamp for activation and recipe starts
     */
    public void activateWork(GameTime time) {
        facilities.replaceAll(facility -> {
            if (facility.status() != PENDING_SUPPLY) {
                return facility;
            }
            emit(time, FACILITY_OPERATIONAL, subject(facility), Map.of(), Map.of());
            return facility.withStatus(OPERATING);
        });
        recipes.replaceAll((id, recipe) -> {
            if (recipe.progress() != null || recipeCapacity(recipe) == 0) {
                return recipe;
            }
            var inputs = recipe.recipe().inputs();
            if (stock().withdraw(inputs).isEmpty()) {
                return recipe;
            }
            post("Recipe inputs", inputs.amounts(), TransactionMsg.TransactionType.EXPENSE);
            emit(time, RECIPE_STARTED, id, inputs.amounts(), Map.of());
            return recipe.withProgress(GameTime.ZERO);
        });
    }

    private ColonyState.Facility addFacility(Building building, ColonyState.Status status) {
        var facility = new ColonyState.Facility((long) facilities.size() + 1, building, status);
        facilities.add(facility);
        return facility;
    }

    private Map<ResourceType, Long> productionRates() {
        var operating = new EnumMap<Building, Long>(Building.class);
        facilities.stream().filter(facility -> facility.status() == OPERATING)
                .forEach(facility -> operating.merge(facility.building(), 1L, Math::addExact));
        var rates = production.calculateProductionPerHour(new BuildingCountersMsg(operating));
        var result = new EnumMap<ResourceType, Long>(ResourceType.class);
        result.putAll(rates.planetResources().amounts());
        if (rates.credits() != 0) {
            result.put(CREDITS, rates.credits());
        }
        return result;
    }

    private Map<ResourceType, Long> upkeepRates() {
        var rates = new EnumMap<ResourceType, Long>(ResourceType.class);
        facilities.stream().filter(facility -> facility.status() == OPERATING)
                .forEach(facility -> upkeepFor(facility.building()).amounts()
                        .forEach((type, rate) -> rates.merge(type, rate, Math::addExact)));
        return rates;
    }

    private ResourceAmounts upkeepFor(Building building) {
        return buildings.data(building).upkeepPerHour();
    }

    private long recipeCapacity(ColonyState.RecipeWork recipe) {
        if (recipe.contributors() == null) {
            return recipe.hourlyRate();
        }
        long count = facilities.stream().filter(facility -> facility.building() == recipe.contributors()
                && facility.status() == OPERATING).count();
        return Math.multiplyExact(count, recipe.hourlyRate());
    }

    private Progression recipeProgress(ColonyState.RecipeWork recipe) {
        return Progression.hourly(recipe.progress(), recipeCapacity(recipe));
    }

    private static Progression series(Map<ResourceType, GameTime> carry, ResourceType type, long rate) {
        return Progression.hourly(carry.getOrDefault(type, GameTime.ZERO), rate);
    }

    private static Map<ResourceType, Long> advanceResources(Map<ResourceType, Long> rates,
                                                            Map<ResourceType, GameTime> carry, GameTime elapsed) {
        var whole = new EnumMap<ResourceType, Long>(ResourceType.class);
        rates.forEach((type, rate) -> {
            var delta = series(carry, type, rate).advance(elapsed);
            if (delta.whole() != 0) {
                whole.put(type, delta.whole());
            }
            if (delta.carry().signum() == 0) {
                carry.remove(type);
            } else {
                carry.put(type, delta.carry());
            }
        });
        return whole;
    }

    private ResourceAmounts stock() {
        return accounting.getPlanetBalance(planetId).toResourceAmounts();
    }

    private void post(String description, Map<ResourceType, Long> amounts, TransactionMsg.TransactionType type) {
        if (!transaction(description, amounts, type)) {
            throw new IllegalStateException("Could not post " + description);
        }
    }

    private boolean transaction(String description, Map<ResourceType, Long> amounts, TransactionMsg.TransactionType type) {
        if (amounts.values().stream().allMatch(amount -> amount == 0)) {
            return true;
        }
        var planetary = new EnumMap<ResourceType, Long>(ResourceType.class);
        planetary.putAll(amounts);
        planetary.remove(CREDITS);
        var resources = new ResourceSetMsg(new PlanetResourceSetMsg(planetary), amounts.getOrDefault(CREDITS, 0L));
        return accounting.executeTransaction(planetId, new TransactionMsg(description, type, resources));
    }

    private void emit(GameTime time, ColonyEvent.Kind kind, String subject,
                      Map<ResourceType, Long> amounts, Map<ResourceType, Long> eligible) {
        audit.set(new ColonyEvent(time, kind, subject, amounts, eligible));
    }

    private static String subject(ColonyState.Facility facility) {
        return Long.toString(facility.id());
    }
}
