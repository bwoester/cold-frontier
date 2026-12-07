package de.bwoester.coldfrontier.economycore.simulation;

import de.bwoester.coldfrontier.economycore.catalog.ResourceCatalog;
import de.bwoester.coldfrontier.economycore.catalog.ResourceCatalog.ResourceId;
import de.bwoester.coldfrontier.economycore.production.Extraction;
import de.bwoester.coldfrontier.economycore.production.Recipe;
import de.bwoester.coldfrontier.economycore.production.RecipePool;
import de.bwoester.coldfrontier.economycore.quantity.Quantity;
import de.bwoester.coldfrontier.economycore.simulation.ColonySimulation.*;
import de.bwoester.coldfrontier.economycore.stock.Stock;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static de.bwoester.coldfrontier.economycore.quantity.Quantity.ZERO;
import static de.bwoester.coldfrontier.economycore.quantity.Quantity.of;
import static org.junit.jupiter.api.Assertions.*;

class RecipeSettlementTest {
    private static final ResourceCatalog CATALOG = ResourceCatalog.coldFrontier();
    private static final ResourceId ICE = new ResourceId("ice"), ENERGY = new ResourceId("energy"),
            WATER = new ResourceId("water"), IRON = new ResourceId("iron"), STEEL = new ResourceId("steel");
    private static final Quantity ONE = of(1);
    private static final Recipe WATERWORKS = new Recipe("waterworks", Map.of(ICE, ONE, ENERGY, of(2)), Map.of(WATER, ONE));
    private final ColonySimulation simulation = new ColonySimulation();

    private AdvanceResult open(Map<ResourceId, Quantity> stock, List<Extraction> groups, RecipePool... pools) {
        return simulation.open(Instant.EPOCH, new Stock(stock), groups, List.of(pools), CATALOG);
    }

    private AdvanceResult until(Snapshot from, long seconds, EffectiveInput... inputs) {
        return simulation.advance(from, Instant.EPOCH.plusSeconds(seconds), CATALOG, List.of(inputs));
    }

    @Test
    void firstAffordableExtractionCrossingFundsWorkBetweenRepresentableInstants() {
        var pool = new RecipePool(WATERWORKS, of(7));
        var opening = open(Map.of(ENERGY, ONE), List.of(new Extraction(ICE, 1, of(7))), pool).state();
        var end = Instant.EPOCH.plusSeconds(720);
        var order = new Purchase("ice", end, 1, ICE, ONE);
        var direct = until(opening, 720, order);

        // At 12 min both rates would earn 7/5. Work starts at 1/7 h, leaving 2/5 operation.
        assertEquals(Map.of(ICE, ONE), direct.grossExtraction());
        assertEquals(Map.of(ICE, of(2, 5)), direct.state().remainder());
        assertEquals(Optional.of(of(2, 5)), direct.state().pools().getFirst().fundedProgress());
        assertEquals(Map.of(ENERGY, of(1, 5), WATER, of(2, 5)), direct.state().stock().balances());
        assertEquals(new RecipeMovements(Map.of(ICE, ONE, ENERGY, of(4, 5)), Map.of(WATER, of(2, 5)), ZERO),
                direct.recipes().get("waterworks"));
        assertEquals(List.of(new PurchaseOutcome(order, ZERO, ZERO, Decision.INSUFFICIENT_STOCK)), direct.purchases());

        var afterCrossing = Instant.EPOCH.plusNanos(514_285_714_286L);
        var prefix = simulation.advance(opening, afterCrossing, CATALOG, List.of());
        // 7 * 514285714286 = one hour in ns + 2. That infinitesimal work is already earned.
        var sliver = of(2, 3_600_000_000_000L);
        assertEquals(Optional.of(sliver), prefix.state().pools().getFirst().fundedProgress());
        var suffix = simulation.advance(prefix.state(), end, CATALOG, List.of(order));
        assertEquals(direct.state(), suffix.state());
        assertEquals(direct.purchases(), suffix.purchases());
        assertEquals(direct.grossExtraction(), prefix.grossExtraction());
        assertTrue(suffix.grossExtraction().isEmpty());
        assertEquals(ONE, prefix.recipes().get("waterworks").consumed().get(ICE));
        assertFalse(suffix.recipes().get("waterworks").consumed().containsKey(ICE));
        var tail = of(2, 5).subtract(sliver);
        assertEquals(new RecipeMovements(Map.of(ENERGY, tail.multiply(of(2))), Map.of(WATER, tail), ZERO),
                suffix.recipes().get("waterworks"));
    }

