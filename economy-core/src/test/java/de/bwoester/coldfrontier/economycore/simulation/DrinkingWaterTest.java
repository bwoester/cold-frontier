package de.bwoester.coldfrontier.economycore.simulation;

import de.bwoester.coldfrontier.economycore.catalog.ResourceCatalog;
import de.bwoester.coldfrontier.economycore.production.Deposit;
import de.bwoester.coldfrontier.economycore.production.Extraction;
import de.bwoester.coldfrontier.economycore.production.Recipe;
import de.bwoester.coldfrontier.economycore.production.RecipePool;
import de.bwoester.coldfrontier.economycore.quantity.Quantity;
import de.bwoester.coldfrontier.economycore.simulation.ColonySimulation.*;
import de.bwoester.coldfrontier.economycore.stock.Stock;
import de.bwoester.coldfrontier.economycore.stock.Storage;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import static de.bwoester.coldfrontier.economycore.catalog.ResourceCatalog.*;
import static de.bwoester.coldfrontier.economycore.quantity.Quantity.ZERO;
import static de.bwoester.coldfrontier.economycore.quantity.Quantity.of;
import static org.junit.jupiter.api.Assertions.*;

class DrinkingWaterTest {
    private static final ResourceCatalog CATALOG = ResourceCatalog.coldFrontier();
    private static final Instant START = Instant.EPOCH, HOUR = START.plusSeconds(3600);
    private static final Residents RESIDENTS = new Residents(200);
    private final ColonySimulation simulation = new ColonySimulation();

    private AdvanceResult advance(Snapshot state, Instant time, EffectiveInput... inputs) {
        return simulation.advance(state, time, CATALOG, List.of(inputs));
    }

    @ParameterizedTest
    @CsvSource({"5,4,1,0,0", "2,2,0,2,0", "12,4,5,0,2"})
    void residentsHaveFirstClaimAndOnlyActualDrawReducesOverflow(
            long supply, long served, long industrial, long unmet, long overflow) {
        var consumer = new RecipePool(new Recipe("industry", Map.of(WATER, of(1)), Map.of(ENERGY, of(1))), of(5));
        var state = simulation.open(START, new Stock(Map.of()), new Storage(Map.of(WATER, of(1))),
                List.of(new Extraction(WATER, 1, of(supply))), List.of(consumer), CATALOG, Map.of(), RESIDENTS).state();
        var result = advance(state, HOUR);
        assertEquals(new DrinkingWater(of(served), of(unmet), of(served)), result.drinkingWater());
        if (industrial == 0) {
            assertTrue(result.recipes().isEmpty());
        } else {
            assertEquals(new RecipeMovements(Map.of(WATER, of(industrial)), Map.of(ENERGY, of(industrial)),
                    of(industrial)), result.recipes().get("industry"));
        }
        Quantity closing = result.state().stock().available(WATER);
        assertEquals(of(overflow), result.storageLoss().getOrDefault(WATER, ZERO));
        assertEquals(Map.of(WATER, of(supply)), result.grossExtraction());
        assertEquals(of(supply), closing.add(of(overflow)).add(of(industrial)).add(result.drinkingWater().served()));
    }

    @Test
    void combinedDrawEmptiesTheBufferBeforeEitherConsumerWouldAlone() {
        var consumer = new RecipePool(new Recipe("industry", Map.of(WATER, of(1)), Map.of(ENERGY, of(1))), of(3));
        var state = simulation.open(START, new Stock(Map.of(WATER, of(1))), Storage.UNLIMITED,
                List.of(new Extraction(WATER, 1, of(2))), List.of(consumer), CATALOG, Map.of(), RESIDENTS).state();
        // 1 opening water finances the combined deficit of 5/h for 1/5 hour.
        var exhausted = advance(state, START.plusSeconds(720));
        assertEquals(ZERO, exhausted.state().stock().available(WATER));
        assertEquals(new DrinkingWater(of(4, 5), ZERO, of(2)), exhausted.drinkingWater());
        var direct = advance(state, HOUR);
        assertEquals(new DrinkingWater(of(12, 5), of(8, 5), of(2)), direct.drinkingWater());
        assertEquals(Map.of(WATER, of(3, 5)), direct.recipes().get("industry").consumed());
        assertEquals(direct.state(), advance(exhausted.state(), HOUR).state());
    }

