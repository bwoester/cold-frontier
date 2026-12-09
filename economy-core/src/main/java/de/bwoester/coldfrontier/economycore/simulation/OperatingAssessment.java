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
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;

import static de.bwoester.coldfrontier.economycore.catalog.ResourceCatalog.WATER;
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

    enum Work { ASSESSMENT, RECOVERY_CLAIM, STARTUP_SUBSET }

    Optional<Plan> assess(Upkeep.Proposal proposal, Consumer<Work> observer) {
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
        var flows = flowRates(all, all.continuous, balance, pools);
        if (!flows.supported()) return Optional.empty();
        var supplying = proposal.restartOrder().isEmpty() ? all : contributions(independent, baseline);
        var admissionPools = proposal.restartOrder().isEmpty() ? pools : supplyingPools(supplying, pools);
        if (!startupSupported(baseline, independent, supplying.continuous, balance, admissionPools,
                () -> observer.accept(Work.STARTUP_SUBSET))) return Optional.empty();
        if (!admitsRestarts(proposal.restartOrder(), supplying, balance, admissionPools, observer)) return Optional.empty();
        return Optional.of(new Plan(balance, all.storage, all.groups, all.rates, pools,
                bills, renewals, all.continuous, all.discrete, flows));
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
            if (!FlowRates.calculate(retained, baseline.storage, baseline.rates, pools, recipes, claims, residentDemand)
                    .supported()) return false;
        }
        return true;
    }

    private boolean startupSupported(Set<String> selected, Contributions independent, Map<ResourceId, Quantity> upkeep,
                                     Stock balance, List<RecipePool> funded, Runnable onSearchState) {
        if (selected.stream().allMatch(id -> candidates.get(id).eligibility() == Upkeep.Eligibility.OPERATING)) {
            return true;
        }
        var covered = independentlyCoveredResources(independent, upkeep, funded);
        // Pure consumers can join after supply is established. The final flow check includes them.
        var ready = new HashSet<String>();
        var suppliers = new HashSet<String>();
        for (String id : selected) {
            var facility = candidates.get(id).facility();
            if (facility.extraction().isEmpty() && facility.recipeCapacity().isEmpty() && facility.storage().isEmpty()) {
                continue;
            }
            if (covered.containsAll(continuousUpkeep(facility).keySet())) ready.add(id);
            else suppliers.add(id);
        }
        if (suppliers.stream().allMatch(id -> candidates.get(id).eligibility() == Upkeep.Eligibility.OPERATING)) {
            return true;
        }
        // Keep the certified suppliers' actual demand and output in every remaining trial.
        var fixed = contributions(independent, ready);
        var groups = StartupDependencies.groups(suppliers, candidates, catalog, funded, recipes);
        for (var group : groups) {
            if (!canStartGroup(group, fixed, balance, funded, onSearchState)) return false;
        }
        return true;
    }

    /** Bound every possible draw before admitting a supplier without searching its startup order. */
    private Set<ResourceId> independentlyCoveredResources(Contributions independent, Map<ResourceId, Quantity> upkeep,
                                                         List<RecipePool> funded) {
        var maximumDraw = new HashMap<>(upkeep);
        maximumDraw.merge(WATER, residentDemand, Quantity::add);
        for (var pool : funded) {
            if (pool.fundedProgress().isEmpty()) continue;
            var recipe = pool.recipe();
            for (var resource : recipes.get(recipe.id()).continuousInputs()) {
                var draw = pool.operationsPerHour().multiply(recipe.inputs().get(resource));
                maximumDraw.merge(resource, draw, Quantity::add);
            }
        }
        var covered = new HashSet<ResourceId>();
        for (var item : maximumDraw.entrySet()) {
            var id = item.getKey();
            // Count only pre-existing independent inflow through usable storage. Even reserving
            // all selected upkeep and full recipe draw leaves this resource covered at every startup step.
            if (independent.storage.permitsFlow(id)
                    && independent.rates.getOrDefault(id, ZERO).compareTo(item.getValue()) >= 0) {
                covered.add(id);
            }
        }
        return covered;
    }

    private boolean canStartGroup(Set<String> suppliers, Contributions fixed, Stock balance,
                                  List<RecipePool> funded, Runnable onSearchState) {
        var established = new HashSet<String>();
        var pending = new HashSet<String>();
        for (String id : suppliers) {
            if (candidates.get(id).eligibility() == Upkeep.Eligibility.OPERATING) established.add(id);
            else pending.add(id);
        }
        // Certify whole layers for independent facilities and one-way chains. If even one
        // facility alone cannot start, try the other candidates before using its output.
        while (!pending.isEmpty()) {
            var available = contributions(fixed, established);
            var next = new HashSet<String>();
            for (String id : pending) {
                var claim = continuousUpkeep(candidates.get(id).facility());
                if (trialFlows(available, claim, balance, funded).supported()) next.add(id);
            }
            if (next.isEmpty()) return false;
            established.addAll(next);
            var aggregate = contributions(fixed, established).continuous;
            if (!trialFlows(available, aggregate, balance, funded).supported()) {
                // Individual trials may share the same seed. Verify an actual ordering.
                return canStart(suppliers, fixed, balance, funded, new HashSet<>(), onSearchState);
            }
            pending.removeAll(next);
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

    /**
     * Look for a causal order within this one selection. Removing the last starter's output
     * must still leave its entire upkeep and the earlier suppliers' upkeep payable. The
     * remaining set must itself have a startup witness. An already operating set can continue
     * on its established flows. No trial spends stock or changes the final funding priority.
     */
    private boolean canStart(Set<String> suppliers, Contributions fixed, Stock balance, List<RecipePool> funded,
                             Set<Set<String>> visited, Runnable onSearchState) {
        if (!visited.add(suppliers)) return false;
        onSearchState.run();
        if (suppliers.stream().allMatch(id -> candidates.get(id).eligibility() == Upkeep.Eligibility.OPERATING)) {
            return true;
        }
        var demand = contributions(fixed, suppliers).continuous;
        var established = new HashSet<>(suppliers);
        established.removeIf(id -> candidates.get(id).eligibility() != Upkeep.Eligibility.OPERATING);
        if (trialFlows(contributions(fixed, established), demand, balance, funded).supported()) return true;

        for (String last : suppliers) {
            var earlier = new HashSet<>(suppliers);
            earlier.remove(last);
            if (trialFlows(contributions(fixed, earlier), demand, balance, funded).supported()
                    && canStart(earlier, fixed, balance, funded, visited, onSearchState)) return true;
        }
        return false;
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
        return FlowRates.calculate(retained, storage, supplying.rates, pools, recipes, claims, residentDemand);
    }
}