    @Test
    void bufferRunsOutMidIntervalAndIndependentInflowSupportsReducedRate() {
        var opening = open(Map.of(ICE, ONE, ENERGY, ONE), List.of(new Extraction(ENERGY, 1, of(4))),
                new RecipePool(WATERWORKS, of(10))).state();
        var fullRateEnd = until(opening, 225); // 1 / (20 - 4) h, or 5/8 operation.
        assertEquals(Map.of(WATER, of(5, 8)), fullRateEnd.state().stock().balances());
        var limited = until(fullRateEnd.state(), 900);
        var direct = until(opening, 900);
        assertEquals(direct.state(), limited.state());
        assertEquals(Map.of(WATER, ONE), direct.state().stock().balances());
        assertEquals(Map.of(ENERGY, ONE), direct.grossExtraction());
        assertEquals(new RecipeMovements(Map.of(ENERGY, of(2)), Map.of(WATER, ONE), ONE),
                direct.recipes().get("waterworks"));
    }

    @Test
    void changedPooledCapacityResumesTheSamePaidOperationAndKeepsOtherRecipesSeparate() {
        var other = new Recipe("melt", Map.of(STEEL, ONE), Map.of(WATER, ONE));
        var opening = open(Map.of(ICE, ONE, ENERGY, of(2), STEEL, ONE), List.of(),
                new RecipePool(WATERWORKS, of(10)), new RecipePool(other, of(4)));
        var stop = new Capacity(Instant.EPOCH.plusSeconds(180), "waterworks", ZERO);
        var restart = new Capacity(Instant.EPOCH.plusSeconds(300), "waterworks", of(20));
        var paused = until(opening.state(), 300, stop, restart);
        assertEquals(Optional.of(of(1, 2)), paused.state().pools().getFirst().fundedProgress());
        assertEquals(Optional.of(of(1, 3)), paused.state().pools().getLast().fundedProgress());
        var direct = until(opening.state(), 390, stop, restart);
        assertEquals(direct.state(), until(paused.state(), 390).state());
        assertEquals(new RecipeMovements(Map.of(ENERGY, of(2)), Map.of(WATER, ONE), ONE),
                direct.recipes().get("waterworks"));
        assertEquals(Optional.empty(), direct.state().pools().getFirst().fundedProgress());
        assertEquals(Optional.of(of(13, 30)), direct.state().pools().getLast().fundedProgress());
        assertEquals(Map.of(WATER, of(43, 30)), direct.state().stock().balances());
    }

    @Test
    void aDiscreteRecipeProductCanFundAnotherPoolAfterThePlayerPhase() {
        var first = new Recipe("press", Map.of(STEEL, ONE), Map.of(ICE, ONE));
        var opened = open(Map.of(STEEL, ONE, ENERGY, of(2)), List.of(),
                new RecipePool(WATERWORKS, of(60)), new RecipePool(first, of(60)));
        var buy = new Purchase("ice", Instant.EPOCH.plusSeconds(60), 1, ICE, ONE);
        var tie = until(opened.state(), 60, buy);
        assertEquals(ZERO, tie.purchases().getFirst().available());
        assertEquals(Map.of(ENERGY, of(2)), tie.state().stock().balances());
        assertEquals(Optional.of(ZERO), tie.state().pools().getFirst().fundedProgress());
        assertEquals(new RecipeMovements(Map.of(ICE, ONE), Map.of(), ZERO), tie.recipes().get("waterworks"));
        var direct = until(opened.state(), 90, buy);
        assertEquals(direct.state(), until(tie.state(), 90).state());
        assertEquals(Map.of(ENERGY, ONE, WATER, of(1, 2)), direct.state().stock().balances());
    }

    @Test
    void continuousOnlyWorkCrossesOperationBoundariesWithoutExtraDebitsOrOutputJumps() {
        var flow = new Recipe("flow", Map.of(ENERGY, of(2)), Map.of(WATER, ONE));
        var opened = open(Map.of(ENERGY, of(5)), List.of(), new RecipePool(flow, of(60)));
        assertTrue(opened.recipes().isEmpty());
        var direct = until(opened.state(), 150);
        assertEquals(new RecipeMovements(Map.of(ENERGY, of(5)), Map.of(WATER, of(5, 2)), of(2)),
                direct.recipes().get("flow"));
        assertEquals(Optional.of(of(1, 2)), direct.state().pools().getFirst().fundedProgress());
        assertEquals(Map.of(WATER, of(5, 2)), direct.state().stock().balances());
        assertEquals(direct.state(), until(until(opened.state(), 60).state(), 150).state());
    }

