package de.bwoester.coldfrontier.economycore.production;

import de.bwoester.coldfrontier.economycore.catalog.ResourceCatalog;
import de.bwoester.coldfrontier.economycore.catalog.ResourceCatalog.ResourceId;
import de.bwoester.coldfrontier.economycore.catalog.ResourceCatalog.Settlement;
import de.bwoester.coldfrontier.economycore.quantity.Quantity;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/** Operating extractors sharing one resource and rated hourly capacity. */
public record Extraction(ResourceId resource, long operatingCount, Quantity hourlyRatePerExtractor) {
    public Extraction {
        Objects.requireNonNull(resource);
        Objects.requireNonNull(hourlyRatePerExtractor);
        if (operatingCount <= 0) {
            throw new IllegalArgumentException("An operating group needs a positive extractor count");
        }
    }

    private record GroupKey(ResourceId resource, Quantity rate) {}

    /** Coalesces interchangeable groups in order of first appearance. */
    public static List<Extraction> coalesce(List<Extraction> groups) {
        return operatingAfterChanges(groups, List.of(), List.of());
    }

    /** Removes previously operating groups and adds eligible activations at the same instant. */
    public static List<Extraction> operatingAfterChanges(List<Extraction> groups, List<Extraction> shutdowns,
                                                         List<Extraction> activations) {
        var counts = new LinkedHashMap<GroupKey, Long>();
        addGroups(counts, groups);
        for (Extraction stopped : shutdowns) {
            var key = new GroupKey(stopped.resource, stopped.hourlyRatePerExtractor);
            long count = counts.getOrDefault(key, 0L);
            if (stopped.operatingCount > count) {
                throw new IllegalArgumentException("Shutdown exceeds operating extractors for " + stopped.resource);
            }
            if (stopped.operatingCount == count) {
                counts.remove(key);
            } else {
                counts.put(key, count - stopped.operatingCount);
            }
        }
        addGroups(counts, activations);
        return counts.entrySet().stream()
                .map(entry -> new Extraction(entry.getKey().resource(), entry.getValue(), entry.getKey().rate()))
                .toList();
    }

    private static void addGroups(Map<GroupKey, Long> counts, List<Extraction> groups) {
        for (Extraction group : groups) {
            counts.merge(new GroupKey(group.resource, group.hourlyRatePerExtractor),
                    group.operatingCount, Math::addExact);
        }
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

    /** Credits from an interval of constant rated capacity and the pooled progress at its end. */
    public record Yield(Map<ResourceId, Quantity> beforePlayers, Map<ResourceId, Quantity> atBoundary,
                        Map<ResourceId, Quantity> remainder, Map<ResourceId, Deposit> deposits,
                        Map<ResourceId, Quantity> depositDebits) {
        public Yield {
            beforePlayers = Map.copyOf(beforePlayers);
            atBoundary = Map.copyOf(atBoundary);
            remainder = Map.copyOf(remainder);
            deposits = Map.copyOf(deposits);
            depositDebits = Map.copyOf(depositDebits);
        }
    }

    public static Yield settle(ResourceCatalog catalog, Map<ResourceId, Quantity> hourlyRates,
                               Map<ResourceId, Quantity> openingRemainder, Map<ResourceId, Deposit> deposits,
                               Quantity hours) {
        if (hours.equals(Quantity.ZERO)) {
            return new Yield(Map.of(), Map.of(), openingRemainder, deposits, Map.of());
        }
        var beforePlayers = new HashMap<ResourceId, Quantity>();
        var atBoundary = new HashMap<ResourceId, Quantity>();
        var remainder = new HashMap<>(openingRemainder);
        var closingDeposits = new HashMap<>(deposits);
        var debits = new HashMap<ResourceId, Quantity>();
        hourlyRates.forEach((resource, rate) -> {
            if (rate.equals(Quantity.ZERO)) {
                return;
            }
            Quantity exposure = rate.multiply(hours);
            Quantity earned = exposure;
            Deposit deposit = deposits.get(resource);
            if (deposit != null) {
                var mined = deposit.extract(exposure);
                closingDeposits.put(resource, mined.state());
                Quantity debit = deposit.remaining().subtract(mined.state().remaining());
                if (!debit.equals(Quantity.ZERO)) {
                    debits.put(resource, debit);
                }
                earned = mined.work();
                if (earned.equals(Quantity.ZERO)) {
                    return;
                }
            }
            if (catalog.settlementOf(resource) == Settlement.CONTINUOUS) {
                beforePlayers.put(resource, earned);
                return;
            }

            Quantity total = earned.add(openingRemainder.getOrDefault(resource, Quantity.ZERO));
            Quantity whole = total.floor();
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
        return new Yield(beforePlayers, atBoundary, remainder, closingDeposits, debits);
    }
}
