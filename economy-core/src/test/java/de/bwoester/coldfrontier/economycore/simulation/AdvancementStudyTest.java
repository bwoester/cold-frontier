package de.bwoester.coldfrontier.economycore.simulation;

import de.bwoester.coldfrontier.economycore.production.Deposit;
import de.bwoester.coldfrontier.economycore.production.Extraction;
import de.bwoester.coldfrontier.economycore.production.Recipe;
import de.bwoester.coldfrontier.economycore.production.RecipePool;
import de.bwoester.coldfrontier.economycore.simulation.AdvancementBenchmark.Counts;
import de.bwoester.coldfrontier.economycore.simulation.AdvancementBenchmark.Path;
import de.bwoester.coldfrontier.economycore.simulation.ColonySimulation.*;
import de.bwoester.coldfrontier.economycore.stock.Stock;
import de.bwoester.coldfrontier.economycore.stock.Storage;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static de.bwoester.coldfrontier.economycore.catalog.ResourceCatalog.*;
import static de.bwoester.coldfrontier.economycore.quantity.Quantity.*;
import static de.bwoester.coldfrontier.economycore.simulation.AdvancementFixtures.*;
import static de.bwoester.coldfrontier.economycore.simulation.OperatingAssessment.Work.*;
import static org.junit.jupiter.api.Assertions.*;

class AdvancementStudyTest {
    private static final Recipe PRESS = new Recipe("press", Map.of(IRON, of(1)), Map.of(STEEL, of(1)));

    @Test
    void coincidentCausesSettleOnceAndCallerCutsCostAnotherValidation() {
        for (Mode mode : Mode.values()) {
            var fixture = stable(mode, 12, 1, false, false);
            var counts = new Counts();
            var hour = Duration.ofHours(1);
            var result = AdvancementBenchmark.run(fixture, hour, Path.DIRECT, counts).getFirst();
            int intervals = mode == Mode.CONTROL ? 1 : 12;
            assertEquals(intervals, counts.count(BOUNDARY));
            assertEquals(intervals + 1, counts.count(ASSESSMENT));
            assertEquals(intervals + 1, counts.count(FLOW));
            assertEquals(intervals + 1, counts.solves);
            assertEquals(of(12), result.recipes().get("r0").completed());
            assertEquals(of(12), result.state().stock().available(STEEL));
            assertEquals(of(4788), result.state().stock().available(IRON));
            assertEquals(of(4788), result.state().stock().available(ICE));
            assertEquals(mode == Mode.UPKEEP || mode == Mode.COMBINED ? Map.of(ICE, of(12)) : Map.of(),
                    result.upkeep().prepaid());
            var restored = new Counts();
            var parts = AdvancementBenchmark.run(fixture, hour, Path.RESTORE, restored);
            assertEquals(result, parts.stream().reduce(AdvancementBenchmark::combine).orElseThrow());
            assertEquals(Math.max(4, intervals) + 4, restored.count(ASSESSMENT));
        }
        for (boolean stagger : List.of(false, true)) {
            var fixture = stable(Mode.OUTPUT, 12, 3, stagger, false);
            var c = new Counts();
            var result = c.observed(fixture).advance(fixture.start(), Duration.ofHours(1), fixture.catalog(), List.of());
            assertEquals(of(12), result.state().stock().available(STEEL));
            assertEquals(stagger ? 12 : 4, c.count(BOUNDARY));
        }
    }

    @Test
    void oneCompletionCanCoincideWithARecipeAndRenewal() {
        var c = new Counts();
        var result = AdvancementBenchmark.run(completion(), Duration.ofHours(2), Path.DIRECT, c).getFirst();
        assertEquals(20, c.count(BOUNDARY));
        assertEquals(1, c.count(COMPLETION_CLAIM));
        assertEquals(22, c.count(FLOW));
        assertEquals(Upkeep.Outcome.ACTIVATED, result.upkeep().transitions().getFirst().outcome());
        assertEquals(of(20), result.state().stock().available(STEEL));
    }

