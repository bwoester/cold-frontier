package de.bwoester.coldfrontier.economycore.acceptance;

import de.bwoester.coldfrontier.economycore.catalog.ResourceCatalog.ResourceId;
import de.bwoester.coldfrontier.economycore.production.Extraction;
import de.bwoester.coldfrontier.economycore.quantity.Quantity;
import de.bwoester.coldfrontier.economycore.simulation.ColonySimulation;
import de.bwoester.coldfrontier.economycore.simulation.ColonySimulation.*;
import de.bwoester.coldfrontier.economycore.simulation.Upkeep.*;
import de.bwoester.coldfrontier.economycore.simulation.Upkeep.Decision;
import de.bwoester.coldfrontier.economycore.stock.Stock;
import de.bwoester.coldfrontier.economycore.stock.Storage;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static de.bwoester.coldfrontier.economycore.acceptance.ColonyFixture.minute;
import static de.bwoester.coldfrontier.economycore.catalog.ResourceCatalog.*;
import static de.bwoester.coldfrontier.economycore.quantity.Quantity.ZERO;
import static de.bwoester.coldfrontier.economycore.quantity.Quantity.of;
import static de.bwoester.coldfrontier.economycore.simulation.Upkeep.Candidate.*;
import static org.junit.jupiter.api.Assertions.*;

public class UpkeepSteps {
    private final ColonyFixture colony;
    private Proposal scripted = Proposal.all(Map.of());
    private final List<Decision> decisions = new ArrayList<>();
    private ColonyFixture idle;
    private Instant attempt;
    private boolean recovering;

    public UpkeepSteps(ColonyClock clock, ColonyFixture colony) {
        this.colony = colony;
        clock.observeWith(time -> colony.advance(Instant.EPOCH.plus(time)));
        colony.simulation = new ColonySimulation(decision -> {
            decisions.add(decision);
            return scripted;
        });
    }

    private static BuildingType facility(String id, Map<ResourceId, Quantity> upkeep) {
        return new BuildingType(id, upkeep, List.of(), Map.of(), Map.of());
    }

    private void stock(long iron, long energy) {
        colony.initial = new Stock(Map.of(IRON, of(iron), ENERGY, of(energy)));
    }

    private void active(String... ids) {
        var expected = new HashMap<String, Long>();
        for (String type : ids) expected.merge(type, 1L, Long::sum);
        assertEquals(expected, colony.state.upkeep().operating());
    }

    private void iron(Quantity coverage, long stock) {
        assertEquals(coverage, colony.state.upkeep().paidCoverage().getOrDefault(IRON, ZERO));
        assertEquals(of(stock), colony.state.stock().available(IRON));
    }

    private List<Transition> events(ColonyFixture run) {
        return run.results.stream().flatMap(r -> r.upkeep().transitions().stream()).toList();
    }

    private Quantity paid(ColonyFixture run, ResourceId id) {
        return run.results.stream().map(r -> r.upkeep().continuousPaid().getOrDefault(id, ZERO))
                .reduce(ZERO, Quantity::add);
    }

    private void equivalent(ColonyFixture other) {
        assertEquals(colony.state, other.state);
        assertEquals(events(colony), events(other));
        assertEquals(paid(colony, ENERGY), paid(other, ENERGY));
        assertEquals(prepayments(colony), prepayments(other));
    }

    private Quantity prepayments(ColonyFixture run) {
        return run.results.stream().map(r -> r.upkeep().prepaid().getOrDefault(IRON, ZERO)).reduce(ZERO, Quantity::add);
    }

    private static Quantity exact(BigDecimal value) {
        return new Quantity(value.unscaledValue(), BigInteger.TEN.pow(value.scale()));
    }

    @Given("a facility needs 10 energy per hour and independent supply provides {long} energy per hour")
    public void continuous(long supply) {
        colony.facilities = List.of(facility("A", Map.of(ENERGY, of(10))).units(1));
        colony.groups = List.of(new Extraction(ENERGY, 1, of(supply)));
    }

    @Given("opening energy stock is {long} with no other claims")
    public void energyStock(long energy) { stock(0, energy); }

    @When("the colony evaluates operation at minute 0 and advances to minute {long}")
    @When("the colony reaches minute {long} without replenishment")
    public void advance(long time) { colony.advance(minute(time)); }

