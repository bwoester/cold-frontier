package de.bwoester.coldfrontier.economycore.simulation;

import de.bwoester.coldfrontier.economycore.catalog.ResourceCatalog;
import de.bwoester.coldfrontier.economycore.catalog.ResourceCatalog.ResourceId;
import de.bwoester.coldfrontier.economycore.catalog.ResourceCatalog.Settlement;
import de.bwoester.coldfrontier.economycore.production.Deposit;
import de.bwoester.coldfrontier.economycore.production.Extraction;
import de.bwoester.coldfrontier.economycore.production.RecipePool;
import de.bwoester.coldfrontier.economycore.quantity.Quantity;
import de.bwoester.coldfrontier.economycore.stock.Stock;
import de.bwoester.coldfrontier.economycore.stock.Storage;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.TreeMap;
import java.util.function.Consumer;

/** Stateless computation for one colony with shared storage and piecewise constant rates. */
public final class ColonySimulation {
    private final RecipeAllocation allocation;
    private final Upkeep.Selection selection;
    private final Upkeep.Recovery recovery;
    private final Consumer<OperatingAssessment.Work> observer;

    public ColonySimulation() {
        this(decision -> { throw new IllegalStateException("Upkeep shortfall requires a selection strategy"); });
    }

    public ColonySimulation(Upkeep.Selection selection) {
        this(selection, Upkeep.Recovery.EVERY_EIGHT_HOURS);
    }

    public ColonySimulation(Upkeep.Selection selection, Upkeep.Recovery recovery) {
        this(selection, recovery, work -> {});
    }

    ColonySimulation(Upkeep.Selection selection, Upkeep.Recovery recovery,
                     Consumer<OperatingAssessment.Work> observer) {
        this(selection, recovery, observer, RecipeAllocation::progressive);
    }

    ColonySimulation(Upkeep.Selection selection, Upkeep.Recovery recovery,
                     Consumer<OperatingAssessment.Work> observer, RecipeAllocation allocation) {
        this.allocation = Objects.requireNonNull(allocation);
        this.observer = observer;
        this.selection = Objects.requireNonNull(selection);
        this.recovery = Objects.requireNonNull(recovery);
    }

    /** Settles the initial funding phase, in first-appearance priority order across eligible recipe contributions. */
    public AdvanceResult open(Instant time, Stock stock, List<Extraction> groups,
                              List<RecipePool> contributions, ResourceCatalog catalog) {
        return open(time, stock, Storage.UNLIMITED, groups, contributions, catalog);
    }

    /** Settles initial eligible funding before reconciling opening stock against operational storage. */
    public AdvanceResult open(Instant time, Stock stock, Storage storage, List<Extraction> groups,
                              List<RecipePool> contributions, ResourceCatalog catalog) {
        return open(time, stock, storage, groups, contributions, catalog, Map.of());
    }

    /** Deposits are optional per resource. Their extractors supply rated capacity at density one. */
    public AdvanceResult open(Instant time, Stock stock, Storage storage, List<Extraction> groups,
                              List<RecipePool> contributions, ResourceCatalog catalog, Map<ResourceId, Deposit> deposits) {
        return open(time, stock, storage, groups, contributions, catalog, deposits, new Residents(0));
    }

    /** Opens the colony with fixed resident population and drinking-water balance for this scenario. */
    public AdvanceResult open(Instant time, Stock stock, Storage storage, List<Extraction> groups,
                              List<RecipePool> contributions, ResourceCatalog catalog, Map<ResourceId, Deposit> deposits,
                              Residents residents) {
        return openOperating(time, stock, storage, groups, contributions, catalog, deposits, residents, List.of());
    }

