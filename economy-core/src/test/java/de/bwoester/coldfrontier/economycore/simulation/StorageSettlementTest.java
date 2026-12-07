package de.bwoester.coldfrontier.economycore.simulation;

import de.bwoester.coldfrontier.economycore.catalog.ResourceCatalog;
import de.bwoester.coldfrontier.economycore.catalog.ResourceCatalog.ResourceId;
import de.bwoester.coldfrontier.economycore.production.Extraction;
import de.bwoester.coldfrontier.economycore.production.Recipe;
import de.bwoester.coldfrontier.economycore.production.RecipePool;
import de.bwoester.coldfrontier.economycore.production.RecipeWork;
import de.bwoester.coldfrontier.economycore.quantity.Quantity;
import de.bwoester.coldfrontier.economycore.simulation.ColonySimulation.*;
import de.bwoester.coldfrontier.economycore.stock.Stock;
import de.bwoester.coldfrontier.economycore.stock.Storage;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static de.bwoester.coldfrontier.economycore.quantity.Quantity.ZERO;
import static de.bwoester.coldfrontier.economycore.quantity.Quantity.of;
import static de.bwoester.coldfrontier.economycore.simulation.ColonySimulation.StoreTransition.ACTIVATION;
import static de.bwoester.coldfrontier.economycore.simulation.ColonySimulation.StoreTransition.SHUTDOWN;
import static org.junit.jupiter.api.Assertions.*;

class StorageSettlementTest {
    private static final ResourceId WATER = new ResourceId("water"), ENERGY = new ResourceId("energy"),
            ICE = new ResourceId("ice"), STEEL = new ResourceId("steel");
    private static final Quantity ONE = of(1);
    private static final Instant START = Instant.EPOCH, HOUR = START.plusSeconds(3600);
    private static final ResourceCatalog CATALOG = ResourceCatalog.coldFrontier();
    private final ColonySimulation simulation = new ColonySimulation();

    private AdvanceResult advance(Snapshot state, Instant time, EffectiveInput... inputs) {
        return simulation.advance(state, time, CATALOG, List.of(inputs));
    }

    @Test
    void fullPositiveStoreSuppliesConcurrentDrawAndLosesNetSurplusBeforePlayerAndExpansion() {
        var consumer = new RecipePool(new Recipe("consumer", Map.of(WATER, ONE), Map.of(ENERGY, ONE)), of(4));
        var state = simulation.open(START, new Stock(Map.of(WATER, of(5))), new Storage(Map.of(WATER, of(5))),
                List.of(new Extraction(WATER, 1, of(9))), List.of(consumer), CATALOG).state();
        var buy = new Purchase("water", HOUR, 1, WATER, of(5));
        var expand = new StorageChange(HOUR, WATER, of(20), ACTIVATION);
        var direct = advance(state, HOUR, expand, buy);

        // Started full. Every hour 4 of the 9 incoming water can replace actual draw. The other 5 spill.
        assertEquals(Map.of(WATER, of(9)), direct.grossExtraction());
        assertEquals(new RecipeMovements(Map.of(WATER, of(4)), Map.of(ENERGY, of(4)), of(4)),
                direct.recipes().get("consumer"));
        assertEquals(Map.of(WATER, of(5)), direct.storageLoss());
        assertTrue(direct.inputBoundaryLosses().isEmpty());
        assertEquals(List.of(new PurchaseOutcome(buy, of(5), of(5), Decision.ACCEPTED)), direct.purchases());
        assertEquals(Map.of(ENERGY, of(4)), direct.state().stock().balances());
        assertEquals(Map.of(WATER, of(25)), direct.state().storage().finite());

        var prefix = advance(state, START.plusSeconds(900));
        assertEquals(Map.of(WATER, of(5, 4)), prefix.storageLoss());
        var suffix = advance(prefix.state(), HOUR, buy, expand);
        assertEquals(Map.of(WATER, of(15, 4)), suffix.storageLoss());
        assertEquals(direct.state(), suffix.state());
        assertEquals(direct.purchases(), suffix.purchases());
    }

    @Test
    void continuousRecipeOutputAtAClosedOrFullStoreCannotBeRescuedByAnOpeningAtTheEndpoint() {
        var pump = new RecipePool(new Recipe("pump", Map.of(), Map.of(WATER, ONE)), of(5));
        for (long capacity : List.of(0L, 2L)) {
            var state = simulation.open(START, new Stock(Map.of()), new Storage(Map.of(WATER, of(capacity))),
                    List.of(), List.of(pump), CATALOG).state();
            var expand = new StorageChange(HOUR, WATER, of(10), ACTIVATION);
            var result = advance(state, HOUR, expand);
            assertEquals(Map.of(WATER, of(5)), result.recipes().get("pump").produced());
            assertEquals(of(5), result.recipes().get("pump").completed());
            assertEquals(of(capacity), result.state().stock().available(WATER));
            assertEquals(Map.of(WATER, of(5 - capacity)), result.storageLoss());
            assertEquals(of(capacity + 5), advance(result.state(), HOUR.plusSeconds(3600)).state().stock().available(WATER));
        }
    }

