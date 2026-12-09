package de.bwoester.coldfrontier.economycore.simulation;

import de.bwoester.coldfrontier.economycore.catalog.ResourceCatalog;
import de.bwoester.coldfrontier.economycore.catalog.ResourceCatalog.ResourceId;
import de.bwoester.coldfrontier.economycore.production.Extraction;
import de.bwoester.coldfrontier.economycore.production.Recipe;
import de.bwoester.coldfrontier.economycore.production.RecipePool;
import de.bwoester.coldfrontier.economycore.quantity.Quantity;
import de.bwoester.coldfrontier.economycore.simulation.ColonySimulation.*;
import de.bwoester.coldfrontier.economycore.simulation.Upkeep.*;
import de.bwoester.coldfrontier.economycore.stock.Stock;
import de.bwoester.coldfrontier.economycore.stock.Storage;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Predicate;

import static de.bwoester.coldfrontier.economycore.catalog.ResourceCatalog.*;
import static de.bwoester.coldfrontier.economycore.quantity.Quantity.ZERO;
import static de.bwoester.coldfrontier.economycore.quantity.Quantity.of;
import static org.junit.jupiter.api.Assertions.*;

/** Extend in #123 and supply the policy under test. The legal sets below are independent fixture oracles. */
abstract class UpkeepSelectionContract {
    abstract Selection strategy();

    private static final ResourceCatalog CATALOG = ResourceCatalog.coldFrontier();
    private static final Instant START = Instant.EPOCH, AT = START.plusSeconds(60);
    private static Facility demand(String id, ResourceId resource, long rate) {
        return new Facility(id, Map.of(resource, of(rate)), List.of(), Map.of(), Map.of());
    }

    private record Fixture(Stock stock, Storage storage, List<Extraction> groups, List<RecipePool> pools,
                           Residents residents, List<Facility> facilities, Predicate<Set<String>> legal) {}

    private AdvanceResult exercise(Fixture fixture, boolean restoreAndReverse) {
        var invocations = new ArrayList<Set<String>>();
        var policy = strategy();
        var sim = new ColonySimulation(decision -> {
            var ids = decision.candidates().keySet().stream().sorted().toList();
            var ordered = new LinkedHashMap<String, Candidate>();
            for (String id : restoreAndReverse ? ids.reversed() : ids) ordered.put(id, decision.candidates().get(id));
            var input = new Upkeep.Decision(decision.time(), ordered, decision.stock(), decision.paidCoverage(),
                    decision.residentWaterPerHour(), decision.catalog(), decision.independentExtraction(),
                    decision.independentStorage(), decision.independentPools(), decision.feasible());

            // Exercising every trial before calling the policy must have no observable effect.
            for (int mask = 0; mask < (1 << ids.size()); mask++) {
                var trial = new HashSet<String>();
                for (int i = 0; i < ids.size(); i++) {
                    if ((mask & (1 << i)) != 0) trial.add(ids.get(i));
                }
                assertEquals(fixture.legal.test(trial), input.feasible().test(new Proposal(trial, List.of())), trial::toString);
            }
            assertEquals(fixture.stock, input.stock());
            assertTrue(input.paidCoverage().isEmpty());
            var proposal = policy.select(input);
            assertTrue(proposal.restartOrder().isEmpty());
            var selected = proposal.operating();
            assertTrue(ordered.keySet().containsAll(selected));
            assertTrue(fixture.legal.test(selected), selected::toString);
            invocations.add(selected);
            return proposal;
        }, (facility, time) -> Optional.empty());

        // Restore into a new simulation at an intermediate observation with the same future domain inputs.
        var opener = new ColonySimulation();
        var start = opener.open(START, fixture.stock, fixture.storage, List.of(), fixture.pools,
                CATALOG, Map.of(), fixture.residents).state();
        var checkpoint = restoreAndReverse ? opener.advance(start, AT.minusNanos(1), CATALOG, List.of()).state() : start;
        var entries = restoreAndReverse ? fixture.facilities.reversed() : fixture.facilities;
        var inputs = new ArrayList<EffectiveInput>();
        fixture.groups.forEach(group -> inputs.add(new Activation(AT, group)));
        entries.forEach(f -> inputs.add(new Completion(AT, f)));
        var result = sim.advance(checkpoint, AT, CATALOG, inputs);
        assertEquals(List.of(result.state().upkeep().operating()), invocations);
        assertEquals(fixture.facilities.size(), result.upkeep().transitions().size());
        assertTrue(result.upkeep().continuousPaid().isEmpty());
        assertTrue(result.recipes().isEmpty());
        var repeat = sim.advance(result.state(), AT, CATALOG, List.of());
        assertEquals(result.state(), repeat.state());
        assertEquals(new Movements(Map.of(), Map.of(), List.of()), repeat.upkeep());
        return result;
    }

    private AdvanceResult verify(Fixture fixture) {
        var direct = exercise(fixture, false);
        var replay = exercise(fixture, false);
        assertEquals(direct, replay);
        var split = exercise(fixture, true);
        assertEquals(direct.state(), split.state());
        assertEquals(direct.upkeep(), split.upkeep());
        return direct;
    }

