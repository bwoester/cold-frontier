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

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static de.bwoester.coldfrontier.economycore.catalog.ResourceCatalog.WATER;
import static de.bwoester.coldfrontier.economycore.quantity.Quantity.ZERO;

/** Working state private to one stateless call. All internal intervals are exact rational hours. */
final class SettlementRun {
    private final ResourceCatalog catalog;
    private final Residents residents;
    private final Quantity waterDemand;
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

    SettlementRun(Snapshot opening, ResourceCatalog catalog) {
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
            if (pools.putIfAbsent(state.recipe().id(), pool) != null) {
                throw new IllegalArgumentException("Expected one pooled capacity per effective recipe");
            }
            if (!Collections.disjoint(consumers, pool.work.continuousInputs())) {
                throw new IllegalArgumentException("Competing continuous recipe budgets are unsupported");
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
    }

    void settleOpening() {
        fund();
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

    private void fund() {
        for (Pool pool : pools.values()) {
            if (pool.progress.isPresent() || pool.capacity.equals(ZERO)) {
                continue;
            }
            var charged = stock.charge(pool.work.bill());
            if (charged.isPresent()) {
                stock = charged.get();
                pool.progress = Optional.of(ZERO);
                accumulate(pool.consumed, pool.work.bill());
            }
        }
    }

    /** Fix work rates first. An empty water buffer exposes only the independent inflow left after residents. */
    private WaterFlow planFlows() {
        Quantity independent = rates.getOrDefault(WATER, ZERO);
        Quantity stored = stock.available(WATER);
        var recipeSupply = rates;
        if (stored.equals(ZERO) && !waterDemand.equals(ZERO) && !independent.equals(ZERO)) {
            recipeSupply = new HashMap<>(rates);
            recipeSupply.put(WATER, independent.subtract(waterDemand.min(independent)));
        }

        Quantity inflow = independent;
        Quantity industry = ZERO;
        for (Pool pool : pools.values()) {
            pool.setRate(stock, storage, recipeSupply);
            if (!waterDemand.equals(ZERO) && !pool.workRate.equals(ZERO)) {
                var recipe = pool.opening.recipe();
                inflow = inflow.add(pool.workRate.multiply(recipe.outputs().getOrDefault(WATER, ZERO)));
                industry = industry.add(pool.workRate.multiply(recipe.inputs().getOrDefault(WATER, ZERO)));
            }
        }
        Quantity served = storage.permitsFlow(WATER) ? waterDemand : ZERO;
        if (stored.equals(ZERO)) {
            served = served.min(inflow);
        }
        return new WaterFlow(served, inflow, industry);
    }

    private record WaterFlow(Quantity served, Quantity inflow, Quantity industry) {
        Quantity limit(Quantity hours, Quantity stored) {
            Quantity draw = served.add(industry);
            if (draw.compareTo(inflow) > 0) {
                return hours.min(stored.divide(draw.subtract(inflow)));
            }
            return hours;
        }
    }

    void advance(Duration elapsed, Instant end, Boundary boundary) {
        Quantity remaining = Quantity.of(elapsed.getSeconds(), 3600)
                .add(Quantity.of(elapsed.getNano(), 3_600_000_000_000L));
        while (!remaining.equals(ZERO)) {
            var water = planFlows();
            Quantity interval = water.limit(remaining, stock.available(WATER));
            for (Pool pool : pools.values()) {
                interval = pool.limit(interval, stock.balances(), rates, remainder, storage, deposits);
            }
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
                Quantity served = water.served.multiply(interval);
                stock = stock.charge(WATER, served).orElseThrow();
                waterServed = waterServed.add(served);
                waterUnmet = waterUnmet.add(waterDemand.subtract(water.served).multiply(interval));
            }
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
            fund();
            var loss = reconcile();
            if (remaining.equals(ZERO) && boundary.hasInputs && !loss.isEmpty()) {
                inputBoundaryLosses.add(new BoundaryLoss(end, loss));
            }
        }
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
        storage = storage.change(boundary.removedStorage, boundary.addedStorage);
        if (!boundary.shutdowns.isEmpty() || !boundary.activations.isEmpty()) {
            groups = Extraction.operatingAfterChanges(groups, boundary.shutdowns, boundary.activations);
            rates = Extraction.poolRates(catalog, groups);
        }
        boundary.capacities.forEach((id, capacity) -> {
            Pool pool = pools.get(id);
            if (pool == null) {
                throw new IllegalArgumentException("Unknown recipe pool: " + id);
            }
            pool.capacity = capacity;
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
        return new AdvanceResult(new Snapshot(target, stock, groups, remainder, states, storage, deposits, residents),
                grossExtraction, purchases, movements, grossSupply, deliveries, storageLoss, inputBoundaryLosses, depositDebits,
                new DrinkingWater(waterServed, waterUnmet, planFlows().served));
    }

    private static void accumulate(Map<ResourceId, Quantity> total, Map<ResourceId, Quantity> amounts) {
        amounts.forEach((id, amount) -> total.merge(id, amount, Quantity::add));
    }

    private static final class Pool {
        final RecipePool opening;
        final RecipeWork work;
        Quantity capacity;
        Optional<Quantity> progress;
        Quantity workRate = ZERO;
        final Map<ResourceId, Quantity> consumed = new HashMap<>();
        final Map<ResourceId, Quantity> produced = new HashMap<>();
        Quantity completed = ZERO;

        Pool(RecipePool opening, ResourceCatalog catalog) {
            this.opening = opening;
            work = new RecipeWork(opening.recipe(), catalog);
            capacity = opening.operationsPerHour();
            progress = opening.fundedProgress();
        }

        void setRate(Stock stock, Storage storage, Map<ResourceId, Quantity> supply) {
            workRate = progress.isPresent() && work.continuousInputs().stream().allMatch(storage::permitsFlow)
                    ? work.supportedRate(capacity, stock.balances(), supply) : ZERO;
        }

        Quantity limit(Quantity limit, Map<ResourceId, Quantity> stock,
                       Map<ResourceId, Quantity> supply, Map<ResourceId, Quantity> remainder, Storage storage,
                       Map<ResourceId, Deposit> deposits) {
            if (progress.isEmpty()) {
                return capacity.equals(ZERO) ? limit
                        : work.fundingInterval(limit, stock, supply, remainder, storage.finite(), deposits);
            }
            return work.workInterval(limit, progress.get(), workRate, stock, supply);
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
