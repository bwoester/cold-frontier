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
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;

import static de.bwoester.coldfrontier.economycore.quantity.Quantity.ZERO;
import static de.bwoester.coldfrontier.economycore.simulation.Upkeep.Candidate.completion;
import static de.bwoester.coldfrontier.economycore.simulation.Upkeep.Eligibility.RECOVERY_DUE;

/** Immutable boundary inputs. Trials project the same funding, capacity and flows that a successful commit uses. */
record OperatingAssessment(ResourceCatalog catalog, Map<Upkeep.Candidate, Long> candidates,
                           Map<String, Upkeep.BuildingType> definitions,
                           Upkeep.BuildingType completed, Stock stock, Map<ResourceId, Quantity> coverage, Quantity residentDemand,
                           List<Extraction> baseGroups, Storage baseStorage, List<RecipePool> basePools,
                           Map<String, RecipeWork> recipes, RecipeAllocation allocation) {
    record Plan(Stock stock, Storage storage, List<Extraction> groups, Map<ResourceId, Quantity> rates,
                List<RecipePool> pools, Map<String, Map<ResourceId, Quantity>> recipeBills,
                Map<ResourceId, Quantity> renewals, Map<ResourceId, Quantity> continuous,
                Map<ResourceId, Quantity> discrete, FlowRates flows) {}

    enum Work { ASSESSMENT, RECOVERY_CLAIM, COMPLETION_CLAIM }

    Optional<Plan> assess(Upkeep.Proposal proposal, Consumer<Work> observer) {
        return project(proposal, observer).filter(plan -> plan.flows().supported());
    }

    Upkeep.Trial trial(Upkeep.Proposal proposal, Consumer<Work> observer) {
        return project(proposal, observer)
                .map(plan -> new Upkeep.Trial(plan.flows().supported(), plan.flows().workRates()))
                .orElseGet(() -> new Upkeep.Trial(false, Map.of()));
    }

    private Optional<Plan> project(Upkeep.Proposal proposal, Consumer<Work> observer) {
        observer.accept(Work.ASSESSMENT);
        var selected = proposal.selected();
        var baseline = new HashMap<Upkeep.Candidate, Long>();
        var due = new HashMap<String, Long>();
        for (var entry : selected.entrySet()) {
            var key = entry.getKey();
            if (entry.getValue() > candidates.getOrDefault(key, 0L)) return Optional.empty();
            if (key.eligibility() == RECOVERY_DUE) due.put(key.type(), entry.getValue());
            else baseline.put(key, entry.getValue());
        }
        // Subtract instead of summing untrusted batches, so even an overflowing proposal is infeasible.
        for (var batch : proposal.restartOrder()) {
            long left = due.getOrDefault(batch.type(), 0L) - batch.count();
            if (left < 0) return Optional.empty();
            if (left == 0) due.remove(batch.type());
            else due.put(batch.type(), left);
        }
        if (!due.isEmpty()) return Optional.empty();
        var independent = new Contributions(baseGroups, Extraction.poolRates(catalog, baseGroups), baseStorage,
                Map.of(), Map.of(), Map.of());
        var all = contributions(independent, selected);
        var renewals = new HashMap<ResourceId, Quantity>();
        for (ResourceId resource : all.discrete.keySet()) {
            if (coverage.getOrDefault(resource, ZERO).equals(ZERO)) renewals.put(resource, Quantity.of(1));
        }
        var afterUpkeep = stock.charge(renewals);
        if (afterUpkeep.isEmpty()) return Optional.empty();
        Stock balance = afterUpkeep.get();
        var bills = new HashMap<String, Map<ResourceId, Quantity>>();
        var pools = new ArrayList<RecipePool>();
        for (var pool : basePools) {
            String id = pool.recipe().id();
            Quantity total = pool.operationsPerHour().add(all.recipeCapacity.getOrDefault(id, ZERO));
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
        var supplying = proposal.restartOrder().isEmpty() ? all : contributions(independent, baseline);
        var admissionPools = proposal.restartOrder().isEmpty() ? pools : supplyingPools(supplying, pools);
        if (completed != null && baseline.remove(completion(completed.id())) != null
                && !canSupplyCompletion(baseline, independent, supplying.continuous, balance, pools, observer)) {
            return Optional.empty();
        }
        if (!admitsRestarts(proposal.restartOrder(), supplying, balance, admissionPools, observer)) return Optional.empty();
        var flows = flowRates(all, all.continuous, balance, pools);
        return Optional.of(new Plan(balance, all.storage, all.groups, all.rates, pools,
                bills, renewals, all.continuous, all.discrete, flows));
    }

    /** Reserve the retained upkeep and test the starter before adding its effects. A shortfall
     * only on the receiving side of a handoff may be covered by the final operating proposal. */
    private boolean canSupplyCompletion(Map<Upkeep.Candidate, Long> incumbents, Contributions independent,
                                        Map<ResourceId, Quantity> claims, Stock balance, List<RecipePool> funded,
                                        Consumer<Work> observer) {
        var required = continuousUpkeep(completed).keySet();
        if (required.isEmpty()) return true;
        while (true) {
            observer.accept(Work.COMPLETION_CLAIM);
            var before = contributions(independent, incumbents);
            var missing = trialFlows(before, claims, balance, funded).shortages();
            if (!Collections.disjoint(required, missing)) return false;
            // An incumbent losing its own supply cannot seed the replacement. Remove all affected
            // contributions together. Claims stay fixed and no alternative ordering is tried.
            if (missing.isEmpty() || !incumbents.keySet().removeIf(key ->
                    !Collections.disjoint(continuousUpkeep(definitions.get(key.type())).keySet(), missing))) return true;
        }
    }

    /** One boundary budget. Earlier retries add claims, never extraction or recipe capacity. */
    private boolean admitsRestarts(List<Upkeep.Restart> order, Contributions baseline, Stock balance,
                                   List<RecipePool> pools, Consumer<Work> observer) {
        if (order.isEmpty()) return true;
        var claims = new HashMap<>(baseline.continuous);
        var retained = balance.charge(baseline.storage.excess(balance, catalog)).orElseThrow();
        for (var batch : order) {
            observer.accept(Work.RECOVERY_CLAIM);
            var demand = continuousUpkeep(definitions.get(batch.type()));
            var after = new HashMap<>(claims);
            addClaims(after, demand, batch.count());
            // With fixed inflows and nonnegative claims the last prefix dominates every earlier one.
            if (!FlowRates.calculate(retained, baseline.storage, baseline.rates, List.of(),
                    recipes, after, residentDemand, allocation).supported()) {
                if (pools.isEmpty()) return false;
                if (!FlowRates.calculate(retained, baseline.storage, baseline.rates, pools,
                        recipes, after, residentDemand, allocation).supported()) return false;
                // When a retry competes for an empty recipe input, reallocating that input can
                // change production non-monotonically. Preserve sequential admission in that case.
                if (batch.count() > 1 && mayReallocate(demand, retained, pools)) {
                    for (long left = batch.count(); left > 1; left--) {
                        observer.accept(Work.RECOVERY_CLAIM);
                        addClaims(claims, demand, 1);
                        if (!FlowRates.calculate(retained, baseline.storage, baseline.rates, pools,
                                recipes, claims, residentDemand, allocation).supported()) return false;
                    }
                }
            }
            claims = after;
        }
        return true;
    }

    /** With just one variable pool, work is the minimum of capacity and residual input limits.
     * Each limit can only decrease as claims grow. Multiple pools can free inputs for one another. */
    private boolean mayReallocate(Map<ResourceId, Quantity> demand, Stock stock, List<RecipePool> pools) {
        int variablePools = 0;
        boolean changesBudget = false;
        for (var pool : pools) {
            if (pool.fundedProgress().isEmpty() || pool.operationsPerHour().equals(ZERO)) continue;
            boolean variable = false;
            for (var input : recipes.get(pool.recipe().id()).continuousInputs()) {
                if (stock.available(input).equals(ZERO)) {
                    variable = true;
                    if (demand.containsKey(input)) changesBudget = true;
                }
            }
            if (variable) variablePools++;
            if (variablePools > 1 && changesBudget) return true;
        }
        return false;
    }

    private static void addClaims(Map<ResourceId, Quantity> claims, Map<ResourceId, Quantity> demand, long count) {
        var units = Quantity.of(count);
        demand.forEach((resource, amount) -> claims.merge(resource, amount.multiply(units), Quantity::add));
    }

    private Map<ResourceId, Quantity> continuousUpkeep(Upkeep.BuildingType type) {
        var claim = new HashMap<ResourceId, Quantity>();
        type.hourlyUpkeep().forEach((id, amount) -> {
            if (!amount.equals(ZERO) && catalog.settlementOf(id) == Settlement.CONTINUOUS) claim.put(id, amount);
        });
        return claim;
    }

    private record Contributions(List<Extraction> groups, Map<ResourceId, Quantity> rates, Storage storage,
                                 Map<String, Quantity> recipeCapacity, Map<ResourceId, Quantity> continuous,
                                 Map<ResourceId, Quantity> discrete) {}

    private Contributions contributions(Contributions base, Map<Upkeep.Candidate, Long> selected) {
        if (selected.isEmpty()) return base;
        var groups = new ArrayList<>(base.groups);
        var extraStorage = new HashMap<ResourceId, Quantity>();
        var capacity = new HashMap<>(base.recipeCapacity);
        var continuous = new HashMap<>(base.continuous);
        var discrete = new HashMap<>(base.discrete);
        for (var key : selected.keySet().stream().sorted().toList()) {
            var type = definitions.get(key.type());
            long count = selected.get(key);
            var units = Quantity.of(count);
            type.addExtraction(groups, count);
            type.storage().forEach((resource, q) -> extraStorage.merge(resource, q.multiply(units), Quantity::add));
            type.recipeCapacity().forEach((recipe, q) -> capacity.merge(recipe, q.multiply(units), Quantity::add));
            type.hourlyUpkeep().forEach((resource, q) -> {
                var target = catalog.settlementOf(resource) == Settlement.DISCRETE ? discrete : continuous;
                if (!q.equals(ZERO)) target.merge(resource, q.multiply(units), Quantity::add);
            });
        }
        var pooled = Extraction.coalesce(groups);
        return new Contributions(pooled, Extraction.poolRates(catalog, pooled), base.storage.change(Map.of(), extraStorage),
                capacity, continuous, discrete);
    }

    private FlowRates trialFlows(Contributions supplying, Map<ResourceId, Quantity> claims, Stock balance,
                            List<RecipePool> funded) {
        return flowRates(supplying, claims, balance, supplyingPools(supplying, funded));
    }

    private List<RecipePool> supplyingPools(Contributions supplying, List<RecipePool> funded) {
        var pools = new ArrayList<RecipePool>();
        for (int i = 0; i < basePools.size(); i++) {
            var base = basePools.get(i);
            String id = base.recipe().id();
            Quantity capacity = base.operationsPerHour().add(supplying.recipeCapacity.getOrDefault(id, ZERO));
            pools.add(new RecipePool(base.recipe(), capacity, funded.get(i).fundedProgress()));
        }
        return pools;
    }

    private FlowRates flowRates(Contributions supplying, Map<ResourceId, Quantity> claims, Stock balance,
                                List<RecipePool> pools) {
        var storage = supplying.storage;
        Stock retained = balance.charge(storage.excess(balance, catalog)).orElseThrow();
        return FlowRates.calculate(retained, storage, supplying.rates, pools, recipes, claims, residentDemand, allocation);
    }
}
