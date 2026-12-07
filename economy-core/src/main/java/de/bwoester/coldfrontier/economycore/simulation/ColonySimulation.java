package de.bwoester.coldfrontier.economycore.simulation;

import de.bwoester.coldfrontier.economycore.catalog.ResourceCatalog;
import de.bwoester.coldfrontier.economycore.catalog.ResourceCatalog.ResourceId;
import de.bwoester.coldfrontier.economycore.catalog.ResourceCatalog.Settlement;
import de.bwoester.coldfrontier.economycore.production.Extraction;
import de.bwoester.coldfrontier.economycore.production.RecipePool;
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

/** Stateless computation for one colony with sufficient storage and piecewise constant rates. */
public final class ColonySimulation {
    /** Settles the initial funding phase, in first-appearance priority order across eligible recipe contributions. */
    public AdvanceResult open(Instant time, Stock stock, List<Extraction> groups,
                              List<RecipePool> contributions, ResourceCatalog catalog) {
        var pools = RecipePool.atOpening(contributions);
        var run = new SettlementRun(new Snapshot(time, stock, groups, Map.of(), pools), catalog);
        run.fund();
        return run.result(time);
    }

    /** Advances from the settled opening by the supplied elapsed duration. */
    public AdvanceResult advance(Snapshot opening, Duration elapsed, ResourceCatalog catalog,
                                 List<? extends EffectiveInput> inputs) {
        return advance(opening, opening.settledThrough.plus(elapsed), catalog, inputs);
    }

    /**
     * Settles all effective inputs in (opening.settledThrough, target]. List order decides ties
     * within the player phase. Whole-unit credits, independent receipts, capacity changes and recipe funding follow that phase.
     */
    public AdvanceResult advance(Snapshot opening, Instant target, ResourceCatalog catalog,
                                 List<? extends EffectiveInput> inputs) {
        if (target.isBefore(opening.settledThrough)) {
            throw new IllegalArgumentException("Target precedes the settled state");
        }
        var run = new SettlementRun(opening, catalog);
        run.requireSettledOpening();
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
                case Supply supply -> {
                    validateAmount(catalog, supply.resource, supply.amount);
                    boundary.receipts.merge(supply.resource, supply.amount, Quantity::add);
                }
                case Capacity capacity -> {
                    if (boundary.capacities.putIfAbsent(capacity.recipeId, capacity.operationsPerHour) != null) {
                        throw new IllegalArgumentException("Conflicting capacities for " + capacity.recipeId);
                    }
                }
            }
        }

        Instant cursor = opening.settledThrough;
        for (var entry : boundaries.entrySet()) {
            run.advance(Duration.between(cursor, entry.getKey()), entry.getValue());
            cursor = entry.getKey();
        }
        return run.result(target);
    }

    static final class Boundary {
        final List<Purchase> purchases = new ArrayList<>();
        final List<Extraction> activations = new ArrayList<>();
        final Map<ResourceId, Quantity> receipts = new HashMap<>();
        final Map<String, Quantity> capacities = new HashMap<>();
    }

    public sealed interface EffectiveInput permits Purchase, Activation, Capacity, Supply {
        Instant effectiveAt();
    }

    /** Independently available stock credited in earned-work settlement. */
    public record Supply(Instant effectiveAt, ResourceId resource, Quantity amount) implements EffectiveInput {
        public Supply {
            Objects.requireNonNull(effectiveAt);
            Objects.requireNonNull(resource);
            if (amount.equals(Quantity.ZERO)) {
                throw new IllegalArgumentException("A supply receipt must be positive");
            }
        }
    }

    /** New total eligible processing rate for an existing pool, effective for subsequent work. */
    public record Capacity(Instant effectiveAt, String recipeId, Quantity operationsPerHour) implements EffectiveInput {
        public Capacity {
            Objects.requireNonNull(effectiveAt);
            Objects.requireNonNull(recipeId);
            Objects.requireNonNull(operationsPerHour);
        }
    }

    /** An independently eligible extraction group starts operating at the effective instant. */
    public record Activation(Instant effectiveAt, Extraction group) implements EffectiveInput {
        public Activation {
            Objects.requireNonNull(effectiveAt);
            Objects.requireNonNull(group);
        }
    }

    static void validateAmount(ResourceCatalog catalog, ResourceId resource, Quantity amount) {
        if (catalog.settlementOf(resource) == Settlement.DISCRETE && !amount.isWhole()) {
            throw new IllegalArgumentException("Discrete stock and charges must be whole: " + resource.name());
        }
    }

    /** Settled balances, extraction carry and funded work. Pool order is the discrete funding priority. */
    public record Snapshot(Instant settledThrough, Stock stock, List<Extraction> extraction,
                           Map<ResourceId, Quantity> remainder, List<RecipePool> pools) {
        public Snapshot(Instant settledThrough, Stock stock, List<Extraction> extraction,
                        Map<ResourceId, Quantity> remainder) {
            this(settledThrough, stock, extraction, remainder, List.of());
        }

        public Snapshot(Instant settledThrough, Stock stock, List<Extraction> extraction) {
            this(settledThrough, stock, extraction, Map.of());
        }

        public Snapshot {
            Objects.requireNonNull(settledThrough);
            Objects.requireNonNull(stock);
            pools = List.copyOf(pools);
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

    /** Actual gross movements and whole completions per effective recipe during this call. */
    public record RecipeMovements(Map<ResourceId, Quantity> consumed, Map<ResourceId, Quantity> produced,
                                  Quantity completed) {
        public RecipeMovements {
            consumed = Map.copyOf(consumed);
            produced = Map.copyOf(produced);
            Objects.requireNonNull(completed);
        }
    }

    /** Only pools with movements or completions appear in recipes. */
    public record AdvanceResult(Snapshot state, Map<ResourceId, Quantity> grossExtraction,
                                List<PurchaseOutcome> purchases, Map<String, RecipeMovements> recipes,
                                Map<ResourceId, Quantity> grossSupply) {
        public AdvanceResult {
            Objects.requireNonNull(state);
            grossExtraction = Map.copyOf(grossExtraction);
            purchases = List.copyOf(purchases);
            recipes = Map.copyOf(recipes);
            grossSupply = Map.copyOf(grossSupply);
        }
    }
}
