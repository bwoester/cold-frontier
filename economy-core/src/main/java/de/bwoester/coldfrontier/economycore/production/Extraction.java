package de.bwoester.coldfrontier.economycore.production;

import de.bwoester.coldfrontier.economycore.catalog.ResourceCatalog;
import de.bwoester.coldfrontier.economycore.catalog.ResourceCatalog.ResourceId;
import de.bwoester.coldfrontier.economycore.catalog.ResourceCatalog.Settlement;
import de.bwoester.coldfrontier.economycore.quantity.Quantity;

import java.time.Duration;
import java.util.HashMap;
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

    public static Map<ResourceId, Quantity> poolContinuousRates(
            ResourceCatalog catalog, List<Extraction> groups) {
        Map<ResourceId, Quantity> rates = new HashMap<>();
        for (Extraction group : groups) {
            if (catalog.settlementOf(group.resource) != Settlement.CONTINUOUS) {
                throw new IllegalArgumentException("Discrete extraction is outside this increment: "
                        + group.resource.name());
            }
            Quantity rate = group.hourlyRatePerExtractor.multiply(Quantity.of(group.operatingCount));
            if (!rate.equals(Quantity.ZERO)) {
                rates.merge(group.resource, rate, Quantity::add);
            }
        }
        return Map.copyOf(rates);
    }

    public static Map<ResourceId, Quantity> earned(Map<ResourceId, Quantity> hourlyRates, Duration elapsed) {
        if (elapsed.isZero() || hourlyRates.isEmpty()) {
            return Map.of();
        }
        Quantity hours = Quantity.of(elapsed.getSeconds(), 3_600)
                .add(Quantity.of(elapsed.getNano(), 3_600_000_000_000L));
        Map<ResourceId, Quantity> production = new HashMap<>();
        hourlyRates.forEach((resource, rate) -> production.put(resource, rate.multiply(hours)));
        return Map.copyOf(production);
    }
}
