package de.bwoester.coldfrontier.time;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.Duration;

/** An exact rational number, used for game nanoseconds and fractional units. */
public record GameTime(BigInteger numerator, BigInteger denominator) implements Comparable<GameTime> {
    public static final GameTime ZERO = of(0);
    public static final GameTime ONE = of(1);
    public static final GameTime HOUR = of(Duration.ofHours(1));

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

    public static GameTime of(long value) {
        return new GameTime(BigInteger.valueOf(value), BigInteger.ONE);
    }

    public static GameTime of(Duration duration) {
        return of(duration.getSeconds()).multiply(of(1_000_000_000)).add(of(duration.getNano()));
    }

    public static GameTime of(BigDecimal value) {
        return new GameTime(value.unscaledValue().multiply(BigInteger.TEN.pow(Math.max(-value.scale(), 0))),
                BigInteger.TEN.pow(Math.max(value.scale(), 0)));
    }

    public GameTime add(GameTime other) {
        return new GameTime(numerator.multiply(other.denominator).add(other.numerator.multiply(denominator)),
                denominator.multiply(other.denominator));
    }

    public GameTime subtract(GameTime other) {
        return add(new GameTime(other.numerator.negate(), other.denominator));
    }

    public GameTime multiply(GameTime other) {
        return new GameTime(numerator.multiply(other.numerator), denominator.multiply(other.denominator));
    }

    public GameTime divide(GameTime other) {
        return new GameTime(numerator.multiply(other.denominator), denominator.multiply(other.numerator));
    }

    public int signum() {
        return numerator.signum();
    }

    public long whole() {
        return numerator.divide(denominator).longValueExact();
    }

    public double fraction() {
        return new BigDecimal(numerator).divide(new BigDecimal(denominator), java.math.MathContext.DECIMAL64)
                .doubleValue();
    }

    @Override
    public int compareTo(GameTime other) {
        return numerator.multiply(other.denominator).compareTo(other.numerator.multiply(denominator));
    }
}
