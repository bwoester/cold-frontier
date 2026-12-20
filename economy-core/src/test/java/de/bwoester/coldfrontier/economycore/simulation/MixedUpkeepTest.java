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
import org.junit.jupiter.params.provider.ValueSource;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static de.bwoester.coldfrontier.economycore.catalog.ResourceCatalog.*;
import static de.bwoester.coldfrontier.economycore.quantity.Quantity.ZERO;
import static de.bwoester.coldfrontier.economycore.quantity.Quantity.of;
import static de.bwoester.coldfrontier.economycore.simulation.Upkeep.Candidate.*;
import static org.junit.jupiter.api.Assertions.*;

class MixedUpkeepTest {
    private static final ResourceCatalog CATALOG = ResourceCatalog.coldFrontier();
    private static final Instant START = Instant.EPOCH;
    private static final long NANOS_PER_HOUR = 3_600_000_000_000L;

    private static BuildingType service(long demand) {
        return new BuildingType("service", Map.of(ENERGY, of(demand)), List.of(), Map.of(), Map.of());
    }

    private static Snapshot open(ColonySimulation sim, long supply, long demand, List<RecipePool> pools) {
        return sim.openOperating(START, new Stock(Map.of(ENERGY, of(1))), Storage.UNLIMITED,
                List.of(new Extraction(ENERGY, 1, of(supply))), pools, CATALOG, Map.of(), new Residents(0),
                List.of(service(demand).units(1))).state();
    }

    private static AdvanceResult advance(ColonySimulation sim, Snapshot state, Instant time, EffectiveInput... inputs) {
        return sim.advance(state, time, CATALOG, List.of(inputs));
    }

