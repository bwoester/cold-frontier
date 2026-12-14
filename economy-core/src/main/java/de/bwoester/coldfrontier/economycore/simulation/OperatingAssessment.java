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
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;

import static de.bwoester.coldfrontier.economycore.quantity.Quantity.ZERO;

/** Immutable boundary inputs. Trials project the same funding, capacity and flows that a successful commit uses. */
record OperatingAssessment(ResourceCatalog catalog, Map<String, Upkeep.Candidate> candidates,
                           Upkeep.Facility completed, Stock stock, Map<ResourceId, Quantity> coverage, Quantity residentDemand,
                           List<Extraction> baseGroups, Storage baseStorage, List<RecipePool> basePools,
                           Map<String, RecipeWork> recipes, RecipeAllocation allocation) {
    record Plan(Stock stock, Storage storage, List<Extraction> groups, Map<ResourceId, Quantity> rates,
                List<RecipePool> pools, Map<String, Map<ResourceId, Quantity>> recipeBills,
                Map<ResourceId, Quantity> renewals, Map<ResourceId, Quantity> continuous,
                Map<ResourceId, Quantity> discrete, FlowRates flows) {}

    /** Optional diagnostics. A prefix can require both a direct and a recipe-aware flow calculation. */
    enum Work { BOUNDARY, RETRY_SCANNED, ASSESSMENT, RECOVERY_CLAIM, COMPLETION_CLAIM, FLOW }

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
        var selected = proposal.operating();
        if (!candidates.keySet().containsAll(selected)) return Optional.empty();
        var baseline = new HashSet<>(selected);
        for (String id : proposal.restartOrder()) {
            if (!baseline.remove(id) || candidates.get(id).eligibility() != Upkeep.Eligibility.RECOVERY_DUE) {
                return Optional.empty();
            }
        }
        if (baseline.stream().anyMatch(id -> candidates.get(id).eligibility() == Upkeep.Eligibility.RECOVERY_DUE)) {
            return Optional.empty();
        }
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
        if (completed != null && baseline.contains(completed.id())) {
            var incumbents = new HashSet<>(baseline);
            incumbents.remove(completed.id());
            if (!canSupplyCompletion(incumbents, independent, supplying.continuous, balance, pools, observer)) {
                return Optional.empty();
            }
        }
        if (!admitsRestarts(proposal.restartOrder(), supplying, balance, admissionPools, observer)) return Optional.empty();
        observer.accept(Work.FLOW);
        var flows = flowRates(all, all.continuous, balance, pools);
        return Optional.of(new Plan(balance, all.storage, all.groups, all.rates, pools,
                bills, renewals, all.continuous, all.discrete, flows));
    }

    /** Reserve the retained upkeep and test the starter before adding its effects. A shortfall
     * only on the receiving side of a handoff may be covered by the final operating proposal. */
    private boolean canSupplyCompletion(Set<String> incumbents, Contributions independent,
                                        Map<ResourceId, Quantity> claims, Stock balance, List<RecipePool> funded,
                                        Consumer<Work> observer) {
        var required = continuousUpkeep(completed).keySet();
        if (required.isEmpty()) return true;
        while (true) {
            observer.accept(Work.COMPLETION_CLAIM);
            var before = contributions(independent, incumbents);
            observer.accept(Work.FLOW);
            var missing = trialFlows(before, claims, balance, funded).shortages();
            if (!Collections.disjoint(required, missing)) return false;
            // An incumbent losing its own supply cannot seed the replacement. Remove all affected
            // contributions together. Claims stay fixed and no alternative ordering is tried.
            if (missing.isEmpty() || !incumbents.removeIf(id ->
                    !Collections.disjoint(continuousUpkeep(candidates.get(id).facility()).keySet(), missing))) return true;
        }
    }

    /** One boundary budget. Earlier retries add claims, never extraction or recipe capacity. */
    private boolean admitsRestarts(List<String> order, Contributions baseline, Stock balance,
                                   List<RecipePool> pools, Consumer<Work> observer) {
        if (order.isEmpty()) return true;
        var claims = new HashMap<>(baseline.continuous);
        var retained = balance.charge(baseline.storage.excess(balance, catalog)).orElseThrow();
        for (String id : order) {
            observer.accept(Work.RECOVERY_CLAIM);
            continuousUpkeep(candidates.get(id).facility()).forEach((resource, q) -> claims.merge(resource, q, Quantity::add));
            // A sufficient check only. Direct claims precede recipe draws, including residents'
            // first claim on water. Work can add supply but cannot invalidate covered upkeep.
            // If any claim needs production, evaluate the actual admission pools below.
            if (!pools.isEmpty()) {
                observer.accept(Work.FLOW);
                if (FlowRates.calculate(retained, baseline.storage, baseline.rates, List.of(),
                        recipes, claims, residentDemand, allocation).supported()) continue;
            }
            observer.accept(Work.FLOW);
            if (!FlowRates.calculate(retained, baseline.storage, baseline.rates, pools, recipes, claims, residentDemand, allocation)
                    .supported()) return false;
        }
        return true;
    }

    private Map<ResourceId, Quantity> continuousUpkeep(Upkeep.Facility facility) {
        var claim = new HashMap<ResourceId, Quantity>();
        facility.hourlyUpkeep().forEach((id, amount) -> {
            if (!amount.equals(ZERO) && catalog.settlementOf(id) == Settlement.CONTINUOUS) claim.put(id, amount);
        });
        return claim;
    }

    private record Contributions(List<Extraction> groups, Map<ResourceId, Quantity> rates, Storage storage,
                                 Map<String, Quantity> recipeCapacity, Map<ResourceId, Quantity> continuous,
                                 Map<ResourceId, Quantity> discrete) {}

    private Contributions contributions(Contributions base, Set<String> selected) {
        if (selected.isEmpty()) return base;
        var groups = new ArrayList<>(base.groups);
        var extraStorage = new HashMap<ResourceId, Quantity>();
        var capacity = new HashMap<>(base.recipeCapacity);
        var continuous = new HashMap<>(base.continuous);
        var discrete = new HashMap<>(base.discrete);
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
