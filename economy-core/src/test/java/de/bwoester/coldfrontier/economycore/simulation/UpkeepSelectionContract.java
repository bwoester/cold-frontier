package de.bwoester.coldfrontier.economycore.simulation;

import de.bwoester.coldfrontier.economycore.catalog.ResourceCatalog;
import de.bwoester.coldfrontier.economycore.catalog.ResourceCatalog.ResourceId;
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
import java.util.HashMap;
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
import static de.bwoester.coldfrontier.economycore.simulation.Upkeep.Candidate.*;
import static org.junit.jupiter.api.Assertions.*;

/** Extend in #123 and supply the policy under test. The legal sets below are independent fixture oracles. */
abstract class UpkeepSelectionContract {
    abstract Selection strategy();

    private static final ResourceCatalog CATALOG = ResourceCatalog.coldFrontier();
    private static final Instant START = Instant.EPOCH, AT = START.plusSeconds(60);
    private static BuildingType demand(String id, ResourceId resource, long rate) {
        return new BuildingType(id, Map.of(resource, of(rate)), List.of(), Map.of(), Map.of());
    }

    private record Fixture(Stock stock, Storage storage, List<Extraction> groups, List<RecipePool> pools,
                           Residents residents, List<BuildingType> facilities, Predicate<Set<String>> legal) {}

