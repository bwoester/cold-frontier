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

/** The game-time colony phases, backed by the planet's construction queue and ledger. */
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
    private final List<ColonyEvent> events = new ArrayList<>();
    private Map<ResourceType, Long> earned = Map.of();
    private Map<ResourceType, Long> due = Map.of();
    private UpkeepShutdownStrategy.Shortfall shortfall;
    private long drinkingWater;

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

    public void registerRecipe(String id, RecipeProcessing processing, Building contributors) {
        var recipe = new ColonyState.RecipeWork(id, processing.recipe(), processing.storageLimits(),
                contributors, processing.operationsPerHour(), null);
        if (recipes.putIfAbsent(id, recipe) != null) {
            throw new IllegalArgumentException("Recipe already registered: " + id);
        }
    }

    /** Called by the source of due resident demand during opening system input. */
    public void requestDrinkingWater(long units) {
        if (units < 0) {
            throw new IllegalArgumentException("Drinking-water demand must be nonnegative");
        }
        drinkingWater = Math.addExact(drinkingWater, units);
    }

    public ColonyState state() {
        return new ColonyState(productionCarry, upkeepCarry, facilities, List.copyOf(recipes.values()));
    }

    public boolean isOperating(long facilityId) {
        return facilities.stream().anyMatch(facility -> facility.id() == facilityId && facility.status() == OPERATING);
    }

    /** Events emitted by this loaded colony instance, in phase order. */
    public List<ColonyEvent> events() {
        return List.copyOf(events);
    }

    public void save() {
        savedState.set(state());
    }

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

    public void applyShortfall(GameTime time) {
        if (shortfall == null) {
            return;
        }
        var shortage = shortfall;
        var candidates = facilities.stream().filter(facility -> facility.status() != SHUT_DOWN)
                .map(facility -> new UpkeepShutdownStrategy.Candidate(facility, data(facility.building())))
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
                .forEach(facility -> data(facility.building()).amounts()
                        .forEach((type, rate) -> rates.merge(type, rate, Math::addExact)));
        return rates;
    }

    private ResourceAmounts data(Building building) {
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
        var event = new ColonyEvent(time, kind, subject, amounts, eligible);
        audit.set(event);
        events.add(event);
    }

    private static String subject(ColonyState.Facility facility) {
        return Long.toString(facility.id());
    }
}
