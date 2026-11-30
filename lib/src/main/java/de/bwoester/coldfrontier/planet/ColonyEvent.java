package de.bwoester.coldfrontier.planet;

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
 * @param subject recipe ID or building type when applicable, or an empty string
 * @param amounts whole units involved in the outcome by resource
 * @param eligibleStock stock seen by the supply decision, or an empty map
 */
public record ColonyEvent(GameTime time, Kind kind, String subject,
                          Map<ResourceType, Long> amounts, Map<ResourceType, Long> eligibleStock) {
    /**
     * Copies the quantity maps so the audit record remains stable after settlement.
     */
    public ColonyEvent {
        amounts = Map.copyOf(amounts);
        eligibleStock = Map.copyOf(eligibleStock);
    }

    /**
     * Identifies the phase outcome recorded in a colony audit event.
     */
    public enum Kind {
        /** A whole net production change was booked in the ledger. */
        PRODUCTION,
        /** A funded operation completed and credited the output that fit. */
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
        /** A newly completed facility became operational after supply evaluation. */
        FACILITY_OPERATIONAL,
        /** A recipe prepaid its inputs and began at zero progress. */
        RECIPE_STARTED,
        /** A recipe entered an ingredient shortage. Quantities cover every required ingredient. */
        RECIPE_SHORTFALL
    }
}
