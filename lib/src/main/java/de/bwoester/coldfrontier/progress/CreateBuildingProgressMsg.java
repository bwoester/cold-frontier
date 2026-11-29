package de.bwoester.coldfrontier.progress;

import de.bwoester.coldfrontier.buildings.Building;
import de.bwoester.coldfrontier.time.GameTime;

/**
 * Stores the queued building's construction progress. The game-time scheduler
 * uses the exact fraction to predict completion after resuming, and legacy
 * consumers can still read the approximate progress value.
 *
 * @param building building being constructed
 * @param timeToBuildMultiplier factor applied to the base duration
 * @param progress fraction for legacy consumers, where one means complete
 * @param consumed whether the completed building has already been registered
 * @param exactProgress exact fraction of one building, or {@code null} for legacy progress
 */
public record CreateBuildingProgressMsg(
    Building building, 
    double timeToBuildMultiplier, 
    double progress, 
    boolean consumed,
    GameTime exactProgress
) implements ProgressMsg {
    
    /**
     * Creates a construction record in the legacy progress format. Game-time
     * advancement converts the recorded fraction when it next accrues work.
     *
     * @param building building being constructed
     * @param multiplier factor applied to the base duration
     * @param progress fraction already completed
     * @param consumed whether the completed building has already been registered
     */
    public CreateBuildingProgressMsg(Building building, double multiplier, double progress, boolean consumed) {
        this(building, multiplier, progress, consumed, null);
    }

    /**
     * Creates a new building progress message with unconsumed status.
     * 
     * @param building the building being constructed
     * @param timeToBuildMultiplier multiplier for build time
     * @param progress current progress value (0.0 to 1.0)
     */
    public CreateBuildingProgressMsg(Building building, double timeToBuildMultiplier, double progress) {
        this(building, timeToBuildMultiplier, progress, false);
    }
}