    /**
     * Settle an existing inventory of operating buildings against the opening budget.
     * Groups, capacity and storage arguments are independent of the buildings' contributions.
     * New construction enters through a dated Completion.
     */
    public AdvanceResult openOperating(Instant time, Stock stock, Storage storage, List<Extraction> groups,
                                       List<RecipePool> contributions, ResourceCatalog catalog, Map<ResourceId, Deposit> deposits,
                                       Residents residents, List<Upkeep.Batch> inventory) {
        var pools = RecipePool.atOpening(contributions);
        var opening = new Snapshot(time, stock, groups, Map.of(), pools, storage, deposits, residents);
        var run = new SettlementRun(opening, catalog, selection, recovery, observer, allocation);
        run.settleOpening(inventory);
        return run.result(time);
    }

    /** Advances from the settled opening by the supplied elapsed duration. */
    public AdvanceResult advance(Snapshot opening, Duration elapsed, ResourceCatalog catalog,
                                 List<? extends EffectiveInput> inputs) {
        return advance(opening, opening.settledThrough.plus(elapsed), catalog, inputs);
    }

    /**
     * Settles all effective inputs in (opening.settledThrough, target]. List order decides ties
     * within the player phase. Whole-unit credits, receipts, capacity changes and funding follow.
     * Remaining stock is reconciled against final operational storage.
     */
    public AdvanceResult advance(Snapshot opening, Instant target, ResourceCatalog catalog,
                                 List<? extends EffectiveInput> inputs) {
        if (target.isBefore(opening.settledThrough)) {
            throw new IllegalArgumentException("Target precedes the settled state");
        }
        var start = new Upkeep.Time(opening.settledThrough);
        var end = new Upkeep.Time(target);
        var boundaries = new TreeMap<Upkeep.Time, Boundary>();
        boundaries.put(end, new Boundary());
        var deliveryIds = new HashSet<String>();
        for (EffectiveInput input : List.copyOf(inputs)) {
            var time = input.exactTime();
            if (time.compareTo(start) <= 0 || time.compareTo(end) > 0) {
                throw new IllegalArgumentException("Input outside the advance window: " + time);
            }
            Boundary boundary = boundaries.computeIfAbsent(time, ignored -> new Boundary());
            boundary.hasInputs = true;
            switch (input) {
                case Completion completion -> {
                    if (boundary.completed != null) {
                        throw new IllegalArgumentException("Only one building may complete at " + time);
                    }
                    boundary.completed = completion.definition;
                }
                case Destruction destruction -> boundary.destroyed.merge(destruction.group, destruction.count, Math::addExact);
                case Purchase purchase -> {
                    validateAmount(catalog, purchase.paymentResource, purchase.totalPrice);
                    boundary.purchases.add(purchase);
                }
                case Activation activation -> boundary.activations.add(activation.group);
                case Shutdown shutdown -> boundary.shutdowns.add(shutdown.group);
                case Supply supply -> {
                    validateAmount(catalog, supply.resource, supply.amount);
                    boundary.receipts.merge(supply.resource, supply.amount, Quantity::add);
                }
                case Delivery delivery -> {
                    delivery.cargo.forEach((id, amount) -> validateAmount(catalog, id, amount));
                    if (!deliveryIds.add(delivery.id)) {
                        throw new IllegalArgumentException("Duplicate delivery in input window: " + delivery.id);
                    }
                    boundary.deliveries.add(delivery);
                }
                case StorageChange change -> {
                    catalog.settlementOf(change.resource);
                    var contributions = change.transition == StoreTransition.ACTIVATION
                            ? boundary.addedStorage : boundary.removedStorage;
                    contributions.merge(change.resource, change.capacity, Quantity::add);
                }
                case Capacity capacity -> {
                    if (boundary.capacities.putIfAbsent(capacity.recipeId, capacity.operationsPerHour) != null) {
                        throw new IllegalArgumentException("Conflicting capacities for " + capacity.recipeId);
                    }
                }
            }
        }

        var run = new SettlementRun(opening, catalog, selection, recovery, observer, allocation);
        run.requireSettledOpening();
        boundaries.forEach(run::advance);
        return run.result(target);
    }

