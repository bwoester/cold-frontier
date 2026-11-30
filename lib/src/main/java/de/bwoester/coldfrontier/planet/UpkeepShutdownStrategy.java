package de.bwoester.coldfrontier.planet;

import de.bwoester.coldfrontier.buildings.Building;
import de.bwoester.coldfrontier.resources.ResourceAmounts;
import de.bwoester.coldfrontier.resources.ResourceType;
import de.bwoester.coldfrontier.time.GameTime;

import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * Selects reductions in operating capacity after a pooled upkeep bill fails.
 * Strategies inspect grouped counts and ages while the colony owns eligibility,
 * payment and the resulting state changes.
 */
@FunctionalInterface
public interface UpkeepShutdownStrategy {
    /**
     * Chooses which eligible completions to stop.
     * @param shortfall the whole bill and available stock
     * @param candidates groups contributing to a deficient resource
     * @return selections, each reducing its group by one building
     */
    Set<Selection> select(Shortfall shortfall, List<Candidate> candidates);

    /**
     * The facts behind a failed pooled bill.
     * @param due all whole units due
     * @param eligibleStock stock available for each billed resource before payment
     */
    record Shortfall(ResourceAmounts due, Map<ResourceType, Long> eligibleStock) {
        boolean deficient(ResourceType type) {
            return due.amountOf(type) > eligibleStock.getOrDefault(type, 0L);
        }
    }

    /**
     * Identifies one unit of capacity to stop by building type and age.
     * @param building selected building type
     * @param completedAt effective time of its construction completion
     */
    record Selection(Building building, GameTime completedAt) {}

    /**
     * Describes a type eligible to lose capacity at this boundary.
     * @param building building type
     * @param facilities existing operating counts and ages
     * @param pendingCompletion completion awaiting supply, or empty
     * @param hourlyUpkeep rates per operating building
     */
    record Candidate(Building building, FacilityGroup facilities, Optional<GameTime> pendingCompletion,
                     ResourceAmounts hourlyUpkeep) {
        GameTime newestCompletion() {
            return pendingCompletion.orElseGet(() -> facilities.newestCompletion().orElseThrow());
        }

        boolean includes(GameTime completion) {
            return pendingCompletion.filter(completion::equals).isPresent() || facilities.canStop(completion);
        }
    }

    /**
     * Selects the latest completion for each deficient resource. Building type
     * names break equal-time ties across types, and selecting the same
     * completion for multiple resources reduces capacity only once.
     * @return the newest-eligible-first strategy
     */
    static UpkeepShutdownStrategy newestFirst() {
        var byCompletion = Comparator.comparing(Candidate::newestCompletion)
                .thenComparing(candidate -> candidate.building().name());
        return (shortfall, candidates) -> {
            Set<Selection> selected = new LinkedHashSet<>();
            for (ResourceType type : ResourceType.values()) {
                if (shortfall.deficient(type)) {
                    candidates.stream().filter(candidate -> candidate.hourlyUpkeep().amountOf(type) > 0)
                            .max(byCompletion)
                            .ifPresent(candidate -> selected.add(new Selection(candidate.building(), candidate.newestCompletion())));
                }
            }
            return selected;
        };
    }
}
