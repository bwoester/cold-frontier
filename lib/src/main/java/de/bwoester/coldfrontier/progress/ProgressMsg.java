package de.bwoester.coldfrontier.progress;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;

/**
 * Exposes work progress to callers that need to display it or consume a
 * completion. The persisted construction record is deserialized as
 * {@link CreateBuildingProgressMsg}, so older saves remain readable
 * without a type discriminator.
 */
@JsonDeserialize(as = CreateBuildingProgressMsg.class)
public sealed interface ProgressMsg permits CreateBuildingProgressMsg {

    /**
     * Gets the current progress value of the operation.
     * 
     * @return a double value representing the progress, typically in the range of 0.0 (not started) to 1.0 (completed)
     */
    double progress();

    /**
     * Indicates whether this completed progress has been consumed.
     * Only relevant for progress values >= 1.0
     * 
     * @return true if the completed progress has been consumed
     */
    boolean consumed();

}
