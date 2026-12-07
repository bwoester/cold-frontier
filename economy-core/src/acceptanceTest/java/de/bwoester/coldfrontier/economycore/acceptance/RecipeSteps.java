package de.bwoester.coldfrontier.economycore.acceptance;

import de.bwoester.coldfrontier.economycore.catalog.ResourceCatalog.ResourceId;
import de.bwoester.coldfrontier.economycore.production.Extraction;
import de.bwoester.coldfrontier.economycore.production.Recipe;
import de.bwoester.coldfrontier.economycore.production.RecipePool;
import de.bwoester.coldfrontier.economycore.quantity.Quantity;
import de.bwoester.coldfrontier.economycore.simulation.ColonySimulation.*;
import de.bwoester.coldfrontier.economycore.stock.Stock;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static de.bwoester.coldfrontier.economycore.acceptance.ColonyFixture.id;
import static de.bwoester.coldfrontier.economycore.acceptance.ColonyFixture.minute;
import static de.bwoester.coldfrontier.economycore.catalog.ResourceCatalog.Settlement.*;
import static de.bwoester.coldfrontier.economycore.quantity.Quantity.ZERO;
import static org.junit.jupiter.api.Assertions.*;

public class RecipeSteps {
    private static final Quantity ONE = Quantity.of(1), TWO = Quantity.of(2), HALF = Quantity.of(1, 2);
    private static final ResourceId ICE = id("ice"), ENERGY = id("energy"), WATER = id("water"), IRON = id("iron");
    private final ColonyFixture colony;
    private ColonyFixture checkpoint;
    private long capacity;
    private Map<ResourceId, Quantity> ingredients;
    private Map<ResourceId, Quantity> products;
    private Quantity price;
    private PurchaseOutcome order;
    private Quantity visibleWater;

    public RecipeSteps(ColonyClock clock, ColonyFixture colony) {
        this.colony = colony;
        clock.observeWith(time -> colony.advance(Instant.EPOCH.plus(time)));
    }

    @Given("a pooled recipe can perform {long} operations per hour")
    @Given("an operationally eligible waterworks can perform {long} operations per hour")
    public void capacity(long rate) {
        capacity = rate;
    }

    @Given("each operation takes 1 discrete {word}, 2 discrete {word} and 2 continuous {word}")
    public void ingredients(String pack, String parts, String input) {
        colony.modes.put(id(pack), DISCRETE);
        colony.modes.put(id(parts), DISCRETE);
        colony.modes.put(id(input), CONTINUOUS);
        ingredients = Map.of(id(pack), ONE, id(parts), TWO, id(input), TWO);
    }

    @Given("each operation yields 1 discrete {word} and 2 continuous {word}")
    public void products(String product, String output) {
        colony.modes.put(id(product), DISCRETE);
        colony.modes.put(id(output), CONTINUOUS);
        products = Map.of(id(product), ONE, id(output), TWO);
        colony.singlePool(capacity, ingredients, products);
    }

    @Given("the colony has exactly 1 {word}, 2 {word} and 1 {word}, with neither output in stock")
    public void mixedOpening(String pack, String parts, String input) {
        colony.initial = new Stock(Map.of(id(pack), ONE, id(parts), TWO, id(input), ONE));
    }

    @Given("the facilities are eligible throughout and no other work or demand draws from stock")
    public void eligible() {
        assertEquals(1, colony.pools.size());
        assertTrue(colony.inputs.isEmpty());
    }

    @When("the colony settles its opening at minute 0")
    @When("the colony settles its opening")
    @When("the colony evaluates recipe funding")
    public void open() {
        colony.open();
    }

    private void progress(Quantity value) {
        assertEquals(Optional.of(value), colony.pool("A").fundedProgress());
    }

    @Then("the 1 {word} and both {word} have been committed and the 1 {word} is still in stock")
    public void committed(String pack, String parts, String input) {
        assertEquals(Map.of(id(input), ONE), colony.state.stock().balances());
        assertEquals(new RecipeMovements(Map.of(id(pack), ONE, id(parts), TWO), Map.of(), ZERO), colony.total("A"));
        progress(ZERO);
    }

