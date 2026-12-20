package de.bwoester.coldfrontier.economycore.simulation;

import com.sun.management.ThreadMXBean;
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

import java.io.PrintWriter;
import java.lang.instrument.Instrumentation;
import java.lang.management.ManagementFactory;
import java.lang.reflect.Modifier;
import java.math.BigInteger;
import java.time.Instant;
import java.util.*;
import java.util.function.Supplier;

import static de.bwoester.coldfrontier.economycore.catalog.ResourceCatalog.*;
import static de.bwoester.coldfrontier.economycore.quantity.Quantity.*;

/** Standalone differential probe. One type per workload, one JVM per implementation. */
public final class BuildingBenchmark {
    private static final ResourceCatalog CATALOG = ResourceCatalog.coldFrontier();
    private static final ThreadMXBean MEMORY = (ThreadMXBean) ManagementFactory.getThreadMXBean();
    private static final Instant START = Instant.EPOCH;
    private static final Stock WATER_STOCK = new Stock(Map.of(WATER, of(100)));
    private static volatile Object sink;
    private static Instrumentation sizes;

    public static void premain(String args, Instrumentation agent) { sizes = agent; }

    /** Sum each reachable object once. Mark shared roots before counting a private graph. */
    private static final class Graph {
        private final Set<Object> seen = Collections.newSetFromMap(new IdentityHashMap<>());
        private long bytes;

        void visit(Object o) throws ReflectiveOperationException {
            if (o == null || o instanceof Enum<?> || !seen.add(o)) return;
            bytes += sizes.getObjectSize(o);
            if (o instanceof Object[] array) {
                for (Object value : array) visit(value);
                return;
            }
            for (Class<?> c = o.getClass(); c != null; c = c.getSuperclass()) {
                for (var field : c.getDeclaredFields()) {
                    if (Modifier.isStatic(field.getModifiers()) || field.getType().isPrimitive()) continue;
                    field.setAccessible(true);
                    visit(field.get(o));
                }
            }
        }

        long additional(Object root) throws ReflectiveOperationException {
            long before = bytes;
            visit(root);
            return bytes - before;
        }
    }

    record Terms(Map<ResourceId, Quantity> cost, List<Extraction> extraction, Map<String, Quantity> capacity,
                 Map<ResourceId, Quantity> storage, Map<ResourceId, Quantity> coverage) {}

    private final String name;
    private final int n, off, deadlines;
    private final Terms terms;
    private final Snapshot start;
    private final Instant end;
    private final List<EffectiveInput> inputs = new ArrayList<>();
    private Upkeep.Decision decision;
    private int assessments, claims, selections;