    private AdvanceResult exercise(Fixture fixture, boolean reverse) {
        var invocations = new ArrayList<Map<String, Long>>();
        var policy = strategy();
        var sim = new ColonySimulation(decision -> {
            var ids = decision.candidates().keySet().stream().sorted().toList();
            var ordered = new LinkedHashMap<Candidate, Long>();
            for (var id : reverse ? ids.reversed() : ids) ordered.put(id, decision.candidates().get(id));
            var input = new Upkeep.Decision(decision.time(), ordered, decision.definitions(), decision.stock(), decision.paidCoverage(),
                    decision.residentWaterPerHour(), decision.catalog(), decision.independentExtraction(),
                    decision.independentStorage(), decision.independentPools(), decision.evaluate());

            // Exercising every trial before calling the policy must have no observable effect.
            for (int mask = 0; mask < (1 << ids.size()); mask++) {
                var trial = new HashMap<Candidate, Long>();
                for (int i = 0; i < ids.size(); i++) {
                    if ((mask & (1 << i)) != 0) trial.put(ids.get(i), 1L);
                }
                var subset = Proposal.all(trial);
                assertEquals(fixture.legal.test(subset.operating().keySet()), input.feasible().test(subset), trial::toString);
            }
            assertEquals(fixture.stock, input.stock());
            assertTrue(input.paidCoverage().isEmpty());
            var proposal = policy.select(input);
            assertTrue(proposal.restartOrder().isEmpty());
            var selected = proposal.operating().keySet();
            assertTrue(ordered.keySet().containsAll(proposal.selected().keySet()));
            assertTrue(fixture.legal.test(selected), selected::toString);
            invocations.add(proposal.operating());
            return proposal;
        }, (facility, time) -> Optional.empty());

        var inventory = reverse ? fixture.facilities.reversed() : fixture.facilities;
        var result = sim.openOperating(AT, fixture.stock, fixture.storage, fixture.groups, fixture.pools,
                CATALOG, Map.of(), fixture.residents, inventory.stream().map(type -> type.units(1)).toList());
        assertEquals(List.of(result.state().upkeep().operating()), invocations);
        assertEquals(fixture.facilities.size() - result.state().upkeep().operating().size(), result.upkeep().transitions().size());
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
                var candidates = new LinkedHashMap<Candidate, Long>();
                for (var id : reverse ? ids.reversed() : ids) candidates.put(id, d.candidates().get(id));
                var input = new Upkeep.Decision(d.time(), candidates, d.definitions(), d.stock(), d.paidCoverage(),
                        d.residentWaterPerHour(), d.catalog(), d.independentExtraction(), d.independentStorage(),
                        d.independentPools(), d.evaluate());
                var selectedPair = Map.of(incumbent("incumbent"), 1L, due("A"), 1L, due("B"), 1L);
                for (var order : List.of(List.of("A", "B"), List.of("B", "A"))) {
                    assertTrue(input.feasible().test(new Proposal(selectedPair,
                            order.stream().map(type -> new Restart(type, 1)).toList())));
                }
                for (var malformed : List.of(List.of("A"), List.of("A", "A", "B"), List.of("A", "B", "blocked"),
                        List.of("A", "later", "B"), List.of("A", "incumbent", "B"))) {
                    assertFalse(input.feasible().test(new Proposal(selectedPair,
                            malformed.stream().map(type -> new Restart(type, 1)).toList())));
                }
                assertTrue(input.feasible().test(RecoveryFixture.KEEP));
                assertEquals(Map.of(IRON, of(1)), input.stock().balances());
                assertTrue(input.paidCoverage().isEmpty());
                var result = policy.select(input);
                // Only A and B have support. The incumbent is optional. Any permutation of selected retries is legal.
                assertTrue(Set.of("incumbent", "A", "B").containsAll(result.operating().keySet()));
                var due = new HashSet<>(result.operating().keySet());
                due.remove("incumbent");
                assertEquals(due.size(), result.restartOrder().size());
                assertEquals(due, Set.copyOf(result.restartOrder().stream().map(Restart::type).toList()));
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
    void partialQuantitiesAndOrderAreReproducibleWithSplitInventory() {
        var type = demand("service", ENERGY, 1);
        var results = new ArrayList<Proposal>();
        var decisions = new ArrayList<AdvanceResult>();
        for (var inventory : List.of(List.of(type.units(6)), List.of(type.units(2), type.units(4)))) {
            var empty = new ColonySimulation(d -> Proposal.all(Map.of())).openOperating(START, new Stock(Map.of()),
                    Storage.UNLIMITED, List.of(), List.of(), CATALOG, Map.of(), new Residents(0), inventory);
            var policy = strategy();
            var sim = new ColonySimulation(d -> {
                assertEquals(Map.of(due("service"), 6L), d.candidates());
                for (long n = 1; n <= 7; n++) {
                    var proposed = Proposal.all(Map.of(due("service"), n));
                    assertEquals(n <= 3, d.feasible().test(proposed));
                }
                var answer = policy.select(d);
                assertTrue(d.feasible().test(answer));
                assertTrue(answer.operating().getOrDefault("service", 0L) <= 3);
                results.add(answer);
                return answer;
            });
            var at = RecoveryFixture.DUE;
            var result = sim.advance(empty.state(), at, CATALOG, List.of(new Activation(at, new Extraction(ENERGY, 1, of(3)))));
            assertEquals(results.getLast().operating(), result.state().upkeep().operating());
            assertEquals(6, result.upkeep().transitions().stream().mapToLong(Transition::count).sum());
            decisions.add(result);
        }
        assertEquals(2, results.size());
        assertEquals(results.getFirst(), results.getLast());
        assertEquals(decisions.getFirst(), decisions.getLast());
    }

    @Test
    void plantOutputRequiresItsSurvivingSupportedRecipe() {
        var plant = new BuildingType("plant", Map.of(ENERGY, of(5)), List.of(), Map.of("generator", of(1)), Map.of());
        var recipe = new Recipe("generator", Map.of(WATER, of(1)), Map.of(ENERGY, of(20)));
        // Independent startup energy pays the plant while its funded recipe uses stored water.
        verify(new Fixture(new Stock(Map.of(WATER, of(1))), Storage.UNLIMITED, List.of(new Extraction(ENERGY, 1, of(5))),
                List.of(new RecipePool(recipe, ZERO)), new Residents(0),
                List.of(plant, demand("B", ENERGY, 11), demand("C", ENERGY, 11)),
                set -> set.isEmpty() || set.contains("plant") && set.size() <= 2));
    }

    @Test
    void residentPriorityAndLossOfTheOnlyStoreLimitUpkeep() {
        var store = new BuildingType("store", Map.of(), List.of(), Map.of(), Map.of(WATER, of(10)));
        var result = verify(new Fixture(new Stock(Map.of()), new Storage(Map.of(WATER, ZERO)),
                List.of(new Extraction(WATER, 1, of(5))), List.of(), new Residents(200),
                List.of(store, demand("small", WATER, 1), demand("large", WATER, 2)),
                set -> set.isEmpty() || set.contains("store") && !set.contains("large")));
        var chosen = result.state().upkeep().operating();
        var hour = new ColonySimulation().advance(result.state(), AT.plusSeconds(3600), CATALOG, List.of());
        assertEquals(chosen.containsKey("store") ? of(4) : ZERO, hour.drinkingWater().served());
        assertEquals(chosen.containsKey("small") ? of(1) : ZERO, hour.upkeep().continuousPaid().getOrDefault(WATER, ZERO));
    }

    @Test
    void failedColonyWideRenewalLeavesIronAvailableForTheValidatedSet() {
        var result = verify(new Fixture(new Stock(Map.of(IRON, of(1))), Storage.UNLIMITED, List.of(), List.of(),
                new Residents(0), List.of(demand("iron", IRON, 1), demand("steel", STEEL, 1)),
                set -> !set.contains("steel")));
        boolean usesIron = result.state().upkeep().operating().containsKey("iron");
        assertEquals(usesIron ? Map.of(IRON, of(1)) : Map.of(), result.upkeep().prepaid());
        assertEquals(result.upkeep().prepaid(), result.state().upkeep().paidCoverage());
        assertEquals(usesIron ? ZERO : of(1), result.state().stock().available(IRON));
    }
}
