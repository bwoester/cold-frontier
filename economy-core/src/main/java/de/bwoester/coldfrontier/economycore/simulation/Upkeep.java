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
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Predicate;

import static de.bwoester.coldfrontier.economycore.quantity.Quantity.ZERO;

/** Colony-wide fixed upkeep and the decision made when the whole proposed set cannot operate. */
public final class Upkeep {
    private Upkeep() {}

    /** Shared, immutable contributions of one building. The id names a type, never a constructed unit. */
    public record BuildingType(String id, Map<ResourceId, Quantity> hourlyUpkeep, List<Extraction> extraction,
                               Map<String, Quantity> recipeCapacity, Map<ResourceId, Quantity> storage) {
        public BuildingType {
            if (id.isBlank()) throw new IllegalArgumentException("Expected a building type");
            hourlyUpkeep = Map.copyOf(hourlyUpkeep);
            extraction = Extraction.coalesce(extraction).stream()
                    .sorted(Comparator.comparing((Extraction e) -> e.resource().name())
                            .thenComparing(Extraction::hourlyRatePerExtractor)).toList();
            recipeCapacity = Map.copyOf(recipeCapacity);
            storage = Map.copyOf(storage);
        }

        void addExtraction(List<Extraction> groups, long count) {
            for (var group : extraction) {
                groups.add(new Extraction(group.resource(), Math.multiplyExact(group.operatingCount(), count),
                        group.hourlyRatePerExtractor()));
            }
        }

        public Batch units(long count) {
            return new Batch(this, count);
        }
    }

    /** Opening inventory may supply several batches of the same type. */
    public record Batch(BuildingType definition, long count) {
        public Batch {
            Objects.requireNonNull(definition);
            positive(count);
        }
    }

    /** A disabled group without a deadline has no scheduled automatic retry. */
    public record Group(String type, boolean operating, Optional<Time> retryAt) {
        public Group {
            Objects.requireNonNull(retryAt);
            if (type.isBlank() || operating && retryAt.isPresent()) throw new IllegalArgumentException("Invalid group");
        }

        public static Group running(String type) {
            return new Group(type, true, Optional.empty());
        }

        public static Group waiting(String type, Time deadline) {
            return new Group(type, false, Optional.of(deadline));
        }

        public static Group disabled(String type) {
            return new Group(type, false, Optional.empty());
        }
    }

    /** Exactly one definition per present type. A type's total across all states fits a positive long. */
    public record State(Map<String, BuildingType> definitions, Map<Group, Long> groups,
                        Map<ResourceId, Quantity> paidCoverage) {
        public static final State EMPTY = new State(Map.of(), Map.of(), Map.of());

        public State {
            definitions = Map.copyOf(definitions);
            groups = Map.copyOf(groups);
            paidCoverage = Map.copyOf(paidCoverage);
            for (var entry : definitions.entrySet()) {
                if (!entry.getKey().equals(entry.getValue().id())) throw new IllegalArgumentException("Wrong type key");
            }
            var totals = new HashMap<String, Long>();
            groups.forEach((group, count) -> {
                positive(count);
                totals.merge(group.type(), count, Math::addExact);
            });
            if (!totals.keySet().equals(definitions.keySet())) throw new IllegalArgumentException("Inconsistent inventory");
            if (paidCoverage.values().stream().anyMatch(q -> q.compareTo(Quantity.of(1)) > 0)) {
                throw new IllegalArgumentException("Paid coverage exceeds one unit");
            }
        }

        public Map<String, Long> operating() {
            var result = new HashMap<String, Long>();
            groups.forEach((group, count) -> {
                if (group.operating()) result.put(group.type(), count);
            });
            return Map.copyOf(result);
        }
    }

