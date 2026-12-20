package de.bwoester.coldfrontier.economycore.simulation;

import com.sun.management.ThreadMXBean;
import de.bwoester.coldfrontier.economycore.quantity.Quantity;
import de.bwoester.coldfrontier.economycore.simulation.AdvancementFixtures.*;
import de.bwoester.coldfrontier.economycore.simulation.ColonySimulation.*;
import de.bwoester.coldfrontier.economycore.simulation.OperatingAssessment.Work;

import java.lang.management.ManagementFactory;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import static de.bwoester.coldfrontier.economycore.catalog.ResourceCatalog.IRON;
import static de.bwoester.coldfrontier.economycore.quantity.Quantity.*;
import static de.bwoester.coldfrontier.economycore.simulation.AdvancementFixtures.*;
import static de.bwoester.coldfrontier.economycore.simulation.OperatingAssessment.Work.*;

/** Standalone investigation, no latency assertions. See advancement study for protocol and limits. */
final class AdvancementBenchmark {
    private static final ThreadMXBean VM = (ThreadMXBean) ManagementFactory.getThreadMXBean();
    private static volatile Object sink;
    private static final Duration DAY = Duration.ofDays(1);

    static final class Counts {
        final long[] work = new long[Work.values().length];
        long solves;

        long count(Work event) { return work[event.ordinal()]; }

        ColonySimulation observed(Case fixture) {
            return new ColonySimulation(fixture.selection(), Upkeep.Recovery.EVERY_EIGHT_HOURS,
                    step -> work[step.ordinal()]++, (rows, supply) -> {
                        solves++;
                        return RecipeAllocation.progressive(rows, supply);
                    });
        }
    }

    enum Path { DIRECT, SPLIT, RESTORE }

    static List<AdvanceResult> run(Case fixture, Duration duration, Path path, Counts counts) {
        var sim = counts == null ? new ColonySimulation(fixture.selection()) : counts.observed(fixture);
        var state = fixture.start();
        int calls = path == Path.DIRECT ? 1 : 4;
        var results = new ArrayList<AdvanceResult>(calls);
        for (int i = 1; i <= calls; i++) {
            if (i > 1 && path == Path.RESTORE) {
                sim = counts == null ? new ColonySimulation(fixture.selection()) : counts.observed(fixture);
                state = new Snapshot(state.settledThrough(), state.stock(), state.extraction(), state.remainder(),
                        state.pools(), state.storage(), state.deposits(), state.residents(), state.upkeep());
            }
            Instant from = state.settledThrough();
            Instant end = Instant.EPOCH.plus(duration.multipliedBy(i).dividedBy(calls));
            var inputs = fixture.inputs().stream()
                    .filter(e -> e.effectiveAt().isAfter(from) && !e.effectiveAt().isAfter(end)).toList();
            var result = sim.advance(state, end, fixture.catalog(), inputs);
            results.add(result);
            state = result.state();
        }
        return results;
    }

    private static <K> Map<K, Quantity> sum(Map<K, Quantity> a, Map<K, Quantity> b) {
        var out = new HashMap<>(a);
        b.forEach((k, q) -> out.merge(k, q, Quantity::add));
        return out;
    }

    private static <T> List<T> join(List<T> a, List<T> b) {
        var out = new ArrayList<>(a);
        out.addAll(b);
        return out;
    }

    static AdvanceResult combine(AdvanceResult a, AdvanceResult b) {
        var recipes = new HashMap<>(a.recipes());
        b.recipes().forEach((id, work) -> recipes.merge(id, work, (x, y) -> new RecipeMovements(
                sum(x.consumed(), y.consumed()), sum(x.produced(), y.produced()), x.completed().add(y.completed()))));
        var water = new DrinkingWater(a.drinkingWater().served().add(b.drinkingWater().served()),
                a.drinkingWater().unmet().add(b.drinkingWater().unmet()), b.drinkingWater().servedPerHour());
        var upkeep = new Upkeep.Movements(sum(a.upkeep().continuousPaid(), b.upkeep().continuousPaid()),
                sum(a.upkeep().prepaid(), b.upkeep().prepaid()), join(a.upkeep().transitions(), b.upkeep().transitions()));
        return new AdvanceResult(b.state(), sum(a.grossExtraction(), b.grossExtraction()), join(a.purchases(), b.purchases()),
                recipes, sum(a.grossSupply(), b.grossSupply()), join(a.deliveries(), b.deliveries()),
                sum(a.storageLoss(), b.storageLoss()), join(a.inputBoundaryLosses(), b.inputBoundaryLosses()),
                sum(a.depositDebits(), b.depositDebits()), water, upkeep, join(a.protectionChanges(), b.protectionChanges()));
    }

    private static long median(long[] values) {
        Arrays.sort(values);
        return values[values.length / 2];
    }