    @Test
    void dueMembershipAndOrderAreReproducibleAcrossReplayRestoreAndCandidateIteration() {
        var checkpoint = RecoveryFixture.beforeRetry();
        var results = new ArrayList<Proposal>();
        var states = new ArrayList<Snapshot>();
        for (boolean reverse : List.of(false, false, true)) {
            var policy = strategy();
            var sim = new ColonySimulation(d -> {
                var ids = d.candidates().keySet().stream().sorted().toList();
                var candidates = new LinkedHashMap<String, Candidate>();
                for (String id : reverse ? ids.reversed() : ids) candidates.put(id, d.candidates().get(id));
                var input = new Upkeep.Decision(d.time(), candidates, d.stock(), d.paidCoverage(), d.residentWaterPerHour(),
                        d.catalog(), d.independentExtraction(), d.independentStorage(), d.independentPools(), d.feasible());
                var selectedPair = Set.of("incumbent", "A", "B");
                for (var order : List.of(List.of("A", "B"), List.of("B", "A"))) {
                    assertTrue(input.feasible().test(new Proposal(selectedPair, order)));
                }
                for (var malformed : List.of(List.of("A"), List.of("A", "A", "B"), List.of("A", "B", "blocked"),
                        List.of("A", "later", "B"), List.of("A", "incumbent", "B"))) {
                    assertFalse(input.feasible().test(new Proposal(selectedPair, malformed)));
                }
                assertTrue(input.feasible().test(RecoveryFixture.KEEP));
                assertEquals(Map.of(IRON, of(1)), input.stock().balances());
                assertTrue(input.paidCoverage().isEmpty());
                var result = policy.select(input);
                // Only A and B have support. The incumbent is optional. Any permutation of selected retries is legal.
                assertTrue(Set.of("incumbent", "A", "B").containsAll(result.operating()));
                var due = new HashSet<>(result.operating());
                due.remove("incumbent");
                assertEquals(due.size(), result.restartOrder().size());
                assertEquals(due, Set.copyOf(result.restartOrder()));
                assertTrue(input.feasible().test(result));
                results.add(result);
                return result;
            });
            var opening = reverse ? sim.advance(checkpoint, RecoveryFixture.DUE.minusNanos(1), CATALOG, List.of()).state()
                    : checkpoint;
            var settled = sim.advance(opening, RecoveryFixture.DUE, CATALOG, RecoveryFixture.relief(2));
            states.add(settled.state());
            assertEquals(results.getLast().operating(), settled.state().upkeep().operating());
            assertTrue(sim.advance(settled.state(), RecoveryFixture.DUE, CATALOG, List.of()).upkeep().transitions().isEmpty());
        }
        assertEquals(3, results.size());
        assertEquals(List.of(results.getFirst(), results.getFirst(), results.getFirst()), results);
        assertEquals(List.of(states.getFirst(), states.getFirst(), states.getFirst()), states);
    }

    @Test
    void plantOutputRequiresItsSurvivingSupportedRecipe() {
        var plant = new Facility("plant", Map.of(ENERGY, of(5)), List.of(), Map.of("generator", of(1)), Map.of());
        var recipe = new Recipe("generator", Map.of(WATER, of(1)), Map.of(ENERGY, of(20)));
        // Independent startup energy pays the plant while its funded recipe uses stored water.
        verify(new Fixture(new Stock(Map.of(WATER, of(1))), Storage.UNLIMITED, List.of(new Extraction(ENERGY, 1, of(5))),
                List.of(new RecipePool(recipe, ZERO)), new Residents(0),
                List.of(plant, demand("B", ENERGY, 11), demand("C", ENERGY, 11)),
                set -> set.isEmpty() || set.contains("plant") && set.size() <= 2));
    }

    @Test
    void residentPriorityAndLossOfTheOnlyStoreLimitUpkeep() {
        var store = new Facility("store", Map.of(), List.of(), Map.of(), Map.of(WATER, of(10)));
        var result = verify(new Fixture(new Stock(Map.of()), new Storage(Map.of(WATER, ZERO)),
                List.of(new Extraction(WATER, 1, of(5))), List.of(), new Residents(200),
                List.of(store, demand("small", WATER, 1), demand("large", WATER, 2)),
                set -> set.isEmpty() || set.contains("store") && !set.contains("large")));
        var chosen = result.state().upkeep().operating();
        var hour = new ColonySimulation().advance(result.state(), AT.plusSeconds(3600), CATALOG, List.of());
        assertEquals(chosen.contains("store") ? of(4) : ZERO, hour.drinkingWater().served());
        assertEquals(chosen.contains("small") ? of(1) : ZERO, hour.upkeep().continuousPaid().getOrDefault(WATER, ZERO));
    }

    @Test
    void failedColonyWideRenewalLeavesIronAvailableForTheValidatedSet() {
        var result = verify(new Fixture(new Stock(Map.of(IRON, of(1))), Storage.UNLIMITED, List.of(), List.of(),
                new Residents(0), List.of(demand("iron", IRON, 1), demand("steel", STEEL, 1)),
                set -> !set.contains("steel")));
        boolean usesIron = result.state().upkeep().operating().contains("iron");
        assertEquals(usesIron ? Map.of(IRON, of(1)) : Map.of(), result.upkeep().prepaid());
        assertEquals(result.upkeep().prepaid(), result.state().upkeep().paidCoverage());
        assertEquals(usesIron ? ZERO : of(1), result.state().stock().available(IRON));
    }
}
