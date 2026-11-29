package de.bwoester.coldfrontier.planet;

import de.bwoester.coldfrontier.TickCoordinator;
import de.bwoester.coldfrontier.accounting.PlanetResourceSetMsg;
import de.bwoester.coldfrontier.accounting.ResourceSetMsg;
import de.bwoester.coldfrontier.buildings.Building;
import de.bwoester.coldfrontier.buildings.BuildingMsg;
import de.bwoester.coldfrontier.production.recipe.Recipe;
import de.bwoester.coldfrontier.production.recipe.RecipeProcessing;
import de.bwoester.coldfrontier.prototype.testing.InMemoryPlanetSimulation;
import de.bwoester.coldfrontier.resources.ResourceAmounts;
import de.bwoester.coldfrontier.resources.ResourceType;
import de.bwoester.coldfrontier.time.GameTime;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static de.bwoester.coldfrontier.planet.ColonyEvent.Kind.*;
import static de.bwoester.coldfrontier.resources.ResourceType.*;
import static org.junit.jupiter.api.Assertions.*;

class ColonyGameTimeTest {
    @Test
    void completionCanBeSelectedAndOperatingEffectIsInvisibleToEarlierActions() {
        for (long openingEnergy : List.of(0L, 1L)) {
            var simulation = create(Map.of(ENERGY, openingEnergy), Map.of(Building.IRON_MINE, 1L),
                    Map.of(Building.IRON_MINE, facility(1, Map.of(ENERGY, 3600L), Map.of(IRON, 3600L)),
                            Building.OBSERVATORY, facility(1, Map.of(ENERGY, 3600L), Map.of())));
            var colony = simulation.planet().colony();
            simulation.progressService().startBuilding(Building.OBSERVATORY, 1);
            var time = GameTime.of(Duration.ofSeconds(1));
            List<Boolean> observations = new ArrayList<>();
            simulation.coordinator().schedulePlayerAction(time, () -> observations.add(colony.isOperating(2)));
            simulation.coordinator().advanceTo(time);

            assertEquals(List.of(false), observations);
            assertEquals(1, simulation.account().getBalance().amountOf(IRON));
            assertEquals(openingEnergy == 1, colony.isOperating(2));
            assertEquals(openingEnergy == 1 ? List.of(PRODUCTION, CONSTRUCTION_COMPLETED, UPKEEP_PAID, FACILITY_OPERATIONAL)
                            : List.of(PRODUCTION, CONSTRUCTION_COMPLETED, UPKEEP_SHORTFALL, SHUTDOWN),
                    simulation.colonyEvents().stream().map(ColonyEvent::kind).toList());
            assertTrue(simulation.colonyEvents().stream().allMatch(event -> event.time().equals(time)));
        }
    }

    @Test
    void fundedRecipeKeepsProgressWhenItsLastContributorShutsDown() {
        var simulation = create(Map.of(ICE, 1L), Map.of(Building.STEEL_MILL, 1L),
                Map.of(Building.STEEL_MILL, facility(1, Map.of(ENERGY, 3600L), Map.of())));
        var colony = simulation.planet().colony();
        colony.registerRecipe("water", new RecipeProcessing(
                new Recipe(new ResourceAmounts(Map.of(ICE, 1L)), new ResourceAmounts(Map.of(WATER, 1L))),
                1800, Map.of()), Building.STEEL_MILL);
        simulation.coordinator().advanceTo(Duration.ofSeconds(3));

        assertEquals(GameTime.ONE.divide(GameTime.of(2)), colony.state().recipes().getFirst().progress());
        assertEquals(0, simulation.account().getBalance().amountOf(ICE));
        assertEquals(0, simulation.account().getBalance().amountOf(WATER));
        assertEquals(List.of(RECIPE_STARTED, UPKEEP_SHORTFALL, SHUTDOWN),
                simulation.colonyEvents().stream().map(ColonyEvent::kind).toList());
    }

    @Test
    void constructionAndMiningCrossAtExactTimesWithDifferentAdvanceSubdivisions() {
        var direct = exactBoundarySimulation();
        var subdivided = exactBoundarySimulation();
        var completion = GameTime.of(Duration.ofMillis(3300));
        var wholeIron = completion.add(GameTime.HOUR.divide(GameTime.of(7)));
        direct.coordinator().advanceTo(wholeIron);
        subdivided.coordinator().advanceTo(Duration.ofSeconds(3));
        assertTrue(subdivided.progressService().hasBuildingInProgress());
        subdivided.coordinator().advanceTo(Duration.ofSeconds(5));
        subdivided.coordinator().advanceTo(Duration.ofMinutes(5));
        subdivided.coordinator().advanceTo(wholeIron);
        subdivided.coordinator().advanceTo(wholeIron);

        var outcomes = direct.colonyEvents();
        assertEquals(List.of(CONSTRUCTION_COMPLETED, FACILITY_OPERATIONAL, PRODUCTION),
                outcomes.stream().map(ColonyEvent::kind).toList());
        assertEquals(List.of(completion, completion, wholeIron), outcomes.stream().map(ColonyEvent::time).toList());
        assertEquals(outcomes, subdivided.colonyEvents());
        assertEquals(direct.planet().colony().state(), subdivided.planet().colony().state());
        assertEquals(direct.account().getBalance(), subdivided.account().getBalance());
        assertEquals(1, direct.account().getBalance().amountOf(IRON));
    }

    private static InMemoryPlanetSimulation exactBoundarySimulation() {
        var simulation = create(Map.of(), Map.of(),
                Map.of(Building.IRON_MINE, facility(3, Map.of(), Map.of(IRON, 7L))));
        simulation.progressService().startBuilding(Building.IRON_MINE, 1.1);
        return simulation;
    }

    private static BuildingMsg facility(long seconds, Map<ResourceType, Long> upkeep, Map<ResourceType, Long> output) {
        return new BuildingMsg("fixture", seconds, ResourceSetMsg.createDefault(),
                new ResourceSetMsg(new PlanetResourceSetMsg(output), 0), new ResourceAmounts(upkeep));
    }

    private static InMemoryPlanetSimulation create(Map<ResourceType, Long> stock, Map<Building, Long> completed,
                                                    Map<Building, BuildingMsg> facilities) {
        return InMemoryPlanetSimulation.create(TickCoordinator.DEFAULT_TICK_DURATION, facilities::get,
                completed, new PlanetResourceSetMsg(stock), ResourceSetMsg.createDefault());
    }
}