    private BuildingBenchmark(String name, int n, int off, int deadlines, int seconds) {
        this.name = name;
        this.n = n;
        this.off = off;
        this.deadlines = deadlines;
        end = START.plusSeconds(seconds);
        var supply = new ArrayList<Extraction>();
        var pools = new ArrayList<RecipePool>();
        var storage = Storage.UNLIMITED;
        var stock = new Stock(Map.of());
        var cost = Map.of(WATER, of(1));
        if (name.equals("mixed")) {
            terms = new Terms(Map.of(ENERGY, of(1), IRON, of(1, 60000)),
                    List.of(new Extraction(ENERGY, 1, of(1)), new Extraction(WATER, 1, of(1))),
                    Map.of("work", of(1, 60000)), Map.of(ICE, of(2)), Map.of(IRON, of(1)));
            supply.add(new Extraction(ENERGY, n, of(1)));
            supply.add(new Extraction(WATER, n, of(1)));
            storage = new Storage(Map.of(ICE, of(2L * n)));
            pools.add(new RecipePool(new Recipe("work", Map.of(WATER, of(1)), Map.of(CHEMICAL_ELEMENTS, of(1))),
                    of(n, 60000), Optional.of(ZERO)));
        } else {
            switch (name) {
                case "shutdown" -> {
                    supply.add(new Extraction(WATER, n, of(1)));
                    inputs.add(new Shutdown(end, new Extraction(WATER, n / 2, of(1))));
                }
                case "halfRetry" -> inputs.add(new Activation(end, new Extraction(WATER, n / 2, of(1))));
                case "coupled" -> {
                    cost = Map.of(WATER, of(1), ENERGY, of(1));
                    pools.add(new RecipePool(new Recipe("pump", Map.of(ENERGY, of(1)), Map.of(WATER, of(1))),
                            of(2L * n), Optional.of(ZERO)));
                    inputs.add(new Activation(end, new Extraction(ENERGY, 2L * n, of(1))));
                }
                case "competing" -> {
                    cost = Map.of(ENERGY, of(1), CHEMICAL_ELEMENTS, of(1));
                    var chemical = new Recipe("chemical", Map.of(WATER, of(1)), Map.of(CHEMICAL_ELEMENTS, of(1)));
                    var mill = new Recipe("mill", Map.of(ENERGY, of(1), WATER, of(1)), Map.of(IRON, of(1)));
                    pools.add(new RecipePool(chemical, of(n), Optional.of(ZERO)));
                    pools.add(new RecipePool(mill, of(n), Optional.of(ZERO)));
                    inputs.add(new Activation(end, new Extraction(WATER, n, of(1))));
                    inputs.add(new Activation(end, new Extraction(ENERGY, n, of(1))));
                }
                default -> {
                    cost = Map.of(WATER, of(1, 60000));
                    stock = new Stock(WATER_STOCK.balances());
                }
            }
            terms = new Terms(cost, List.of(), Map.of(), Map.of(), Map.of());
        }
        start = new Snapshot(START, stock, supply, Map.of(), pools, storage, Map.of(), new Residents(0),
                Fixture.state(terms, n, off, deadlines));
    }

    private Graph shared() throws ReflectiveOperationException {
        var g = new Graph();
        for (var root : List.of(CATALOG, START, Storage.UNLIMITED, List.of(), Map.of(), Set.of(), ZERO,
                terms.cost(), terms.extraction(), terms.capacity(), terms.storage(), WATER_STOCK.balances(),
                Fixture.shared(start.upkeep()))) g.visit(root);
        for (int i = 1; i <= 16; i++) g.visit(BigInteger.valueOf(i));
        g.visit(Optional.empty());
        for (long i = 1; i <= 127; i++) g.visit(i);
        for (var pool : start.pools()) g.visit(pool.recipe());
        return g;
    }

    private AdvanceResult advance(ColonySimulation sim) {
        return sim.advance(start, end, CATALOG, inputs);
    }

    private static String sample(Supplier<?> operation, int warmup, int samples) {
        long[] times = new long[samples], bytes = new long[samples];
        for (int i = -warmup; i < samples; i++) {
            long before = MEMORY.getCurrentThreadAllocatedBytes();
            long clock = System.nanoTime();
            sink = operation.get();
            long elapsed = System.nanoTime() - clock;
            long allocated = MEMORY.getCurrentThreadAllocatedBytes() - before;
            if (i >= 0) {
                times[i] = elapsed;
                bytes[i] = allocated;
            }
        }
        Arrays.sort(times);
        Arrays.sort(bytes);
        return times[samples / 2] + "," + bytes[samples / 2];
    }

    // Sort map entries across JVMs. All fixtures have one building type.
    private static String amounts(Map<ResourceId, Quantity> values) {
        var sorted = new TreeMap<String, Quantity>();
        values.forEach((key, value) -> sorted.put(key.name(), value));
        return sorted.toString();
    }

    private void compare(PrintWriter log, AdvanceResult result) {
        var state = result.state();
        var counts = Fixture.counts(state.upkeep(), new Time(end));
        if (counts.values().stream().mapToLong(Long::longValue).sum() != n) throw new AssertionError();
        var events = new TreeMap<String, Long>();
        result.upkeep().transitions().forEach(t ->
                events.merge(t.time() + "/" + t.outcome(), Fixture.count(t), Long::sum));
        var work = state.pools().stream().map(p ->
                p.recipe().id() + "/" + p.operationsPerHour() + "/" + p.fundedProgress()).toList();
        log.println(name + n + counts + events + amounts(state.stock().balances()) + state.extraction()
                + state.storage() + work + amounts(state.upkeep().paidCoverage()) + amounts(result.grossExtraction())
                + amounts(result.upkeep().continuousPaid()) + amounts(result.upkeep().prepaid()) + result.recipes()
                + result.storageLoss() + result.drinkingWater());
    }