    static final class Boundary {
        boolean hasInputs;
        Upkeep.BuildingType completed;
        final Map<Upkeep.Group, Long> destroyed = new HashMap<>();
        final List<Purchase> purchases = new ArrayList<>();
        final List<Extraction> shutdowns = new ArrayList<>();
        final List<Extraction> activations = new ArrayList<>();
        final Map<ResourceId, Quantity> receipts = new HashMap<>();
        final List<Delivery> deliveries = new ArrayList<>();
        final Map<ResourceId, Quantity> addedStorage = new HashMap<>();
        final Map<ResourceId, Quantity> removedStorage = new HashMap<>();
        final Map<String, Quantity> capacities = new HashMap<>();
    }

    public sealed interface EffectiveInput permits Purchase, Activation, Shutdown, Capacity, Supply, Delivery, StorageChange, Completion, Destruction {
        /** Public nanosecond containing this input. Use exactTime for window and tie comparisons. */
        Instant effectiveAt();

        default Upkeep.Time exactTime() {
            return new Upkeep.Time(effectiveAt());
        }
    }

    /** Physical completion supplies one completion candidate at the boundary. */
    public record Completion(Upkeep.Time exactTime, Upkeep.BuildingType definition) implements EffectiveInput {
        public Completion(Instant effectiveAt, Upkeep.BuildingType definition) {
            this(new Upkeep.Time(effectiveAt), definition);
        }

        public Instant effectiveAt() {
            return exactTime.instant();
        }

        public Completion {
            Objects.requireNonNull(exactTime);
            Objects.requireNonNull(definition);
        }
    }

    /** The caller chooses the exact pre-settlement group, including any absolute retry deadline. */
    public record Destruction(Instant effectiveAt, Upkeep.Group group, long count) implements EffectiveInput {
        public Destruction {
            Objects.requireNonNull(effectiveAt);
            Objects.requireNonNull(group);
            Upkeep.positive(count);
        }
    }

    /** Independent stock receipt credited during earned-work settlement. */
    public record Supply(Instant effectiveAt, ResourceId resource, Quantity amount) implements EffectiveInput {
        public Supply {
            Objects.requireNonNull(effectiveAt);
            Objects.requireNonNull(resource);
            if (amount.equals(Quantity.ZERO)) {
                throw new IllegalArgumentException("A supply receipt must be positive");
            }
        }
    }

    /** Already-authorized transfer to this colony. Inputs and results retain its identity and entire cargo. */
    public record Delivery(String id, Instant effectiveAt, Map<ResourceId, Quantity> cargo) implements EffectiveInput {
        public Delivery {
            Objects.requireNonNull(effectiveAt);
            cargo = Map.copyOf(cargo);
            if (id.isBlank() || cargo.isEmpty() || cargo.containsValue(Quantity.ZERO)) {
                throw new IllegalArgumentException("A delivery needs an identity and positive cargo");
            }
        }
    }

    public enum StoreTransition {
        ACTIVATION, SHUTDOWN
    }

    /** A store starts or stops contributing the specified capacity following an external eligibility decision. */
    public record StorageChange(Instant effectiveAt, ResourceId resource, Quantity capacity,
                                StoreTransition transition) implements EffectiveInput {
        public StorageChange {
            Objects.requireNonNull(effectiveAt);
            Objects.requireNonNull(resource);
            Objects.requireNonNull(capacity);
            Objects.requireNonNull(transition);
        }
    }

    /** Independent processing capacity for an existing pool, in addition to operating facility contributions. */
    public record Capacity(Instant effectiveAt, String recipeId, Quantity operationsPerHour) implements EffectiveInput {
        public Capacity {
            Objects.requireNonNull(effectiveAt);
            Objects.requireNonNull(recipeId);
            Objects.requireNonNull(operationsPerHour);
        }
    }

    /** An independently eligible extraction group starts operating at the effective instant. */
    public record Activation(Instant effectiveAt, Extraction group) implements EffectiveInput {
        public Activation {
            Objects.requireNonNull(effectiveAt);
            Objects.requireNonNull(group);
        }
    }

    /** A matching operating group stops contributing rated capacity after earned production settles. */
    public record Shutdown(Instant effectiveAt, Extraction group) implements EffectiveInput {
        public Shutdown {
            Objects.requireNonNull(effectiveAt);
            Objects.requireNonNull(group);
        }
    }

