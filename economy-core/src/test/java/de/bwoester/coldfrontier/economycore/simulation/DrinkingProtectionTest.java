package de.bwoester.coldfrontier.economycore.simulation;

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
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static de.bwoester.coldfrontier.economycore.catalog.ResourceCatalog.*;
import static de.bwoester.coldfrontier.economycore.quantity.Quantity.*;
import static org.junit.jupiter.api.Assertions.*;

class DrinkingProtectionTest {
    private static final Instant START = Instant.EPOCH;
    private static final RecipePool PUMP = new RecipePool(
            new Recipe("pump", Map.of(ENERGY, of(1)), Map.of(WATER, of(1))), of(4));
    private static final RecipePool MILL = new RecipePool(
            new Recipe("mill", Map.of(ENERGY, of(1)), Map.of(CHEMICAL_ELEMENTS, of(1))), of(8));

    private AdvanceResult open(Quantity water, Storage storage, List<RecipePool> pools) {
        return new ColonySimulation().open(START, new Stock(Map.of(WATER, water)), storage,
                List.of(new Extraction(ENERGY, 1, of(4))), pools, coldFrontier(), Map.of(), new Residents(100));
    }

    @Test
    void switchesExactlyOnceEvenWhenObservedEverySecondAcrossFreshServices() {
        var pools = List.of(PUMP, MILL);
        for (var order : List.of(pools, pools.reversed())) {
            var start = open(of(1, 2), Storage.UNLIMITED, order);
            var direct = new ColonySimulation().advance(start.state(), Duration.ofHours(1), coldFrontier(), List.of());
            assertEquals(Map.of(CHEMICAL_ELEMENTS, of(5, 2)), direct.state().stock().balances());
            assertEquals(new DrinkingWater(of(2), ZERO, of(2)), direct.drinkingWater());
            var expected = new WaterProtection("pump", of(4, 3), of(2, 3), of(2), Map.of(ENERGY, of(2, 3)),
                    Map.of("pump", of(4, 3), "mill", of(8, 3)), Map.of("pump", of(2), "mill", of(2)));
            assertEquals(List.of(new ProtectionChange(new Upkeep.Time(START.plusSeconds(2700)), Optional.of(expected))),
                    direct.protectionChanges());
            var state = start.state();
            var changes = new ArrayList<>(start.protectionChanges());
            var consumed = ZERO;
            for (int second = 1; second <= 3600; second++) {
                var step = new ColonySimulation().advance(state, START.plusSeconds(second), coldFrontier(), List.of());
                consumed = consumed.add(step.recipes().get("pump").consumed().get(ENERGY));
                changes.addAll(step.protectionChanges());
                state = step.state();
            }
            assertEquals(direct.protectionChanges(), changes);
            assertEquals(direct.state(), state);
            assertEquals(of(3, 2), consumed);
        }
    }

    @Test
    void releaseUsesOrdinarySupplyAndNeverReplaysTheOpeningDecision() {
        var start = open(ZERO, Storage.UNLIMITED, List.of(PUMP, MILL));
        assertEquals(1, start.protectionChanges().size());
        var service = new ColonySimulation();
        assertTrue(service.advance(start.state(), Duration.ZERO, coldFrontier(), List.of()).protectionChanges().isEmpty());
        var at = START.plusSeconds(1800);
        var released = service.advance(start.state(), at, coldFrontier(),
                List.of(new Activation(at, new Extraction(ENERGY, 1, of(5)))));
        assertEquals(List.of(new ProtectionChange(new Upkeep.Time(at), Optional.empty())), released.protectionChanges());
        var end = service.advance(released.state(), Duration.ofMinutes(30), coldFrontier(), List.of());
        assertEquals(of(3, 2), end.recipes().get("pump").produced().get(WATER));
        assertEquals(of(3), end.recipes().get("mill").consumed().get(ENERGY));
        assertEquals(of(1, 2), end.state().stock().available(WATER));
    }

    @Test
    void unusableWaterCannotJustifyProtectingEnergy() {
        var start = open(ZERO, new Storage(Map.of(WATER, ZERO)), List.of(PUMP, MILL));
        assertTrue(start.protectionChanges().isEmpty());
        var end = new ColonySimulation().advance(start.state(), Duration.ofHours(1), coldFrontier(), List.of());
        assertEquals(of(2), end.drinkingWater().unmet());
        assertEquals(Map.of(WATER, of(4, 3)), end.storageLoss());
    }

