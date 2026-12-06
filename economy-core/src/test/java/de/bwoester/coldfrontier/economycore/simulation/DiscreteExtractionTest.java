package de.bwoester.coldfrontier.economycore.simulation;

import de.bwoester.coldfrontier.economycore.catalog.ResourceCatalog;
import de.bwoester.coldfrontier.economycore.catalog.ResourceCatalog.ResourceId;
import de.bwoester.coldfrontier.economycore.production.Extraction;
import de.bwoester.coldfrontier.economycore.quantity.Quantity;
import de.bwoester.coldfrontier.economycore.simulation.ColonySimulation.Activation;
import de.bwoester.coldfrontier.economycore.simulation.ColonySimulation.Decision;
import de.bwoester.coldfrontier.economycore.simulation.ColonySimulation.Purchase;
import de.bwoester.coldfrontier.economycore.simulation.ColonySimulation.PurchaseOutcome;
import de.bwoester.coldfrontier.economycore.simulation.ColonySimulation.Snapshot;
import de.bwoester.coldfrontier.economycore.stock.Stock;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DiscreteExtractionTest {
    private static final ResourceCatalog CATALOG = ResourceCatalog.coldFrontier();
    private static final ResourceId IRON = new ResourceId("iron");
    private static final Instant START = Instant.EPOCH;
    private static final Quantity ONE = Quantity.of(1);
    private static final long HOUR_NANOS = 3_600_000_000_000L;
    private final ColonySimulation simulation = new ColonySimulation();

    private Snapshot mine(long hourlyRate) {
        return new Snapshot(START, new Stock(Map.of()), List.of(new Extraction(IRON, 1, Quantity.of(hourlyRate))));
    }

    private Purchase buy(Instant time) {
        return new Purchase("order", time, 1, IRON, ONE);
    }

    @Test
    void oneNanosecondSeparatesTheTwoSidesOfTheFirstCrossingAtSevenPerHour() {
        // 7 * 514285714285 = HOUR_NANOS - 5; one nanosecond later it is HOUR_NANOS + 2.
        Instant before = START.plusNanos(514_285_714_285L);
        Instant after = before.plusNanos(1);
        var early = simulation.advance(mine(7), before, CATALOG, List.of(buy(before)));
        assertEquals(List.of(new PurchaseOutcome(buy(before), Quantity.ZERO, Quantity.ZERO,
                Decision.INSUFFICIENT_STOCK)), early.purchases());
        assertEquals(Map.of(), early.grossExtraction());
        assertEquals(Map.of(), early.state().stock().balances());
        assertEquals(Map.of(IRON, Quantity.of(HOUR_NANOS - 5, HOUR_NANOS)), early.state().remainder());

        var direct = simulation.advance(mine(7), after, CATALOG, List.of(buy(after)));
        assertEquals(List.of(new PurchaseOutcome(buy(after), ONE, ONE, Decision.ACCEPTED)), direct.purchases());
        assertEquals(Map.of(IRON, ONE), direct.grossExtraction());
        assertEquals(Map.of(), direct.state().stock().balances());
        assertEquals(Map.of(IRON, Quantity.of(2, HOUR_NANOS)), direct.state().remainder());

        var prefix = simulation.advance(mine(7), before, CATALOG, List.of());
        assertTrue(prefix.grossExtraction().isEmpty());
        assertTrue(prefix.purchases().isEmpty());
        var saved = prefix.state();
        var rebuilt = new Snapshot(saved.settledThrough(), new Stock(saved.stock().balances()),
                saved.extraction(), new HashMap<>(saved.remainder()));
        var suffix = new ColonySimulation().advance(rebuilt, after, CATALOG, List.of(buy(after)));
        assertEquals(direct, suffix);
        var repeated = simulation.advance(suffix.state(), Duration.ZERO, CATALOG, List.of());
        assertEquals(suffix.state(), repeated.state());
        assertTrue(repeated.grossExtraction().isEmpty());
        assertTrue(repeated.purchases().isEmpty());
    }

    @Test
    void allPlayersAtAnExactCrossingSeeOnlyPreviouslyCompletedUnits() {
        Instant first = START.plusSeconds(600);
        var atFirst = simulation.advance(mine(6), first, CATALOG, List.of(buy(first)));
        assertEquals(List.of(new PurchaseOutcome(buy(first), Quantity.ZERO, Quantity.ZERO,
                Decision.INSUFFICIENT_STOCK)), atFirst.purchases());
        assertEquals(Map.of(IRON, ONE), atFirst.grossExtraction());
        assertEquals(Map.of(IRON, ONE), atFirst.state().stock().balances());
        assertTrue(atFirst.state().remainder().isEmpty());

        Instant second = first.plusSeconds(600);
        var next = new Purchase("next", second, 1, IRON, ONE);
        var orders = List.of(buy(second), next);
        var direct = simulation.advance(mine(6), second, CATALOG, orders);
        assertEquals(List.of(new PurchaseOutcome(buy(second), ONE, ONE, Decision.ACCEPTED),
                new PurchaseOutcome(next, Quantity.ZERO, Quantity.ZERO, Decision.INSUFFICIENT_STOCK)),
                direct.purchases());
        assertEquals(Map.of(IRON, Quantity.of(2)), direct.grossExtraction());
        assertEquals(Map.of(IRON, ONE), direct.state().stock().balances());
        var prefix = simulation.advance(mine(6), first, CATALOG, List.of());
        var suffix = simulation.advance(prefix.state(), second, CATALOG, orders);
        assertEquals(direct.state(), suffix.state());
        assertEquals(direct.purchases(), suffix.purchases());
        assertEquals(direct.grossExtraction().get(IRON),
                prefix.grossExtraction().get(IRON).add(suffix.grossExtraction().get(IRON)));
    }

    @Test
    void activationSplitsAnUnobservedIntervalAndOnlyChangesSubsequentProduction() {
        var activation = new Activation(START.plusSeconds(600), new Extraction(IRON, 1, Quantity.of(3)));
        var direct = simulation.advance(mine(3), Duration.ofMinutes(15), CATALOG, List.of(activation));
        var atActivation = simulation.advance(mine(3), activation.effectiveAt(), CATALOG, List.of(activation));
        assertEquals(Map.of(IRON, Quantity.of(1, 2)), atActivation.state().remainder());
        assertTrue(atActivation.grossExtraction().isEmpty());
        var suffix = simulation.advance(atActivation.state(), Duration.ofMinutes(5), CATALOG, List.of());
        assertEquals(direct, suffix);
        assertEquals(Map.of(IRON, ONE), direct.grossExtraction());
        assertEquals(Map.of(IRON, ONE), direct.state().stock().balances());
        assertTrue(direct.state().remainder().isEmpty());
        assertThrows(IllegalArgumentException.class, () -> simulation.advance(
                atActivation.state(), Duration.ZERO, CATALOG, List.of(activation)));
    }

    @Test
    void coalescesInterchangeableActivationsAcrossRestore() {
        var group = new Extraction(IRON, 1, Quantity.of(3));
        var first = new Activation(START.plusSeconds(600), group);
        var second = new Activation(START.plusSeconds(1_200), group);
        Instant end = START.plusSeconds(1_500);
        var direct = simulation.advance(mine(3), end, CATALOG, List.of(first, second));

        // The three spans earn 1/2, 1 and 3/4 iron respectively.
        assertEquals(List.of(new Extraction(IRON, 3, Quantity.of(3))), direct.state().extraction());
        assertEquals(Map.of(IRON, Quantity.of(2)), direct.grossExtraction());
        assertEquals(direct.grossExtraction(), direct.state().stock().balances());
        assertEquals(Map.of(IRON, Quantity.of(1, 4)), direct.state().remainder());

        var prefix = simulation.advance(mine(3), first.effectiveAt(), CATALOG, List.of(first));
        assertEquals(Map.of(IRON, Quantity.of(1, 2)), prefix.state().remainder());
        assertTrue(prefix.grossExtraction().isEmpty());
        var saved = prefix.state();
        var restored = new Snapshot(saved.settledThrough(), saved.stock(), saved.extraction(), saved.remainder());
        assertEquals(direct, new ColonySimulation().advance(restored, end, CATALOG, List.of(second)));

        var faster = new Extraction(IRON, 1, Quantity.of(6));
        var mixed = simulation.advance(mine(3), end, CATALOG, List.of(first, second, new Activation(end, faster)));
        assertEquals(List.of(new Extraction(IRON, 3, Quantity.of(3)), faster), mixed.state().extraction());
        assertEquals(direct.grossExtraction(), mixed.grossExtraction());
        assertEquals(direct.state().remainder(), mixed.state().remainder());
    }

    @Test
    void restoredRemainderSurvivesAnIdleIntervalUntilActivation() {
        var fractions = new HashMap<>(Map.of(IRON, Quantity.of(1, 2)));
        var idle = new Snapshot(START, new Stock(Map.of()), List.of(), fractions);
        fractions.clear();
        var activation = new Activation(START.plusSeconds(600), new Extraction(IRON, 1, Quantity.of(3)));
        var result = simulation.advance(idle, Duration.ofMinutes(20), CATALOG, List.of(activation));
        assertEquals(Map.of(IRON, ONE), result.grossExtraction());
        assertEquals(result.grossExtraction(), result.state().stock().balances());
        assertTrue(result.state().remainder().isEmpty());

        assertThrows(IllegalArgumentException.class,
                () -> new Snapshot(START, idle.stock(), List.of(), Map.of(IRON, ONE)));
        var invalid = new Snapshot(START, idle.stock(), List.of(),
                Map.of(new ResourceId("water"), Quantity.of(1, 2)));
        assertThrows(IllegalArgumentException.class,
                () -> simulation.advance(invalid, Duration.ZERO, CATALOG, List.of()));
    }

    @Test
    void continuousOutputAndSeparateDiscretePoolsSettleAtTheirOwnThresholds() {
        var ice = new ResourceId("ice");
        var water = new ResourceId("water");
        var opening = new Snapshot(START, new Stock(Map.of()), List.of(
                new Extraction(IRON, 1, ONE), new Extraction(ice, 1, ONE), new Extraction(water, 1, ONE)),
                Map.of(IRON, Quantity.of(1, 2)));
        var result = simulation.advance(opening, Duration.ofMinutes(30), CATALOG, List.of());
        assertEquals(Map.of(IRON, ONE, water, Quantity.of(1, 2)), result.grossExtraction());
        assertEquals(result.grossExtraction(), result.state().stock().balances());
        assertEquals(Map.of(ice, Quantity.of(1, 2)), result.state().remainder());
        assertThrows(UnsupportedOperationException.class, () -> result.state().remainder().clear());
    }
}
