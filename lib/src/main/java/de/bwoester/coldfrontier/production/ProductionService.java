package de.bwoester.coldfrontier.production;

import de.bwoester.coldfrontier.buildings.BuildingCountersMsg;
import de.bwoester.coldfrontier.buildings.BuildingDataProvider;
import de.bwoester.coldfrontier.resources.ResourceType;
import java.util.EnumMap;
import java.util.Map;

import static de.bwoester.coldfrontier.resources.ResourceType.CREDITS;

/**
 * Pools production rates for the game-time economy.
 */
public class ProductionService {

    private final BuildingDataProvider buildingDataProvider;

    /**
     * Creates a calculator for rates defined by the building catalog.
     *
     * @param buildingDataProvider source of building rates
     */
    public ProductionService(BuildingDataProvider buildingDataProvider) {
        this.buildingDataProvider = buildingDataProvider;
    }

    /**
     * Pools nonnegative game-time output, validating each operating definition
     * before another building's output can mask an invalid rate.
     *
     * @param operatingBuildings operating building counts by type
     * @return whole units of output per game hour, including player credits
     * @throws IllegalArgumentException if a definition has negative production
     */
    public Map<ResourceType, Long> gameTimeOutputPerHour(BuildingCountersMsg operatingBuildings) {
        var output = new EnumMap<ResourceType, Long>(ResourceType.class);
        operatingBuildings.counters().forEach((building, count) -> {
            var rate = buildingDataProvider.getData(building).productionPerHour();
            if (rate.credits() < 0 || rate.planetResources().amounts().values().stream().anyMatch(amount -> amount < 0)) {
                throw new IllegalArgumentException("Negative game-time production for " + building);
            }
            rate.planetResources().amounts().forEach((type, amount) ->
                    output.merge(type, Math.multiplyExact(amount, count), Math::addExact));
            if (rate.credits() > 0) {
                output.merge(CREDITS, Math.multiplyExact(rate.credits(), count), Math::addExact);
            }
        });
        return output;
    }
}
