package de.bwoester.coldfrontier.economycore.simulation;

import de.bwoester.coldfrontier.economycore.catalog.ResourceCatalog;
import de.bwoester.coldfrontier.economycore.production.Extraction;
import de.bwoester.coldfrontier.economycore.simulation.ColonySimulation.*;
import de.bwoester.coldfrontier.economycore.simulation.Upkeep.*;
import de.bwoester.coldfrontier.economycore.stock.Stock;
import de.bwoester.coldfrontier.economycore.stock.Storage;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

import static de.bwoester.coldfrontier.economycore.catalog.ResourceCatalog.*;
import static de.bwoester.coldfrontier.economycore.quantity.Quantity.of;
import static de.bwoester.coldfrontier.economycore.simulation.Upkeep.Candidate.*;
import static org.junit.jupiter.api.Assertions.*;

class ConstructionCompletionTest {
    private static final Instant START = Instant.EPOCH;
    private static final ResourceCatalog CATALOG = ResourceCatalog.coldFrontier();
    private static final long NANOS_PER_HOUR = 3_600_000_000_000L;
    private static final BuildingType SOURCE = new BuildingType("source", Map.of(),
            List.of(new Extraction(ENERGY, 1, of(2))), Map.of(), Map.of());
    private static final BuildingType CONSUMER = new BuildingType("consumer", Map.of(ENERGY, of(1), IRON, of(1)),
            List.of(), Map.of(), Map.of());

    @ParameterizedTest
    @ValueSource(ints = {0, 1})
    void rejectsCoincidentCompletionsBeforeAssessingOrBookingAnything(int numerator) {
        var work = new ArrayList<OperatingAssessment.Work>();
        var sim = new ColonySimulation(d -> fail("invalid input must not request a selection"),
                Recovery.EVERY_EIGHT_HOURS, work::add);
        var opening = sim.open(START, new Stock(Map.of(IRON, of(1))), List.of(), List.of(), CATALOG).state();
        work.clear();
        var at = START.plusSeconds(5);
        var first = new Completion(new Time(at, of(numerator, 3)), SOURCE);
        var second = new Completion(new Time(at, of(2L * numerator, 6)), CONSUMER);
        var end = at.plusNanos(1);
        var earlier = new Supply(at.minusSeconds(1), WATER, of(1));
        var error = assertThrows(IllegalArgumentException.class,
                () -> sim.advance(opening, end, CATALOG, List.of(earlier, second, first)));
        assertTrue(error.getMessage().contains("Only one building may complete"));
        assertTrue(work.isEmpty());
        assertEquals(Map.of(IRON, of(1)), opening.stock().balances());
        var valid = sim.advance(opening, end, CATALOG, List.of(first, earlier));
        assertEquals(Map.of("source", 1L), valid.state().upkeep().operating());
        assertEquals(of(1), valid.state().stock().available(IRON));
        assertEquals(of(1), valid.state().stock().available(WATER));
    }

    @Test
    void distinctFractionsOfOnePublicNanosecondSettleInOrderAndAccrueExactWork() {
        var sim = new ColonySimulation();
        var opening = sim.open(START, new Stock(Map.of(IRON, of(1))), List.of(), List.of(), CATALOG).state();
        var floor = START.plusSeconds(1);
        var first = new Completion(new Time(floor, of(1, 4)), SOURCE);
        var second = new Completion(new Time(floor, of(3, 4)), CONSUMER);
        var end = floor.plusNanos(1);
        var inputs = List.of(second, first);
        assertThrows(IllegalArgumentException.class, () -> sim.advance(opening, floor, CATALOG, inputs));
        var result = sim.advance(opening, end, CATALOG, inputs);
        assertEquals(List.of(new Transition(first.exactTime(), SOURCE.id(), Outcome.ACTIVATED, 1),
                new Transition(second.exactTime(), CONSUMER.id(), Outcome.ACTIVATED, 1)), result.upkeep().transitions());
        assertEquals(Map.of(ENERGY, of(3, 2 * NANOS_PER_HOUR)), result.grossExtraction());
        assertEquals(Map.of(ENERGY, of(1, 4 * NANOS_PER_HOUR)), result.upkeep().continuousPaid());
        assertEquals(Map.of(IRON, of(1)), result.upkeep().prepaid());
        assertEquals(Map.of(ENERGY, of(5, 4 * NANOS_PER_HOUR)), result.state().stock().balances());
        var checkpoint = sim.advance(opening, floor, CATALOG, List.of()).state();
        assertEquals(result, new ColonySimulation().advance(checkpoint, end, CATALOG, inputs.reversed()));
    }

