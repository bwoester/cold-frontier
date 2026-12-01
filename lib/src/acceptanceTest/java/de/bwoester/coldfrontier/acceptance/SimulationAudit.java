package de.bwoester.coldfrontier.acceptance;

import de.bwoester.coldfrontier.planet.ColonyEvent;

import java.time.Duration;
import java.util.List;
import java.util.Map;

public interface SimulationAudit {
    record Audit(String kind, Duration time, String subject, Map<String, Long> amounts,
                 Map<String, Long> eligible, Map<String, Long> previousCapacity,
                 Map<String, ColonyEvent.Output> output) {

        public Audit(String kind, Duration time, String subject, Map<String, Long> amounts,
                     Map<String, Long> eligible) {
            this(kind, time, subject, amounts, eligible, Map.of(), Map.of());
        }

        public boolean isRecipeShortfall(String recipe) {
            return kind.equals("RECIPE_SHORTFALL") && subject.equals(recipe);
        }
    }

    List<Audit> audit();

    List<Audit> latestAudit();
}
