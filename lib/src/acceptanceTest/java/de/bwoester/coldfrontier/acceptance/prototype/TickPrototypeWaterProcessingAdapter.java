package de.bwoester.coldfrontier.acceptance.prototype;

import de.bwoester.coldfrontier.planet.RecipeStartStrategy;
import de.bwoester.coldfrontier.resources.ResourceType;
import de.bwoester.coldfrontier.time.GameTime;
import de.bwoester.coldfrontier.acceptance.WaterProcessingTestEngine;
import de.bwoester.coldfrontier.accounting.PlanetResourceSetMsg;
import de.bwoester.coldfrontier.accounting.ResourceSetMsg;
import de.bwoester.coldfrontier.buildings.Building;
import de.bwoester.coldfrontier.buildings.BuildingMsg;
import de.bwoester.coldfrontier.production.recipe.Recipe;
import de.bwoester.coldfrontier.resources.ResourceAmounts;
import de.bwoester.coldfrontier.prototype.testing.InMemoryPlanetSimulation;

import java.time.Duration;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import static de.bwoester.coldfrontier.resources.ResourceType.ENERGY;
import static de.bwoester.coldfrontier.resources.ResourceType.ICE;
import static de.bwoester.coldfrontier.resources.ResourceType.WATER;

public final class TickPrototypeWaterProcessingAdapter implements WaterProcessingTestEngine {
    private InMemoryPlanetSimulation simulation;
    private GameTimeAudit audit;

    @Override
    public void initialize(WaterFixture fixture) {
        var recipe = new Recipe(
                new ResourceAmounts(Map.of(ICE, fixture.icePerUnit(), ENERGY, fixture.energyPerUnit())),
                new ResourceAmounts(Map.of(WATER, 1L)));
        var stock = new ResourceAmounts(Map.of(ICE, fixture.ice(), ENERGY, fixture.energy(), WATER, fixture.water()));
        var buildings = new EnumMap<Building, BuildingMsg>(Building.class);
        buildings.put(Building.CITY_CENTER, new BuildingMsg(Building.CITY_CENTER.name(), 0,
                ResourceSetMsg.createDefault(), ResourceSetMsg.createDefault(), ResourceAmounts.EMPTY,
                new ResourceAmounts(Map.of(WATER, fixture.waterStorage(), ENERGY, Math.max(1L, fixture.energy())))));
        fixture.powerPlant().ifPresent(plant -> buildings.put(Building.SOLAR_POWER_PLANT,
                new BuildingMsg(Building.SOLAR_POWER_PLANT.name(), 0, ResourceSetMsg.createDefault(),
                        energyOnly(plant.energyPerHour()), ResourceAmounts.EMPTY)));
        Map<ResourceType, GameTime> productionCarry = fixture.powerPlant()
                .map(plant -> Map.of(ENERGY, GameTime.of(plant.retainedEnergy()))).orElseGet(Map::of);
        var completedBuildings = new EnumMap<Building, Long>(Building.class);
        buildings.keySet().forEach(type -> completedBuildings.put(type, 1L));
        simulation = InMemoryPlanetSimulation.createGameTime(buildings::get, completedBuildings,
                PlanetResourceSetMsg.fromResourceAmounts(stock), productionCarry, RecipeStartStrategy.stableIdOrder());
        var colony = simulation.planet().colony();
        colony.registerRecipe("water", recipe, null, fixture.waterPerHour());
        audit = new GameTimeAudit(simulation);
        audit.advanceTo(Duration.ZERO);
    }

    @Override
    public void advanceTo(Duration gameTime) {
        audit.advanceTo(gameTime);
    }

    private static ResourceSetMsg energyOnly(long energy) {
        return new ResourceSetMsg(new PlanetResourceSetMsg(Map.of(ENERGY, energy)), 0);
    }

    @Override
    public WaterState readState() {
        var work = simulation.planet().colony().state().recipes().getFirst().progress();
        var stock = simulation.account().getBalance();
        return new WaterState(stock.amountOf(ICE), stock.amountOf(ENERGY), stock.amountOf(WATER),
                work == null ? java.util.OptionalDouble.empty() : java.util.OptionalDouble.of(work.fraction()));
    }
    @Override
    public List<Audit> audit() {
        return audit.audit();
    }

    @Override
    public List<Audit> latestAudit() {
        return audit.latestAudit();
    }
}
