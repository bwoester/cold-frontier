package de.bwoester.coldfrontier.economycore.simulation;

import de.bwoester.coldfrontier.economycore.catalog.ResourceCatalog;
import de.bwoester.coldfrontier.economycore.catalog.ResourceCatalog.ResourceId;
import de.bwoester.coldfrontier.economycore.catalog.ResourceCatalog.Settlement;
import de.bwoester.coldfrontier.economycore.production.Extraction;
import de.bwoester.coldfrontier.economycore.production.RecipePool;
import de.bwoester.coldfrontier.economycore.production.RecipeWork;
import de.bwoester.coldfrontier.economycore.quantity.Quantity;
import de.bwoester.coldfrontier.economycore.simulation.ColonySimulation.*;
import de.bwoester.coldfrontier.economycore.stock.Stock;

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

import static de.bwoester.coldfrontier.economycore.quantity.Quantity.ZERO;

/** Working state private to one stateless call. All internal intervals are exact rational hours. */
final class SettlementRun {
    private final ResourceCatalog catalog;
    private Stock stock;
    private final List<Extraction> groups;
    private final Map<ResourceId, Quantity> rates;
    private Map<ResourceId, Quantity> remainder;
    private final Map<String, Pool> pools = new LinkedHashMap<>();
    private final Map<ResourceId, Quantity> grossExtraction = new HashMap<>();
    private final Map<ResourceId, Quantity> grossSupply = new HashMap<>();
    private final List<PurchaseOutcome> purchases = new ArrayList<>();

    SettlementRun(Snapshot opening, ResourceCatalog catalog) {
        this.catalog = catalog;
        stock = opening.stock();
        stock.balances().forEach((id, amount) -> ColonySimulation.validateAmount(catalog, id, amount));
        groups = new ArrayList<>(opening.extraction());
        rates = new HashMap<>(Extraction.poolRates(catalog, groups));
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
        if (!Collections.disjoint(consumers, products)) {
            throw new IllegalArgumentException("Continuous recipe inputs require independent supply");
        }
    }

    void requireSettledOpening() {
        for (Pool pool : pools.values()) {
            if (pool.progress.isEmpty() && !pool.capacity.equals(ZERO) && stock.covers(pool.work.bill())) {
                throw new IllegalArgumentException("Unsettled recipe funding at opening; initialize with open()");
            }
        }
    }

    void fund() {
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

    void advance(Duration elapsed, Boundary boundary) {
        Quantity remaining = Quantity.of(elapsed.getSeconds(), 3600)
                .add(Quantity.of(elapsed.getNano(), 3_600_000_000_000L));
        while (!remaining.equals(ZERO)) {
            Quantity interval = remaining;
            for (Pool pool : pools.values()) {
                interval = pool.limit(interval, stock.balances(), rates, remainder);
            }
            var yield = Extraction.settle(catalog, rates, remainder, interval);
            remainder = yield.remainder();
            accumulate(grossExtraction, yield.beforePlayers());
            accumulate(grossExtraction, yield.atBoundary());
            stock = stock.credit(yield.beforePlayers());

            var completedOutput = new HashMap<ResourceId, Quantity>();
            for (Pool pool : pools.values()) {
                stock = pool.perform(interval, stock, completedOutput);
            }
            remaining = remaining.subtract(interval);
            if (remaining.equals(ZERO)) {
                boundary.purchases.forEach(this::purchase);
            }
            stock = stock.credit(yield.atBoundary()).credit(completedOutput);
            if (remaining.equals(ZERO)) {
                apply(boundary);
            }
            fund();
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
        groups.addAll(boundary.activations);
        accumulate(rates, Extraction.poolRates(catalog, boundary.activations));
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
        return new AdvanceResult(new Snapshot(target, stock, groups, remainder, states),
                grossExtraction, purchases, movements, grossSupply);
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

        Quantity limit(Quantity limit, Map<ResourceId, Quantity> stock,
                       Map<ResourceId, Quantity> supply, Map<ResourceId, Quantity> remainder) {
            if (progress.isEmpty()) {
                workRate = ZERO;
                return capacity.equals(ZERO) ? limit : work.fundingInterval(limit, stock, supply, remainder);
            }
            workRate = work.supportedRate(capacity, stock, supply);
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
