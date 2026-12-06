package de.bwoester.coldfrontier.economycore.production;

import de.bwoester.coldfrontier.economycore.catalog.ResourceCatalog;
import de.bwoester.coldfrontier.economycore.catalog.ResourceCatalog.ResourceId;
import de.bwoester.coldfrontier.economycore.catalog.ResourceCatalog.Settlement;
import de.bwoester.coldfrontier.economycore.quantity.Quantity;

import java.math.BigInteger;
import java.time.Duration;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/** Operating extractors sharing one resource and effective hourly rate. */
public record Extraction(ResourceId resource, long operatingCount, Quantity hourlyRatePerExtractor) {
    public Extraction {
        Objects.requireNonNull(resource);
        Objects.requireNonNull(hourlyRatePerExtractor);
        if (operatingCount <= 0) {
            throw new IllegalArgumentException("An operating group needs a positive extractor count");
        }
    }

    /** Coalesces interchangeable groups in order of first appearance. */
    public static List<Extraction> coalesce(List<Extraction> groups) {
        record GroupKey(ResourceId resource, Quantity rate) {}
        var counts = new LinkedHashMap<GroupKey, Long>();
        for (Extraction group : groups) {
            counts.merge(new GroupKey(group.resource, group.hourlyRatePerExtractor),
                    group.operatingCount, Math::addExact);
        }
        return counts.entrySet().stream()
                .map(entry -> new Extraction(entry.getKey().resource(), entry.getValue(), entry.getKey().rate()))
                .toList();
    }

    public static Map<ResourceId, Quantity> poolRates(
            ResourceCatalog catalog, List<Extraction> groups) {
        Map<ResourceId, Quantity> rates = new HashMap<>();
        for (Extraction group : groups) {
            catalog.settlementOf(group.resource);
            Quantity rate = group.hourlyRatePerExtractor.multiply(Quantity.of(group.operatingCount));
            if (!rate.equals(Quantity.ZERO)) {
                rates.merge(group.resource, rate, Quantity::add);
            }
        }
        return Map.copyOf(rates);
    }

    /** Credits from a constant-rate interval and the pooled progress at its end. */
    public record Yield(Map<ResourceId, Quantity> beforePlayers, Map<ResourceId, Quantity> atBoundary,
                        Map<ResourceId, Quantity> remainder) {
        public Yield {
            beforePlayers = Map.copyOf(beforePlayers);
            atBoundary = Map.copyOf(atBoundary);
            remainder = Map.copyOf(remainder);
        }
    }

    public static Yield settle(ResourceCatalog catalog, Map<ResourceId, Quantity> hourlyRates,
                               Map<ResourceId, Quantity> openingRemainder, Duration elapsed) {
        if (elapsed.isZero()) {
            return new Yield(Map.of(), Map.of(), openingRemainder);
        }
        Quantity hours = Quantity.of(elapsed.getSeconds(), 3_600)
                .add(Quantity.of(elapsed.getNano(), 3_600_000_000_000L));
        var beforePlayers = new HashMap<ResourceId, Quantity>();
        var atBoundary = new HashMap<ResourceId, Quantity>();
        var remainder = new HashMap<>(openingRemainder);
        hourlyRates.forEach((resource, rate) -> {
            if (rate.equals(Quantity.ZERO)) {
                return;
            }
            Quantity earned = rate.multiply(hours);
            if (catalog.settlementOf(resource) == Settlement.CONTINUOUS) {
                beforePlayers.put(resource, earned);
                return;
            }

            Quantity total = earned.add(openingRemainder.getOrDefault(resource, Quantity.ZERO));
            Quantity whole = new Quantity(total.numerator().divide(total.denominator()), BigInteger.ONE);
            Quantity fraction = total.subtract(whole);
            // With positive rate and elapsed time, an integral total puts precisely the last crossing at the endpoint.
            if (fraction.equals(Quantity.ZERO)) {
                remainder.remove(resource);
                atBoundary.put(resource, Quantity.of(1));
                whole = whole.subtract(Quantity.of(1));
            } else {
                remainder.put(resource, fraction);
            }
            if (!whole.equals(Quantity.ZERO)) {
                beforePlayers.put(resource, whole);
            }
        });
        return new Yield(beforePlayers, atBoundary, remainder);
    }
}