    @Then("the facility is {word} and energy stock is {bigdecimal}")
    public void state(String state, BigDecimal balance) {
        assertEquals(state.equals("active"), colony.state.upkeep().operating().containsKey("A"));
        assertEquals(exact(balance), colony.state.stock().available(ENERGY));
    }

    @Then("actual energy consumed by the facility is {bigdecimal}")
    @Then("actual energy consumed is {bigdecimal} with no arrears")
    public void actualEnergy(BigDecimal amount) { assertEquals(exact(amount), paid(colony, ENERGY)); }

    @Then("any shutdown takes effect at minute {word}")
    public void shutdownAt(String time) {
        var times = events(colony).stream().filter(e -> e.outcome() == Outcome.DISABLED).map(Transition::time).toList();
        assertEquals(time.equals("none") ? List.of() : List.of(new Time(minute(Long.parseLong(time)), ZERO)), times);
    }

    @Then("direct and subdivided advancement and repeated observations agree on those outcomes")
    @Then("direct and subdivided advancement agree on funding and shutdown times")
    @Then("repeated observations and settled restore do not duplicate payment or recovery")
    public void partition() {
        var end = colony.state.settledThrough();
        var direct = colony.fresh();
        direct.advance(end);
        equivalent(direct);
        var split = colony.fresh();
        split.advance(Instant.EPOCH.plusSeconds(end.getEpochSecond() / 2));
        var restored = split.restore();
        restored.advance(end);
        restored.checkRepeat();
        equivalent(restored);
    }

    @Given("two eligible facilities each require 1 discrete iron per hour")
    public void twoIron() {
        colony.facilities = List.of(facility("A", Map.of(IRON, of(1))).units(2));
    }

    @Given("opening iron stock is {long} with no paid coverage")
    public void ironStock(long amount) { stock(amount, 0); }

    @When("the colony settles opening operation")
    @When("the colony evaluates activation")
    @When("the colony settles upkeep at the effective boundary")
    public void open() { colony.open(); }

    @Then("both facilities operate with {long} spendable iron and {long} paid iron coverage")
    @Then("both operate with {long} spendable iron and {long} paid iron coverage")
    public void both(long balance, long coverage) { active("A", "A"); iron(of(coverage), balance); }

    @Then("both facilities are disabled with 0 spendable iron and 0 paid iron coverage")
    public void neither() { active(); iron(ZERO, 0); }

    @Then("no arrears or additional work arise from the failed renewal")
    public void failedRenewal() {
        var later = colony.restore();
        later.advance(minute(91));
        assertTrue(later.results.getLast().recipes().isEmpty());
        assertEquals(colony.state.stock(), later.state.stock());
        assertEquals(colony.state.upkeep().paidCoverage(), later.state.upkeep().paidCoverage());
        assertEquals(of(3), prepayments(later));
    }

    @Given("one iron has been prepaid at minute 0 with one further iron in stock")
    public void prepaidWithStock() { stock(2, 0); open(); iron(of(1), 1); }

    @Given("one iron has been prepaid at minute 0 with no further iron in stock")
    public void prepaidAlone() { stock(1, 0); open(); iron(of(1), 0); }

    @When("one facility is destroyed at minute {long}")
    @When("the facility is destroyed at minute {long}")
    public void destroy(long time) {
        colony.inputs.add(new Destruction(minute(time), Group.running("A"), 1));
        advance(time);
        idle = colony.restore();
    }

    @Then("paid iron coverage is {bigdecimal} and spendable iron is {long}")
    @Then("paid iron coverage is still {bigdecimal} and spendable iron is {long}")
    public void coverage(BigDecimal amount, long balance) { iron(exact(amount), balance); }

    @Then("the remaining facility operates with 1 paid iron coverage and 0 spendable iron")
    public void remaining() { active("A"); iron(of(1), 0); }

    @Given("a facility requires 2 discrete iron per hour")
    public void ironOnly() { colony.facilities = List.of(facility("A", Map.of(IRON, of(2))).units(1)); }

    @When("the colony reaches minute {long} with no applicable upkeep demand")
    public void idleUntil(long time) { advance(time); active(); }

