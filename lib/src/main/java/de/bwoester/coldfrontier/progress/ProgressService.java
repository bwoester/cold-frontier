package de.bwoester.coldfrontier.progress;

import de.bwoester.coldfrontier.buildings.Building;
import de.bwoester.coldfrontier.buildings.BuildingDataProvider;
import de.bwoester.coldfrontier.buildings.BuildingMsg;
import de.bwoester.coldfrontier.data.Value;
import de.bwoester.coldfrontier.time.GameTime;
import de.bwoester.coldfrontier.time.Progression;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.util.Optional;

import static de.bwoester.coldfrontier.TickCoordinator.DEFAULT_TICK_DURATION;

/**
 * Tracks work on the current building so a colony can register each
 * completion once and release the construction slot for the next order.
 * The service stores the work fraction and whether completion was consumed.
 *
 * <p>The game-time path predicts and advances exact completion boundaries
 * using {@link #nextCompletion()} and {@link #advanceConstruction(GameTime)}.
 * The tick prototype uses {@link #increaseProgress(Duration)} to advance one
 * configured interval.
 */
public class ProgressService {

    /**
     * Event log that stores progress messages to track building construction state.
     */
    private final Value<ProgressMsg> progressLog;

    /**
     * Provider that supplies building data, including construction time information.
     */
    private final BuildingDataProvider buildingDataProvider;

    /**
     * Creates a new progress service for tracking building construction.
     *
     * @param progressLog          The event log where progress messages will be stored
     * @param buildingDataProvider Provider of building-specific data needed for calculations
     */
    public ProgressService(Value<ProgressMsg> progressLog, BuildingDataProvider buildingDataProvider) {
        this.progressLog = progressLog;
        this.buildingDataProvider = buildingDataProvider;
    }

    /**
     * Starts the construction of a new building.
     * <p>
     * Initializes a new construction progress entry in the event log with 0% progress.
     * </p>
     *
     * @param building              The building to start constructing
     * @param timeToBuildMultiplier A multiplier that affects how long the building takes to construct.
     *                              Values greater than 1.0 increase construction time, values less than
     *                              1.0 decrease construction time.
     */
    public void startBuilding(Building building, double timeToBuildMultiplier) {
        // Create a new progress entry with 0% progress
        CreateBuildingProgressMsg progressMsg = new CreateBuildingProgressMsg(building, timeToBuildMultiplier, 0.0);
        progressLog.set(progressMsg);
    }

    /**
     * Checks if there is currently a building under construction.
     *
     * @return {@code true} if a building is currently under construction (less than one whole building),
     * {@code false} otherwise
     */
    public boolean hasBuildingInProgress() {
        ProgressMsg latest = progressLog.get();
        // Check if there's a latest progress message that is not completed
        return latest != null && !isComplete(latest);
    }

    /**
     * Increments the construction progress of the current building.
     * <p>
     * This method should be called once per game tick to update construction progress.
     * The progress increment is calculated based on the building's defined construction time
     * and any time multiplier that was set when construction started.
     * </p>
     * <p>
     * If there is no building in progress, or if the current building is completed and consumed,
     * this method does nothing.
     * </p>
     */
    public void increaseProgress() {
        increaseProgress(DEFAULT_TICK_DURATION);
    }

    public void increaseProgress(Duration tickDuration) {
        ProgressMsg latest = progressLog.get();

        // If there's no progress or it's already completed and consumed, do nothing
        if (latest == null || (latest.progress() >= 1.0 && latest.consumed())) {
            return;
        }

        if (latest instanceof CreateBuildingProgressMsg buildingProgress) {
            // If progress is complete but not consumed, don't update further
            if (buildingProgress.progress() >= 1.0) {
                return;
            }

            Building building = buildingProgress.building();
            double timeToBuildMultiplier = buildingProgress.timeToBuildMultiplier();

            // Get the building data to determine how long it takes to build
            BuildingMsg buildingData = buildingDataProvider.getData(building);

            // Apply the construction duration rule in game seconds before mapping to ticks.
            long roundedSeconds = BigDecimal.valueOf(buildingData.buildTimeSeconds())
                    .multiply(BigDecimal.valueOf(timeToBuildMultiplier))
                    .setScale(0, RoundingMode.HALF_UP)
                    .longValueExact();
            long buildTimeSeconds = Math.max(1, roundedSeconds);
            Duration buildTime = Duration.ofSeconds(buildTimeSeconds);
            long totalTicksRequired = buildTime.dividedBy(tickDuration);
            // A completion that is off-grid becomes visible at the first following tick boundary.
            if (!tickDuration.multipliedBy(totalTicksRequired).equals(buildTime)) {
                totalTicksRequired = Math.incrementExact(totalTicksRequired);
            }

            // Extract the completed ticks from the current progress
            // Current progress is a fraction: completedTicks / totalTicksRequired
            double currentProgress = buildingProgress.progress();
            long completedTicks = Math.round(currentProgress * totalTicksRequired);

            // Increment the completed ticks by 1
            completedTicks++;

            double newProgress = completedTicks >= totalTicksRequired
                    ? 1.0
                    : (double) completedTicks / totalTicksRequired;

            // Create and add new progress message (still not consumed)
            CreateBuildingProgressMsg newProgressMsg = new CreateBuildingProgressMsg(
                    building, timeToBuildMultiplier, newProgress, false);
            progressLog.set(newProgressMsg);
        }
    }

