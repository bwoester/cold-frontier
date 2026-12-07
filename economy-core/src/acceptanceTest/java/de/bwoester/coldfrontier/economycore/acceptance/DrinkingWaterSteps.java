package de.bwoester.coldfrontier.economycore.acceptance;

import de.bwoester.coldfrontier.economycore.production.Extraction;
import de.bwoester.coldfrontier.economycore.quantity.Quantity;
import de.bwoester.coldfrontier.economycore.simulation.ColonySimulation.*;
import de.bwoester.coldfrontier.economycore.stock.Stock;
import de.bwoester.coldfrontier.economycore.stock.Storage;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.time.Instant;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

import static de.bwoester.coldfrontier.economycore.acceptance.ColonyFixture.minute;
import static de.bwoester.coldfrontier.economycore.catalog.ResourceCatalog.WATER;
import static de.bwoester.coldfrontier.economycore.quantity.Quantity.ZERO;
import static de.bwoester.coldfrontier.economycore.quantity.Quantity.of;
import static org.junit.jupiter.api.Assertions.*;

public class DrinkingWaterSteps {
    private final ColonyFixture colony;

    public DrinkingWaterSteps(ColonyClock clock, ColonyFixture colony) {
        this.colony = colony;
        clock.observeWith(time -> colony.advance(Instant.EPOCH.plus(time)));
    }

    @Given("{long} residents need 1 water per 50 residents per hour and have first claim on water")
    public void residents(long population) {
        colony.residents = new Residents(population);
    }

    @Given("an independent source supplies {long} water per hour continuously")
    public void supply(long hourly) {
        colony.groups = List.of(new Extraction(WATER, 1, of(hourly)));
    }

    @Given("water storage is sufficient and positive")
    public void storage() {
        colony.storage = new Storage(Map.of(WATER, of(10)));
    }

    @Given("no other process changes the water balance")
    public void noOtherProcess() {
        assertTrue(colony.pools.isEmpty() && colony.inputs.isEmpty());
    }

    @Given("the colony has {long} water at minute 0")
    public void stock(long amount) {
        colony.initial = new Stock(Map.of(WATER, of(amount)));
    }

    @Given("water stock is empty at minute 0")
    public void empty() {
        stock(0);
    }

    @When("the independent source increases to {long} water per hour at minute {long}")
    public void increase(long rate, long time) {
        var opening = colony.groups.getFirst();
        colony.inputs.add(new Shutdown(minute(time), opening));
        colony.inputs.add(new Activation(minute(time), new Extraction(WATER, 1, of(rate))));
        colony.advance(minute(time));
    }

    private static Quantity total(ColonyFixture run, Function<AdvanceResult, Quantity> measure) {
        return run.results.stream().map(measure).reduce(ZERO, Quantity::add);
    }

    private void balance(Quantity served, Quantity missed, Quantity stock) {
        assertEquals(served, total(colony, r -> r.drinkingWater().served()));
        assertEquals(missed, total(colony, r -> r.drinkingWater().unmet()));
        assertEquals(stock, colony.state.stock().available(WATER));
    }

    @Then("the residents have received 1 water and 0.5 water remains")
    public void initialDraw() {
        balance(of(1), ZERO, of(1, 2));
    }

    @Then("all 2 water demanded so far have been served and stock is empty")
    public void exhausted() {
        balance(of(2), ZERO, ZERO);
    }

    @Then("a shortfall begins at minute {long} for subsequent elapsed time")
    public void partial(long time) {
        assertEquals(minute(time), colony.state.settledThrough());
        assertEquals(of(2), colony.results.getLast().drinkingWater().servedPerHour());
    }

    @Then("residents have received 2.5 water in total and missed 0.5 water")
    public void shortage() {
        balance(of(5, 2), of(1, 2), ZERO);
    }

    @Then("residents have received 0.5 of the 1 water demanded so far")
    public void beforeRecovery() {
        balance(of(1, 2), of(1, 2), ZERO);
    }

    @Then("the shortage ends at minute {long} for subsequent elapsed time")
    public void recovered(long time) {
        assertEquals(minute(time), colony.state.settledThrough());
        assertEquals(of(4), colony.results.getLast().drinkingWater().servedPerHour());
    }

    @Then("residents have received 1.5 water in total and stock remains empty")
    public void afterRecovery() {
        balance(of(3, 2), of(1, 2), ZERO);
    }

    @Then("direct and restored observations agree across minute {long}")
    public void checkpoints(long at) {
        var boundary = minute(at);
        var end = colony.state.settledThrough();
        var split = colony.fresh();
        for (var time : List.of(boundary.minusNanos(1), boundary, boundary.plusNanos(1), end)) {
            split.advance(time);
            var direct = colony.fresh();
            direct.advance(time);
            assertEquals(direct.state, split.state);
            verifyWater(direct, time);
            verifyWater(split, time);
            split.checkRepeat();

            var restored = split.restore();
            restored.checkRepeat();
            restored.advance(end);
            assertEquals(colony.state, restored.state);
            verifyWater(restored, end);
        }
    }

    private void verifyWater(ColonyFixture run, Instant time) {
        // Integrate the two fixtures' source schedules independently of the settlement algorithm.
        long nanos = Duration.between(Instant.EPOCH, time).toNanos();
        long hour = Duration.ofHours(1).toNanos();
        Quantity opening = run.initial.available(WATER);
        boolean recovers = opening.equals(ZERO);
        Quantity demand = of(4 * nanos, hour);
        long afterIncrease = recovers ? Math.max(0L, nanos - hour / 4) : 0L;
        Quantity inflow = of(2 * nanos + 2 * afterIncrease, hour);
        Quantity available = opening.add(inflow);
        // In the recovery case the missed half unit cannot be reclaimed after minute 15.
        Quantity missed = recovers ? of(2 * Math.min(nanos, hour / 4), hour)
                : of(2 * Math.max(0L, nanos - hour / 2), hour);
        Quantity served = demand.subtract(missed);
        boolean covered = recovers ? nanos >= hour / 4 : nanos < hour / 2;
        assertEquals(inflow, total(run, r -> r.grossExtraction().getOrDefault(WATER, ZERO)));
        assertEquals(served, total(run, r -> r.drinkingWater().served()));
        assertEquals(missed, total(run, r -> r.drinkingWater().unmet()));
        assertEquals(available.subtract(served), run.state.stock().available(WATER));
        assertEquals(of(covered ? 4 : 2), run.results.getLast().drinkingWater().servedPerHour());
    }
}
