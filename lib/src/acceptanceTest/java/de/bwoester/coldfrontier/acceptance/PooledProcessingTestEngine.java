package de.bwoester.coldfrontier.acceptance;

import java.math.BigInteger;
import java.time.Duration;
import java.util.Map;
import java.util.Optional;

public interface PooledProcessingTestEngine extends SimulationAudit {
    record Fixture(long plants, long waterPerHour, long upkeepPerHour,
                   Optional<Duration> constructionCompletion, long waterStorage,
                   long water, long ice, long energy, long icePerUnit, long energyPerUnit,
                   Map<Duration, Credit> scheduledCredits) {}

    record Credit(long ice, long energy) {}

    record Progress(BigInteger numerator, BigInteger denominator) {
        static final Progress ZERO = new Progress(BigInteger.ZERO, BigInteger.ONE);
    }

    record State(long water, long ice, long energy, long operating, long shutDown,
                 long capacity, Optional<Progress> fundedProgress) {}

    void initialize(Fixture fixture);
    void advanceTo(Duration time);
    State readState();
}
