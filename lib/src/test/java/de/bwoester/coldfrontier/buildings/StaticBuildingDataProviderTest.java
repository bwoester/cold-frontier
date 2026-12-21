package de.bwoester.coldfrontier.buildings;

import com.fasterxml.jackson.databind.ObjectMapper;
import de.bwoester.coldfrontier.accounting.PlanetResourceSetMsg;
import de.bwoester.coldfrontier.accounting.ResourceSetMsg;
import de.bwoester.coldfrontier.resources.ResourceAmounts;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.Map;

import static de.bwoester.coldfrontier.resources.ResourceType.ENERGY;
import static de.bwoester.coldfrontier.resources.ResourceType.IRON;
import static de.bwoester.coldfrontier.resources.ResourceType.POPULATION;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class StaticBuildingDataProviderTest {
    @Test
    void generatedDefinitionMatchesTheOriginalPrototype() {
        BuildingDataProvider provider = new StaticBuildingDataProvider();
        var original = new BuildingMsg("IRON_MINE", 2L,
                new ResourceSetMsg(new PlanetResourceSetMsg(Map.of(IRON, 1L, ENERGY, 1L, POPULATION, 1L)), 1),
                new ResourceSetMsg(new PlanetResourceSetMsg(Map.of(IRON, 3600L)), 0),
                new ResourceAmounts(Map.of(ENERGY, 3600L)), ResourceAmounts.EMPTY);
        assertEquals(original, provider.getData(Building.IRON_MINE));
        assertNull(provider.getData(Building.STEEL_MILL));
    }

    @Test
    void editedValuesReachTheProviderAndPlayerProjection() throws IOException {
        var mine = new StaticBuildingDataProvider().getData(Building.IRON_MINE);
        try (var input = getClass().getResourceAsStream("/players.json")) {
            var entry = new ObjectMapper().readTree(input).required(0);
            assertEquals("iron-mine", entry.required("id").textValue());
            assertEquals(entry.requiredAt("/construction/planetResources/iron").longValue(),
                    mine.costs().planetResources().amountOf(IRON));
            assertEquals(entry.requiredAt("/productionPerGameHour/iron").longValue(),
                    mine.productionPerHour().planetResources().amountOf(IRON));
        }
    }
}
