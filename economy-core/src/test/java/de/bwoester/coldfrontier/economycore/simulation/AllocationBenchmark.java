package de.bwoester.coldfrontier.economycore.simulation;

import com.sun.management.ThreadMXBean;
import de.bwoester.coldfrontier.economycore.catalog.ResourceCatalog;
import de.bwoester.coldfrontier.economycore.catalog.ResourceCatalog.ResourceId;
import de.bwoester.coldfrontier.economycore.production.Extraction;
import de.bwoester.coldfrontier.economycore.production.Recipe;
import de.bwoester.coldfrontier.economycore.production.RecipePool;
import de.bwoester.coldfrontier.economycore.quantity.Quantity;
import de.bwoester.coldfrontier.economycore.simulation.ColonySimulation.*;
import de.bwoester.coldfrontier.economycore.stock.Stock;
import de.bwoester.coldfrontier.economycore.stock.Storage;

import java.lang.management.ManagementFactory;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.function.Supplier;

import static de.bwoester.coldfrontier.economycore.catalog.ResourceCatalog.Settlement.CONTINUOUS;
import static de.bwoester.coldfrontier.economycore.catalog.ResourceCatalog.WATER;
import static de.bwoester.coldfrontier.economycore.quantity.Quantity.*;

/** Standalone, outside the test suite. See the measurement protocol in the module README. */
final class AllocationBenchmark {
    private static final ThreadMXBean MEMORY = (ThreadMXBean) ManagementFactory.getThreadMXBean();
    private static final int FACILITIES = 6000;
    private static final ResourceId PRODUCT = new ResourceId("product");
    private static final Quantity ONE = of(1);
    private static volatile Object sink;
    private final Map<String, Map<ResourceId, Quantity>> rows = new HashMap<>();
    private final Map<ResourceId, Quantity> budgets = new HashMap<>();
    private final List<RecipePool> pools = new ArrayList<>();
    private final List<Extraction> groups = new ArrayList<>();
    private final ResourceCatalog catalog;
    private final String label;
    private final RecipeAllocation policy;
    private int assessments, prefixes, solves, rounds, bits;

    private AllocationBenchmark(int count, boolean dense, boolean cascade, boolean progressive) {
        label = count + "," + (dense ? "dense" : "sparse") + "," + (cascade ? "cascade" : "tie")
                + "," + (progressive ? "joint" : "priority");
        var modes = new HashMap<ResourceId, ResourceCatalog.Settlement>();
        modes.put(PRODUCT, CONTINUOUS);
        for (int i = 0; i < count; i++) {
            // In a cascade group k uses k plus later constraints. Set budgets from the
            // desired fractions so resource k binds after all earlier groups have frozen.
            int k = i % 24;
            var target = cascade ? of(k + 1, 25) : of(1, 2);
            var row = new HashMap<ResourceId, Quantity>();
            for (int r = 0; r < 24; r++) {
                if (dense ? cascade && r < k : r != k && r != 23) continue;
                var id = r == 23 ? WATER : new ResourceId("input" + r);
                modes.put(id, CONTINUOUS);
                var amount = of(1 + (i + r) % 5);
                row.put(id, amount);
                budgets.merge(id, amount.multiply(target), Quantity::add);
            }
            var recipe = new Recipe("r" + i, row, Map.of(PRODUCT, ONE));
            rows.put(recipe.id(), recipe.inputs());
            pools.add(new RecipePool(recipe, ONE, Optional.of(ZERO)));
        }
        budgets.forEach((id, amount) -> groups.add(new Extraction(id, 1, amount)));
        catalog = new ResourceCatalog(modes);
        policy = progressive ? RecipeAllocation::progressive : AllocationBenchmark::priority;
    }

    private static Map<String, Quantity> priority(Map<String, Map<ResourceId, Quantity>> rows,
                                                   Map<ResourceId, Quantity> supply) {
        var remaining = new HashMap<>(supply);
        var shares = new HashMap<String, Quantity>();
        new TreeMap<>(rows).forEach((id, row) -> {
            Quantity fraction = ONE;
            for (var input : row.entrySet()) {
                fraction = fraction.min(remaining.get(input.getKey()).divide(input.getValue()));
            }
            shares.put(id, fraction);
            for (var input : row.entrySet()) {
                remaining.merge(input.getKey(), input.getValue().multiply(fraction), Quantity::subtract);
            }
        });
        return shares;
    }

    // One distinct final level per progressive round. Collect diagnostics outside timed samples.
    private Map<String, Quantity> count(Map<String, Map<ResourceId, Quantity>> requests, Map<ResourceId, Quantity> supply) {
        var result = policy.allocate(requests, supply);
        solves++;
        rounds += label.endsWith("joint") ? new HashSet<>(result.values()).size() : 1;
        for (var q : result.values()) bits = Math.max(bits, Math.max(q.numerator().bitLength(), q.denominator().bitLength()));
        return result;
    }

    private ColonySimulation simulation(boolean observe, Upkeep.Selection selection) {
        return new ColonySimulation(selection, Upkeep.Recovery.EVERY_EIGHT_HOURS, step -> {
            if (observe && step == OperatingAssessment.Work.ASSESSMENT) assessments++;
            if (observe && step == OperatingAssessment.Work.RECOVERY_CLAIM) prefixes++;
        }, observe ? this::count : policy);
    }

