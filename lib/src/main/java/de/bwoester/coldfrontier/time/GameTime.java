package de.bwoester.coldfrontier.time;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.Duration;

/**
 * Represents an exact rational game time or work quantity. The engine uses
 * nanoseconds for timestamps and elapsed time, and units for progress and carry.
 * Keeping both values rational lets the scheduler order crossings accurately.
 *
 * <p>For example, at seven units per hour the first whole unit is due at exactly
 * {@code 3_600_000_000_000 / 7} nanoseconds. The fraction is reduced and its
 * denominator is positive, so equivalent fractions compare and serialize
 * consistently.
 *
 * @param numerator signed numerator
 * @param denominator nonzero denominator
 */
public record GameTime(BigInteger numerator, BigInteger denominator) implements Comparable<GameTime> {
    /**
     * Zero elapsed time or zero progress.
     */
    public static final GameTime ZERO = of(0);
    /**
     * One whole unit of the quantity being measured.
     */
    public static final GameTime ONE = of(1);
    /**
     * The number of game nanoseconds in an hour, used to convert hourly rates.
     */
    public static final GameTime HOUR = of(Duration.ofHours(1));

    /**
     * Normalizes the fraction by moving the sign to the numerator and dividing by
     * the greatest common divisor.
     *
     * @throws ArithmeticException if the denominator is zero
     */
    public GameTime {
        if (denominator.signum() == 0) {
            throw new ArithmeticException("Zero denominator");
        }
        if (denominator.signum() < 0) {
            numerator = numerator.negate();
            denominator = denominator.negate();
        }
        BigInteger divisor = numerator.gcd(denominator);
        numerator = numerator.divide(divisor);
        denominator = denominator.divide(divisor);
    }

    /**
     * Creates an exact whole quantity for use as a timestamp, rate or work value.
     *
     * @param value the whole quantity
     * @return the quantity with a denominator of one
     */
    public static GameTime of(long value) {
        return new GameTime(BigInteger.valueOf(value), BigInteger.ONE);
    }

    /**
     * Converts a Java duration to exact game nanoseconds using its seconds and
     * nanosecond components, including durations too large for a single long.
     *
     * @param duration the duration to convert
     * @return its exact nanosecond value
     */
    public static GameTime of(Duration duration) {
        return of(duration.getSeconds()).multiply(of(1_000_000_000)).add(of(duration.getNano()));
    }

    /**
     * Preserves a decimal quantity such as a construction multiplier by using its
     * unscaled integer and a power of ten.
     *
     * @param value the decimal quantity
     * @return an equivalent exact fraction
     */
    public static GameTime of(BigDecimal value) {
        return new GameTime(value.unscaledValue().multiply(BigInteger.TEN.pow(Math.max(-value.scale(), 0))),
                BigInteger.TEN.pow(Math.max(value.scale(), 0)));
    }

    /**
     * Combines two quantities of the same unit using a common denominator.
     *
     * @param other the quantity to add
     * @return the exact sum
     */
    public GameTime add(GameTime other) {
        return new GameTime(numerator.multiply(other.denominator).add(other.numerator.multiply(denominator)),
                denominator.multiply(other.denominator));
    }

    /**
     * Computes the exact difference between quantities of the same unit.
     * The coordinator uses this to measure elapsed time between boundaries.
     *
     * @param other the quantity to subtract
     * @return the exact difference
     */
    public GameTime subtract(GameTime other) {
        return add(new GameTime(other.numerator.negate(), other.denominator));
    }

    /**
     * Multiplies the numerators and denominators. Multiplying a rate by time,
     * for example, gives the work accrued during the interval.
     *
     * @param other the multiplier
     * @return the exact product
     */
    public GameTime multiply(GameTime other) {
        return new GameTime(numerator.multiply(other.numerator), denominator.multiply(other.denominator));
    }

    /**
     * Divides by multiplying by the reciprocal. Dividing remaining work by its
     * rate gives the time to its next threshold.
     *
     * @param other the divisor
     * @return the exact quotient
     * @throws ArithmeticException if the divisor is zero
     */
    public GameTime divide(GameTime other) {
        return new GameTime(numerator.multiply(other.denominator), denominator.multiply(other.numerator));
    }

    /**
     * Reads the sign directly from the normalized numerator so callers can
     * distinguish halted, increasing and decreasing progress.
     *
     * @return {@code -1}, {@code 0} or {@code 1} according to the sign
     */
    public int signum() {
        return numerator.signum();
    }

    /**
     * Extracts the signed whole-unit change for accounting by truncating toward
     * zero. For example, {@code -7/3} yields {@code -2}.
     *
     * @return the whole part of the quantity
     * @throws ArithmeticException if the whole part is outside the {@code long} range
     */
    public long whole() {
        return numerator.divide(denominator).longValueExact();
    }

    /**
     * Converts this value to an approximate decimal for display or legacy
     * progress views. Scheduling and payment decisions use the exact fraction.
     *
     * @return the value as a {@code double}
     */
    public double fraction() {
        return new BigDecimal(numerator).divide(new BigDecimal(denominator), java.math.MathContext.DECIMAL64)
                .doubleValue();
    }

    /**
     * Orders rational quantities by comparing cross-products, keeping exactly
     * coincident thresholds equal even when they are computed from different rates.
     *
     * @param other the quantity to compare
     * @return a negative value, zero or a positive value according to the order
     */
    @Override
    public int compareTo(GameTime other) {
        return numerator.multiply(other.denominator).compareTo(other.numerator.multiply(denominator));
    }
}
