package de.bwoester.coldfrontier.economycore.simulation;

import de.bwoester.coldfrontier.economycore.quantity.Quantity;
import de.bwoester.coldfrontier.economycore.simulation.Upkeep.*;

import java.util.*;

import static de.bwoester.coldfrontier.economycore.quantity.Quantity.of;

/** Fixture adapter compiled exclusively against the pinned pre-aggregation sources. */
final class Fixture {
    static State state(BuildingBenchmark.Terms terms, int n, int off, int deadlines) {
        var all = new HashMap<String, Facility>();
        var running = new HashSet<String>();
        var waiting = new HashMap<String, Quantity>();
        var delays = new Quantity[deadlines];
        for (int j = 0; j < deadlines; j++) delays[j] = of(3600 + j, 3600);
        for (int i = 0; i < n; i++) {
            String id = "f" + i;
            all.put(id, new Facility(id, terms.cost(), terms.extraction(), terms.capacity(), terms.storage()));
            if (i < off) waiting.put(id, delays[i % deadlines]);
            else running.add(id);
        }
        return new State(all, running, terms.coverage(), waiting);
    }

    static Proposal half(Decision d) {
        var first = d.candidates().keySet().stream().limit(d.candidates().size() / 2).toList();
        return new Proposal(Set.copyOf(first), d.candidates().get(first.getFirst()).eligibility() == Eligibility.RECOVERY_DUE
                ? first : List.of());
    }

    static Map<String, Long> counts(State state, Time end) {
        var counts = new TreeMap<String, Long>();
        counts.put("running", (long) state.operating().size());
        state.retryInHours().values().forEach(q -> counts.merge(end.plusHours(q).toString(), 1L, Long::sum));
        return counts;
    }

    static long count(Transition transition) { return 1; }
    static Object shared(State state) { return List.of(); }
}