    @Test
    void fundedBackupWithNoUsableInputCannotDisableTheOnlyWorkingWaterworks() {
        var backup = new RecipePool(new Recipe("backup", Map.of(CHEMICAL_ELEMENTS, of(1)),
                Map.of(WATER, of(1))), of(3));
        var mill = new RecipePool(new Recipe("mill", Map.of(ENERGY, of(1)), Map.of(IRON, of(1))), of(8));
        var pools = List.of(PUMP, mill, backup);
        var energy = new Extraction(ENERGY, 1, of(4));
        for (var storage : List.of(Storage.UNLIMITED, new Storage(Map.of(CHEMICAL_ELEMENTS, ZERO)))) {
            // An empty store without inflow, or a closed store even with inflow.
            var supply = storage.permitsFlow(CHEMICAL_ELEMENTS) ? List.of(energy)
                    : List.of(energy, new Extraction(CHEMICAL_ELEMENTS, 1, of(3)));
            for (var order : List.of(pools, pools.reversed())) {
                var sim = new ColonySimulation();
                var start = sim.open(START, new Stock(Map.of()), storage, supply, order,
                        coldFrontier(), Map.of(), new Residents(100));
                var end = sim.advance(start.state(), Duration.ofHours(1), coldFrontier(), List.of());
                assertEquals(new DrinkingWater(of(2), ZERO, of(2)), end.drinkingWater());
                assertEquals(of(2), end.recipes().get("mill").consumed().get(ENERGY));
                assertFalse(end.recipes().containsKey("backup"));
                assertEquals("pump", start.protectionChanges().getFirst().protection().orElseThrow().producer());
                var half = sim.advance(start.state(), Duration.ofMinutes(30), coldFrontier(), List.of());
                var restored = new ColonySimulation().advance(half.state(), Duration.ofMinutes(30), coldFrontier(), List.of());
                assertEquals(end.state(), restored.state());
                assertEquals(ZERO, half.drinkingWater().unmet().add(restored.drinkingWater().unmet()));
            }
        }
    }

    @Test
    void zeroOrdinaryShareDoesNotRuleOutAFeasibleWaterworks() {
        // This ordinary policy gives the mill all available power.
        var sim = new ColonySimulation(d -> fail(), Upkeep.Recovery.EVERY_EIGHT_HOURS, step -> {},
                (requests, budgets) -> requests.containsKey("pump")
                        ? Map.of("mill", of(1, 2), "pump", ZERO) : Map.of("mill", of(1, 4)));
        var start = sim.open(START, new Stock(Map.of()), Storage.UNLIMITED, List.of(new Extraction(ENERGY, 1, of(4))),
                List.of(PUMP, MILL), coldFrontier(), Map.of(), new Residents(100));
        var decision = start.protectionChanges().getFirst().protection().orElseThrow();
        assertEquals(ZERO, decision.ordinaryService());
        assertEquals(Map.of("mill", of(2), "pump", of(2)), decision.actualWork());
    }

    @Test
    void minimumAccountsForIndependentWaterAndTheOtherLimitingIngredient() {
        var pump = new RecipePool(new Recipe("pump", Map.of(ENERGY, of(2), CHEMICAL_ELEMENTS, of(1)),
                Map.of(WATER, of(2))), of(2));
        var mill = new RecipePool(new Recipe("mill", Map.of(ENERGY, of(1)), Map.of(IRON, of(1))), of(12));
        var start = new ColonySimulation().open(START, new Stock(Map.of()), Storage.UNLIMITED,
                List.of(new Extraction(ENERGY, 1, of(4)), new Extraction(CHEMICAL_ELEMENTS, 1, of(3, 4)),
                        new Extraction(WATER, 1, of(1, 4))), List.of(pump, mill), coldFrontier(), Map.of(), new Residents(100));
        var end = new ColonySimulation().advance(start.state(), Duration.ofHours(1), coldFrontier(), List.of());
        assertEquals(new DrinkingWater(of(7, 4), of(1, 4), of(7, 4)), end.drinkingWater());
        assertEquals(of(5, 2), end.recipes().get("mill").consumed().get(ENERGY));
        assertEquals(Map.of(ENERGY, of(1, 2), CHEMICAL_ELEMENTS, of(1, 4)),
                start.protectionChanges().getFirst().protection().orElseThrow().redirectedInputs());
    }
}
