package de.bwoester.coldfrontier.economycore.simulation;

import de.bwoester.coldfrontier.economycore.catalog.ResourceCatalog;
import de.bwoester.coldfrontier.economycore.catalog.ResourceCatalog.ResourceId;
import de.bwoester.coldfrontier.economycore.catalog.ResourceCatalog.Settlement;
import de.bwoester.coldfrontier.economycore.production.Extraction;
import de.bwoester.coldfrontier.economycore.production.RecipePool;
import de.bwoester.coldfrontier.economycore.production.RecipeWork;
import de.bwoester.coldfrontier.economycore.quantity.Quantity;
import de.bwoester.coldfrontier.economycore.stock.Stock;
import de.bwoester.coldfrontier.economycore.stock.Storage;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static de.bwoester.coldfrontier.economycore.quantity.Quantity.ZERO;

/** Immutable boundary inputs. Trials project the same funding, capacity and flows that a successful commit uses. */
record OperatingAssessment(ResourceCatalog catalog, Map<String, Upkeep.Candidate> candidates,
                           Stock stock, Map<ResourceId, Quantity> coverage, Quantity residentDemand,
                           List<Extraction> baseGroups, Storage baseStorage, List<RecipePool> basePools,
                           Map<String, RecipeWork> recipes) {
    record Plan(Stock stock, Storage storage, List<Extraction> groups, Map<ResourceId, Quantity> rates,
                List<RecipePool> pools, Map<String, Map<ResourceId, Quantity>> recipeBills,
                Map<ResourceId, Quantity> renewals, Map<ResourceId, Quantity> continuous,
                Map<ResourceId, Quantity> discrete, FlowRates flows) {}

    Optional<Plan> assess(Set<String> selected) {
        if (!candidates.keySet().containsAll(selected)) return Optional.empty();
        var groups = new ArrayList<>(baseGroups);
        var extraStorage = new HashMap<ResourceId, Quantity>();
        var capacity = new HashMap<String, Quantity>();
        var continuous = new HashMap<ResourceId, Quantity>();
        var discrete = new HashMap<ResourceId, Quantity>();
        for (String id : selected.stream().sorted().toList()) {
            var facility = candidates.get(id).facility();
            groups.addAll(facility.extraction());
            facility.storage().forEach((resource, q) -> extraStorage.merge(resource, q, Quantity::add));
            facility.recipeCapacity().forEach((recipe, q) -> capacity.merge(recipe, q, Quantity::add));
            facility.hourlyUpkeep().forEach((resource, q) -> {
                var target = catalog.settlementOf(resource) == Settlement.DISCRETE ? discrete : continuous;
                if (!q.equals(ZERO)) target.merge(resource, q, Quantity::add);
            });
        }
        Storage storage = baseStorage.change(Map.of(), extraStorage);
        var renewals = new HashMap<ResourceId, Quantity>();
        for (ResourceId resource : discrete.keySet()) {
            if (coverage.getOrDefault(resource, ZERO).equals(ZERO)) renewals.put(resource, Quantity.of(1));
        }
        var afterUpkeep = stock.charge(renewals);
        if (afterUpkeep.isEmpty()) return Optional.empty();
        Stock balance = afterUpkeep.get();
        var bills = new HashMap<String, Map<ResourceId, Quantity>>();
        var pools = new ArrayList<RecipePool>();
        for (var pool : basePools) {
            String id = pool.recipe().id();
            Quantity total = pool.operationsPerHour().add(capacity.getOrDefault(id, ZERO));
            var progress = pool.fundedProgress();
            if (progress.isEmpty() && !total.equals(ZERO)) {
                var bill = recipes.get(id).bill();
                var funded = balance.charge(bill);
                if (funded.isPresent()) {
                    balance = funded.get();
                    progress = Optional.of(ZERO);
                    bills.put(id, bill);
                }
            }
            pools.add(new RecipePool(pool.recipe(), total, progress));
        }
        var rates = Extraction.poolRates(catalog, groups);
        Stock retained = balance.charge(storage.excess(balance, catalog)).orElseThrow();
        var flows = FlowRates.calculate(retained, storage, rates, pools, recipes, continuous, residentDemand);
        return flows.supported() ? Optional.of(new Plan(balance, storage, Extraction.coalesce(groups), rates, pools,
                bills, renewals, continuous, discrete, flows)) : Optional.empty();
    }
}
