package de.bwoester.coldfrontier.buildings;

import de.bwoester.coldfrontier.accounting.ResourceSetMsg;
import de.bwoester.coldfrontier.resources.ResourceAmounts;
import de.bwoester.coldfrontier.resources.ResourceType;

import java.util.Objects;

/**
 * Defines the costs, duration and operating rates for a building type.
 * Construction and colony production share this definition so completed
 * facilities use the same rates throughout the simulation.
 *
 * @param id building definition identifier
 * @param buildTimeSeconds base duration in game seconds before construction multipliers
 * @param costs resources needed to order construction
 * @param productionPerHour net output per game hour, including negative rates for legacy consumption
 * @param upkeepPerHour nonnegative planetary upkeep per game hour
 */
public record BuildingMsg(
        String id,
        long buildTimeSeconds,
        ResourceSetMsg costs,
        ResourceSetMsg productionPerHour,
        ResourceAmounts upkeepPerHour
) {
    /**
     * Requires an explicit upkeep definition so payment always uses planetary stock.
     *
     * @throws IllegalArgumentException if upkeep includes player credits
     */
    public BuildingMsg {
        Objects.requireNonNull(upkeepPerHour, "upkeepPerHour");
        if (upkeepPerHour.amountOf(ResourceType.CREDITS) != 0) {
            throw new IllegalArgumentException("Colony upkeep uses planetary resources");
        }
    }

}
