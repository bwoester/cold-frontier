package de.bwoester.coldfrontier.planet;

import de.bwoester.coldfrontier.buildings.Building;
import de.bwoester.coldfrontier.production.recipe.Recipe;
import de.bwoester.coldfrontier.resources.ResourceType;
import de.bwoester.coldfrontier.time.GameTime;

import java.util.List;
import java.util.Map;

/**
 * The colony operating snapshot used to resume work at the correct rates and
 * preserve fractional carry across advances. The ledger holds stock balances
 * and the construction service holds work on the queued building.
 *
 * @param productionCarry uncredited production or consumption fractions by resource
 * @param upkeepCarry accrued fractional upkeep by resource, including resources with zero current rate
 * @param facilities completed facilities in stable ID order
 * @param recipes registered recipes and any funded operation in progress
 * @param recipeRates current operations per game hour per contributor or colony-wide
 * @param storageLimits current colony stock caps applied when crediting recipe output
 */
public record ColonyState(Map<ResourceType, GameTime> productionCarry, Map<ResourceType, GameTime> upkeepCarry,
                          List<Facility> facilities, List<RecipeWork> recipes,
                          Map<String, Long> recipeRates, Map<ResourceType, Long> storageLimits) {
    /**
     * Copies the snapshot collections so later phase changes cannot change this snapshot.
     */
    public ColonyState {
        productionCarry = Map.copyOf(productionCarry);
        upkeepCarry = Map.copyOf(upkeepCarry);
        facilities = List.copyOf(facilities);
        recipes = List.copyOf(recipes);
        recipeRates = Map.copyOf(recipeRates);
        storageLimits = Map.copyOf(storageLimits);
    }

    /**
     * Determines whether a completed facility contributes to future work.
     * Pending facilities await their first supply evaluation. Operating
     * facilities contribute capacity and accrue upkeep. Shut-down facilities
     * remain completed but cease contributing.
     */
    public enum Status {
        /** Construction is complete and supply evaluation is still pending. */
        PENDING_SUPPLY,
        /** The facility contributes its applicable operating and upkeep rates. */
        OPERATING,
        /** The facility remains completed and contributes no operating or upkeep rates. */
        SHUT_DOWN
    }

    /**
     * A completed building with its own identity and operating status.
     * Individual IDs let the strategy distinguish buildings of the same type.
     *
     * @param id stable colony-local ID
     * @param building facility type used to resolve rates
     * @param completedAt effective game time of construction completion
     * @param status current supply and operating status
     */
    public record Facility(long id, Building building, GameTime completedAt, Status status) {
        /**
         * Creates the updated facility record while preserving its identity and type.
         *
         * @param next status after the phase change
         * @return the updated facility record
         */
        public Facility withStatus(Status next) {
            return new Facility(id, building, completedAt, next);
        }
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
     */
    public record RecipeWork(String id, Recipe recipe, Building contributors, GameTime progress) {
        /**
         * Records a progress change without changing the recipe's configuration.
         *
         * @param next exact funded work, or {@code null} after a unit completes
         * @return the updated recipe work record
         */
        public RecipeWork withProgress(GameTime next) {
            return new RecipeWork(id, recipe, contributors, next);
        }
    }
}
