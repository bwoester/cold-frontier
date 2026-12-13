package de.bwoester.coldfrontier.economycore.acceptance;

import de.bwoester.coldfrontier.economycore.production.Extraction;
import de.bwoester.coldfrontier.economycore.production.Recipe;
import de.bwoester.coldfrontier.economycore.production.RecipePool;
import de.bwoester.coldfrontier.economycore.stock.Stock;
import de.bwoester.coldfrontier.economycore.stock.Storage;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static de.bwoester.coldfrontier.economycore.acceptance.ColonyFixture.minute;
import static de.bwoester.coldfrontier.economycore.catalog.ResourceCatalog.*;
import static de.bwoester.coldfrontier.economycore.catalog.ResourceCatalog.Settlement.*;
import static de.bwoester.coldfrontier.economycore.quantity.Quantity.*;
import static org.junit.jupiter.api.Assertions.*;

public class SharedStockSteps {
    private final ColonyFixture colony;
    private RecipePool pump;

    public SharedStockSteps(ColonyFixture colony) {
        this.colony = colony;
    }

    @Given("a waterworks can process 2 operations per hour, each using 1 ice and 2 energy to produce 1 water")
    public void pump() {
        pump = new RecipePool(new Recipe("pump", Map.of(ICE, of(1), ENERGY, of(2)), Map.of(WATER, of(1))), of(2));
    }

    @Given("a steelworks can process 2 operations per hour, each using 1 iron and 1 energy to produce 1 steel")
    public void steel() {
        colony.pools = List.of(pump,
                new RecipePool(new Recipe("mill", Map.of(IRON, of(1), ENERGY, of(1)), Map.of(STEEL, of(1))), of(2)));
    }

    @Given("ice, iron and steel are discrete while energy and water are continuous")
    public void modes() {
        for (var id : List.of(ICE, IRON, STEEL)) assertEquals(DISCRETE, colony.modes.get(id));
        for (var id : List.of(ENERGY, WATER)) assertEquals(CONTINUOUS, colony.modes.get(id));
    }

    @Given("both pools are eligible with no prior progress or commitments")
    public void eligible() {
        for (var pool : colony.pools) {
            assertEquals(of(2), pool.operationsPerHour());
            assertTrue(pool.fundedProgress().isEmpty());
        }
    }

    @Given("the colony starts with 2 ice, 2 iron, {long} energy, no water and no steel")
    public void opening(long energy) {
        colony.initial = new Stock(Map.of(ICE, of(2), IRON, of(2), ENERGY, of(energy)));
    }

    @Given("energy capacity is 6 and independent energy supply is {long} per hour")
    public void supply(long rate) {
        colony.storage = new Storage(Map.of(ENERGY, of(6)));
        colony.groups = List.of(new Extraction(ENERGY, 1, of(rate)));
    }

    @Given("there are no other claims, inputs or capacity changes")
    public void independent() {
        assertTrue(colony.facilities.isEmpty() && colony.inputs.isEmpty());
        assertEquals(ZERO, colony.residents.hourlyDemand());
    }

    @When("the colony settles both pools at minute 0")
    public void open() {
        colony.open();
    }

    @Then("each pool commits its own discrete ingredient and energy stock is still {long}")
    public void funded(long energy) {
        assertEquals(new Stock(Map.of(ICE, of(1), IRON, of(1), ENERGY, of(energy))), colony.state.stock());
        assertEquals(Map.of(ICE, of(1)), colony.total("pump").consumed());
        assertEquals(Map.of(IRON, of(1)), colony.total("mill").consumed());
        for (var pool : colony.state.pools()) assertEquals(Optional.of(ZERO), pool.fundedProgress());
    }

    @When("the colony advances through minutes {string}")
    public void advance(String checkpoints) {
        for (String time : checkpoints.split(",")) colony.advance(minute(Long.parseLong(time)));
    }

    @Then("the waterworks has consumed {long} energy and produced {long} water")
    public void water(long energy, long produced) {
        assertEquals(of(energy), colony.total("pump").consumed().get(ENERGY));
        assertEquals(of(produced), colony.total("pump").produced().get(WATER));
        assertEquals(of(produced), colony.state.stock().available(WATER));
    }

    @Then("the steelworks has consumed {long} energy and completed {long} steel")
    public void steel(long energy, long completed) {
        assertEquals(of(energy), colony.total("mill").consumed().get(ENERGY));
        assertEquals(of(completed), colony.total("mill").completed());
        assertEquals(of(completed), colony.state.stock().available(STEEL));
    }

    @Then("shared energy stock is {long} with zero energy loss")
    public void balance(long energy) {
        assertEquals(of(energy), colony.state.stock().available(ENERGY));
        for (var result : colony.results) assertFalse(result.storageLoss().containsKey(ENERGY));
    }
}