    @When("an otherwise eligible replacement with the same upkeep activates at minute {long}")
    public void replace(long time) {
        // Replay the completion boundary with its dated input, from the last settled idle checkpoint.
        var input = new Completion(minute(time), facility("B", Map.of(IRON, of(2))));
        colony.inputs.add(input);
        idle.inputs.add(input);
        var replay = colony.fresh();
        replay.advance(minute(time));
        colony.state = replay.state;
        colony.results.clear();
        colony.results.addAll(replay.results);
    }

    @Then("it operates without another discrete debit")
    public void reused() { active("B"); iron(of(4, 5), 0); assertEquals(of(1), prepayments(colony)); }

    @Then("paid iron coverage is 0 and the replacement shuts down without arrears")
    public void replacementStops() { active(); iron(ZERO, 0); shutdownAt("84"); }

    @Then("restoring the settled idle state and applying the same replacement yields the same outcomes")
    public void idleRestore() { idle.advance(minute(84)); equivalent(idle); }

    @Given("a facility needs 2 discrete iron and 10 continuous energy per hour")
    public void mixed() { colony.facilities = List.of(facility("A", Map.of(IRON, of(2), ENERGY, of(10))).units(1)); }

    @Given("opening stock is 1 iron and {long} energy with no paid coverage or independent energy supply")
    @Given("opening stock is 1 iron and {long} energy with no paid coverage or other supply")
    public void mixedStock(long energy) { stock(1, energy); }

    @Then("the facility is disabled and the iron remains spendable")
    public void unsupported() { active(); iron(ZERO, 1); }

    @Then("no paid coverage or production has been created")
    public void nothingFunded() {
        assertTrue(colony.state.upkeep().paidCoverage().isEmpty());
        assertTrue(colony.results.getLast().recipes().isEmpty());
        assertTrue(colony.results.getLast().grossExtraction().isEmpty());
    }

    @Then("the facility operates with 1 paid iron coverage and 0 spendable iron")
    public void funded() { active("A"); iron(of(1), 0); }

    @Then("the facility shuts down with 0 energy and 0.8 paid iron coverage")
    public void stopped() {
        active(); iron(of(4, 5), 0);
        assertEquals(ZERO, colony.state.stock().available(ENERGY));
        assertEquals(Map.of(Group.waiting("A", new Time(minute(486))), 1L), colony.state.upkeep().groups());
    }

    @When("independent energy supply of {long} per hour begins at minute {long}")
    public void supply(long rate, long time) {
        colony.inputs.add(new Activation(minute(time), new Extraction(ENERGY, 1, of(rate))));
        advance(time);
    }

    @When("its scheduled automatic recovery is evaluated at that instant")
    public void retried() {
        assertEquals(List.of(new Transition(new Time(minute(486), ZERO), "A", Outcome.RECOVERED, 1)),
                colony.results.getLast().upkeep().transitions());
    }

    @Then("the facility operates with 0.8 paid iron coverage without another iron debit")
    public void recovered() { active("A"); iron(of(4, 5), 0); assertEquals(of(1), prepayments(colony)); }

    @Then("the facility shuts down on exhausted iron coverage")
    public void exhaustedIron() { active(); iron(ZERO, 0); }

    @Then("no further iron or energy upkeep accrues for the disabled facility")
    public void stoppedPaying() {
        var next = colony.restore();
        next.advance(minute(511));
        assertEquals(paid(colony, ENERGY), paid(next, ENERGY));
        assertEquals(prepayments(colony), prepayments(next));
    }

    @Given("A requires positive discrete iron upkeep, B positive discrete steel upkeep, and C both")
    public void competingBills() {
        var output = List.of(new Extraction(ICE, 1, of(1)));
        colony.facilities = List.of(facility("A", Map.of(IRON, of(1))).units(1),
                new BuildingType("B", Map.of(STEEL, of(1)), output, Map.of(), Map.of()).units(1),
                new BuildingType("C", Map.of(IRON, of(1), STEEL, of(1)), output, Map.of(), Map.of()).units(1));
    }

    @Given("there is 1 spendable iron and 0 steel with neither pool having paid coverage")
    public void onlyIron() { stock(1, 0); }

