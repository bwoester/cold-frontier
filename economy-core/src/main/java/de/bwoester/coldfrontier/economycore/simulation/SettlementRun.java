package de.bwoester.coldfrontier.economycore.simulation;

import de.bwoester.coldfrontier.economycore.catalog.ResourceCatalog;
import de.bwoester.coldfrontier.economycore.catalog.ResourceCatalog.ResourceId;
import de.bwoester.coldfrontier.economycore.catalog.ResourceCatalog.Settlement;
import de.bwoester.coldfrontier.economycore.production.Deposit;
import de.bwoester.coldfrontier.economycore.production.Extraction;
import de.bwoester.coldfrontier.economycore.production.RecipePool;
import de.bwoester.coldfrontier.economycore.production.RecipeWork;
import de.bwoester.coldfrontier.economycore.quantity.Quantity;
import de.bwoester.coldfrontier.economycore.simulation.ColonySimulation.*;
import de.bwoester.coldfrontier.economycore.stock.Stock;
import de.bwoester.coldfrontier.economycore.stock.Storage;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.function.Consumer;

import static de.bwoester.coldfrontier.economycore.catalog.ResourceCatalog.WATER;
import static de.bwoester.coldfrontier.economycore.quantity.Quantity.ZERO;

/** Working state private to one stateless call. All internal intervals are exact rational hours. */
final class SettlementRun {
    private final ResourceCatalog catalog;
    private final Residents residents;
    private final Quantity waterDemand;
    private final List<ProtectionChange> protectionChanges = new ArrayList<>();
    private Quantity waterServed = ZERO;
    private Quantity waterUnmet = ZERO;
    private Stock stock;
    private Storage storage;
    private Map<ResourceId, Deposit> deposits;
    private final Map<ResourceId, Quantity> depositDebits = new HashMap<>();
    private List<Extraction> groups;
    private Map<ResourceId, Quantity> rates;
    private Map<ResourceId, Quantity> remainder;
    private final Map<String, Pool> pools = new LinkedHashMap<>();
    private final Map<ResourceId, Quantity> grossExtraction = new HashMap<>();
    private final Map<ResourceId, Quantity> grossSupply = new HashMap<>();
    private final List<Delivery> deliveries = new ArrayList<>();
    private final Map<ResourceId, Quantity> storageLoss = new HashMap<>();
    private final List<BoundaryLoss> inputBoundaryLosses = new ArrayList<>();
    private final List<PurchaseOutcome> purchases = new ArrayList<>();

    private final Map<String, Upkeep.Facility> facilities = new HashMap<>();
    private Set<String> operating;
    private final Map<ResourceId, Quantity> coverage = new HashMap<>();
    private final Map<String, Quantity> retries = new HashMap<>();
    private final Map<ResourceId, Quantity> continuousPaid = new HashMap<>();
    private final Map<ResourceId, Quantity> prepaid = new HashMap<>();
    private final List<Upkeep.Transition> transitions = new ArrayList<>();
    private final Map<String, RecipeWork> recipes = new HashMap<>();
    private final RecipeAllocation allocation;
    private final Upkeep.Selection selection;
    private final Upkeep.Recovery recovery;
    private final Consumer<OperatingAssessment.Work> observer;
    private Upkeep.Time time;
    private Storage baseStorage;
    private List<Extraction> baseGroups;
    private OperatingAssessment.Plan plan;

