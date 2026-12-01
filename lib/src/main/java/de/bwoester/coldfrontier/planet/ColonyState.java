package de.bwoester.coldfrontier.planet;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import de.bwoester.coldfrontier.buildings.Building;
import de.bwoester.coldfrontier.production.recipe.Recipe;
import de.bwoester.coldfrontier.resources.ResourceType;
import de.bwoester.coldfrontier.time.GameTime;

import java.util.List;
import java.util.Map;

/**
 * The colony operating snapshot used to resume work at the correct rates and
 * preserve fractional carry across advances. The ledger holds stock balances
 * and the construction service holds work on the queued building. Storage
 * capacity is derived from these settled facility groups and building definitions.
 *
 * @param productionCarry unfinished output fractions by resource. Older snapshots may carry legacy energy demand
 * @param upkeepCarry accrued fractional upkeep by resource, including resources with zero current rate
 * @param facilities operating and shut-down counts with compact operating ages, by building type
 * @param recipes registered recipes and any funded operation in progress
 * @param recipeRates current operations per game hour per contributor or colony-wide
 */
@JsonIgnoreProperties("storageLimits")
public record ColonyState(Map<ResourceType, GameTime> productionCarry, Map<ResourceType, GameTime> upkeepCarry,
                          Map<Building, FacilityGroup> facilities, List<RecipeWork> recipes,
                          Map<String, Long> recipeRates) {
    /**
     * Copies the snapshot collections so later phase changes cannot change this snapshot.
     */
    public ColonyState {
        productionCarry = Map.copyOf(productionCarry);
        upkeepCarry = Map.copyOf(upkeepCarry);
        facilities = Map.copyOf(facilities);
        recipes = List.copyOf(recipes);
        recipeRates = Map.copyOf(recipeRates);
    }

    /**
     * A recipe's definition and saved work. A null progress
     * means a unit still needs funding. Zero progress means ingredients have
     * already been committed and work can begin as soon as capacity is available.
     *
     * @param id stable ID used to order recipes competing for stock
     * @param recipe inputs and outputs of a single unit
     * @param contributors facility type contributing capacity, or {@code null} for a colony-wide rate
     * @param progress exact funded work toward one operation, or {@code null}
     * @param shortageReported whether a shortage has been reported since the last successful start
     */
    public record RecipeWork(String id, Recipe recipe, Building contributors, GameTime progress,
                             boolean shortageReported) {
        /**
         * Creates recipe work with no open shortage episode.
         * @param id stable recipe identifier
         * @param recipe unit inputs and outputs
         * @param contributors facility type providing capacity, or {@code null}
         * @param progress exact funded work, or {@code null}
         */
        public RecipeWork(String id, Recipe recipe, Building contributors, GameTime progress) {
            this(id, recipe, contributors, progress, false);
        }

        /**
         * Records a progress change without changing the recipe's configuration.
         *
         * @param next exact funded work, or {@code null} after a unit completes
         * @return the updated recipe work record
         */
        public RecipeWork withProgress(GameTime next) {
            return new RecipeWork(id, recipe, contributors, next, shortageReported);
        }
    }
}
