package de.bwoester.coldfrontier.economycore.quantity;

import java.math.BigInteger;

/** A nonnegative exact quantity, reduced to lowest terms. */
public record Quantity(BigInteger numerator, BigInteger denominator) implements Comparable<Quantity> {
    public static final Quantity ZERO = of(0);

    public Quantity {
        if (numerator.signum() < 0 || denominator.signum() <= 0) {
            throw new IllegalArgumentException("Expected a nonnegative numerator and positive denominator");
        }
        // Whole input coefficients and pooled hourly rates are already in lowest terms.
        if (!denominator.equals(BigInteger.ONE)) {
            BigInteger divisor = numerator.gcd(denominator);
            numerator = numerator.divide(divisor);
            denominator = denominator.divide(divisor);
        }
    }

    public static Quantity of(long whole) {
        return of(whole, 1);
    }

    public static Quantity of(long numerator, long denominator) {
        return new Quantity(BigInteger.valueOf(numerator), BigInteger.valueOf(denominator));
    }

    public boolean isWhole() {
        return denominator.equals(BigInteger.ONE);
    }

    public Quantity add(Quantity other) {
        return new Quantity(numerator.multiply(other.denominator).add(other.numerator.multiply(denominator)),
                denominator.multiply(other.denominator));
    }

    public Quantity subtract(Quantity other) {
        return new Quantity(numerator.multiply(other.denominator).subtract(other.numerator.multiply(denominator)),
                denominator.multiply(other.denominator));
    }

    public Quantity multiply(Quantity other) {
        if (other.numerator.signum() == 0 || numerator.signum() == 0) return ZERO;
        if (other.numerator.equals(other.denominator)) return this;
        if (numerator.equals(denominator)) return other;
        return new Quantity(numerator.multiply(other.numerator), denominator.multiply(other.denominator));
    }

    public Quantity divide(Quantity divisor) {
        return new Quantity(numerator.multiply(divisor.denominator), denominator.multiply(divisor.numerator));
    }

    public Quantity min(Quantity other) {
        return compareTo(other) <= 0 ? this : other;
    }

    public Quantity floor() {
        return new Quantity(numerator.divide(denominator), BigInteger.ONE);
    }

    @Override
    public int compareTo(Quantity other) {
        return numerator.multiply(other.denominator).compareTo(other.numerator.multiply(denominator));
    }
}
