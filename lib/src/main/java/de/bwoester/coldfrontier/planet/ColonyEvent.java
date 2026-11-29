package de.bwoester.coldfrontier.planet;

import de.bwoester.coldfrontier.resources.ResourceType;
import de.bwoester.coldfrontier.time.GameTime;

import java.util.Map;

/** A gameplay outcome recorded at its effective time. */
public record ColonyEvent(GameTime time, Kind kind, String subject,
                          Map<ResourceType, Long> amounts, Map<ResourceType, Long> eligibleStock) {
    public ColonyEvent {
        amounts = Map.copyOf(amounts);
        eligibleStock = Map.copyOf(eligibleStock);
    }

    public enum Kind {
        PRODUCTION, RECIPE_COMPLETED, CONSTRUCTION_COMPLETED, DRINKING_WATER,
        UPKEEP_PAID, UPKEEP_SHORTFALL, SHUTDOWN, FACILITY_OPERATIONAL, RECIPE_STARTED
    }
}
