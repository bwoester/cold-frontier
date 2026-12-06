package de.bwoester.coldfrontier.acceptance;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.Duration;

public interface ExtractionTestEngine {
    void startWithCompletedMines(MineFixture fixture, long completedMines);

    /**
     * Starts with completed mines and one additional mine under construction.
     * All mines use the fixture's rate. Construction costs have already been paid,
     * and completing construction consumes no additional resources.
     */
    void startWithMineUnderConstruction(MineFixture fixture, long completedMines, Duration completionTime);

    void advanceTo(Duration gameTime);

    boolean latestAdvanceHasEffects();

    IronState readIron();

    /** Reads a one-based mine number, with the mine under construction ordered after the initially completed mines. */
    MineStatus readMineStatus(long mineNumber);

    enum MineStatus {
        UNDER_CONSTRUCTION,
        PENDING_ACTIVATION,
        OPERATIONAL,
        SHUT_DOWN
    }

    record MineFixture(Duration startTime, long availableIron, BigDecimal retainedIron,
                       long ironPerHour, long storageCapacity) {
    }

    record IronState(Duration gameTime, long available, Ratio retained) {
    }

    /** Exact, canonical fraction for observations shared by both engine adapters. */
    record Ratio(BigInteger numerator, BigInteger denominator) {
        public Ratio {
            if (denominator.signum() <= 0) {
                throw new IllegalArgumentException("Expected a positive denominator");
            }
            BigInteger divisor = numerator.gcd(denominator);
            numerator = numerator.divide(divisor);
            denominator = denominator.divide(divisor);
        }

        static Ratio fromDecimal(BigDecimal amount) {
            BigDecimal scaled = amount.setScale(Math.max(0, amount.scale()));
            return new Ratio(scaled.unscaledValue(), BigInteger.TEN.pow(scaled.scale()));
        }
    }
}
