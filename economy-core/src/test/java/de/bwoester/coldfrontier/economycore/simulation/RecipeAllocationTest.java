package de.bwoester.coldfrontier.economycore.simulation;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static de.bwoester.coldfrontier.economycore.catalog.ResourceCatalog.*;
import static de.bwoester.coldfrontier.economycore.quantity.Quantity.*;
import static org.junit.jupiter.api.Assertions.assertEquals;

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
}
