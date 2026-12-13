package de.bwoester.coldfrontier.economycore.simulation;

import de.bwoester.coldfrontier.economycore.catalog.ResourceCatalog.ResourceId;
import de.bwoester.coldfrontier.economycore.quantity.Quantity;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Random;

import static de.bwoester.coldfrontier.economycore.catalog.ResourceCatalog.*;
import static de.bwoester.coldfrontier.economycore.quantity.Quantity.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RecipeAllocationTest {
    @Test
    void bothWaterUsersFreezeTogetherAndReleaseEnergyToTheThirdPool() {
        var requests = Map.of("a", Map.of(ENERGY, of(20), WATER, of(10)),
                "b", Map.of(ENERGY, of(20), WATER, of(20)), "c", Map.of(ENERGY, of(20)));
        // At most 10/30 of every row fits. The third can then use the remaining 10/20.
        assertEquals(Map.of("a", of(1, 3), "b", of(1, 3), "c", of(5, 6)),
                RecipeAllocation.progressive(requests, Map.of(ENERGY, of(30), WATER, of(10))));
        assertEquals(Map.of("a", of(1, 2), "b", of(1, 2), "c", of(1, 2)),
                RecipeAllocation.progressive(requests, Map.of(ENERGY, of(30), WATER, of(15))));
        assertEquals(Map.of("a", ZERO, "b", ZERO, "c", of(1)),
                RecipeAllocation.progressive(requests, Map.of(ENERGY, of(30), WATER, ZERO)));
    }

    @Test
    void simultaneousLimitsThenTwoSuccessiveBottlenecksAndAnIndependentGroup() {
        var six = of(6);
        var requests = Map.of("a", Map.of(ENERGY, six, WATER, six), "b", Map.of(IRON, six, STEEL, six),
                "c", Map.of(WATER, six, STEEL, six), "d", Map.of(STEEL, six), "e", Map.of(ICE, of(7)));
        // a and b each use one. c has 4 - 1 left and d has 9 - 1 - 3.
        assertEquals(Map.of("a", of(1, 6), "b", of(1, 6), "c", of(1, 2), "d", of(5, 6), "e", of(1)),
                RecipeAllocation.progressive(requests,
                        Map.of(ENERGY, of(1), IRON, of(1), WATER, of(4), STEEL, of(9), ICE, of(8))));
    }

    @Test
    void seededPermutationsPreserveAFeasibleMaxMinCertificate() {
        var random = new Random(130);
        for (int sample = 0; sample < 100; sample++) {
            var requests = new LinkedHashMap<String, Map<ResourceId, Quantity>>();
            var budgets = new LinkedHashMap<ResourceId, Quantity>();
            for (int i = 0; i < 5; i++) budgets.put(new ResourceId("input" + i), of(random.nextInt(20), 3));
            for (int i = 0; i < 8; i++) {
                var row = new LinkedHashMap<ResourceId, Quantity>();
                for (var input : budgets.keySet()) {
                    if (random.nextBoolean()) row.put(input, of(1 + random.nextInt(9), 4));
                }
                requests.put("row" + i, row);
            }
            var shares = RecipeAllocation.progressive(requests, budgets);
            var ids = new ArrayList<>(requests.keySet());
            Collections.shuffle(ids, random);
            var reordered = new LinkedHashMap<String, Map<ResourceId, Quantity>>();
            for (var id : ids) reordered.put(id, new LinkedHashMap<>(requests.get(id)).reversed());
            assertEquals(shares, RecipeAllocation.progressive(reordered, budgets.reversed()));

            // Independent characterization: every throttled row uses a saturated resource
            // on which no other user has greater utilization. Raising it would hurt a peer
            // at or below its level.
            var used = new LinkedHashMap<ResourceId, Quantity>();
            var highest = new LinkedHashMap<ResourceId, Quantity>();
            requests.forEach((id, row) -> row.forEach((input, amount) -> {
                used.merge(input, amount.multiply(shares.get(id)), Quantity::add);
                highest.merge(input, shares.get(id), (x, y) -> x.compareTo(y) >= 0 ? x : y);
            }));
            used.forEach((input, amount) -> assertTrue(amount.compareTo(budgets.get(input)) <= 0));
            shares.forEach((id, fraction) -> {
                assertTrue(fraction.compareTo(of(1)) <= 0);
                if (!fraction.equals(of(1))) assertTrue(requests.get(id).keySet().stream().anyMatch(input ->
                        used.get(input).equals(budgets.get(input)) && fraction.equals(highest.get(input))));
            });
        }
    }
}