    SettlementRun(Snapshot opening, ResourceCatalog catalog, Upkeep.Selection selection, Upkeep.Recovery recovery,
                  Consumer<OperatingAssessment.Work> observer, RecipeAllocation allocation) {
        this.allocation = allocation;
        this.observer = observer;
        this.selection = selection;
        this.recovery = recovery;
        time = new Upkeep.Time(opening.settledThrough(), ZERO);
        var upkeep = opening.upkeep();
        facilities.putAll(upkeep.facilities());
        operating = upkeep.operating();
        coverage.putAll(upkeep.paidCoverage());
        retries.putAll(upkeep.retryInHours());
        this.catalog = catalog;
        stock = opening.stock();
        storage = opening.storage();
        deposits = opening.deposits();
        residents = opening.residents();
        waterDemand = residents.hourlyDemand();
        if (!waterDemand.equals(ZERO)) {
            if (catalog.settlementOf(WATER) != Settlement.CONTINUOUS) {
                throw new IllegalArgumentException("Resident drinking water requires continuous settlement");
            }
            if (deposits.containsKey(WATER)) {
                throw new IllegalArgumentException("Resident drinking water requires constant supply within each span");
            }
        }
        deposits.forEach((id, deposit) -> {
            catalog.settlementOf(id);
            if (id.equals(ResourceCatalog.ICE) && deposit.parameters().floorReserve().equals(ZERO)) {
                throw new IllegalArgumentException("Ice requires a positive deposit floor");
            }
        });
        stock.balances().forEach((id, amount) -> ColonySimulation.validateAmount(catalog, id, amount));
        groups = opening.extraction();
        rates = Extraction.poolRates(catalog, groups);
        remainder = opening.remainder();
        for (ResourceId id : remainder.keySet()) {
            if (catalog.settlementOf(id) != Settlement.DISCRETE) {
                throw new IllegalArgumentException("Continuous extraction cannot retain a remainder");
            }
        }
        var consumers = new HashSet<ResourceId>();
        var products = new HashSet<ResourceId>();
        for (var state : opening.pools()) {
            var pool = new Pool(state, catalog);
            recipes.put(state.recipe().id(), pool.work);
            if (pools.putIfAbsent(state.recipe().id(), pool) != null) {
                throw new IllegalArgumentException("Expected one pooled capacity per effective recipe");
            }
            consumers.addAll(pool.work.continuousInputs());
            products.addAll(pool.work.continuousProducts());
        }
        if (!Collections.disjoint(consumers, deposits.keySet())) {
            throw new IllegalArgumentException("Continuous recipe inputs require constant independent supply");
        }
        if (!Collections.disjoint(consumers, products)) {
            throw new IllegalArgumentException("Continuous recipe inputs require independent supply");
        }
        baseStorage = storage;
        baseGroups = groups;
        for (var facility : facilities.values()) validateFacility(facility);
        var managedGroups = new ArrayList<Extraction>();
        var managedStorage = new HashMap<ResourceId, Quantity>();
        for (String id : operating) {
            var facility = facilities.get(id);
            managedGroups.addAll(facility.extraction());
            accumulate(managedStorage, facility.storage());
            facility.recipeCapacity().forEach((recipe, q) -> {
                Pool pool = pools.get(recipe);
                pool.baseCapacity = pool.baseCapacity.subtract(q);
            });
        }
        baseGroups = Extraction.operatingAfterChanges(baseGroups, managedGroups, List.of());
        baseStorage = baseStorage.change(managedStorage, Map.of());
        for (var id : coverage.keySet()) {
            if (catalog.settlementOf(id) != Settlement.DISCRETE) throw new IllegalArgumentException("Invalid coverage pool");
        }
    }

    private void validateFacility(Upkeep.Facility facility) {
        for (var id : facility.hourlyUpkeep().keySet()) {
            if (catalog.settlementOf(id) == Settlement.CONTINUOUS && deposits.containsKey(id)) {
                throw new IllegalArgumentException("Continuous upkeep needs constant supply within each span");
            }
        }
        if (!pools.keySet().containsAll(facility.recipeCapacity().keySet())) {
            throw new IllegalArgumentException("Facility contributes to an undeclared recipe");
        }
        Extraction.poolRates(catalog, facility.extraction());
        for (var id : facility.storage().keySet()) {
            catalog.settlementOf(id);
            if (!baseStorage.finite().containsKey(id)) throw new IllegalArgumentException("Store needs a limited resource");
        }
    }

    void requireSettledOpening() {
        if (!storage.excess(stock, catalog).isEmpty()) {
            throw new IllegalArgumentException("Settled opening stock exceeds storage capacity");
        }
        for (Pool pool : pools.values()) {
            if (pool.progress.isEmpty() && !pool.capacity.equals(ZERO) && stock.covers(pool.work.bill())) {
                throw new IllegalArgumentException("Unsettled recipe funding at opening; initialize with open()");
            }
        }
        plan = assessment(candidates(null), null).assess(new Upkeep.Proposal(operating, List.of()), observer).orElseThrow(() ->
                new IllegalArgumentException("Unsupported operating set in checkpoint"));
        if (!plan.renewals().isEmpty()) throw new IllegalArgumentException("Unsettled upkeep at opening");
    }

