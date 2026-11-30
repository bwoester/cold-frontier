package de.bwoester.coldfrontier.time;

import java.util.Optional;

/**
 * Accumulates work at a constant rate over one game-time interval. Mining,
 * upkeep, recipes and construction use the same threshold arithmetic so a
 * caller splitting an interval cannot move a completion or payment.
 *
 * <p>At three units per hour, ten minutes accrues half a unit. Another ten
 * minutes produces one whole unit and leaves zero carry. A zero-rate
 * interval preserves any fractional work already accrued.
 *
 * @param carry saved work in units, normally a fraction short of a whole unit
 * @param rate units accrued per game nanosecond, signed for legacy net consumption
 */
public record Progression(GameTime carry, GameTime rate) {
    /**
     * Converts a whole hourly rate to an exact per-nanosecond rate so building
     * and recipe data can use game hours while the scheduler uses nanoseconds.
     *
     * @param carry saved fraction in units
     * @param rate units per game hour
     * @return the progression for that rate
     */
    public static Progression hourly(GameTime carry, long rate) {
        return new Progression(carry, GameTime.of(rate).divide(GameTime.HOUR));
    }

    /**
     * Adds rate times elapsed time to the saved carry and separates the whole
     * change from the fractional remainder. The result can be booked and the
     * remainder used as the starting carry for the next interval.
     *
     * @param elapsed time over which the rate applies, in game nanoseconds
     * @return the signed whole change and retained carry
     * @throws ArithmeticException if the whole change is outside the {@code long} range
     */
    public Step advance(GameTime elapsed) {
        GameTime total = carry.add(rate.multiply(elapsed));
        long whole = total.whole();
        return new Step(whole, total.subtract(GameTime.of(whole)));
    }

    /**
     * Solves for the time required to reach the next whole-unit threshold in
     * the direction of the rate. This lets the coordinator stop at the crossing
     * and settle any coincident changes together.
     *
     * @return elapsed game nanoseconds to the crossing, or empty at a zero rate
     */
    public Optional<GameTime> nextWhole() {
        if (rate.signum() == 0) {
            return Optional.empty();
        }
        GameTime threshold = rate.signum() > 0 ? GameTime.ONE : GameTime.of(-1);
        return Optional.of(threshold.subtract(carry).divide(rate));
    }

    /**
     * The result of one interval, separating bookable whole units from exact
     * work carried into the next interval.
     *
     * @param whole signed whole units accrued
     * @param carry fractional units to retain
     */
    public record Step(long whole, GameTime carry) {}
}
