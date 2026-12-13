package de.bwoester.coldfrontier.economycore.simulation;

import de.bwoester.coldfrontier.economycore.catalog.ResourceCatalog;
import de.bwoester.coldfrontier.economycore.catalog.ResourceCatalog.ResourceId;
import de.bwoester.coldfrontier.economycore.production.Extraction;
import de.bwoester.coldfrontier.economycore.production.Recipe;
import de.bwoester.coldfrontier.economycore.production.RecipePool;
import de.bwoester.coldfrontier.economycore.quantity.Quantity;
import de.bwoester.coldfrontier.economycore.simulation.ColonySimulation.*;
import de.bwoester.coldfrontier.economycore.stock.Stock;
import de.bwoester.coldfrontier.economycore.stock.Storage;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static de.bwoester.coldfrontier.economycore.catalog.ResourceCatalog.*;
import static de.bwoester.coldfrontier.economycore.quantity.Quantity.*;
import static org.junit.jupiter.api.Assertions.*;

class SharedInputTest {
    private static final Instant START = Instant.EPOCH;
    private static final Duration HOUR = Duration.ofHours(1);
    private static final ResourceCatalog CATALOG = coldFrontier();
    private static final Quantity ONE = of(1);
    private final ColonySimulation sim = new ColonySimulation();

    private static RecipePool pool(String id, Map<ResourceId, Quantity> inputs, ResourceId output) {
        return new RecipePool(new Recipe(id, inputs, Map.of(output, ONE)), of(2));
    }

    @Test
    void wholeColonyUsesOneSupplyRegardlessOfInputNameOrOrder() {
        for (var input : List.of(ENERGY, new ResourceId("steam"))) {
            var modes = new HashMap<>(CATALOG.resources());
            modes.put(input, Settlement.CONTINUOUS);
            var catalog = new ResourceCatalog(modes);
            var water = pool("pump", Map.of(ICE, ONE, input, ONE), WATER);
            var iron = pool("mill", Map.of(input, ONE), IRON);
            var supply = List.of(new Extraction(input, 1, of(4)));
            var stock = new Stock(Map.of(ICE, of(100)));
            var pair = List.of(water, iron);
            for (var order : List.of(pair, pair.reversed())) {
                var opening = sim.open(START, stock, supply, order, catalog);
                var result = sim.advance(opening.state(), HOUR, catalog, List.of());
                assertEquals(Map.of(ICE, of(97), WATER, of(2), IRON, of(2)), result.state().stock().balances());
                assertEquals(Map.of(input, of(4)), result.grossExtraction());
                assertEquals(of(2), result.recipes().get("pump").consumed().get(input));
                assertEquals(of(2), result.recipes().get("mill").consumed().get(input));
                assertTrue(result.storageLoss().isEmpty());

                var blocked = sim.open(START, stock, new Storage(Map.of(input, ZERO)), supply, order, catalog);
                var idle = sim.advance(blocked.state(), HOUR, catalog, List.of());
                assertEquals(Map.of(input, of(4)), idle.storageLoss());
                assertEquals(Map.of(ICE, of(99)), idle.state().stock().balances());
                assertTrue(idle.recipes().isEmpty());
                assertTrue(idle.state().pools().stream().allMatch(p -> p.fundedProgress().equals(Optional.of(ZERO))));
            }
            var same = sim.open(START, stock, supply, List.of(water, water), catalog);
            assertEquals(1, same.state().pools().size());
            assertEquals(of(4), sim.advance(same.state(), HOUR, catalog, List.of()).state().stock().available(WATER));
        }
    }

    @Test
    void onlyNetSurplusOverflowsAndAnUnfundedPoolDoesNotReserveAnInput() {
        var pools = List.of(pool("a", Map.of(ENERGY, ONE, ICE, ONE), WATER), pool("b", Map.of(ENERGY, ONE), IRON));
        var full = sim.open(START, new Stock(Map.of(ICE, of(2), ENERGY, ONE)), new Storage(Map.of(ENERGY, ONE)),
                List.of(new Extraction(ENERGY, 1, of(6))), pools, CATALOG);
        var result = sim.advance(full.state(), HOUR, CATALOG, List.of());
        assertEquals(Map.of(ENERGY, of(2)), result.storageLoss());
        assertEquals(Map.of(ENERGY, ONE, WATER, of(2), IRON, of(2)), result.state().stock().balances());

        var noIce = sim.open(START, new Stock(Map.of()), List.of(new Extraction(ENERGY, 1, of(2))), pools, CATALOG);
        assertEquals(Map.of(IRON, of(2)), sim.advance(noIce.state(), HOUR, CATALOG, List.of()).state().stock().balances());
    }