    private void trials() {
        var facilities = new ArrayList<Upkeep.Batch>();
        var keep = new HashMap<Upkeep.Candidate, Long>();
        for (int i = 0; i < pools.size(); i++) {
            var recipe = pools.get(i).recipe().id();
            var capacity = Map.of(recipe, of(pools.size(), FACILITIES));
            long count = FACILITIES / pools.size();
            if (i == 0) {
                var costs = Map.of(new ResourceId("input0"), of(10000));
                facilities.add(new Upkeep.BuildingType("blocked", costs, List.of(), capacity, Map.of()).units(1));
                count--;
            }
            facilities.add(new Upkeep.BuildingType(recipe, Map.of(), List.of(), capacity, Map.of()).units(count));
            keep.put(Upkeep.Candidate.incumbent(recipe), count);
        }
        var base = pools.stream().map(p -> new RecipePool(p.recipe(), ZERO)).toList();
        var proposal = new Upkeep.Proposal(keep, List.of());
        Upkeep.Selection selection = decision -> {
            var all = Upkeep.Proposal.all(decision.candidates());
            if (decision.feasible().test(all) || !decision.feasible().test(proposal)) throw new AssertionError();
            return proposal;
        };
        var snapshot = new Stock(Map.of());
        var sim = simulation(false, selection);
        var observed = simulation(true, selection);
        measure("trials", 1, 1, () -> sim.openOperating(Instant.EPOCH, snapshot, Storage.UNLIMITED, groups,
                base, catalog, Map.of(), new Residents(0), facilities),
                () -> observed.openOperating(Instant.EPOCH, snapshot, Storage.UNLIMITED, groups,
                        base, catalog, Map.of(), new Residents(0), facilities));
    }

    private void recovery(int due, boolean stagger) {
        var types = new HashMap<String, Upkeep.BuildingType>();
        var counts = new HashMap<Upkeep.Group, Long>();
        types.put("service", new Upkeep.BuildingType("service", Map.of(WATER, of(1, 60000)), List.of(), Map.of(), Map.of()));
        if (due < FACILITIES) {
            types.put("other", new Upkeep.BuildingType("other", Map.of(), List.of(), Map.of(), Map.of()));
            counts.put(Upkeep.Group.running("other"), (long) FACILITIES - due);
        }
        var start = new Upkeep.Time(Instant.EPOCH);
        if (stagger) {
            for (int i = 1; i <= due; i++) counts.put(Upkeep.Group.waiting("service", start.plusHours(of(i, due + 1))), 1L);
        } else counts.put(Upkeep.Group.waiting("service", start.plusHours(of(1, 2))), (long) due);
        // All pools and due facilities draw from the same water supply after residents.
        var residents = new Residents(100);
        var supply = new ArrayList<>(groups);
        supply.add(new Extraction(WATER, 1, residents.hourlyDemand()));
        var opening = new Snapshot(Instant.EPOCH, new Stock(Map.of()), supply, Map.of(), pools, Storage.UNLIMITED,
                Map.of(), residents, new Upkeep.State(types, counts, Map.of()));
        Upkeep.Selection unexpected = d -> { throw new AssertionError(); };
        var sim = simulation(false, unexpected);
        var observed = simulation(true, unexpected);
        measure("retry" + due + (stagger ? "stagger" : "aligned"), stagger ? due + 1 : 2, 1,
                () -> sim.advance(opening, Duration.ofHours(1), catalog, List.of()),
                () -> {
                    var result = observed.advance(opening, Duration.ofHours(1), catalog, List.of());
                    if (!result.drinkingWater().served().equals(residents.hourlyDemand())
                            || result.state().upkeep().operating().values().stream().mapToLong(Long::longValue).sum() != FACILITIES) throw new AssertionError();
                });
    }

    private void measure(String task, int boundaries, int repetitions, Supplier<?> run, Runnable diagnostics) {
        assessments = prefixes = solves = rounds = bits = 0;
        diagnostics.run();
        boolean storm = prefixes == FACILITIES;
        int samples = storm ? 1 : 5;
        var times = new long[samples];
        var bytes = new long[samples];
        for (int sample = storm ? 0 : -3; sample < samples; sample++) {
            long memory = MEMORY.getCurrentThreadAllocatedBytes();
            long start = System.nanoTime();
            for (int j = 0; j < repetitions; j++) sink = run.get();
            if (sample < 0) continue;
            times[sample] = (System.nanoTime() - start) / repetitions;
            bytes[sample] = (MEMORY.getCurrentThreadAllocatedBytes() - memory) / repetitions;
        }
        Arrays.sort(times);
        Arrays.sort(bytes);
        System.out.printf(Locale.ROOT, "%s,%s,%d,%d,%d,%d,%d,%d,%.4f,%.4f,%.4f,%d%n", label, task, boundaries,
                assessments, prefixes, solves, rounds, bits, times[samples / 2] / 1e6, times[0] / 1e6,
                times[samples - 1] / 1e6, bytes[samples / 2]);
    }

    public static void main(String[] args) {
        System.out.println("pools,inputs,limits,policy,task,boundaries,assessments,prefixes,solves,rounds,bits,ms,min,max,bytes");
        for (int n : List.of(25, 75, 125)) {
            for (boolean dense : List.of(false, true)) {
                for (boolean cascade : List.of(false, true)) {
                    for (boolean joint : List.of(true, false)) {
                        var b = new AllocationBenchmark(n, dense, cascade, joint);
                        b.measure("allocation", 0, 20, () -> b.policy.allocate(b.rows, b.budgets),
                                () -> b.count(b.rows, b.budgets));
                        b.trials();
                        b.recovery(8, false);
                        if (cascade && dense) b.recovery(8, true);
                        if (cascade && dense && n == 125) b.recovery(FACILITIES, false);
                    }
                }
            }
        }
    }
}