    static void validateAmount(ResourceCatalog catalog, ResourceId resource, Quantity amount) {
        if (catalog.settlementOf(resource) == Settlement.DISCRETE && !amount.isWhole()) {
            throw new IllegalArgumentException("Discrete stock and charges must be whole: " + resource.name());
        }
    }

    /** All resident people, including those without a job, and their water demand per game hour. */
    public record Residents(long population, Quantity waterPerPersonPerHour) {
        public Residents(long population) {
            this(population, Quantity.of(1, 50));
        }

        public Residents {
            if (population < 0) {
                throw new IllegalArgumentException("Resident population must be nonnegative");
            }
            Objects.requireNonNull(waterPerPersonPerHour);
        }

        public Quantity hourlyDemand() {
            return waterPerPersonPerHour.multiply(Quantity.of(population));
        }
    }

    /** Settled balances, extraction carry and funded work. Pool order is the discrete funding priority. */
    public record Snapshot(Instant settledThrough, Stock stock, List<Extraction> extraction,
                           Map<ResourceId, Quantity> remainder, List<RecipePool> pools, Storage storage,
                           Map<ResourceId, Deposit> deposits, Residents residents, Upkeep.State upkeep) {
        public Snapshot(Instant settledThrough, Stock stock, List<Extraction> extraction,
                        Map<ResourceId, Quantity> remainder, List<RecipePool> pools, Storage storage,
                        Map<ResourceId, Deposit> deposits, Residents residents) {
            this(settledThrough, stock, extraction, remainder, pools, storage, deposits, residents, Upkeep.State.EMPTY);
        }

        public Snapshot(Instant settledThrough, Stock stock, List<Extraction> extraction,
                        Map<ResourceId, Quantity> remainder, List<RecipePool> pools, Storage storage,
                        Map<ResourceId, Deposit> deposits) {
            this(settledThrough, stock, extraction, remainder, pools, storage, deposits, new Residents(0));
        }

        public Snapshot(Instant settledThrough, Stock stock, List<Extraction> extraction,
                        Map<ResourceId, Quantity> remainder, List<RecipePool> pools, Storage storage) {
            this(settledThrough, stock, extraction, remainder, pools, storage, Map.of());
        }

        public Snapshot(Instant settledThrough, Stock stock, List<Extraction> extraction,
                        Map<ResourceId, Quantity> remainder, List<RecipePool> pools) {
            this(settledThrough, stock, extraction, remainder, pools, Storage.UNLIMITED);
        }

        public Snapshot(Instant settledThrough, Stock stock, List<Extraction> extraction,
                        Map<ResourceId, Quantity> remainder) {
            this(settledThrough, stock, extraction, remainder, List.of());
        }

        public Snapshot(Instant settledThrough, Stock stock, List<Extraction> extraction) {
            this(settledThrough, stock, extraction, Map.of());
        }

        public Snapshot {
            Objects.requireNonNull(settledThrough);
            Objects.requireNonNull(stock);
            Objects.requireNonNull(storage);
            Objects.requireNonNull(residents);
            var at = new Upkeep.Time(settledThrough);
            for (var group : upkeep.groups().keySet()) {
                if (group.retryAt().isPresent() && group.retryAt().get().compareTo(at) <= 0) {
                    throw new IllegalArgumentException("Unsettled retry in checkpoint");
                }
            }
            deposits = Map.copyOf(deposits);
            pools = List.copyOf(pools);
            extraction = Extraction.coalesce(extraction);
            var fractions = new HashMap<>(Map.copyOf(remainder));
            fractions.values().removeIf(Quantity.ZERO::equals);
            if (fractions.values().stream().anyMatch(value -> value.compareTo(Quantity.of(1)) >= 0)) {
                throw new IllegalArgumentException("Extraction remainder must be less than one unit");
            }
            remainder = Map.copyOf(fractions);
        }
    }

