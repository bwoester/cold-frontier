package de.bwoester.coldfrontier.economycore.acceptance;

import de.bwoester.coldfrontier.economycore.catalog.ResourceCatalog.ResourceId;
import de.bwoester.coldfrontier.economycore.production.Extraction;
import de.bwoester.coldfrontier.economycore.production.Recipe;
import de.bwoester.coldfrontier.economycore.production.RecipePool;
import de.bwoester.coldfrontier.economycore.quantity.Quantity;
import de.bwoester.coldfrontier.economycore.simulation.ColonySimulation;
import de.bwoester.coldfrontier.economycore.simulation.ColonySimulation.*;
import de.bwoester.coldfrontier.economycore.simulation.Upkeep;
import de.bwoester.coldfrontier.economycore.simulation.Upkeep.BuildingType;
import de.bwoester.coldfrontier.economycore.simulation.Upkeep.Proposal;
import de.bwoester.coldfrontier.economycore.stock.Stock;
import io.cucumber.java.ParameterType;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

import static de.bwoester.coldfrontier.economycore.acceptance.ColonyFixture.*;
import static de.bwoester.coldfrontier.economycore.catalog.ResourceCatalog.*;
import static de.bwoester.coldfrontier.economycore.quantity.Quantity.*;
import static de.bwoester.coldfrontier.economycore.simulation.Upkeep.Candidate.*;
import static org.junit.jupiter.api.Assertions.*;

public class AllocationSteps {
    private final ColonyFixture colony;
    private ColonyFixture split;
    private Upkeep.Selection selection = decision -> fail("Unexpected upkeep shortage");
    private Upkeep.Decision boundary;
    private Upkeep.Trial trial;
    private Snapshot committed;

    public AllocationSteps(ColonyFixture colony) {
        this.colony = colony;
        colony.pools = new ArrayList<>();
        colony.facilities = new ArrayList<>();
    }

    @ParameterType("[0-9]+(?:/[0-9]+)?")
    public Quantity ratio(String value) {
        String[] parts = value.split("/");
        return of(Long.parseLong(parts[0]), parts.length == 1 ? 1 : Long.parseLong(parts[1]));
    }

    private void recipe(String name, Map<ResourceId, Quantity> inputs, ResourceId output, long capacity) {
        colony.modes.put(output, Settlement.CONTINUOUS);
        colony.pools.add(new RecipePool(new Recipe(name, inputs, Map.of(output, of(1))), of(capacity)));
    }

    private void contributor(String building, String recipe, long capacity) {
        colony.facilities.add(new BuildingType(building, Map.of(), List.of(), Map.of(recipe, of(capacity)), Map.of()).units(1));
    }

    private static Quantity total(ColonyFixture fixture, Function<AdvanceResult, Quantity> amount) {
        return fixture.results.stream().map(amount).reduce(ZERO, Quantity::add);
    }

    @Given("independent supply of 5 energy per hour and fixed upkeep of 2 energy per hour")
    public void directClaim() {
        supply(5);
        colony.facilities.add(new BuildingType("service", Map.of(ENERGY, of(2)), List.of(), Map.of(), Map.of()).units(1));
    }

    @Given("two pools need 4 and 2 energy per hour respectively at full capacity")
    public void pair() {
        recipe("A", Map.of(ENERGY, of(1)), id("a"), 4);
        recipe("B", Map.of(ENERGY, of(1)), id("b"), 2);
    }

    @When("the colony advances one hour")
    public void hour() {
        colony.advance(minute(60));
    }

    @Then("fixed upkeep has consumed 2 energy")
    public void paid() {
        assertEquals(of(2), colony.results.getLast().upkeep().continuousPaid().get(ENERGY));
    }

    @Then("both pools have worked at half capacity, consuming 2 and 1 energy respectively")
    public void half() {
        assertEquals(of(2), colony.total("A").consumed().get(ENERGY));
        assertEquals(of(1), colony.total("B").consumed().get(ENERGY));
        assertEquals(of(2), colony.total("A").completed());
        assertEquals(of(1), colony.total("B").completed());
    }

    @Then("the energy store is empty")
    public void empty() {
        assertEquals(ZERO, colony.state.stock().available(ENERGY));
    }

    @Given("independent supplies of 30 energy and 10 water per hour")
    public void supplies() {
        colony.groups = List.of(new Extraction(ENERGY, 1, of(30)), new Extraction(WATER, 1, of(10)));
    }

