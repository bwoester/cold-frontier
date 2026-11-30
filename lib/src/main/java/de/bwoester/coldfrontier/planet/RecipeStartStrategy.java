package de.bwoester.coldfrontier.planet;

import de.bwoester.coldfrontier.production.recipe.Recipe;
import de.bwoester.coldfrontier.resources.ResourceAmounts;

import java.util.Comparator;
import java.util.List;

/**
 * Orders eligible recipes competing for stock in the activation phase. The
 * colony still validates funding at each start as earlier recipes spend stock.
 * Strategies should order the same snapshot consistently so replay is reproducible.
 */
@FunctionalInterface
public interface RecipeStartStrategy {
    /**
     * Chooses the order in which the colony attempts prepaid starts.
     *
     * @param stock available stock before any recipe starts
     * @param candidates idle recipes with capacity and sufficient opening stock
     * @return each candidate ID exactly once, in attempt order
     */
    List<String> order(ResourceAmounts stock, List<Candidate> candidates);

    /**
     * Facts about an eligible recipe at the start of activation.
     *
     * @param id stable colony-local recipe ID
     * @param recipe inputs and outputs of a single unit
     * @param capacity current combined operations per game hour
     */
    record Candidate(String id, Recipe recipe, long capacity) {}

    /**
     * Uses ascending recipe ID to make the first allocation policy predictable.
     * If two recipes need the last unit of energy, the smaller ID gets the
     * first chance to spend it.
     *
     * @return the default ordering strategy
     */
    static RecipeStartStrategy stableIdOrder() {
        return (stock, candidates) -> candidates.stream().map(Candidate::id)
                .sorted(Comparator.naturalOrder()).toList();
    }
}
