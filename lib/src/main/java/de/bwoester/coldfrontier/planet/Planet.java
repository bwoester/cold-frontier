package de.bwoester.coldfrontier.planet;

import de.bwoester.coldfrontier.accounting.AccountingService;
import de.bwoester.coldfrontier.accounting.ResourceSetMsg;
import de.bwoester.coldfrontier.accounting.TransactionMsg;
import de.bwoester.coldfrontier.buildings.Building;
import de.bwoester.coldfrontier.buildings.BuildingService;
import de.bwoester.coldfrontier.data.Value;
import de.bwoester.coldfrontier.input.CreateBuildingInputMsg;
import de.bwoester.coldfrontier.input.InputService;
import de.bwoester.coldfrontier.production.ProductionService;
import de.bwoester.coldfrontier.progress.ProgressService;
import lombok.RequiredArgsConstructor;

import java.util.Collection;

/**
 * Handles a single planet.
 */
@RequiredArgsConstructor
public class Planet {

    private final Value<PlanetMsg> planetData;
    private final InputService inputService;
    private final BuildingService buildingService;
    private final AccountingService accountingService;
    private final ProductionService productionService;
    private final ProgressService progressService;

    private ColonyEconomy colony;

    /**
     * Attaches the event-driven economy to the planet once. It reuses the
     * planet's ledger, building inventory and construction queue, and loads
     * operating progress from the supplied storage.
     *
     * @param state storage for exact carry and operating status
     * @param audit destination for colony events
     * @param shutdownStrategy policy for selecting facilities after an unpaid upkeep bill
     * @param recipeStartStrategy policy for ordering eligible recipe starts
     * @return the economy to register with the game-time coordinator
     * @throws IllegalStateException if the economy is already attached
     */
    public ColonyEconomy enableGameTime(Value<ColonyState> state, Value<ColonyEvent> audit,
                                       UpkeepShutdownStrategy shutdownStrategy, RecipeStartStrategy recipeStartStrategy) {
        if (colony != null) {
            throw new IllegalStateException("Game-time colony is already enabled");
        }
        colony = new ColonyEconomy(planetData.get().id(), buildingService, progressService, productionService,
                accountingService, state, audit, shutdownStrategy, recipeStartStrategy);
        return colony;
    }

    /**
     * Gets the attached economy used to advance and inspect the planet at
     * exact game times.
     *
     * @return the attached colony economy
     * @throws NullPointerException if game-time coordination has not been enabled
     */
    public ColonyEconomy colony() {
        return java.util.Objects.requireNonNull(colony, "Game-time colony has not been enabled");
    }

    public void handleInput() {
        Collection<CreateBuildingInputMsg> input = inputService.startInputHandling(
                CreateBuildingInputMsg.class,
                i -> i.planetId().equals(planetData.get().id())
        );
        input.forEach(this::handleCreateBuilding);
    }

    private void handleCreateBuilding(CreateBuildingInputMsg input) {
        try {
            Building building = input.building();
            long constructionQueueSize = buildingService.getConstructionQueueSize();
            ResourceSetMsg costs = buildingService.calculateCosts(building);
            TransactionMsg t = new TransactionMsg(
                    String.format("Create building %s (construction queue position %d).", building, constructionQueueSize),
                    TransactionMsg.TransactionType.EXPENSE,
                    costs
            );
            if (accountingService.executeTransaction(input.planetId(), t)) {
                buildingService.addToConstructionQueue(building);
            } else {
                // TODO CreateBuildingInputMsg failed, provide feedback to user
            }
            inputService.finishInputHandling(input);
        } catch (Exception e) {
            inputService.failedInputHandling(input, e);
        }
    }

    public void handleQueuedUnits() {
        if (!progressService.hasBuildingInProgress()) {
            buildingService.pollConstructionQueue()
                    .ifPresent(i -> progressService.startBuilding(i.building(), i.timeToBuildFactor()));
        }
    }
}
