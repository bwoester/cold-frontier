package de.bwoester.coldfrontier.economycore.simulation;

import de.bwoester.coldfrontier.economycore.catalog.ResourceCatalog.ResourceId;
import de.bwoester.coldfrontier.economycore.production.RecipePool;
import de.bwoester.coldfrontier.economycore.production.RecipeWork;
import de.bwoester.coldfrontier.economycore.quantity.Quantity;
import de.bwoester.coldfrontier.economycore.stock.Stock;
import de.bwoester.coldfrontier.economycore.stock.Storage;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static de.bwoester.coldfrontier.economycore.catalog.ResourceCatalog.WATER;
import static de.bwoester.coldfrontier.economycore.quantity.Quantity.ZERO;

/** Establish eligible capacity and shared budgets before asking the ordinary policy for fractions. */
final class RecipeRates {
    private static final Quantity ONE = Quantity.of(1);

    private RecipeRates() {}

    static Map<String, Quantity> calculate(Stock stock, Storage storage, Map<ResourceId, Quantity> extraction,
                                           List<RecipePool> pools, Map<String, RecipeWork> recipes,
                                           Map<ResourceId, Quantity> upkeep, Quantity residentDemand,
                                           RecipeAllocation allocation) {
        var claims = new HashMap<>(upkeep);
        claims.merge(WATER, residentDemand, Quantity::add);
        var budgets = new HashMap<ResourceId, Quantity>();
        var requests = new HashMap<String, Map<ResourceId, Quantity>>();
        var rates = new HashMap<String, Quantity>();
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
        }
        var shares = allocate(requests, budgets, allocation);
        shares.forEach((id, fraction) -> rates.merge(id, fraction, Quantity::multiply));
        return rates;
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