    @Given("the full hourly input requirements are")
    public void inputs(List<Map<String, String>> table) {
        for (var row : table) {
            var amounts = new HashMap<ResourceId, Quantity>();
            for (var input : List.of(ENERGY, WATER)) {
                var amount = ratio(row.get(input.name()));
                if (!amount.equals(ZERO)) amounts.put(input, amount);
            }
            recipe(row.get("pool"), amounts, id(row.get("pool")), 1);
        }
    }

    @Then("A and B have worked at {ratio} capacity and C at {ratio} capacity")
    public void allocation(Quantity first, Quantity last) {
        assertEquals(first, colony.total("A").produced().get(id("A")));
        assertEquals(first, colony.total("B").produced().get(id("B")));
        assertEquals(last, colony.total("C").produced().get(id("C")));
    }

    @Then("the pools have consumed 30 energy and 10 water in total")
    public void draws() {
        var draws = new HashMap<ResourceId, Quantity>();
        for (var pool : colony.pools) {
            colony.total(pool.recipe().id()).consumed().forEach((id, q) -> draws.merge(id, q, Quantity::add));
        }
        assertEquals(Map.of(ENERGY, of(30), WATER, of(10)), draws);
    }

    @Given("independent supply of 2 energy per hour and no residents")
    public void independent() {
        supply(2);
        assertEquals(ZERO, colony.residents.hourlyDemand());
    }

    @Given("a pump converts 1 energy to 1 water at up to 2 water per hour")
    public void pump() {
        recipe("pump", Map.of(ENERGY, of(1)), WATER, 0);
        contributor("pump", "pump", 2);
    }

    @Given("a workshop recipe requests 2 energy per hour")
    public void workshop() {
        recipe("industry", Map.of(ENERGY, of(1)), CHEMICAL_ELEMENTS, 0);
        contributor("workshop", "industry", 2);
    }

    @Given("a facility needs 2 water per hour as fixed upkeep")
    public void cooling() {
        colony.facilities.add(new BuildingType("cooling", Map.of(WATER, of(2)), List.of(), Map.of(), Map.of()).units(1));
    }

    @When("the colony assesses all three buildings at minute 0")
    public void all() {
        colony.simulation = new ColonySimulation(decision -> {
            boundary = decision;
            return Proposal.all(Map.of(incumbent("pump"), 1L, incumbent("cooling"), 1L));
        });
        colony.open();
        committed = colony.state;
        assertEquals(new Upkeep.Time(minute(0)), boundary.time());
        assertEquals(3, boundary.candidates().size());
        trial = boundary.evaluate().apply(Proposal.all(boundary.candidates()));
    }

    @Then("the pump would produce 1 water per hour and the operating set fails the cooling check")
    public void inadequate() {
        assertEquals(of(1), trial.workRates().get("pump"));
        assertFalse(trial.supported());
    }

    @When("the colony assesses the same set without the workshop from the same opening state")
    public void withoutWorkshop() {
        trial = boundary.evaluate().apply(Proposal.all(Map.of(incumbent("pump"), 1L, incumbent("cooling"), 1L)));
    }

    @Then("the pump would produce 2 water per hour and full cooling is supported")
    public void sufficient() {
        assertEquals(of(2), trial.workRates().get("pump"));
        assertTrue(trial.supported());
    }

    @Then("neither trial has changed stock, work, paid coverage or building state")
    public void unchanged() {
        assertEquals(colony.initial, boundary.stock());
        assertTrue(boundary.paidCoverage().isEmpty());
        assertTrue(boundary.candidates().keySet().stream().allMatch(c -> c.eligibility() == Upkeep.Eligibility.OPERATING));
        assertEquals(Map.of("pump", 1L, "cooling", 1L), committed.upkeep().operating());
        colony.checkRepeat();
        assertEquals(committed, colony.state);
    }

    @Given("an operating plant supplies 4 energy per hour for fixed upkeep of 2 water per hour")
    public void plant() {
        colony.facilities.add(new BuildingType("plant", Map.of(WATER, of(2)), List.of(new Extraction(ENERGY, 1, of(4))),
                Map.of(), Map.of()).units(1));
    }

