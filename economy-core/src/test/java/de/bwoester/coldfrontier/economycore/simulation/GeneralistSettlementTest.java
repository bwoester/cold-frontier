package de.bwoester.coldfrontier.economycore.simulation;

import de.bwoester.coldfrontier.economycore.quantity.Quantity;
import de.bwoester.coldfrontier.economycore.simulation.AdvancementBenchmark.Counts;
import de.bwoester.coldfrontier.economycore.simulation.AdvancementBenchmark.Path;
import de.bwoester.coldfrontier.economycore.simulation.AdvancementFixtures.Case;
import de.bwoester.coldfrontier.economycore.simulation.AdvancementFixtures.Mode;
import de.bwoester.coldfrontier.economycore.simulation.ColonySimulation.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static de.bwoester.coldfrontier.economycore.catalog.ResourceCatalog.*;
import static de.bwoester.coldfrontier.economycore.quantity.Quantity.*;
import static de.bwoester.coldfrontier.economycore.simulation.AdvancementFixtures.generalist;
import static de.bwoester.coldfrontier.economycore.simulation.OperatingAssessment.Work.*;
import static org.junit.jupiter.api.Assertions.*;

/** One period of the 25-pool measurements. Keep the 24-hour and high-rate sweeps outside CI. */
class GeneralistSettlementTest {
    private static final Duration HOUR = Duration.ofHours(1);

    @ParameterizedTest
    @CsvSource({
            "CONTROL,  25, 25, 1,   1,   1",
            "FUNDING,  25, 25, 1,   1,  25",
            "OUTPUT,   25, 25, 1,   1,  25",
            "UPKEEP,   25, 25, 1,  25,  25",
            "COMBINED, 25, 25, 1,  25,  25",
            "COMBINED, 25, 37, 1,  37,  61",
            "COMBINED, 25,100, 1, 100, 100",
            "COMBINED,100, 25, 1,  28, 100",
            "COMBINED, 25, 25, 2,  26,  50",
            "COMBINED,100, 25, 2,  28, 100"
    })
    void countsDistinctTimesAndPreservesAccounting(Mode mode, int rate, int upkeep, int denominator,
                                                    int aligned, int staggered) {
        for (boolean stagger : List.of(false, true)) {
            var fixture = generalist(mode, rate, upkeep, of(1, denominator), stagger);
            var counts = new Counts();
            var result = AdvancementBenchmark.run(fixture, HOUR, Path.DIRECT, counts).getFirst();
            int boundaries = stagger ? staggered : aligned;
            assertEquals(boundaries, counts.count(BOUNDARY), fixture.name());
            assertEquals(boundaries + 1, counts.count(ASSESSMENT));
            assertEquals(boundaries + 1, counts.count(FLOW));
            assertEquals(boundaries + 1, counts.solves);
            assertEquals(new DrinkingWater(of(2), ZERO, of(2)), result.drinkingWater());
            assertEquals(Map.of(IRON, of(399L * rate), ICE, of(399L * upkeep), STEEL, of(rate)),
                    result.state().stock().balances());
            assertEquals(fixture.start().pools(), result.state().pools());
            assertEquals(fixture.start().upkeep(), result.state().upkeep());
            assertTrue(result.storageLoss().isEmpty());
            assertEquals(25, result.recipes().size());
            var perPool = of(rate, 25);
            var expected = new RecipeMovements(Map.of(IRON, perPool, CHEMICAL_ELEMENTS, perPool),
                    Map.of(STEEL, perPool), perPool);
            result.recipes().values().forEach(movements -> assertEquals(expected, movements));
            boolean prepaid = mode == Mode.COMBINED || mode == Mode.UPKEEP;
            assertEquals(prepaid ? Map.of(ICE, of(upkeep)) : Map.of(), result.upkeep().prepaid());
            assertEquals(prepaid ? Map.of() : Map.of(ICE, of(upkeep)), result.upkeep().continuousPaid());
        }
    }

    /** Independent exact sets for the 24 h counterfactual. Removing a cause only drops its
     * scheduling requirement. Funding and output still refer to the same earned operations. */
    private record Deadlines(Set<Quantity> recipe, Set<Quantity> renewals) {
        static Deadlines day(int rate, int upkeep, Quantity coverage, boolean stagger) {
            var recipe = new HashSet<Quantity>();
            for (int i = 0; i < 25; i++) {
                for (int n = 1; n <= 24 * rate / 25; n++) {
                    recipe.add(of(25L * n - (stagger ? i : 0), rate));
                }
            }
            var renewals = new HashSet<Quantity>();
            for (int k = 0; k < 24 * upkeep; k++) renewals.add(coverage.add(of(k)).divide(of(upkeep)));
            return new Deadlines(recipe, renewals);
        }

