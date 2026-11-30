package de.bwoester.coldfrontier.acceptance.prototype;

import de.bwoester.coldfrontier.TickCoordinator;
import de.bwoester.coldfrontier.acceptance.ColonyPhaseTestEngine;
import de.bwoester.coldfrontier.accounting.PlanetResourceSetMsg;
import de.bwoester.coldfrontier.accounting.ResourceSetMsg;
import de.bwoester.coldfrontier.buildings.Building;
import de.bwoester.coldfrontier.buildings.BuildingMsg;
import de.bwoester.coldfrontier.production.recipe.Recipe;
import de.bwoester.coldfrontier.prototype.testing.InMemoryPlanetSimulation;
import de.bwoester.coldfrontier.resources.ResourceAmounts;
import de.bwoester.coldfrontier.resources.ResourceType;
import de.bwoester.coldfrontier.time.GameTime;

import java.time.Duration;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public final class GameTimeColonyAdapter implements ColonyPhaseTestEngine {
    private InMemoryPlanetSimulation simulation;

    @Override
    public void initialize(Map<String, Long> stock, List<Facility> facilities) {
        var data = new EnumMap<Building, BuildingMsg>(Building.class);
        var completed = new EnumMap<Building, Long>(Building.class);
        facilities.forEach(facility -> {
            Building building = Building.valueOf(facility.type());
            data.put(building, new BuildingMsg(facility.type(), facility.buildSeconds(),
                    ResourceSetMsg.createDefault(), new ResourceSetMsg(planetary(facility.production()), 0),
                    new ResourceAmounts(resourceAmounts(facility.upkeep()))));
            if (facility.completed()) {
                completed.merge(building, 1L, Math::addExact);
            }
        });
        simulation = InMemoryPlanetSimulation.create(TickCoordinator.DEFAULT_TICK_DURATION,
                data::get, completed, planetary(stock), ResourceSetMsg.createDefault());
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
        simulation.coordinator().advanceTo(time);
    }

    @Override
    public long stock(String resource) {
        return simulation.account().getBalance().amountOf(ResourceType.valueOf(resource));
    }

    @Override
    public long facilityCount(String type, String status) {
        var group = simulation.planet().colony().state().facilities().get(Building.valueOf(type));
        return switch (status) {
            case "operating" -> group == null ? 0 : group.operatingCount();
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

    @Override
    public List<Audit> audit() {
        return simulation.colonyEvents().stream().map(event -> {
            long nanos = event.time().numerator().divideAndRemainder(event.time().denominator())[0].longValueExact();
            if (!event.time().equals(GameTime.of(nanos))) {
                throw new IllegalStateException("Scenario requires whole-nanosecond audit times");
            }
            return new Audit(event.kind().name(), Duration.ofNanos(nanos), event.subject(),
                    names(event.amounts()), names(event.eligibleStock()));
        }).toList();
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

    private static Map<String, Long> names(Map<ResourceType, Long> amounts) {
        var result = new TreeMap<String, Long>();
        amounts.forEach((type, amount) -> result.put(type.name(), amount));
        return result;
    }
}