    @Test
    void retainedAndDiscardedExtractionHaveIdenticalGrossYieldAndRemainder() {
        var extractors = List.of(new Extraction(ICE, 1, of(7)));
        var target = START.plusSeconds(1800); // 3.5 units of earned work.
        for (var storage : List.of(Storage.UNLIMITED, new Storage(Map.of(ICE, ZERO)), new Storage(Map.of(ICE, ONE)))) {
            var state = simulation.open(START, new Stock(Map.of()), storage, extractors, List.of(), CATALOG).state();
            var result = advance(state, target);
            assertEquals(Map.of(ICE, of(3)), result.grossExtraction());
            assertEquals(Map.of(ICE, of(1, 2)), result.state().remainder());
            var retained = storage.finite().getOrDefault(ICE, of(3));
            assertEquals(retained, result.state().stock().available(ICE));
            assertEquals(of(3).subtract(retained), result.storageLoss().getOrDefault(ICE, ZERO));
        }
    }

    @Test
    void playerCannotSpendIncomingCargoButMayFreeSpaceForIt() {
        var state = simulation.open(START, new Stock(Map.of(ICE, of(20))), new Storage(Map.of(ICE, of(20))),
                List.of(), List.of(), CATALOG).state();
        var cargo = new Delivery("cargo", HOUR, Map.of(ICE, of(10), STEEL, of(3)));
        var tooMuch = new Purchase("too expensive", HOUR, 1, ICE, of(21));
        var buy = new Purchase("buy", HOUR, 1, ICE, of(10));
        var result = advance(state, HOUR, cargo, tooMuch, buy);
        assertEquals(List.of(new PurchaseOutcome(tooMuch, of(20), ZERO, Decision.INSUFFICIENT_STOCK),
                new PurchaseOutcome(buy, of(20), of(10), Decision.ACCEPTED)), result.purchases());
        assertEquals(List.of(cargo), result.deliveries());
        assertEquals(Map.of(ICE, of(20), STEEL, of(3)), result.state().stock().balances());
        assertEquals(Map.of(), result.storageLoss());
        var repeat = simulation.advance(result.state(), Duration.ZERO, CATALOG, List.of());
        assertEquals(result.state(), repeat.state());
        assertTrue(repeat.deliveries().isEmpty());
        assertTrue(repeat.storageLoss().isEmpty());
    }

    @Test
    void extractionOnlySearchSkipsAnUnreachableDiscreteBill() {
        var work = new RecipeWork(new Recipe("press", Map.of(ICE, of(2)), Map.of(WATER, ONE)), CATALOG);
        var rates = Map.of(ICE, of(360_000));
        // A two-hour horizon needs no internal funding boundary if fewer than one whole ice fits.
        for (var capacity : List.of(ZERO, of(1, 2))) {
            assertEquals(of(2), work.fundingInterval(of(2), Map.of(), rates, Map.of(), Map.of(ICE, capacity), Map.of()));
        }
        // One stored ice plus the next crossing can pay the bill exactly at 1/180000 hour.
        assertEquals(of(1, 180_000), work.fundingInterval(of(2), Map.of(), rates, Map.of(), Map.of(ICE, ONE), Map.of()));
    }

    @Test
    void aLaterDeliveryAndOneExtractionCrossingCanFundTheOtherwiseUnreachableBill() {
        var press = new RecipePool(new Recipe("press", Map.of(ICE, of(2)), Map.of(WATER, ONE)), ONE);
        var opening = simulation.open(START, new Stock(Map.of()), new Storage(Map.of(ICE, ZERO)),
                List.of(new Extraction(ICE, 6_000, of(60))), List.of(press), CATALOG).state();
        var end = START.plusSeconds(7200);
        var waiting = advance(opening, end);
        // 6,000 * 60/h * 2 h. Each crossing supplies only one ice before it spills.
        assertEquals(Map.of(ICE, of(720_000)), waiting.grossExtraction());
        assertEquals(waiting.grossExtraction(), waiting.storageLoss());
        assertTrue(waiting.state().stock().balances().isEmpty());
        assertTrue(waiting.state().remainder().isEmpty());
        assertTrue(waiting.state().pools().getFirst().fundedProgress().isEmpty());
        assertTrue(waiting.recipes().isEmpty());

        // The next ice is due exactly 10 ms later. The single delivered ice completes the bill.
        var receipt = new Delivery("ice", end.plusMillis(10), Map.of(ICE, ONE));
        var funded = advance(waiting.state(), receipt.effectiveAt(), receipt);
        assertEquals(List.of(receipt), funded.deliveries());
        assertEquals(Map.of(ICE, ONE), funded.grossExtraction());
        assertTrue(funded.storageLoss().isEmpty());
        assertEquals(Map.of("press", new RecipeMovements(Map.of(ICE, of(2)), Map.of(), ZERO)), funded.recipes());
        assertTrue(funded.state().stock().balances().isEmpty());
        assertEquals(Optional.of(ZERO), funded.state().pools().getFirst().fundedProgress());

        var direct = advance(opening, receipt.effectiveAt(), receipt);
        assertEquals(funded.state(), direct.state());
        assertEquals(funded.recipes(), direct.recipes());
        assertEquals(funded.deliveries(), direct.deliveries());
        assertEquals(Map.of(ICE, of(720_001)), direct.grossExtraction());
        assertEquals(waiting.storageLoss(), direct.storageLoss());
    }

