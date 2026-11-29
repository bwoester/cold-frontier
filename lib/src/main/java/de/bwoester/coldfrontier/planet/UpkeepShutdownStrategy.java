package de.bwoester.coldfrontier.planet;

import de.bwoester.coldfrontier.resources.ResourceAmounts;
import de.bwoester.coldfrontier.resources.ResourceType;

import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@FunctionalInterface
public interface UpkeepShutdownStrategy {
    Set<Long> select(Shortfall shortfall, List<Candidate> candidates);

    record Shortfall(ResourceAmounts due, Map<ResourceType, Long> eligibleStock) {}

    record Candidate(ColonyState.Facility facility, ResourceAmounts hourlyUpkeep) {}

    /** Facility IDs are allocated in completion order and also resolve simultaneous completions. */
    static UpkeepShutdownStrategy newestFirst() {
        return (shortfall, candidates) -> {
            Set<Long> selected = new LinkedHashSet<>();
            for (ResourceType type : ResourceType.values()) {
                if (shortfall.due().amountOf(type) > shortfall.eligibleStock().getOrDefault(type, 0L)) {
                    candidates.stream().filter(candidate -> candidate.hourlyUpkeep().amountOf(type) > 0)
                            .max(Comparator.comparingLong(candidate -> candidate.facility().id()))
                            .ifPresent(candidate -> selected.add(candidate.facility().id()));
                }
            }
            return selected;
        };
    }
}