    private void run(String revision, PrintWriter log, boolean longRun) throws Exception {
        var observed = new ColonySimulation(d -> {
            selections++;
            decision = d;
            return Fixture.half(d);
        }, Recovery.EVERY_EIGHT_HOURS, step -> {
            if (step == OperatingAssessment.Work.ASSESSMENT) assessments++;
            if (step == OperatingAssessment.Work.RECOVERY_CLAIM) claims++;
        });
        long before = MEMORY.getCurrentThreadAllocatedBytes();
        long clock = System.nanoTime();
        var result = advance(observed);
        long ns = System.nanoTime() - clock;
        long allocated = MEMORY.getCurrentThreadAllocatedBytes() - before;
        int validations = assessments, prefixes = claims;
        compare(log, result);
        long opening = shared().additional(start);
        var graph = shared();
        long closing = graph.additional(result.state());
        long audit = graph.additional(result.upkeep().transitions());
        var incremental = shared();
        incremental.visit(start);
        incremental.visit(inputs.toArray());
        incremental.visit(end);
        long output = incremental.additional(result);
        var sim = new ColonySimulation(Fixture::half);
        int warmup = longRun ? 0 : 12, samples = longRun ? 1 : 15;
        String elapsed = longRun ? ns + "," + allocated : sample(() -> advance(sim), warmup, samples);
        String select = ",", trial = ",";
        if (decision != null) {
            var proposal = Fixture.half(decision);
            if (!decision.feasible().test(proposal)) throw new AssertionError();
            select = sample(() -> Fixture.half(decision), warmup, samples);
            trial = sample(() -> decision.evaluate().apply(proposal), warmup, samples);
        }
        System.out.println(String.join(",", revision, name, "" + n, "" + off, "" + deadlines,
                "" + end.getEpochSecond(), "" + opening, "" + closing, "" + output, "" + audit,
                "" + result.upkeep().transitions().size(), "" + selections, "" + validations, "" + prefixes,
                elapsed, select, trial));
    }

    public static void main(String[] args) throws Exception {
        // Exercise both allocation and direct supply paths before starting case-specific warmups.
        var sim = new ColonySimulation(Fixture::half);
        for (var workload : List.of(new BuildingBenchmark("steady", 10, 2, 2, 3600),
                new BuildingBenchmark("mixed", 10, 0, 0, 1),
                new BuildingBenchmark("shutdown", 10, 0, 0, 1),
                new BuildingBenchmark("halfRetry", 10, 10, 1, 3600),
                new BuildingBenchmark("competing", 10, 10, 1, 3600))) {
            for (int i = 0; i < 500; i++) sink = workload.advance(sim);
        }
        try (var log = new PrintWriter(args[1])) {
            for (int n : new int[]{100, 1000, 6000}) {
                for (int seconds : new int[]{1, 3600}) {
                    new BuildingBenchmark("steady", n, n / 5, 2, seconds).run(args[0], log, false);
                }
                for (String name : List.of("mixed", "shutdown")) {
                    new BuildingBenchmark(name, n, 0, 0, 1).run(args[0], log, false);
                }
                for (String name : List.of("aligned", "halfRetry", "coupled", "competing")) {
                    new BuildingBenchmark(name, n, n, 1, 3600).run(args[0], log, false);
                }
            }
            for (int d : new int[]{1, 2, 100, 1000, 6000}) {
                new BuildingBenchmark("waiting", 6000, 6000, d, 1).run(args[0], log, false);
            }
            for (int d : new int[]{100, 1000, 6000}) {
                new BuildingBenchmark("staggered", 6000, 6000, d, 3599 + d).run(args[0], log, true);
            }
        }
    }
}