    static void positive(long count) {
        if (count <= 0) throw new IllegalArgumentException("Expected a positive building count");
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

    /** Separate sources until admission, even when all three have the same type. */
    public record Candidate(String type, Eligibility eligibility) implements Comparable<Candidate> {
        public Candidate {
            if (type.isBlank()) throw new IllegalArgumentException("Expected a building type");
            Objects.requireNonNull(eligibility);
        }

        public static Candidate incumbent(String type) { return new Candidate(type, Eligibility.OPERATING); }
        public static Candidate completion(String type) { return new Candidate(type, Eligibility.COMPLETED); }
        public static Candidate due(String type) { return new Candidate(type, Eligibility.RECOVERY_DUE); }

        @Override
        public int compareTo(Candidate other) {
            int byType = type.compareTo(other.type);
            return byType == 0 ? eligibility.compareTo(other.eligibility) : byType;
        }
    }

    /** Projected operations per hour, including a split that fails final upkeep validation.
     * Earlier admission or funding failures have no projected rates. Trials never commit work. */
    public record Trial(boolean supported, Map<String, Quantity> workRates) {
        public Trial { workRates = Map.copyOf(workRates); }
    }

    /** The assessment checks a complete set, including downstream funding and lost contributions. */
    public record Decision(Time time, Map<Candidate, Long> candidates, Map<String, BuildingType> definitions, Stock stock,
                           Map<ResourceId, Quantity> paidCoverage, Quantity residentWaterPerHour,
                           ResourceCatalog catalog, List<Extraction> independentExtraction, Storage independentStorage,
                           List<RecipePool> independentPools, Function<Proposal, Trial> evaluate) {
        public Predicate<Proposal> feasible() {
            return proposal -> evaluate.apply(proposal).supported();
        }

        public Decision {
            definitions = Map.copyOf(definitions);
            candidates = Collections.unmodifiableMap(new LinkedHashMap<>(candidates));
            independentExtraction = List.copyOf(independentExtraction);
            independentPools = List.copyOf(independentPools);
            paidCoverage = Map.copyOf(paidCoverage);
        }
    }

    /** An ordered claim against the shared admission budget. A type can recur in separate batches. */
    public record Restart(String type, long count) {
        public Restart {
            if (type.isBlank()) throw new IllegalArgumentException("Expected a building type");
            positive(count);
        }
    }

    /** Omitted candidates get zero. Ordered batches must exactly cover the selected due counts. */
    public record Proposal(Map<Candidate, Long> selected, List<Restart> restartOrder) {
        public Proposal {
            selected = Map.copyOf(selected);
            selected.values().forEach(Upkeep::positive);
            restartOrder = List.copyOf(restartOrder);
        }

        public static Proposal all(Map<Candidate, Long> candidates) {
            var order = candidates.entrySet().stream()
                    .filter(e -> e.getKey().eligibility() == Eligibility.RECOVERY_DUE)
                    .sorted(Map.Entry.comparingByKey())
                    .map(e -> new Restart(e.getKey().type(), e.getValue())).toList();
            return new Proposal(candidates, order);
        }

        public Map<String, Long> operating() {
            var result = new HashMap<String, Long>();
            selected.forEach((candidate, count) -> result.merge(candidate.type(), count, Math::addExact));
            return Map.copyOf(result);
        }
    }

    @FunctionalInterface
    public interface Selection {
        Proposal select(Decision decision);
    }

    /** Scheduling hook after shutdown or an unsuccessful due attempt. The caller supplies the policy. */
    @FunctionalInterface
    public interface Recovery {
        Recovery EVERY_EIGHT_HOURS = (definition, time) -> Optional.of(Quantity.of(8));

        Optional<Quantity> nextDelay(BuildingType definition, Time time);
    }

    /** Distinguish rejected construction from lost service even when both join one waiting group. */
    public enum Outcome { ACTIVATED, COMPLETED_DISABLED, DISABLED, RECOVERED, RETRY_FAILED }

    public record Transition(Time time, String type, Outcome outcome, long count) {
        public Transition {
            Objects.requireNonNull(time);
            Objects.requireNonNull(outcome);
            if (type.isBlank()) throw new IllegalArgumentException("Expected a building type");
            positive(count);
        }
    }
    public record Movements(Map<ResourceId, Quantity> continuousPaid, Map<ResourceId, Quantity> prepaid,
                            List<Transition> transitions) {
        public Movements {
            continuousPaid = Map.copyOf(continuousPaid);
            prepaid = Map.copyOf(prepaid);
            transitions = List.copyOf(transitions);
        }
    }
}
