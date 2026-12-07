package de.bwoester.coldfrontier.economycore.production;

import de.bwoester.coldfrontier.economycore.catalog.ResourceCatalog;
import de.bwoester.coldfrontier.economycore.catalog.ResourceCatalog.ResourceId;
import de.bwoester.coldfrontier.economycore.catalog.ResourceCatalog.Settlement;
import de.bwoester.coldfrontier.economycore.quantity.Quantity;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static de.bwoester.coldfrontier.economycore.quantity.Quantity.ZERO;

/** Per-operation amounts classified once for an advance, plus exact constant-rate work limits. */
public final class RecipeWork {
    private final Map<ResourceId, Quantity> bill;
    private final Map<ResourceId, Quantity> demand;
    private final Map<ResourceId, Quantity> flowOutput;
    private final Map<ResourceId, Quantity> discreteOutput;

    public RecipeWork(Recipe recipe, ResourceCatalog catalog) {
        bill = select(recipe.inputs(), catalog, Settlement.DISCRETE);
        demand = select(recipe.inputs(), catalog, Settlement.CONTINUOUS);
        flowOutput = select(recipe.outputs(), catalog, Settlement.CONTINUOUS);
        discreteOutput = select(recipe.outputs(), catalog, Settlement.DISCRETE);
    }

    private static Map<ResourceId, Quantity> select(Map<ResourceId, Quantity> amounts,
                                                  ResourceCatalog catalog, Settlement mode) {
        var selected = new HashMap<ResourceId, Quantity>();
        amounts.forEach((id, amount) -> {
            if (catalog.settlementOf(id) == mode) {
                if (mode == Settlement.DISCRETE && !amount.isWhole()) {
                    throw new IllegalArgumentException("Fractional discrete recipe amount: " + id.name());
                }
                selected.put(id, amount);
            }
        });
        return Map.copyOf(selected);
    }

    public Map<ResourceId, Quantity> bill() {
        return bill;
    }

    public Set<ResourceId> continuousInputs() {
        return demand.keySet();
    }

    public Set<ResourceId> continuousProducts() {
        return flowOutput.keySet();
    }

    /** Work earned in one supported interval. Only discrete products await the earned-work phase. */
    public record Yield(Optional<Quantity> fundedProgress, Quantity completed,
                        Map<ResourceId, Quantity> consumed, Map<ResourceId, Quantity> flow,
                        Map<ResourceId, Quantity> discrete) {
        public Yield {
            consumed = Map.copyOf(consumed);
            flow = Map.copyOf(flow);
            discrete = Map.copyOf(discrete);
        }
    }

    public Yield earn(Quantity progress, Quantity actual) {
        Quantity earned = progress.add(actual);
        Quantity count = earned.floor();
        // Continuous-only work can span several operations. At an exact completion funding is
        // evaluated after player actions and effective capacity changes, as for any other recipe.
        var retained = !count.equals(ZERO) && earned.isWhole()
                ? Optional.<Quantity>empty() : Optional.of(earned.subtract(count));
        return new Yield(retained, count, scale(demand, actual), scale(flowOutput, actual),
                scale(discreteOutput, count));
    }

    private static Map<ResourceId, Quantity> scale(Map<ResourceId, Quantity> amounts, Quantity factor) {
        if (factor.equals(ZERO)) {
            return Map.of();
        }
        var scaled = new HashMap<ResourceId, Quantity>();
        amounts.forEach((id, amount) -> scaled.put(id, amount.multiply(factor)));
        return scaled;
    }

    /** With an empty buffer the limiting ingredient must be supplied as the work occurs. */
    public Quantity supportedRate(Quantity capacity, Map<ResourceId, Quantity> stock,
                                  Map<ResourceId, Quantity> supply) {
        Quantity rate = capacity;
        for (var item : demand.entrySet()) {
            if (stock.getOrDefault(item.getKey(), ZERO).equals(ZERO)) {
                rate = rate.min(supply.getOrDefault(item.getKey(), ZERO).divide(item.getValue()));
            }
        }
        return rate;
    }

    public Quantity workInterval(Quantity limit, Quantity progress, Quantity rate,
                                 Map<ResourceId, Quantity> stock, Map<ResourceId, Quantity> supply) {
        if (rate.equals(ZERO)) {
            return limit;
        }
        if (!bill.isEmpty() || !discreteOutput.isEmpty()) {
            limit = limit.min(Quantity.of(1).subtract(progress).divide(rate));
        }
        for (var item : demand.entrySet()) {
            Quantity draw = rate.multiply(item.getValue());
            Quantity inflow = supply.getOrDefault(item.getKey(), ZERO);
            if (draw.compareTo(inflow) > 0) {
                limit = limit.min(stock.get(item.getKey()).divide(draw.subtract(inflow)));
            }
        }
        return limit;
    }

    /** Earliest candidate for funding from extraction alone, bounded by the current interval. */
    public Quantity fundingInterval(Quantity limit, Map<ResourceId, Quantity> stock,
                                    Map<ResourceId, Quantity> supply, Map<ResourceId, Quantity> remainder,
                                    Map<ResourceId, Quantity> finiteCapacity, Map<ResourceId, Deposit> deposits) {
        Quantity wait = ZERO;
        for (var item : bill.entrySet()) {
            ResourceId id = item.getKey();
            Quantity available = stock.getOrDefault(id, ZERO);
            if (available.compareTo(item.getValue()) >= 0) {
                continue;
            }
            Quantity rate = supply.getOrDefault(id, ZERO);
            Quantity capacity = finiteCapacity.get(id);
            // Only settled whole stock and the one unit crossing at this instant can combine.
            if (rate.equals(ZERO)
                    || (capacity != null && item.getValue().compareTo(capacity.floor().add(Quantity.of(1))) > 0)) {
                return limit;
            }
            Quantity missingWork = item.getValue().subtract(available).subtract(remainder.getOrDefault(id, ZERO));
            Deposit deposit = deposits.get(id);
            Quantity exposure = missingWork;
            if (deposit != null) {
                var required = deposit.exposureFor(missingWork);
                if (required.isEmpty()) {
                    return limit;
                }
                exposure = required.get();
            }
            Quantity crossing = exposure.divide(rate);
            if (crossing.compareTo(wait) > 0) {
                wait = crossing;
            }
        }
        return wait.equals(ZERO) ? limit : limit.min(wait);
    }
}