    @Test
    void interruptedBillsResumeExactlyOnceAndRefundNothing() {
        var pools = List.of(pool("a", Map.of(ENERGY, of(2), ICE, ONE), WATER),
                pool("b", Map.of(ENERGY, ONE, IRON, ONE), STEEL));
        var opening = sim.open(START, new Stock(Map.of(ENERGY, of(3, 2), ICE, of(2), IRON, of(2))),
                List.of(), pools, CATALOG);
        var paused = sim.advance(opening.state(), Duration.ofMinutes(15), CATALOG, List.of());
        assertEquals(Map.of(ICE, ONE, IRON, ONE, WATER, of(1, 2)), paused.state().stock().balances());
        for (var pool : paused.state().pools()) assertEquals(Optional.of(of(1, 2)), pool.fundedProgress());
        var refill = new Supply(START.plusSeconds(2700), ENERGY, of(3, 2));
        var resumed = new ColonySimulation().advance(paused.state(), refill.effectiveAt(), CATALOG, List.of(refill));
        assertTrue(resumed.recipes().isEmpty());
        var end = sim.advance(resumed.state(), START.plusSeconds(3600), CATALOG, List.of());
        assertEquals(Map.of(WATER, ONE, STEEL, ONE), end.state().stock().balances());
        assertEquals(Map.of(ICE, ONE, ENERGY, ONE), end.recipes().get("a").consumed());
        assertEquals(Map.of(IRON, ONE, ENERGY, of(1, 2)), end.recipes().get("b").consumed());
        for (var pool : end.state().pools()) assertEquals(Optional.of(ZERO), pool.fundedProgress());
        assertEquals(sim.advance(opening.state(), HOUR, CATALOG, List.of(refill)).state(), end.state());
    }

    @Test
    void remainingStockIsRepricedAtTheFirstOfTwoDepletions() {
        var pools = List.of(pool("both", Map.of(ENERGY, ONE, WATER, ONE), IRON),
                pool("energy", Map.of(ENERGY, ONE), STEEL));
        for (var energy : List.of(ONE, of(2))) {
            var opening = sim.open(START, new Stock(Map.of(ENERGY, energy, WATER, of(1, 2))), List.of(), pools, CATALOG);
            var direct = sim.advance(opening.state(), HOUR, CATALOG, List.of());
            // Water runs out at 15 min. Energy runs out then too, or at 45 min once only B runs.
            assertEquals(of(1, 2), direct.recipes().get("both").consumed().get(ENERGY));
            assertEquals(energy.subtract(of(1, 2)), direct.recipes().get("energy").consumed().get(ENERGY));
            var state = opening.state();
            for (long nanos : List.of(7L, 899999999999L, 900000000000L, 900000000001L, 2700000000000L, 3600000000000L)) {
                state = new ColonySimulation().advance(state, START.plusNanos(nanos), CATALOG, List.of()).state();
                var repeat = sim.advance(state, Duration.ZERO, CATALOG, List.of());
                assertEquals(state, repeat.state());
                assertTrue(repeat.recipes().isEmpty());
            }
            assertEquals(direct.state(), state);
        }
    }

    @Test
    void residentsAndCoolingTakeWaterBeforeBothOrdinaryConsumers() {
        var pools = List.of(pool("a", Map.of(WATER, ONE), IRON), pool("b", Map.of(WATER, ONE), STEEL));
        var cooling = new Upkeep.Facility("cooling", Map.of(WATER, ONE), List.of(), Map.of(), Map.of());
        var service = new ColonySimulation(d -> new Upkeep.Proposal(Set.of(), List.of()));
        for (int supply : List.of(3, 5)) {
            var start = service.openOperating(START, new Stock(Map.of()), Storage.UNLIMITED,
                    List.of(new Extraction(WATER, 1, of(supply))), pools, CATALOG, Map.of(), new Residents(200),
                    List.of(cooling));
            var end = service.advance(start.state(), HOUR, CATALOG, List.of());
            assertEquals(supply == 3 ? of(3) : of(4), end.drinkingWater().served());
            assertEquals(supply == 3 ? ONE : ZERO, end.drinkingWater().unmet());
            assertEquals(supply == 3 ? Map.of() : Map.of(WATER, ONE), end.upkeep().continuousPaid());
            assertTrue(end.recipes().isEmpty());
        }
    }

    @Test
    void invalidStrategiesCannotCommitMissingExcessiveOrUnfundedRates() {
        var pools = List.of(pool("a", Map.of(ENERGY, ONE), IRON), pool("b", Map.of(ENERGY, ONE), STEEL));
        for (var bad : List.of(Map.of("a", ONE), Map.of("a", of(2), "b", ZERO),
                Map.of("a", ONE, "b", ONE), Map.of("a", ZERO, "b", ZERO))) {
            var service = new ColonySimulation(d -> fail(), Upkeep.Recovery.EVERY_EIGHT_HOURS,
                    w -> {}, (requests, budgets) -> bad);
            assertThrows(IllegalArgumentException.class, () -> service.open(START, new Stock(Map.of()),
                    List.of(new Extraction(ENERGY, 1, of(2))), pools, CATALOG));
        }
    }
}
