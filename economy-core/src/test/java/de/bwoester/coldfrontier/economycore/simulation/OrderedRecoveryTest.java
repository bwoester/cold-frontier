package de.bwoester.coldfrontier.economycore.simulation;

import de.bwoester.coldfrontier.economycore.production.Extraction;
import de.bwoester.coldfrontier.economycore.production.Recipe;
import de.bwoester.coldfrontier.economycore.production.RecipePool;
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
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

import static de.bwoester.coldfrontier.economycore.catalog.ResourceCatalog.*;
import static de.bwoester.coldfrontier.economycore.quantity.Quantity.*;
import static de.bwoester.coldfrontier.economycore.simulation.RecoveryFixture.*;
import static de.bwoester.coldfrontier.economycore.simulation.Upkeep.Candidate.*;
import static org.junit.jupiter.api.Assertions.*;

class OrderedRecoveryTest {
    private static final Proposal NONE = Proposal.all(Map.of());

    @ParameterizedTest
    @ValueSource(strings = {"missing", "duplicate", "unselected", "unknown", "not due", "incumbent", "over budget"})
    void invalidOrderOrJointClaimRejectsTheWholeDecision(String defect) {
        var order = switch (defect) {
            case "missing" -> List.of("A");
            case "duplicate" -> List.of("A", "A", "B");
            case "unselected" -> List.of("A", "blocked", "B");
            case "unknown" -> List.of("A", "unknown", "B");
            case "not due" -> List.of("A", "later", "B");
            case "incumbent" -> List.of("A", "incumbent", "B");
            default -> List.of("A", "B");
        };
        var checkpoint = beforeRetry();
        var invalid = new Proposal(Map.of(due("A"), 1L, due("B"), 1L, incumbent("incumbent"), 1L),
                order.stream().map(type -> new Restart(type, 1)).toList());
        var valid = new Proposal(Map.of(due("A"), 1L, incumbent("incumbent"), 1L), List.of(new Restart("A", 1)));
        var onlyB = new Proposal(Map.of(due("B"), 1L, incumbent("incumbent"), 1L), List.of(new Restart("B", 1)));
        var inputs = relief(defect.equals("over budget") ? 1 : 2);
        var sim = new ColonySimulation(decision -> {
            assertFalse(decision.feasible().test(invalid));
            assertTrue(decision.feasible().test(valid));
            assertTrue(decision.feasible().test(onlyB));
            assertTrue(decision.feasible().test(KEEP));
            assertEquals(Map.of(IRON, of(1)), decision.stock().balances());
            assertTrue(decision.paidCoverage().isEmpty());
            return invalid;
        });
        for (int attempt = 0; attempt < 2; attempt++) {
            var error = assertThrows(IllegalArgumentException.class, () -> sim.advance(checkpoint, DUE, CATALOG, inputs));
            assertEquals("Infeasible upkeep selection", error.getMessage());
            assertEquals(KEEP.operating(), checkpoint.upkeep().operating());
            assertTrue(checkpoint.upkeep().paidCoverage().isEmpty());
        }
        var result = new ColonySimulation(d -> valid).advance(checkpoint, DUE, CATALOG, inputs);
        assertEquals(valid.operating(), result.state().upkeep().operating());
        assertEquals(Map.of(IRON, of(1)), result.upkeep().prepaid());
        assertEquals(Map.of(), result.state().stock().balances());
        assertEquals(1, result.upkeep().transitions().stream().filter(t -> t.outcome() == Outcome.RECOVERED).count());
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void pumpFirstCannotSupplyTheGeneratorEvenThroughAFundedRecipe(boolean throughRecipe) {
        var pump = new BuildingType("pump", Map.of(ENERGY, of(1), IRON, of(1)),
                throughRecipe ? List.of() : List.of(new Extraction(WATER, 1, of(1))),
                throughRecipe ? Map.of("waterworks", of(1)) : Map.of(), Map.of());
        var generator = new BuildingType("generator", Map.of(WATER, of(1)),
                List.of(new Extraction(ENERGY, 1, of(1))), Map.of(), Map.of());
        var works = new Recipe("waterworks", Map.of(ICE, of(1)), Map.of(WATER, of(1)));
        var pools = throughRecipe ? List.of(new RecipePool(works, ZERO)) : List.<RecipePool>of();
        var checkpoint = new ColonySimulation(d -> NONE).openOperating(START, new Stock(Map.of()), Storage.UNLIMITED,
                List.of(), pools, CATALOG, Map.of(), new Residents(0), List.of(generator.units(1), pump.units(1))).state();
        var attempts = new AtomicInteger();
        var pumpFirst = new Proposal(Map.of(due("generator"), 1L, due("pump"), 1L),
                List.of(new Restart("pump", 1), new Restart("generator", 1)));
        var pumpOnly = new Proposal(Map.of(due("pump"), 1L), List.of(new Restart("pump", 1)));
        var invalid = new ColonySimulation(d -> {
            int before = attempts.get();
            assertFalse(d.feasible().test(pumpFirst));
            assertEquals(2, attempts.get() - before);
            assertFalse(d.feasible().test(new Proposal(pumpFirst.selected(),
                    List.of(new Restart("generator", 1), new Restart("pump", 1)))));
            assertEquals(3, attempts.get() - before);
            assertTrue(d.feasible().test(pumpOnly));
            return pumpFirst;
        }, Recovery.EVERY_EIGHT_HOURS, work -> {
            if (work == OperatingAssessment.Work.RECOVERY_CLAIM) attempts.incrementAndGet();
        });
        var inputs = new ArrayList<>(relief(1));
        inputs.add(new Supply(DUE, ICE, of(2)));
        assertThrows(IllegalArgumentException.class, () -> invalid.advance(checkpoint, DUE, CATALOG, inputs));
        var committed = new ColonySimulation(d -> pumpOnly).advance(checkpoint, DUE, CATALOG, inputs);
        assertEquals(pumpOnly.operating(), committed.state().upkeep().operating());
        assertEquals(of(1), committed.upkeep().prepaid().get(IRON));
        assertEquals(throughRecipe ? of(1) : of(2), committed.state().stock().available(ICE));
        assertEquals(Map.of(Group.waiting("generator", new Time(DUE.plusSeconds(28800))), 1L,
                Group.running("pump"), 1L), committed.state().upkeep().groups());
        var half = new ColonySimulation(d -> NONE).advance(committed.state(), DUE.plusSeconds(1800), CATALOG, List.of());
        assertEquals(of(1, 2), half.state().stock().available(WATER));
        assertEquals(Map.of(ENERGY, of(1, 2)), half.upkeep().continuousPaid());
    }

    @Test
    void independentlyCoveredRetriesShareWaterWithResidentsWithoutAllocatingRecipesForEachClaim() {
        var industry = new RecipePool(new Recipe("industry", Map.of(WATER, of(1)),
                Map.of(CHEMICAL_ELEMENTS, of(1))), of(4));
        var facilities = List.of(new BuildingType("a", Map.of(WATER, of(1)), List.of(), Map.of(), Map.of()),
                new BuildingType("b", Map.of(WATER, of(1)), List.of(), Map.of(), Map.of()));
        var residents = new Residents(100);
        var checkpoint = new ColonySimulation(d -> NONE).openOperating(START, new Stock(Map.of()), Storage.UNLIMITED,
                List.of(new Extraction(WATER, 1, of(2))), List.of(industry), CATALOG, Map.of(), residents,
                facilities.stream().map(type -> type.units(1)).toList()).state();
        var checks = new AtomicInteger();
        var allocations = new AtomicInteger();
        var sim = new ColonySimulation(d -> fail("Both retries have support"), Recovery.EVERY_EIGHT_HOURS, step -> {
            if (step == OperatingAssessment.Work.RECOVERY_CLAIM) checks.incrementAndGet();
        }, (requests, budgets) -> {
            allocations.incrementAndGet();
            return RecipeAllocation.progressive(requests, budgets);
        });
        var result = sim.advance(checkpoint, DUE.plusSeconds(3600), CATALOG,
                List.of(new Activation(DUE, new Extraction(WATER, 1, of(4)))));
        assertEquals(2, checks.get());
        assertEquals(3, allocations.get()); // Checkpoint validation, recovery boundary and hour end.
        assertEquals(Map.of("a", 1L, "b", 1L), result.state().upkeep().operating());
        assertEquals(new DrinkingWater(of(18), ZERO, of(2)), result.drinkingWater());
        assertEquals(of(2), result.upkeep().continuousPaid().get(WATER));
        assertEquals(of(2), result.recipes().get("industry").consumed().get(WATER));
        assertEquals(ZERO, result.state().stock().available(WATER));
    }

    @Test
    void directEnergyAdmissionStillReallocatesWorkForDrinkingAtTheRecoveryBoundary() {
        var water = new Extraction(WATER, 1, of(2));
        var pump = new RecipePool(new Recipe("pump", Map.of(ENERGY, of(1)), Map.of(WATER, of(1))), of(4));
        var mill = new RecipePool(new Recipe("mill", Map.of(ENERGY, of(1)), Map.of(CHEMICAL_ELEMENTS, of(1))), of(8));
        var retry = new BuildingType("service", Map.of(ENERGY, of(1)), List.of(), Map.of(), Map.of());
        var checkpoint = new ColonySimulation(d -> NONE).openOperating(START, new Stock(Map.of()), Storage.UNLIMITED,
                List.of(water), List.of(pump, mill), CATALOG, Map.of(), new Residents(100), List.of(retry.units(1))).state();
        var result = new ColonySimulation().advance(checkpoint, DUE.plusSeconds(3600), CATALOG,
                List.of(new Shutdown(DUE, water), new Activation(DUE, new Extraction(ENERGY, 1, of(5)))));
        assertEquals(Map.of("service", 1L), result.state().upkeep().operating());
        assertEquals(of(1), result.upkeep().continuousPaid().get(ENERGY));
        assertEquals(new DrinkingWater(of(18), ZERO, of(2)), result.drinkingWater());
        assertEquals(of(2), result.recipes().get("pump").produced().get(WATER));
        assertEquals(of(2), result.recipes().get("mill").consumed().get(ENERGY));
        assertEquals(new Time(DUE), result.protectionChanges().getFirst().time());
    }

    @Test
    void onlyEstablishedRecipeOutputCanCoverRetriesBeyondResidentsShare() {
        var pump = new RecipePool(new Recipe("pump", Map.of(ENERGY, of(1)), Map.of(WATER, of(1))), of(1));
        var a = new BuildingType("a", Map.of(WATER, of(1)), List.of(new Extraction(WATER, 1, of(1))), Map.of(), Map.of());
        var b = new BuildingType("b", Map.of(WATER, of(1)), List.of(), Map.of(), Map.of());
        var checkpoint = new ColonySimulation(d -> NONE).openOperating(START, new Stock(Map.of()), Storage.UNLIMITED,
                List.of(new Extraction(WATER, 1, of(2))), List.of(pump), CATALOG, Map.of(), new Residents(100),
                List.of(a.units(1), b.units(1))).state();
        var keepA = new Proposal(Map.of(due("a"), 1L), List.of(new Restart("a", 1)));
        var sim = new ColonySimulation(d -> {
            // The pump can support one retry. A's extra water cannot support B in this round.
            assertFalse(d.feasible().test(Proposal.all(Map.of(due("a"), 1L, due("b"), 1L))));
            assertTrue(d.feasible().test(keepA));
            return keepA;
        });
        var result = sim.advance(checkpoint, DUE, CATALOG, List.of(new Activation(DUE, new Extraction(ENERGY, 1, of(1)))));
        assertEquals(keepA.operating(), result.state().upkeep().operating());
        assertEquals(Map.of(Group.waiting("b", new Time(DUE.plusSeconds(28800))), 1L,
                Group.running("a"), 1L), result.state().upkeep().groups());
        assertEquals(new DrinkingWater(of(16), ZERO, of(2)), result.drinkingWater());
    }

    @Test
    void recoveringWaterProducerCannotUseItsOwnOutputOrResidentWaterToStart() {
        var pump = new BuildingType("pump", Map.of(WATER, of(1)), List.of(new Extraction(WATER, 1, of(2))),
                Map.of(), Map.of());
        var checkpoint = new ColonySimulation(d -> NONE).openOperating(START, new Stock(Map.of()), new Storage(Map.of(WATER, ZERO)),
                List.of(), List.of(), CATALOG, Map.of(), new Residents(50), List.of(pump.units(1))).state();
        var withPump = new Proposal(Map.of(due("pump"), 1L), List.of(new Restart("pump", 1)));
        var sim = new ColonySimulation(d -> {
            assertFalse(d.feasible().test(withPump));
            return NONE;
        });
        var inflow = new Activation(DUE, new Extraction(WATER, 1, of(1)));
        var store = new StorageChange(DUE, WATER, of(1), StoreTransition.ACTIVATION);
        var rejected = sim.advance(checkpoint, DUE, CATALOG, List.of(inflow, store));
        assertTrue(rejected.state().upkeep().operating().isEmpty());
        assertEquals(of(1), rejected.drinkingWater().servedPerHour());
        var enough = sim.advance(checkpoint, DUE, CATALOG, List.of(inflow, store, new Supply(DUE, WATER, of(1, 60))));
        assertEquals(withPump.operating(), enough.state().upkeep().operating());
    }

    @ParameterizedTest
    @CsvSource({"3,0", "4,1", "5,2"})
    void recoveredWaterworksPaysFullUpkeepAndWorksAtTheSupportedRate(int energy, int halfWater) {
        var works = new Recipe("waterworks", Map.of(ICE, of(1), ENERGY, of(2)), Map.of(WATER, of(1)));
        var pump = new BuildingType("pump", Map.of(ENERGY, of(3)), List.of(),
                Map.of("waterworks", of(1)), Map.of());
        var sim = new ColonySimulation(d -> NONE);
        var opening = sim.openOperating(START, new Stock(Map.of(ICE, of(2))), Storage.UNLIMITED, List.of(),
                List.of(new RecipePool(works, ZERO)), CATALOG, Map.of(), new Residents(0), List.of(pump.units(1))).state();
        var recovered = sim.advance(opening, DUE, CATALOG, List.of(new Activation(DUE, new Extraction(ENERGY, 1, of(energy)))));
        assertEquals(Map.of("pump", 1L), recovered.state().upkeep().operating());
        var hour = sim.advance(recovered.state(), DUE.plusSeconds(3600), CATALOG, List.of());
        assertEquals(Map.of(ENERGY, of(3)), hour.upkeep().continuousPaid());
        assertEquals(of(halfWater, 2), hour.state().stock().available(WATER));
        assertEquals(ZERO, hour.state().stock().available(ENERGY));
    }

    @Test
    void eitherExplicitOrderOrKeepingOnlyTheIncumbentCanBeCommitted() {
        var both = Map.of(due("A"), 1L, due("B"), 1L);
        var reversed = new Proposal(both, List.of(new Restart("B", 1), new Restart("A", 1)));
        for (var proposal : List.of(KEEP, reversed, Proposal.all(both))) {
            var result = new ColonySimulation(d -> proposal).advance(beforeRetry(), DUE, CATALOG, relief(2));
            assertEquals(proposal.operating(), result.state().upkeep().operating());
            assertEquals(proposal.restartOrder(), result.upkeep().transitions().stream()
                    .filter(t -> t.outcome() == Outcome.RECOVERED).map(t -> new Restart(t.type(), t.count())).toList());
            assertEquals(proposal.restartOrder().isEmpty() ? Map.of() : Map.of(IRON, of(1)), result.upkeep().prepaid());
        }
    }

    @Test
    void groupDeadlinesFollowFailureRecoveryAndActualExhaustion() {
        var sim = new ColonySimulation(d -> d.candidates().containsKey(incumbent("B"))
                ? Proposal.all(Map.of(incumbent("B"), 1L)) : NONE);
        var a = new BuildingType("A", Map.of(ENERGY, of(1)), List.of(), Map.of(), Map.of());
        var b = new BuildingType("B", Map.of(WATER, of(1)), List.of(), Map.of(), Map.of());
        var opening = sim.openOperating(START, new Stock(Map.of()), Storage.UNLIMITED, List.of(), List.of(), CATALOG,
                Map.of(), new Residents(0), List.of(a.units(1))).state();
        var bOff = START.plusSeconds(900);
        var bDue = DUE.plusSeconds(900);
        var second = DUE.plusSeconds(8 * 3600);
        var exhausted = second.plusSeconds(60);
        var next = exhausted.plusSeconds(8 * 3600);
        List<EffectiveInput> inputs = List.of(new Completion(bOff, b), new Activation(bDue, new Extraction(WATER, 1, of(1))),
                new Supply(second, ENERGY, of(1, 60)));
        var direct = sim.advance(opening, next, CATALOG, inputs);
        assertEquals(List.of(event(bOff, "B", Outcome.COMPLETED_DISABLED), event(DUE, "A", Outcome.RETRY_FAILED),
                event(bDue, "B", Outcome.RECOVERED), event(second, "A", Outcome.RECOVERED),
                event(exhausted, "A", Outcome.DISABLED), event(next, "A", Outcome.RETRY_FAILED)), direct.upkeep().transitions());
        assertEquals(of(1, 60), direct.upkeep().continuousPaid().get(ENERGY));
        assertEquals(Map.of(Group.waiting("A", new Time(next.plusSeconds(28800))), 1L,
                Group.running("B"), 1L), direct.state().upkeep().groups());
        var split = sim.advance(opening, second, CATALOG, inputs);
        assertTrue(split.state().upkeep().groups().keySet().stream().allMatch(Group::operating));
        var tail = sim.advance(split.state(), next, CATALOG, List.of());
        assertEquals(direct.state(), tail.state());
        assertEquals(direct.upkeep().transitions().subList(4, 6), tail.upkeep().transitions());
    }

    private static Transition event(Instant at, String id, Outcome outcome) {
        return new Transition(new Time(at, ZERO), id, outcome, 1);
    }

    @ParameterizedTest
    @CsvSource({"0,0,true", "1,0,false", "1,1,true"})
    void singleReplacementGeneratorKeepsTheIncumbentAcrossTheHandoff(int delaySeconds, int bufferSeconds, boolean continues) {
        var old = new Extraction(ENERGY, 1, of(1));
        var mine = new BuildingType("mine", Map.of(ENERGY, of(1)), List.of(new Extraction(ICE, 1, of(1))), Map.of(), Map.of());
        var cooling = new Extraction(WATER, 1, of(1));
        var generator = new BuildingType("generator", Map.of(WATER, of(1)), List.of(old), Map.of(), Map.of());
        var sim = new ColonySimulation(d -> NONE);
        var opening = sim.openOperating(START, new Stock(bufferSeconds == 0 ? Map.of() : Map.of(ENERGY, of(bufferSeconds, 3600))),
                Storage.UNLIMITED, List.of(old), List.of(), CATALOG, Map.of(), new Residents(0), List.of(mine.units(1))).state();
        var cutoff = START.plusSeconds(60);
        var replacement = cutoff.plusSeconds(delaySeconds);
        var result = sim.advance(opening, replacement.plusSeconds(1), CATALOG, List.of(new Shutdown(cutoff, old),
                new Completion(replacement, generator), new Activation(replacement, cooling)));
        assertEquals(continues, result.state().upkeep().operating().containsKey("mine"));
        assertEquals(continues ? List.of() : List.of(event(cutoff, "mine", Outcome.DISABLED)),
                result.upkeep().transitions().stream().filter(t -> t.type().equals("mine")).toList());
    }

    @Test
    void dueProducerCannotSpendEnergyNeededForAnUninterruptedHandoff() {
        var old = new Extraction(ENERGY, 1, of(1));
        var mine = new BuildingType("mine", Map.of(ENERGY, of(1)), List.of(new Extraction(ICE, 1, of(1))), Map.of(), Map.of());
        var retry = new BuildingType("retry", Map.of(ENERGY, of(1), STEEL, of(1)), List.of(old), Map.of(), Map.of());
        var cooling = new Extraction(WATER, 1, of(1));
        var plant = new BuildingType("plant", Map.of(WATER, of(1)), List.of(old), Map.of(), Map.of());
        var opening = new ColonySimulation(d -> Proposal.all(Map.of(incumbent("mine"), 1L))).openOperating(START, new Stock(Map.of()),
                Storage.UNLIMITED, List.of(old), List.of(), CATALOG, Map.of(), new Residents(0),
                List.of(mine.units(1), retry.units(1))).state();
        var handoff = Proposal.all(Map.of(incumbent("mine"), 1L, completion("plant"), 1L));
        var sim = new ColonySimulation(d -> {
            assertFalse(d.feasible().test(Proposal.all(d.candidates())));
            assertTrue(d.feasible().test(handoff));
            return handoff;
        });
        var result = sim.advance(opening, DUE, CATALOG, List.of(new Supply(DUE, STEEL, of(1)), new Shutdown(DUE, old),
                new Completion(DUE, plant), new Activation(DUE, cooling)));
        assertEquals(handoff.operating(), result.state().upkeep().operating());
        assertEquals(Map.of(Group.waiting("retry", new Time(DUE.plusSeconds(28800))), 1L,
                Group.running("plant"), 1L, Group.running("mine"), 1L), result.state().upkeep().groups());
        assertEquals(of(1), result.state().stock().available(STEEL));
        assertTrue(result.upkeep().transitions().stream().noneMatch(t -> t.type().equals("mine")));
    }

    @ParameterizedTest
    @ValueSource(strings = {"identical pumps", "heterogeneous pumps", "independent mines", "weakly coupled mines", "stock-backed mines"})
    void twentyDueSuppliersUseTheOrderedBudgetWithoutCompletionChecks(String fixture) {
        var facilities = new ArrayList<Batch>();
        var inputs = new ArrayList<EffectiveInput>();
        inputs.add(new Activation(DUE, new Extraction(ENERGY, 1, of(1))));
        boolean mines = fixture.endsWith("mines");
        if (mines) {
            var outputs = new ArrayList<>(List.of(new Extraction(ICE, 1, of(1))));
            if (!fixture.equals("independent mines")) outputs.add(new Extraction(ENERGY, 1, of(1, 100)));
            facilities.add(new BuildingType("mine", Map.of(CHEMICAL_ELEMENTS, of(1)), outputs, Map.of(), Map.of()).units(20));
            if (fixture.equals("stock-backed mines")) inputs.add(new Supply(DUE, CHEMICAL_ELEMENTS, of(20)));
            else inputs.add(new Activation(DUE, new Extraction(CHEMICAL_ELEMENTS, 1, of(25))));
        }
        int count = mines ? 2 : 20;
        boolean varied = fixture.startsWith("heterogeneous");
        for (int i = 0; i < (varied ? count : 1); i++) {
            facilities.add(new BuildingType("pump-" + i, Map.of(ENERGY, of(1)),
                    List.of(new Extraction(WATER, 1, varied ? of(1001 + i, 1000) : of(1))),
                    Map.of(), Map.of()).units(varied ? 1 : count));
        }
        facilities.add(new BuildingType("z-generator", Map.of(WATER, of(mines ? 2 : 10)),
                List.of(new Extraction(ENERGY, 1, of(count))), Map.of(), Map.of()).units(1));
        var checkpoint = new ColonySimulation(d -> NONE).openOperating(START, new Stock(Map.of()),
                new Storage(Map.of(ENERGY, ZERO)), List.of(), List.of(), CATALOG, Map.of(), new Residents(0), facilities).state();
        var restoredStorage = new StorageChange(DUE, ENERGY, of(100), StoreTransition.ACTIVATION);
        inputs.add(restoredStorage);
        var work = new EnumMap<OperatingAssessment.Work, Integer>(OperatingAssessment.Work.class);
        var result = Proposal.all(mines ? Map.of(due("mine"), 20L) : Map.of(due("pump-0"), 1L));
        int initialClaims = mines || varied ? 2 : 1;
        var observed = new ColonySimulation(d -> {
            // Includes checkpoint validation and the initial all-candidate trial before policy invocation.
            assertEquals(2, work.get(OperatingAssessment.Work.ASSESSMENT));
            assertEquals(initialClaims, work.get(OperatingAssessment.Work.RECOVERY_CLAIM));
            assertTrue(d.feasible().test(result));
            return result;
        }, Recovery.EVERY_EIGHT_HOURS, step -> {
            assertNotEquals(OperatingAssessment.Work.COMPLETION_CLAIM, step);
            var visits = work.merge(step, 1, Integer::sum);
            if (step == OperatingAssessment.Work.RECOVERY_CLAIM) assertTrue(visits <= initialClaims + 2);
        });
        var settled = observed.advance(checkpoint, DUE, CATALOG, inputs);
        assertEquals(4, work.get(OperatingAssessment.Work.ASSESSMENT));
        assertEquals(initialClaims + 2, work.get(OperatingAssessment.Work.RECOVERY_CLAIM));
        assertEquals(result.operating(), settled.state().upkeep().operating());
        if (!mines) {
            var claims = new AtomicInteger();
            var ample = new ColonySimulation(d -> fail("All pumps have power and the generator has credited water"),
                    Recovery.EVERY_EIGHT_HOURS, step -> {
                        assertNotEquals(OperatingAssessment.Work.COMPLETION_CLAIM, step);
                        if (step == OperatingAssessment.Work.RECOVERY_CLAIM) {
                            assertTrue(claims.incrementAndGet() <= facilities.size());
                        }
                    });
            var all = ample.advance(checkpoint, DUE, CATALOG, List.of(restoredStorage, new Supply(DUE, WATER, of(1)),
                    new Activation(DUE, new Extraction(ENERGY, 1, of(count)))));
            assertEquals(facilities.size(), all.state().upkeep().operating().size());
            assertEquals(21, all.state().upkeep().operating().values().stream().mapToLong(Long::longValue).sum());
            assertEquals(facilities.size(), claims.get());
        }
        if (fixture.equals("stock-backed mines")) {
            var half = new ColonySimulation(d -> NONE).advance(settled.state(), DUE.plusSeconds(1800), CATALOG, List.of());
            assertEquals(Map.of(CHEMICAL_ELEMENTS, of(10), ENERGY, of(3, 5), ICE, of(10)), half.state().stock().balances());
            assertEquals(Map.of(CHEMICAL_ELEMENTS, of(10)), half.upkeep().continuousPaid());
            assertTrue(half.storageLoss().isEmpty());
            var empty = new ColonySimulation(d -> NONE).advance(half.state(), DUE.plusSeconds(3600), CATALOG, List.of());
            assertTrue(empty.state().upkeep().operating().isEmpty());
            assertEquals(Map.of(CHEMICAL_ELEMENTS, of(10)), empty.upkeep().continuousPaid());
        }
    }

    @Test
    void aSinglePumpWithDecliningSupplyNeedsOneClaimForTheWholeBatch() {
        var pump = new RecipePool(new Recipe("pump", Map.of(ENERGY, of(1)), Map.of(WATER, of(1))), of(12000));
        var users = new BuildingType("user", Map.of(ENERGY, of(1), WATER, of(1)), List.of(), Map.of(), Map.of());
        var opening = new ColonySimulation(d -> NONE).openOperating(START, new Stock(Map.of()), Storage.UNLIMITED,
                List.of(), List.of(pump), CATALOG, Map.of(), new Residents(0), List.of(users.units(6000))).state();
        var checks = new AtomicInteger();
        var sim = new ColonySimulation(d -> NONE, Recovery.EVERY_EIGHT_HOURS, work -> {
            if (work == OperatingAssessment.Work.RECOVERY_CLAIM) checks.incrementAndGet();
        });
        var result = sim.advance(opening, DUE, CATALOG, List.of(new Activation(DUE, new Extraction(ENERGY, 1, of(12000)))));
        assertEquals(1, checks.get());
        assertEquals(Map.of("user", 6000L), result.state().upkeep().operating());
        var shortfall = sim.advance(opening, DUE, CATALOG, List.of(new Activation(DUE, new Extraction(ENERGY, 1, of(11999)))));
        assertTrue(shortfall.state().upkeep().operating().isEmpty());
    }

    @Test
    void laterRecipeReallocationCannotRescueAnUnsupportedIntermediateClaim() {
        var chemical = new Recipe("chemical", Map.of(WATER, of(1)), Map.of(CHEMICAL_ELEMENTS, of(3, 2)));
        var mill = new Recipe("mill", Map.of(WATER, of(1), ENERGY, of(1)), Map.of(IRON, of(1)));
        var pools = List.of(new RecipePool(chemical, of(4)), new RecipePool(mill, of(4)));
        var users = new BuildingType("user", Map.of(ENERGY, of(1), CHEMICAL_ELEMENTS, of(1)),
                List.of(), Map.of(), Map.of());
        var base = new BuildingType("base", Map.of(CHEMICAL_ELEMENTS, of(3, 2)), List.of(), Map.of(), Map.of());
        var opening = new ColonySimulation(d -> NONE).openOperating(START, new Stock(Map.of()), Storage.UNLIMITED,
                List.of(), pools, CATALOG, Map.of(), new Residents(0), List.of(users.units(4))).state();
        // Both pools initially get 2 water/h each. At two restarts 3 chemicals/h cannot cover 3.5.
        // Four restarts would starve the mill of energy, freeing all water for 6 chemicals/h against 5.5.
        var supply = List.of(new Extraction(ENERGY, 1, of(4)), new Extraction(WATER, 1, of(4)));
        var established = new ColonySimulation().openOperating(START, new Stock(Map.of()), Storage.UNLIMITED,
                supply, pools, CATALOG, Map.of(), new Residents(0), List.of(users.units(4), base.units(1)));
        assertEquals(4L, established.state().upkeep().operating().get("user"));
        var sim = new ColonySimulation(d -> {
            assertFalse(d.feasible().test(Proposal.all(d.candidates())));
            assertFalse(d.feasible().test(Proposal.all(Map.of(completion("base"), 1L, due("user"), 2L))));
            return Proposal.all(Map.of(completion("base"), 1L, due("user"), 1L));
        });
        var result = sim.advance(opening, DUE, CATALOG, List.of(new Activation(DUE, supply.getFirst()),
                new Activation(DUE, supply.getLast()), new Completion(DUE, base)));
        assertEquals(Map.of("base", 1L, "user", 1L), result.state().upkeep().operating());
    }
}
