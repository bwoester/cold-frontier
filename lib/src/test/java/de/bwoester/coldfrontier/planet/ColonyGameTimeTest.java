package de.bwoester.coldfrontier.planet;

import de.bwoester.coldfrontier.TickCoordinator;
import de.bwoester.coldfrontier.accounting.PlanetResourceSetMsg;
import de.bwoester.coldfrontier.accounting.ResourceSetMsg;
import de.bwoester.coldfrontier.accounting.TransactionMsg;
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
import java.util.Optional;
import java.util.OptionalLong;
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
            simulation.coordinator().schedulePlayerAction(time, () -> observations.add(colony.operatingCount(Building.OBSERVATORY) > 0));
            simulation.coordinator().advanceTo(time);

            assertEquals(List.of(false), observations);
            assertEquals(1, simulation.account().getBalance().amountOf(IRON));
            assertEquals(openingEnergy == 1, colony.operatingCount(Building.OBSERVATORY) > 0);
            var group = colony.state().facilities().get(Building.OBSERVATORY);
            assertEquals(openingEnergy == 1 ? java.util.Optional.of(time) : java.util.Optional.empty(),
                    group.newestCompletion());
            assertEquals(1 - openingEnergy, group.shutDown());
            assertEquals(openingEnergy == 1 ? List.of(PRODUCTION, CONSTRUCTION_COMPLETED, UPKEEP_PAID, FACILITY_OPERATIONAL)
                            : List.of(PRODUCTION, CONSTRUCTION_COMPLETED, UPKEEP_SHORTFALL, SHUTDOWN),
                    simulation.colonyEvents().stream().map(ColonyEvent::kind).toList());
            assertTrue(simulation.colonyEvents().stream().allMatch(event -> event.time().equals(time)));
        }
    }

    @Test
    void pendingCompletionCannotIncreaseCapacityEvenWhenItSettlesBeforeRecipeOutput() {
        var simulation = create(Map.of(WATER, 90L, STEEL, 1L, VV4A, 1L, ENERGY, 1L),
                Map.of(Building.CITY_CENTER, 1L),
                Map.of(Building.CITY_CENTER, facility(1, Map.of(), Map.of(), Map.of(WATER, 100L)),
                        Building.ENERGY_STORAGE, facility(1, Map.of(ENERGY, 3600L), Map.of(IRON, 3600L),
                                Map.of(WATER, 20L))));
        var colony = simulation.planet().colony();
        var time = GameTime.of(Duration.ofSeconds(1));
        colony.registerRecipe("water", new Recipe(new ResourceAmounts(Map.of(STEEL, 1L)),
                new ResourceAmounts(Map.of(WATER, 15L, CHEMICAL_ELEMENTS, 1L))), null, 3600);
        colony.registerRecipe("storage-work", new Recipe(new ResourceAmounts(Map.of(VV4A, 1L)),
                new ResourceAmounts(Map.of(STEEL, 1L))), Building.ENERGY_STORAGE, 3600);
        simulation.progressService().startBuilding(Building.ENERGY_STORAGE, 1);
        simulation.coordinator().advanceTo(GameTime.ZERO);
        colony.advanceWork(time);

        // Deliberately observe and settle the recipe after the real construction completion.
        colony.settleConstruction(time);
        assertEquals(1L, simulation.buildingService().getBuildings().counters().get(Building.ENERGY_STORAGE));
        assertEquals(Optional.of(new ColonyEconomy.PendingCompletion(Building.ENERGY_STORAGE, time)),
                colony.pendingCompletion());
        assertEquals(0, colony.operatingCount(Building.ENERGY_STORAGE));
        assertEquals(0, colony.recipeCapacity("storage-work"));
        assertEquals(OptionalLong.of(100), colony.storageCapacity(WATER));
        assertEquals(OptionalLong.of(0), colony.storageCapacity(ICE));
        assertEquals(OptionalLong.empty(), colony.storageCapacity(IRON));
        assertThrows(IllegalStateException.class, colony::save);

        colony.settleRecipeOutput(time);
        colony.settleSupply(time);
        colony.applyShortfall(time);
        assertEquals(OptionalLong.of(100), colony.storageCapacity(WATER));
        assertEquals(100, simulation.account().getBalance().amountOf(WATER));
        assertEquals(0, simulation.account().getBalance().amountOf(CHEMICAL_ELEMENTS));
        assertEquals(1, simulation.account().getBalance().amountOf(ENERGY));
        assertEquals(0, simulation.account().getBalance().amountOf(IRON));

        colony.activateWork(time);
        assertTrue(colony.pendingCompletion().isEmpty());
        assertEquals(1, colony.operatingCount(Building.ENERGY_STORAGE));
        assertEquals(3600, colony.recipeCapacity("storage-work"));
        assertEquals(OptionalLong.of(120), colony.storageCapacity(WATER));
        assertEquals(100, simulation.account().getBalance().amountOf(WATER));
        assertEquals(1, simulation.account().getBalance().amountOf(ENERGY));
        assertEquals(0, simulation.account().getBalance().amountOf(IRON));
        assertEquals(List.of(CONSTRUCTION_COMPLETED, RECIPE_COMPLETED, FACILITY_OPERATIONAL,
                        STORAGE_CAPACITY_CHANGED, RECIPE_STARTED, RECIPE_SHORTFALL),
                simulation.colonyEvents().stream().filter(event -> event.time().equals(time)).map(ColonyEvent::kind).toList());
        var completion = simulation.colonyEvents().stream().filter(event -> event.kind() == RECIPE_COMPLETED)
                .findFirst().orElseThrow();
        assertEquals(Map.of(WATER, new ColonyEvent.Output(15, 10, 5),
                CHEMICAL_ELEMENTS, new ColonyEvent.Output(1, 0, 1)), completion.output());
        assertEquals(GameTime.ZERO, colony.state().recipes().stream()
                .filter(recipe -> recipe.id().equals("storage-work")).findFirst().orElseThrow().progress());

        var next = time.add(time);
        colony.advanceWork(time);
        colony.settleEarnedWork(next);
        colony.settleSupply(next);
        assertEquals(1, simulation.account().getBalance().amountOf(IRON));
        assertEquals(0, simulation.account().getBalance().amountOf(ENERGY));
    }

    @Test
    void replacementCapacityAndLossSurviveASettledRestoreWithoutRepeating() {
        var definitions = Map.of(
                Building.CITY_CENTER, facility(1, Map.of(), Map.of(), Map.of(ICE, 100L, WATER, 50L)),
                Building.ENERGY_STORAGE, facility(1, Map.of(ENERGY, 3600L), Map.of(), Map.of(ICE, 100L, WATER, 20L)),
                Building.CIVILIAN_BUNKER, facility(1, Map.of(), Map.of(), Map.of(ICE, 100L, WATER, 20L)));
        var stock = Map.of(ICE, 180L, WATER, 65L, IRON, 500L);
        var prepared = Map.of(Building.CITY_CENTER, 1L, Building.ENERGY_STORAGE, 1L);
        var direct = create(stock, prepared, definitions);
        var subdivided = create(stock, prepared, definitions);
        direct.progressService().startBuilding(Building.CIVILIAN_BUNKER, 1);
        subdivided.progressService().startBuilding(Building.CIVILIAN_BUNKER, 1);

        var time = GameTime.of(Duration.ofSeconds(1));
        direct.coordinator().advanceTo(time);
        subdivided.coordinator().advanceTo(Duration.ofMillis(250));
        subdivided.coordinator().advanceTo(Duration.ofMillis(750));
        subdivided.coordinator().advanceTo(time);
        subdivided.coordinator().advanceTo(time);
        var events = direct.colonyEvents();
        assertEquals(List.of(CONSTRUCTION_COMPLETED, UPKEEP_SHORTFALL, SHUTDOWN, STORAGE_CAPACITY_CHANGED,
                STORAGE_LOST, FACILITY_OPERATIONAL, STORAGE_CAPACITY_CHANGED),
                events.stream().map(ColonyEvent::kind).toList());
        assertTrue(events.stream().allMatch(event -> event.time().equals(time)));
        assertEquals(Map.of(ICE, 200L, WATER, 70L), events.get(3).previousCapacity());
        assertEquals(Map.of(ICE, 100L, WATER, 50L), events.get(3).amounts());
        assertEquals(Map.of(ICE, 80L, WATER, 15L), events.get(4).amounts());
        assertEquals(Map.of(ICE, 200L, WATER, 70L), events.getLast().amounts());
        assertEquals(events, subdivided.colonyEvents());
        assertEquals(direct.planet().colony().state(), subdivided.planet().colony().state());
        assertEquals(direct.account().getBalance(), subdivided.account().getBalance());

        var phased = create(stock, prepared, definitions);
        phased.progressService().startBuilding(Building.CIVILIAN_BUNKER, 1);
        phased.coordinator().advanceTo(GameTime.ZERO);
        var colony = phased.planet().colony();
        colony.advanceWork(time);
        colony.settleEarnedWork(time);
        colony.settleSupply(time);
        colony.applyShortfall(time);
        assertTrue(colony.pendingCompletion().isPresent());
        assertEquals(OptionalLong.of(100), colony.storageCapacity(ICE));
        assertEquals(100, phased.account().getBalance().amountOf(ICE));
        assertEquals(events.subList(0, 5), phased.colonyEvents());
        colony.activateWork(time);
        assertEquals(events, phased.colonyEvents());
        assertEquals(direct.account().getBalance(), phased.account().getBalance());

        var restored = subdivided.restoreGameTime(definitions::get, RecipeStartStrategy.stableIdOrder());
        restored.coordinator().advanceTo(time);
        restored.coordinator().advanceTo(Duration.ofSeconds(2));
        assertTrue(restored.colonyEvents().isEmpty());
        assertEquals(subdivided.planet().colony().state(), restored.planet().colony().state());
        assertEquals(OptionalLong.of(200), restored.planet().colony().storageCapacity(ICE));
        assertEquals(Map.of(ICE, 100L, WATER, 50L, IRON, 500L), restored.account().getBalance().amounts());
    }

    @Test
    void shutdownOrdersByExactCompletionTimeBeforeBreakingTiesByType() {
        var strategy = UpkeepShutdownStrategy.newestFirst();
        var demand = new ResourceAmounts(Map.of(ENERGY, 1L));
        var shortage = new UpkeepShutdownStrategy.Shortfall(demand, Map.of(ENERGY, 0L));
        var later = GameTime.ONE.divide(GameTime.of(7));
        var base = FacilityGroup.prepared(1);
        var older = new UpkeepShutdownStrategy.Candidate(
                Building.SOLAR_POWER_PLANT, base, java.util.Optional.empty(), demand);
        var newer = new UpkeepShutdownStrategy.Candidate(
                Building.IRON_MINE, base.activate(later), java.util.Optional.empty(), demand);
        var sameTime = new UpkeepShutdownStrategy.Candidate(
                Building.OBSERVATORY, base, java.util.Optional.of(later), demand);

        assertEquals(Set.of(new UpkeepShutdownStrategy.Selection(Building.IRON_MINE, later)),
                strategy.select(shortage, List.of(older, newer)));
        assertEquals(Set.of(new UpkeepShutdownStrategy.Selection(Building.OBSERVATORY, later)),
                strategy.select(shortage, List.of(sameTime, older, newer)));
    }

    @Test
    void pooledCapacityDropsByOneWhenNewestOfSameTypeShutsDown() {
        var simulation = create(Map.of(ENERGY, 2L), Map.of(Building.IRON_MINE, 1L),
                Map.of(Building.IRON_MINE, facility(1, Map.of(ENERGY, 3600L), Map.of(IRON, 3600L))));
        simulation.progressService().startBuilding(Building.IRON_MINE, 1);
        simulation.coordinator().advanceTo(Duration.ofMillis(1500));
        var group = simulation.planet().colony().state().facilities().get(Building.IRON_MINE);
        assertEquals(2, group.operatingCount());
        assertEquals(GameTime.of(Duration.ofSeconds(1)), group.completionAt(1));

        simulation.coordinator().advanceTo(Duration.ofSeconds(2));
        var after = simulation.planet().colony().state().facilities().get(Building.IRON_MINE);
        assertEquals(1, after.operatingCount());
        assertEquals(1, after.shutDown());
        assertEquals(GameTime.ZERO, after.completionAt(0));
        assertEquals(3, simulation.account().getBalance().amountOf(IRON));
        assertEquals(2, group.operatingCount());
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
    void migratedMineKeepsEarnedIronAndShutsDownOnUnpaidUpkeep() {
        var simulation = InMemoryPlanetSimulation.createGameTime(
                new StaticBuildingDataProvider(), Map.of(Building.IRON_MINE, 1L),
                new PlanetResourceSetMsg(Map.of(ENERGY, 1L)), Map.of(), RecipeStartStrategy.stableIdOrder());

        simulation.coordinator().advanceTo(Duration.ofSeconds(3));
        simulation.coordinator().advanceTo(Duration.ofSeconds(3));

        assertEquals(2, simulation.account().getBalance().amountOf(IRON));
        assertEquals(0, simulation.account().getBalance().amountOf(ENERGY));
        assertEquals(0, simulation.planet().colony().operatingCount(Building.IRON_MINE));
        var events = simulation.colonyEvents();
        assertEquals(List.of(PRODUCTION, UPKEEP_PAID, PRODUCTION, UPKEEP_SHORTFALL, SHUTDOWN),
                events.stream().map(ColonyEvent::kind).toList());
        assertEquals(List.of(1L, 1L, 2L, 2L, 2L).stream()
                .map(second -> GameTime.of(Duration.ofSeconds(second))).toList(),
                events.stream().map(ColonyEvent::time).toList());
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
        var simulation = create(Map.of(ICE, 1L, WATER, 1L), Map.of(Building.CITY_CENTER, 1L, Building.ENERGY_STORAGE, 1L),
                Map.of(Building.CITY_CENTER, facility(1, Map.of(), Map.of(), Map.of(WATER, 2L)),
                        Building.ENERGY_STORAGE, facility(1, Map.of(ENERGY, 1200L), Map.of(), Map.of(WATER, 1L))));
        var colony = simulation.planet().colony();
        var coordinator = simulation.coordinator();
        colony.registerRecipe("water", new Recipe(new ResourceAmounts(Map.of(ICE, 1L)),
                new ResourceAmounts(Map.of(WATER, 2L))), null, 900);
        var first = GameTime.of(Duration.ofSeconds(2));
        var second = GameTime.of(Duration.ofSeconds(3));
        coordinator.schedulePlayerAction(second, () -> colony.setRecipeRate("water", 1800));

        coordinator.advanceTo(first);
        assertEquals(GameTime.ONE.divide(GameTime.of(2)), colony.state().recipes().getFirst().progress());
        assertEquals(OptionalLong.of(3), colony.storageCapacity(WATER));
        coordinator.advanceTo(second);
        assertEquals(OptionalLong.of(2), colony.storageCapacity(WATER));
        assertEquals(1, simulation.account().getBalance().amountOf(WATER));
        coordinator.advanceTo(Duration.ofMillis(3500));

        assertEquals(0, simulation.account().getBalance().amountOf(ICE));
        assertEquals(2, simulation.account().getBalance().amountOf(WATER));
        assertEquals(List.of(RECIPE_STARTED, UPKEEP_SHORTFALL, SHUTDOWN, STORAGE_CAPACITY_CHANGED,
                        RECIPE_COMPLETED, RECIPE_SHORTFALL),
                simulation.colonyEvents().stream().map(ColonyEvent::kind).toList());
        var completion = simulation.colonyEvents().get(4);
        assertEquals(GameTime.of(Duration.ofMillis(3500)), completion.time());
        assertEquals(Map.of(WATER, 1L), completion.amounts());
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
        assertEquals(List.of("b-iron", "a-water", "b-iron", "b-iron"),
                simulation.colonyEvents().stream().map(ColonyEvent::subject).toList());
    }

    @Test
    void recipeShortfallRecordsAllIngredientsAtThePrioritizedFailedAttempt() {
        var simulation = InMemoryPlanetSimulation.createGameTime(new StaticBuildingDataProvider(), Map.of(),
                new PlanetResourceSetMsg(Map.of(ICE, 1L, ENERGY, 2L)), Map.of(), RecipeStartStrategy.stableIdOrder());
        var colony = simulation.planet().colony();
        var output = new ResourceAmounts(Map.of(WATER, 1L));
        colony.registerRecipe("first", new Recipe(new ResourceAmounts(Map.of(ICE, 1L)), output), null, 3600);
        colony.registerRecipe("second", new Recipe(new ResourceAmounts(Map.of(ICE, 1L, ENERGY, 2L)), output), null, 3600);
        colony.registerRecipe("third", new Recipe(new ResourceAmounts(Map.of(ENERGY, 2L)), output), null, 3600);

        simulation.coordinator().advanceTo(GameTime.ZERO);

        var events = simulation.colonyEvents();
        assertEquals(List.of(RECIPE_STARTED, RECIPE_SHORTFALL, RECIPE_STARTED),
                events.stream().map(ColonyEvent::kind).toList());
        assertEquals(new ColonyEvent(GameTime.ZERO, RECIPE_SHORTFALL, "second",
                Map.of(ICE, 1L, ENERGY, 2L), Map.of(ICE, 0L, ENERGY, 2L)), events.get(1));
        assertEquals(0, simulation.account().getBalance().amountOf(ENERGY));
    }

    @Test
    void unfundedRecipeReportsItsFirstShortageWhenCapacityActivates() {
        var simulation = create(Map.of(), Map.of(), Map.of(Building.STEEL_MILL, facility(2, Map.of(), Map.of())));
        var colony = simulation.planet().colony();
        colony.registerRecipe("water", new Recipe(new ResourceAmounts(Map.of(ICE, 1L)),
                new ResourceAmounts(Map.of(WATER, 1L))), Building.STEEL_MILL, 3600);
        simulation.progressService().startBuilding(Building.STEEL_MILL, 1);

        simulation.coordinator().advanceTo(Duration.ofSeconds(1));
        assertTrue(simulation.colonyEvents().isEmpty());

        var completion = GameTime.of(Duration.ofSeconds(2));
        simulation.coordinator().advanceTo(completion);
        var events = simulation.colonyEvents();
        assertEquals(List.of(CONSTRUCTION_COMPLETED, FACILITY_OPERATIONAL, RECIPE_SHORTFALL),
                events.stream().map(ColonyEvent::kind).toList());
        assertEquals(new ColonyEvent(completion, RECIPE_SHORTFALL, "water",
                Map.of(ICE, 1L), Map.of(ICE, 0L)), events.getLast());
    }

    @Test
    void restoredRecipeDoesNotRepeatAShortageAndCanStartANewEpisode() {
        var buildings = Map.of(Building.CITY_CENTER, facility(1, Map.of(), Map.of(), Map.of(WATER, 1L)));
        var strategy = RecipeStartStrategy.stableIdOrder();
        var original = InMemoryPlanetSimulation.createGameTime(buildings::get, Map.of(Building.CITY_CENTER, 1L),
                new PlanetResourceSetMsg(Map.of(ICE, 1L)), Map.of(), strategy);
        var inputs = new ResourceAmounts(Map.of(ICE, 1L, ENERGY, 2L));
        original.planet().colony().registerRecipe("water",
                new Recipe(inputs, new ResourceAmounts(Map.of(WATER, 1L))), null, 3600);
        var one = GameTime.of(Duration.ofSeconds(1));
        var two = GameTime.of(Duration.ofSeconds(2));
        var three = GameTime.of(Duration.ofSeconds(3));
        var four = GameTime.of(Duration.ofSeconds(4));
        original.coordinator().advanceTo(one);
        assertEquals(List.of(new ColonyEvent(GameTime.ZERO, RECIPE_SHORTFALL, "water",
                inputs.amounts(), Map.of(ICE, 1L, ENERGY, 0L))), original.colonyEvents());

        var restored = original.restoreGameTime(buildings::get, strategy);
        assertEquals(one, restored.coordinator().now());
        restored.coordinator().advanceTo(one);
        assertTrue(restored.colonyEvents().isEmpty());
        restored.coordinator().scheduleSystemInput(two, () -> creditEnergy(restored, 1));
        restored.coordinator().advanceTo(two);
        assertTrue(restored.colonyEvents().isEmpty());
        assertEquals(1, restored.account().getBalance().amountOf(ICE));
        assertEquals(1, restored.account().getBalance().amountOf(ENERGY));

        restored.coordinator().scheduleSystemInput(three, () -> creditEnergy(restored, 1));
        restored.coordinator().advanceTo(four);
        restored.coordinator().advanceTo(four);
        assertEquals(List.of(new ColonyEvent(three, RECIPE_STARTED, "water", inputs.amounts(), Map.of()),
                new ColonyEvent(four, RECIPE_COMPLETED, "water", Map.of(WATER, 1L), Map.of(), Map.of(),
                        Map.of(WATER, new ColonyEvent.Output(1, 1, 0))),
                new ColonyEvent(four, RECIPE_SHORTFALL, "water", inputs.amounts(), Map.of(ICE, 0L, ENERGY, 0L))),
                restored.colonyEvents());
    }

    private static void creditEnergy(InMemoryPlanetSimulation simulation, long amount) {
        simulation.account().executeTransaction(new TransactionMsg("Test stock credit", TransactionMsg.TransactionType.INCOME,
                new ResourceSetMsg(new PlanetResourceSetMsg(Map.of(ENERGY, amount)), 0)));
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
        return facility(seconds, upkeep, output, Map.of());
    }

    private static BuildingMsg facility(long seconds, Map<ResourceType, Long> upkeep, Map<ResourceType, Long> output,
                                        Map<ResourceType, Long> storage) {
        return new BuildingMsg("fixture", seconds, ResourceSetMsg.createDefault(),
                new ResourceSetMsg(new PlanetResourceSetMsg(output), 0), new ResourceAmounts(upkeep),
                new ResourceAmounts(storage));
    }

    private static InMemoryPlanetSimulation create(Map<ResourceType, Long> stock, Map<Building, Long> completed,
                                                    Map<Building, BuildingMsg> facilities) {
        return InMemoryPlanetSimulation.create(TickCoordinator.DEFAULT_TICK_DURATION, facilities::get,
                completed, new PlanetResourceSetMsg(stock), ResourceSetMsg.createDefault());
    }
}
