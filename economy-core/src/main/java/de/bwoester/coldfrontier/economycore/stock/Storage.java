package de.bwoester.coldfrontier.economycore.stock;

import de.bwoester.coldfrontier.economycore.catalog.ResourceCatalog;
import de.bwoester.coldfrontier.economycore.catalog.ResourceCatalog.ResourceId;
import de.bwoester.coldfrontier.economycore.catalog.ResourceCatalog.Settlement;
import de.bwoester.coldfrontier.economycore.quantity.Quantity;

import java.util.HashMap;
import java.util.Map;

/** Current operational capacity per limited resource. Absence means unlimited; an explicit zero closes the store. */
public record Storage(Map<ResourceId, Quantity> finite) {
    public static final Storage UNLIMITED = new Storage(Map.of());

    public Storage {
        finite = Map.copyOf(finite);
    }

    public boolean permitsFlow(ResourceId resource) {
        return !Quantity.ZERO.equals(finite.get(resource));
    }

    /** Apply all independently eligible contributions together, before reconciling shared stock. */
    public Storage change(Map<ResourceId, Quantity> removed, Map<ResourceId, Quantity> added) {
        if (removed.isEmpty() && added.isEmpty()) {
            return this;
        }
        var updated = new HashMap<>(finite);
        removed.forEach((id, amount) -> updated.put(id, limitedCapacity(updated, id).subtract(amount)));
        added.forEach((id, amount) -> updated.put(id, limitedCapacity(updated, id).add(amount)));
        return new Storage(updated);
    }

    private static Quantity limitedCapacity(Map<ResourceId, Quantity> limits, ResourceId id) {
        Quantity capacity = limits.get(id);
        if (capacity == null) {
            throw new IllegalArgumentException("Storage contributions require a limited resource: " + id.name());
        }
        return capacity;
    }

    /** Loss over the whole shared balance. Discrete stock can occupy only whole-unit spaces. */
    public Map<ResourceId, Quantity> excess(Stock stock, ResourceCatalog catalog) {
        var loss = new HashMap<ResourceId, Quantity>();
        finite.forEach((id, capacity) -> {
            Quantity fits = catalog.settlementOf(id) == Settlement.DISCRETE ? capacity.floor() : capacity;
            Quantity available = stock.available(id);
            if (available.compareTo(fits) > 0) {
                loss.put(id, available.subtract(fits));
            }
        });
        return Map.copyOf(loss);
    }
}
