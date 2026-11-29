package de.bwoester.coldfrontier.buildings;

import de.bwoester.coldfrontier.accounting.ResourceSetMsg;
import de.bwoester.coldfrontier.resources.ResourceAmounts;
import de.bwoester.coldfrontier.resources.ResourceType;

import java.util.Map;

/** Construction time uses game seconds. Net production rates use game hours, with negative rates for consumption. */
public record BuildingMsg(
        String id,
        long buildTimeSeconds,
        ResourceSetMsg costs,
        ResourceSetMsg productionPerHour,
        ResourceAmounts upkeepPerHour
) {
    public BuildingMsg {
        upkeepPerHour = upkeepPerHour == null ? new ResourceAmounts(Map.of()) : upkeepPerHour;
        if (upkeepPerHour.amountOf(ResourceType.CREDITS) != 0) {
            throw new IllegalArgumentException("Colony upkeep uses planetary resources");
        }
    }

    public BuildingMsg(String id, long buildTimeSeconds, ResourceSetMsg costs, ResourceSetMsg productionPerHour) {
        this(id, buildTimeSeconds, costs, productionPerHour, null);
    }
}
