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
 * @param productionPerHour output per game hour. Only the fixed-tick prototype accepts negative rates
 * @param upkeepPerHour nonnegative planetary upkeep per game hour
 * @param storageCapacity capacity per resource provided while the facility is operational
 */
public record BuildingMsg(
        String id,
        long buildTimeSeconds,
        ResourceSetMsg costs,
        ResourceSetMsg productionPerHour,
        ResourceAmounts upkeepPerHour,
        ResourceAmounts storageCapacity
) {
    /**
     * Validates that upkeep uses planetary stock and capacity is defined for stored resources.
     *
     * @throws IllegalArgumentException if upkeep includes credits or capacity targets an unlimited resource
     */
    public BuildingMsg {
        Objects.requireNonNull(upkeepPerHour, "upkeepPerHour");
        if (upkeepPerHour.amountOf(ResourceType.CREDITS) != 0) {
            throw new IllegalArgumentException("Colony upkeep uses planetary resources");
        }
        Objects.requireNonNull(storageCapacity, "storageCapacity");
        if (storageCapacity.amounts().keySet().stream().anyMatch(type -> !type.requiresStorage())) {
            throw new IllegalArgumentException("Only resources requiring storage can have building capacity");
        }
    }

    /**
     * Defines a building with no storage contribution.
     *
     * @param id building definition identifier
     * @param buildTimeSeconds base duration in game seconds
     * @param costs resources needed to order construction
     * @param productionPerHour net output per game hour
     * @param upkeepPerHour planetary upkeep per game hour
     */
    public BuildingMsg(String id, long buildTimeSeconds, ResourceSetMsg costs,
                       ResourceSetMsg productionPerHour, ResourceAmounts upkeepPerHour) {
        this(id, buildTimeSeconds, costs, productionPerHour, upkeepPerHour, ResourceAmounts.EMPTY);
    }
}
