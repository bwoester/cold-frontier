package de.bwoester.coldfrontier.economycore.simulation;

import de.bwoester.coldfrontier.economycore.catalog.ResourceCatalog;
import de.bwoester.coldfrontier.economycore.catalog.ResourceCatalog.ResourceId;
import de.bwoester.coldfrontier.economycore.production.Deposit;
import de.bwoester.coldfrontier.economycore.production.Extraction;
import de.bwoester.coldfrontier.economycore.production.Recipe;
import de.bwoester.coldfrontier.economycore.production.RecipePool;
import de.bwoester.coldfrontier.economycore.quantity.Quantity;
import de.bwoester.coldfrontier.economycore.simulation.ColonySimulation.*;
import de.bwoester.coldfrontier.economycore.stock.Stock;
import de.bwoester.coldfrontier.economycore.stock.Storage;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static de.bwoester.coldfrontier.economycore.quantity.Quantity.ZERO;
import static de.bwoester.coldfrontier.economycore.quantity.Quantity.of;
import static org.junit.jupiter.api.Assertions.*;

class DepositSimulationTest {
    private static final ResourceCatalog CATALOG = ResourceCatalog.coldFrontier();
    private static final ResourceId ICE = ResourceCatalog.ICE, WATER = new ResourceId("water"),
            PELLET = new ResourceId("pellet");
    private static final Instant START = Instant.EPOCH;
    private static final Quantity ONE = of(1);
    private final ColonySimulation simulation = new ColonySimulation();

    private Deposit ice() {
        return new Deposit(new Deposit.Parameters(of(4), ONE, of(5, 2)), of(4));
    }

    @Test
    void forecastAcrossFloorFundsAtTheFirstAffordableInstantInsideALongAdvance() {
        var pool = new RecipePool(new Recipe("melt", Map.of(ICE, of(2)), Map.of(WATER, ONE)), of(60));
        var state = simulation.open(START, new Stock(Map.of()), Storage.UNLIMITED,
                List.of(new Extraction(ICE, 1, of(16))), List.of(pool), CATALOG, Map.of(ICE, ice())).state();
        // 1.5 units by minute 9. The next 0.5 takes 288 seconds at 25/4 per hour.
        var result = simulation.advance(state, START.plusSeconds(858), CATALOG, List.of());
        assertEquals(Optional.of(of(1, 2)), result.state().pools().getFirst().fundedProgress());
        assertEquals(Map.of(WATER, of(1, 2)), result.state().stock().balances());
        assertEquals(Map.of(ICE, of(2)), result.recipes().get("melt").consumed());
        assertEquals(Map.of(ICE, of(3, 2)), result.depositDebits());
    }

    @Test
    void shutdownFreezesReserveAndCarryAndOnlyEarnedWorkDebitsTheDeposit() {
        var group = new Extraction(ICE, 2, of(8));
        var opening = simulation.open(START, new Stock(Map.of()), Storage.UNLIMITED, List.of(group), List.of(),
                CATALOG, Map.of(ICE, ice())).state();
        // After 100 s, exposure = 4/9, reserve = 18/5, and 2/5 of the first unit has been earned.
        Instant stop = START.plusSeconds(100);
        Instant restart = START.plusSeconds(3700);
        var shutdown = new Shutdown(stop, group);
        var delivery = new Delivery("cargo", restart, Map.of(ICE, of(3)));
        var activation = new Activation(restart, group);
        var stopped = simulation.advance(opening, stop, CATALOG, List.of(shutdown));
        assertEquals(Map.of(ICE, of(2, 5)), stopped.depositDebits());
        assertEquals(Map.of(ICE, of(2, 5)), stopped.state().remainder());
        assertEquals(of(18, 5), stopped.state().deposits().get(ICE).remaining());
        assertTrue(stopped.grossExtraction().isEmpty());
        var idle = simulation.advance(stopped.state(), restart, CATALOG, List.of(activation, delivery));
        assertEquals(stopped.state().deposits(), idle.state().deposits());
        assertEquals(stopped.state().remainder(), idle.state().remainder());
        assertTrue(idle.depositDebits().isEmpty());
        assertTrue(idle.grossExtraction().isEmpty());
        var resumed = simulation.advance(idle.state(), restart.plusSeconds(200), CATALOG, List.of());
        var direct = simulation.advance(opening, restart.plusSeconds(200), CATALOG, List.of(shutdown, activation, delivery));
        assertEquals(direct.state(), resumed.state());
        assertEquals(Map.of(ICE, ONE), direct.depositDebits());
        assertEquals(Map.of(ICE, ONE), direct.grossExtraction());
        assertEquals(Map.of(ICE, of(4)), direct.state().stock().balances());
        assertTrue(direct.state().remainder().isEmpty());
        assertThrows(IllegalArgumentException.class, () -> simulation.advance(stopped.state(), restart, CATALOG,
                List.of(new Shutdown(restart, group))));
    }

