package de.bwoester.coldfrontier.acceptance;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.Map;
import java.util.Optional;

public interface PooledProcessingTestEngine extends SimulationAudit {
    record Fixture(long plants, long waterPerHour, long upkeepPerHour,
                   Optional<Duration> constructionCompletion, long waterStorage,
                   long water, long ice, long energy, long icePerUnit, long energyPerUnit,
                   Map<Duration, Credit> scheduledCredits) {}

    record Credit(long ice, long energy) {}

    record State(long water, long ice, long energy, long operating, long shutDown,
                 long capacity, Optional<BigDecimal> fundedProgress) {}

    void initialize(Fixture fixture);
    void advanceTo(Duration time);
    State readState();
}
