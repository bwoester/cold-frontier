package de.bwoester.coldfrontier.economycore.simulation;

import de.bwoester.coldfrontier.economycore.catalog.ResourceCatalog;
import de.bwoester.coldfrontier.economycore.production.Extraction;
import de.bwoester.coldfrontier.economycore.production.Recipe;
import de.bwoester.coldfrontier.economycore.production.RecipePool;
import de.bwoester.coldfrontier.economycore.simulation.ColonySimulation.*;
import de.bwoester.coldfrontier.economycore.simulation.Upkeep.*;
import de.bwoester.coldfrontier.economycore.stock.Stock;
import de.bwoester.coldfrontier.economycore.stock.Storage;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;

import static de.bwoester.coldfrontier.economycore.catalog.ResourceCatalog.*;
import static de.bwoester.coldfrontier.economycore.quantity.Quantity.*;
import static de.bwoester.coldfrontier.economycore.simulation.Upkeep.Candidate.*;
import static de.bwoester.coldfrontier.economycore.simulation.Upkeep.Group.*;
import static de.bwoester.coldfrontier.economycore.simulation.Upkeep.Outcome.*;
import static org.junit.jupiter.api.Assertions.*;

class BuildingInventoryTest {
    private static final ResourceCatalog CATALOG = ResourceCatalog.coldFrontier();
    private static final Instant START = Instant.EPOCH, AT = START.plusSeconds(60);
    private static final Time A = new Time(AT), B = new Time(AT.plusSeconds(28800));
    private static final BuildingType LIGHT = new BuildingType("light", Map.of(ENERGY, of(1)), List.of(), Map.of(), Map.of());
    private static final BuildingType HEAVY = new BuildingType("heavy", Map.of(ENERGY, of(2)), List.of(), Map.of(), Map.of());

    private Snapshot checkpoint(Map<String, BuildingType> types, Map<Group, Long> counts, long energy) {
        return new Snapshot(START, new Stock(Map.of()), List.of(new Extraction(ENERGY, 1, of(energy))),
                Map.of(), List.of(), Storage.UNLIMITED, Map.of(), new Residents(0), new State(types, counts, Map.of()));
    }

    @Test
    void sameTypeInAllThreeRolesAtOneInstantAndFailureMergesWithLaterDeadline() {
        var opening = checkpoint(Map.of("light", LIGHT), Map.of(running("light"), 3L, waiting("light", A), 5L,
                waiting("light", B), 7L, disabled("light"), 2L), 3);
        var sim = new ColonySimulation(d -> {
            assertEquals(Map.of(incumbent("light"), 3L, completion("light"), 1L, due("light"), 4L), d.candidates());
            assertFalse(d.feasible().test(Proposal.all(Map.of(completion("light"), 2L))));
            assertFalse(d.feasible().test(Proposal.all(Map.of(incumbent("light"), 4L))));
            assertFalse(d.feasible().test(Proposal.all(Map.of(due("light"), 5L))));
            return Proposal.all(Map.of(incumbent("light"), 2L, completion("light"), 1L, due("light"), 2L));
        });
        var inputs = List.of(new Completion(AT, LIGHT), new Destruction(AT, waiting("light", A), 1),
                new Activation(AT, new Extraction(ENERGY, 1, of(2))));
        var result = sim.advance(opening, AT, CATALOG, inputs);
        assertEquals(Map.of(running("light"), 5L, waiting("light", B), 10L, disabled("light"), 2L),
                result.state().upkeep().groups());
        assertEquals(List.of(new Transition(A, "light", DISABLED, 1), new Transition(A, "light", ACTIVATED, 1),
                new Transition(A, "light", RETRY_FAILED, 2), new Transition(A, "light", RECOVERED, 2)),
                result.upkeep().transitions());
        assertEquals(result, sim.advance(opening, AT, CATALOG, inputs.reversed()));
        var clear = sim.advance(result.state(), B.instant(), CATALOG, List.of(
                new Destruction(B.instant(), disabled("light"), 2),
                new Destruction(B.instant(), waiting("light", B), 10),
                new Destruction(B.instant(), running("light"), 5)));
        assertEquals(State.EMPTY, clear.state().upkeep());
        assertTrue(clear.upkeep().transitions().isEmpty());
    }

