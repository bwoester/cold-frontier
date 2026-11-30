package de.bwoester.coldfrontier.acceptance;

import de.bwoester.coldfrontier.acceptance.PooledProcessingTestEngine.Progress;
import de.bwoester.coldfrontier.acceptance.SimulationAudit.Audit;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.ServiceLoader;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public final class PooledProcessingSteps {
    private final PooledProcessingTestEngine engine =
            ServiceLoader.load(PooledProcessingTestEngine.class).findFirst().orElseThrow();
    private final SimulationSteps simulation;
    private final Map<Duration, PooledProcessingTestEngine.Credit> credits = new LinkedHashMap<>();
    private Optional<Duration> completion = Optional.empty();
    private long plants;
    private long rate;
    private long upkeep;
    private long water;
    private long ice;
    private long energy;
    private long icePerUnit;
    private long energyPerUnit;

    public PooledProcessingSteps(SimulationSteps simulation) {
        this.simulation = simulation;
    }

    @Given("a colony starts at minute 0 with {long} water and no processing in progress")
    public void prepareWater(long water) {
        this.water = water;
    }

    @Given("the water recipe requires {long} ice and {long} energy per whole unit of water")
    public void recipe(long ice, long energy) {
        icePerUnit = ice;
        energyPerUnit = energy;
    }

    @Given("each plant contributes its stated capacity while operational")
    @Given("only the stated water production, construction, upkeep and shutdowns can change stocks or capacity")
    public void isolatedProcessing() {
        // Only the facilities and stock changes declared in the scenario are prepared.
    }

    @Given("the colony has {long} water plants each capable of {long} water units per hour")
    @Given("the colony has {long} water plants completed at minute 0 each capable of {long} water units per hour")
    public void plants(long count, long rate) {
        plants = count;
        this.rate = rate;
    }

    @Given("those plants are completed at minute 0")
    public void plantsAreCompleted() {
        // The prepared plant count is operating at opening.
    }

    @Given("water plant A is completed at minute 0 and capable of {long} water units per hour")
    public void plantA(long rate) {
        plants(1, rate);
    }

    @Given("water plant B is under construction and capable of {long} water units per hour once completed")
    public void sameRecipeCapacity(long rate) {
        assertEquals(this.rate, rate, "the fixture uses equivalent plants");
    }

    @Given("plant B completes at minute {long} with its costs already paid and no further construction consumption")
    public void plantBCompletesAtMinute(long minute) {
        completion = Optional.of(Duration.ofMinutes(minute));
    }

    @Given("another plant completes at game second {long} with its costs already paid")
    public void plantCompletesAtSecond(long second) {
        completion = Optional.of(Duration.ofSeconds(second));
    }

    @Given("the colony has {long} operational water plant(s) at game second 0")
    public void operatingPlants(long plants) {
        this.plants = plants;
    }

    @Given("each plant can process {long} water units per hour and requires {long} energy per hour as fixed upkeep")
    public void upkeep(long rate, long upkeep) {
        this.rate = rate;
        this.upkeep = upkeep;
    }

    @Given("the pool contains {long} ice and {long} energy before processing starts")
    public void prepareStock(long ice, long energy) {
        this.ice = ice;
        this.energy = energy;
    }

    @Given("the colony receives {long} ice and {long} energy at game second {bigdecimal}")
    public void scheduleCredit(long ice, long energy, BigDecimal second) {
        credits.put(SimulationSteps.gameTime(second), new PooledProcessingTestEngine.Credit(ice, energy));
    }

    @When("water processing starts at minute 0")
    @When("water processing attempts to start at minute 0")
    public void start() {
        simulation.useClock(engine::advanceTo);
        engine.initialize(new PooledProcessingTestEngine.Fixture(plants, rate, upkeep, completion,
                simulation.waterStorage(), water, ice, energy, icePerUnit, energyPerUnit, Map.copyOf(credits)));
    }

    @Then("the pool contains {long} ice and {long} energy")
    @Then("the pool still contains {long} ice and {long} energy")
    public void stock(long ice, long energy) {
        var state = engine.readState();
        assertEquals(ice, state.ice(), "ice stock");
        assertEquals(energy, state.energy(), "energy stock");
    }

    @Then("exactly {long} whole water unit(s) is/are available")
    public void water(long water) {
        assertEquals(water, engine.readState().water(), "water stock");
    }

    @Then("shared processing progress is {word} water units")
    public void progress(String expected) {
        String[] ratio = expected.split("/", 2);
        var numerator = new BigDecimal(ratio[0]);
        var denominator = ratio.length == 2 ? new BigDecimal(ratio[1]) : BigDecimal.ONE;
        assertProgress(numerator, denominator, engine.readState().fundedProgress().orElse(Progress.ZERO));
    }

    @Then("the second water unit has started with progress of {bigdecimal} water units")
    public void secondUnit(BigDecimal progress) {
        assertProgress(progress, BigDecimal.ONE, engine.readState().fundedProgress().orElseThrow());
        assertEquals(2, starts().size(), "number of funded units");
    }

    private static void assertProgress(BigDecimal numerator, BigDecimal denominator, Progress actual) {
        var expectedProduct = numerator.multiply(new BigDecimal(actual.denominator()));
        var actualProduct = denominator.multiply(new BigDecimal(actual.numerator()));
        assertTrue(expectedProduct.compareTo(actualProduct) == 0,
                () -> "Expected progress " + numerator + "/" + denominator
                        + " but was " + actual.numerator() + "/" + actual.denominator());
    }

    @Then("water processing is {string}")
    public void status(String status) {
        var state = engine.readState();
        switch (status) {
            case "running" -> {
                assertTrue(state.fundedProgress().isPresent(), "a unit has been prepaid");
                assertTrue(state.capacity() > 0, "positive operating capacity");
            }
            case "waiting for ingredients" -> {
                assertTrue(state.fundedProgress().isEmpty(), "no unit has been prepaid");
                assertTrue(state.capacity() > 0, "positive operating capacity");
                // The observed pool is eligible stock in these isolated fixtures.
                assertTrue(state.ice() < icePerUnit || state.energy() < energyPerUnit,
                        () -> "Expected insufficient ingredients with " + state.ice() + " ice and "
                                + state.energy() + " energy eligible");
            }
            case "paused without capacity" -> {
                assertTrue(state.fundedProgress().isPresent(), "the prepaid unit is retained");
                assertEquals(0, state.capacity(), "no operating capacity");
                assertEquals(List.of(), shortages(engine.audit()), "no ingredient shortage");
            }
            default -> throw new IllegalArgumentException("Unknown processing status: " + status);
        }
    }

    @Then("plant B is operational")
    public void completedPlant() {
        operating(2);
    }

    @Then("exactly {long} plant(s) (has )shut down")
    public void shutDown(long count) {
        assertEquals(count, engine.readState().shutDown(), "shut-down plants");
    }

    @Then("exactly {long} plant(s) remain(s) operational")
    public void operating(long count) {
        assertEquals(count, engine.readState().operating(), "operating plants");
    }

    @Then("exactly {long} ice and {long} energy have been taken for processing in total")
    public void withdrawal(long ice, long energy) {
        var starts = starts();
        assertEquals(ice, starts.stream().mapToLong(event -> event.amounts().get("ICE")).sum(), "ice prepaid");
        assertEquals(energy, starts.stream().mapToLong(event -> event.amounts().get("ENERGY")).sum(), "energy prepaid");
    }

    @Then("no ingredients have been taken for processing")
    public void noWithdrawal() {
        assertEquals(List.of(), starts(), "recipe starts");
    }

    @Then("the operation reports one recipe shortage at game second {bigdecimal} with {long} ice and {long} energy eligible")
    public void latestShortage(BigDecimal second, long ice, long energy) {
        assertEquals(List.of(expectedShortage(second, ice, energy)), shortages(engine.latestAudit()));
    }

    @Then("the operation reports no recipe shortage")
    public void noShortage() {
        assertEquals(List.of(), shortages(engine.latestAudit()));
    }

    @Then("the first recipe shortage still records game second 0 with {long} ice and {long} energy eligible")
    public void firstShortage(long ice, long energy) {
        assertEquals(expectedShortage(BigDecimal.ZERO, ice, energy), shortages(engine.audit()).getFirst());
    }

    @Then("the audit contains exactly {int} water recipe shortage events")
    public void shortageCount(int count) {
        assertEquals(count, shortages(engine.audit()).size());
    }

    private Audit expectedShortage(BigDecimal second, long ice, long energy) {
        return new Audit("RECIPE_SHORTFALL", SimulationSteps.gameTime(second), "water",
                Map.of("ICE", icePerUnit, "ENERGY", energyPerUnit), Map.of("ICE", ice, "ENERGY", energy));
    }

    private List<Audit> starts() {
        return engine.audit().stream().filter(event -> event.kind().equals("RECIPE_STARTED")
                && event.subject().equals("water")).toList();
    }

    private static List<Audit> shortages(List<Audit> events) {
        return events.stream().filter(event -> event.isRecipeShortfall("water")).toList();
    }
}