    @Test
    void pendingScansAndActualSolvesAreSeparateFromAdmissionChecks() {
        for (var kind : Retry.values()) {
            var fixture = recovery(kind, 2, 8);
            var counts = new Counts();
            var result = AdvancementBenchmark.run(fixture, Duration.ofDays(1), Path.DIRECT, counts).getFirst();
            boolean failed = kind == Retry.FAIL;
            assertEquals(failed ? 24 : 8, result.upkeep().transitions().size());
            assertEquals(failed ? 48 : 12, counts.count(RETRY_SCANNED));
            assertEquals(failed ? 6 : 8, counts.count(RECOVERY_CLAIM));
            // A failed wave solves with recipes on the rejected prefix and again on the retained set.
            assertEquals(failed ? 13 : kind == Retry.RECIPE ? 12 : 4, counts.solves);
            assertEquals(failed ? 19 : kind == Retry.RECIPE ? 20 : 12, counts.count(FLOW));
        }
    }

    @Test
    void exactSearchAndConservativeFallbackMatchEveryBillIncludingEarlyStarvation() {
        for (int stock : List.of(0, 1, 5)) {
            for (int carry : List.of(0, 1)) {
                for (int progress : List.of(0, 1)) {
                    for (int supply : List.of(0, 4, 6, 8, 12)) {
                        for (int reserve : List.of(0, 8)) {
                            var h = new FundingHorizon(stock, of(carry, 2), of(supply), reserve, of(progress, 2), of(6));
                            var reference = h.step(12);
                            assertEquals(reference.firstFailure(), h.exact(12).firstFailure(), h::toString);
                            assertEquals(reference.firstFailure(), h.bounded(12).firstFailure(), h::toString);
                            checkCore(h, reference.firstFailure() == 0 ? 12 : reference.firstFailure(),
                                    reference.firstFailure() != 0);
                        }
                    }
                }
            }
        }
        var stable = new FundingHorizon(100, ZERO, of(60), 0, ZERO, of(60));
        assertEquals(new FundingHorizon.Search(0, 2, 0), stable.exact(1440));
        assertEquals(new FundingHorizon.Search(0, 2, 0), stable.bounded(1440));
        var tight = new FundingHorizon(0, ZERO, of(60), 0, ZERO, of(60));
        assertEquals(new FundingHorizon.Search(0, 1, 1440), tight.bounded(1440));
        var offset = new FundingHorizon(0, ZERO, of(60), 0, of(1, 2), of(60));
        assertEquals(1, offset.exact(1440).firstFailure());
        checkCore(offset, 1, true);
        // Even when later supply would catch up, crossing #1 must succeed in its own right.
        var catchUp = new FundingHorizon(0, ZERO, of(8), 0, of(1, 2), of(6));
        assertEquals(1, catchUp.exact(12).firstFailure());
        var deficit = new FundingHorizon(100, ZERO, of(60), 0, ZERO, of(80));
        assertEquals(401, deficit.step(1920).firstFailure());
        assertEquals(401, deficit.exact(1920).firstFailure());
        assertEquals(401, deficit.bounded(1920).firstFailure());
        assertEquals(5, deficit.bounded(1920).fallbackSteps());
        checkCore(deficit, 401, true);
    }

