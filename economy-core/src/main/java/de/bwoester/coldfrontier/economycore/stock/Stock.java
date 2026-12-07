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
        return charge(Map.of(resource, amount));
    }

    public boolean covers(Map<ResourceId, Quantity> bill) {
        return bill.entrySet().stream().allMatch(item -> available(item.getKey()).compareTo(item.getValue()) >= 0);
    }

    /** Commits the entire bill together, including the empty bill. */
    public Optional<Stock> charge(Map<ResourceId, Quantity> bill) {
        if (bill.isEmpty()) {
            return Optional.of(this);
        }
        if (!covers(bill)) {
            return Optional.empty();
        }
        Map<ResourceId, Quantity> updated = new HashMap<>(balances);
        bill.forEach((id, amount) -> updated.put(id, available(id).subtract(amount)));
        return Optional.of(new Stock(updated));
    }
}