    @Then("the operation is half complete with 0 {word}, 0 {word} and 1 {word} in stock")
    public void half(String input, String product, String output) {
        progress(HALF);
        assertEquals(Map.of(id(output), ONE), colony.state.stock().balances());
        assertEquals(ZERO, colony.total("A").produced().getOrDefault(id(product), ZERO));
        assertEquals(ONE, colony.total("A").consumed().get(id(input)));
    }

    @When("it reaches minute 8 without further supply")
    public void waitForSupply() {
        checkpoint = colony.restore();
        colony.advance(minute(8));
    }

    @Then("progress and all five stock balances are unchanged")
    public void unchanged() {
        assertEquals(checkpoint.state.pools(), colony.state.pools());
        assertEquals(checkpoint.state.stock(), colony.state.stock());
        assertEquals(checkpoint.total("A"), colony.total("A"));
        checkpoint = colony.restore();
    }

    @When("1 more {word} becomes available at minute 9")
    public void supply(String input) {
        var delivery = new Supply(minute(9), id(input), ONE);
        colony.inputs.add(delivery);
        checkpoint.inputs.add(delivery);
        colony.advance(minute(9));
        assertEquals(Map.of(id(input), ONE), colony.results.getLast().grossSupply());
    }

    @Then("the same funded operation resumes at half progress with 1 {word} in stock")
    public void resumes(String input) {
        progress(HALF);
        assertEquals(ONE, colony.state.stock().available(id(input)));
        assertTrue(colony.results.getLast().recipes().isEmpty());
    }

    @Then("restoring the settled state at minute 8 with the same supply due at minute 9 produces the same resumption")
    public void restoredHalf() {
        checkpoint.advance(minute(9));
        assertEquals(colony.results.getLast(), checkpoint.results.getLast());
    }

    @Then("exactly one operation has completed and no second operation is funded")
    public void completedOnce() {
        assertEquals(ONE, colony.total("A").completed());
        assertEquals(Optional.empty(), colony.pool("A").fundedProgress());
    }

    @Then("stock contains 0 {word}, 0 {word}, 0 {word}, 1 {word} and 2 {word}")
    public void finalMixedStock(String pack, String parts, String input, String product, String output) {
        var expected = Map.of(id(product), ONE, id(output), TWO);
        assertEquals(expected, colony.state.stock().balances());
        assertEquals(new RecipeMovements(Map.of(id(pack), ONE, id(parts), TWO, id(input), TWO), expected, ONE),
                colony.total("A"));
        var direct = colony.fresh();
        direct.advance(minute(12));
        checkpoint.advance(minute(12));
        for (var run : List.of(direct, checkpoint)) {
            assertEquals(colony.state, run.state);
            assertEquals(colony.total("A"), run.total("A"));
        }
    }

    @Then("restoring the settled state and observing minute 12 again leaves these balances and completion count unchanged")
    public void repeat() {
        colony.restore().checkRepeat();
    }

    @Given("an eligible pool needs 1 discrete ice, 2 discrete steel and 2 continuous energy per operation")
    public void incompleteRecipe() {
        colony.singlePool(10, Map.of(ICE, ONE, id("steel"), TWO, ENERGY, TWO), Map.of(WATER, ONE));
    }

    @Given("the colony holds 1 ice, 1 steel and 2 energy")
    public void incompleteBill() {
        colony.initial = new Stock(Map.of(ICE, ONE, id("steel"), ONE, ENERGY, TWO));
    }

    @Then("all stocks are unchanged and there is no funded operation")
    public void nothingBound() {
        assertEquals(colony.initial, colony.state.stock());
        assertEquals(Optional.empty(), colony.pool("A").fundedProgress());
        assertTrue(colony.results.getLast().recipes().isEmpty());
    }

    @Given("each operation takes 1 discrete ice and 2 continuous energy and yields 1 continuous water")
    public void waterworks() {
        colony.singlePool(capacity, Map.of(ICE, ONE, ENERGY, TWO), Map.of(WATER, ONE));
    }

