package de.bwoester.coldfrontier.acceptance;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.function.Consumer;

public final class SimulationSteps {
    private Consumer<Duration> advance;
    private long waterStorage;

    void useClock(Consumer<Duration> advance) {
        this.advance = advance;
    }

    long waterStorage() {
        return waterStorage;
    }

    @Given("water storage has capacity for {long} units")
    public void waterStorage(long capacity) {
        waterStorage = capacity;
    }

    @When("the simulation advances through minutes {string}")
    public void advanceMinutes(String checkpoints) {
        for (String checkpoint : checkpoints.split(",")) {
            advanceMinute(new BigDecimal(checkpoint.trim()));
        }
    }

    @When("the simulation advances to minute {bigdecimal}")
    public void advanceMinute(BigDecimal minute) {
        advance.accept(gameTime(minute.multiply(BigDecimal.valueOf(60))));
    }

    @When("the simulation advances through game seconds {string}")
    public void advanceSeconds(String checkpoints) {
        for (String checkpoint : checkpoints.split(",")) {
            advance.accept(gameTime(new BigDecimal(checkpoint.trim())));
        }
    }

    static Duration gameTime(BigDecimal seconds) {
        return Duration.ofNanos(seconds.movePointRight(9).longValueExact());
    }
}