    @Given("the selection strategy returns a complete feasible result disabling B and C")
    public void chooseA() { scripted = Proposal.all(Map.of(incumbent("A"), 1L)); }

    @Then("the initial request for one iron and one steel fails without any new debit")
    public void atomic() {
        var boundary = decisions.getFirst();
        assertFalse(boundary.feasible().test(Proposal.all(Map.of(incumbent("A"), 1L, incumbent("B"), 1L, incumbent("C"), 1L))));
        assertEquals(of(1), boundary.stock().available(IRON));
        assertTrue(boundary.paidCoverage().isEmpty());
    }

    @Then("the strategy is invoked once")
    @Then("it returns in one invocation")
    public void once() { assertEquals(1, decisions.size()); }

    @Then("A remains active with 1 paid iron coverage and 0 spendable iron")
    public void retainedA() { funded(); }

    @Then("B and C provide no operating effects")
    public void noExtraction() { assertTrue(colony.state.extraction().isEmpty()); }

    @Then("no trial funding, elapsed operation or shutdown consequences occur before applying the selection")
    public void singleCommit() {
        assertEquals(Map.of(IRON, of(1)), colony.results.getLast().upkeep().prepaid());
        assertTrue(colony.results.getLast().recipes().isEmpty());
        assertEquals(List.of("B", "C"), events(colony).stream().map(Transition::type).toList());
        colony.checkRepeat();
    }

    @Given("an operating plant produces 20 energy per hour from independent supported inputs and needs 5 energy upkeep per hour")
    public void plant() {
        colony.singlePool(0, Map.of(WATER, of(1)), Map.of(ENERGY, of(20)));
        colony.groups = List.of(new Extraction(WATER, 1, of(1)));
    }

    @Given("two operating consumers each need 10 energy upkeep per hour and produce no energy")
    public void plantConsumers() {
        colony.facilities = List.of(new BuildingType("plant", Map.of(ENERGY, of(5)), List.of(), Map.of("A", of(1)), Map.of()).units(1),
                facility("consumer", Map.of(ENERGY, of(10))).units(2));
        stock(0, 5);
        open();
        active("plant", "consumer", "consumer");
    }

    @Given("energy stock is exhausted")
    public void exhaustPlant() {
        scripted = Proposal.all(Map.of(incumbent("plant"), 1L, incumbent("consumer"), 1L));
        attempt = minute(60);
    }

    @When("the strategy determines a complete feasible operating selection")
    public void assessPlant() { colony.advance(attempt); assertEquals(ZERO, colony.state.stock().available(ENERGY)); }

    @Then("actual supported energy supply covers the entire remaining upkeep rate")
    public void supportedPlant() {
        active("plant", "consumer");
        advance(120);
        var hour = colony.results.getLast();
        assertEquals(of(20), hour.recipes().get("A").produced().get(ENERGY));
        assertEquals(of(15), hour.upkeep().continuousPaid().get(ENERGY));
        assertEquals(of(5), hour.state().stock().available(ENERGY));
    }

    @Then("selecting only the plant for shutdown is not a valid result")
    public void losingPlant() {
        assertFalse(decisions.getFirst().feasible().test(Proposal.all(Map.of(incumbent("consumer"), 2L))));
    }

    @Then("no trial changes affect stock or operating state")
    public void pureTrials() {
        var state = colony.state;
        var boundary = decisions.getFirst();
        for (int i = 0; i < 2; i++) {
            assertTrue(boundary.feasible().test(Proposal.all(Map.of(incumbent("plant"), 1L, incumbent("consumer"), 1L))));
            assertFalse(boundary.feasible().test(Proposal.all(Map.of(incumbent("consumer"), 2L))));
        }
        colony.checkRepeat();
        assertEquals(state, colony.state);
    }

    @Given("^an active facility and an otherwise eligible (newly completed facility|due recovery candidate) each need 10 energy per hour$")
    public void candidate(String type) {
        recovering = type.equals("due recovery candidate");
        attempt = recovering ? minute(480) : minute(1);
    }