    private static void measure(Case fixture, Duration duration, boolean partition) {
        AdvanceResult direct = null;
        for (var path : Path.values()) {
            var c = new Counts();
            var parts = run(fixture, duration, path, c);
            var result = parts.stream().reduce(AdvancementBenchmark::combine).orElseThrow();
            if (direct == null) direct = result;
            if (!result.equals(direct) || !result.drinkingWater().unmet().equals(ZERO)) throw new AssertionError(fixture.name());
            var completed = result.recipes().values().stream().map(RecipeMovements::completed).reduce(ZERO, Quantity::add);
            var renewals = result.upkeep().prepaid().values().stream().reduce(ZERO, Quantity::add);
            long[] wall = new long[3], cpu = new long[3], bytes = new long[3];
            sink = run(fixture, duration, path, null);
            for (int i = 0; i < wall.length; i++) {
                long allocated = VM.getCurrentThreadAllocatedBytes();
                long thread = VM.getCurrentThreadCpuTime();
                long start = System.nanoTime();
                var sample = run(fixture, duration, path, null);
                wall[i] = System.nanoTime() - start;
                cpu[i] = VM.getCurrentThreadCpuTime() - thread;
                bytes[i] = VM.getCurrentThreadAllocatedBytes() - allocated;
                sink = sample;
                if (!sample.equals(parts)) throw new AssertionError("diagnostics changed outcome");
            }
            System.out.printf(Locale.ROOT, "%s,%d,%s,%d,%d,%d,%d,%d,%d,%d,%d,%d,%d,%.4f,%.4f,%d%n",
                    fixture.name(), duration.toSeconds(), path, completed.numerator(), renewals.numerator(),
                    result.upkeep().transitions().size(), c.count(BOUNDARY), c.count(ASSESSMENT),
                    c.count(RETRY_SCANNED), c.count(RECOVERY_CLAIM), c.count(COMPLETION_CLAIM), c.count(FLOW), c.solves,
                    median(wall) / 1e6, median(cpu) / 1e6, median(bytes));
            if (!partition) break;
        }
    }

    public static void main(String[] args) {
        System.out.println("case,seconds,path,completed,renewals,transitions,boundaries,assessments,pendingScans,restartClaims,completionClaims,flows,allocationSolves,wallMs,cpuMs,bytes");
        var pilot = stable(Mode.COMBINED, 10, 1, false, false);
        for (int i = 0; i < 100; i++) sink = run(pilot, DAY, Path.DIRECT, null);
        String series = args.length == 0 ? "pilot" : args[0];
        switch (series) {
            case "pilot" -> measure(pilot, DAY, true);
            case "overlap" -> {
                for (var mode : Mode.values()) paired(mode, 25, 25, of(1), DAY, false);
            }
            case "rates" -> {
                paired(Mode.COMBINED, 25, 37, of(1), DAY, false);
                paired(Mode.COMBINED, 25, 100, of(1), DAY, false);
                paired(Mode.COMBINED, 100, 25, of(1), DAY, false);
                paired(Mode.COMBINED, 25, 25, of(1, 2), DAY, false);
                paired(Mode.COMBINED, 25, 37, of(1), Duration.ofHours(1), true);
                paired(Mode.COMBINED, 25, 25, of(1, 2), Duration.ofHours(1), true);
                paired(Mode.COMBINED, 100, 25, of(1, 2), Duration.ofHours(1), false);
            }
            case "scale-pilot" -> {
                for (int rate : List.of(100, 1000, 10000)) throughput(rate, Duration.ofSeconds(36));
            }
            case "scale" -> {
                if (args.length != 2) throw new IllegalArgumentException("Expected scale <completions per hour>");
                throughput(Integer.parseInt(args[1]), Duration.ofHours(1));
            }
            case "long" -> throughput(100, Duration.ofHours(12));
            case "recovery" -> recoverySeries();
            case "catchup" -> measure(stable(Mode.OUTPUT, 25, 25, true, true), Duration.ofDays(14), true);
            case "delivery" -> delivery(stable(Mode.OUTPUT, 25, 25, true, true));
            case "production", "full" -> {
                measure(pilot, DAY, true);
                productionSeries();
                if (series.equals("full")) recoverySeries();
            }
            default -> throw new IllegalArgumentException("Unknown advancement series: " + series);
        }
    }

    private static void throughput(int rate, Duration window) {
        for (var mode : List.of(Mode.OUTPUT, Mode.COMBINED)) paired(mode, rate, rate, of(1), window, false);
    }

    private static void paired(Mode mode, int rate, int upkeep, Quantity coverage, Duration window, boolean partition) {
        for (boolean stagger : List.of(false, true)) {
            measure(generalist(mode, rate, upkeep, coverage, stagger), window, partition);
        }
    }

    private static void productionSeries() {
        for (var mode : Mode.values()) {
            for (int rate : List.of(10, 1000, 3600, 10000)) {
                measure(stable(mode, rate, 1, false, false), Duration.ofHours(1), false);
            }
            for (int rate : List.of(100, 200)) measure(stable(mode, rate, 1, false, false), DAY, true);
        }
        for (boolean stagger : List.of(false, true)) {
            var fixture = stable(Mode.OUTPUT, 1000, 10, stagger, false);
            measure(fixture, DAY, true);
            var reference = stable(Mode.OUTPUT, 25, 25, stagger, true);
            for (var window : List.of(Duration.ofSeconds(1), Duration.ofHours(1), Duration.ofHours(12), DAY)) {
                measure(reference, window, true);
            }
            measure(reference, Duration.ofDays(14), true);
            delivery(reference);
        }
    }

    private static void delivery(Case reference) {
        var delivery = new Delivery("cargo", Instant.EPOCH.plusSeconds(12345), Map.of(IRON, of(7)));
        measure(new Case(reference.name() + "-delivery", reference.start(), reference.catalog(),
                reference.selection(), List.of(delivery)), DAY, true);
    }

    private static void recoverySeries() {
        measure(completion(), Duration.ofHours(2), true);
        measure(stable(Mode.OUTPUT, 125, 125, false, true), DAY, true);
        for (var kind : Loop.values()) measure(coupled(kind), Duration.ofHours(8), true);
        for (var kind : Retry.values()) {
            for (int waves : List.of(1, 2, 4, 8)) measure(recovery(kind, waves, 8), DAY, true);
        }
    }
}