    @Given("the colony opens with 1 ice, 0 energy and 0 water")
    public void iceOnly() {
        colony.initial = new Stock(Map.of(ICE, ONE));
    }

    @Given("independent energy supply of 20 per hour is due to begin at minute 9")
    public void energyActivation() {
        colony.inputs.add(new Activation(minute(9), new Extraction(ENERGY, 1, Quantity.of(20))));
    }

    @Then("the operation is funded with zero progress and spendable ice stock is zero")
    public void fundedAtZero() {
        progress(ZERO);
        assertEquals(ZERO, colony.state.stock().available(ICE));
    }

    @Then("no energy has been used and no water has been produced")
    public void zeroWork() {
        assertEquals(new RecipeMovements(Map.of(ICE, ONE), Map.of(), ZERO), colony.total("A"));
    }

    @Then("the same funded operation still has zero progress")
    public void stillFunded() {
        progress(ZERO);
        assertTrue(colony.results.getLast().recipes().isEmpty());
    }

    @Then("the operation is half complete with exactly 1 energy used and 0.5 water produced")
    public void earnedHalf() {
        progress(HALF);
        assertEquals(new RecipeMovements(Map.of(ICE, ONE, ENERGY, ONE), Map.of(WATER, HALF), ZERO), colony.total("A"));
        assertEquals(Map.of(WATER, HALF), colony.state.stock().balances());
        assertEquals(Map.of(ENERGY, ONE), colony.results.getLast().grossExtraction());
    }

    @Then("the discrete bill has been paid exactly once")
    public void oneDebit() {
        assertEquals(ONE, colony.total("A").consumed().get(ICE));
    }

    @Then("a direct advance and a subdivided advance with restore at minute 3 and repeated observations agree on funding, progress and movements")
    public void restoredZero() {
        var direct = colony.fresh();
        direct.advance(minute(12));
        var prefix = colony.fresh();
        prefix.advance(minute(3));
        prefix.checkRepeat();
        var restored = prefix.restore();
        restored.advance(minute(12));
        for (var run : List.of(direct, restored)) {
            assertEquals(colony.state, run.state);
            assertEquals(colony.total("A"), run.total("A"));
            assertEquals(Map.of(ENERGY, ONE), run.results.getLast().grossExtraction());
            run.checkRepeat();
        }
    }

    @Given("the colony opens with 2 ice and 2 energy and receives no further inputs")
    public void twoIce() {
        colony.initial = new Stock(Map.of(ICE, TWO, ENERGY, TWO));
    }

    @Then("exactly one operation has completed and produced 1 water")
    public void oneWater() {
        assertEquals(ONE, colony.total("A").completed());
        assertEquals(Map.of(WATER, ONE), colony.total("A").produced());
    }

    @Then("the next operation is funded at zero progress with no spendable ice or energy left")
    public void fundedSuccessor() {
        progress(ZERO);
        assertEquals(Map.of(WATER, ONE), colony.state.stock().balances());
        assertEquals(Map.of(ICE, TWO, ENERGY, TWO), colony.total("A").consumed());
    }

    @Then("the funded operation still has zero progress and the waterworks has produced no further water")
    public void waitingSuccessor() {
        fundedSuccessor();
        oneWater();
        assertTrue(colony.results.getLast().recipes().isEmpty());
    }

    @Given("two operationally eligible recipe pools A and B each need 1 discrete ice per operation")
    public void competingRecipes() {
        ingredients = Map.of(ICE, ONE);
    }

    @Given("A also needs continuous energy while B requires no other ingredient")
    public void competingBills() {
        var a = new Recipe("A", Map.of(ICE, ONE, ENERGY, ONE), Map.of(WATER, ONE));
        var b = new Recipe("B", ingredients, Map.of(IRON, ONE));
        colony.pools = List.of(new RecipePool(b, ONE), new RecipePool(a, ONE));
    }

    @Given("the colony has exactly 1 ice and no energy or energy supply")
    public void lastIce() {
        iceOnly();
    }