    @Test
    void fundingPriorityIsAChoiceIndependentOfWorkRateOrRecipeId() {
        var fast = new RecipePool(new Recipe("B", Map.of(ICE, ONE), Map.of(IRON, ONE)), of(60));
        var waiting = new RecipePool(new Recipe("A", WATERWORKS.inputs(), WATERWORKS.outputs()), of(10));
        var chosen = open(Map.of(ICE, ONE), List.of(), fast, waiting);
        assertEquals(Optional.of(ZERO), chosen.state().pools().getFirst().fundedProgress());
        assertEquals(Optional.empty(), chosen.state().pools().getLast().fundedProgress());
        assertEquals(Map.of(IRON, ONE), until(chosen.state(), 60).state().stock().balances());
    }

    @Test
    void eligibleContributionsToTheSameRecipeShareOneBillAndOneProgressBalance() {
        var stock = Map.of(ICE, of(2), ENERGY, of(2));
        var grouped = open(stock, List.of(), new RecipePool(WATERWORKS, of(3)), new RecipePool(WATERWORKS, of(7)));
        assertEquals(open(stock, List.of(), new RecipePool(WATERWORKS, of(10))), grouped);
        assertEquals(List.of(new RecipePool(WATERWORKS, of(10), Optional.of(ZERO))), grouped.state().pools());
        assertEquals(Map.of(ICE, ONE, ENERGY, of(2)), grouped.state().stock().balances());
        assertEquals(new RecipeMovements(Map.of(ICE, ONE), Map.of(), ZERO), grouped.recipes().get("waterworks"));
        var halfway = until(grouped.state(), 180);
        assertEquals(Optional.of(of(1, 2)), halfway.state().pools().getFirst().fundedProgress());
        assertEquals(Map.of(ICE, ONE, ENERGY, ONE, WATER, of(1, 2)), halfway.state().stock().balances());
    }

    @Test
    void fundingWaitsForTheLastMissingIngredientAndThenStartsWithinTheAdvance() {
        var press = new Recipe("press", Map.of(ICE, ONE, STEEL, of(2)), Map.of(WATER, ONE));
        var mines = List.of(new Extraction(ICE, 1, of(12)), new Extraction(STEEL, 1, of(8)));
        var opening = open(Map.of(), mines, new RecipePool(press, of(6))).state();
        // One ice at 5 min, two steel only at 15 min. The ice remains available beforehand.
        var buy = new Purchase("ice", Instant.EPOCH.plusSeconds(600), 1, ICE, ONE);
        var direct = until(opening, 1200, buy);
        var atFunding = until(opening, 900, buy);
        assertEquals(Decision.ACCEPTED, atFunding.purchases().getFirst().decision());
        assertEquals(Optional.of(ZERO), atFunding.state().pools().getFirst().fundedProgress());
        assertEquals(Map.of(ICE, ONE), atFunding.state().stock().balances());
        assertEquals(direct.state(), until(atFunding.state(), 1200).state());
        assertEquals(Map.of(ICE, of(4), STEEL, of(2)), direct.grossExtraction());
        assertEquals(Map.of(STEEL, of(2, 3)), direct.state().remainder());
        assertEquals(Map.of(ICE, of(2), WATER, of(1, 2)), direct.state().stock().balances());
        assertEquals(new RecipeMovements(Map.of(ICE, ONE, STEEL, of(2)), Map.of(WATER, of(1, 2)), ZERO),
                direct.recipes().get("press"));
    }

    @Test
    void unsupportedOrUnsettledPoolConfigurationsFailAtTheBoundary() {
        var pool = new RecipePool(WATERWORKS, of(10));
        var sharesEnergy = new Recipe("other", Map.of(ENERGY, ONE), Map.of(IRON, ONE));
        var suppliesEnergy = new Recipe("coupled", Map.of(WATER, ONE), Map.of(ENERGY, ONE));
        var fractional = new Recipe("fractional", Map.of(ICE, of(1, 2)), Map.of(WATER, ONE));
        for (var other : List.of(new Recipe("waterworks", Map.of(), Map.of(IRON, ONE)), sharesEnergy, suppliesEnergy, fractional)) {
            assertThrows(IllegalArgumentException.class, () -> open(Map.of(), List.of(), pool, new RecipePool(other, ONE)));
        }
        var unsettled = new Snapshot(Instant.EPOCH, new Stock(Map.of(ICE, ONE)), List.of(), Map.of(), List.of(pool));
        assertThrows(IllegalArgumentException.class, () -> simulation.advance(unsettled, Duration.ZERO, CATALOG, List.of()));
    }
}