    private static void checkCore(FundingHorizon h, long n, boolean fails) {
        var reserve = of(h.reserve());
        var deposit = h.reserve() == 0 ? Map.<ResourceId, Deposit>of()
                : Map.of(IRON, new Deposit(new Deposit.Parameters(reserve, of(1), ZERO), reserve));
        var start = new Snapshot(Instant.EPOCH, new Stock(Map.of(IRON, of(h.stock()))),
                List.of(new Extraction(IRON, 1, h.supply())), Map.of(IRON, h.carry()),
                List.of(new RecipePool(PRESS, h.demand(), Optional.of(h.progress()))), Storage.UNLIMITED,
                deposit, new Residents(0));
        var seconds = h.due(n).multiply(of(3600));
        assertTrue(seconds.isWhole());
        var end = Instant.EPOCH.plusSeconds(seconds.numerator().longValueExact());
        var result = around(start, end, List.of());
        assertEquals(of(n), result.state().stock().available(STEEL), h::toString);
        assertEquals(fails ? Optional.empty() : Optional.of(ZERO), result.state().pools().getFirst().fundedProgress());
        var exposure = h.due(n).multiply(h.supply());
        var earned = h.reserve() == 0 ? exposure : reserve.multiply(exposure).divide(reserve.add(exposure));
        var credits = h.carry().add(earned);
        assertEquals(credits.subtract(credits.floor()), result.state().remainder().getOrDefault(IRON, ZERO));
        assertEquals(of(h.stock()).add(credits.floor()).subtract(of(fails ? n - 1 : n)), result.state().stock().available(IRON));
    }

    // Restore the last pre-event checkpoint, compare both sides of the event and concatenate observations.
    private static AdvanceResult around(Snapshot start, Instant at, List<EffectiveInput> inputs) {
        var sim = new ColonySimulation();
        var direct = sim.advance(start, at, coldFrontier(), inputs);
        var before = sim.advance(start, at.minusNanos(1), coldFrontier(), List.of());
        var last = new ColonySimulation().advance(before.state(), at, coldFrontier(), inputs);
        assertEquals(direct, AdvancementBenchmark.combine(before, last));
        var after = new ColonySimulation().advance(last.state(), at.plusNanos(1), coldFrontier(), List.of());
        assertEquals(sim.advance(start, at.plusNanos(1), coldFrontier(), inputs),
                AdvancementBenchmark.combine(direct, after));
        return direct;
    }

    @Test
    void earlierOverflowCannotFundSpendingAndTiedCreditGoesToTheFirstWaitingPool() {
        var sim = new ColonySimulation();
        var minute = Instant.EPOCH.plusSeconds(60);
        var source = new Extraction(IRON, 1, of(60));
        var other = new Recipe("other", Map.of(IRON, of(1)), Map.of(ICE, of(1)));
        var blocked = sim.open(Instant.EPOCH, new Stock(Map.of()), List.of(source),
                List.of(new RecipePool(PRESS, of(60)), new RecipePool(other, of(60))), coldFrontier());
        var order = new Purchase("order", minute, 1, IRON, of(1));
        var tied = around(blocked.state(), minute, List.of(order));
        assertEquals(Decision.INSUFFICIENT_STOCK, tied.purchases().getFirst().decision());
        assertEquals(Optional.of(ZERO), tied.state().pools().getFirst().fundedProgress());
        assertTrue(tied.state().pools().getLast().fundedProgress().isEmpty());

        var full = sim.open(Instant.EPOCH, new Stock(Map.of(IRON, of(1))), new Storage(Map.of(IRON, of(1))),
                List.of(source), List.of(), coldFrontier());
        var later = minute.plusSeconds(60);
        var spent = around(full.state(), later, List.of(new Purchase("pay", later, 1, IRON, of(1))));
        assertEquals(of(1), spent.purchases().getFirst().charged());
        assertEquals(Map.of(IRON, of(1)), spent.storageLoss());
        assertEquals(of(1), spent.state().stock().available(IRON));
    }

    @Test
    void bufferedChainReplacesBothPaidInputsAtTheEndpoint() {
        var next = new Recipe("next", Map.of(STEEL, of(1)), Map.of(ICE, of(1)));
        var start = new ColonySimulation().open(Instant.EPOCH, new Stock(Map.of(IRON, of(10), STEEL, of(10))),
                List.of(new Extraction(IRON, 1, of(60))),
                List.of(new RecipePool(PRESS, of(60)), new RecipePool(next, of(60))), coldFrontier());
        var result = around(start.state(), Instant.EPOCH.plusSeconds(3600), List.of());
        assertEquals(Map.of(IRON, of(9), STEEL, of(9), ICE, of(60)), result.state().stock().balances());
        assertEquals(start.state().pools(), result.state().pools());
    }
}
