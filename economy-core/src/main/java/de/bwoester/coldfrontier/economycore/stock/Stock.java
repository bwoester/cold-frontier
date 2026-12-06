package de.bwoester.coldfrontier.economycore.stock;

import de.bwoester.coldfrontier.economycore.catalog.ResourceCatalog.ResourceId;
import de.bwoester.coldfrontier.economycore.quantity.Quantity;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/** Spendable stock within one colony. */
public record Stock(Map<ResourceId, Quantity> balances) {
    public Stock {
        Map<ResourceId, Quantity> nonzero = new HashMap<>(Map.copyOf(balances));
        nonzero.values().removeIf(Quantity.ZERO::equals);
        balances = Map.copyOf(nonzero);
    }

    public Quantity available(ResourceId resource) {
        return balances.getOrDefault(resource, Quantity.ZERO);
    }

    public Stock credit(Map<ResourceId, Quantity> production) {
        if (production.isEmpty()) {
            return this;
        }
        Map<ResourceId, Quantity> updated = new HashMap<>(balances);
        production.forEach((resource, amount) -> updated.merge(resource, amount, Quantity::add));
        return new Stock(updated);
    }

    public Optional<Stock> charge(ResourceId resource, Quantity amount) {
        Quantity available = available(resource);
        if (available.compareTo(amount) < 0) {
            return Optional.empty();
        }
        Map<ResourceId, Quantity> updated = new HashMap<>(balances);
        updated.put(resource, available.subtract(amount));
        return Optional.of(new Stock(updated));
    }
}
