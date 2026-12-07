package de.bwoester.coldfrontier.economycore.production;

import de.bwoester.coldfrontier.economycore.quantity.Quantity;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/** Total eligible capacity for one recipe in this colony. Present progress means the bill is paid. */
public record RecipePool(Recipe recipe, Quantity operationsPerHour, Optional<Quantity> fundedProgress) {
    public RecipePool {
        Objects.requireNonNull(recipe);
        Objects.requireNonNull(operationsPerHour);
        fundedProgress.ifPresent(progress -> {
            if (progress.compareTo(Quantity.of(1)) >= 0) {
                throw new IllegalArgumentException("Settled progress must be below one operation");
            }
        });
    }

    /** Pool contributions at founding in first-appearance funding order. Restores use the settled snapshot. */
    public static List<RecipePool> atOpening(List<RecipePool> contributions) {
        var pools = new LinkedHashMap<String, RecipePool>();
        for (RecipePool part : contributions) {
            if (part.fundedProgress.isPresent()) {
                throw new IllegalArgumentException("Opening capacity must be unfunded");
            }
            pools.merge(part.recipe.id(), part, (first, next) -> {
                if (!first.recipe.equals(next.recipe)) {
                    throw new IllegalArgumentException("Conflicting terms for recipe " + first.recipe.id());
                }
                return new RecipePool(first.recipe, first.operationsPerHour.add(next.operationsPerHour));
            });
        }
        return List.copyOf(pools.values());
    }

    public RecipePool(Recipe recipe, Quantity operationsPerHour) {
        this(recipe, operationsPerHour, Optional.empty());
    }
}
