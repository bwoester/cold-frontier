package de.bwoester.coldfrontier.planet;

import de.bwoester.coldfrontier.resources.ResourceAmounts;
import de.bwoester.coldfrontier.resources.ResourceType;

import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Selects facilities to shut down after the colony cannot pay a pooled bill.
 * The strategy can change which capacity is lost while the colony owns
 * eligibility, payment, shutdown effects and recordkeeping. Implementations
 * should return the same choice for the same inputs so replay is reproducible.
 */
@FunctionalInterface
public interface UpkeepShutdownStrategy {
    /**
     * Chooses from the eligible facilities for a particular failed bill.
     * The colony validates the returned IDs before applying any shutdowns.
     *
     * @param shortfall the amounts due and eligible stock after residents are served
     * @param candidates facilities with demand for at least one deficient resource
     * @return the stable IDs of the selected facilities
     */
    Set<Long> select(Shortfall shortfall, List<Candidate> candidates);

    /**
     * The facts behind a failed pooled bill, used to identify which resources
     * were deficient at settlement.
     *
     * @param due all whole units due on the bill
     * @param eligibleStock stock available for each billed resource before payment
     */
    record Shortfall(ResourceAmounts due, Map<ResourceType, Long> eligibleStock) {}

    /**
     * An eligible facility and the rates it would contribute while operating.
     *
     * @param facility facility identity and status
     * @param hourlyUpkeep whole units per game hour by resource
     */
    record Candidate(ColonyState.Facility facility, ResourceAmounts hourlyUpkeep) {}

    /**
     * Creates the default policy that selects the latest construction completion
     * for each deficient resource. The highest facility ID breaks same-time ties.
     * A facility selected for multiple resources shuts down once.
     *
     * <p>For example, if energy is deficient and facilities 2 and 5 both use
     * energy, the strategy selects whichever completed later. If they completed
     * at the same time, it selects 5. A new facility can be selected even when
     * the failed bill was accrued by older facilities.
     *
     * @return the newest-eligible-first strategy
     */
    static UpkeepShutdownStrategy newestFirst() {
        return (shortfall, candidates) -> {
            var byCompletion = Comparator.comparing(ColonyState.Facility::completedAt)
                    .thenComparingLong(ColonyState.Facility::id);
            Set<Long> selected = new LinkedHashSet<>();
            for (ResourceType type : ResourceType.values()) {
                if (shortfall.due().amountOf(type) > shortfall.eligibleStock().getOrDefault(type, 0L)) {
                    candidates.stream().filter(candidate -> candidate.hourlyUpkeep().amountOf(type) > 0)
                            .max(Comparator.comparing(Candidate::facility, byCompletion))
                            .ifPresent(candidate -> selected.add(candidate.facility().id()));
                }
            }
            return selected;
        };
    }
}
