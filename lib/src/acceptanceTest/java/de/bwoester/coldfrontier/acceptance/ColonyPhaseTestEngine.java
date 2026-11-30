package de.bwoester.coldfrontier.acceptance;

import java.time.Duration;
import java.util.List;
import java.util.Map;

public interface ColonyPhaseTestEngine {
    record Facility(String type, boolean completed, long buildSeconds,
                    Map<String, Long> upkeep, Map<String, Long> production) {}

    record Audit(String kind, Duration time, String subject, Map<String, Long> amounts,
                 Map<String, Long> eligible) {}

    void initialize(Map<String, Long> stock, List<Facility> facilities);
    void registerRecipe(String id, long rate, Map<String, Long> inputs, Map<String, Long> outputs);
    void scheduleDrinkingWater(Duration time, long amount);
    void advanceTo(Duration time);
    long stock(String resource);
    long facilityCount(String type, String status);
    String upkeepCarry(String resource);
    String recipeProgress(String id);
    List<Audit> audit();
}
