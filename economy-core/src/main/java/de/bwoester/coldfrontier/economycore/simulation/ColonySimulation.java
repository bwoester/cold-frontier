package de.bwoester.coldfrontier.economycore.simulation;

import de.bwoester.coldfrontier.economycore.catalog.ResourceCatalog;
import de.bwoester.coldfrontier.economycore.catalog.ResourceCatalog.ResourceId;
import de.bwoester.coldfrontier.economycore.catalog.ResourceCatalog.Settlement;
import de.bwoester.coldfrontier.economycore.production.Extraction;
import de.bwoester.coldfrontier.economycore.quantity.Quantity;
import de.bwoester.coldfrontier.economycore.stock.Stock;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;

/** Stateless computation for one colony with sufficient storage and constant extraction rates. */
public final class ColonySimulation {
    /** Advances from the settled opening by the supplied elapsed duration. */
    public AdvanceResult advance(Snapshot opening, Duration elapsed, ResourceCatalog catalog,
                                 List<? extends EffectiveInput> inputs) {
        return advance(opening, opening.settledThrough.plus(elapsed), catalog, inputs);
    }

    /**
     * Settles all effective inputs in (opening.settledThrough, target]. List order decides ties
     * within the player phase. Same-time whole-unit credits and activation follow that phase.
     */
    public AdvanceResult advance(Snapshot opening, Instant target, ResourceCatalog catalog,
                                 List<? extends EffectiveInput> inputs) {
        if (target.isBefore(opening.settledThrough)) {
            throw new IllegalArgumentException("Target precedes the settled state");
        }
        opening.stock.balances().forEach((resource, amount) -> validateAmount(catalog, resource, amount));
        opening.remainder.keySet().forEach(resource -> {
            if (catalog.settlementOf(resource) != Settlement.DISCRETE) {
                throw new IllegalArgumentException("Only discrete extraction retains a remainder: " + resource);
            }
        });

        var boundaries = new TreeMap<Instant, Boundary>();
        boundaries.put(target, new Boundary());
        for (EffectiveInput input : List.copyOf(inputs)) {
            Instant time = input.effectiveAt();
            if (!time.isAfter(opening.settledThrough) || time.isAfter(target)) {
                throw new IllegalArgumentException("Input outside the advance window: " + time);
            }
            Boundary boundary = boundaries.computeIfAbsent(time, ignored -> new Boundary());
            switch (input) {
                case Purchase purchase -> {
                    validateAmount(catalog, purchase.paymentResource, purchase.totalPrice);
                    boundary.purchases.add(purchase);
                }
                case Activation activation -> boundary.activations.add(activation.group);
            }
        }

        var groups = new ArrayList<>(opening.extraction);
        var rates = new HashMap<>(Extraction.poolRates(catalog, groups));
        var remainder = opening.remainder;
        Map<ResourceId, Quantity> gross = new HashMap<>();
        List<PurchaseOutcome> outcomes = new ArrayList<>();
        Instant cursor = opening.settledThrough;
        Stock stock = opening.stock;
        for (var entry : boundaries.entrySet()) {
            Instant time = entry.getKey();
            Boundary boundary = entry.getValue();
            var yield = Extraction.settle(catalog, rates, remainder, Duration.between(cursor, time));
            stock = stock.credit(yield.beforePlayers());
            for (Purchase purchase : boundary.purchases) {
                Quantity available = stock.available(purchase.paymentResource);
                var chargedStock = stock.charge(purchase.paymentResource, purchase.totalPrice);
                boolean accepted = chargedStock.isPresent();
                outcomes.add(new PurchaseOutcome(purchase, available,
                        accepted ? purchase.totalPrice : Quantity.ZERO,
                        accepted ? Decision.ACCEPTED : Decision.INSUFFICIENT_STOCK));
                stock = chargedStock.orElse(stock);
            }
            stock = stock.credit(yield.atBoundary());
            yield.beforePlayers().forEach((id, amount) -> gross.merge(id, amount, Quantity::add));
            yield.atBoundary().forEach((id, amount) -> gross.merge(id, amount, Quantity::add));
            if (!boundary.activations.isEmpty()) {
                groups.addAll(boundary.activations);
                Extraction.poolRates(catalog, boundary.activations)
                        .forEach((id, rate) -> rates.merge(id, rate, Quantity::add));
            }
            remainder = yield.remainder();
            cursor = time;
        }
        return new AdvanceResult(new Snapshot(target, stock, groups, remainder), gross, outcomes);
    }

    private static final class Boundary {
        final List<Purchase> purchases = new ArrayList<>();
        final List<Extraction> activations = new ArrayList<>();
    }

    public sealed interface EffectiveInput permits Purchase, Activation {
        Instant effectiveAt();
    }

    /** An independently eligible extraction group starts operating at the effective instant. */
    public record Activation(Instant effectiveAt, Extraction group) implements EffectiveInput {
        public Activation {
            Objects.requireNonNull(effectiveAt);
            Objects.requireNonNull(group);
        }
    }

    private static void validateAmount(ResourceCatalog catalog, ResourceId resource, Quantity amount) {
        if (catalog.settlementOf(resource) == Settlement.DISCRETE && !amount.isWhole()) {
            throw new IllegalArgumentException("Discrete stock and charges must be whole: " + resource.name());
        }
    }

    /** Settled balances, operating groups and unfinished discrete extraction by resource. */
    public record Snapshot(Instant settledThrough, Stock stock, List<Extraction> extraction,
                           Map<ResourceId, Quantity> remainder) {
        public Snapshot(Instant settledThrough, Stock stock, List<Extraction> extraction) {
            this(settledThrough, stock, extraction, Map.of());
        }

        public Snapshot {
            Objects.requireNonNull(settledThrough);
            Objects.requireNonNull(stock);
            extraction = Extraction.coalesce(extraction);
            var fractions = new HashMap<>(Map.copyOf(remainder));
            fractions.values().removeIf(Quantity.ZERO::equals);
            if (fractions.values().stream().anyMatch(value -> value.compareTo(Quantity.of(1)) >= 0)) {
                throw new IllegalArgumentException("Extraction remainder must be less than one unit");
            }
            remainder = Map.copyOf(fractions);
        }
    }

    /** Otherwise eligible order with a whole item count and a quoted total price. */
    public record Purchase(String orderId, Instant effectiveAt, long units,
                           ResourceId paymentResource, Quantity totalPrice) implements EffectiveInput {
        public Purchase {
            Objects.requireNonNull(effectiveAt);
            Objects.requireNonNull(paymentResource);
            Objects.requireNonNull(totalPrice);
            if (orderId.isBlank() || units <= 0 || totalPrice.equals(Quantity.ZERO)) {
                throw new IllegalArgumentException("A purchase needs an order ID, positive count and positive price");
            }
        }
    }

    public enum Decision {
        ACCEPTED, INSUFFICIENT_STOCK
    }

    /** Stock visible before the charge and the quantity actually debited. */
    public record PurchaseOutcome(Purchase purchase, Quantity available, Quantity charged, Decision decision) {}

    /** Gross extraction and ordered purchase outcomes from this advance only. */
    public record AdvanceResult(Snapshot state, Map<ResourceId, Quantity> grossExtraction,
                                List<PurchaseOutcome> purchases) {
        public AdvanceResult {
            Objects.requireNonNull(state);
            grossExtraction = Map.copyOf(grossExtraction);
            purchases = List.copyOf(purchases);
        }
    }
}