    @Given("independent supply is 10 energy per hour with empty stock")
    public void competition() {
        var consumer = facility("consumer", Map.of(ENERGY, of(10)));
        var source = new Extraction(ENERGY, 1, of(10));
        if (recovering) {
            colony.facilities = List.of(consumer.units(1));
            colony.inputs.add(new Completion(minute(1), consumer));
            colony.inputs.add(new Activation(minute(1), source));
        } else {
            colony.facilities = List.of(consumer.units(1));
            colony.groups = List.of(source);
            colony.inputs.add(new Completion(attempt, consumer));
        }
        colony.advance(attempt.minusNanos(1));
        active("consumer");
    }

    @Given("the configured valid strategy chooses to retain only the candidate")
    public void chooseNewcomer() {
        scripted = Proposal.all(Map.of(recovering ? due("consumer") : completion("consumer"), 1L));
    }

    @When("the colony settles the activation attempt")
    public void compete() { colony.advance(attempt); }

    @Then("the incumbent is disabled and the candidate becomes active at that effective time")
    public void swapped() {
        active("consumer");
        assertEquals(List.of(new Transition(new Time(attempt, ZERO), "consumer", Outcome.DISABLED, 1),
                new Transition(new Time(attempt, ZERO), "consumer", recovering ? Outcome.RECOVERED : Outcome.ACTIVATED, 1)),
                colony.results.getLast().upkeep().transitions());
    }

    @Then("no extra continuous payment or work is created by the boundary")
    public void noExtraPayment() {
        assertEquals(of(10, 3_600_000_000_000L), colony.results.getLast().upkeep().continuousPaid().get(ENERGY));
        assertTrue(colony.results.getLast().recipes().isEmpty());
        colony.checkRepeat();
    }

    @Then("the incumbent cannot automatically retry at that same instant")
    public void noImmediateRetry() {
        assertEquals(1L, colony.state.upkeep().groups().get(Group.waiting("consumer", new Time(attempt.plusSeconds(28800)))));
        colony.checkRepeat();
    }

    @Given("a disabled solar-powered pump and a disabled water-cooled generator are due at hour 8")
    public void disabledPair() {
        var pump = new BuildingType("pump", Map.of(ENERGY, of(1)), List.of(new Extraction(WATER, 1, of(1))),
                Map.of(), Map.of());
        var generator = new BuildingType("generator", Map.of(WATER, of(1)), List.of(new Extraction(ENERGY, 1, of(1))),
                Map.of(), Map.of());
        colony.storage = new Storage(Map.of(ENERGY, ZERO));
        colony.facilities = List.of(pump.units(1), generator.units(1));
        colony.open();
        var due = new Time(minute(480));
        assertEquals(Map.of(Group.waiting("pump", due), 1L, Group.waiting("generator", due), 1L),
                colony.state.upkeep().groups());
    }

    @When("solar supplies the pump and {int} water is delivered at that exact hour")
    public void retryWithCreditedWater(int water) {
        Instant due = minute(480);
        colony.inputs.add(new StorageChange(due, ENERGY, of(100), StoreTransition.ACTIVATION));
        colony.inputs.add(new Activation(due, new Extraction(ENERGY, 1, of(1))));
        if (water > 0) colony.inputs.add(new Delivery("water", due, Map.of(WATER, of(water))));
        scripted = new Proposal(Map.of(due("pump"), 1L), List.of(new Restart("pump", 1)));
        colony.advance(due);
    }

    @Then("the pump recovers and the generator is {word} at hour 8")
    public void simultaneousOutcome(String state) {
        if (state.equals("operating")) {
            active("pump", "generator");
            assertEquals(of(1), colony.state.stock().available(WATER));
            assertTrue(colony.state.upkeep().groups().keySet().stream().allMatch(Group::operating));
        } else {
            active("pump");
            assertEquals(Map.of(Group.waiting("generator", new Time(minute(960))), 1L,
                Group.running("pump"), 1L), colony.state.upkeep().groups());
            assertEquals(ZERO, colony.state.stock().available(WATER));
        }
        colony.checkRepeat();
    }

    @Then("at hour 16 both operate and the generator has recovered exactly once")
    public void generatorGetsNextRound() {
        var restored = colony.restore();
        restored.advance(minute(960));
        colony.advance(minute(960));
        equivalent(restored);
        active("pump", "generator");
        assertEquals(1, events(colony).stream().filter(e -> e.type().equals("generator")
                && e.outcome() == Outcome.RECOVERED).count());
    }
}
