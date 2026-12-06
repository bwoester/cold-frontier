package de.bwoester.coldfrontier.acceptance;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.Duration;
import java.util.ServiceLoader;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

public class ProductionProgressSteps {
    private final ExtractionTestEngine engine = ServiceLoader.load(ExtractionTestEngine.class)
            .findFirst()
            .orElseThrow(() -> new IllegalStateException("No extraction acceptance adapter configured"));
    private long initialIron;
    private long completedMines;
    private long ironPerHour;
    private long storageCapacity;
    private Duration startTime;
    private Duration completionTime;
    private Duration targetTime;
    private BigDecimal initialProgress;
    private ExtractionObservation beforeAdvance;
    private final SimulationSteps steps;

    public ProductionProgressSteps(SimulationSteps steps) {
        this.steps = steps;
    }

    private record ExtractionObservation(ExtractionTestEngine.IronState iron, ExtractionTestEngine.MineStatus mine) {}


    @Given("a colony has {long} units of iron and no other producing buildings")
    public void initialIron(long iron) {
        initialIron = iron;
    }

    @Given("a test mine produces iron at a constant rate of {long} units per hour while operational")
    public void extractionRate(long rate) {
        ironPerHour = rate;
    }

    @Given("iron storage has capacity for {long} units")
    public void storageCapacity(long capacity) {
        storageCapacity = capacity;
    }

    @Given("the simulation starts at minute {long}")
    public void startTime(long minute) {
        startTime = Duration.ofMinutes(minute);
    }

    @Given("production progress starts at {bigdecimal} units")
    public void initialProgress(BigDecimal iron) {
        initialProgress = iron;
    }

    @Given("^(?:the test mine requires no input resources for production|"
            + "no actions consume or transfer iron during the scenario|"
            + "all operating conditions remain satisfied throughout the scenario|"
            + "the test mines require no input resources|"
            + "all mines operate at their stated constant rates once completed|"
            + "no other processes consume, transfer or produce iron)$")
    public void isolatedExtraction() {
        // The mine fixture has no inputs, competing actions, or operating constraints.
    }

    @Given("the test mine is already completed and operational at minute {long}")
    public void completedMine(long minute) {
        assertEquals(startTime, Duration.ofMinutes(minute), "completed mine must be operational at the start");
        engine.startWithCompletedMines(mineFixture(), 1);
        steps.useClock(this::advanceTo);
    }

    @Given("the test mine is under construction with effective completion at minute {long}")
    public void mineUnderConstruction(long minute) {
        completionTime = Duration.ofMinutes(minute);
    }

    @Given("construction costs have already been paid")
    public void constructionCostsPaid() {
        // The in-progress fixture starts after payment.
    }

    @Given("construction completes at minute {long} without further resource consumption")
    public void constructionCompletion(long minute) {
        assertEquals(completionTime, Duration.ofMinutes(minute), "scheduled completion time");
        engine.startWithMineUnderConstruction(mineFixture(), 0, completionTime);
        steps.useClock(this::advanceTo);
    }

    @Given("a colony starts at minute {long} with {long} available iron and {bigdecimal} shared iron extraction progress")
    public void colonyStart(long minute, long iron, BigDecimal progress) {
        startTime(minute);
        initialIron(iron);
        initialProgress(progress);
    }

    @Given("the colony has {long} completed mines at minute {long}")
    public void completedMines(long mines, long minute) {
        assertEquals(startTime, Duration.ofMinutes(minute), "completed mines must be operational at the start");
        completedMines = mines;
    }

    @Given("each mine extracts {long} iron units per hour")
    public void pooledExtractionRate(long rate) {
        extractionRate(rate);
        engine.startWithCompletedMines(mineFixture(), completedMines);
        steps.useClock(this::advanceTo);
    }

    @Given("mine A is completed at minute {long} and extracts {long} iron units per hour")
    public void firstMineCompleted(long minute, long rate) {
        completedMines(1, minute);
        extractionRate(rate);
    }

    @Given("mine B is under construction and will extract {long} iron units per hour")
    public void secondMineUnderConstruction(long rate) {
        assertEquals(ironPerHour, rate, "both mines in the fixture use the same rate");
    }

    @Given("mine B completes at minute {long} with its costs already paid and no further construction consumption")
    public void secondMineCompletion(long minute) {
        engine.startWithMineUnderConstruction(mineFixture(), completedMines, Duration.ofMinutes(minute));
        steps.useClock(this::advanceTo);
    }

    private ExtractionTestEngine.MineFixture mineFixture() {
        return new ExtractionTestEngine.MineFixture(startTime, initialIron, initialProgress, ironPerHour, storageCapacity);
    }

    private void advanceTo(Duration time) {
        beforeAdvance = observe();
        targetTime = time;
        engine.advanceTo(time);
    }

    private ExtractionObservation observe() {
        return new ExtractionObservation(engine.readIron(), engine.readMineStatus(1));
    }

    @Then("the state is unchanged and the advance emits no events")
    public void verifyNoChange() {
        assertEquals(beforeAdvance, observe(), "extraction state");
        assertFalse(engine.latestAdvanceHasEffects(), "effects from this advance");
    }

    @Then("the colony has exactly {long} whole unit(s) of iron available")
    public void availableIron(long expected) {
        assertIron(targetTime, expected);
    }

    @Then("at minute {long} the colony has exactly {long} whole units of iron available")
    public void availableIron(long minute, long expected) {
        assertIron(Duration.ofMinutes(minute), expected);
    }

    private void assertIron(Duration expectedTime, long expected) {
        ExtractionTestEngine.IronState actual = engine.readIron();
        assertEquals(expectedTime, actual.gameTime(), "elapsed game time");
        assertEquals(expected, actual.available(), "available iron");
    }

    @Then("the colony retains shared iron extraction progress of {bigdecimal} iron units")
    public void retainedIron(BigDecimal expected) {
        assertEquals(ExtractionTestEngine.Ratio.fromDecimal(expected), engine.readIron().retained(),
                "retained iron");
    }

    @Then("the colony retains an exact iron extraction fraction of {biginteger}\\/{biginteger}")
    public void retainedIronRatio(BigInteger numerator, BigInteger denominator) {
        assertEquals(new ExtractionTestEngine.Ratio(numerator, denominator), engine.readIron().retained(),
                "retained iron");
    }

    @Then("the test mine is {string}")
    public void mineStatus(String status) {
        ExtractionTestEngine.MineStatus expected = switch (status) {
            case "under construction" -> ExtractionTestEngine.MineStatus.UNDER_CONSTRUCTION;
            case "operational" -> ExtractionTestEngine.MineStatus.OPERATIONAL;
            default -> throw new IllegalArgumentException("Unknown mine status: " + status);
        };
        assertEquals(expected, engine.readMineStatus(1), "mine status");
    }

    @Then("mine B is operational")
    public void secondMineOperational() {
        assertEquals(ExtractionTestEngine.MineStatus.OPERATIONAL, engine.readMineStatus(2), "mine B status");
    }
}