    @Given("a waterworks converts 1 energy to 1 water at up to 4 water per hour")
    public void waterworks() {
        recipe("pump", Map.of(ENERGY, of(1)), WATER, 4);
    }

    @Given("there are no residents and {ratio} water in stock")
    public void reserve(Quantity stored) {
        assertEquals(ZERO, colony.residents.hourlyDemand());
        colony.initial = new Stock(Map.of(WATER, stored));
    }

    @Given("a second workshop joins the same recipe pool at minute 0, raising its full demand from 4 to 8 energy per hour")
    public void expansion() {
        recipe("industry", Map.of(ENERGY, of(1)), CHEMICAL_ELEMENTS, 0);
        contributor("first", "industry", 4);
        contributor("second", "industry", 4);
    }

    @Given("the test selection removes only the second workshop when full cooling fails")
    public void removeSecond() {
        selection = d -> Proposal.all(Map.of(incumbent("plant"), 1L, incumbent("first"), 1L));
    }

    @When("the colony advances to minute 60 directly and separately with a restore at minute 30")
    public void compare() {
        colony.simulation = new ColonySimulation(selection);
        split = colony.fresh();
        colony.advance(minute(60));
        split.advance(minute(30));
        split = split.restore();
        split.simulation = new ColonySimulation(selection);
        split.advance(minute(60));
    }

    @Then("the waterworks produces {ratio} water per hour until stock reaches zero at minute 30")
    public void before(Quantity rate) {
        var first = split.results.get(1);
        assertEquals(rate, first.recipes().get("pump").produced().get(WATER).multiply(of(2)));
        assertEquals(ZERO, first.state().stock().available(WATER));
    }

    @Then("only the second workshop shuts down at minute 30")
    public void shutdown() {
        assertEquals(List.of(new Upkeep.Transition(new Upkeep.Time(minute(30)), "second", Upkeep.Outcome.DISABLED, 1)),
                colony.results.getLast().upkeep().transitions());
    }

    @Then("the waterworks supplies 2 water per hour from that instant")
    public void after() {
        assertEquals(of(1), split.results.getLast().recipes().get("pump").produced().get(WATER));
    }

    @Then("the plant has consumed 2 water and supplied 4 energy over the hour")
    public void plantMovements() {
        var end = colony.results.getLast();
        assertEquals(Map.of(WATER, of(2)), end.upkeep().continuousPaid());
        assertEquals(Map.of(ENERGY, of(4)), end.grossExtraction());
    }

    @Then("direct advancement and restore at minute 30 give the same result and shutdown time")
    public void sameShutdown() {
        same();
        assertEquals(colony.results.getLast().upkeep().transitions(),
                split.results.stream().flatMap(r -> r.upkeep().transitions().stream()).toList());
        assertEquals(of(2), total(split, r -> r.upkeep().continuousPaid().getOrDefault(WATER, ZERO)));
    }

    @Given("100 residents need 2 water per hour and have {ratio} water stored")
    public void residents(Quantity stored) {
        colony.residents = new Residents(100);
        assertEquals(of(2), colony.residents.hourlyDemand());
        colony.initial = new Stock(Map.of(WATER, stored));
    }

    @Given("independent supply is {long} energy per hour")
    public void supply(long energy) {
        colony.groups = List.of(new Extraction(ENERGY, 1, of(energy)));
    }

    @Given("the waterworks needs 4 energy per hour to make 2 water per hour at full capacity")
    public void smallPump() {
        recipe("pump", Map.of(ENERGY, of(2)), WATER, 2);
    }

    @Given("the steel recipe needs 2 energy per hour at full capacity")
    public void steel() {
        colony.pools.add(new RecipePool(new Recipe("steel", Map.of(ENERGY, of(1)), Map.of(STEEL, of(1))), ZERO));
        contributor("steelworks", "steel", 2);
    }

    @When("the colony advances to minute 90")
    public void depletion() {
        colony.advance(minute(90));
    }

    @Then("ordinary work has produced 2 water and residents have consumed 3 water")
    public void ordinary() {
        assertEquals(of(2), colony.total("pump").produced().get(WATER));
        assertEquals(of(3), total(colony, r -> r.drinkingWater().served()));
    }

    private List<ProtectionChange> changes(ColonyFixture run) {
        return run.results.stream().flatMap(r -> r.protectionChanges().stream()).toList();
    }