    @Test
    void lossOfServiceAndRejectedConstructionRemainDistinctInTheAudit() {
        var opening = checkpoint(Map.of("light", LIGHT), Map.of(running("light"), 3L), 3);
        var sim = new ColonySimulation(d -> Proposal.all(Map.of(incumbent("light"), 1L)));
        var result = sim.advance(opening, AT, CATALOG, List.of(new Completion(AT, LIGHT),
                new Shutdown(AT, new Extraction(ENERGY, 1, of(3))), new Activation(AT, new Extraction(ENERGY, 1, of(1)))));
        assertEquals(Map.of(running("light"), 1L, waiting("light", B), 3L), result.state().upkeep().groups());
        assertEquals(List.of(new Transition(A, "light", DISABLED, 2),
                new Transition(A, "light", COMPLETED_DISABLED, 1)), result.upkeep().transitions());
    }

    @Test
    void interleavedBatchesPreserveOrderAndExactFractionalDeadlinesAcrossRestore() {
        var first = new Time(AT, of(1, 3));
        var later = new Time(AT, of(2, 3));
        var opening = checkpoint(Map.of("light", LIGHT, "heavy", HEAVY),
                Map.of(running("light"), 7L, waiting("light", first), 4L, waiting("heavy", first), 2L,
                        waiting("light", later), 1L, waiting("heavy", later), 3L), 7);
        var order = List.of(new Restart("light", 2), new Restart("heavy", 2), new Restart("light", 1));
        var selected = Map.of(due("light"), 3L, due("heavy"), 2L);
        var sim = new ColonySimulation(d -> {
            if (d.time().equals(first)) {
                assertEquals(Map.of(incumbent("light"), 7L, due("light"), 4L, due("heavy"), 2L), d.candidates());
                assertFalse(d.feasible().test(new Proposal(selected, order.subList(0, 2))));
                assertFalse(d.feasible().test(new Proposal(selected, List.of(new Restart("light", Long.MAX_VALUE)))));
                assertFalse(d.feasible().test(new Proposal(selected, List.of(new Restart("heavy", 2),
                        new Restart("light", 2), new Restart("light", 2)))));
                return new Proposal(selected, order);
            }
            assertEquals(later, d.time());
            assertEquals(Map.of(incumbent("heavy"), 2L, incumbent("light"), 3L, due("heavy"), 3L,
                    due("light"), 1L), d.candidates());
            return Proposal.all(Map.of(incumbent("heavy"), 2L, incumbent("light"), 3L));
        });
        var end = AT.plusNanos(1);
        var result = sim.advance(opening, end, CATALOG, List.of());
        assertEquals(List.of(new Transition(first, "light", DISABLED, 7),
                new Transition(first, "light", RETRY_FAILED, 1), new Transition(first, "light", RECOVERED, 2),
                new Transition(first, "heavy", RECOVERED, 2), new Transition(first, "light", RECOVERED, 1),
                new Transition(later, "heavy", RETRY_FAILED, 3), new Transition(later, "light", RETRY_FAILED, 1)),
                result.upkeep().transitions());
        var restored = sim.advance(opening, AT, CATALOG, List.of()).state();
        var tail = sim.advance(restored, end, CATALOG, List.of());
        assertEquals(result.state(), tail.state());
        assertEquals(result.upkeep().transitions(), tail.upkeep().transitions());
        assertEquals(8L, tail.state().upkeep().groups().get(waiting("light", first.plusHours(of(8)))));
    }