    @Given("the fixture uses a deterministic funding strategy that orders A before B")
    public void priority() {
        colony.pools = colony.pools.reversed();
    }

    @Then("A has one funded operation at zero progress and B has no funded operation")
    public void onlyA() {
        progress(ZERO);
        assertEquals(Optional.empty(), colony.pool("B").fundedProgress());
    }

    @Then("spendable ice stock is zero")
    public void iceSpent() {
        assertEquals(ZERO, colony.state.stock().available(ICE));
    }

    @When("the colony advances for one hour without further supply")
    public void oneHour() {
        colony.advance(minute(60));
    }

    @Then("neither pool has progressed or produced any output")
    public void noProgress() {
        onlyA();
        assertTrue(colony.results.getLast().recipes().isEmpty());
        assertTrue(colony.state.stock().balances().isEmpty());
    }

    @Then("the ice remains committed to A")
    public void remainsCommitted() {
        assertEquals(Map.of(ICE, ONE), colony.total("A").consumed());
        assertTrue(colony.total("B").consumed().isEmpty());
        iceSpent();
    }

    @Given("a funded operation starts at second 0 and takes exactly 60 seconds")
    public void oneMinuteOperation() {
        capacity = 60;
    }

    @Given("it earns 1 continuous water and 1 discrete iron per operation")
    public void boundaryOutputs() {
        colony.singlePool(capacity, Map.of(ICE, ONE), Map.of(WATER, ONE, IRON, ONE));
    }

    @Given("no previous output, further operation or competing use exists")
    public void oneOperation() {
        iceOnly();
        colony.open();
        progress(ZERO);
    }

    @Given("an otherwise valid order costs exactly 1 iron")
    public void ironPrice() {
        price = ONE;
    }

    @When("that order takes effect at second {long}")
    public void order(long second) {
        Instant when = Instant.EPOCH.plusSeconds(second);
        // Observe the other balance in the same player phase on an independent copy.
        var probe = colony.restore();
        probe.inputs.add(new Purchase("water visibility", when, 1, WATER, TWO));
        probe.advance(when);
        visibleWater = probe.results.getLast().purchases().getFirst().available();

        colony.inputs.add(new Purchase("order", when, 1, IRON, price));
        colony.advance(when);
        order = colony.results.getLast().purchases().getFirst();
    }

    @Then("the player phase sees {word} water already earned and {long} iron available")
    public void visible(String accrued, long iron) {
        String[] parts = accrued.split("/");
        assertEquals(Quantity.of(Long.parseLong(parts[0]), parts.length == 1 ? 1 : Long.parseLong(parts[1])),
                visibleWater);
        assertEquals(Quantity.of(iron), order.available());
    }

    @Then("the order is {word}")
    public void decision(String result) {
        assertEquals(result, order.decision() == Decision.ACCEPTED ? "accepted" : "rejected");
        assertEquals(result.equals("accepted") ? ONE : ZERO, order.charged());
    }

    @When("the colony advances through second 61")
    public void second61() {
        colony.advance(Instant.EPOCH.plusSeconds(61));
    }

    @Then("final stock is 1 water and {long} iron")
    public void closingStock(long iron) {
        assertEquals(new Stock(Map.of(WATER, ONE, IRON, Quantity.of(iron))), colony.state.stock());
    }

    @Then("the operation completed once at second 60 regardless of intermediate observations")
    public void completionTime() {
        var split = colony.fresh();
        Instant completion = Instant.EPOCH.plusSeconds(60);
        split.advance(completion.minusNanos(1));
        assertEquals(ZERO, split.total("A").completed());
        split.advance(completion);
        assertEquals(ONE, split.total("A").completed());
        split.checkRepeat();
        split.advance(completion.plusSeconds(1));
        assertEquals(colony.state, split.state);
        assertEquals(new RecipeMovements(Map.of(ICE, ONE), Map.of(WATER, ONE, IRON, ONE), ONE), colony.total("A"));
        assertEquals(colony.total("A"), split.total("A"));
    }
}
