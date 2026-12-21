package de.bwoester.coldfrontier.buildings;

import de.bwoester.coldfrontier.accounting.PlanetResourceSetMsg;
import de.bwoester.coldfrontier.accounting.ResourceSetMsg;
import de.bwoester.coldfrontier.resources.ResourceAmounts;
import org.junit.jupiter.api.Test;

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
}
