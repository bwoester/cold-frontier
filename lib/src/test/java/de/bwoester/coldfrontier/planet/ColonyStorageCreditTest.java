package de.bwoester.coldfrontier.planet;

import de.bwoester.coldfrontier.accounting.PlanetResourceSetMsg;
import de.bwoester.coldfrontier.accounting.ResourceSetMsg;
import de.bwoester.coldfrontier.accounting.TransactionMsg;
import de.bwoester.coldfrontier.buildings.Building;
import de.bwoester.coldfrontier.buildings.BuildingDataProvider;
import de.bwoester.coldfrontier.buildings.BuildingMsg;
import de.bwoester.coldfrontier.buildings.StaticBuildingDataProvider;
import de.bwoester.coldfrontier.data.EventFactory;
import de.bwoester.coldfrontier.data.memory.InMemoryValueRepository;
import de.bwoester.coldfrontier.planet.ColonyEvent.Output;
import de.bwoester.coldfrontier.production.recipe.Recipe;
import de.bwoester.coldfrontier.prototype.testing.InMemoryPlanetSimulation;
import de.bwoester.coldfrontier.resources.ResourceAmounts;
import de.bwoester.coldfrontier.resources.ResourceType;
import de.bwoester.coldfrontier.time.GameTime;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.Duration;
import java.util.List;
import java.util.Map;

import static de.bwoester.coldfrontier.planet.ColonyEvent.Kind.*;
import static de.bwoester.coldfrontier.resources.ResourceType.*;
import static org.junit.jupiter.api.Assertions.*;

class ColonyStorageCreditTest {
    @ParameterizedTest
    @CsvSource({"0,100,15", "90,100,10", "100,100,0", "0,0,0"})
    void settlesOnlyOutputThatFitsAndPaysFullUpkeep(long openingIce, long capacity, long accepted) {
        var definitions = Map.of(Building.IRON_MINE, facility(1, Map.of(ICE, 15L), Map.of(ENERGY, 6L), Map.of()),
                Building.CITY_CENTER, facility(1, Map.of(), Map.of(), Map.of(ICE, capacity)));
        var simulation = create(definitions::get, Map.of(Building.IRON_MINE, 1L, Building.CITY_CENTER, 1L),
                Map.of(ICE, openingIce, ENERGY, 6L));
        var colony = simulation.planet().colony();
        var planetData = values(simulation).get(PlanetMsg.class, "planet");
        var deposits = MiningResourcesMsg.createOne().multiply(100);
        var planet = new PlanetMsg("test-planet", deposits, deposits, new PlanetProfileMsg(), "player");
        planetData.set(planet);

        colony.advanceWork(GameTime.HOUR);
        colony.settleEarnedWork(GameTime.HOUR);
        colony.settleSupply(GameTime.HOUR);

        assertEquals(openingIce + accepted, simulation.account().getBalance().amountOf(ICE));
        assertEquals(0, simulation.account().getBalance().amountOf(ENERGY));
        assertEquals(planet, planetData.get()); // Deposit depletion is deferred.
        var events = simulation.colonyEvents();
        assertEquals(List.of(PRODUCTION, UPKEEP_PAID), events.stream().map(ColonyEvent::kind).toList());
        assertEquals(GameTime.HOUR, events.getFirst().time());
        assertEquals(planet.id(), events.getFirst().subject());
        assertEquals(Map.of(ICE, new Output(15, accepted, 15 - accepted)), events.getFirst().output());
        assertEquals(Map.of(ENERGY, 6L), events.getLast().amounts());
        var transactions = simulation.data().getData().stream().map(entry -> entry.event().payload())
                .filter(TransactionMsg.class::isInstance).map(TransactionMsg.class::cast).toList();
        assertEquals(accepted == 0 ? 1 : 2, transactions.size());
        if (accepted > 0) {
            assertEquals(TransactionMsg.TransactionType.INCOME, transactions.getFirst().type());
            assertEquals(Map.of(ICE, accepted), transactions.getFirst().amount().planetResources().amounts());
        }
        assertEquals(TransactionMsg.TransactionType.EXPENSE, transactions.getLast().type());
        assertEquals(Map.of(ENERGY, 6L), transactions.getLast().amount().planetResources().amounts());
    }

