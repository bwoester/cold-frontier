package de.bwoester.coldfrontier.economycore.simulation;

import de.bwoester.coldfrontier.economycore.catalog.ResourceCatalog.ResourceId;
import de.bwoester.coldfrontier.economycore.quantity.Quantity;
import de.bwoester.coldfrontier.economycore.simulation.Upkeep.*;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import static de.bwoester.coldfrontier.economycore.quantity.Quantity.ZERO;
import static de.bwoester.coldfrontier.economycore.simulation.Upkeep.Candidate.*;
import static de.bwoester.coldfrontier.economycore.simulation.Upkeep.Eligibility.COMPLETED;

/** Private to one advance. Index waiting groups by exact time so intervening events never age the queue. */
final class BuildingInventory {
    private final Map<String, BuildingType> definitions = new HashMap<>();
    private final Map<String, Long> totals = new HashMap<>();
    private final Map<String, Long> operating = new HashMap<>();
    private final Map<String, Long> disabled = new HashMap<>();
    private final TreeMap<Time, Map<String, Long>> retries = new TreeMap<>();

    BuildingInventory(State state) {
        definitions.putAll(state.definitions());
        state.groups().forEach((group, count) -> {
            totals.merge(group.type(), count, Math::addExact);
            if (group.operating()) operating.put(group.type(), count);
            else addDisabled(group, count);
        });
    }

    Map<String, Long> operating() {
        return Collections.unmodifiableMap(operating);
    }

    BuildingType definition(String type) {
        return definitions.get(type);
    }

    void open(Batch batch) {
        register(batch.definition(), batch.count());
        operating.merge(batch.definition().id(), batch.count(), Math::addExact);
    }

    void checkDefinition(BuildingType definition) {
        String type = definition.id();
        var previous = definitions.get(type);
        if (previous != null && !previous.equals(definition)) {
            throw new IllegalArgumentException("Conflicting building definitions for " + type);
        }
    }

    private void register(BuildingType definition, long count) {
        checkDefinition(definition);
        definitions.putIfAbsent(definition.id(), definition);
        totals.merge(definition.id(), count, Math::addExact);
    }

    void complete(BuildingType definition) {
        register(definition, 1);
    }

    void destroy(Group group, long count) {
        String type = group.type();
        var source = group.operating() ? operating : disabled;
        if (group.retryAt().isPresent()) source = retries.get(group.retryAt().get());
        if (source == null || count > source.getOrDefault(type, 0L)) {
            throw new IllegalArgumentException("Unavailable buildings in " + group);
        }
        subtract(source, type, count);
        if (source.isEmpty()) group.retryAt().ifPresent(retries::remove);
        subtract(totals, type, count);
        if (!totals.containsKey(type)) definitions.remove(type);
    }

    private static void subtract(Map<String, Long> counts, String type, long count) {
        long left = counts.get(type) - count;
        if (left == 0) counts.remove(type);
        else counts.put(type, left);
    }

    Quantity limit(Time time, Quantity interval) {
        return retries.isEmpty() ? interval : interval.min(retries.firstKey().hoursSince(time));
    }

    /** Freeze only the eligible definitions and counts. A strategy may retain its trial function. */
    Map<Candidate, Long> candidates(Time time, BuildingType completed) {
        var result = new TreeMap<Candidate, Long>();
        operating.forEach((type, count) -> result.put(incumbent(type), count));
        retries.getOrDefault(time, Map.of()).forEach((type, count) ->
                result.put(due(type), count));
        if (completed != null) {
            result.put(completion(completed.id()), 1L);
        }
        return Collections.unmodifiableSortedMap(result);
    }

    Map<String, BuildingType> eligibleDefinitions(Map<Candidate, Long> candidates) {
        var eligible = new HashMap<String, BuildingType>();
        for (var candidate : candidates.keySet()) eligible.put(candidate.type(), definition(candidate.type()));
        return Map.copyOf(eligible);
    }

    /** Publish only after validation. Non-recoveries use candidate order, successes use admission order. */
    void commit(Time time, Map<Candidate, Long> candidates, Proposal proposal, Recovery recovery,
                List<Transition> audit) {
        retries.remove(time);
        operating.clear();
        candidates.forEach((candidate, available) -> {
            String type = candidate.type();
            long selected = proposal.selected().getOrDefault(candidate, 0L);
            if (selected > 0) {
                operating.merge(type, selected, Math::addExact);
                if (candidate.eligibility() == COMPLETED) audit.add(new Transition(time, type, Outcome.ACTIVATED, selected));
            }
            long stopped = available - selected;
            if (stopped > 0) {
                var delay = recovery.nextDelay(definition(type), time);
                if (delay.filter(ZERO::equals).isPresent()) throw new IllegalArgumentException("Retry delay must be positive");
                addDisabled(new Group(type, false, delay.map(time::plusHours)), stopped);
                var outcome = switch (candidate.eligibility()) {
                    case OPERATING -> Outcome.DISABLED;
                    case COMPLETED -> Outcome.COMPLETED_DISABLED;
                    case RECOVERY_DUE -> Outcome.RETRY_FAILED;
                };
                audit.add(new Transition(time, type, outcome, stopped));
            }
        });
        for (var restart : proposal.restartOrder()) {
            audit.add(new Transition(time, restart.type(), Outcome.RECOVERED, restart.count()));
        }
    }

    private void addDisabled(Group group, long count) {
        var target = group.retryAt().map(at -> retries.computeIfAbsent(at, key -> new HashMap<>())).orElse(disabled);
        target.merge(group.type(), count, Math::addExact);
    }

    State snapshot(Map<ResourceId, Quantity> coverage) {
        var counts = new HashMap<Group, Long>();
        operating.forEach((type, count) -> counts.put(Group.running(type), count));
        disabled.forEach((type, count) -> counts.put(Group.disabled(type), count));
        retries.forEach((at, waiting) -> waiting.forEach((type, count) -> counts.put(Group.waiting(type, at), count)));
        return new State(definitions, counts, coverage);
    }
}
