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
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

import static de.bwoester.coldfrontier.economycore.catalog.ResourceCatalog.*;
import static de.bwoester.coldfrontier.economycore.quantity.Quantity.ZERO;
import static de.bwoester.coldfrontier.economycore.quantity.Quantity.of;
import static org.junit.jupiter.api.Assertions.*;

class MixedUpkeepTest {
    private static final ResourceCatalog CATALOG = ResourceCatalog.coldFrontier();
    private static final Instant START = Instant.EPOCH;
    private static final long NANOS_PER_HOUR = 3_600_000_000_000L;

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
            assertEquals(Set.of("service"), step.state().upkeep().operating());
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
        var sim = new ColonySimulation(decision -> new Proposal(Set.of(), List.of()), schedule);
        var opening = open(sim, 3, 10, List.of());
        Instant lower = START.plusSeconds(hours * 3600).plusNanos(514_285_714_285L);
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
        var fresh = new ColonySimulation(decision -> new Proposal(Set.of(), List.of()), schedule);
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
        var sim = new ColonySimulation(decision -> new Proposal(Set.of(), List.of()));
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
            assertFalse(decision.feasible().test(new Proposal(Set.of("B"), List.of())));
            assertTrue(decision.feasible().test(new Proposal(Set.of("A"), List.of())));
            trialStocks.add(decision.stock());
            return new Proposal(Set.of("B"), List.of());
        });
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
        var valid = new ColonySimulation(decision -> new Proposal(Set.of("A"), List.of()));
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
            assertFalse(decision.feasible().test(new Proposal(Set.of("plant"), List.of())));
            return new Proposal(Set.of(), List.of());
        });
        var plant = new Facility("plant", Map.of(IRON, of(1), ENERGY, of(5)), List.of(),
                Map.of("generator", of(1)), Map.of());
        var recipe = new Recipe("generator", Map.of(IRON, of(1), WATER, of(1)), Map.of(ENERGY, of(20)));
        // Bridge the first hour from stock. The next recipe bill and upkeep renewal
        // compete for the same iron at the exact exhaustion boundary of this operating plant.
        var start = sim.open(START, new Stock(Map.of(IRON, of(1), ENERGY, of(5))), Storage.UNLIMITED,
                List.of(), List.of(new RecipePool(recipe, ZERO)), CATALOG, Map.of(), new Residents(0), List.of(plant));
        assertEquals(Set.of("plant"), start.state().upkeep().operating());
        var boundary = START.plusSeconds(3600);
        var receipts = new ArrayList<EffectiveInput>();
        receipts.add(new Supply(boundary, IRON, of(iron)));
        if (water > 0) receipts.add(new Supply(boundary, WATER, of(water)));
        var renewal = sim.advance(start.state(), boundary, CATALOG, receipts);
        assertEquals(supported, renewal.state().upkeep().operating().contains("plant"));
        assertEquals(supported ? Map.of(IRON, of(1)) : Map.of(), renewal.upkeep().prepaid());
        assertEquals(supported, renewal.state().pools().getFirst().fundedProgress().isPresent());
        assertEquals(supported ? ZERO : of(iron), renewal.state().stock().available(IRON));
        var elapsed = advance(sim, renewal.state(), boundary.plusSeconds(1800));
        assertEquals(supported ? of(15, 2) : ZERO, elapsed.state().stock().available(ENERGY));
    }

    @ParameterizedTest
    @CsvSource({"0,false", "1,true"})
    void coldUpkeepLoopRequiresAnIndependentStart(long inflow, boolean starts) {
        var both = Set.of("A", "B");
        var calls = new ArrayList<Time>();
        var sim = new ColonySimulation(decision -> {
            calls.add(decision.time());
            assertFalse(decision.feasible().test(new Proposal(both, List.of())));
            assertTrue(decision.feasible().test(new Proposal(Set.of(), List.of())));
            return new Proposal(Set.of(), List.of());
        });
        var a = new Facility("A", Map.of(WATER, of(1)), List.of(new Extraction(ENERGY, 1, of(2))),
                Map.of(), Map.of());
        var b = new Facility("B", Map.of(ENERGY, of(1)), List.of(new Extraction(WATER, 1, of(2))),
                Map.of(), Map.of());
        var source = new Extraction(ENERGY, 1, of(1));
        var start = sim.open(START, new Stock(Map.of()), new Storage(Map.of(ENERGY, of(10), WATER, of(10))),
                List.of(), List.of(), CATALOG).state();
        var boundary = START.plusSeconds(60);
        var inputs = new ArrayList<EffectiveInput>(List.of(new Completion(boundary, a), new Completion(boundary, b)));
        if (inflow > 0) inputs.add(new Activation(boundary, source));
        var result = sim.advance(start, boundary, CATALOG, inputs);
        assertEquals(starts ? List.of() : List.of(new Time(boundary, ZERO)), calls);
        assertEquals(starts ? both : Set.of(), result.state().upkeep().operating());
        assertTrue(result.state().stock().balances().isEmpty());
        assertTrue(result.grossExtraction().isEmpty());
        assertTrue(result.upkeep().continuousPaid().isEmpty());
        var hour = advance(sim, result.state(), boundary.plusSeconds(3600));
        assertEquals(starts ? Map.of(ENERGY, of(3), WATER, of(2)) : Map.of(), hour.grossExtraction());
        assertEquals(starts ? Map.of(ENERGY, of(1), WATER, of(1)) : Map.of(), hour.upkeep().continuousPaid());
        assertEquals(starts ? Map.of(ENERGY, of(2), WATER, of(1)) : Map.of(), hour.state().stock().balances());
        assertTrue(hour.storageLoss().isEmpty());
        if (!starts) {
            var invalid = new ColonySimulation(decision -> new Proposal(both, List.of()));
            assertThrows(IllegalArgumentException.class, () -> invalid.advance(start, boundary, CATALOG, inputs));
        }
    }

    @ParameterizedTest
    @CsvSource({"1,true", "2,false"})
    void twoProducersCannotBothClaimTheSameStartupSupply(long waterToGenerate, boolean starts) {
        var sim = new ColonySimulation(decision -> new Proposal(Set.of(), List.of()));
        var result = sim.open(START, new Stock(Map.of()), Storage.UNLIMITED,
                List.of(new Extraction(ENERGY, 1, of(1))), List.of(), CATALOG, Map.of(), new Residents(0),
                pumpLoop(waterToGenerate));
        assertEquals(starts ? Set.of("A", "B", "C") : Set.of(), result.state().upkeep().operating());
    }

    private static List<Facility> pumpLoop(long waterToGenerate) {
        var pump = new Extraction(WATER, 1, of(1));
        var a = new Facility("A", Map.of(ENERGY, of(1)), List.of(pump), Map.of(), Map.of());
        var b = new Facility("B", Map.of(ENERGY, of(1)), List.of(pump), Map.of(), Map.of());
        var generator = new Facility("C", Map.of(WATER, of(waterToGenerate)),
                List.of(new Extraction(ENERGY, 1, of(2))), Map.of(), Map.of());
        return List.of(a, b, generator);
    }

    @ParameterizedTest
    @CsvSource({"0,0,0", "1,25,0", "1,25,1"})
    void independentIceMinesDoNotMultiplyStartupOrderings(long upkeep, long independentSupply, long energyHundredths) {
        var facilities = new ArrayList<>(pumpLoop(2));
        var sources = new ArrayList<>(List.of(new Extraction(ENERGY, 1, of(1))));
        var storage = new Storage(Map.of(CHEMICAL_ELEMENTS, of(100)));
        int loopStates = rejectedStartupStates(facilities, sources, storage, Integer.MAX_VALUE);
        assertTrue(loopStates > 0, "The failing loop exercises the ordering search");

        if (independentSupply > 0) sources.add(new Extraction(CHEMICAL_ELEMENTS, 1, of(independentSupply)));
        Map<ResourceId, Quantity> mineUpkeep = upkeep == 0 ? Map.of() : Map.of(CHEMICAL_ELEMENTS, of(upkeep));
        var mines = iceMines(mineUpkeep, energyHundredths);
        facilities.addAll(mines);
        var mineIds = new HashSet<String>();
        mines.forEach(mine -> mineIds.add(mine.id()));
        assertEquals(loopStates, rejectedStartupStates(facilities, sources, storage, loopStates));

        var sim = new ColonySimulation(decision -> {
            assertFalse(decision.feasible().test(new Proposal(decision.candidates().keySet(), List.of())));
            assertTrue(decision.feasible().test(new Proposal(mineIds, List.of())));
            return new Proposal(mineIds, List.of());
        });
        var opening = sim.open(START, new Stock(Map.of()), storage, sources, List.of(),
                CATALOG, Map.of(), new Residents(0), facilities);
        assertEquals(mineIds, opening.state().upkeep().operating());
        var hour = advance(sim, opening.state(), START.plusSeconds(3600));
        assertEquals(of(20), hour.grossExtraction().get(ICE));
        assertEquals(of(independentSupply), hour.grossExtraction().getOrDefault(CHEMICAL_ELEMENTS, ZERO));
        assertEquals(upkeep == 0 ? Map.of() : Map.of(CHEMICAL_ELEMENTS, of(20)), hour.upkeep().continuousPaid());
        var stock = new HashMap<>(Map.of(ICE, of(20), ENERGY, of(100 + 20 * energyHundredths, 100)));
        if (upkeep > 0) stock.put(CHEMICAL_ELEMENTS, of(5));
        assertEquals(stock, hour.state().stock().balances());
        assertTrue(hour.storageLoss().isEmpty());
    }

    private static List<Facility> iceMines(Map<ResourceId, Quantity> upkeep, long energyHundredths) {
        var extraction = new ArrayList<>(List.of(new Extraction(ICE, 1, of(1))));
        if (energyHundredths > 0) extraction.add(new Extraction(ENERGY, 1, of(energyHundredths, 100)));
        var mines = new ArrayList<Facility>();
        for (int i = 0; i < 20; i++) {
            mines.add(new Facility("mine-" + i, upkeep, extraction, Map.of(), Map.of()));
        }
        return mines;
    }

    @Test
    void fullMineOutputPaysForBothPumpsAtTheExactStartupThreshold() {
        var facilities = new ArrayList<>(pumpLoop(2));
        facilities.addAll(iceMines(Map.of(CHEMICAL_ELEMENTS, of(1)), 5));
        var sources = List.of(new Extraction(ENERGY, 1, of(1)), new Extraction(CHEMICAL_ELEMENTS, 1, of(25)));
        var sim = new ColonySimulation(decision -> fail("Both pumps have full startup support"));
        var opening = sim.open(START, new Stock(Map.of()), Storage.UNLIMITED, sources, List.of(),
                CATALOG, Map.of(), new Residents(0), facilities);
        assertEquals(facilities.size(), opening.state().upkeep().operating().size());
        var hour = advance(sim, opening.state(), START.plusSeconds(3600));
        assertEquals(Map.of(ICE, of(20), ENERGY, of(2), CHEMICAL_ELEMENTS, of(5)), hour.state().stock().balances());
        assertEquals(Map.of(ENERGY, of(2), WATER, of(2), CHEMICAL_ELEMENTS, of(20)), hour.upkeep().continuousPaid());
        assertTrue(hour.storageLoss().isEmpty());
    }

    @Test
    void residentWaterCannotAlsoCertifyTheStartupOfItsProducer() {
        var pump = new Facility("pump", Map.of(WATER, of(1)), List.of(new Extraction(WATER, 1, of(1))),
                Map.of(), Map.of());
        var sim = new ColonySimulation(decision -> {
            assertFalse(decision.feasible().test(new Proposal(Set.of("pump"), List.of())));
            return new Proposal(Set.of(), List.of());
        });
        var opening = sim.open(START, new Stock(Map.of()), Storage.UNLIMITED, List.of(new Extraction(WATER, 1, of(1))),
                List.of(), CATALOG, Map.of(), new Residents(50), List.of(pump));
        assertTrue(opening.state().upkeep().operating().isEmpty());
        assertEquals(of(1), advance(sim, opening.state(), START.plusSeconds(3600)).drinkingWater().served());
    }

    @Test
    void independentInflowCanBeNeededByAFundedStartupRecipe() {
        // The starter recipe uses the chemical flow to start the generator first. Once
        // the generator runs, its energy supports upkeep and the mine can take the chemicals.
        var starter = new Recipe("starter", Map.of(CHEMICAL_ELEMENTS, of(1)), Map.of(ENERGY, of(1)));
        var generator = new Facility("generator", Map.of(ENERGY, of(1)), List.of(new Extraction(ENERGY, 1, of(2))),
                Map.of(), Map.of());
        var mine = new Facility("mine", Map.of(CHEMICAL_ELEMENTS, of(1)), List.of(new Extraction(ICE, 1, of(1))),
                Map.of(), Map.of());
        var sim = new ColonySimulation(decision -> fail("The generator can start before the mine"));
        var opening = sim.open(START, new Stock(Map.of()), Storage.UNLIMITED,
                List.of(new Extraction(CHEMICAL_ELEMENTS, 1, of(1))), List.of(new RecipePool(starter, of(1))),
                CATALOG, Map.of(), new Residents(0), List.of(mine, generator));
        assertEquals(Set.of("mine", "generator"), opening.state().upkeep().operating());
        var hour = advance(sim, opening.state(), START.plusSeconds(3600));
        assertEquals(Map.of(ICE, of(1), ENERGY, of(1)), hour.state().stock().balances());
        assertTrue(hour.recipes().isEmpty());
    }

    @Test
    void startupOrderingCanUseCapacityOfAnIndependentlyFundedSupplier() {
        var facilities = new ArrayList<>(pumpLoop(1));
        var starter = new Recipe("starter", Map.of(CHEMICAL_ELEMENTS, of(1)), Map.of(ENERGY, of(1)));
        facilities.add(new Facility("seed", Map.of(IRON, of(1)),
                List.of(new Extraction(CHEMICAL_ELEMENTS, 1, of(1))), Map.of("starter", of(1)), Map.of(ENERGY, of(10))));
        var sim = new ColonySimulation(decision -> fail("The seed can start one pump, then the generator"));
        var opening = sim.open(START, new Stock(Map.of(IRON, of(1))), new Storage(Map.of(ENERGY, ZERO)),
                List.of(), List.of(new RecipePool(starter, ZERO)), CATALOG, Map.of(), new Residents(0), facilities);
        assertEquals(Set.of("A", "B", "C", "seed"), opening.state().upkeep().operating());
        assertEquals(Map.of(IRON, of(1)), opening.upkeep().prepaid());
        var halfHour = advance(sim, opening.state(), START.plusSeconds(1800));
        assertEquals(Map.of(ENERGY, of(1, 2), WATER, of(1, 2)), halfHour.state().stock().balances());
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
        var upstream = new Facility("upstream", Map.of(CHEMICAL_ELEMENTS, of(1)),
                contribution.equals("extraction") ? List.of(water) : List.of(),
                contribution.equals("capacity") ? Map.of("generator", of(1)) : Map.of(),
                contribution.equals("storage") ? Map.of(WATER, of(10)) : Map.of());
        var mine = new Facility("mine", Map.of(ENERGY, of(1)), List.of(new Extraction(ICE, 1, of(1))), Map.of(), Map.of());
        var sim = new ColonySimulation(decision -> fail("Upstream capacity supports the mine through the generator"));
        var opening = sim.open(START, new Stock(Map.of()), storage, sources, List.of(pool),
                CATALOG, Map.of(), new Residents(0), List.of(upstream, mine));
        assertEquals(Set.of("upstream", "mine"), opening.state().upkeep().operating());
        var hour = advance(sim, opening.state(), START.plusSeconds(3600));
        assertEquals(Map.of(ICE, of(1)), hour.state().stock().balances());
        assertEquals(Map.of(CHEMICAL_ELEMENTS, of(1), ENERGY, of(1)), hour.upkeep().continuousPaid());
    }

    private static int rejectedStartupStates(List<Facility> facilities, List<Extraction> sources, Storage storage, int budget) {
        var candidates = new HashMap<String, Candidate>();
        facilities.forEach(f -> candidates.put(f.id(), new Candidate(f, Eligibility.COMPLETED)));
        var assessment = new OperatingAssessment(CATALOG, candidates, new Stock(Map.of()), Map.of(), ZERO,
                sources, storage, List.of(), Map.of());
        var states = new AtomicInteger();
        assertTrue(assessment.assess(new Proposal(candidates.keySet(), List.of()), work -> {
            if (work != OperatingAssessment.Work.STARTUP_SUBSET) return;
            int count = states.incrementAndGet();
            assertTrue(count <= budget, () -> "Expanded " + count + " states, budget " + budget);
        }).isEmpty());
        return states.get();
    }

    @Test
    void establishedCirculationContinuesAfterItsStartupSourceStopsAtEmptyStock() {
        var sim = new ColonySimulation(decision -> fail("Established loop is supported"));
        var source = new Extraction(ENERGY, 1, of(1));
        var a = new Facility("A", Map.of(WATER, of(1)), List.of(new Extraction(ENERGY, 1, of(1))), Map.of(), Map.of());
        var b = new Facility("B", Map.of(ENERGY, of(1)), List.of(new Extraction(WATER, 1, of(1))), Map.of(), Map.of());
        var seeded = sim.open(START, new Stock(Map.of()), Storage.UNLIMITED, List.of(source), List.of(),
                CATALOG, Map.of(), new Residents(0), List.of(a, b));
        var hour = START.plusSeconds(3600);
        var cutoff = advance(sim, seeded.state(), hour, new Purchase("use stored energy", hour, 1, ENERGY, of(1)),
                new Shutdown(hour, source));
        assertTrue(cutoff.state().stock().balances().isEmpty());
        var running = advance(sim, cutoff.state(), hour.plusSeconds(3600));
        assertEquals(Set.of("A", "B"), running.state().upkeep().operating());
        assertEquals(Map.of(ENERGY, of(1), WATER, of(1)), running.upkeep().continuousPaid());
        assertEquals(running.upkeep().continuousPaid(), running.grossExtraction());
        assertTrue(running.state().stock().balances().isEmpty());
    }

    @Test
    void paidButIdleRecipeFacilityStillOwesUpkeepAndFundedProgressSurvivesCapacityLoss() {
        var sim = new ColonySimulation(decision -> new Proposal(Set.of(), List.of()));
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