    void settleOpening(List<Upkeep.Facility> openingInventory) {
        for (var facility : openingInventory) register(facility);
        operating = Set.copyOf(facilities.keySet());
        settle(null);
        reconcile();
    }

    private Map<ResourceId, Quantity> reconcile() {
        var excess = storage.excess(stock, catalog);
        if (!excess.isEmpty()) {
            stock = stock.charge(excess).orElseThrow();
            accumulate(storageLoss, excess);
        }
        return excess;
    }

    private Map<String, Upkeep.Candidate> candidates(Upkeep.Facility completed) {
        var result = new TreeMap<String, Upkeep.Candidate>();
        for (String id : operating) result.put(id, new Upkeep.Candidate(facilities.get(id), Upkeep.Eligibility.OPERATING));
        retries.forEach((id, delay) -> {
            if (delay.equals(ZERO)) result.put(id, new Upkeep.Candidate(facilities.get(id), Upkeep.Eligibility.RECOVERY_DUE));
        });
        if (completed != null) {
            register(completed);
            result.put(completed.id(), new Upkeep.Candidate(completed, Upkeep.Eligibility.COMPLETED));
        }
        return Collections.unmodifiableSortedMap(result);
    }

    private void register(Upkeep.Facility facility) {
        validateFacility(facility);
        if (facilities.putIfAbsent(facility.id(), facility) != null) {
            throw new IllegalArgumentException("Duplicate facility " + facility.id());
        }
    }

    private OperatingAssessment assessment(Map<String, Upkeep.Candidate> candidates, Upkeep.Facility completed) {
        var independent = pools.values().stream().map(p ->
                new RecipePool(p.opening.recipe(), p.baseCapacity, p.progress)).toList();
        return new OperatingAssessment(catalog, candidates, completed, stock, Map.copyOf(coverage), waterDemand,
                baseGroups, baseStorage, independent, Map.copyOf(recipes), allocation);
    }

    private void settle(Upkeep.Facility completed) {
        var candidates = candidates(completed);
        var assessment = assessment(candidates, completed);
        var due = candidates.entrySet().stream()
                .filter(entry -> entry.getValue().eligibility() == Upkeep.Eligibility.RECOVERY_DUE)
                .map(Map.Entry::getKey).toList(); // candidates are in stable ID order
        var selected = new Upkeep.Proposal(candidates.keySet(), due);
        var proposal = assessment.assess(selected, observer);
        if (proposal.isEmpty()) {
            var decision = new Upkeep.Decision(time, candidates, stock, assessment.coverage(), waterDemand,
                    catalog, baseGroups, baseStorage, assessment.basePools(), trial -> assessment.trial(trial, observer));
            selected = selection.select(decision);
            proposal = assessment.assess(selected, observer);
        }
        var previous = plan == null ? Optional.<WaterProtection>empty() : plan.flows().protection();
        plan = proposal.orElseThrow(() -> new IllegalArgumentException("Infeasible upkeep selection"));
        var current = plan.flows().protection();
        // Compare effective work, not a counterfactual that can change as a slack store fills.
        if (!previous.map(WaterProtection::actualWork).equals(current.map(WaterProtection::actualWork))) {
            protectionChanges.add(new ProtectionChange(time, current));
        }
        stock = plan.stock();
        storage = plan.storage();
        groups = plan.groups();
        rates = plan.rates();
        accumulate(coverage, plan.renewals());
        accumulate(prepaid, plan.renewals());
        for (var state : plan.pools()) {
            Pool pool = pools.get(state.recipe().id());
            pool.progress = state.fundedProgress();
            pool.capacity = state.operationsPerHour();
        }
        plan.recipeBills().forEach((id, bill) -> accumulate(pools.get(id).consumed, bill));
        applyTransitions(candidates, selected.operating());
        operating = selected.operating();
    }