    @Test
    void countedCapacitiesAreReversibleAndLossUsesOnlyFinalStorage() {
        var type = new BuildingType("works", Map.of(ENERGY, of(1), IRON, of(1, 2)),
                List.of(new Extraction(WATER, 2, of(3))), Map.of("mill", of(1, 2)), Map.of(ICE, of(10)));
        var mill = new Recipe("mill", Map.of(STEEL, of(1)), Map.of(VV4A, of(1)));
        var sim = new ColonySimulation(d -> Proposal.all(Map.of(incumbent("works"), 1L)));
        var opening = sim.openOperating(START, new Stock(Map.of(ICE, of(39), STEEL, of(1), IRON, of(1))),
                new Storage(Map.of(ICE, ZERO)), List.of(new Extraction(ENERGY, 4, of(1))),
                List.of(new RecipePool(mill, ZERO)), CATALOG, Map.of(), new Residents(0), List.of(type.units(4)));
        var cut = START.plusSeconds(900);
        var lost = sim.advance(opening.state(), cut, CATALOG, List.of(new Destruction(cut, running("works"), 2)));
        assertEquals(Map.of(ICE, of(19)), lost.storageLoss());
        assertEquals(Map.of(WATER, of(6), ENERGY, of(1)), lost.grossExtraction());
        assertEquals(Map.of(IRON, of(1, 2)), lost.state().upkeep().paidCoverage());
        assertEquals(new RecipePool(mill, of(1), Optional.of(of(1, 2))), lost.state().pools().getFirst());
        var reduced = sim.advance(opening.state(), cut, CATALOG, List.of(new Destruction(cut, running("works"), 2),
                new Shutdown(cut, new Extraction(ENERGY, 3, of(1)))));
        assertEquals(Map.of(ICE, of(29)), reduced.storageLoss());
        assertEquals(Map.of(ICE, of(10)), reduced.state().storage().finite());
        assertEquals(new RecipePool(mill, of(1, 2), Optional.of(of(1, 2))), reduced.state().pools().getFirst());
        assertEquals(Map.of(ENERGY, of(1), WATER, of(6)), Extraction.poolRates(CATALOG, reduced.state().extraction()));
        var end = cut.plusSeconds(1800);
        var resumed = sim.advance(reduced.state(), end, CATALOG, List.of());
        assertEquals(Optional.of(of(3, 4)), resumed.state().pools().getFirst().fundedProgress());
        assertEquals(Map.of(IRON, of(1, 4)), resumed.state().upkeep().paidCoverage());
        assertEquals(of(9), resumed.state().stock().available(WATER));
    }

    @Test
    void unavailableGroupsAndConflictsCannotCommitOrMaskOneAnother() {
        var start = checkpoint(Map.of("light", LIGHT), Map.of(running("light"), 2L), 2);
        var sim = new ColonySimulation();
        var conflict = new BuildingType("light", Map.of(), List.of(), Map.of(), Map.of());
        var loss = new Destruction(AT, running("light"), 2);
        for (List<? extends EffectiveInput> invalid : List.of(List.of(loss, loss),
                List.of(new Destruction(AT, disabled("light"), 1)),
                List.of(new Destruction(AT, waiting("light", A), 1)),
                List.of(new Completion(AT, conflict)), List.of(loss, new Completion(AT, conflict)))) {
            assertThrows(IllegalArgumentException.class, () -> sim.advance(start, AT, CATALOG, invalid));
        }
        assertThrows(IllegalArgumentException.class, () -> open(List.of(LIGHT.units(1), conflict.units(1))));
        assertThrows(IllegalArgumentException.class, () -> checkpoint(Map.of("wrong", LIGHT), Map.of(running("wrong"), 1L), 1));
        assertThrows(IllegalArgumentException.class, () -> checkpoint(Map.of("light", LIGHT),
                Map.of(waiting("light", new Time(START)), 1L), 0));
        assertThrows(IllegalArgumentException.class, () -> new Group("light", true, Optional.of(A)));
        for (long invalid : List.of(0L, -1L)) {
            assertThrows(IllegalArgumentException.class, () -> LIGHT.units(invalid));
            assertThrows(IllegalArgumentException.class, () -> new Destruction(AT, running("light"), invalid));
            assertThrows(IllegalArgumentException.class, () -> new Restart("light", invalid));
            assertThrows(IllegalArgumentException.class, () -> Proposal.all(Map.of(incumbent("light"), invalid)));
            assertThrows(IllegalArgumentException.class, () -> checkpoint(Map.of("light", LIGHT), Map.of(disabled("light"), invalid), 1));
        }
        assertEquals(Map.of(running("light"), 2L), start.upkeep().groups());
        assertEquals(State.EMPTY, sim.advance(start, AT, CATALOG, List.of(loss)).state().upkeep());
    }

