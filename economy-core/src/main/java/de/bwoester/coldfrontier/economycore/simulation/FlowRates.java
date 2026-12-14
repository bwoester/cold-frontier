package de.bwoester.coldfrontier.economycore.simulation;

import de.bwoester.coldfrontier.economycore.catalog.ResourceCatalog.ResourceId;
import de.bwoester.coldfrontier.economycore.production.RecipePool;
import de.bwoester.coldfrontier.economycore.production.RecipeWork;
import de.bwoester.coldfrontier.economycore.quantity.Quantity;
import de.bwoester.coldfrontier.economycore.stock.Stock;
import de.bwoester.coldfrontier.economycore.stock.Storage;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static de.bwoester.coldfrontier.economycore.catalog.ResourceCatalog.WATER;
import static de.bwoester.coldfrontier.economycore.quantity.Quantity.ZERO;

/** Actual rates on the right of one boundary. Every draw on a buffer shares one exhaustion calculation. */
record FlowRates(Set<ResourceId> shortages, Quantity residentService, Map<String, Quantity> workRates,
                 Optional<Quantity> hoursToExhaustion, Optional<ColonySimulation.WaterProtection> protection) {
    boolean supported() {
        return shortages.isEmpty();
    }

    static FlowRates calculate(Stock stock, Storage storage, Map<ResourceId, Quantity> extraction,
                               List<RecipePool> pools, Map<String, RecipeWork> recipes,
                               Map<ResourceId, Quantity> upkeep, Quantity residentDemand, RecipeAllocation allocation) {
        var rates = RecipeRates.calculate(stock, storage, extraction, pools, recipes, upkeep, residentDemand, allocation);
        var inflow = new HashMap<>(extraction);
        var draw = new HashMap<>(upkeep);
        for (var pool : pools) {
            var recipe = pool.recipe();
            var work = recipes.get(recipe.id());
            Quantity rate = rates.work().get(recipe.id());
            for (ResourceId id : work.continuousProducts()) {
                inflow.merge(id, rate.multiply(recipe.outputs().get(id)), Quantity::add);
            }
            for (ResourceId id : work.continuousInputs()) {
                draw.merge(id, rate.multiply(recipe.inputs().get(id)), Quantity::add);
            }
        }
        Quantity served = storage.permitsFlow(WATER) ? residentDemand : ZERO;
        if (stock.available(WATER).equals(ZERO)) served = served.min(inflow.getOrDefault(WATER, ZERO));
        draw.merge(WATER, served, Quantity::add);

        var shortages = new HashSet<ResourceId>();
        Optional<Quantity> horizon = Optional.empty();
        for (var entry : draw.entrySet()) {
            var id = entry.getKey();
            var demand = entry.getValue();
            if (demand.equals(ZERO)) continue;
            if (!storage.permitsFlow(id)) {
                shortages.add(id);
                continue;
            }
            var supply = inflow.getOrDefault(id, ZERO);
            if (demand.compareTo(supply) > 0) {
                var stored = stock.available(id);
                if (stored.equals(ZERO)) {
                    shortages.add(id);
                    continue;
                }
                var depletion = stored.divide(demand.subtract(supply));
                horizon = Optional.of(horizon.map(depletion::min).orElse(depletion));
            }
        }
        return new FlowRates(Set.copyOf(shortages), served, rates.work(), horizon, rates.protection());
    }
}