    private void applyTransitions(Map<String, Upkeep.Candidate> candidates, Set<String> selected) {
        for (String id : candidates.keySet()) {
            var candidate = candidates.get(id);
            boolean due = candidate.eligibility() == Upkeep.Eligibility.RECOVERY_DUE;
            if (due) retries.remove(id);
            Upkeep.Outcome outcome;
            if (selected.contains(id)) {
                if (candidate.eligibility() == Upkeep.Eligibility.OPERATING) continue;
                outcome = due ? Upkeep.Outcome.RECOVERED : Upkeep.Outcome.ACTIVATED;
            } else {
                outcome = due ? Upkeep.Outcome.RETRY_FAILED : Upkeep.Outcome.DISABLED;
                recovery.nextDelay(candidate.facility(), time).ifPresent(delay -> {
                    if (delay.equals(ZERO)) throw new IllegalArgumentException("Retry delay must be positive");
                    retries.put(id, delay);
                });
            }
            transitions.add(new Upkeep.Transition(time, id, outcome));
        }
    }

    void advance(Upkeep.Time end, Boundary boundary) {
        Quantity remaining = end.hoursSince(time);
        while (!remaining.equals(ZERO)) {
            var flows = plan.flows();
            Quantity interval = flows.hoursToExhaustion().orElse(remaining).min(remaining);
            for (var item : plan.discrete().entrySet()) {
                interval = interval.min(coverage.get(item.getKey()).divide(item.getValue()));
            }
            for (var delay : retries.values()) {
                observer.accept(OperatingAssessment.Work.RETRY_SCANNED);
                interval = interval.min(delay);
            }
            for (Pool pool : pools.values()) {
                pool.workRate = flows.workRates().get(pool.opening.recipe().id());
                interval = pool.limit(interval, stock.balances(), rates, remainder, storage, deposits);
            }
            observer.accept(OperatingAssessment.Work.BOUNDARY);
            var yield = Extraction.settle(catalog, rates, remainder, deposits, interval);
            deposits = yield.deposits();
            accumulate(depositDebits, yield.depositDebits());
            remainder = yield.remainder();
            accumulate(grossExtraction, yield.beforePlayers());
            accumulate(grossExtraction, yield.atBoundary());
            stock = stock.credit(yield.beforePlayers());

            var completedOutput = new HashMap<ResourceId, Quantity>();
            for (Pool pool : pools.values()) {
                stock = pool.perform(interval, stock, completedOutput);
            }
            if (!waterDemand.equals(ZERO)) {
                Quantity served = flows.residentService().multiply(interval);
                stock = stock.charge(WATER, served).orElseThrow();
                waterServed = waterServed.add(served);
                waterUnmet = waterUnmet.add(waterDemand.subtract(flows.residentService()).multiply(interval));
            }
            settleElapsedUpkeep(interval);
            // Each balance is monotone over this span (variable deposit flow has no recipe draw).
            // Settle earlier overflow before a purchase or a store activation can free space.
            reconcile();
            remaining = remaining.subtract(interval);
            if (remaining.equals(ZERO)) {
                boundary.purchases.forEach(this::purchase);
            }
            stock = stock.credit(yield.atBoundary()).credit(completedOutput);
            if (remaining.equals(ZERO)) {
                apply(boundary);
            }
            settle(remaining.equals(ZERO) ? boundary.completed : null);
            var loss = reconcile();
            if (remaining.equals(ZERO) && boundary.hasInputs && !loss.isEmpty()) {
                inputBoundaryLosses.add(new BoundaryLoss(end, loss));
            }
        }
    }

    private void settleElapsedUpkeep(Quantity interval) {
        for (var item : plan.continuous().entrySet()) {
            Quantity payment = item.getValue().multiply(interval);
            stock = stock.charge(item.getKey(), payment).orElseThrow();
            continuousPaid.merge(item.getKey(), payment, Quantity::add);
        }
        for (var item : plan.discrete().entrySet()) {
            var id = item.getKey();
            Quantity left = coverage.get(id).subtract(item.getValue().multiply(interval));
            if (left.equals(ZERO)) coverage.remove(id);
            else coverage.put(id, left);
        }
        retries.replaceAll((id, delay) -> delay.subtract(interval));
        time = time.plusHours(interval);
    }

    private void purchase(Purchase purchase) {
        Quantity available = stock.available(purchase.paymentResource());
        var charged = stock.charge(purchase.paymentResource(), purchase.totalPrice());
        purchases.add(new PurchaseOutcome(purchase, available, charged.isPresent() ? purchase.totalPrice() : ZERO,
                charged.isPresent() ? Decision.ACCEPTED : Decision.INSUFFICIENT_STOCK));
        stock = charged.orElse(stock);
    }

