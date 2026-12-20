package de.bwoester.coldfrontier.economycore.acceptance;

import de.bwoester.coldfrontier.economycore.production.Extraction;
import de.bwoester.coldfrontier.economycore.simulation.ColonySimulation;
import de.bwoester.coldfrontier.economycore.simulation.ColonySimulation.*;
import de.bwoester.coldfrontier.economycore.simulation.Upkeep.*;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.util.List;
import java.util.Map;

import static de.bwoester.coldfrontier.economycore.acceptance.ColonyFixture.minute;
import static de.bwoester.coldfrontier.economycore.catalog.ResourceCatalog.ENERGY;
import static de.bwoester.coldfrontier.economycore.quantity.Quantity.of;
import static de.bwoester.coldfrontier.economycore.simulation.Upkeep.Candidate.*;
import static de.bwoester.coldfrontier.economycore.simulation.Upkeep.Group.*;
import static org.junit.jupiter.api.Assertions.*;

public class BuildingGroupSteps {
    private final ColonyFixture colony;
    private static final Time A = new Time(minute(480)), B = new Time(minute(540));
    private long active, dueAtA;
    private ColonyFixture restored;

    public BuildingGroupSteps(ColonyFixture colony) {
        this.colony = colony;
    }

    private static Extraction power(long count) {
        return new Extraction(ENERGY, count, of(1));
    }

    @Given("1000 identical mines each need 1 energy per hour and only 880 can operate at opening")
    public void mines() {
        var mine = new BuildingType("mine", Map.of(ENERGY, of(1)), List.of(), Map.of(), Map.of());
        colony.facilities = List.of(mine.units(1000));
        colony.groups = List.of(power(880));
        colony.simulation = new ColonySimulation(decision -> {
            if (decision.time().equals(new Time(minute(0)))) return Proposal.all(Map.of(incumbent("mine"), 880L));
            if (decision.time().equals(new Time(minute(60)))) return Proposal.all(Map.of(incumbent("mine"), 800L));
            assertEquals(A, decision.time());
            assertEquals(Map.of(incumbent("mine"), active, due("mine"), dueAtA), decision.candidates());
            return Proposal.all(Map.of(incumbent("mine"), active, due("mine"), 50L));
        });
        colony.open();
        assertEquals(Map.of(running("mine"), 880L, waiting("mine", A), 120L), colony.state.upkeep().groups());
    }

    @Given("the supply falls to 800 per hour at hour 1")
    public void cut() {
        colony.inputs.add(new Shutdown(minute(60), power(80)));
        colony.advance(minute(60));
    }

    @Then("{long} mines operate, {long} retry at hour 8 and 80 retry at hour 9")
    public void check(long runningCount, long first) {
        active = runningCount;
        dueAtA = first;
        assertEquals(Map.of(running("mine"), active, waiting("mine", A), first, waiting("mine", B), 80L),
                colony.state.upkeep().groups());
    }

    @When("^one (operating|due at hour 8) mine is destroyed at hour 2 and supply matches remaining operation$")
    public void destroy(String target) {
        boolean operating = target.equals("operating");
        colony.inputs.add(new Destruction(minute(120), operating ? running("mine") : waiting("mine", A), 1));
        if (operating) colony.inputs.add(new Shutdown(minute(120), power(1)));
        colony.advance(minute(120));
    }

    @When("supply for 50 additional mines arrives at hour 8 and the strategy restarts that many")
    public void recover() {
        colony.inputs.add(new Activation(A.instant(), power(50)));
        restored = colony.restore();
        colony.advance(A.instant());
    }

    @Then("{long} mines operate, 80 retry at hour 9 and {long} retry at hour 16")
    public void result(long runningCount, long failed) {
        assertEquals(Map.of(running("mine"), runningCount, waiting("mine", B), 80L,
                waiting("mine", new Time(minute(960))), failed), colony.state.upkeep().groups());
        var upkeep = colony.results.getLast().upkeep();
        assertEquals(Map.of(ENERGY, of(6 * active)), upkeep.continuousPaid());
        assertEquals(List.of(new Transition(A, "mine", Outcome.RETRY_FAILED, failed),
                new Transition(A, "mine", Outcome.RECOVERED, 50)), upkeep.transitions());
    }

    @Then("restoring before the first retry gives the same payments and outcomes")
    public void replay() {
        restored.advance(A.instant());
        assertEquals(colony.results.getLast(), restored.results.getLast());
        var direct = colony.fresh();
        direct.advance(A.instant());
        assertEquals(colony.state, direct.state);
        assertEquals(Map.of(ENERGY, of(880 + 800 + 6 * active)), direct.results.getLast().upkeep().continuousPaid());
        assertEquals(colony.results.stream().flatMap(r -> r.upkeep().transitions().stream()).toList(),
                direct.results.stream().flatMap(r -> r.upkeep().transitions().stream()).toList());
    }
}
