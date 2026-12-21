package de.bwoester.coldfrontier.buildings;

import com.fasterxml.jackson.databind.ObjectMapper;
import de.bwoester.coldfrontier.accounting.PlanetResourceSetMsg;
import de.bwoester.coldfrontier.accounting.ResourceSetMsg;
import de.bwoester.coldfrontier.resources.ResourceAmounts;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.EnumMap;
import java.util.Map;

import static de.bwoester.coldfrontier.resources.ResourceType.ENERGY;
import static de.bwoester.coldfrontier.resources.ResourceType.IRON;
import static de.bwoester.coldfrontier.resources.ResourceType.POPULATION;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StaticBuildingDataProviderTest {
    @Test
    void generatedDefinitionMatchesTheOriginalPrototype() {
        BuildingDataProvider provider = LegacyBuildings.ORIGINAL;
        var original = new BuildingMsg("IRON_MINE", 2L,
                new ResourceSetMsg(new PlanetResourceSetMsg(Map.of(IRON, 1L, ENERGY, 1L, POPULATION, 1L)), 1),
                new ResourceSetMsg(new PlanetResourceSetMsg(Map.of(IRON, 3600L)), 0),
                new ResourceAmounts(Map.of(ENERGY, 3600L)), ResourceAmounts.EMPTY);
        assertEquals(original, provider.getData(Building.IRON_MINE));
        assertNull(provider.getData(Building.STEEL_MILL));
    }

    @Test
    void editedValuesReachTheProviderAndPlayerProjection() throws IOException {
        var provider = new StaticBuildingDataProvider();
        var expected = new EnumMap<Building, BuildingMsg>(Building.class);
        try (var input = getClass().getResourceAsStream("/players.json")) {
            var entries = new ObjectMapper().readTree(input);
            assertTrue(entries.isArray());
            for (var entry : entries) {
                assertEquals("iron-mine", entry.required("id").textValue());
                var construction = entry.required("construction");
                var costs = new PlanetResourceSetMsg(Map.of(
                        IRON, construction.requiredAt("/planetResources/iron").longValue(),
                        ENERGY, construction.requiredAt("/planetResources/energy").longValue(),
                        POPULATION, construction.required("population").longValue()));
                var production = new PlanetResourceSetMsg(Map.of(
                        IRON, entry.requiredAt("/productionPerGameHour/iron").longValue()));
                var upkeep = new ResourceAmounts(Map.of(
                        ENERGY, entry.requiredAt("/fixedUpkeepPerGameHour/energy").longValue()));
                var storage = entry.required("storageCapacity");
                var mine = new BuildingMsg("IRON_MINE", construction.required("baseGameSeconds").longValue(),
                        new ResourceSetMsg(costs, construction.required("accountCredits").longValue()),
                        new ResourceSetMsg(production, 0), upkeep,
                        storage.isEmpty() ? ResourceAmounts.EMPTY
                                : new ResourceAmounts(Map.of(ENERGY, storage.required("energy").longValue())));
                assertNull(expected.put(Building.IRON_MINE, mine), "Duplicate player entry");
            }
        }
        for (var type : Building.values()) {
            assertEquals(expected.get(type), provider.getData(type), type.name());
        }
    }
}
