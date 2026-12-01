package de.bwoester.coldfrontier.acceptance.prototype;

import de.bwoester.coldfrontier.acceptance.ColonyPhaseTestEngine;
import de.bwoester.coldfrontier.accounting.PlanetResourceSetMsg;
import de.bwoester.coldfrontier.accounting.ResourceSetMsg;
import de.bwoester.coldfrontier.buildings.Building;
import de.bwoester.coldfrontier.buildings.BuildingMsg;
import de.bwoester.coldfrontier.planet.RecipeStartStrategy;
import de.bwoester.coldfrontier.production.recipe.Recipe;
import de.bwoester.coldfrontier.prototype.testing.InMemoryPlanetSimulation;
import de.bwoester.coldfrontier.resources.ResourceAmounts;
import de.bwoester.coldfrontier.resources.ResourceType;
import de.bwoester.coldfrontier.time.GameTime;

import java.time.Duration;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public final class GameTimeColonyAdapter implements ColonyPhaseTestEngine {
    private InMemoryPlanetSimulation simulation;
    private GameTimeAudit audit;

    @Override
    public void initialize(Map<String, Long> stock, List<Facility> facilities) {
        var data = new EnumMap<Building, BuildingMsg>(Building.class);
        var completed = new EnumMap<Building, Long>(Building.class);
        facilities.forEach(facility -> {
            Building building = Building.valueOf(facility.type());
            data.put(building, new BuildingMsg(facility.type(), facility.buildSeconds(),
                    ResourceSetMsg.createDefault(), new ResourceSetMsg(planetary(facility.production()), 0),
                    new ResourceAmounts(resourceAmounts(facility.upkeep())), new ResourceAmounts(resourceAmounts(facility.storage()))));
            if (facility.completed()) {
                completed.merge(building, 1L, Math::addExact);
            }
        });
        simulation = InMemoryPlanetSimulation.createGameTime(
                data::get, completed, planetary(stock), Map.of(), RecipeStartStrategy.stableIdOrder());
        audit = new GameTimeAudit(simulation);
        facilities.stream().filter(facility -> !facility.completed()).map(facility -> Building.valueOf(facility.type()))
                .forEach(simulation.buildingService()::addToConstructionQueue);
    }

    @Override
    public void registerRecipe(String id, long rate, Map<String, Long> inputs, Map<String, Long> outputs) {
        var recipe = new Recipe(new ResourceAmounts(resourceAmounts(inputs)), new ResourceAmounts(resourceAmounts(outputs)));
        simulation.planet().colony().registerRecipe(id, recipe, null, rate);
    }

    @Override
    public void scheduleDrinkingWater(Duration time, long amount) {
        simulation.coordinator().scheduleSystemInput(GameTime.of(time),
                () -> simulation.planet().colony().requestDrinkingWater(amount));
    }

    @Override
    public void advanceTo(Duration time) {
        audit.advanceTo(time);
    }

    @Override
    public long stock(String resource) {
        return simulation.account().getBalance().amountOf(ResourceType.valueOf(resource));
    }

    @Override
    public long storageCapacity(String resource) {
        return simulation.planet().colony().storageCapacity(ResourceType.valueOf(resource)).orElseThrow();
    }

    @Override
    public long facilityCount(String type, String status) {
        var building = Building.valueOf(type);
        var colony = simulation.planet().colony();
        var group = colony.state().facilities().get(building);
        return switch (status) {
            case "completed" -> simulation.buildingService().getBuildings().counters().getOrDefault(building, 0L);
            case "operating" -> colony.operatingCount(building);
            case "shut-down" -> group == null ? 0 : group.shutDown();
            default -> throw new IllegalArgumentException("Unknown facility status: " + status);
        };
    }

    @Override
    public String upkeepCarry(String resource) {
        return fraction(simulation.planet().colony().state().upkeepCarry()
                .getOrDefault(ResourceType.valueOf(resource), GameTime.ZERO));
    }

    @Override
    public String recipeProgress(String id) {
        var recipe = simulation.planet().colony().state().recipes().stream()
                .filter(work -> work.id().equals(id)).findFirst().orElseThrow();
        return recipe.progress() == null ? "unfunded" : fraction(recipe.progress());
    }

    private static String fraction(GameTime value) {
        return value.numerator() + "/" + value.denominator();
    }

    private static PlanetResourceSetMsg planetary(Map<String, Long> amounts) {
        return new PlanetResourceSetMsg(resourceAmounts(amounts));
    }

    private static Map<ResourceType, Long> resourceAmounts(Map<String, Long> amounts) {
        var result = new EnumMap<ResourceType, Long>(ResourceType.class);
        amounts.forEach((name, amount) -> result.put(ResourceType.valueOf(name), amount));
        return result;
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
