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
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/** Stateless computation for one colony with sufficient storage and constant extraction rates. */
public final class ColonySimulation {
    /** Advances from the settled opening by the supplied elapsed duration. */
    public AdvanceResult advance(Snapshot opening, Duration elapsed, ResourceCatalog catalog,
                                 List<Purchase> purchases) {
        return advance(opening, opening.settledThrough.plus(elapsed), catalog, purchases);
    }

    /**
     * Settles through the target time. The caller supplies all effective purchases in
     * (opening.settledThrough, target], with list order deciding ties within the player phase.
     * Production accrues through each purchase time before the charge is considered.
     */
    public AdvanceResult advance(Snapshot opening, Instant target, ResourceCatalog catalog,
                                 List<Purchase> purchases) {
        if (target.isBefore(opening.settledThrough)) {
            throw new IllegalArgumentException("Target precedes the settled state");
        }
        List<Purchase> inputs = List.copyOf(purchases);
        opening.stock.balances().forEach((resource, amount) -> validateAmount(catalog, resource, amount));
        for (Purchase purchase : inputs) {
            if (!purchase.effectiveAt.isAfter(opening.settledThrough) || purchase.effectiveAt.isAfter(target)) {
                throw new IllegalArgumentException("Purchase is outside the advance window: " + purchase.orderId);
            }
            validateAmount(catalog, purchase.paymentResource, purchase.totalPrice);
        }

        Map<ResourceId, Quantity> hourlyRates = Extraction.poolContinuousRates(catalog, opening.extraction);
        Map<ResourceId, Quantity> gross = new HashMap<>();
        List<PurchaseOutcome> outcomes = new ArrayList<>();
        Instant cursor = opening.settledThrough;
        Stock stock = opening.stock;
        for (Purchase purchase : inputs.stream().sorted(Comparator.comparing(Purchase::effectiveAt)).toList()) {
            stock = accrue(stock, hourlyRates, Duration.between(cursor, purchase.effectiveAt), gross);
            cursor = purchase.effectiveAt;

            Quantity available = stock.available(purchase.paymentResource);
            var chargedStock = stock.charge(purchase.paymentResource, purchase.totalPrice);
            boolean accepted = chargedStock.isPresent();
            outcomes.add(new PurchaseOutcome(purchase, available,
                    accepted ? purchase.totalPrice : Quantity.ZERO,
                    accepted ? Decision.ACCEPTED : Decision.INSUFFICIENT_STOCK));
            stock = chargedStock.orElse(stock);
        }
        stock = accrue(stock, hourlyRates, Duration.between(cursor, target), gross);
        return new AdvanceResult(new Snapshot(target, stock, opening.extraction), gross, outcomes);
    }

    private static Stock accrue(Stock stock, Map<ResourceId, Quantity> hourlyRates, Duration elapsed,
                                Map<ResourceId, Quantity> gross) {
        Map<ResourceId, Quantity> production = Extraction.earned(hourlyRates, elapsed);
        production.forEach((resource, earned) -> gross.merge(resource, earned, Quantity::add));
        return stock.credit(production);
    }

    private static void validateAmount(ResourceCatalog catalog, ResourceId resource, Quantity amount) {
        if (catalog.settlementOf(resource) == Settlement.DISCRETE && !amount.isWhole()) {
            throw new IllegalArgumentException("Discrete stock and charges must be whole: " + resource.name());
        }
    }

    /** Complete continuation state for the supported constant-rate advance. */
    public record Snapshot(Instant settledThrough, Stock stock, List<Extraction> extraction) {
        public Snapshot {
            Objects.requireNonNull(settledThrough);
            Objects.requireNonNull(stock);
            extraction = List.copyOf(extraction);
        }
    }

    /** Otherwise eligible order with a whole item count and a quoted total price. */
    public record Purchase(String orderId, Instant effectiveAt, long units,
                           ResourceId paymentResource, Quantity totalPrice) {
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