    @Test
    void upkeepAndRecipeShareOneExhaustionAndOneSupportedFlow() {
        var sim = new ColonySimulation(decision -> fail("Full upkeep remains supported"));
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
            assertEquals(Map.of("service", 1L), step.state().upkeep().operating());
            assertTrue(step.upkeep().transitions().isEmpty());
            assertEquals(Map.of(), advance(sim, step.state(), at).upkeep().continuousPaid());
            state = step.state();
        }
        assertEquals(direct.state(), state);
        assertEquals(of(5), direct.recipes().get("consumer").consumed().get(ENERGY));
        assertEquals(of(6), direct.upkeep().continuousPaid().get(ENERGY));
    }

    @ParameterizedTest(name = "{0}h retry (24h is an alternative test strategy)")
    @ValueSource(ints = {8, 24})
    void exactRetryBetweenAdjacentPublicInstantsAcrossPartitionsAndFreshRestore(int hours) {
        Recovery schedule = hours == 8 ? Recovery.EVERY_EIGHT_HOURS : (facility, time) -> Optional.of(of(24));
        var sim = new ColonySimulation(decision -> Proposal.all(Map.of()), schedule);
        var opening = open(sim, 3, 10, List.of());
        Instant lower = START.plusSeconds(hours * 3600).plusNanos(514_285_714_285L);
        Instant upper = lower.plusNanos(1);
        var fullSupply = new Activation(lower, new Extraction(ENERGY, 1, of(7)));
        var direct = advance(sim, opening, upper, fullSupply);
        var prefix = advance(sim, opening, lower, fullSupply);
        var checkpoint = prefix.state();
        assertTrue(checkpoint.upkeep().operating().isEmpty());
        assertEquals(Map.of(Group.waiting("service", new Time(lower, of(5, 7))), 1L), checkpoint.upkeep().groups());
        assertEquals(Map.of(ENERGY, of(10, 7)), prefix.upkeep().continuousPaid());
        var shutdown = new Transition(new Time(START.plusNanos(514_285_714_285L), of(5, 7)), "service", Outcome.DISABLED, 1);
        assertEquals(List.of(shutdown), prefix.upkeep().transitions());

        var split = advance(sim, checkpoint, upper);
        var fresh = new ColonySimulation(decision -> Proposal.all(Map.of()), schedule);
        var restored = advance(fresh, checkpoint, upper);
        assertEquals(split, restored);
        assertEquals(direct.state(), restored.state());
        var retry = new Transition(new Time(lower, of(5, 7)), "service", Outcome.RECOVERED, 1);
        assertEquals(List.of(retry), restored.upkeep().transitions());
        assertEquals(List.of(shutdown, retry), direct.upkeep().transitions());
        assertEquals(Map.of("service", 1L), restored.state().upkeep().operating());
        assertTrue(restored.state().upkeep().groups().keySet().stream().allMatch(Group::operating));
        Quantity tailPayment = of(20, 7 * NANOS_PER_HOUR);
        assertEquals(Map.of(ENERGY, tailPayment), restored.upkeep().continuousPaid());
        assertEquals(Map.of(ENERGY, of(10, 7).add(tailPayment)), direct.upkeep().continuousPaid());
        assertEquals(new Movements(Map.of(), Map.of(), List.of()), advance(fresh, restored.state(), upper).upkeep());
    }

    @Test
    void supplyAtExactExhaustionKeepsTheFacilityRunningAndLaterSupplyDoesNotRetryIt() {
        var sim = new ColonySimulation(decision -> Proposal.all(Map.of()));
        var opening = open(sim, 8, 10, List.of());
        Instant empty = START.plusSeconds(1800);
        var addition = new Extraction(ENERGY, 1, of(2));
        var onTime = advance(sim, opening, empty, new Activation(empty, addition));
        assertEquals(Map.of("service", 1L), onTime.state().upkeep().operating());
        assertTrue(onTime.upkeep().transitions().isEmpty());
        assertEquals(Map.of(ENERGY, of(5)), onTime.upkeep().continuousPaid());
        var later = empty.plusNanos(1);
        var tooLate = advance(sim, opening, later, new Activation(later, addition));
        assertTrue(tooLate.state().upkeep().operating().isEmpty());
        assertEquals(List.of(new Transition(new Time(empty, ZERO), "service", Outcome.DISABLED, 1)), tooLate.upkeep().transitions());
    }

    @ParameterizedTest
    @CsvSource({"1,1,false", "2,0,false", "2,1,true"})
    void plantWorkRequiresFundableRecipeAfterUpkeepAndUsableInputs(long iron, long water, boolean supported) {
        var sim = new ColonySimulation(decision -> {
            assertFalse(decision.feasible().test(Proposal.all(Map.of(incumbent("plant"), 1L))));
            return Proposal.all(Map.of());
        });
        var plant = new BuildingType("plant", Map.of(IRON, of(1), ENERGY, of(5)), List.of(),
                Map.of("generator", of(1)), Map.of());
        var recipe = new Recipe("generator", Map.of(IRON, of(1), WATER, of(1)), Map.of(ENERGY, of(20)));
        // Bridge the first hour from stock. The next recipe bill and upkeep renewal
        // compete for the same iron at the exact exhaustion boundary of this operating plant.
        var start = sim.openOperating(START, new Stock(Map.of(IRON, of(1), ENERGY, of(5))), Storage.UNLIMITED,
                List.of(), List.of(new RecipePool(recipe, ZERO)), CATALOG, Map.of(), new Residents(0), List.of(plant.units(1)));
        assertEquals(Map.of("plant", 1L), start.state().upkeep().operating());
        var boundary = START.plusSeconds(3600);
        var receipts = new ArrayList<EffectiveInput>();
        receipts.add(new Supply(boundary, IRON, of(iron)));
        if (water > 0) receipts.add(new Supply(boundary, WATER, of(water)));
        var renewal = sim.advance(start.state(), boundary, CATALOG, receipts);
        assertEquals(supported, renewal.state().upkeep().operating().containsKey("plant"));
        assertEquals(supported ? Map.of(IRON, of(1)) : Map.of(), renewal.upkeep().prepaid());
        assertEquals(supported, renewal.state().pools().getFirst().fundedProgress().isPresent());
        assertEquals(supported ? ZERO : of(iron), renewal.state().stock().available(IRON));
        var elapsed = advance(sim, renewal.state(), boundary.plusSeconds(1800));
        assertEquals(supported ? of(15, 2) : ZERO, elapsed.state().stock().available(ENERGY));
    }

    @Test
    void residentWaterCannotAlsoCertifyTheStartupOfItsProducer() {
        var pump = new BuildingType("pump", Map.of(WATER, of(1)), List.of(new Extraction(WATER, 1, of(1))),
                Map.of(), Map.of());
        var sim = new ColonySimulation(decision -> {
            assertFalse(decision.feasible().test(Proposal.all(Map.of(completion("pump"), 1L))));
            return Proposal.all(Map.of());
        });
        var opening = sim.open(START, new Stock(Map.of()), Storage.UNLIMITED, List.of(new Extraction(WATER, 1, of(1))),
                List.of(), CATALOG, Map.of(), new Residents(50));
        var input = new Completion(START.plusSeconds(1), pump);
        var rejected = advance(sim, opening.state(), input.effectiveAt(), input);
        assertTrue(rejected.state().upkeep().operating().isEmpty());
        assertEquals(of(1), advance(sim, rejected.state(), input.effectiveAt().plusSeconds(3600)).drinkingWater().served());
    }

    @Test
    void independentInflowCanBeNeededByAFundedStartupRecipe() {
        // The starter recipe uses the chemical flow to start the generator first. Once
        // the generator runs, its energy supports upkeep and the mine can take the chemicals.
        var starter = new Recipe("starter", Map.of(CHEMICAL_ELEMENTS, of(1)), Map.of(ENERGY, of(1)));
        var generator = new BuildingType("generator", Map.of(ENERGY, of(1)), List.of(new Extraction(ENERGY, 1, of(2))),
                Map.of(), Map.of());
        var mine = new BuildingType("mine", Map.of(CHEMICAL_ELEMENTS, of(1)), List.of(new Extraction(ICE, 1, of(1))),
                Map.of(), Map.of());
        var sim = new ColonySimulation(decision -> fail("The generator can start before the mine"));
        var opening = sim.open(START, new Stock(Map.of()), List.of(), List.of(new RecipePool(starter, of(1))), CATALOG);
        var t = START.plusSeconds(1);
        var started = advance(sim, opening.state(), t, new Completion(t, generator),
                new Activation(t, new Extraction(CHEMICAL_ELEMENTS, 1, of(1))));
        var next = t.plusSeconds(1);
        var both = advance(sim, started.state(), next, new Completion(next, mine));
        assertEquals(Map.of("mine", 1L, "generator", 1L), both.state().upkeep().operating());
        var hour = advance(sim, both.state(), next.plusSeconds(3600));
        assertEquals(of(1), hour.state().stock().available(ICE));
        assertEquals(both.state().stock().available(ENERGY).add(of(1)), hour.state().stock().available(ENERGY));
        assertTrue(hour.recipes().isEmpty());
    }

    @ParameterizedTest
    @ValueSource(strings = {"extraction", "capacity", "storage"})
    void fundedRecipeConnectsSuppliersAcrossItsInputAndOutput(String contribution) {
        var water = new Extraction(WATER, 1, of(1));
        var sources = new ArrayList<>(List.of(new Extraction(CHEMICAL_ELEMENTS, 1, of(1))));
        if (!contribution.equals("extraction")) sources.add(water);
        var recipe = new Recipe("generator", Map.of(WATER, of(1)), Map.of(ENERGY, of(1)));
        var pool = new RecipePool(recipe, contribution.equals("capacity") ? ZERO : of(1));
        var storage = contribution.equals("storage") ? new Storage(Map.of(WATER, ZERO)) : Storage.UNLIMITED;
        var upstream = new BuildingType("upstream", Map.of(CHEMICAL_ELEMENTS, of(1)),
                contribution.equals("extraction") ? List.of(water) : List.of(),
                contribution.equals("capacity") ? Map.of("generator", of(1)) : Map.of(),
                contribution.equals("storage") ? Map.of(WATER, of(10)) : Map.of());
        var mine = new BuildingType("mine", Map.of(ENERGY, of(1)), List.of(new Extraction(ICE, 1, of(1))), Map.of(), Map.of());
        var sim = new ColonySimulation(decision -> fail("Upstream capacity supports the mine through the generator"));
        var opening = sim.openOperating(START, new Stock(Map.of()), storage, sources, List.of(pool),
                CATALOG, Map.of(), new Residents(0), List.of(upstream.units(1)));
        var t = START.plusSeconds(1);
        var both = advance(sim, opening.state(), t, new Purchase("use accumulated energy", t, 1, ENERGY, of(1, 3600)),
                new Completion(t, mine));
        assertEquals(Map.of("upstream", 1L, "mine", 1L), both.state().upkeep().operating());
        var hour = advance(sim, both.state(), t.plusSeconds(3600));
        assertEquals(Map.of(ICE, of(1)), hour.state().stock().balances());
        assertEquals(Map.of(CHEMICAL_ELEMENTS, of(1), ENERGY, of(1)), hour.upkeep().continuousPaid());
    }

    @Test
    void establishedCirculationContinuesAfterItsStartupSourceStopsAtEmptyStock() {
        var sim = new ColonySimulation(decision -> fail("Established loop is supported"));
        var source = new Extraction(ENERGY, 1, of(1));
        var a = new BuildingType("A", Map.of(WATER, of(1)), List.of(new Extraction(ENERGY, 1, of(1))), Map.of(), Map.of());
        var b = new BuildingType("B", Map.of(ENERGY, of(1)), List.of(new Extraction(WATER, 1, of(1))), Map.of(), Map.of());
        var seeded = sim.openOperating(START, new Stock(Map.of()), Storage.UNLIMITED, List.of(source), List.of(),
                CATALOG, Map.of(), new Residents(0), List.of(a.units(1), b.units(1)));
        var hour = START.plusSeconds(3600);
        var cutoff = advance(sim, seeded.state(), hour, new Purchase("use stored energy", hour, 1, ENERGY, of(1)),
                new Shutdown(hour, source));
        assertTrue(cutoff.state().stock().balances().isEmpty());
        var running = advance(sim, cutoff.state(), hour.plusSeconds(3600));
        assertEquals(Map.of("A", 1L, "B", 1L), running.state().upkeep().operating());
        assertEquals(Map.of(ENERGY, of(1), WATER, of(1)), running.upkeep().continuousPaid());
        assertEquals(running.upkeep().continuousPaid(), running.grossExtraction());
        assertTrue(running.state().stock().balances().isEmpty());
    }

    @Test
    void paidButIdleRecipeFacilityStillOwesUpkeepAndFundedProgressSurvivesCapacityLoss() {
        var sim = new ColonySimulation(decision -> Proposal.all(Map.of()));
        var recipe = new Recipe("works", Map.of(IRON, of(1), WATER, of(1)), Map.of(STEEL, of(1)));
        var works = new BuildingType("A", Map.of(ENERGY, of(2)), List.of(), Map.of("works", of(1)), Map.of());
        var start = sim.openOperating(START, new Stock(Map.of(ENERGY, of(1), IRON, of(1), WATER, of(1, 4))), Storage.UNLIMITED,
                List.of(), List.of(new RecipePool(recipe, ZERO)), CATALOG, Map.of(), new Residents(0), List.of(works.units(1)));
        var result = advance(sim, start.state(), START.plusSeconds(1800));
        assertEquals(Map.of(ENERGY, of(1)), result.upkeep().continuousPaid());
        assertEquals(new RecipePool(recipe, ZERO, Optional.of(of(1, 4))), result.state().pools().getFirst());
        assertTrue(result.state().upkeep().operating().isEmpty());
        assertEquals(ZERO, result.state().stock().available(IRON));
    }
}
