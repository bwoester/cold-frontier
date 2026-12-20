package de.bwoester.coldfrontier.economycore.simulation;

import de.bwoester.coldfrontier.economycore.simulation.Upkeep.*;

import java.time.Instant;
import java.util.*;

/** One shared type. Rotate units across deadlines as in the original #180 fixture. */
final class Fixture {
    static State state(BuildingBenchmark.Terms terms, int n, int off, int deadlines) {
        var type = new BuildingType("service", terms.cost(), terms.extraction(), terms.capacity(), terms.storage());
        var counts = new HashMap<Group, Long>();
        if (off < n) counts.put(Group.running(type.id()), (long) n - off);
        for (int j = 0; j < deadlines; j++) {
            var deadline = new Time(Instant.EPOCH.plusSeconds(3600 + j));
            counts.put(Group.waiting(type.id(), deadline), (long) ((off - 1 - j) / deadlines + 1));
        }
        return new State(Map.of(type.id(), type), counts, terms.coverage());
    }

    static Proposal half(Decision d) {
        var entry = d.candidates().entrySet().iterator().next();
        return Proposal.all(Map.of(entry.getKey(), entry.getValue() / 2));
    }

    static Map<String, Long> counts(State state, Time end) {
        var counts = new TreeMap<String, Long>();
        counts.put("running", 0L);
        state.groups().forEach((group, n) ->
                counts.put(group.operating() ? "running" : group.retryAt().orElseThrow().toString(), n));
        return counts;
    }

    static long count(Transition transition) { return transition.count(); }
    static Object shared(State state) { return state.definitions().get("service"); }
}
