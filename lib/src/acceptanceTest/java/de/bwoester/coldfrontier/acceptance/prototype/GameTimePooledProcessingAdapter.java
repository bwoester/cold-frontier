package de.bwoester.coldfrontier.acceptance.prototype;

import de.bwoester.coldfrontier.acceptance.PooledProcessingTestEngine;
import de.bwoester.coldfrontier.accounting.PlanetResourceSetMsg;
import de.bwoester.coldfrontier.accounting.ResourceSetMsg;
import de.bwoester.coldfrontier.accounting.TransactionMsg;
import de.bwoester.coldfrontier.buildings.Building;
import de.bwoester.coldfrontier.buildings.BuildingMsg;
import de.bwoester.coldfrontier.planet.RecipeStartStrategy;
import de.bwoester.coldfrontier.production.recipe.Recipe;
import de.bwoester.coldfrontier.prototype.testing.InMemoryPlanetSimulation;
import de.bwoester.coldfrontier.resources.ResourceAmounts;
import de.bwoester.coldfrontier.time.GameTime;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static de.bwoester.coldfrontier.resources.ResourceType.ENERGY;
import static de.bwoester.coldfrontier.resources.ResourceType.ICE;
import static de.bwoester.coldfrontier.resources.ResourceType.WATER;

public final class GameTimePooledProcessingAdapter implements PooledProcessingTestEngine {
    // The prototype has no dedicated water-plant type. Supply test definitions for this facility slot.
    private static final Building PLANT = Building.STEEL_MILL;
    private static final String RECIPE = "water";
    private InMemoryPlanetSimulation simulation;
    private GameTimeAudit audit;

    @Override
    public void initialize(Fixture fixture) {
        long buildSeconds = fixture.constructionCompletion().map(time -> {
            if (time.isNegative() || time.isZero() || time.getNano() != 0) {
                throw new IllegalArgumentException("Expected positive whole seconds for the prepared construction");
            }
            return time.toSeconds();
        }).orElse(0L);
        var building = new BuildingMsg(PLANT.name(), buildSeconds, ResourceSetMsg.createDefault(),
                ResourceSetMsg.createDefault(), new ResourceAmounts(Map.of(ENERGY, fixture.upkeepPerHour())));
        var storage = new BuildingMsg(Building.CITY_CENTER.name(), 0, ResourceSetMsg.createDefault(),
                ResourceSetMsg.createDefault(), ResourceAmounts.EMPTY,
                new ResourceAmounts(Map.of(WATER, fixture.waterStorage())));
        var buildings = Map.of(PLANT, building, Building.CITY_CENTER, storage);
        var stock = new PlanetResourceSetMsg(Map.of(ICE, fixture.ice(), ENERGY, fixture.energy(), WATER, fixture.water()));
        simulation = InMemoryPlanetSimulation.createGameTime(buildings::get,
                Map.of(PLANT, fixture.plants(), Building.CITY_CENTER, 1L), stock, Map.of(),
                RecipeStartStrategy.stableIdOrder());
        if (fixture.constructionCompletion().isPresent()) {
            simulation.progressService().startBuilding(PLANT, 1);
        }
        var colony = simulation.planet().colony();
        colony.registerRecipe(RECIPE, new Recipe(
                new ResourceAmounts(Map.of(ICE, fixture.icePerUnit(), ENERGY, fixture.energyPerUnit())),
                new ResourceAmounts(Map.of(WATER, 1L))), PLANT, fixture.waterPerHour());
        fixture.scheduledCredits().forEach((time, credit) -> simulation.coordinator().scheduleSystemInput(
                GameTime.of(time), () -> simulation.account().executeTransaction(new TransactionMsg(
                        "Prepared test stock credit", TransactionMsg.TransactionType.INCOME,
                        new ResourceSetMsg(new PlanetResourceSetMsg(Map.of(ICE, credit.ice(), ENERGY, credit.energy())), 0)))));
        audit = new GameTimeAudit(simulation);
        audit.advanceTo(Duration.ZERO);
    }

    @Override
    public void advanceTo(Duration time) {
        audit.advanceTo(time);
    }

    @Override
    public State readState() {
        var colony = simulation.planet().colony();
        var snapshot = colony.state();
        var work = snapshot.recipes().getFirst();
        var plant = snapshot.facilities().get(PLANT);
        var stock = simulation.account().getBalance();
        return new State(stock.amountOf(WATER), stock.amountOf(ICE), stock.amountOf(ENERGY),
                colony.operatingCount(PLANT), plant == null ? 0 : plant.shutDown(), colony.recipeCapacity(RECIPE),
                Optional.ofNullable(work.progress())
                        .map(progress -> new Progress(progress.numerator(), progress.denominator())));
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
