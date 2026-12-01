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
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalLong;
import java.util.Set;
import java.util.TreeMap;

import static de.bwoester.coldfrontier.planet.ColonyEvent.Kind.*;
import static de.bwoester.coldfrontier.resources.ResourceType.CREDITS;
import static de.bwoester.coldfrontier.resources.ResourceType.ENERGY;
import static de.bwoester.coldfrontier.resources.ResourceType.WATER;

/**
 * Tracks exact work and settles stock and operating changes for one planet.
 * This keeps decisions about competing demands with the colony while the
 * {@link de.bwoester.coldfrontier.GameTimeCoordinator} orders phases across
 * planets. The economy uses the existing ledger and construction queue and
 * stores fractional progress and facility status separately. Construction
 * completion records physical existence. Every operating benefit is gated on
 * activation after supply and shutdown evaluation, even if earned-work
 * substeps are reordered.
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
    private PendingCompletion pendingCompletion;
    private final TreeMap<String, ColonyState.RecipeWork> recipes = new TreeMap<>();
    private final Map<String, Long> recipeRates = new HashMap<>();
    private Map<ResourceType, Long> earned = Map.of();
    private Map<ResourceType, Long> due = Map.of();
    private UpkeepShutdownStrategy.Shortfall shortfall;
    private long drinkingWater;

    /**
     * Loads the colony's operating snapshot. Prepared buildings share a
     * completion count at game time zero. An older snapshot's signed energy
     * fraction is restored as accrued upkeep for the migrated iron mine.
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
     * @throws IllegalArgumentException if a legacy signed carry has no supported conversion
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
            upkeepCarry.putAll(state.upkeepCarry());
            state.productionCarry().forEach(this::restoreProductionCarry);
            facilities.putAll(state.facilities());
            state.recipes().forEach(recipe -> recipes.put(recipe.id(), recipe));
            recipeRates.putAll(state.recipeRates());
        } else {
            buildings.getBuildings().counters().forEach((building, count) ->
                    facilities.put(building, FacilityGroup.prepared(count)));
        }
    }

    private void restoreProductionCarry(ResourceType type, GameTime carry) {
        if (carry.signum() >= 0) {
            productionCarry.put(type, carry);
            return;
        }
        // The old live catalog charged only the iron mine's energy through production.
        // A separate accrued energy upkeep bill has no defined merge rule.
        GameTime demand = GameTime.ZERO.subtract(carry);
        if (type != ENERGY || demand.compareTo(GameTime.ONE) >= 0
                || upkeepCarry.getOrDefault(ENERGY, GameTime.ZERO).signum() != 0) {
            throw new IllegalArgumentException("Cannot migrate legacy production carry for " + type
                    + " on planet " + planetId);
        }
        upkeepCarry.put(ENERGY, demand);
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
     * Reads effective planetary storage supplied by operating facilities. Pending
     * and shut-down buildings contribute no capacity.
     *
     * @param resource the resource to look up
     * @return the finite capacity, including zero, or empty for unlimited storage
     */
    public OptionalLong storageCapacity(ResourceType resource) {
        return resource.requiresStorage() ? OptionalLong.of(limitedStorageCapacity(resource)) : OptionalLong.empty();
    }

    private long limitedStorageCapacity(ResourceType resource) {
        long capacity = 0;
        for (var entry : facilities.entrySet()) {
            long count = entry.getValue().operatingCount();
            if (count > 0) {
                long contribution = buildings.data(entry.getKey()).storageCapacity().amountOf(resource);
                capacity = Math.addExact(capacity, Math.multiplyExact(count, contribution));
            }
        }
        return capacity;
    }

    private static void requireNonnegative(long value) {
        if (value < 0) {
            throw new IllegalArgumentException("Rate must be nonnegative");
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
     * later phases can update the colony independently. A completion awaiting
     * activation is visible through {@link #pendingCompletion()}.
     *
     * @return the current operating snapshot
     */
    public ColonyState state() {
        return new ColonyState(productionCarry, upkeepCarry, facilities, List.copyOf(recipes.values()),
                recipeRates);
    }

    /**
     * Counts buildings whose operating effects are available for this type.
     * A completed building contributes only after activation, following supply
     * and shutdown evaluation.
     * @param building building type
     * @return operating buildings of the requested type
     */
    public long operatingCount(Building building) {
        return facilities.getOrDefault(building, EMPTY_GROUP).operatingCount();
    }

    /**
     * Reads the physically completed building awaiting activation or shutdown.
     *
     * @return the boundary-local completion, if any
     */
    public Optional<PendingCompletion> pendingCompletion() {
        return Optional.ofNullable(pendingCompletion);
    }

    /**
     * A completed facility with no operating benefits. The construction queue
     * has one active slot, so a colony can stage one completion per boundary.
     *
     * @param building completed building type
     * @param completedAt exact effective time of the completion
     */
    public record PendingCompletion(Building building, GameTime completedAt) {}

    /**
     * Saves settled operating status and exact work at a coordinator checkpoint.
     * Pending completions are boundary-local. Restore resumes from a completed
     * save, with no replay of a partially applied boundary.
     *
     * @throws IllegalStateException if a completion is awaiting activation or shutdown
     */
    public void save() {
        if (pendingCompletion != null) {
            throw new IllegalStateException("Cannot save a pending completion");
        }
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
     * Settles extraction, then recipe output, then construction completion.
     * Future delivery completion belongs between recipes and construction.
     * Finished output that exceeds storage is lost at this boundary. The
     * subsequent supply phase bills upkeep independently of output acceptance.
     * Construction creates a pending facility. Even if a credit were settled
     * after completion, it would still use only operating storage capacity.
     * The newly completed facility also contributes nothing to accrued upkeep.
     *
     * @param time effective game timestamp for credited work and completions
     */
    public void settleEarnedWork(GameTime time) {
        settleProduction(time);
        settleRecipeOutput(time);
        settleConstruction(time);
    }

    void settleRecipeOutput(GameTime time) {
        recipes.replaceAll((id, recipe) -> {
            if (!GameTime.ONE.equals(recipe.progress())) {
                return recipe;
            }
            var output = PlanetResourceSetMsg.fromResourceAmounts(recipe.recipe().outputs());
            settleOutput(time, RECIPE_COMPLETED, id, "Recipe output", output.amounts());
            return recipe.withProgress(null);
        });
    }

    void settleConstruction(GameTime time) {
        construction.pollCompletedBuilding().ifPresent(building -> {
            pendingCompletion = new PendingCompletion(building, time);
            buildings.addAll(new BuildingCountersMsg(Map.of(building, 1L)));
            emit(time, CONSTRUCTION_COMPLETED, building.name(), Map.of(), Map.of());
        });
    }

    private void settleProduction(GameTime time) {
        if (earned.isEmpty()) {
            return;
        }
        settleOutput(time, PRODUCTION, planetId, "Colony production", earned);
        earned = Map.of();
    }

    /** Accepts finished output using current operating capacity and records even a wholly lost credit. */
    private void settleOutput(GameTime time, ColonyEvent.Kind kind, String subject, String description,
                              Map<ResourceType, Long> produced) {
        var limits = new EnumMap<ResourceType, Long>(ResourceType.class);
        produced.keySet().forEach(type ->
                storageCapacity(type).ifPresent(capacity -> limits.put(type, capacity)));
        var before = stock();
        var after = before.credit(new ResourceAmounts(produced), limits);
        var credited = new EnumMap<ResourceType, Long>(ResourceType.class);
        var output = new EnumMap<ResourceType, ColonyEvent.Output>(ResourceType.class);
        produced.forEach((type, quantity) -> {
            long accepted = after.amountOf(type) - before.amountOf(type);
            if (accepted > 0) {
                credited.put(type, accepted);
            }
            output.put(type, new ColonyEvent.Output(quantity, accepted, quantity - accepted));
        });
        post(description, credited, TransactionMsg.TransactionType.INCOME);
        audit.set(new ColonyEvent(time, kind, subject, credited, Map.of(), Map.of(), output));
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
     * the returned selections and changes operating capacity. Each storage
     * decrease discards excess immediately, before any same-time activation can
     * increase capacity. Funded recipe work and fractional upkeep remain recorded.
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
        var completing = pendingCompletion;
        if (completing != null) {
            types.add(completing.building());
        }
        for (Building building : types) {
            var group = facilities.getOrDefault(building, EMPTY_GROUP);
            boolean pending = completing != null && building == completing.building();
            if (group.operatingCount() == 0 && !pending) {
                continue;
            }
            var demand = upkeepFor(building);
            if (demand.amounts().keySet().stream().anyMatch(shortage::deficient)) {
                eligible.put(building, new UpkeepShutdownStrategy.Candidate(building, group,
                        pending ? Optional.of(completing.completedAt()) : Optional.empty(), demand));
            }
        }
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
            if (completing != null && building == completing.building()
                    && completing.completedAt().equals(selection.completedAt())) {
                facilities.put(building, group.stopPending());
                pendingCompletion = null;
                emit(time, SHUTDOWN, building.name(), Map.of(), Map.of());
            } else {
                changeOperatingGroup(time, building, group.stop(selection.completedAt()), SHUTDOWN);
            }
        }
        shortfall = null;
    }

    /**
     * Makes surviving completions operational and starts unfunded recipes that
     * have both capacity and all required inputs. A survivor first grants its
     * operating benefits here, at its completion time. Those benefits cannot
     * change earlier settlement or the rates used for elapsed work.
     *
     * <p>The colony withdraws each recipe's full ingredients from remaining
     * stock before starting its unit at zero progress. When an unfunded recipe
     * has capacity and eligible stock is insufficient, the first failed
     * evaluation reports the shortage.
     *
     * @param time effective game timestamp for activation, starts and shortages
     */
    public void activateWork(GameTime time) {
        if (pendingCompletion != null) {
            var completion = pendingCompletion;
            var building = completion.building();
            var group = facilities.getOrDefault(building, EMPTY_GROUP);
            pendingCompletion = null;
            changeOperatingGroup(time, building, group.activate(completion.completedAt()), FACILITY_OPERATIONAL);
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

    /**
     * Applies one facility's operating transition and reconciles each affected
     * stock before another transition can increase capacity at the same time.
     */
    private void changeOperatingGroup(GameTime time, Building building, FacilityGroup next, ColonyEvent.Kind event) {
        var resources = buildings.data(building).storageCapacity().amounts().keySet();
        var previousCapacity = new EnumMap<ResourceType, Long>(ResourceType.class);
        resources.forEach(type -> previousCapacity.put(type, limitedStorageCapacity(type)));
        facilities.put(building, next);
        emit(time, event, building.name(), Map.of(), Map.of());
        if (previousCapacity.isEmpty()) {
            return;
        }

        var capacity = new EnumMap<ResourceType, Long>(ResourceType.class);
        var losses = new EnumMap<ResourceType, Long>(ResourceType.class);
        var stock = stock();
        previousCapacity.forEach((type, previous) -> {
            long current = limitedStorageCapacity(type);
            capacity.put(type, current);
            if (current < previous && stock.amountOf(type) > current) {
                losses.put(type, stock.amountOf(type) - current);
            }
        });
        post("Storage overflow", losses, TransactionMsg.TransactionType.EXPENSE);
        audit.set(new ColonyEvent(time, STORAGE_CAPACITY_CHANGED, building.name(), capacity, Map.of(), previousCapacity));
        if (!losses.isEmpty()) {
            emit(time, STORAGE_LOST, building.name(), losses, Map.of());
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
        return production.gameTimeOutputPerHour(new BuildingCountersMsg(operating));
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