    /**
     * Predicts when construction reaches one whole building. The coordinator uses
     * the result to settle completion before integrating any work at the new rates.
     * The prediction uses the saved fraction and the base duration multiplied
     * by the construction modifier. Older saves start at their recorded fraction.
     *
     * @return remaining game nanoseconds, or empty when there is no unprocessed construction
     */
    public Optional<GameTime> nextCompletion() {
        return currentConstruction().flatMap(progress -> constructionWork(progress).nextWhole());
    }

    /**
     * Accrues construction progress for a scheduled interval. It stores an
     * exact fraction for subsequent advances and keeps an approximate value
     * for legacy consumers. Completion is recorded at one whole unit and
     * can then be consumed by {@link #pollCompletedBuilding()}.
     *
     * <p>A three-second building at a multiplier of {@code 1.1} completes
     * after exactly 3.3 game seconds. A checkpoint at 3 seconds preserves
     * partial work without completing the building.
     *
     * @param elapsed game nanoseconds to accrue, up to the scheduled completion
     */
    public void advanceConstruction(GameTime elapsed) {
        currentConstruction().ifPresent(progress -> {
            var work = constructionWork(progress).advance(elapsed);
            GameTime completed = work.whole() == 0 ? work.carry() : GameTime.ONE;
            progressLog.set(new CreateBuildingProgressMsg(progress.building(), progress.timeToBuildMultiplier(),
                    completed.fraction(), false, completed));
        });
    }

    private Optional<CreateBuildingProgressMsg> currentConstruction() {
        return progressLog.get() instanceof CreateBuildingProgressMsg building && !building.consumed()
                ? Optional.of(building) : Optional.empty();
    }

    private Progression constructionWork(CreateBuildingProgressMsg progress) {
        long seconds = buildingDataProvider.getData(progress.building()).buildTimeSeconds();
        GameTime duration = GameTime.of(Duration.ofSeconds(seconds))
                .multiply(GameTime.of(BigDecimal.valueOf(progress.timeToBuildMultiplier())));
        if (duration.signum() <= 0) {
            throw new IllegalStateException("Construction duration must be positive");
        }
        GameTime carry = progress.exactProgress() == null
                ? GameTime.of(BigDecimal.valueOf(progress.progress())) : progress.exactProgress();
        return new Progression(carry, GameTime.ONE.divide(duration));
    }

    /**
     * Retrieves and marks as consumed any completed building.
     * <p>
     * This method checks if there is a building that has completed construction (100% progress)
     * but has not yet been consumed. If such a building exists, it is marked as consumed
     * in the event log and returned.
     * </p>
     * <p>
     * This method should be called regularly to retrieve completed buildings before
     * starting new construction.
     * </p>
     *
     * @return An {@link Optional} containing the completed building if one exists and hasn't been
     * consumed yet, or an empty Optional if no completed building is available
     */
    public Optional<Building> pollCompletedBuilding() {
        ProgressMsg latest = progressLog.get();

        // If there's no latest message, return empty
        if (latest == null) {
            return Optional.empty();
        }

        // If the latest message represents a completed building that hasn't been consumed yet
        if (isComplete(latest) && !latest.consumed() && latest instanceof CreateBuildingProgressMsg buildingProgress) {
            // Mark the building as consumed in the event log
            CreateBuildingProgressMsg consumedMsg = new CreateBuildingProgressMsg(
                    buildingProgress.building(),
                    buildingProgress.timeToBuildMultiplier(),
                    buildingProgress.progress(),
                    true // Mark as consumed
            );
            progressLog.set(consumedMsg);

            // Return the completed building
            return Optional.of(buildingProgress.building());
        }

        return Optional.empty();
    }
    private static boolean isComplete(ProgressMsg progress) {
        if (progress instanceof CreateBuildingProgressMsg building && building.exactProgress() != null) {
            return building.exactProgress().compareTo(GameTime.ONE) >= 0;
        }
        return progress.progress() >= 1.0;
    }

}
