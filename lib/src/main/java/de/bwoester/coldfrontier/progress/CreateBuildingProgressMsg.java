package de.bwoester.coldfrontier.progress;

import de.bwoester.coldfrontier.buildings.Building;
import de.bwoester.coldfrontier.time.GameTime;

import java.util.Objects;

/**
 * Stores construction work as an exact fraction so the scheduler can restore
 * the same completion time. The tick prototype also reads a decimal view.
 *
 * @param building building being constructed
 * @param timeToBuildMultiplier factor applied to the base duration
 * @param exactProgress work already earned, where one whole unit means complete
 * @param consumed whether the completed building has already been registered
 */
public record CreateBuildingProgressMsg(Building building, double timeToBuildMultiplier,
                                        GameTime exactProgress, boolean consumed) implements ProgressMsg {
    public CreateBuildingProgressMsg {
        Objects.requireNonNull(exactProgress, "exactProgress");
    }

    @Override
    public double progress() {
        return exactProgress.fraction();
    }
}
