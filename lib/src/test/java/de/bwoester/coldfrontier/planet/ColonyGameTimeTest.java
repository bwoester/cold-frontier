package de.bwoester.coldfrontier.planet;

import de.bwoester.coldfrontier.TickCoordinator;
import de.bwoester.coldfrontier.accounting.PlanetResourceSetMsg;
import de.bwoester.coldfrontier.accounting.ResourceSetMsg;
import de.bwoester.coldfrontier.buildings.Building;
import de.bwoester.coldfrontier.buildings.BuildingMsg;
import de.bwoester.coldfrontier.buildings.StaticBuildingDataProvider;
import de.bwoester.coldfrontier.production.recipe.Recipe;
import de.bwoester.coldfrontier.prototype.testing.InMemoryPlanetSimulation;
import de.bwoester.coldfrontier.resources.ResourceAmounts;
import de.bwoester.coldfrontier.resources.ResourceType;
import de.bwoester.coldfrontier.time.GameTime;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;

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
            assertEquals(time, colony.state().facilities().getLast().completedAt());
            assertEquals(openingEnergy == 1 ? List.of(PRODUCTION, CONSTRUCTION_COMPLETED, UPKEEP_PAID, FACILITY_OPERATIONAL)
                            : List.of(PRODUCTION, CONSTRUCTION_COMPLETED, UPKEEP_SHORTFALL, SHUTDOWN),
                    simulation.colonyEvents().stream().map(ColonyEvent::kind).toList());
            assertTrue(simulation.colonyEvents().stream().allMatch(event -> event.time().equals(time)));
        }
    }

    @Test
    void shutdownOrdersByCompletionTimeBeforeBreakingTiesById() {
        var strategy = UpkeepShutdownStrategy.newestFirst();
        var demand = new ResourceAmounts(Map.of(ENERGY, 1L));
        var shortage = new UpkeepShutdownStrategy.Shortfall(demand, Map.of(ENERGY, 0L));
        var later = GameTime.of(Duration.ofSeconds(1));
        var olderWithHigherId = new UpkeepShutdownStrategy.Candidate(
                new ColonyState.Facility(9, Building.IRON_MINE, GameTime.ZERO, ColonyState.Status.OPERATING), demand);
        var newer = new UpkeepShutdownStrategy.Candidate(
                new ColonyState.Facility(1, Building.IRON_MINE, later, ColonyState.Status.OPERATING), demand);
        var sameTime = new UpkeepShutdownStrategy.Candidate(
                new ColonyState.Facility(2, Building.IRON_MINE, later, ColonyState.Status.PENDING_SUPPLY), demand);

        assertEquals(Set.of(1L), strategy.select(shortage, List.of(olderWithHigherId, newer)));
        assertEquals(Set.of(2L), strategy.select(shortage, List.of(sameTime, olderWithHigherId, newer)));
    }

    @Test
    void failedPlayerActionLeavesEarnedWorkSettledAtItsOriginalTime() {
        var simulation = create(Map.of(ENERGY, 2L), Map.of(Building.IRON_MINE, 1L),
                Map.of(Building.IRON_MINE, facility(1, Map.of(ENERGY, 3600L), Map.of(IRON, 3600L))));
        var coordinator = simulation.coordinator();
        var first = GameTime.of(Duration.ofSeconds(1));
        var second = GameTime.of(Duration.ofSeconds(2));
        var failure = new IllegalStateException("Player action failed");
        var laterFailure = new IllegalArgumentException("Another player action failed");
        List<Long> observedIron = new ArrayList<>();
        coordinator.schedulePlayerAction(first, () -> { throw failure; });
        coordinator.schedulePlayerAction(first,
                () -> observedIron.add(simulation.account().getBalance().amountOf(IRON)));
        coordinator.schedulePlayerAction(first, () -> { throw laterFailure; });

        assertSame(failure, assertThrows(IllegalStateException.class, () -> coordinator.advanceTo(second)));
        assertEquals(List.of(laterFailure), List.of(failure.getSuppressed()));
        assertEquals(first, coordinator.now());
        assertEquals(List.of(0L), observedIron);
        assertEquals(1, simulation.account().getBalance().amountOf(IRON));
        assertEquals(1, simulation.account().getBalance().amountOf(ENERGY));

        coordinator.advanceTo(second);
        assertEquals(2, simulation.account().getBalance().amountOf(IRON));
        assertEquals(0, simulation.account().getBalance().amountOf(ENERGY));
        assertEquals(List.of(0L), observedIron);
        var events = simulation.colonyEvents();
        assertEquals(List.of(PRODUCTION, UPKEEP_PAID, PRODUCTION, UPKEEP_PAID),
                events.stream().map(ColonyEvent::kind).toList());
        assertEquals(List.of(first, first, second, second), events.stream().map(ColonyEvent::time).toList());
    }

    @Test
    void failedOpeningSystemInputPreventsSkippingAnUnsettledBoundary() {
        var simulation = create(Map.of(), Map.of(Building.IRON_MINE, 1L),
                Map.of(Building.IRON_MINE, facility(1, Map.of(), Map.of(IRON, 3600L))));
        var coordinator = simulation.coordinator();
        var first = GameTime.of(Duration.ofSeconds(1));
        var second = GameTime.of(Duration.ofSeconds(2));
        var failure = new IllegalStateException("System input failed");
        coordinator.scheduleSystemInput(first, () -> { throw failure; });

        assertSame(failure, assertThrows(IllegalStateException.class, () -> coordinator.advanceTo(second)));
        assertThrows(IllegalStateException.class, () -> coordinator.advanceTo(second));
        assertEquals(first, coordinator.now());
        assertEquals(0, simulation.account().getBalance().amountOf(IRON));
        assertTrue(simulation.colonyEvents().isEmpty());
    }

    @Test
    void legacyMineOnlyCreditsIronWhenItsEnergyConsumptionCanBeBooked() {
        var simulation = InMemoryPlanetSimulation.create(TickCoordinator.DEFAULT_TICK_DURATION,
                new StaticBuildingDataProvider(), Map.of(Building.IRON_MINE, 1L),
                new PlanetResourceSetMsg(Map.of(ENERGY, 1L)), ResourceSetMsg.createDefault());

        simulation.coordinator().advanceTo(Duration.ofSeconds(2));

        assertEquals(1, simulation.account().getBalance().amountOf(IRON));
        assertEquals(0, simulation.account().getBalance().amountOf(ENERGY));
        assertEquals(List.of(GameTime.of(Duration.ofSeconds(1))),
                simulation.colonyEvents().stream().map(ColonyEvent::time).toList());
    }

    @Test
    void fundedRecipeKeepsProgressWhenItsLastContributorShutsDown() {
        var simulation = create(Map.of(ICE, 1L), Map.of(Building.STEEL_MILL, 1L),
                Map.of(Building.STEEL_MILL, facility(1, Map.of(ENERGY, 3600L), Map.of())));
        var colony = simulation.planet().colony();
        colony.registerRecipe("water",
                new Recipe(new ResourceAmounts(Map.of(ICE, 1L)), new ResourceAmounts(Map.of(WATER, 1L))),
                Building.STEEL_MILL, 1800);
        simulation.coordinator().advanceTo(Duration.ofSeconds(3));

        assertEquals(GameTime.ONE.divide(GameTime.of(2)), colony.state().recipes().getFirst().progress());
        assertEquals(0, simulation.account().getBalance().amountOf(ICE));
        assertEquals(0, simulation.account().getBalance().amountOf(WATER));
        assertEquals(List.of(RECIPE_STARTED, UPKEEP_SHORTFALL, SHUTDOWN),
                simulation.colonyEvents().stream().map(ColonyEvent::kind).toList());
    }

    @Test
    void fundedRecipeUsesCurrentCapacityAndStorageAtDifferentBoundaries() {
        var simulation = create(Map.of(ICE, 1L), Map.of(), Map.of());
        var colony = simulation.planet().colony();
        var coordinator = simulation.coordinator();
        colony.registerRecipe("water", new Recipe(new ResourceAmounts(Map.of(ICE, 1L)),
                new ResourceAmounts(Map.of(WATER, 2L))), null, 900);
        colony.setStorageLimit(WATER, 2);
        var first = GameTime.of(Duration.ofSeconds(2));
        var second = GameTime.of(Duration.ofSeconds(3));
        coordinator.schedulePlayerAction(first, () -> colony.setRecipeRate("water", 1800));
        coordinator.scheduleSystemInput(second, () -> colony.setStorageLimit(WATER, 1));

        coordinator.advanceTo(first);
        assertEquals(GameTime.ONE.divide(GameTime.of(2)), colony.state().recipes().getFirst().progress());
        coordinator.advanceTo(second);

        assertEquals(0, simulation.account().getBalance().amountOf(ICE));
        assertEquals(1, simulation.account().getBalance().amountOf(WATER));
        assertEquals(List.of(RECIPE_STARTED, RECIPE_COMPLETED), simulation.colonyEvents().stream()
                .map(ColonyEvent::kind).toList());
        assertEquals(second, simulation.colonyEvents().getLast().time());
        assertEquals(Map.of(WATER, 1L), simulation.colonyEvents().getLast().amounts());
    }

    @Test
    void recipeStartStrategyCanChooseWhichRecipeGetsTheLastInput() {
        var simulation = InMemoryPlanetSimulation.createGameTime(new StaticBuildingDataProvider(), Map.of(),
                new PlanetResourceSetMsg(Map.of(ICE, 1L)), Map.of(), (stock, candidates) ->
                        candidates.stream().map(RecipeStartStrategy.Candidate::id).sorted(Comparator.reverseOrder()).toList());
        var colony = simulation.planet().colony();
        var inputs = new ResourceAmounts(Map.of(ICE, 1L));
        colony.registerRecipe("a-water", new Recipe(inputs, new ResourceAmounts(Map.of(WATER, 1L))), null, 3600);
        colony.registerRecipe("b-iron", new Recipe(inputs, new ResourceAmounts(Map.of(IRON, 1L))), null, 3600);

        simulation.coordinator().advanceTo(Duration.ofSeconds(1));
        assertEquals(1, simulation.account().getBalance().amountOf(IRON));
        assertEquals(0, simulation.account().getBalance().amountOf(WATER));
        assertEquals(List.of("b-iron", "b-iron"), simulation.colonyEvents().stream().map(ColonyEvent::subject).toList());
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