    @Test
    void combinedDrawEmptiesTheBufferBetweenPublicInstants() {
        var consumer = new RecipePool(new Recipe("industry", Map.of(WATER, of(1)), Map.of(ENERGY, of(1))), of(3));
        var state = simulation.open(START, new Stock(Map.of(WATER, of(1))), new Storage(Map.of(WATER, of(1))),
                List.of(), List.of(consumer), CATALOG, Map.of(), RESIDENTS).state();

        // The combined 7 water/h draw exhausts 1 water after exactly 1/7 hour.
        var before = advance(state, START.plusNanos(514_285_714_285L));
        assertTrue(before.state().stock().available(WATER).compareTo(ZERO) > 0);
        assertEquals(of(4), before.drinkingWater().servedPerHour());
        var after = advance(before.state(), START.plusNanos(514_285_714_286L));
        assertEquals(ZERO, after.state().stock().available(WATER));
        assertEquals(ZERO, after.drinkingWater().servedPerHour());

        var direct = advance(state, HOUR);
        var closing = advance(after.state(), HOUR);
        assertEquals(direct.state(), closing.state());
        assertEquals(ZERO, direct.state().stock().available(WATER));
        List<AdvanceResult> split = List.of(before, after, closing);
        assertEquals(new DrinkingWater(of(4, 7), of(24, 7), ZERO), direct.drinkingWater());
        assertEquals(of(4, 7), split.stream().map(result -> result.drinkingWater().served()).reduce(ZERO, Quantity::add));
        assertEquals(of(24, 7), split.stream().map(result -> result.drinkingWater().unmet()).reduce(ZERO, Quantity::add));
        assertEquals(Map.of(WATER, of(3, 7)), direct.recipes().get("industry").consumed());
        assertEquals(of(3, 7), split.stream().map(result -> result.recipes().get("industry"))
                .filter(Objects::nonNull).map(movement -> movement.consumed().getOrDefault(WATER, ZERO))
                .reduce(ZERO, Quantity::add));
    }

    @Test
    void closedStoreLosesWaterworksOutputThenOpeningPermitsImmediateService() {
        var waterworks = new RecipePool(new Recipe("waterworks", Map.of(ICE, of(1), ENERGY, of(2)),
                Map.of(WATER, of(3))), of(2));
        var state = simulation.open(START, new Stock(Map.of(ICE, of(2))), new Storage(Map.of(WATER, ZERO)),
                List.of(new Extraction(ENERGY, 1, of(4))), List.of(waterworks), CATALOG, Map.of(), RESIDENTS).state();
        var half = START.plusSeconds(1800);
        var activation = new StorageChange(half, WATER, of(2), StoreTransition.ACTIVATION);
        var opened = advance(state, half, activation);
        assertEquals(Map.of(WATER, of(3)), opened.storageLoss());
        assertEquals(Map.of(WATER, of(3)), opened.recipes().get("waterworks").produced());
        assertEquals(new DrinkingWater(ZERO, of(2), of(4)), opened.drinkingWater());
        assertEquals(ZERO, opened.state().stock().available(WATER));

        var direct = advance(state, HOUR, activation);
        assertEquals(new DrinkingWater(of(2), of(2), of(4)), direct.drinkingWater());
        assertEquals(Map.of(WATER, of(6)), direct.recipes().get("waterworks").produced());
        assertEquals(Map.of(ENERGY, of(4)), direct.grossExtraction());
        assertEquals(Map.of(WATER, of(3)), direct.storageLoss());
        assertEquals(of(1), direct.state().stock().available(WATER));
        assertEquals(direct.state(), advance(opened.state(), HOUR).state());
        // Both ice units are spent. Stock sustains coverage for exactly another quarter hour.
        var empty = advance(direct.state(), HOUR.plusSeconds(900));
        assertEquals(new DrinkingWater(of(1), ZERO, ZERO), empty.drinkingWater());
    }

    @Test
    void aReceiptRestoresServiceAfterThePlayerPhaseAndCreatesNoBoundaryDemand() {
        var opening = simulation.open(START, new Stock(Map.of()), Storage.UNLIMITED, List.of(), List.of(),
                CATALOG, Map.of(), new Residents(25));
        var buy = new Purchase("order", HOUR, 1, WATER, of(1));
        var received = advance(opening.state(), HOUR, new Supply(HOUR, WATER, of(1)), buy);
        assertEquals(Decision.INSUFFICIENT_STOCK, received.purchases().getFirst().decision());
        assertEquals(Map.of(WATER, of(1)), received.grossSupply());
        assertEquals(new DrinkingWater(ZERO, of(1, 2), of(1, 2)), received.drinkingWater());
        var next = advance(received.state(), HOUR.plusSeconds(3600));
        assertEquals(new DrinkingWater(of(1, 2), ZERO, of(1, 2)), next.drinkingWater());
        assertEquals(of(1, 2), next.state().stock().available(WATER));
    }

    @Test
    void customPerPersonRateSurvivesAContinuation() {
        var opening = simulation.open(START, new Stock(Map.of(WATER, of(2))), Storage.UNLIMITED,
                List.of(), List.of(), CATALOG, Map.of(), new Residents(3, of(1, 6)));
        assertEquals(of(1, 2), opening.drinkingWater().servedPerHour());
        assertEquals(new DrinkingWater(of(1, 2), ZERO, of(1, 2)), advance(opening.state(), HOUR).drinkingWater());
    }

    @Test
    void residentDrawFromVariableDepositFlowRequiresADifferentSolver() {
        var deposit = new Deposit(new Deposit.Parameters(of(10), of(1), ZERO), of(10));
        assertThrows(IllegalArgumentException.class, () -> simulation.open(START, new Stock(Map.of()),
                Storage.UNLIMITED, List.of(new Extraction(WATER, 1, of(5))), List.of(), CATALOG,
                Map.of(WATER, deposit), RESIDENTS));
    }
}