    @Test
    void unlimitedIronAndPlayerCreditsDoNotNeedAStorageFacility() {
        var production = new ResourceSetMsg(new PlanetResourceSetMsg(Map.of(IRON, 3600L)), 3600);
        var mine = new BuildingMsg(Building.IRON_MINE.name(), 1, ResourceSetMsg.createDefault(),
                production, ResourceAmounts.EMPTY);
        var simulation = create(building -> mine, Map.of(Building.IRON_MINE, 1L), Map.of(IRON, 1000L));
        simulation.coordinator().advanceTo(Duration.ofSeconds(1));

        assertEquals(Map.of(IRON, 1001L), simulation.account().getBalance().amounts());
        assertEquals(1, simulation.userAccount().getBalance());
        assertEquals(Map.of(IRON, new Output(1, 1, 0), CREDITS, new Output(1, 1, 0)),
                simulation.colonyEvents().getFirst().output());
    }

    @Test
    void extractionHasPriorityOverSimultaneousRecipeOutput() {
        var definitions = Map.of(Building.IRON_MINE, facility(1, Map.of(ICE, 8L), Map.of(), Map.of()),
                Building.CITY_CENTER, facility(1, Map.of(), Map.of(), Map.of(ICE, 100L)));
        var simulation = create(definitions::get, Map.of(Building.IRON_MINE, 1L, Building.CITY_CENTER, 1L),
                Map.of(ICE, 90L, STEEL, 1L));
        var colony = simulation.planet().colony();
        colony.registerRecipe("ice", new Recipe(new ResourceAmounts(Map.of(STEEL, 1L)),
                new ResourceAmounts(Map.of(ICE, 7L))), null, 1);
        simulation.coordinator().advanceTo(GameTime.ZERO);
        colony.advanceWork(GameTime.HOUR);
        colony.settleEarnedWork(GameTime.HOUR);

        assertEquals(100, simulation.account().getBalance().amountOf(ICE));
        assertEquals(0, simulation.account().getBalance().amountOf(STEEL));
        var events = simulation.colonyEvents();
        assertEquals(List.of(RECIPE_STARTED, PRODUCTION, RECIPE_COMPLETED),
                events.stream().map(ColonyEvent::kind).toList());
        assertEquals(GameTime.HOUR, events.get(1).time());
        assertEquals(GameTime.HOUR, events.get(2).time());
        assertEquals("ice", events.get(2).subject());
        assertEquals(Map.of(ICE, new Output(8, 8, 0)), events.get(1).output());
        assertEquals(Map.of(ICE, new Output(7, 2, 5)), events.get(2).output());
    }

    @Test
    void extractionCannotUsePendingStorageEvenAfterConstructionCompletes() {
        var definitions = Map.of(Building.IRON_MINE, facility(1, Map.of(ICE, 15L), Map.of(), Map.of()),
                Building.CITY_CENTER, facility(1, Map.of(), Map.of(), Map.of(ICE, 100L)),
                Building.ENERGY_STORAGE, facility(3600, Map.of(), Map.of(), Map.of(ICE, 20L)));
        var simulation = create(definitions::get, Map.of(Building.IRON_MINE, 1L, Building.CITY_CENTER, 1L),
                Map.of(ICE, 90L));
        var colony = simulation.planet().colony();
        simulation.progressService().startBuilding(Building.ENERGY_STORAGE, 1);
        colony.advanceWork(GameTime.HOUR);

        // Deliberately observe pending construction before settling the earned batch.
        colony.settleConstruction(GameTime.HOUR);
        assertTrue(colony.pendingCompletion().isPresent());
        assertEquals(100, colony.storageCapacity(ICE).orElseThrow());
        colony.settleEarnedWork(GameTime.HOUR);
        colony.settleSupply(GameTime.HOUR);
        colony.applyShortfall(GameTime.HOUR);
        colony.activateWork(GameTime.HOUR);

        assertEquals(120, colony.storageCapacity(ICE).orElseThrow());
        assertEquals(100, simulation.account().getBalance().amountOf(ICE));
        assertEquals(List.of(CONSTRUCTION_COMPLETED, PRODUCTION, FACILITY_OPERATIONAL, STORAGE_CAPACITY_CHANGED),
                simulation.colonyEvents().stream().map(ColonyEvent::kind).toList());
        assertEquals(Map.of(ICE, new Output(15, 10, 5)), simulation.colonyEvents().get(1).output());
    }

