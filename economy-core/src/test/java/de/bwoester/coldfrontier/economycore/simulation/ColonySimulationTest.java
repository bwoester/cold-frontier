package de.bwoester.coldfrontier.economycore.simulation;

import de.bwoester.coldfrontier.economycore.catalog.ResourceCatalog;
import de.bwoester.coldfrontier.economycore.catalog.ResourceCatalog.ResourceId;
import de.bwoester.coldfrontier.economycore.catalog.ResourceCatalog.Settlement;
import de.bwoester.coldfrontier.economycore.production.Extraction;
import de.bwoester.coldfrontier.economycore.quantity.Quantity;
import de.bwoester.coldfrontier.economycore.simulation.ColonySimulation.Decision;
import de.bwoester.coldfrontier.economycore.simulation.ColonySimulation.Purchase;
import de.bwoester.coldfrontier.economycore.simulation.ColonySimulation.PurchaseOutcome;
import de.bwoester.coldfrontier.economycore.simulation.ColonySimulation.Snapshot;
import de.bwoester.coldfrontier.economycore.stock.Stock;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ColonySimulationTest {
    private static final Instant START = Instant.EPOCH;
    private static final ResourceId BRINE = new ResourceId("brine");
    private static final ResourceCatalog CATALOG = new ResourceCatalog(Map.of(BRINE, Settlement.CONTINUOUS));
    private static final Quantity ONE = Quantity.of(1);
    private final ColonySimulation simulation = new ColonySimulation();

    @Test
    void directPurchaseAndRestoredPurchaseAgreeWithExactlyOneCharge() {
        Instant second99 = START.plusSeconds(99);
        Instant second100 = START.plusSeconds(100);
        Purchase order = order("order-1", second100);
        var direct = simulation.advance(opening(), second100, CATALOG, List.of(order));
        var prefix = simulation.advance(opening(), second99, CATALOG, List.of());
        Snapshot saved = prefix.state();
        var restored = new Snapshot(saved.settledThrough(), new Stock(saved.stock().balances()), saved.extraction());
        var suffix = new ColonySimulation().advance(restored, second100, CATALOG, List.of(order));

        // 36 units/hour is 1/100 per second. The one-unit price uses all 100 seconds of production.
        assertEquals(Quantity.of(99, 100), saved.stock().available(BRINE));
        assertEquals(Map.of(BRINE, Quantity.of(99, 100)), prefix.grossExtraction());
        assertEquals(Map.of(BRINE, Quantity.of(1, 100)), suffix.grossExtraction());
        assertEquals(Map.of(BRINE, ONE), direct.grossExtraction());
        assertEquals(direct.grossExtraction().get(BRINE),
                prefix.grossExtraction().get(BRINE).add(suffix.grossExtraction().get(BRINE)));
        assertEquals(second100, direct.state().settledThrough());
        assertEquals(Quantity.ZERO, direct.state().stock().available(BRINE));
        assertEquals(direct.state(), suffix.state());
        assertTrue(prefix.purchases().isEmpty());
        assertEquals(List.of(new PurchaseOutcome(order, ONE, ONE, Decision.ACCEPTED)), direct.purchases());
        assertEquals(direct.purchases(), suffix.purchases());

        var repeat = simulation.advance(suffix.state(), Duration.ZERO, CATALOG, List.of());
        assertEquals(suffix.state(), repeat.state());
        assertTrue(repeat.grossExtraction().isEmpty());
        assertTrue(repeat.purchases().isEmpty());
    }

    @Test
    void rejectsInputsOutsideTheCompleteWindow() {
        var opening = opening();
        Instant target = START.plusSeconds(100);
        for (Instant invalid : List.of(START.minusNanos(1), START, target.plusNanos(1))) {
            assertThrows(IllegalArgumentException.class,
                    () -> simulation.advance(opening, target, CATALOG, List.of(order("outside", invalid))));
        }
        assertThrows(IllegalArgumentException.class,
                () -> simulation.advance(opening, START.minusNanos(1), CATALOG, List.of()));
        var settled = simulation.advance(opening, target, CATALOG, List.of()).state();
        assertThrows(IllegalArgumentException.class,
                () -> simulation.advance(settled, target, CATALOG, List.of(order("late", target))));
    }

    @Test
    void purchaseReadsAccruedStockAtItsOwnTimeAndSettlementContinuesToTarget() {
        Instant earlier = START.plusSeconds(100).minusNanos(1);
        Instant boundary = START.plusSeconds(100);
        Purchase tooSoon = order("too-soon", earlier);
        Purchase atBoundary = order("at-boundary", boundary);
        var result = simulation.advance(opening(), Duration.ofSeconds(101), CATALOG, List.of(atBoundary, tooSoon));

        assertEquals(List.of(
                new PurchaseOutcome(tooSoon, Quantity.of(99_999_999_999L, 100_000_000_000L),
                        Quantity.ZERO, Decision.INSUFFICIENT_STOCK),
                new PurchaseOutcome(atBoundary, ONE, ONE, Decision.ACCEPTED)), result.purchases());
        assertEquals(START.plusSeconds(101), result.state().settledThrough());
        assertEquals(Quantity.of(101, 100), result.grossExtraction().get(BRINE));
        assertEquals(Quantity.of(1, 100), result.state().stock().available(BRINE));
    }

    @Test
    void appliesPurchasesAtEqualTimesInCallerOrder() {
        Instant target = START.plusSeconds(200);
        Purchase first = order("z-first", target);
        Purchase second = order("a-second", target);
        var result = simulation.advance(opening(), target, CATALOG, List.of(first, second));

        assertEquals(List.of(
                new PurchaseOutcome(first, Quantity.of(2), ONE, Decision.ACCEPTED),
                new PurchaseOutcome(second, ONE, ONE, Decision.ACCEPTED)), result.purchases());
        assertEquals(Map.of(BRINE, Quantity.of(2)), result.grossExtraction());
        assertEquals(Quantity.ZERO, result.state().stock().available(BRINE));
    }

    @Test
    void poolsMultipleGroupsAndUsesCatalogModeRatherThanResourceName() {
        var grouped = new Snapshot(START, new Stock(Map.of()), List.of(
                new Extraction(BRINE, 1, Quantity.of(12)), new Extraction(BRINE, 2, Quantity.of(12))));
        var result = simulation.advance(grouped, Duration.ofSeconds(100), CATALOG, List.of());
        assertEquals(Map.of(BRINE, ONE), result.grossExtraction());
        var discrete = new ResourceCatalog(Map.of(BRINE, Settlement.DISCRETE));
        var halfway = simulation.advance(grouped, Duration.ofSeconds(50), discrete, List.of());
        assertEquals(Quantity.ZERO, halfway.state().stock().available(BRINE));
        assertEquals(Map.of(BRINE, Quantity.of(1, 2)), halfway.state().remainder());
        assertThrows(IllegalArgumentException.class,
                () -> simulation.advance(grouped, Duration.ofSeconds(100), new ResourceCatalog(Map.of()), List.of()));
    }

    @Test
    void snapshotsCatalogsAndResultsDefensivelyCopyCollections() {
        var balances = new HashMap<>(Map.of(BRINE, ONE));
        var groups = new ArrayList<>(opening().extraction());
        var definitions = new HashMap<>(CATALOG.resources());
        var snapshot = new Snapshot(START, new Stock(balances), groups);
        var catalog = new ResourceCatalog(definitions);
        balances.clear();
        groups.clear();
        definitions.clear();

        Instant target = START.plusSeconds(100);
        var result = simulation.advance(snapshot, target, catalog, List.of(order("order-1", target)));
        assertEquals(Quantity.of(2), result.purchases().getFirst().available());
        assertEquals(ONE, result.state().stock().available(BRINE));
        assertThrows(UnsupportedOperationException.class, () -> result.state().stock().balances().clear());
        assertThrows(UnsupportedOperationException.class, () -> result.state().extraction().clear());
        assertThrows(UnsupportedOperationException.class, () -> result.grossExtraction().clear());
        assertThrows(UnsupportedOperationException.class, () -> result.purchases().clear());
    }

    private static Snapshot opening() {
        return new Snapshot(START, new Stock(Map.of()), List.of(new Extraction(BRINE, 2, Quantity.of(18))));
    }

    private static Purchase order(String name, Instant time) {
        return new Purchase(name, time, 1, BRINE, ONE);
    }
}
