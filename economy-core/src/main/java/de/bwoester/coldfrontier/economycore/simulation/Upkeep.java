package de.bwoester.coldfrontier.economycore.simulation;

import de.bwoester.coldfrontier.economycore.catalog.ResourceCatalog;
import de.bwoester.coldfrontier.economycore.catalog.ResourceCatalog.ResourceId;
import de.bwoester.coldfrontier.economycore.production.Extraction;
import de.bwoester.coldfrontier.economycore.production.RecipePool;
import de.bwoester.coldfrontier.economycore.quantity.Quantity;
import de.bwoester.coldfrontier.economycore.stock.Stock;

import de.bwoester.coldfrontier.economycore.stock.Storage;

import java.math.BigInteger;
import java.time.Duration;
import java.time.Instant;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Predicate;

import static de.bwoester.coldfrontier.economycore.quantity.Quantity.ZERO;

/** Colony-wide fixed upkeep and the decision made when the whole proposed set cannot operate. */
public final class Upkeep {
    private Upkeep() {}

    /** Individually eligible facility. Recipe ids refer to pools declared at founding. */
    public record Facility(String id, Map<ResourceId, Quantity> hourlyUpkeep, List<Extraction> extraction,
                           Map<String, Quantity> recipeCapacity, Map<ResourceId, Quantity> storage) {
        public Facility {
            if (id.isBlank()) throw new IllegalArgumentException("Expected a facility id");
            hourlyUpkeep = Map.copyOf(hourlyUpkeep);
            extraction = List.copyOf(extraction);
            recipeCapacity = Map.copyOf(recipeCapacity);
            storage = Map.copyOf(storage);
        }
    }

    /** Retry delays are exact remaining game hours measured from the settled checkpoint. */
    public record State(Map<String, Facility> facilities, Set<String> operating,
                        Map<ResourceId, Quantity> paidCoverage, Map<String, Quantity> retryInHours) {
        public static final State EMPTY = new State(Map.of(), Set.of(), Map.of(), Map.of());

        public State {
            facilities = Map.copyOf(facilities);
            operating = Set.copyOf(operating);
            paidCoverage = Map.copyOf(paidCoverage);
            retryInHours = Map.copyOf(retryInHours);
            if (!facilities.keySet().containsAll(operating) || !facilities.keySet().containsAll(retryInHours.keySet())
                    || retryInHours.keySet().stream().anyMatch(operating::contains)
                    || retryInHours.containsValue(ZERO)) {
                throw new IllegalArgumentException("Inconsistent settled facility state");
            }
            for (var entry : facilities.entrySet()) {
                if (!entry.getKey().equals(entry.getValue().id())) throw new IllegalArgumentException("Wrong facility id");
            }
            if (paidCoverage.values().stream().anyMatch(q -> q.compareTo(Quantity.of(1)) > 0)) {
                throw new IllegalArgumentException("Paid coverage exceeds one unit");
            }
        }
    }

    /** Exact boundary, expressed as the preceding representable Instant plus a fraction of a nanosecond. */
    public record Time(Instant instant, Quantity fractionOfNanosecond) implements Comparable<Time> {
        private static final Quantity NANOS_PER_HOUR = Quantity.of(3_600_000_000_000L);

        public Time(Instant instant) {
            this(instant, ZERO);
        }

        @Override
        public int compareTo(Time other) {
            int byInstant = instant.compareTo(other.instant);
            return byInstant == 0 ? fractionOfNanosecond.compareTo(other.fractionOfNanosecond) : byInstant;
        }

        Quantity hoursSince(Time earlier) {
            var elapsed = Duration.between(earlier.instant, instant);
            var nanos = Quantity.of(elapsed.getSeconds()).multiply(Quantity.of(1_000_000_000))
                    .add(Quantity.of(elapsed.getNano())).add(fractionOfNanosecond);
            return nanos.subtract(earlier.fractionOfNanosecond).divide(NANOS_PER_HOUR);
        }

        public Time {
            Objects.requireNonNull(instant);
            if (fractionOfNanosecond.compareTo(Quantity.of(1)) >= 0) throw new IllegalArgumentException("Noncanonical time");
        }

        Time plusHours(Quantity hours) {
            Quantity nanos = hours.multiply(NANOS_PER_HOUR).add(fractionOfNanosecond);
            Quantity whole = nanos.floor();
            var parts = whole.numerator().divideAndRemainder(BigInteger.valueOf(1_000_000_000));
            return new Time(instant.plusSeconds(parts[0].longValueExact()).plusNanos(parts[1].longValueExact()),
                    nanos.subtract(whole));
        }
    }

    public enum Eligibility { OPERATING, COMPLETED, RECOVERY_DUE }
    public record Candidate(Facility facility, Eligibility eligibility) {}

    /** Projected operations per hour, including a split that fails final upkeep validation.
     * Earlier admission or funding failures have no projected rates. Trials never commit work. */
    public record Trial(boolean supported, Map<String, Quantity> workRates) {
        public Trial { workRates = Map.copyOf(workRates); }
    }

    /** The assessment checks a complete set, including downstream funding and lost contributions. */
    public record Decision(Time time, Map<String, Candidate> candidates, Stock stock,
                           Map<ResourceId, Quantity> paidCoverage, Quantity residentWaterPerHour,
                           ResourceCatalog catalog, List<Extraction> independentExtraction, Storage independentStorage,
                           List<RecipePool> independentPools, Function<Proposal, Trial> evaluate) {
        public Predicate<Proposal> feasible() {
            return proposal -> evaluate.apply(proposal).supported();
        }

        public Decision {
            candidates = Collections.unmodifiableMap(new LinkedHashMap<>(candidates));
            independentExtraction = List.copyOf(independentExtraction);
            independentPools = List.copyOf(independentPools);
            paidCoverage = Map.copyOf(paidCoverage);
        }
    }

    /** The complete operating set and the validation order of its automatic restarts at this boundary. */
    public record Proposal(Set<String> operating, List<String> restartOrder) {
        public Proposal {
            operating = Set.copyOf(operating);
            restartOrder = List.copyOf(restartOrder);
        }
    }

    @FunctionalInterface
    public interface Selection {
        Proposal select(Decision decision);
    }

    /** Scheduling hook after shutdown or an unsuccessful due attempt. The caller supplies the policy. */
    @FunctionalInterface
    public interface Recovery {
        Recovery EVERY_EIGHT_HOURS = (facility, time) -> Optional.of(Quantity.of(8));

        Optional<Quantity> nextDelay(Facility facility, Time time);
    }

    public enum Outcome { ACTIVATED, DISABLED, RECOVERED, RETRY_FAILED }
    public record Transition(Time time, String facility, Outcome outcome) {}
    public record Movements(Map<ResourceId, Quantity> continuousPaid, Map<ResourceId, Quantity> prepaid,
                            List<Transition> transitions) {
        public Movements {
            continuousPaid = Map.copyOf(continuousPaid);
            prepaid = Map.copyOf(prepaid);
            transitions = List.copyOf(transitions);
        }
    }
}
