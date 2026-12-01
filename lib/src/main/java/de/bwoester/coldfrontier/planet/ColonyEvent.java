package de.bwoester.coldfrontier.planet;

import com.fasterxml.jackson.annotation.JsonInclude;
import de.bwoester.coldfrontier.resources.ResourceType;
import de.bwoester.coldfrontier.time.GameTime;

import java.util.Map;

/**
 * Records an outcome at the game time it took effect. These records let
 * audit consumers explain same-time allocations and compare different
 * advance schedules.
 *
 * <p>For example, an upkeep shortfall records the entire bill in
 * {@code amounts} and the stock checked for that bill in
 * {@code eligibleStock}. The subsequent shutdown is recorded separately
 * at the same timestamp with the affected building type as the subject.
 *
 * @param time effective timestamp in game nanoseconds
 * @param kind the outcome that determines the meaning of the quantities
 * @param subject colony ID for pooled production, recipe ID or building type when applicable, or an empty string
 * @param amounts whole units involved in the outcome by resource
 * @param eligibleStock stock seen by the supply decision, or an empty map
 * @param previousCapacity capacity before a storage capacity change, or an empty map
 * @param output individual resource outcomes for production or recipe completion, or an empty map
 */
public record ColonyEvent(GameTime time, Kind kind, String subject,
                          Map<ResourceType, Long> amounts, Map<ResourceType, Long> eligibleStock,
                          @JsonInclude(JsonInclude.Include.NON_EMPTY) Map<ResourceType, Long> previousCapacity,
                          @JsonInclude(JsonInclude.Include.NON_EMPTY) Map<ResourceType, Output> output) {
    /**
     * Copies the quantity maps so the audit record remains stable after settlement.
     */
    public ColonyEvent {
        amounts = Map.copyOf(amounts);
        eligibleStock = Map.copyOf(eligibleStock);
        previousCapacity = previousCapacity == null ? Map.of() : Map.copyOf(previousCapacity);
        output = output == null ? Map.of() : Map.copyOf(output);
    }

    /**
     * Creates an outcome with no incoming output to report.
     *
     * @param time effective timestamp in game nanoseconds
     * @param kind the outcome that determines the meaning of the quantities
     * @param subject recipe ID or building type when applicable
     * @param amounts whole units involved in the outcome by resource
     * @param eligibleStock stock seen by the supply decision, or an empty map
     * @param previousCapacity capacity before a storage capacity change, or an empty map
     */
    public ColonyEvent(GameTime time, Kind kind, String subject, Map<ResourceType, Long> amounts,
                       Map<ResourceType, Long> eligibleStock, Map<ResourceType, Long> previousCapacity) {
        this(time, kind, subject, amounts, eligibleStock, previousCapacity, Map.of());
    }

    /**
     * Creates an outcome with no previous storage capacity to report.
     *
     * @param time effective timestamp in game nanoseconds
     * @param kind the outcome that determines the meaning of the quantities
     * @param subject recipe ID or building type when applicable
     * @param amounts whole units involved in the outcome by resource
     * @param eligibleStock stock seen by the supply decision, or an empty map
     */
    public ColonyEvent(GameTime time, Kind kind, String subject, Map<ResourceType, Long> amounts,
                       Map<ResourceType, Long> eligibleStock) {
        this(time, kind, subject, amounts, eligibleStock, Map.of());
    }

    /**
     * Whole output for one resource. For pooled production the event subject
     * identifies the colony. For recipe output it identifies the recipe.
     *
     * @param produced total output completed at the effective time
     * @param accepted output added to stock
     * @param lost output discarded because it did not fit
     */
    public record Output(long produced, long accepted, long lost) {
        /**
         * Validates that nonnegative accepted and lost quantities account for all produced output.
         *
         * @throws IllegalArgumentException if a quantity is negative or the quantities do not balance
         */
        public Output {
            if (produced < 0 || accepted < 0 || lost < 0) {
                throw new IllegalArgumentException("Output quantities must be nonnegative");
            }
            if (accepted > produced || lost != produced - accepted) {
                throw new IllegalArgumentException("Produced output must equal accepted plus lost output");
            }
        }
    }

    /**
     * Identifies the phase outcome recorded in a colony audit event.
     */
    public enum Kind {
        /** A colony's pooled whole production finished, including any discarded output. */
        PRODUCTION,
        /** A funded operation completed, including any discarded output. */
        RECIPE_COMPLETED,
        /** A building completed and entered supply evaluation. */
        CONSTRUCTION_COMPLETED,
        /** Supply checked available water against residents' current demand. */
        DRINKING_WATER,
        /** The full pooled upkeep bill was paid. */
        UPKEEP_PAID,
        /** At least one billed resource was short, so the bill stayed unpaid. */
        UPKEEP_SHORTFALL,
        /** An eligible facility lost its operating capacity. */
        SHUTDOWN,
        /** Operating storage changed. Amounts contain the new capacities for affected resources. */
        STORAGE_CAPACITY_CHANGED,
        /** Excess stock was discarded after a capacity decrease. Amounts contain the losses. */
        STORAGE_LOST,
        /** A newly completed facility became operational after supply evaluation. */
        FACILITY_OPERATIONAL,
        /** A recipe prepaid its inputs and began at zero progress. */
        RECIPE_STARTED,
        /** A recipe entered an ingredient shortage. Quantities cover every required ingredient. */
        RECIPE_SHORTFALL
    }
}