        int remaining(boolean output, boolean funding, boolean upkeep) {
            var times = new HashSet<>(Set.of(of(24)));
            if (output || funding) times.addAll(recipe);
            if (upkeep) times.addAll(renewals);
            return times.size();
        }
    }

    @ParameterizedTest
    @CsvSource({
            // R, U, coverage denominator, staggered, total, saved by A+B, saved by C
            " 25, 25, 1, false,  600,    0,  576",
            " 25, 25, 1, true,   600,    0,    0",
            " 25, 37, 1, false,  888,    0,  864",
            " 25, 37, 1, true,  1464,  576,  864",
            " 25,100, 1, false, 2400,    0, 2376",
            " 25,100, 1, true,  2400,    0, 1800",
            "100, 25, 1, false,  672,   72,  576",
            "100, 25, 1, true,  2400, 1800,    0",
            " 25, 25, 2, false,  624,   23,  600",
            " 25, 25, 2, true,  1200,  599,  600"
    })
    void marginalSavingsRetainCallerEndpoint(int rate, int upkeep, int denominator, boolean stagger,
                                            int total, int bothRecipeCauses, int upkeepOnly) {
        var times = Deadlines.day(rate, upkeep, of(1, denominator), stagger);
        assertEquals(total, times.remaining(true, true, true));
        assertEquals(total, times.remaining(false, true, true));
        assertEquals(total, times.remaining(true, false, true));
        assertEquals(bothRecipeCauses, total - times.remaining(false, false, true));
        assertEquals(upkeepOnly, total - times.remaining(true, true, false));
        assertEquals(1, times.remaining(false, false, false));
    }

    @Test
    void identicalAllocationInputsAcrossRenewalsCanChangeAtACoincidentCompletion() {
        var fixture = generalist(Mode.COMBINED, 25, 25, of(1), true);
        var budgets = new ArrayList<Quantity>();
        var requests = new HashSet<Map<String, Map<ResourceId, Quantity>>>();
        var simulation = new ColonySimulation(fixture.selection(), Upkeep.Recovery.EVERY_EIGHT_HOURS,
                work -> {}, (rows, supply) -> {
                    requests.add(rows);
                    budgets.add(supply.get(CHEMICAL_ELEMENTS));
                    return RecipeAllocation.progressive(rows, supply);
                });
        simulation.advance(fixture.start(), HOUR, fixture.catalog(), List.of());
        assertEquals(26, budgets.size());
        assertEquals(Set.of(of(25)), Set.copyOf(budgets));

        // At the first credit and renewal a new direct claim takes 1/h from the shared input.
        // Every pool drops to 24/25 utilization. The next completion moves from 288 s to 294 s.
        var consumer = new Upkeep.Facility("new", Map.of(CHEMICAL_ELEMENTS, of(1)), List.of(), Map.of(), Map.of());
        var input = new Completion(Instant.EPOCH.plusSeconds(144), consumer);
        var before = simulation.advance(fixture.start(), Duration.ofSeconds(288), fixture.catalog(), List.of(input));
        assertEquals(1, requests.size());
        assertEquals(of(24), budgets.getLast());
        assertEquals(of(1), before.state().stock().available(STEEL));
        var after = simulation.advance(before.state(), Duration.ofSeconds(6), fixture.catalog(), List.of());
        assertEquals(of(2), after.state().stock().available(STEEL));
    }

    @Test
    void purchaseAtTripleTieSeesEarlierCreditsAndPreservesOrderAcrossRestore() {
        var base = generalist(Mode.COMBINED, 25, 25, of(1), true);
        var at = Instant.EPOCH.plusSeconds(144);
        var first = new Purchase("before", at, 1, STEEL, of(1));
        var second = new Purchase("after", at.plusNanos(1), 1, STEEL, of(1));
        var fixture = new Case("tie", base.start(), base.catalog(), base.selection(), List.of(first, second));
        // The first caller cut lands on the simultaneous credit, next bill and coverage renewal.
        var window = Duration.ofSeconds(576);
        var direct = AdvancementBenchmark.run(fixture, window, Path.DIRECT, new Counts()).getFirst();
        assertEquals(List.of(new PurchaseOutcome(first, ZERO, ZERO, Decision.INSUFFICIENT_STOCK),
                new PurchaseOutcome(second, of(1), of(1), Decision.ACCEPTED)), direct.purchases());
        assertEquals(of(3), direct.state().stock().available(STEEL));
        assertEquals(of(4), direct.upkeep().prepaid().get(ICE));
        for (var path : List.of(Path.SPLIT, Path.RESTORE)) {
            var parts = AdvancementBenchmark.run(fixture, window, path, new Counts());
            assertEquals(direct, parts.stream().reduce(AdvancementBenchmark::combine).orElseThrow());
        }
    }
}
