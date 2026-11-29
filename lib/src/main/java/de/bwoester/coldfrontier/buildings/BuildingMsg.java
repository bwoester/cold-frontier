package de.bwoester.coldfrontier.buildings;

import de.bwoester.coldfrontier.accounting.ResourceSetMsg;
import de.bwoester.coldfrontier.resources.ResourceAmounts;
import de.bwoester.coldfrontier.resources.ResourceType;

import java.util.Map;

/**
 * Defines the costs, duration and operating rates for a building type.
 * Construction and colony production share this definition so completed
 * facilities use the same rates throughout the simulation.
 *
 * @param id building definition identifier
 * @param buildTimeSeconds base duration in game seconds before construction multipliers
 * @param costs resources needed to order construction
 * @param productionPerHour net output per game hour, including negative rates for legacy consumption
 * @param upkeepPerHour nonnegative planetary upkeep per game hour, with {@code null} treated as empty
 */
public record BuildingMsg(
        String id,
        long buildTimeSeconds,
        ResourceSetMsg costs,
        ResourceSetMsg productionPerHour,
        ResourceAmounts upkeepPerHour
) {
    /**
     * Normalizes missing upkeep for older building definitions and validates that
     * upkeep can be settled against planetary stock.
     *
     * @throws IllegalArgumentException if upkeep includes player credits
     */
    public BuildingMsg {
        upkeepPerHour = upkeepPerHour == null ? new ResourceAmounts(Map.of()) : upkeepPerHour;
        if (upkeepPerHour.amountOf(ResourceType.CREDITS) != 0) {
            throw new IllegalArgumentException("Colony upkeep uses planetary resources");
        }
    }

    /**
     * Creates a definition without pooled upkeep for existing building providers.
     *
     * @param id building definition identifier
     * @param buildTimeSeconds base construction duration in game seconds
     * @param costs construction costs
     * @param productionPerHour net production rates per game hour
     */
    public BuildingMsg(String id, long buildTimeSeconds, ResourceSetMsg costs, ResourceSetMsg productionPerHour) {
        this(id, buildTimeSeconds, costs, productionPerHour, null);
    }
}
