package de.bwoester.coldfrontier.economycore.simulation;

import de.bwoester.coldfrontier.economycore.catalog.ResourceCatalog;
import de.bwoester.coldfrontier.economycore.production.Extraction;
import de.bwoester.coldfrontier.economycore.production.Recipe;
import de.bwoester.coldfrontier.economycore.production.RecipePool;
import de.bwoester.coldfrontier.economycore.quantity.Quantity;
import de.bwoester.coldfrontier.economycore.simulation.ColonySimulation.*;
import de.bwoester.coldfrontier.economycore.simulation.Upkeep.*;
import de.bwoester.coldfrontier.economycore.stock.Stock;
import de.bwoester.coldfrontier.economycore.stock.Storage;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static de.bwoester.coldfrontier.economycore.catalog.ResourceCatalog.*;
import static de.bwoester.coldfrontier.economycore.quantity.Quantity.ZERO;
import static de.bwoester.coldfrontier.economycore.quantity.Quantity.of;
import static org.junit.jupiter.api.Assertions.*;

class MixedUpkeepTest {
    private static final ResourceCatalog CATALOG = ResourceCatalog.coldFrontier();
    private static final Instant START = Instant.EPOCH;
    private static final long NANOS_PER_HOUR = 3_600_000_000_000L;
    private static final Recovery DAILY = (facility, time) -> Optional.of(of(24));

    private static Facility service(long demand) {
        return new Facility("service", Map.of(ENERGY, of(demand)), List.of(), Map.of(), Map.of());
    }

    private static Snapshot open(ColonySimulation sim, long supply, long demand, List<RecipePool> pools) {
        return sim.open(START, new Stock(Map.of(ENERGY, of(1))), Storage.UNLIMITED,
                List.of(new Extraction(ENERGY, 1, of(supply))), pools, CATALOG, Map.of(), new Residents(0),
                List.of(service(demand))).state();
    }

    private static AdvanceResult advance(ColonySimulation sim, Snapshot state, Instant time, EffectiveInput... inputs) {
        return sim.advance(state, time, CATALOG, List.of(inputs));
    }

    @Test
    void upkeepAndRecipeShareOneExhaustionAndOneSupportedFlow() {
        var sim = new ColonySimulation(decision -> fail("Full upkeep remains supported"), DAILY);
        var recipe = new Recipe("consumer", Map.of(ENERGY, of(1)), Map.of(WATER, of(1)));
        var opening = open(sim, 10, 6, List.of(new RecipePool(recipe, of(8))));
        Instant empty = START.plusSeconds(900);
        Instant end = START.plusSeconds(3600);
        var direct = advance(sim, opening, end);

        Quantity recipeTotal = ZERO;
        Quantity upkeepTotal = ZERO;
        var state = opening;
        for (Instant at : List.of(empty.minusNanos(1), empty, empty.plusNanos(1), end)) {
            var step = advance(sim, state, at);
            long nanos = at.getEpochSecond() * 1_000_000_000L + at.getNano();
            Quantity hours = of(nanos, NANOS_PER_HOUR);
            Quantity fast = hours.min(of(1, 4));
            Quantity slow = hours.subtract(fast);
            recipeTotal = recipeTotal.add(step.recipes().get("consumer").consumed().get(ENERGY));
            upkeepTotal = upkeepTotal.add(step.upkeep().continuousPaid().get(ENERGY));
            assertEquals(fast.multiply(of(8)).add(slow.multiply(of(4))), recipeTotal);
            assertEquals(hours.multiply(of(6)), upkeepTotal);
            assertEquals(of(1).add(hours.multiply(of(10))).subtract(recipeTotal).subtract(upkeepTotal),
                    step.state().stock().available(ENERGY));
            assertEquals(Set.of("service"), step.state().upkeep().operating());
            assertTrue(step.upkeep().transitions().isEmpty());
            assertEquals(Map.of(), advance(sim, step.state(), at).upkeep().continuousPaid());
            state = step.state();
        }
        assertEquals(direct.state(), state);
        assertEquals(of(5), direct.recipes().get("consumer").consumed().get(ENERGY));
        assertEquals(of(6), direct.upkeep().continuousPaid().get(ENERGY));
    }