    @Test
    void overflowKeepsFractionalWorkAndNeverReplaysOnRestore() {
        var definitions = Map.of(Building.IRON_MINE, facility(1, Map.of(ICE, 10L), Map.of(), Map.of()),
                Building.CITY_CENTER, facility(1, Map.of(), Map.of(), Map.of(ICE, 1L)));
        var direct = fractionalScenario(definitions::get);
        direct.coordinator().advanceTo(Duration.ofMinutes(12));

        var subdivided = fractionalScenario(definitions::get);
        for (long minute : new long[]{1, 6, 6, 9}) {
            subdivided.coordinator().advanceTo(Duration.ofMinutes(minute));
        }
        assertEquals(GameTime.ONE.divide(GameTime.of(2)), subdivided.planet().colony().state().productionCarry().get(ICE));
        assertEquals(0, subdivided.account().getBalance().amountOf(ICE));
        var restored = subdivided.restoreGameTime(definitions::get, RecipeStartStrategy.stableIdOrder());
        restored.coordinator().advanceTo(Duration.ofMinutes(9));
        assertTrue(restored.colonyEvents().isEmpty());

        for (long minute : new long[]{10, 12, 12}) {
            subdivided.coordinator().advanceTo(Duration.ofMinutes(minute));
            restored.coordinator().advanceTo(Duration.ofMinutes(minute));
        }
        assertEquals(direct.planet().colony().state(), subdivided.planet().colony().state());
        assertEquals(direct.planet().colony().state(), restored.planet().colony().state());
        assertEquals(direct.account().getBalance(), subdivided.account().getBalance());
        assertEquals(direct.account().getBalance(), restored.account().getBalance());
        assertEquals(1, restored.account().getBalance().amountOf(ICE));
        var events = direct.colonyEvents();
        assertEquals(events, subdivided.colonyEvents());
        assertEquals(events.subList(1, 2), restored.colonyEvents());
        assertEquals(List.of(GameTime.of(Duration.ofMinutes(6)), GameTime.of(Duration.ofMinutes(12))),
                events.stream().map(ColonyEvent::time).toList());
        assertEquals(List.of(Map.of(ICE, new Output(1, 0, 1)), Map.of(ICE, new Output(1, 1, 0))),
                events.stream().map(ColonyEvent::output).toList());
    }

    @Test
    void playerWithdrawalAtAnEarnedBoundaryFreesSpaceFirst() {
        var definitions = Map.of(Building.IRON_MINE, facility(1, Map.of(ICE, 3600L), Map.of(), Map.of()),
                Building.CITY_CENTER, facility(1, Map.of(), Map.of(), Map.of(ICE, 1L)));
        var simulation = create(definitions::get, Map.of(Building.IRON_MINE, 1L, Building.CITY_CENTER, 1L),
                Map.of(ICE, 1L));
        var boundary = GameTime.of(Duration.ofSeconds(1));
        simulation.coordinator().schedulePlayerAction(boundary, () -> withdrawIce(simulation));
        simulation.coordinator().advanceTo(boundary);

        assertEquals(1, simulation.account().getBalance().amountOf(ICE));
        assertEquals(Map.of(ICE, new Output(1, 1, 0)), simulation.colonyEvents().getFirst().output());
    }

    @ParameterizedTest
    @CsvSource({"0,1", "1,0"})
    void simultaneousEnergyProductionCanFundUpkeepOnlyIfItFits(long openingEnergy, long accepted) {
        var catalog = new StaticBuildingDataProvider();
        BuildingDataProvider definitions = building -> building == Building.IRON_MINE ? catalog.getData(building)
                : facility(1, Map.of(ENERGY, 3600L), Map.of(), Map.of(ENERGY, 1L));
        var simulation = create(definitions, Map.of(Building.IRON_MINE, 1L, Building.SOLAR_POWER_PLANT, 1L),
                Map.of(ENERGY, openingEnergy));
        simulation.coordinator().advanceTo(Duration.ofSeconds(1));
        simulation.coordinator().advanceTo(Duration.ofSeconds(1));

        assertEquals(0, simulation.account().getBalance().amountOf(ENERGY));
        assertEquals(1, simulation.account().getBalance().amountOf(IRON));
        assertEquals(1, simulation.planet().colony().operatingCount(Building.IRON_MINE));
        var events = simulation.colonyEvents();
        assertEquals(List.of(PRODUCTION, UPKEEP_PAID), events.stream().map(ColonyEvent::kind).toList());
        assertEquals(Map.of(ENERGY, new Output(1, accepted, 1 - accepted), IRON, new Output(1, 1, 0)),
                events.getFirst().output());
        assertEquals(Map.of(ENERGY, 1L), events.getLast().amounts());
    }

