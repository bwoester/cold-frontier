package de.bwoester.coldfrontier.production.recipe;

import de.bwoester.coldfrontier.resources.ResourceAmounts;
import de.bwoester.coldfrontier.resources.ResourceType;

import java.math.BigInteger;
import java.time.Duration;
import java.util.Map;
import java.util.OptionalDouble;
import java.util.OptionalLong;

/**
 * Defines a prepaid recipe, its processing rate and its output limits.
 * The event-driven economy uses this configuration to schedule shared
 * recipe work alongside other stock changes. The tick prototype also
 * uses it directly to withdraw ingredients, advance one funded operation
 * and credit its output to a prepared stock.
 */
public final class RecipeProcessing {
    private static final long WORK_PER_OPERATION = Duration.ofHours(1).toNanos();
    private static final BigInteger NANOS_PER_SECOND = BigInteger.valueOf(Duration.ofSeconds(1).toNanos());

    private final Recipe recipe;
    private final long operationsPerHour;
    private final Map<ResourceType, Long> storageLimits;

    /**
     * Prepares a recipe configuration that can be used by either coordinator.
     * Capacity and storage limits are validated before the recipe can spend stock.
     *
     * @param recipe inputs and outputs of one operation
     * @param operationsPerHour completed units per game hour at full capacity
     * @param storageLimits maximum stock for constrained output resources
     * @throws IllegalArgumentException if capacity or any storage limit is negative
     */
    public RecipeProcessing(Recipe recipe, long operationsPerHour,
                            Map<ResourceType, Long> storageLimits) {
        if (operationsPerHour < 0) {
            throw new IllegalArgumentException("Processing capacity must be nonnegative");
        }
        this.recipe = recipe;
        this.operationsPerHour = operationsPerHour;
        this.storageLimits = Map.copyOf(storageLimits);
        this.storageLimits.forEach((type, limit) -> {
            if (limit < 0) {
                throw new IllegalArgumentException("Invalid storage limit for " + type);
            }
        });
    }

    /**
     * Gets the recipe whose inputs fund each unit and whose outputs are
     * credited at completion.
     *
     * @return the configured inputs and outputs
     */
    public Recipe recipe() {
        return recipe;
    }

    /**
     * Gets the stock caps used when crediting output. Resources absent from
     * the map have no cap.
     *
     * @return immutable limits by constrained resource
     */
    public Map<ResourceType, Long> storageLimits() {
        return storageLimits;
    }

    /**
     * Gets the configured rate used by the scheduler to predict a funded
     * unit's completion time.
     *
     * @return operations per game hour at the configured capacity
     */
    public long operationsPerHour() {
        return operationsPerHour;
    }

    /**
     * Prepares the legacy tick processor from opening stock and funds its
     * first operation if capacity and ingredients are available.
     *
     * @param openingStock stock before the first recipe payment
     * @return stock and work after the initial funding attempt
     * @throws IllegalArgumentException if opening stock exceeds an output limit
     */
    public State initialize(ResourceAmounts openingStock) {
        storageLimits.forEach((type, limit) -> {
            if (openingStock.amountOf(type) > limit) {
                throw new IllegalArgumentException("Initial stock exceeds storage limit for " + type);
            }
        });
        return startIfSupplied(openingStock);
    }

    /**
     * Advances the legacy tick processor by the supplied interval. It spends
     * inputs at the start of each funded operation and credits each completion.
     * A unit that completes exactly at the closing boundary leaves the next
     * funding decision to {@link #startIfIdle(State)}.
     *
     * @param state current stock and funded work
     * @param tickDuration elapsed game time at the configured capacity
     * @return updated stock and work
     * @throws IllegalArgumentException if the interval is nonpositive
     */
    public State advanceTick(State state, Duration tickDuration) {
        if (tickDuration.isNegative() || tickDuration.isZero()) {
            throw new IllegalArgumentException("Tick duration must be positive");
        }
        // getNano() is the fraction of a second, including the full duration for subsecond ticks.
        BigInteger nanos = BigInteger.valueOf(tickDuration.getSeconds()).multiply(NANOS_PER_SECOND)
                .add(BigInteger.valueOf(tickDuration.getNano()));
        BigInteger availableWork = nanos.multiply(BigInteger.valueOf(operationsPerHour));

        // Capacity × tick nanoseconds represents an exact fraction of the work for one operation.
        State next = startIfIdle(state);
        while (next.completedWork().isPresent() && availableWork.signum() > 0) {
            long completedWork = next.completedWork().orElseThrow();
            BigInteger remainingWork = BigInteger.valueOf(WORK_PER_OPERATION - completedWork);
            if (availableWork.compareTo(remainingWork) < 0) {
                next = new State(next.stock(), OptionalLong.of(completedWork + availableWork.longValueExact()));
                break;
            }
            availableWork = availableWork.subtract(remainingWork);
            next = new State(next.stock().credit(recipe.outputs(), storageLimits), OptionalLong.empty());
            if (availableWork.signum() > 0) {
                next = startIfIdle(next);
            }
        }
        return next;
    }

    /**
     * Attempts to start an idle recipe using current stock. It withdraws all
     * inputs together and records zero progress only if the operation can start.
     *
     * @param state current stock and funded work
     * @return the updated state, or the existing state if an operation is already funded
     */
    public State startIfIdle(State state) {
        return state.completedWork().isPresent() ? state : startIfSupplied(state.stock());
    }

    private State startIfSupplied(ResourceAmounts stock) {
        if (operationsPerHour > 0) {
            var remainingStock = stock.withdraw(recipe.inputs());
            if (remainingStock.isPresent()) {
                return new State(remainingStock.orElseThrow(), OptionalLong.of(0));
            }
        }
        return new State(stock, OptionalLong.empty());
    }

    /**
     * The result of legacy tick processing, carried forward to the next tick.
     *
     * @param stock whole stock available after recipe payments and credits
     * @param completedWork work numerator for a funded operation, or empty if idle
     */
    public record State(ResourceAmounts stock, OptionalLong completedWork) {
        /**
         * Converts the work numerator to a progress fraction for display.
         *
         * @return the fraction completed, or empty if idle
         */
        public OptionalDouble progressFraction() {
            if (completedWork.isEmpty()) {
                return OptionalDouble.empty();
            }
            return OptionalDouble.of((double) completedWork.getAsLong() / WORK_PER_OPERATION);
        }
    }
}
