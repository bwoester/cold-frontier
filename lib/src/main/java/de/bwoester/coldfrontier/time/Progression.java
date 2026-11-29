package de.bwoester.coldfrontier.time;

import java.util.Optional;

/** Work in units at a constant rate per game nanosecond. */
public record Progression(GameTime carry, GameTime rate) {
    public static Progression hourly(GameTime carry, long rate) {
        return new Progression(carry, GameTime.of(rate).divide(GameTime.HOUR));
    }

    public Step advance(GameTime elapsed) {
        GameTime total = carry.add(rate.multiply(elapsed));
        long whole = total.whole();
        return new Step(whole, total.subtract(GameTime.of(whole)));
    }

    public Optional<GameTime> nextWhole() {
        if (rate.signum() == 0) {
            return Optional.empty();
        }
        GameTime threshold = rate.signum() > 0 ? GameTime.ONE : GameTime.of(-1);
        return Optional.of(threshold.subtract(carry).divide(rate));
    }

    public record Step(long whole, GameTime carry) {}
}
