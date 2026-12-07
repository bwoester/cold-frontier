package de.bwoester.coldfrontier.economycore.simulation;

import de.bwoester.coldfrontier.economycore.catalog.ResourceCatalog;
import de.bwoester.coldfrontier.economycore.catalog.ResourceCatalog.ResourceId;
import de.bwoester.coldfrontier.economycore.catalog.ResourceCatalog.Settlement;
import de.bwoester.coldfrontier.economycore.production.RecipePool;
import de.bwoester.coldfrontier.economycore.production.RecipeWork;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static de.bwoester.coldfrontier.economycore.quantity.Quantity.ZERO;

/** Resource dependencies for a single proposed selection, after discrete funding is fixed. */
final class StartupDependencies {
    private final Map<ResourceId, List<ResourceId>> neighbors = new HashMap<>();

    static List<Set<String>> groups(Set<String> suppliers, Map<String, Upkeep.Candidate> candidates,
                                    ResourceCatalog catalog, List<RecipePool> funded, Map<String, RecipeWork> recipes) {
        // Even a recipe with independent capacity can transmit a change in one flow to another.
        var graph = new StartupDependencies();
        var recipeAnchors = new HashMap<String, ResourceId>();
        for (var pool : funded) {
            if (pool.fundedProgress().isEmpty() || pool.operationsPerHour().equals(ZERO)) continue;
            String id = pool.recipe().id();
            var work = recipes.get(id);
            var flows = new HashSet<>(work.continuousInputs());
            flows.addAll(work.continuousProducts());
            if (!flows.isEmpty()) recipeAnchors.put(id, graph.connect(flows));
        }

        var members = new LinkedHashMap<ResourceId, List<String>>();
        for (String id : suppliers.stream().sorted().toList()) {
            var facility = candidates.get(id).facility();
            var flows = new HashSet<ResourceId>();
            facility.hourlyUpkeep().forEach((resource, rate) -> {
                if (!rate.equals(ZERO)) flows.add(resource);
            });
            facility.storage().forEach((resource, space) -> {
                if (!space.equals(ZERO)) flows.add(resource);
            });
            for (var extraction : facility.extraction()) {
                if (!extraction.hourlyRatePerExtractor().equals(ZERO)) flows.add(extraction.resource());
            }
            facility.recipeCapacity().forEach((recipe, capacity) -> {
                var anchor = recipeAnchors.get(recipe);
                if (anchor != null && !capacity.equals(ZERO)) flows.add(anchor);
            });
            flows.removeIf(resource -> catalog.settlementOf(resource) == Settlement.DISCRETE);
            // Each supplier here has at least one positive continuous upkeep claim.
            members.computeIfAbsent(graph.connect(flows), ignored -> new ArrayList<>()).add(id);
        }

        return graph.components(members);
    }

    private List<Set<String>> components(Map<ResourceId, List<String>> members) {
        var result = new ArrayList<Set<String>>();
        var visited = new HashSet<ResourceId>();
        for (ResourceId start : members.keySet()) {
            if (!visited.add(start)) continue;
            var group = new HashSet<String>();
            var queue = new ArrayDeque<ResourceId>();
            queue.add(start);
            while (!queue.isEmpty()) {
                var resource = queue.remove();
                group.addAll(members.getOrDefault(resource, List.of()));
                for (var other : neighbors.getOrDefault(resource, List.of())) {
                    if (visited.add(other)) queue.add(other);
                }
            }
            result.add(group);
        }
        return result;
    }

    /** A star connects the resources of a facility or funded recipe using linear space. */
    private ResourceId connect(Set<ResourceId> resources) {
        var ids = resources.iterator();
        var anchor = ids.next();
        while (ids.hasNext()) {
            var other = ids.next();
            neighbors.computeIfAbsent(anchor, ignored -> new ArrayList<>()).add(other);
            neighbors.computeIfAbsent(other, ignored -> new ArrayList<>()).add(anchor);
        }
        return anchor;
    }
}