    @Test
    void zeroFloorCannotFundTheFinalUnitAtAFiniteTime() {
        var catalog = new ResourceCatalog(Map.of(PELLET, ResourceCatalog.Settlement.DISCRETE,
                WATER, ResourceCatalog.Settlement.CONTINUOUS));
        var reserve = new Deposit(new Deposit.Parameters(of(4), of(2), ZERO), ONE);
        var pool = new RecipePool(new Recipe("process", Map.of(PELLET, ONE), Map.of(WATER, ONE)), ONE);
        var state = simulation.open(START, new Stock(Map.of()), Storage.UNLIMITED, List.of(new Extraction(PELLET, 1, of(8))),
                List.of(pool), catalog, Map.of(PELLET, reserve)).state();
        // Reciprocal reserve grows from 1 to 2 in one hour, even with no whole credit.
        var result = simulation.advance(state, START.plusSeconds(3600), catalog, List.of());
        assertEquals(of(1, 2), result.state().deposits().get(PELLET).remaining());
        assertEquals(Map.of(PELLET, of(1, 2)), result.depositDebits());
        assertEquals(result.depositDebits(), result.state().remainder());
        assertTrue(result.grossExtraction().isEmpty());
        assertTrue(result.recipes().isEmpty());
    }

    @Test
    void aConfiguredContinuousResourceUsesTheSameLawAndFreezesAtItsOwnFloor() {
        var resource = new ResourceId("chemical-elements");
        var reserve = new Deposit(new Deposit.Parameters(of(4), of(2), of(3)), of(4));
        var state = simulation.open(START, new Stock(Map.of()), Storage.UNLIMITED, List.of(new Extraction(resource, 1, ONE)),
                List.of(), CATALOG, Map.of(resource, reserve)).state();
        // 2/3 hour above floor and 1/3 at 9/8 per hour.
        var result = simulation.advance(state, START.plusSeconds(3600), CATALOG, List.of());
        assertEquals(Map.of(resource, of(11, 8)), result.grossExtraction());
        assertEquals(result.grossExtraction(), result.state().stock().balances());
        assertTrue(result.state().remainder().isEmpty());
        assertEquals(Map.of(resource, ONE), result.depositDebits());
    }

    @Test
    void rejectsInvalidReserveOrUnsupportedContinuousDraw() {
        assertThrows(IllegalArgumentException.class, () -> new Deposit.Parameters(ZERO, ONE, ZERO));
        assertThrows(IllegalArgumentException.class, () -> new Deposit.Parameters(ONE, ZERO, ONE));
        assertThrows(IllegalArgumentException.class, () -> new Deposit.Parameters(ONE, ONE, of(2)));
        assertThrows(IllegalArgumentException.class, () -> new Deposit(ice().parameters(), ONE));
        assertThrows(IllegalArgumentException.class, () -> new Deposit(ice().parameters(), of(5)));
        var noFloor = new Deposit(new Deposit.Parameters(ONE, ONE, ZERO), ONE);
        assertThrows(IllegalArgumentException.class, () -> simulation.open(START, new Stock(Map.of()), Storage.UNLIMITED,
                List.of(), List.of(), CATALOG, Map.of(ICE, noFloor)));
        var consumer = new RecipePool(new Recipe("consumer", Map.of(WATER, ONE), Map.of(ICE, ONE)), ONE);
        assertThrows(IllegalArgumentException.class, () -> simulation.open(START, new Stock(Map.of()), Storage.UNLIMITED,
                List.of(), List.of(consumer), CATALOG, Map.of(WATER, ice())));
    }
}