    @Test
    void exactRetryBetweenAdjacentPublicInstantsAcrossPartitionsAndFreshRestore() {
        var sim = new ColonySimulation(decision -> Set.of(), DAILY);
        var opening = open(sim, 3, 10, List.of());
        Instant lower = START.plusSeconds(24 * 3600).plusNanos(514_285_714_285L);
        Instant upper = lower.plusNanos(1);
        var fullSupply = new Activation(lower, new Extraction(ENERGY, 1, of(7)));
        var direct = advance(sim, opening, upper, fullSupply);
        var prefix = advance(sim, opening, lower, fullSupply);
        var checkpoint = prefix.state();
        assertTrue(checkpoint.upkeep().operating().isEmpty());
        assertEquals(of(5, 7 * NANOS_PER_HOUR), checkpoint.upkeep().retryInHours().get("service"));
        assertEquals(Map.of(ENERGY, of(10, 7)), prefix.upkeep().continuousPaid());
        var shutdown = new Transition(new Time(START.plusNanos(514_285_714_285L), of(5, 7)), "service", Outcome.DISABLED);
        assertEquals(List.of(shutdown), prefix.upkeep().transitions());

        var split = advance(sim, checkpoint, upper);
        var fresh = new ColonySimulation(decision -> Set.of(), DAILY);
        var restored = advance(fresh, checkpoint, upper);
        assertEquals(split, restored);
        assertEquals(direct.state(), restored.state());
        var retry = new Transition(new Time(lower, of(5, 7)), "service", Outcome.RECOVERED);
        assertEquals(List.of(retry), restored.upkeep().transitions());
        assertEquals(List.of(shutdown, retry), direct.upkeep().transitions());
        assertEquals(Set.of("service"), restored.state().upkeep().operating());
        assertTrue(restored.state().upkeep().retryInHours().isEmpty());
        Quantity tailPayment = of(20, 7 * NANOS_PER_HOUR);
        assertEquals(Map.of(ENERGY, tailPayment), restored.upkeep().continuousPaid());
        assertEquals(Map.of(ENERGY, of(10, 7).add(tailPayment)), direct.upkeep().continuousPaid());
        assertEquals(new Movements(Map.of(), Map.of(), List.of()), advance(fresh, restored.state(), upper).upkeep());
    }

    @Test
    void supplyAtExactExhaustionKeepsTheFacilityRunningAndLaterSupplyDoesNotRetryIt() {
        var sim = new ColonySimulation(decision -> Set.of(), DAILY);
        var opening = open(sim, 8, 10, List.of());
        Instant empty = START.plusSeconds(1800);
        var addition = new Extraction(ENERGY, 1, of(2));
        var onTime = advance(sim, opening, empty, new Activation(empty, addition));
        assertEquals(Set.of("service"), onTime.state().upkeep().operating());
        assertTrue(onTime.upkeep().transitions().isEmpty());
        assertEquals(Map.of(ENERGY, of(5)), onTime.upkeep().continuousPaid());
        var later = empty.plusNanos(1);
        var tooLate = advance(sim, opening, later, new Activation(later, addition));
        assertTrue(tooLate.state().upkeep().operating().isEmpty());
        assertEquals(List.of(new Transition(new Time(empty, ZERO), "service", Outcome.DISABLED)), tooLate.upkeep().transitions());
    }