    private void apply(Boundary boundary) {
        stock = stock.credit(boundary.receipts);
        accumulate(grossSupply, boundary.receipts);
        for (Delivery delivery : boundary.deliveries) {
            stock = stock.credit(delivery.cargo());
            deliveries.add(delivery);
        }
        var survivors = new HashSet<>(operating);
        for (String id : boundary.destroyed) {
            if (facilities.remove(id) == null) throw new IllegalArgumentException("Unknown destroyed facility " + id);
            survivors.remove(id);
            retries.remove(id);
        }
        operating = Set.copyOf(survivors);
        baseStorage = baseStorage.change(boundary.removedStorage, boundary.addedStorage);
        if (!boundary.shutdowns.isEmpty() || !boundary.activations.isEmpty()) {
            baseGroups = Extraction.operatingAfterChanges(baseGroups, boundary.shutdowns, boundary.activations);
        }
        boundary.capacities.forEach((id, capacity) -> {
            Pool pool = pools.get(id);
            if (pool == null) {
                throw new IllegalArgumentException("Unknown recipe pool: " + id);
            }
            pool.baseCapacity = capacity;
        });
    }

    AdvanceResult result(Instant target) {
        var states = new ArrayList<RecipePool>();
        var movements = new HashMap<String, RecipeMovements>();
        pools.forEach((id, pool) -> {
            states.add(new RecipePool(pool.opening.recipe(), pool.capacity, pool.progress));
            if (!pool.consumed.isEmpty() || !pool.produced.isEmpty() || !pool.completed.equals(ZERO)) {
                movements.put(id, new RecipeMovements(pool.consumed, pool.produced, pool.completed));
            }
        });
        return new AdvanceResult(new Snapshot(target, stock, groups, remainder, states, storage, deposits, residents,
                new Upkeep.State(facilities, operating, coverage, retries)),
                grossExtraction, purchases, movements, grossSupply, deliveries, storageLoss, inputBoundaryLosses, depositDebits,
                new DrinkingWater(waterServed, waterUnmet, plan.flows().residentService()),
                new Upkeep.Movements(continuousPaid, prepaid, transitions), protectionChanges);
    }

    private static void accumulate(Map<ResourceId, Quantity> total, Map<ResourceId, Quantity> amounts) {
        amounts.forEach((id, amount) -> total.merge(id, amount, Quantity::add));
    }

    private static final class Pool {
        final RecipePool opening;
        final RecipeWork work;
        Quantity capacity;
        Quantity baseCapacity;
        Optional<Quantity> progress;
        Quantity workRate = ZERO;
        final Map<ResourceId, Quantity> consumed = new HashMap<>();
        final Map<ResourceId, Quantity> produced = new HashMap<>();
        Quantity completed = ZERO;

        Pool(RecipePool opening, ResourceCatalog catalog) {
            this.opening = opening;
            work = new RecipeWork(opening.recipe(), catalog);
            capacity = opening.operationsPerHour();
            baseCapacity = capacity;
            progress = opening.fundedProgress();
        }

        Quantity limit(Quantity limit, Map<ResourceId, Quantity> stock,
                       Map<ResourceId, Quantity> supply, Map<ResourceId, Quantity> remainder, Storage storage,
                       Map<ResourceId, Deposit> deposits) {
            if (progress.isEmpty()) {
                return capacity.equals(ZERO) ? limit
                        : work.fundingInterval(limit, stock, supply, remainder, storage.finite(), deposits);
            }
            return work.completionInterval(limit, progress.get(), workRate);
        }

        Stock perform(Quantity hours, Stock stock, Map<ResourceId, Quantity> completedOutput) {
            if (workRate.equals(ZERO)) {
                return stock;
            }
            var yield = work.earn(progress.orElseThrow(), workRate.multiply(hours));
            progress = yield.fundedProgress();
            completed = completed.add(yield.completed());
            accumulate(consumed, yield.consumed());
            accumulate(produced, yield.flow());
            accumulate(produced, yield.discrete());
            accumulate(completedOutput, yield.discrete());
            return stock.charge(yield.consumed()).orElseThrow().credit(yield.flow());
        }
    }
}
