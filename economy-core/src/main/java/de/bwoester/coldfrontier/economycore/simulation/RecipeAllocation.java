package de.bwoester.coldfrontier.economycore.simulation;

import de.bwoester.coldfrontier.economycore.catalog.ResourceCatalog.ResourceId;
import de.bwoester.coldfrontier.economycore.quantity.Quantity;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;

import static de.bwoester.coldfrontier.economycore.quantity.Quantity.of;

/**
 * Ordinary sharing only. Each row requests hourly inputs at full capacity from empty, usable
 * stores. Return one utilization per row, independent of iteration order and slack constraints.
 */
@FunctionalInterface
interface RecipeAllocation {
    Map<String, Quantity> allocate(Map<String, Map<ResourceId, Quantity>> requests,
                                   Map<ResourceId, Quantity> budgets);

    /** All unfrozen rows have the same absolute utilization. Only frozen draws are debited
     * from remaining supply. Each pass finishes or exhausts at least one new resource. */
    static Map<String, Quantity> progressive(Map<String, Map<ResourceId, Quantity>> requests,
                                             Map<ResourceId, Quantity> budgets) {
        var active = new HashMap<>(requests);
        var remaining = new HashMap<>(budgets);
        var demand = new HashMap<ResourceId, Quantity>();
        active.values().forEach(row -> row.forEach((id, amount) -> demand.merge(id, amount, Quantity::add)));
        var result = new HashMap<String, Quantity>();
        while (!active.isEmpty()) {
            Quantity level = of(1);
            var binding = new HashSet<ResourceId>();
            for (var entry : demand.entrySet()) {
                if (entry.getValue().equals(Quantity.ZERO)) continue;
                Quantity limit = remaining.get(entry.getKey()).divide(entry.getValue());
                int comparison = limit.compareTo(level);
                if (comparison < 0) {
                    level = limit;
                    binding.clear();
                }
                if (comparison <= 0) binding.add(entry.getKey());
            }
            if (level.equals(of(1))) {
                for (String id : active.keySet()) result.put(id, level);
                break;
            }
            var rows = active.entrySet().iterator();
            while (rows.hasNext()) {
                var row = rows.next();
                if (Collections.disjoint(row.getValue().keySet(), binding)) continue;
                result.put(row.getKey(), level);
                rows.remove();
                for (var input : row.getValue().entrySet()) {
                    demand.merge(input.getKey(), input.getValue(), Quantity::subtract);
                    remaining.merge(input.getKey(), input.getValue().multiply(level), Quantity::subtract);
                }
            }
        }
        return result;
    }
}