    @Test
    void losingTwentyOperatingPumpsNeedsOnlyTwoPreCompletionFlowChecks() {
        var old = new Extraction(ENERGY, 1, of(20));
        var pumps = new ArrayList<BuildingType>();
        for (int i = 0; i < 20; i++) {
            pumps.add(new BuildingType("pump-" + i, Map.of(ENERGY, of(1)),
                    List.of(new Extraction(WATER, 1, of(1001 + i, 1000))), Map.of(), Map.of()));
        }
        var opening = new ColonySimulation().openOperating(START, new Stock(Map.of()), Storage.UNLIMITED,
                List.of(old), List.of(), CATALOG, Map.of(), new Residents(0), pumps.stream().map(type -> type.units(1)).toList());
        var plant = new BuildingType("plant", Map.of(WATER, of(10)), List.of(old), Map.of(), Map.of());
        var checks = new AtomicInteger();
        var sim = new ColonySimulation(d -> {
            assertEquals(2, checks.get());
            assertFalse(d.feasible().test(Proposal.all(d.candidates())));
            return Proposal.all(Map.of());
        }, Recovery.EVERY_EIGHT_HOURS, step -> {
            if (step == OperatingAssessment.Work.COMPLETION_CLAIM) assertTrue(checks.incrementAndGet() <= 4);
        });
        var at = START.plusSeconds(3600);
        var inputs = List.of(new Purchase("drain", at, 1, WATER, of(20210, 1000)), new Shutdown(at, old),
                new Completion(at, plant));
        var result = sim.advance(opening.state(), at, CATALOG, inputs);
        assertEquals(4, checks.get());
        assertTrue(result.state().upkeep().operating().isEmpty());
    }

    @Test
    void aFinishingProducerCannotReuseTheIncumbentsEnergyClaim() {
        var incumbent = new BuildingType("mine", Map.of(ENERGY, of(1)), List.of(), Map.of(), Map.of());
        var plant = new BuildingType("plant", Map.of(ENERGY, of(1)), List.of(new Extraction(ENERGY, 1, of(2))),
                Map.of(), Map.of());
        var keep = Proposal.all(Map.of(incumbent("mine"), 1L));
        var sim = new ColonySimulation(d -> {
            assertFalse(d.feasible().test(Proposal.all(Map.of(incumbent("mine"), 1L, completion("plant"), 1L))));
            assertTrue(d.feasible().test(Proposal.all(Map.of(completion("plant"), 1L))));
            return keep;
        });
        var opening = sim.openOperating(START, new Stock(Map.of()), Storage.UNLIMITED,
                List.of(new Extraction(ENERGY, 1, of(1))), List.of(), CATALOG, Map.of(), new Residents(0), List.of(incumbent.units(1)));
        var at = START.plusSeconds(5);
        var result = sim.advance(opening.state(), at, CATALOG, List.of(new Completion(at, plant)));
        assertEquals(keep.operating(), result.state().upkeep().operating());
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void pumpLosingItsPowerCannotSeedTheReplacementGenerator(boolean independentCooling) {
        var old = new Extraction(ENERGY, 1, of(1));
        var pump = new BuildingType("pump", Map.of(ENERGY, of(1)), List.of(new Extraction(WATER, 1, of(1))), Map.of(), Map.of());
        var plant = new BuildingType("plant", Map.of(WATER, of(1)), List.of(old), Map.of(), Map.of());
        var sim = new ColonySimulation(d -> Proposal.all(Map.of()));
        var opening = sim.openOperating(START, new Stock(Map.of()), Storage.UNLIMITED,
                List.of(old), List.of(), CATALOG, Map.of(), new Residents(0), List.of(pump.units(1)));
        var at = START.plusSeconds(3600);
        // Remove the water actually earned up to t. The trial can use only the post-change flows.
        var inputs = new ArrayList<EffectiveInput>(List.of(new Purchase("drain", at, 1, WATER, of(1)),
                new Shutdown(at, old), new Completion(at, plant)));
        if (independentCooling) inputs.add(new Activation(at, new Extraction(WATER, 1, of(1))));
        var result = sim.advance(opening.state(), at, CATALOG, inputs);
        assertEquals(independentCooling ? Map.of("pump", 1L, "plant", 1L) : Map.of(), result.state().upkeep().operating());
        assertTrue(result.state().stock().balances().isEmpty());
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void onlyIndependentPowerCanStartTheNewProducer(boolean seed) {
        var producer = new BuildingType("generator", Map.of(ENERGY, of(1), IRON, of(1)),
                List.of(new Extraction(ENERGY, 1, of(2))), Map.of(), Map.of());
        var selected = Proposal.all(Map.of(completion(producer.id()), 1L));
        var invalid = new ColonySimulation(d -> {
            assertFalse(d.feasible().test(selected));
            assertEquals(Map.of(IRON, of(1)), d.stock().balances());
            return selected;
        });
        var opening = invalid.open(START, new Stock(Map.of(IRON, of(1))), List.of(), List.of(), CATALOG).state();
        var at = START.plusSeconds(1);
        var inputs = new ArrayList<EffectiveInput>(List.of(new Completion(at, producer)));
        if (seed) {
            inputs.add(new Activation(at, new Extraction(ENERGY, 1, of(1))));
            var started = invalid.advance(opening, at, CATALOG, inputs);
            assertEquals(selected.operating(), started.state().upkeep().operating());
            assertEquals(Map.of(IRON, of(1)), started.upkeep().prepaid());
        } else {
            var error = assertThrows(IllegalArgumentException.class, () -> invalid.advance(opening, at, CATALOG, inputs));
            assertEquals("Infeasible upkeep selection", error.getMessage());
            var off = new ColonySimulation(d -> Proposal.all(Map.of())).advance(opening, at, CATALOG, inputs);
            assertEquals(opening.stock(), off.state().stock());
            assertTrue(off.upkeep().prepaid().isEmpty());
            assertTrue(off.state().extraction().isEmpty());
        }
    }
}