    private AdvanceResult open(List<Batch> batches) {
        return new ColonySimulation().openOperating(START, new Stock(Map.of()), Storage.UNLIMITED,
                List.of(new Extraction(ENERGY, 1, of(1000))), List.of(), CATALOG, Map.of(), new Residents(0), batches);
    }

    @Test
    void checkedLimitsAndOneClaimForTheLargestInterchangeableBatch() {
        long max = Long.MAX_VALUE;
        var waiting = checkpoint(Map.of("light", LIGHT), Map.of(waiting("light", A), max), 0);
        var claims = new AtomicInteger();
        var sim = new ColonySimulation(d -> fail(), Recovery.EVERY_EIGHT_HOURS, work -> {
            if (work == OperatingAssessment.Work.RECOVERY_CLAIM) assertEquals(1, claims.incrementAndGet());
        });
        var result = sim.advance(waiting, AT, CATALOG, List.of(new Activation(AT, new Extraction(ENERGY, 1, of(max)))));
        assertEquals(List.of(new Transition(A, "light", RECOVERED, max)), result.upkeep().transitions());
        assertEquals(1, claims.get());
        assertEquals(Map.of("light", max), result.state().upkeep().operating());
        assertThrows(ArithmeticException.class, () -> open(List.of(LIGHT.units(max), LIGHT.units(1))));
        assertThrows(ArithmeticException.class, () -> checkpoint(Map.of("light", LIGHT),
                Map.of(running("light"), max, disabled("light"), 1L), 1));
        assertThrows(ArithmeticException.class, () -> sim.advance(waiting, AT, CATALOG, List.of(new Completion(AT, LIGHT))));
        var twin = new BuildingType("twin", Map.of(), List.of(new Extraction(WATER, 2, of(1))), Map.of(), Map.of());
        assertThrows(ArithmeticException.class, () -> open(List.of(twin.units(max))));
    }

    @Test
    void equivalentSplitsAndPermutationsHaveTheSameEconomy() {
        var random = new Random(187);
        var sim = new ColonySimulation();
        for (int i = 0; i < 50; i++) {
            int light = random.nextInt(2, 100), heavy = random.nextInt(2, 100);
            int split = random.nextInt(1, light);
            var batches = new ArrayList<>(List.of(LIGHT.units(split), LIGHT.units(light - split), HEAVY.units(heavy)));
            Collections.shuffle(batches, random);
            var start = open(batches);
            assertEquals(open(List.of(HEAVY.units(heavy), LIGHT.units(light))), start);
            var actions = List.of(new Destruction(AT, running("light"), split),
                    new Destruction(AT, running("heavy"), 1), new Completion(AT, LIGHT));
            var end = START.plusSeconds(3600);
            var direct = sim.advance(start.state(), end, CATALOG, actions);
            var mid = sim.advance(start.state(), AT, CATALOG, actions.reversed()).state();
            assertEquals(direct.state(), sim.advance(mid, end, CATALOG, List.of()).state());
            var spent = of(light + 2L * heavy).subtract(of(59L * (split + 1), 60));
            assertEquals(spent, direct.upkeep().continuousPaid().get(ENERGY));
            assertEquals(of(1000).subtract(spent), direct.state().stock().available(ENERGY));
        }
    }
}
