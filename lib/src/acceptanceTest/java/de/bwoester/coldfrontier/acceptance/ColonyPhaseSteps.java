package de.bwoester.coldfrontier.acceptance;

import de.bwoester.coldfrontier.planet.ColonyEvent;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.Map;
import java.util.ServiceLoader;
import java.util.TreeMap;

import static org.junit.jupiter.api.Assertions.assertEquals;

public final class ColonyPhaseSteps {
    private final ColonyPhaseTestEngine engine = ServiceLoader.load(ColonyPhaseTestEngine.class).findFirst().orElseThrow();

    @Given("the phase fixture has opening stock {string} and these facilities")
    public void prepare(String stock, DataTable table) {
        var facilities = table.asMaps().stream().map(row -> new ColonyPhaseTestEngine.Facility(
                row.get("type"), row.get("state").equals("operating"), Long.parseLong(row.get("build seconds")),
                amounts(row.get("upkeep/hour")), amounts(row.get("output/hour")),
                amounts(row.getOrDefault("storage", "-")))).toList();
        engine.initialize(amounts(stock), facilities);
    }

    @Given("recipe {string} processes {long} units per hour from {string} into {string}")
    public void recipe(String id, long rate, String inputs, String outputs) {
        engine.registerRecipe(id, rate, amounts(inputs), amounts(outputs));
    }

    @Given("residents need {long} water at phase second {long}")
    public void residentDemand(long amount, long second) {
        engine.scheduleDrinkingWater(Duration.ofSeconds(second), amount);
    }

    @When("the colony advances through game seconds {string}")
    public void advance(String seconds) {
        for (String second : seconds.split(",")) {
            engine.advanceTo(Duration.ofNanos(new BigDecimal(second.trim()).movePointRight(9).longValueExact()));
        }
    }

    @Then("phase stock contains {long} {word}")
    public void stock(long amount, String resource) {
        assertEquals(amount, engine.stock(resource), resource);
    }

    @Then("phase storage capacity is {long} {word}")
    public void storageCapacity(long capacity, String resource) {
        assertEquals(capacity, engine.storageCapacity(resource), resource);
    }

    @Then("phase colony has {long} {word} buildings of type {word}")
    public void facilityCount(long count, String status, String type) {
        assertEquals(count, engine.facilityCount(type, status));
    }

    @Then("phase upkeep retains {string} of {word}")
    public void fraction(String expected, String resource) {
        assertEquals(expected, engine.upkeepCarry(resource));
    }

    @Then("phase recipe {string} has progress {string}")
    public void progress(String id, String expected) {
        assertEquals(expected, engine.recipeProgress(id));
    }

    @Then("the colony phase audit is")
    public void audit(DataTable table) {
        var expected = table.asMaps().stream().map(row -> new SimulationAudit.Audit(
                row.get("kind"), Duration.ofSeconds(Long.parseLong(row.get("second"))),
                row.get("subject").equals("-") ? "" : row.get("subject"),
                amounts(row.get("amounts")), amounts(row.get("eligible")),
                amounts(row.getOrDefault("previous capacity", "-")),
                output(row.getOrDefault("produced/accepted/lost", "-")))).toList();
        assertEquals(expected, engine.audit());
    }

    private static Map<String, ColonyEvent.Output> output(String text) {
        var result = new TreeMap<String, ColonyEvent.Output>();
        if (!text.equals("-")) {
            for (String item : text.split(",")) {
                String[] field = item.trim().split("=");
                String[] quantities = field[1].split("/");
                result.put(field[0], new ColonyEvent.Output(Long.parseLong(quantities[0]),
                        Long.parseLong(quantities[1]), Long.parseLong(quantities[2])));
            }
        }
        return result;
    }

    private static Map<String, Long> amounts(String text) {
        var result = new TreeMap<String, Long>();
        if (!text.equals("-")) {
            for (String item : text.split(",")) {
                String[] field = item.trim().split("=");
                result.put(field[0], Long.parseLong(field[1]));
            }
        }
        return result;
    }
}