    @Test
    void zeroCapacityIngredientsFundOnlyWhenBothWholeUnitsActuallyCoincide() {
        var press = new RecipePool(new Recipe("press", Map.of(ICE, ONE, STEEL, ONE), Map.of(WATER, ONE)), ONE);
        var state = simulation.open(START, new Stock(Map.of()), new Storage(Map.of(ICE, ZERO, STEEL, ZERO)),
                List.of(new Extraction(ICE, 1, of(7200)), new Extraction(STEEL, 1, of(10800))),
                List.of(press), CATALOG).state();
        // 2/s and 3/s. The first ice at 1/2 s and the steels at 1/3 and 2/3 s are individually lost.
        var prefix = advance(state, START.plusNanos(999_999_999));
        assertEquals(Map.of(ICE, ONE, STEEL, of(2)), prefix.storageLoss());
        assertTrue(prefix.state().pools().getFirst().fundedProgress().isEmpty());
        var direct = advance(state, START.plusSeconds(1));
        var suffix = advance(prefix.state(), START.plusSeconds(1));
        assertEquals(direct.state(), suffix.state());
        assertEquals(direct.recipes(), suffix.recipes());
        assertEquals(Map.of(), suffix.storageLoss());
        assertEquals(prefix.storageLoss(), direct.storageLoss());
        assertEquals(Map.of(ICE, of(2), STEEL, of(3)), direct.grossExtraction());
        assertEquals(Map.of(ICE, ONE, STEEL, ONE), direct.recipes().get("press").consumed());
        assertEquals(Optional.of(ZERO), direct.state().pools().getFirst().fundedProgress());
        assertTrue(direct.state().stock().balances().isEmpty());
    }

    @Test
    void openingStorageOneNanosecondLaterMissesAnAlreadyLostDiscreteCrossing() {
        var state = simulation.open(START, new Stock(Map.of()), new Storage(Map.of(ICE, ZERO)),
                List.of(new Extraction(ICE, 1, of(7))), List.of(), CATALOG).state();
        var before = START.plusNanos(514_285_714_285L);
        var after = before.plusNanos(1);
        var early = advance(state, after, new StorageChange(before, ICE, ONE, ACTIVATION));
        var late = advance(state, after, new StorageChange(after, ICE, ONE, ACTIVATION));
        assertEquals(Map.of(ICE, ONE), early.grossExtraction());
        assertEquals(early.grossExtraction(), late.grossExtraction());
        assertEquals(early.state().remainder(), late.state().remainder());
        assertEquals(Map.of(ICE, ONE), early.state().stock().balances());
        assertTrue(early.storageLoss().isEmpty());
        assertTrue(late.state().stock().balances().isEmpty());
        assertEquals(Map.of(ICE, ONE), late.storageLoss());
        assertTrue(late.inputBoundaryLosses().isEmpty());
    }

    @Test
    void eachResourceUsesItsOwnCapacityAndSettlementMode() {
        var state = simulation.open(START, new Stock(Map.of()), new Storage(Map.of(ICE, of(3, 2), WATER, of(3, 2))),
                List.of(), List.of(), CATALOG).state();
        var cargo = new Delivery("cargo", HOUR, Map.of(ICE, of(2), WATER, of(2), STEEL, of(9)));
        var result = advance(state, HOUR, cargo);
        assertEquals(List.of(cargo), result.deliveries());
        assertEquals(Map.of(ICE, ONE, WATER, of(3, 2), STEEL, of(9)), result.state().stock().balances());
        assertEquals(Map.of(ICE, ONE, WATER, of(1, 2)), result.storageLoss());
    }

    @Test
    void simultaneousStoreContributionsAreOrderIndependentAndChangesMustMatchTheSettledOpening() {
        var state = simulation.open(START, new Stock(Map.of(ICE, of(180))), new Storage(Map.of(ICE, of(200))),
                List.of(), List.of(), CATALOG).state();
        var gain = new StorageChange(HOUR, ICE, of(100), ACTIVATION);
        var loss = new StorageChange(HOUR, ICE, of(100), SHUTDOWN);
        assertEquals(advance(state, HOUR, gain, loss), advance(state, HOUR, loss, gain));
        assertThrows(IllegalArgumentException.class, () -> advance(state, HOUR, new StorageChange(HOUR, ICE, of(201), SHUTDOWN)));
        assertThrows(IllegalArgumentException.class, () -> advance(state, HOUR, new StorageChange(HOUR, STEEL, of(100), ACTIVATION)));
    }
}