    @Then("the priority decision records ordinary supply of {ratio} water per hour and a shortfall of {ratio} water per hour")
    public void priority(Quantity ordinary, Quantity shortfall) {
        firstProtection(90);
        var decision = changes(colony).getFirst().protection().orElseThrow();
        assertEquals(ordinary, decision.ordinaryService());
        assertEquals(shortfall, decision.shortfall());
        assertEquals(of(2), decision.actualService());
    }

    @Then("the water store is empty and all 4 energy per hour now go to the waterworks")
    public void redirected() {
        waterLeft(ZERO);
        var decision = changes(colony).getFirst().protection().orElseThrow();
        assertEquals(of(2), decision.actualWork().get("pump"));
        assertEquals(ZERO, decision.actualWork().get("steel"));
        assertEquals(of(4, 3), decision.redirectedInputs().get(ENERGY));
    }

    @When("the colony advances another 30 minutes")
    public void continueProtected() {
        colony.advance(minute(120));
    }

    @Then("residents have received {long} water in total with no unmet demand")
    @Then("residents have received {long} water with no unmet demand")
    public void served(long amount) {
        assertEquals(of(amount), total(colony, r -> r.drinkingWater().served()));
        assertEquals(ZERO, total(colony, r -> r.drinkingWater().unmet()));
    }

    @Then("the steel recipe has used 2 energy in total and its building remains active")
    public void stillOperating() {
        assertEquals(of(2), colony.total("steel").consumed().get(ENERGY));
        assertTrue(colony.state.upkeep().operating().containsKey("steelworks"));
    }

    @Given("an industrial recipe requests 8 energy per hour")
    public void industrial() {
        recipe("industry", Map.of(ENERGY, of(1)), CHEMICAL_ELEMENTS, 8);
    }

    @Given("both recipes have only continuous inputs and outputs")
    public void continuous() {
        for (var pool : colony.pools) {
            for (var id : pool.recipe().inputs().keySet()) assertEquals(Settlement.CONTINUOUS, colony.modes.get(id));
            for (var id : pool.recipe().outputs().keySet()) assertEquals(Settlement.CONTINUOUS, colony.modes.get(id));
        }
    }

    @Given("the test policy protects drinking as a minimum share of full waterworks capacity")
    public void minimum() {
        // Use the public service's single-producer policy with the full, unmodified capacity.
        assertEquals(of(4), colony.pools.getFirst().operationsPerHour());
        assertEquals(of(2), colony.residents.hourlyDemand());
    }

    @Given("supply in the second half hour is {long} energy per hour with no event if unchanged")
    public void secondHalf(long supply) {
        if (supply != 4) colony.inputs.add(new Activation(minute(30), new Extraction(ENERGY, 1, of(supply - 4))));
    }

    @Then("protection first applies at minute {long}")
    public void firstProtection(long start) {
        var first = changes(colony).getFirst();
        assertEquals(new Upkeep.Time(minute(start)), first.time());
        assertTrue(first.protection().isPresent());
    }

    @Then("the waterworks and industry have used {ratio} and {ratio} energy respectively")
    public void energy(Quantity pump, Quantity industry) {
        assertEquals(pump, colony.total("pump").consumed().get(ENERGY));
        assertEquals(industry, colony.total("industry").consumed().get(ENERGY));
    }

    @Then("{ratio} water remains in stock")
    public void waterLeft(Quantity amount) {
        assertEquals(amount, colony.state.stock().available(WATER));
    }

    @Then("a single advance and a run restored at minute 30 agree on total movements and final state")
    public void same() {
        assertEquals(colony.state, split.state);
        for (var pool : colony.pools) {
            var id = pool.recipe().id();
            assertEquals(colony.total(id), split.total(id));
        }
        assertEquals(changes(colony), changes(split));
        assertEquals(total(colony, r -> r.drinkingWater().served()), total(split, r -> r.drinkingWater().served()));
        assertEquals(total(colony, r -> r.drinkingWater().unmet()), total(split, r -> r.drinkingWater().unmet()));
        assertEquals(total(colony, r -> r.grossExtraction().getOrDefault(ENERGY, ZERO)),
                total(split, r -> r.grossExtraction().getOrDefault(ENERGY, ZERO)));
        for (var run : List.of(colony, split)) assertTrue(run.results.stream().allMatch(r -> r.storageLoss().isEmpty()));
    }
}
