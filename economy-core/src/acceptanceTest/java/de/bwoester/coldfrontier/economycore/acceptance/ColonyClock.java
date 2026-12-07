package de.bwoester.coldfrontier.economycore.acceptance;

import io.cucumber.java.en.When;
import java.time.Duration;
import java.util.function.Consumer;

/** Scenario-local observation step shared by the extraction and recipe fixtures. */
public class ColonyClock {
    private Consumer<Duration> observe;

    void observeWith(Consumer<Duration> observe) {
        this.observe = observe;
    }

    @When("the colony reaches minute {long}")
    @When("it reaches minute {long}")
    public void reachMinute(long minute) {
        observe.accept(Duration.ofMinutes(minute));
    }
}
