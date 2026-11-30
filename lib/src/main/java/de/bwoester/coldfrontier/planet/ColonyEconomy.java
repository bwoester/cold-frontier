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
import de.bwoester.coldfrontier.production.recipe.Recipe;
import de.bwoester.coldfrontier.progress.ProgressService;
import de.bwoester.coldfrontier.resources.ResourceAmounts;
import de.bwoester.coldfrontier.resources.ResourceType;
import de.bwoester.coldfrontier.time.GameTime;
import de.bwoester.coldfrontier.time.Progression;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Set;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

import static de.bwoester.coldfrontier.planet.ColonyEvent.Kind.*;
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
    private final RecipeStartStrategy recipeStartStrategy;
    private final EnumMap<ResourceType, GameTime> productionCarry = new EnumMap<>(ResourceType.class);
    private final EnumMap<ResourceType, GameTime> upkeepCarry = new EnumMap<>(ResourceType.class);
    private static final FacilityGroup EMPTY_GROUP = FacilityGroup.prepared(0);
    private final EnumMap<Building, FacilityGroup> facilities = new EnumMap<>(Building.class);
    private Building pendingBuilding;
    private final TreeMap<String, ColonyState.RecipeWork> recipes = new TreeMap<>();
    private final Map<String, Long> recipeRates = new HashMap<>();
    private final EnumMap<ResourceType, Long> storageLimits = new EnumMap<>(ResourceType.class);
    private Map<ResourceType, Long> earned = Map.of();
    private Map<ResourceType, Long> due = Map.of();
    private UpkeepShutdownStrategy.Shortfall shortfall;
    private long drinkingWater;

    /**
     * Loads the colony's operating snapshot. Prepared buildings share a
     * completion count at game time zero.
     *
     * @param planetId planet whose ledger holds colony stock
     * @param buildings source of facility definitions and completed building counts
     * @param construction service that measures and completes building work
     * @param production calculator for operating facilities' production rates
     * @param accounting service that posts stock transactions
     * @param savedState storage for the colony snapshot
     * @param audit destination for timestamped gameplay outcomes
     * @param shutdownStrategy policy for selecting facilities after a pooled bill fails
     * @param recipeStartStrategy policy for ordering recipes competing for stock
     */
    public ColonyEconomy(String planetId, BuildingService buildings, ProgressService construction,
                         ProductionService production, AccountingService accounting,
                         Value<ColonyState> savedState, Value<ColonyEvent> audit,
                         UpkeepShutdownStrategy shutdownStrategy, RecipeStartStrategy recipeStartStrategy) {
        this.planetId = planetId;
        this.buildings = buildings;
        this.construction = construction;
        this.production = production;
        this.accounting = accounting;
        this.savedState = savedState;
        this.audit = audit;
        this.shutdownStrategy = shutdownStrategy;
        this.recipeStartStrategy = recipeStartStrategy;
        if (savedState.isPresent()) {
            ColonyState state = savedState.get();
            productionCarry.putAll(state.productionCarry());
            upkeepCarry.putAll(state.upkeepCarry());
            facilities.putAll(state.facilities());
            state.recipes().forEach(recipe -> recipes.put(recipe.id(), recipe));
            recipeRates.putAll(state.recipeRates());
            storageLimits.putAll(state.storageLimits());
        } else {
            buildings.getBuildings().counters().forEach((building, count) ->
                    facilities.put(building, FacilityGroup.prepared(count)));
        }
    }

    /**
     * Registers a recipe and its initial rate. Eligible recipes compete for
     * stock under the configured start strategy after residents and upkeep are served.
     *
     * @param id unique colony-local recipe ID
     * @param recipe inputs and outputs for one operation
     * @param contributors facility type providing capacity, or {@code null} for a colony-wide rate
     * @param hourlyRate operations per game hour per contributor or for the whole colony
     * @throws IllegalArgumentException if the ID is already registered or the rate is negative
     */
    public void registerRecipe(String id, Recipe recipe, Building contributors, long hourlyRate) {
        requireNonnegative(hourlyRate);
        if (recipes.putIfAbsent(id, new ColonyState.RecipeWork(id, recipe, contributors, null)) != null) {
            throw new IllegalArgumentException("Recipe already registered: " + id);
        }
        recipeRates.put(id, hourlyRate);
    }

    /**
     * Changes a registered recipe's rate at the current boundary. Work already
     * earned is retained. For example, setting the rate to zero pauses the funded
     * unit and a later positive rate resumes from its saved progress.
     *
     * @param id the registered recipe
     * @param hourlyRate new operations per game hour per contributor or for the whole colony
     * @throws IllegalArgumentException if the ID is unknown or the rate is negative
     */
    public void setRecipeRate(String id, long hourlyRate) {
        requireNonnegative(hourlyRate);
        if (recipeRates.replace(id, hourlyRate) == null) {
            throw new IllegalArgumentException("Unknown recipe: " + id);
        }
    }

    /**
     * Sets a colony storage limit used when crediting recipe output. Call at a
     * gameplay boundary so output finishing there uses the limit visible in its
     * settlement phase. The limit does not withdraw existing stock.
     *
     * @param resource the constrained output resource
     * @param limit maximum whole units the colony can hold
     * @throws IllegalArgumentException if the limit is negative
     */
    public void setStorageLimit(ResourceType resource, long limit) {
        requireNonnegative(limit);
        storageLimits.put(resource, limit);
    }

    private static void requireNonnegative(long value) {
        if (value < 0) {
            throw new IllegalArgumentException("Rate or storage limit must be nonnegative");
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
        return new ColonyState(productionCarry, upkeepCarry, facilities, List.copyOf(recipes.values()),
                recipeRates, storageLimits);
    }

    /**
     * Counts buildings whose operating effects are available for this type.
     * Construction pending its first supply evaluation contributes no capacity.
     * @param building building type
     * @return operating buildings of the requested type
     */
    public long operatingCount(Building building) {
        return facilities.getOrDefault(building, EMPTY_GROUP).operatingCount();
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
            var after = before.credit(recipe.recipe().outputs(), storageLimits);
            var credited = PlanetResourceSetMsg.fromResourceAmounts(after)
                    .subtract(PlanetResourceSetMsg.fromResourceAmounts(before)).amounts();
            post("Recipe output", credited, TransactionMsg.TransactionType.INCOME);
            emit(time, RECIPE_COMPLETED, id, credited, Map.of());
            return recipe.withProgress(null);
        });
        construction.pollCompletedBuilding().ifPresent(building -> {
            buildings.addAll(new BuildingCountersMsg(Map.of(building, 1L)));
            pendingBuilding = building;
            emit(time, CONSTRUCTION_COMPLETED, building.name(), Map.of(), Map.of());
        });
    }

    private void settleProduction(GameTime time) {
        if (earned.isEmpty()) {
            return;
        }
        // Book signed production and its consumption together.
        if (transaction("Colony production", earned, TransactionMsg.TransactionType.INCOME)) {
            emit(time, PRODUCTION, "", earned, Map.of());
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
     * the returned selections and changes future operating capacity. Funded recipe
     * work and fractional upkeep remain recorded.
     *
     * @param time effective game timestamp for the selected shutdowns
     * @throws IllegalStateException if the strategy returns an ineligible building type or completion time
     */
    public void applyShortfall(GameTime time) {
        if (shortfall == null) {
            return;
        }
        var shortage = shortfall;
        var eligible = new EnumMap<Building, UpkeepShutdownStrategy.Candidate>(Building.class);
        var types = EnumSet.noneOf(Building.class);
        types.addAll(facilities.keySet());
        if (pendingBuilding != null) {
            types.add(pendingBuilding);
        }
        for (Building building : types) {
            var group = facilities.getOrDefault(building, EMPTY_GROUP);
            boolean pending = building == pendingBuilding;
            if (group.operatingCount() == 0 && !pending) {
                continue;
            }
            var demand = upkeepFor(building);
            if (demand.amounts().keySet().stream().anyMatch(shortage::deficient)) {
                eligible.put(building, new UpkeepShutdownStrategy.Candidate(building, group,
                        pending ? Optional.of(time) : Optional.empty(), demand));
            }
        }
        Building completing = pendingBuilding;
        var selected = shutdownStrategy.select(shortage, List.copyOf(eligible.values())).stream()
                .sorted(Comparator.comparing(UpkeepShutdownStrategy.Selection::building)
                        .thenComparing(UpkeepShutdownStrategy.Selection::completedAt)).toList();
        for (var selection : selected) {
            var candidate = eligible.get(selection.building());
            if (candidate == null || !candidate.includes(selection.completedAt())) {
                throw new IllegalStateException("Shutdown strategy selected an ineligible completion");
            }
        }
        for (var selection : selected) {
            var building = selection.building();
            var group = facilities.getOrDefault(building, EMPTY_GROUP);
            if (building == completing && time.equals(selection.completedAt())) {
                facilities.put(building, group.stopPending());
                pendingBuilding = null;
            } else {
                facilities.put(building, group.stop(selection.completedAt()));
            }
            emit(time, SHUTDOWN, building.name(), Map.of(), Map.of());
        }
        shortfall = null;
    }

    /**
     * Makes surviving completions operational and starts unfunded recipes that
     * have both capacity and all required inputs. The colony withdraws each
     * recipe's full ingredients from remaining stock before starting its unit
     * at zero progress. When an unfunded recipe has capacity and eligible
     * stock is insufficient, the first failed evaluation reports the shortage.
     *
     * @param time effective game timestamp for activation, starts and shortages
     */
    public void activateWork(GameTime time) {
        if (pendingBuilding != null) {
            var group = facilities.getOrDefault(pendingBuilding, EMPTY_GROUP);
            facilities.put(pendingBuilding, group.activate(time));
            emit(time, FACILITY_OPERATIONAL, pendingBuilding.name(), Map.of(), Map.of());
            pendingBuilding = null;
        }
        if (recipes.isEmpty()) {
            return;
        }
        var openingStock = stock();
        var candidates = new ArrayList<RecipeStartStrategy.Candidate>();
        var initiallyShort = new ArrayList<ColonyState.RecipeWork>();
        for (var recipe : recipes.values()) {
            long capacity = recipeCapacity(recipe);
            if (recipe.progress() != null || capacity == 0) {
                continue;
            }
            if (openingStock.withdraw(recipe.recipe().inputs()).isPresent()) {
                candidates.add(new RecipeStartStrategy.Candidate(recipe.id(), recipe.recipe(), capacity));
            } else {
                initiallyShort.add(recipe);
            }
        }
        if (!candidates.isEmpty()) {
            startRecipes(time, openingStock, List.copyOf(candidates));
        }
        if (!initiallyShort.isEmpty()) {
            var remaining = stock();
            initiallyShort.forEach(recipe -> reportRecipeShortfall(time, recipe, remaining));
        }
    }

    private void startRecipes(GameTime time, ResourceAmounts openingStock,
                              List<RecipeStartStrategy.Candidate> candidates) {
        var order = recipeStartStrategy.order(openingStock, candidates);
        var eligibleIds = candidates.stream().map(RecipeStartStrategy.Candidate::id).toList();
        if (order.size() != eligibleIds.size() || !new HashSet<>(order).equals(Set.copyOf(eligibleIds))) {
            throw new IllegalStateException("Recipe start strategy must order each eligible recipe exactly once");
        }
        for (String id : order) {
            var recipe = recipes.get(id);
            var inputs = recipe.recipe().inputs();
            var eligible = stock();
            if (eligible.withdraw(inputs).isPresent()) {
                post("Recipe inputs", inputs.amounts(), TransactionMsg.TransactionType.EXPENSE);
                emit(time, RECIPE_STARTED, id, inputs.amounts(), Map.of());
                recipes.put(id, new ColonyState.RecipeWork(id, recipe.recipe(), recipe.contributors(), GameTime.ZERO));
            } else {
                reportRecipeShortfall(time, recipe, eligible);
            }
        }
    }

    private void reportRecipeShortfall(GameTime time, ColonyState.RecipeWork recipe, ResourceAmounts stock) {
        if (recipe.shortageReported()) {
            return;
        }
        var required = recipe.recipe().inputs().amounts();
        var eligible = new EnumMap<ResourceType, Long>(ResourceType.class);
        required.keySet().forEach(type -> eligible.put(type, stock.amountOf(type)));
        emit(time, RECIPE_SHORTFALL, recipe.id(), required, eligible);
        recipes.put(recipe.id(), new ColonyState.RecipeWork(recipe.id(), recipe.recipe(), recipe.contributors(), null, true));
    }

    private Map<ResourceType, Long> productionRates() {
        var operating = new EnumMap<Building, Long>(Building.class);
        facilities.forEach((building, group) -> {
            if (group.operatingCount() > 0) {
                operating.put(building, group.operatingCount());
            }
        });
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
        facilities.forEach((building, group) -> {
            long count = group.operatingCount();
            if (count > 0) {
                upkeepFor(building).amounts().forEach((type, rate) ->
                        rates.merge(type, Math.multiplyExact(rate, count), Math::addExact));
            }
        });
        return rates;
    }

    private ResourceAmounts upkeepFor(Building building) {
        return buildings.data(building).upkeepPerHour();
    }

    /**
     * Reads the effective shared capacity of a registered recipe.
     * @param id the registered recipe ID
     * @return operations per game hour
     * @throws IllegalArgumentException if the recipe is unknown
     */
    public long recipeCapacity(String id) {
        var recipe = recipes.get(id);
        if (recipe == null) {
            throw new IllegalArgumentException("Unknown recipe: " + id);
        }
        return recipeCapacity(recipe);
    }

    private long recipeCapacity(ColonyState.RecipeWork recipe) {
        if (recipe.contributors() == null) {
            return recipeRates.get(recipe.id());
        }
        long count = operatingCount(recipe.contributors());
        return Math.multiplyExact(count, recipeRates.get(recipe.id()));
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

}
