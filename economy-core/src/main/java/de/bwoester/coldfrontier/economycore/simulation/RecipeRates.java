package de.bwoester.coldfrontier.economycore.simulation;

import de.bwoester.coldfrontier.economycore.catalog.ResourceCatalog.ResourceId;
import de.bwoester.coldfrontier.economycore.production.RecipePool;
import de.bwoester.coldfrontier.economycore.production.RecipeWork;
import de.bwoester.coldfrontier.economycore.quantity.Quantity;
import de.bwoester.coldfrontier.economycore.simulation.ColonySimulation.WaterProtection;
import de.bwoester.coldfrontier.economycore.stock.Stock;
import de.bwoester.coldfrontier.economycore.stock.Storage;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static de.bwoester.coldfrontier.economycore.catalog.ResourceCatalog.WATER;
import static de.bwoester.coldfrontier.economycore.quantity.Quantity.ZERO;

/** Establish eligible capacity and shared budgets before asking the ordinary policy for fractions. */
record RecipeRates(Map<String, Quantity> work, Optional<WaterProtection> protection) {
    private static final Quantity ONE = Quantity.of(1);

    RecipeRates {
        work = Map.copyOf(work);
    }

    static RecipeRates calculate(Stock stock, Storage storage, Map<ResourceId, Quantity> extraction,
                                 List<RecipePool> pools, Map<String, RecipeWork> recipes,
                                 Map<ResourceId, Quantity> upkeep, Quantity residentDemand,
                                 RecipeAllocation allocation) {
        var claims = new HashMap<>(upkeep);
        claims.merge(WATER, residentDemand, Quantity::add);
        var budgets = new HashMap<ResourceId, Quantity>();
        var requests = new HashMap<String, Map<ResourceId, Quantity>>();
        var rates = new HashMap<String, Quantity>();
        var producers = new ArrayList<RecipePool>();
        for (var pool : pools) {
            var recipe = pool.recipe();
            var inputs = recipes.get(recipe.id()).continuousInputs();
            if (pool.fundedProgress().isEmpty() || pool.operationsPerHour().equals(ZERO)
                    || !inputs.stream().allMatch(storage::permitsFlow)) {
                rates.put(recipe.id(), ZERO);
                continue;
            }
            rates.put(recipe.id(), pool.operationsPerHour());
            var row = new HashMap<ResourceId, Quantity>();
            for (var id : inputs) {
                // Stored inputs constrain the span. Only empty inputs constrain the rate.
                if (!stock.available(id).equals(ZERO)) continue;
                budgets.computeIfAbsent(id, resource -> {
                    var supply = extraction.getOrDefault(resource, ZERO);
                    return supply.subtract(supply.min(claims.getOrDefault(resource, ZERO)));
                });
                row.put(id, recipe.inputs().get(id).multiply(pool.operationsPerHour()));
            }
            if (!row.isEmpty()) requests.put(recipe.id(), Map.copyOf(row));
            // Count feasible paths before ordinary sharing. A policy can give a usable pump zero work.
            if (!residentDemand.equals(ZERO) && recipes.get(recipe.id()).continuousProducts().contains(WATER)
                    && row.keySet().stream().noneMatch(id -> budgets.get(id).equals(ZERO))) {
                producers.add(pool);
            }
        }
        var shares = allocate(requests, budgets, allocation);
        shares.forEach((id, fraction) -> rates.merge(id, fraction, Quantity::multiply));
        var ordinary = new RecipeRates(rates, Optional.empty());
        if (residentDemand.equals(ZERO) || !stock.available(WATER).equals(ZERO) || !storage.permitsFlow(WATER)) {
            return ordinary;
        }
        if (producers.size() != 1) return ordinary; // Competing production paths belong to #47.
        var producer = producers.getFirst();
        if (!requests.containsKey(producer.recipe().id())) return ordinary;
        return ordinary.protect(pools, producer, recipes.get(producer.recipe().id()), residentDemand,
                extraction.getOrDefault(WATER, ZERO), requests, budgets, allocation);
    }

    /** For a single independent producer, a minimum strictly above its ordinary share binds:
     * raising all peers to that level would already exceed its original bottleneck. Charge
     * the minimum once, then fill peers at their original capacities. No residual pump row. */
    private RecipeRates protect(List<RecipePool> pools, RecipePool producer, RecipeWork recipe,
                                Quantity demand, Quantity independent,
                                Map<String, Map<ResourceId, Quantity>> requests, Map<ResourceId, Quantity> budgets,
                                RecipeAllocation allocation) {
        var id = producer.recipe().id();
        var output = producer.recipe().outputs().get(WATER);
        var ordinary = independent.add(output.multiply(work.get(id)));
        if (ordinary.compareTo(demand) >= 0) return this;

        var row = requests.remove(id);
        var minimum = ONE.min(demand.subtract(independent).divide(output.multiply(producer.operationsPerHour())));
        for (var input : row.entrySet()) {
            minimum = minimum.min(budgets.get(input.getKey()).divide(input.getValue()));
        }
        var protectedRate = minimum.multiply(producer.operationsPerHour());
        if (protectedRate.compareTo(work.get(id)) <= 0) return this;

        for (var input : row.entrySet()) {
            budgets.merge(input.getKey(), input.getValue().multiply(minimum), Quantity::subtract);
        }
        var shares = allocate(requests, budgets, allocation);
        var actual = new HashMap<>(work);
        actual.put(id, protectedRate);
        for (var pool : pools) {
            var peer = pool.recipe().id();
            if (shares.containsKey(peer)) actual.put(peer, pool.operationsPerHour().multiply(shares.get(peer)));
        }
        var extra = protectedRate.subtract(work.get(id));
        var redirected = new HashMap<ResourceId, Quantity>();
        for (var resource : recipe.continuousInputs()) {
            redirected.put(resource, extra.multiply(producer.recipe().inputs().get(resource)));
        }
        var decision = new WaterProtection(id, ordinary, demand.subtract(ordinary),
                independent.add(output.multiply(protectedRate)), redirected, work, actual);
        return new RecipeRates(actual, Optional.of(decision));
    }

    private static Map<String, Quantity> allocate(Map<String, Map<ResourceId, Quantity>> requests,
                                                  Map<ResourceId, Quantity> budgets, RecipeAllocation strategy) {
        if (requests.isEmpty()) return Map.of();
        var shares = Map.copyOf(strategy.allocate(Map.copyOf(requests), Map.copyOf(budgets)));
        if (!shares.keySet().equals(requests.keySet())) throw new IllegalArgumentException("Wrong allocation pools");
        var remaining = new HashMap<>(budgets);
        shares.forEach((id, fraction) -> {
            if (fraction.compareTo(ONE) > 0) throw new IllegalArgumentException("Capacity exceeded");
            requests.get(id).forEach((input, amount) ->
                    remaining.merge(input, amount.multiply(fraction), Quantity::subtract));
        });
        // A throttled pool must actually be constrained by at least one of its inputs.
        shares.forEach((id, fraction) -> {
            if (!fraction.equals(ONE)
                    && requests.get(id).keySet().stream().noneMatch(input -> remaining.get(input).equals(ZERO))) {
                throw new IllegalArgumentException("Unused recipe supply");
            }
        });
        return shares;
    }
}
