package de.bwoester.coldfrontier.planet;

import de.bwoester.coldfrontier.TickComponent;
import de.bwoester.coldfrontier.accounting.AccountingService;
import de.bwoester.coldfrontier.accounting.PlanetResourceSetMsg;
import de.bwoester.coldfrontier.accounting.ResourceSetMsg;
import de.bwoester.coldfrontier.accounting.TransactionMsg;
import de.bwoester.coldfrontier.buildings.Building;
import de.bwoester.coldfrontier.buildings.BuildingCountersMsg;
import de.bwoester.coldfrontier.buildings.BuildingService;
import de.bwoester.coldfrontier.data.Value;
import de.bwoester.coldfrontier.input.CreateBuildingInputMsg;
import de.bwoester.coldfrontier.input.InputService;
import de.bwoester.coldfrontier.production.ProductionService;
import de.bwoester.coldfrontier.production.recipe.RecipeProcessing;
import de.bwoester.coldfrontier.progress.ProgressService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.time.Duration;
import java.util.Collection;
import java.util.Map;
import java.util.OptionalLong;

/**
 * Handles a single planet.
 */
@Slf4j
@RequiredArgsConstructor
public class Planet implements TickComponent {

    private final Value<PlanetMsg> planetData;
    private final InputService inputService;
    private final BuildingService buildingService;
    private final AccountingService accountingService;
    private final ProductionService productionService;
    private final ProgressService progressService;
    private Value<ResourceSetMsg> tickProductionRemainder;
    private RecipeProcessing recipeProcessing;
    private OptionalLong completedRecipeWork = OptionalLong.empty();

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

    /**
     * Attaches the production carry used by the fixed-tick prototype.
     * Game-time colonies persist their own exact work through {@link #enableGameTime}.
     *
     * @param remainder storage for the fixed-tick production numerator
     */
    public void enableFixedTicks(Value<ResourceSetMsg> remainder) {
        tickProductionRemainder = java.util.Objects.requireNonNull(remainder);
    }

    /** Configures the prepared planet's recipe and starts the first operation at game time zero if supplied. */
    public void initializeRecipeProcessing(RecipeProcessing processing) {
        if (recipeProcessing != null) {
            throw new IllegalStateException("Recipe processing is already initialized");
        }
        PlanetResourceSetMsg balance = accountingService.getPlanetBalance(planetData.get().id());
        bookRecipeChanges(balance, processing.initialize(balance.toResourceAmounts()));
        recipeProcessing = processing;
    }

    public boolean hasRecipeInProgress() {
        return completedRecipeWork.isPresent();
    }

    /** Reads the current recipe progress against the planet's shared stock. */
    public RecipeProcessing.State recipeState() {
        return recipeState(accountingService.getPlanetBalance(planetData.get().id()));
    }

    private RecipeProcessing.State recipeState(PlanetResourceSetMsg balance) {
        return new RecipeProcessing.State(balance.toResourceAmounts(), completedRecipeWork);
    }

    @Override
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

    /**
     * Updates the fixed-tick prototype, whose completed inventory is ready
     * for the next tick. Game-time production runs through {@link ColonyEconomy}.
     *
     * @param tickDuration elapsed time in the fixed-tick prototype
     */
    @Override
    public void handleResourceUpdates(Duration tickDuration) {
        ResourceSetMsg previousRemainder = tickProductionRemainder.get();
        ProductionService.ProductionStep production = productionService.calculateTickProduction(
                buildingService.getBuildings(), previousRemainder, tickDuration);
        TransactionMsg transaction = new TransactionMsg(
                "Planet production", TransactionMsg.TransactionType.INCOME, production.wholeUnits());
        String planetId = planetData.get().id();
        if (recipeProcessing != null) {
            PlanetResourceSetMsg balance = accountingService.getPlanetBalance(planetId);
            bookRecipeChanges(balance, recipeProcessing.advanceTick(recipeState(balance), tickDuration));
        }
        if (accountingService.executeTransaction(planetId, transaction)
                && !production.remainder().equals(previousRemainder)) {
            tickProductionRemainder.set(production.remainder());
        }
        // TODO deplete mined resources from planet

        // Newly available output can fund a start now, with work beginning in the next interval.
        if (recipeProcessing != null && !hasRecipeInProgress()) {
            PlanetResourceSetMsg balance = accountingService.getPlanetBalance(planetId);
            bookRecipeChanges(balance, recipeProcessing.startIfIdle(recipeState(balance)));
        }
    }

    private void bookRecipeChanges(PlanetResourceSetMsg before, RecipeProcessing.State after) {
        PlanetResourceSetMsg nextBalance = PlanetResourceSetMsg.fromResourceAmounts(after.stock());
        if (!before.equals(nextBalance)) {
            var change = new ResourceSetMsg(nextBalance.subtract(before), 0);
            var transaction = new TransactionMsg("Recipe processing", TransactionMsg.TransactionType.INCOME, change);
            if (!accountingService.executeTransaction(planetData.get().id(), transaction)) {
                throw new IllegalStateException("Could not book recipe stock changes");
            }
        }
        completedRecipeWork = after.completedWork();
    }

    @Override
    public void handleFinishedUnits(Duration elapsedGameTime) {
        progressService.increaseProgress(elapsedGameTime);
        progressService.pollCompletedBuilding()
                .ifPresent(i -> buildingService.addAll(new BuildingCountersMsg(Map.of(i, 1L))));
    }

    @Override
    public void handleQueuedUnits() {
        if (!progressService.hasBuildingInProgress()) {
            buildingService.pollConstructionQueue()
                    .ifPresent(i -> progressService.startBuilding(i.building(), i.timeToBuildFactor()));
        }
    }

    @Override
    public void handleMovement() {
        // no movements on a planet
    }

    @Override
    public void handleConflicts() {
        // handled in Fleet component
    }

    @Override
    public void handleVisibilityUpdates() {
        // TODO not yet implemented
        //  - check visibility extending buildings (+ planet modifiers?)
        //  - check energy shortages?
        //  - update planet's visibility range
    }

    @Override
    public void handlePersistence() {
        // nothing to do?
    }

    @Override
    public void handleCleanup() {
        // TODO check planet inputs in STARTED state, which have not finished
        // TODO check planet inputs in NEW state, older than one tick
    }

}
