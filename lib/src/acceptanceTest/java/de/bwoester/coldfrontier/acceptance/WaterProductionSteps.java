package de.bwoester.coldfrontier.acceptance;

import de.bwoester.coldfrontier.planet.ColonyEvent;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalLong;
import java.util.ServiceLoader;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class WaterProductionSteps {
    private final WaterProcessingTestEngine engine = ServiceLoader.load(WaterProcessingTestEngine.class)
            .findFirst()
            .orElseThrow(() -> new IllegalStateException("No water processing acceptance adapter configured"));

    private long ice;
    private long energy;
    private OptionalLong energyStorage = OptionalLong.empty();
    private long water;
    private final SimulationSteps simulation;
    private long waterPerHour;
    private long icePerUnit;
    private long energyPerUnit;
    private Optional<WaterProcessingTestEngine.PowerPlantFixture> powerPlant = Optional.empty();

    public WaterProductionSteps(SimulationSteps simulation) {
        this.simulation = simulation;
    }

    @Given("a planet is prepared with {long} units of ice and {long} units of water before production starts")
    public void prepareStock(long initialIce, long initialWater) {
        ice = initialIce;
        water = initialWater;
    }

    @Given("its water plant produces {long} units of water per hour when fully supplied")
    public void setProductionRate(long rate) {
        waterPerHour = rate;
    }

    @Given("each unit of water requires {long} unit(s) of ice and {long} unit(s) of energy")
    public void setInputs(long ice, long energy) {
        icePerUnit = ice;
        energyPerUnit = energy;
    }

    @Given("the planet has {long} units of energy before production starts")
    public void setInitialEnergy(long initialEnergy) {
        energy = initialEnergy;
    }

    @Given("energy storage has capacity for {long} units")
    public void setEnergyStorage(long capacity) {
        energyStorage = OptionalLong.of(capacity);
    }

    @Given("no other processes change these stocks")
    public void useIsolatedColony() {
        // The fixture supplies only the buildings described by the scenario.
    }

    @Given("an operational power plant produces {long} units of energy per hour with {bigdecimal} units of retained energy production at minute 0")
    public void preparePowerPlant(long energyPerHour, BigDecimal retainedEnergy) {
        powerPlant = Optional.of(new WaterProcessingTestEngine.PowerPlantFixture(energyPerHour, retainedEnergy));
    }

    @Given("the simulation is initialized at minute 0")
    public void initialize() {
        long energyCapacity = energyStorage.orElseThrow(
                () -> new IllegalStateException("Water production scenario must specify energy storage capacity"));
        engine.initialize(new WaterProcessingTestEngine.WaterFixture(
                ice, energy, water, simulation.waterStorage(), energyCapacity,
                waterPerHour, icePerUnit, energyPerUnit, powerPlant));
    }

    @Then("at minute 0 the pool contains {long} units of ice and no water")
    public void checkOpeningStock(long remainingIce) {
        var state = engine.readState();
        assertEquals(remainingIce, state.ice(), "remaining ice");
        assertEquals(0, state.water(), "available water");
    }

    @Then("the water plant has taken {long} units of energy from the pool")
    public void checkEnergyConsumed(long consumed) {
        assertEquals(energy - consumed, engine.readState().energy(), "remaining energy");
    }

    @Then("^(?:the first|a) unit of water is in production$")
    public void checkInProgress() {
        assertTrue(engine.readState().unitInProgress(), "a unit of water is in progress");
    }

    @When("water production advances to minute {long}")
    public void advanceTo(long minute) {
        engine.advanceTo(Duration.ofMinutes(minute));
    }

    @When("water production advances to minute {long} and second {long}")
    public void advanceTo(long minute, long second) {
        engine.advanceTo(Duration.ofMinutes(minute).plusSeconds(second));
    }

    @Then("the pool contains {long} unit(s) of water, {long} unit(s) of ice and {long} unit(s) of energy")
    public void checkStocks(long water, long ice, long energy) {
        var state = engine.readState();
        assertEquals(water, state.water(), "available water");
        assertEquals(ice, state.ice(), "remaining ice");
        assertEquals(energy, state.energy(), "remaining energy");
    }

    @Then("the pool contains {long} unit(s) of water")
    public void checkWater(long available) {
        assertEquals(available, engine.readState().water(), "available water");
    }

    @When("water production advances through minutes {string}")
    public void advanceThrough(String checkpoints) {
        for (String checkpoint : checkpoints.split(",")) {
            advanceTo(Long.parseLong(checkpoint.trim()));
        }
    }

    @Then("the pool contains {long} units of water and no ice")
    public void checkWaterAndEmptyIceStock(long available) {
        var state = engine.readState();
        assertEquals(available, state.water(), "available water");
        assertEquals(0, state.ice(), "remaining ice");
    }

    @Then("a unit of water is in production with {double} progress")
    public void checkProgress(double expected) {
        var progress = engine.readState().progressFraction();
        assertTrue(progress.isPresent(), "a unit of water is in progress");
        assertEquals(expected, progress.getAsDouble(), 1e-12, "fraction completed");
    }

    @Then("the water plant is no longer producing")
    public void checkStopped() {
        assertFalse(engine.readState().unitInProgress(), "no unit of water is in progress");
    }

    @Then("the advance emits no events")
    public void noEvents() {
        assertEquals(List.of(), engine.latestAudit());
    }

    @Then("the advance emits no ingredient shortage for the water recipe")
    public void noRecipeShortage() {
        assertEquals(List.of(), recipeShortages(engine.latestAudit()));
    }

    @Then("the audit records exactly one water recipe shortage at minute {long} with both ice and energy missing")
    public void recipeShortageInHistory(long minute) {
        assertRecipeShortage(minute, engine.audit());
    }

    @Then("the advance emits exactly one water recipe shortage at minute {long} with both ice and energy missing")
    public void recipeShortageInAdvance(long minute) {
        assertRecipeShortage(minute, engine.latestAudit());
    }

    @Then("the advance prepays the final water unit at minute {long}")
    public void finalPrepayment(long minute) {
        var starts = engine.latestAudit().stream().filter(event -> event.kind().equals("RECIPE_STARTED")
                && event.subject().equals("water")).toList();
        assertEquals(new SimulationAudit.Audit("RECIPE_STARTED", Duration.ofMinutes(minute), "water",
                Map.of("ICE", icePerUnit, "ENERGY", energyPerUnit), Map.of()), starts.getLast());
    }

    @Then("the final water unit completes at minute {long}")
    public void finalCompletion(long minute) {
        var completion = new SimulationAudit.Audit("RECIPE_COMPLETED", Duration.ofMinutes(minute), "water",
                Map.of("WATER", 1L), Map.of(), Map.of(),
                Map.of("WATER", new ColonyEvent.Output(1, 1, 0)));
        assertEquals(completion, engine.latestAudit().getFirst());
    }

    private void assertRecipeShortage(long minute, List<SimulationAudit.Audit> events) {
        assertEquals(List.of(new SimulationAudit.Audit("RECIPE_SHORTFALL", Duration.ofMinutes(minute), "water",
                Map.of("ICE", icePerUnit, "ENERGY", energyPerUnit), Map.of("ICE", 0L, "ENERGY", 0L))),
                recipeShortages(events));
    }

    private static List<SimulationAudit.Audit> recipeShortages(List<SimulationAudit.Audit> events) {
        return events.stream().filter(event -> event.isRecipeShortfall("water")).toList();
    }
}