    /** Otherwise eligible order with a whole item count and a quoted total price. */
    public record Purchase(String orderId, Instant effectiveAt, long units,
                           ResourceId paymentResource, Quantity totalPrice) implements EffectiveInput {
        public Purchase {
            Objects.requireNonNull(effectiveAt);
            Objects.requireNonNull(paymentResource);
            Objects.requireNonNull(totalPrice);
            if (orderId.isBlank() || units <= 0 || totalPrice.equals(Quantity.ZERO)) {
                throw new IllegalArgumentException("A purchase needs an order ID, positive count and positive price");
            }
        }
    }

    public enum Decision {
        ACCEPTED, INSUFFICIENT_STOCK
    }

    /** Stock visible before the charge and the quantity actually debited. */
    public record PurchaseOutcome(Purchase purchase, Quantity available, Quantity charged, Decision decision) {}

    /** Actual gross movements and whole completions per effective recipe during this call. */
    public record RecipeMovements(Map<ResourceId, Quantity> consumed, Map<ResourceId, Quantity> produced,
                                  Quantity completed) {
        public RecipeMovements {
            consumed = Map.copyOf(consumed);
            produced = Map.copyOf(produced);
            Objects.requireNonNull(completed);
        }
    }

    /** Aggregate instantaneous overflow at a dated external input, excluding losses during elapsed time. */
    public record BoundaryLoss(Upkeep.Time exactTime, Map<ResourceId, Quantity> quantities) {
        public BoundaryLoss(Instant effectiveAt, Map<ResourceId, Quantity> quantities) {
            this(new Upkeep.Time(effectiveAt), quantities);
        }

        public Instant effectiveAt() {
            return exactTime.instant();
        }

        public BoundaryLoss {
            Objects.requireNonNull(exactTime);
            quantities = Map.copyOf(quantities);
        }
    }

    /** Elapsed service and unmet demand in this call, plus the service rate effective after settlement. */
    public record DrinkingWater(Quantity served, Quantity unmet, Quantity servedPerHour) {}

    /** Hourly comparison at the instant a single producer gets a drinking-water minimum.
     * Redirected inputs are the increase in that pool's gross withdrawals. */
    public record WaterProtection(String producer, Quantity ordinaryService, Quantity shortfall,
                                  Quantity actualService, Map<ResourceId, Quantity> redirectedInputs,
                                  Map<String, Quantity> ordinaryWork, Map<String, Quantity> actualWork) {
        public WaterProtection {
            redirectedInputs = Map.copyOf(redirectedInputs);
            ordinaryWork = Map.copyOf(ordinaryWork);
            actualWork = Map.copyOf(actualWork);
        }
    }

    /** Empty protection marks release. Observing an unchanged allocation emits no decision. */
    public record ProtectionChange(Upkeep.Time time, Optional<WaterProtection> protection) {}

    /** Only pools with movements or completions appear in recipes. */
    public record AdvanceResult(Snapshot state, Map<ResourceId, Quantity> grossExtraction,
                                List<PurchaseOutcome> purchases, Map<String, RecipeMovements> recipes,
                                Map<ResourceId, Quantity> grossSupply, List<Delivery> deliveries,
                                Map<ResourceId, Quantity> storageLoss,
                                List<BoundaryLoss> inputBoundaryLosses, Map<ResourceId, Quantity> depositDebits,
                                DrinkingWater drinkingWater, Upkeep.Movements upkeep,
                                List<ProtectionChange> protectionChanges) {
        public AdvanceResult {
            Objects.requireNonNull(state);
            grossExtraction = Map.copyOf(grossExtraction);
            purchases = List.copyOf(purchases);
            recipes = Map.copyOf(recipes);
            grossSupply = Map.copyOf(grossSupply);
            deliveries = List.copyOf(deliveries);
            storageLoss = Map.copyOf(storageLoss);
            inputBoundaryLosses = List.copyOf(inputBoundaryLosses);
            depositDebits = Map.copyOf(depositDebits);
            protectionChanges = List.copyOf(protectionChanges);
            Objects.requireNonNull(drinkingWater);
            Objects.requireNonNull(upkeep);
        }
    }
}
