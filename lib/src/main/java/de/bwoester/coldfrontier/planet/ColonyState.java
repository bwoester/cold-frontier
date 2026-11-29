package de.bwoester.coldfrontier.planet;

import de.bwoester.coldfrontier.buildings.Building;
import de.bwoester.coldfrontier.production.recipe.Recipe;
import de.bwoester.coldfrontier.resources.ResourceType;
import de.bwoester.coldfrontier.time.GameTime;

import java.util.List;
import java.util.Map;

/** Saved operating state. A null recipe progress means the next operation is unfunded. */
public record ColonyState(Map<ResourceType, GameTime> productionCarry, Map<ResourceType, GameTime> upkeepCarry,
                          List<Facility> facilities, List<RecipeWork> recipes) {
    public ColonyState {
        productionCarry = Map.copyOf(productionCarry);
        upkeepCarry = Map.copyOf(upkeepCarry);
        facilities = List.copyOf(facilities);
        recipes = List.copyOf(recipes);
    }

    public enum Status { PENDING_SUPPLY, OPERATING, SHUT_DOWN }

    public record Facility(long id, Building building, Status status) {
        public Facility withStatus(Status next) {
            return new Facility(id, building, next);
        }
    }

    public record RecipeWork(String id, Recipe recipe, Map<ResourceType, Long> storageLimits,
                             Building contributors, long hourlyRate, GameTime progress) {
        public RecipeWork withProgress(GameTime next) {
            return new RecipeWork(id, recipe, storageLimits, contributors, hourlyRate, next);
        }
    }
}