    @Test
    void restoresLegacyEnergyCarryAsUpkeepWithoutChargingItTwice() {
        var definitions = new StaticBuildingDataProvider();
        var simulation = create(definitions, Map.of(Building.IRON_MINE, 1L), Map.of(ENERGY, 2L));
        var checkpoint = Duration.ofMillis(500);
        simulation.coordinator().advanceTo(checkpoint);
        var current = simulation.planet().colony().state();
        var half = GameTime.ONE.divide(GameTime.of(2));
        var legacy = new ColonyState(Map.of(IRON, half, ENERGY, GameTime.ZERO.subtract(half)), Map.of(),
                current.facilities(), current.recipes(), current.recipeRates());
        var savedState = values(simulation).get(ColonyState.class, "colony-state");
        savedState.set(legacy);

        var restored = simulation.restoreGameTime(definitions, RecipeStartStrategy.stableIdOrder());
        assertEquals(current, restored.planet().colony().state());
        restored.coordinator().advanceTo(checkpoint);
        assertTrue(restored.colonyEvents().isEmpty());
        restored.coordinator().advanceTo(Duration.ofMillis(750));
        var restoredAgain = restored.restoreGameTime(definitions, RecipeStartStrategy.stableIdOrder());
        restoredAgain.coordinator().advanceTo(Duration.ofSeconds(1));
        restoredAgain.coordinator().advanceTo(Duration.ofSeconds(1));

        assertEquals(Map.of(IRON, 1L, ENERGY, 1L), restoredAgain.account().getBalance().amounts());
        assertEquals(List.of(PRODUCTION, UPKEEP_PAID), restoredAgain.colonyEvents().stream().map(ColonyEvent::kind).toList());
        assertEquals(GameTime.of(Duration.ofSeconds(1)), restoredAgain.colonyEvents().getLast().time());
        assertEquals(Map.of(), restoredAgain.planet().colony().state().upkeepCarry());

        savedState.set(new ColonyState(legacy.productionCarry(), Map.of(ENERGY, half),
                legacy.facilities(), legacy.recipes(), legacy.recipeRates()));
        assertThrows(IllegalArgumentException.class,
                () -> simulation.restoreGameTime(definitions, RecipeStartStrategy.stableIdOrder()));
    }

    @Test
    void rejectsNegativeProductionBeforePoolingCanHideIt() {
        var definitions = Map.of(Building.IRON_MINE, facility(1, Map.of(ENERGY, -3600L), Map.of(), Map.of()),
                Building.SOLAR_POWER_PLANT, facility(1, Map.of(ENERGY, 3600L), Map.of(), Map.of()));
        var simulation = create(definitions::get, Map.of(Building.IRON_MINE, 1L, Building.SOLAR_POWER_PLANT, 1L), Map.of());

        var failure = assertThrows(IllegalArgumentException.class,
                () -> simulation.coordinator().advanceTo(Duration.ofSeconds(1)));
        assertTrue(failure.getMessage().contains("IRON_MINE"));
        assertTrue(simulation.colonyEvents().isEmpty());
    }

    private static InMemoryPlanetSimulation fractionalScenario(BuildingDataProvider definitions) {
        var simulation = create(definitions, Map.of(Building.IRON_MINE, 1L, Building.CITY_CENTER, 1L), Map.of(ICE, 1L));
        simulation.coordinator().schedulePlayerAction(GameTime.of(Duration.ofMinutes(9)), () -> withdrawIce(simulation));
        return simulation;
    }

    private static void withdrawIce(InMemoryPlanetSimulation simulation) {
        var debit = new TransactionMsg("Use stored ice", TransactionMsg.TransactionType.EXPENSE,
                new ResourceSetMsg(new PlanetResourceSetMsg(Map.of(ICE, 1L)), 0));
        assertTrue(simulation.account().validateTransaction(debit));
        simulation.account().executeTransaction(debit);
    }

    private static InMemoryValueRepository values(InMemoryPlanetSimulation simulation) {
        return new InMemoryValueRepository(simulation.data().getData(), new EventFactory(() -> 0L));
    }

    private static BuildingMsg facility(long seconds, Map<ResourceType, Long> output, Map<ResourceType, Long> upkeep,
                                        Map<ResourceType, Long> storage) {
        return new BuildingMsg("fixture", seconds, ResourceSetMsg.createDefault(),
                new ResourceSetMsg(new PlanetResourceSetMsg(output), 0), new ResourceAmounts(upkeep),
                new ResourceAmounts(storage));
    }

    private static InMemoryPlanetSimulation create(BuildingDataProvider definitions, Map<Building, Long> facilities,
                                                    Map<ResourceType, Long> stock) {
        return InMemoryPlanetSimulation.createGameTime(definitions, facilities, new PlanetResourceSetMsg(stock),
                Map.of(), RecipeStartStrategy.stableIdOrder());
    }
}