    @Test
    void invalidSelectionDoesNotCommitEvenAnAffordablePartialBillOrOperatingEffects() {
        var trialStocks = new ArrayList<Stock>();
        var invalid = new ColonySimulation(decision -> {
            assertFalse(decision.feasible().test(Set.of("B")));
            assertTrue(decision.feasible().test(Set.of("A")));
            trialStocks.add(decision.stock());
            return Set.of("B");
        }, DAILY);
        var opening = invalid.open(START, new Stock(Map.of(IRON, of(1))), List.of(), List.of(), CATALOG).state();
        var end = START.plusSeconds(60);
        var first = new Completion(end, new Facility("A", Map.of(IRON, of(1)), List.of(), Map.of(), Map.of()));
        var second = new Completion(end, new Facility("B", Map.of(STEEL, of(1)),
                List.of(new Extraction(ENERGY, 1, of(20))), Map.of(), Map.of()));
        for (int i = 0; i < 2; i++) {
            var error = assertThrows(IllegalArgumentException.class, () -> advance(invalid, opening, end, first, second));
            assertEquals("Infeasible upkeep selection", error.getMessage());
            assertEquals(State.EMPTY, opening.upkeep());
            assertEquals(Map.of(IRON, of(1)), opening.stock().balances());
            assertTrue(opening.extraction().isEmpty());
        }
        assertEquals(List.of(opening.stock(), opening.stock()), trialStocks);
        var valid = new ColonySimulation(decision -> Set.of("A"), DAILY);
        var committed = advance(valid, opening, end, first, second);
        assertTrue(committed.state().stock().balances().isEmpty());
        assertEquals(Map.of(IRON, of(1)), committed.upkeep().prepaid());
        assertTrue(committed.state().extraction().isEmpty());
        assertEquals(Set.of("A"), committed.state().upkeep().operating());
    }

    @ParameterizedTest
    @CsvSource({"1,1,false", "2,0,false", "2,1,true"})
    void plantWorkRequiresFundableRecipeAfterUpkeepAndUsableInputs(long iron, long water, boolean supported) {
        var sim = new ColonySimulation(decision -> {
            assertFalse(decision.feasible().test(Set.of("plant")));
            return Set.of();
        }, DAILY);
        var plant = new Facility("plant", Map.of(IRON, of(1), ENERGY, of(5)), List.of(),
                Map.of("generator", of(1)), Map.of());
        var recipe = new Recipe("generator", Map.of(IRON, of(1), WATER, of(1)), Map.of(ENERGY, of(20)));
        var opening = sim.open(START, new Stock(Map.of(IRON, of(iron), WATER, of(water))), Storage.UNLIMITED,
                List.of(), List.of(new RecipePool(recipe, ZERO)), CATALOG, Map.of(), new Residents(0), List.of(plant));
        assertEquals(supported, opening.state().upkeep().operating().contains("plant"));
        assertEquals(supported ? Map.of(IRON, of(1)) : Map.of(), opening.upkeep().prepaid());
        assertEquals(supported, opening.state().pools().getFirst().fundedProgress().isPresent());
        assertEquals(supported ? ZERO : of(iron), opening.state().stock().available(IRON));
        var elapsed = advance(sim, opening.state(), START.plusSeconds(1800));
        assertEquals(supported ? of(15, 2) : ZERO, elapsed.state().stock().available(ENERGY));
    }

    @Test
    void paidButIdleRecipeFacilityStillOwesUpkeepAndFundedProgressSurvivesCapacityLoss() {
        var sim = new ColonySimulation(decision -> Set.of(), DAILY);
        var recipe = new Recipe("works", Map.of(IRON, of(1), WATER, of(1)), Map.of(STEEL, of(1)));
        var works = new Facility("A", Map.of(ENERGY, of(2)), List.of(), Map.of("works", of(1)), Map.of());
        var start = sim.open(START, new Stock(Map.of(ENERGY, of(1), IRON, of(1), WATER, of(1, 4))), Storage.UNLIMITED,
                List.of(), List.of(new RecipePool(recipe, ZERO)), CATALOG, Map.of(), new Residents(0), List.of(works));
        var result = advance(sim, start.state(), START.plusSeconds(1800));
        assertEquals(Map.of(ENERGY, of(1)), result.upkeep().continuousPaid());
        assertEquals(new RecipePool(recipe, ZERO, Optional.of(of(1, 4))), result.state().pools().getFirst());
        assertTrue(result.state().upkeep().operating().isEmpty());
        assertEquals(ZERO, result.state().stock().available(IRON));
    }
}
