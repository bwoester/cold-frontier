package de.bwoester.coldfrontier.economycore.production;

import de.bwoester.coldfrontier.economycore.quantity.Quantity;

import java.util.Objects;
import java.util.Optional;

import static de.bwoester.coldfrontier.economycore.quantity.Quantity.ZERO;

/** A single planetary reserve shared by the operating mines of one resource (ADR 0005). */
public record Deposit(Parameters parameters, Quantity remaining) {
    public record Parameters(Quantity referenceReserve, Quantity referenceDensity, Quantity floorReserve) {
        public Parameters {
            if (referenceReserve.equals(ZERO) || referenceDensity.equals(ZERO)
                    || floorReserve.compareTo(referenceReserve) > 0) {
                throw new IllegalArgumentException("Expected positive reference values and a floor within the deposit");
            }
        }

        private Quantity scale() {
            return referenceReserve.multiply(referenceReserve).divide(referenceDensity);
        }

        public Quantity floorDensity() {
            return floorReserve.multiply(floorReserve).divide(scale());
        }
    }

    public Deposit {
        Objects.requireNonNull(parameters);
        if (remaining.compareTo(parameters.floorReserve) < 0 || remaining.compareTo(parameters.referenceReserve) > 0) {
            throw new IllegalArgumentException("Remaining reserve outside the configured floor and reference reserve");
        }
    }

    record Yield(Deposit state, Quantity work) {}

    /** Exact exposure H = integral of pooled rated capacity over time, before density is applied. */
    Yield extract(Quantity exposure) {
        if (remaining.equals(parameters.floorReserve)) {
            return new Yield(this, parameters.floorDensity().multiply(exposure));
        }
        Quantity scale = parameters.scale();
        // 1/R' = 1/R + H/scale.
        Quantity next = remaining.multiply(scale).divide(scale.add(remaining.multiply(exposure)));
        if (next.compareTo(parameters.floorReserve) >= 0) {
            return new Yield(new Deposit(parameters, next), remaining.subtract(next));
        }
        Quantity toFloor = exposureTo(parameters.floorReserve);
        Quantity floorWork = exposure.subtract(toFloor).multiply(parameters.floorDensity());
        return new Yield(new Deposit(parameters, parameters.floorReserve),
                remaining.subtract(parameters.floorReserve).add(floorWork));
    }

    /** Inverse for positive gross work, including any portion earned after reaching the floor. */
    Optional<Quantity> exposureFor(Quantity work) {
        Quantity aboveFloor = remaining.subtract(parameters.floorReserve);
        if (parameters.floorReserve.equals(ZERO) && work.compareTo(remaining) >= 0) {
            return Optional.empty(); // A zero floor is approached asymptotically.
        }
        if (work.compareTo(aboveFloor) <= 0) {
            return Optional.of(exposureTo(remaining.subtract(work)));
        }
        return Optional.of(exposureTo(parameters.floorReserve)
                .add(work.subtract(aboveFloor).divide(parameters.floorDensity())));
    }

    private Quantity exposureTo(Quantity target) {
        return parameters.scale().multiply(remaining.subtract(target)).divide(remaining.multiply(target));
    }
}
