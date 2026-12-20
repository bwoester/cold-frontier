package de.bwoester.coldfrontier.economycore.acceptance;

import de.bwoester.coldfrontier.economycore.catalog.ResourceCatalog.ResourceId;
import de.bwoester.coldfrontier.economycore.production.Extraction;
import de.bwoester.coldfrontier.economycore.production.Recipe;
import de.bwoester.coldfrontier.economycore.production.RecipePool;
import de.bwoester.coldfrontier.economycore.quantity.Quantity;
import de.bwoester.coldfrontier.economycore.simulation.ColonySimulation.*;
import de.bwoester.coldfrontier.economycore.simulation.Upkeep;
import de.bwoester.coldfrontier.economycore.stock.Stock;
import de.bwoester.coldfrontier.economycore.stock.Storage;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;

import static de.bwoester.coldfrontier.economycore.acceptance.ColonyFixture.id;
import static de.bwoester.coldfrontier.economycore.quantity.Quantity.ZERO;
import static de.bwoester.coldfrontier.economycore.quantity.Quantity.of;
import static de.bwoester.coldfrontier.economycore.simulation.ColonySimulation.StoreTransition.ACTIVATION;
import static de.bwoester.coldfrontier.economycore.simulation.ColonySimulation.StoreTransition.SHUTDOWN;
import static org.junit.jupiter.api.Assertions.*;

public class StorageSteps {
    private static final ResourceId ICE = id("ice"), ENERGY = id("energy"), WATER = id("water");
    private static final Quantity ONE = of(1);
    private final ColonyFixture colony;
    private StorageChange candidate;

    public StorageSteps(ColonyFixture colony) {
        this.colony = colony;
    }

    private static Instant second(long value) {
        return Instant.EPOCH.plusSeconds(value);
    }

    private void opening(ResourceId id, long amount, long capacity) {
        colony.initial = new Stock(Map.of(id, of(amount)));
        colony.storage = new Storage(Map.of(id, of(capacity)));
    }

    private static Quantity sum(ColonyFixture run, ResourceId id,
                                Function<AdvanceResult, Map<ResourceId, Quantity>> amounts) {
        return run.results.stream().map(result -> amounts.apply(result).getOrDefault(id, ZERO))
                .reduce(ZERO, Quantity::add);
    }

    private static List<Delivery> deliveries(ColonyFixture run) {
        return run.results.stream().flatMap(result -> result.deliveries().stream()).toList();
    }

    private static List<BoundaryLoss> boundaryLosses(ColonyFixture run) {
        return run.results.stream().flatMap(result -> result.inputBoundaryLosses().stream()).toList();
    }

    private static Delivery iceDelivery(String name, long amount, long when) {
        return new Delivery(name, second(when), Map.of(ICE, of(amount)));
    }

    private void capacityAndStock(long capacity, long stock) {
        assertEquals(of(capacity), colony.state.storage().finite().get(ICE));
        assertEquals(of(stock), colony.state.stock().available(ICE));
    }

    @Given("opening ice capacity and stock are both zero")
    @Given("ice capacity and stock remain zero")
    public void noIceStorage() {
        opening(ICE, 0, 0);
    }

    @Given("a delivery transfers {long} ice at second {long}")
    public void delivery(long amount, long time) {
        colony.inputs.add(iceDelivery("shipment", amount, time));
    }

    @Given("a store providing {long} ice capacity completes at second {long}")
    @Given("an independently funded store of capacity {long} completes at second {long}")
    public void completedStore(long capacity, long time) {
        candidate = new StorageChange(second(time), ICE, of(capacity), ACTIVATION);
    }

    @Given("the store requires discrete ice upkeep of {long} unit per hour with no paid coverage")
    public void storeUpkeep(long rate) {
        var store = new Upkeep.BuildingType("store", Map.of(ICE, of(rate)), List.of(), Map.of(),
                Map.of(ICE, candidate.capacity()));
        colony.inputs.add(new Completion(candidate.effectiveAt(), store));
    }

    @Then("the store operates with {long} paid ice coverage")
    public void fundedStore(long paid) {
        assertTrue(colony.state.upkeep().operating().containsKey("store"));
        assertEquals(of(paid), colony.state.upkeep().paidCoverage().get(ICE));
    }

    @Then("final ice capacity is {long} and spendable ice stock is {long}")
    public void fundedStoreCapacity(long capacity, long stock) { capacityAndStock(capacity, stock); }

    @Then("no ice is lost and no elapsed work occurs at the boundary")
    public void noStoreLoss() {
        assertTrue(colony.results.getLast().storageLoss().isEmpty());
        assertTrue(colony.results.getLast().recipes().isEmpty());
        assertEquals(Map.of(ICE, ONE), colony.results.getLast().upkeep().prepaid());
        colony.checkRepeat();
    }

    @Given("the store {word} its activation checks")
    public void eligibility(String outcome) {
        switch (outcome) {
            case "passes" -> colony.inputs.add(candidate);
            case "fails" -> { /* The external eligibility decision supplies no operational change. */ }
            default -> throw new IllegalArgumentException(outcome);
        }
    }

    @When("the colony advances through seconds {string}")
    public void checkpoints(String checkpoints) {
        for (String checkpoint : checkpoints.split(",")) {
            colony.advance(second(Long.parseLong(checkpoint)));
        }
    }

    @Then("the delivery transfers {long} ice exactly once at second {long}")
    public void transferOnce(long amount, long time) {
        assertEquals(List.of(iceDelivery("shipment", amount, time)), deliveries(colony));
    }

    @Then("final ice capacity is {long} and stock is {long}")
    public void finalStorage(long capacity, long stock) {
        capacityAndStock(capacity, stock);
    }

    private static List<BoundaryLoss> expectedIceLoss(long loss, long time) {
        return loss == 0 ? List.of() : List.of(new BoundaryLoss(second(time), Map.of(ICE, of(loss))));
    }

    @Then("aggregate ice loss is {long} at that boundary")
    public void boundaryIceLoss(long loss) {
        assertEquals(of(loss), sum(colony, ICE, AdvanceResult::storageLoss));
        assertEquals(expectedIceLoss(loss, 60), boundaryLosses(colony));
    }

    @Given("an operationally eligible waterworks requires 1 discrete ice and 2 continuous energy per operation")
    public void waterworks() {
        colony.singlePool(10, Map.of(ICE, ONE, ENERGY, of(2)), Map.of(WATER, ONE));
    }

    @Given("no energy is available from stock or flow")
    @Given("no independent energy supply exists")
    public void noEnergySupply() {
        assertTrue(colony.groups.isEmpty());
    }

    @When("the colony settles second {long}")
    @When("the colony reaches second {long} without energy")
    @When("the colony reaches second {long}")
    public void settle(long time) {
        colony.advance(second(time));
    }

    @Then("the recipe has one funded operation at zero progress")
    public void funded() {
        assertEquals(Optional.of(ZERO), colony.pool("A").fundedProgress());
        assertEquals(Map.of(ICE, ONE), colony.total("A").consumed());
    }

    @Then("final spendable ice stock and ice loss are both zero")
    public void boundAtZeroCapacity() {
        capacityAndStock(0, 0);
        boundaryIceLoss(0);
    }

    @Then("a repeated observation or restore at second 60 does not bind or deliver again")
    public void repeatOrRestore() {
        transferOnce(1, 60);
        colony.checkRepeat();
        colony.restore().checkRepeat();
    }

    @Then("the operation still has zero progress and no water has been produced")
    @Then("the waterworks has consumed no energy and produced no water")
    public void noWork() {
        funded();
        assertTrue(colony.total("A").produced().isEmpty());
        assertEquals(ZERO, colony.state.stock().available(WATER));
    }

    @Given("opening ice stock is zero and opening energy stock is 2")
    public void storedEnergy() {
        opening(ENERGY, 2, 2);
    }

    @Given("the last energy store shuts down at second {long}")
    public void loseEnergyStore(long time) {
        colony.inputs.add(new StorageChange(second(time), ENERGY, of(2), SHUTDOWN));
    }

    @Then("final energy stock is zero and aggregate energy loss is {long}")
    public void energyLost(long loss) {
        assertEquals(ZERO, colony.state.stock().available(ENERGY));
        assertEquals(ZERO, colony.state.storage().finite().get(ENERGY));
        assertEquals(of(loss), sum(colony, ENERGY, AdvanceResult::storageLoss));
    }

    @Given("the colony has {long} ice and capacity {long}")
    @Given("the colony has {long} ice in capacity {long}")
    public void storedIce(long amount, long capacity) {
        opening(ICE, amount, capacity);
    }

    @Given("its last ice store shuts down at second {long}")
    public void loseIceStore(long time) {
        colony.inputs.add(new StorageChange(second(time), ICE, colony.storage.finite().get(ICE), SHUTDOWN));
    }

    private void eligibleAt(long time, long bill) {
        colony.singlePool(0, Map.of(ICE, of(bill)), Map.of(WATER, ONE));
        colony.inputs.add(new Capacity(second(time), "A", of(10)));
    }

    @Given("an operationally eligible recipe requires {long} discrete ice per operation")
    public void newRecipe(long bill) {
        eligibleAt(60, bill);
    }

    @Then("the recipe has bound {long} ice and has zero progress")
    @Then("the recipe has bound {long} ice")
    public void usedIce(long amount) {
        assertEquals(new RecipeMovements(Map.of(ICE, of(amount)), Map.of(), ZERO), colony.total("A"));
        assertEquals(Optional.of(ZERO), colony.pool("A").fundedProgress());
    }

    @Then("final ice capacity and spendable stock are zero")
    public void emptyStore() {
        capacityAndStock(0, 0);
    }

    @Then("aggregate ice loss is {long} at second {long}")
    public void timedLoss(long amount, long time) {
        assertEquals(of(amount), sum(colony, ICE, AdvanceResult::storageLoss));
        assertEquals(expectedIceLoss(amount, time), boundaryLosses(colony));
    }

    @Given("water capacity and stock remain zero")
    public void noWaterStorage() {
        opening(WATER, 0, 0);
    }

    @Given("independent supported production supplies {long} water per hour")
    public void extraction(long rate) {
        colony.groups = List.of(new Extraction(WATER, 1, of(rate)));
    }

    @Given("a continuous water consumer could otherwise use {long} water per hour")
    public void waterConsumer(long rate) {
        colony.singlePool(rate, Map.of(WATER, ONE), Map.of(ENERGY, ONE));
    }

    @When("the colony advances for one hour")
    public void oneHour() {
        settle(3600);
    }

    @Then("gross water production and aggregate water loss are both {long}")
    public void waterLoss(long amount) {
        assertEquals(of(amount), sum(colony, WATER, AdvanceResult::grossExtraction));
        assertEquals(of(amount), sum(colony, WATER, AdvanceResult::storageLoss));
    }

    @Then("actual water supplied to the consumer and final stock are both zero")
    public void noPassThrough() {
        assertEquals(ZERO, colony.state.stock().available(WATER));
        assertEquals(new RecipeMovements(Map.of(), Map.of(), ZERO), colony.total("A"));
    }

    @Then("subdividing the interval does not change those amounts")
    public void splitFlow() {
        var prefix = colony.fresh();
        prefix.advance(second(137));
        var restored = prefix.restore();
        restored.advance(second(3600));
        equivalent(restored);
    }

    @Given("extraction earns 5 ice through second 60, the fifth at the boundary")
    public void iceExtraction() {
        colony.groups = List.of(new Extraction(ICE, 1, of(300)));
    }

    @Given("two authorized deliveries A and B transfer 10 and 5 ice at second 60 respectively")
    public void twoDeliveries() {
        colony.inputs.add(iceDelivery("A", 10, 60));
        colony.inputs.add(iceDelivery("B", 5, 60));
    }

    @Given("an eligible recipe binds {long} ice at second {long}")
    public void datedFunding(long bill, long time) {
        eligibleAt(time, bill);
    }

    @Then("gross extraction is {long} and deliveries A and B transfer {long} and {long} respectively")
    public void grossCredits(long mined, long first, long second) {
        assertEquals(of(mined), sum(colony, ICE, AdvanceResult::grossExtraction));
        assertEquals(List.of(iceDelivery("A", first, 60), iceDelivery("B", second, 60)), deliveries(colony));
    }

    @Then("final stock is {long} and aggregate ice loss is {long}")
    public void finalBalance(long expected, long lost) {
        capacityAndStock(100, expected);
        boundaryIceLoss(lost);
    }

    @Then("neither consumption nor loss is allocated to particular incoming units")
    public void aggregateAccounting() {
        assertEquals(Map.of(ICE, of(4)), colony.total("A").consumed());
        assertEquals(List.of(new BoundaryLoss(second(60), Map.of(ICE, of(6)))), boundaryLosses(colony));
    }

    @Then("direct and subdivided advancement, restore and repeated observations agree on the gross movements and final balance")
    public void compareGrossRuns() {
        var prefix = colony.fresh();
        prefix.advance(second(59));
        var restored = prefix.restore();
        for (var run : List.of(prefix, restored)) {
            run.advance(second(60));
            run.checkRepeat();
            equivalent(run);
        }
    }

    private void equivalent(ColonyFixture other) {
        assertEquals(colony.state, other.state);
        assertEquals(deliveries(colony), deliveries(other));
        assertEquals(boundaryLosses(colony), boundaryLosses(other));
        for (var id : List.of(ICE, WATER, ENERGY)) {
            assertEquals(sum(colony, id, AdvanceResult::grossExtraction), sum(other, id, AdvanceResult::grossExtraction));
            assertEquals(sum(colony, id, AdvanceResult::storageLoss), sum(other, id, AdvanceResult::storageLoss));
        }
        assertEquals(colony.total("A"), other.total("A"));
    }

    @Given("a recipe earns {long} discrete ice at second {long}")
    public void recipeYield(long amount, long time) {
        var recipe = new Recipe("A", Map.of(), Map.of(ICE, of(amount)));
        colony.pools = List.of(new RecipePool(recipe, of(3600, time)));
    }

    @Given("an eligible store adds {long} ice capacity at second {long}")
    @Given("a replacement providing {long} ice capacity qualifies for activation at second {long}")
    public void activate(long amount, long time) {
        colony.inputs.add(new StorageChange(second(time), ICE, of(amount), ACTIVATION));
    }

    @Then("final capacity is {long} and stock is {long}")
    public void retainedYield(long capacity, long stock) {
        capacityAndStock(capacity, stock);
    }

    @Then("gross recipe output is {long} and aggregate ice loss is zero")
    public void grossRecipe(long amount) {
        assertEquals(Map.of(ICE, of(amount)), colony.total("A").produced());
        assertEquals(ONE, colony.total("A").completed());
        boundaryIceLoss(0);
    }

    @Given("two operating stores each provide 100 ice capacity and the colony has 180 ice")
    public void twoStores() {
        opening(ICE, 180, 200);
    }

    @Given("one store shuts down at second {long} while the other stays operational")
    public void shutdown(long time) {
        colony.inputs.add(new StorageChange(second(time), ICE, of(100), SHUTDOWN));
    }

    @Given("there are no other stock or capacity changes")
    public void noOtherChanges() {
        assertEquals(2, colony.inputs.size());
    }

    @Then("final eligible capacity is {long} and ice stock is {long} at second 60")
    public void survivingStores(long capacity, long stock) {
        capacityAndStock(capacity, stock);
    }

    @Then("{long} ice has been lost at that boundary")
    public void swapLoss(long lost) {
        boundaryIceLoss(lost);
    }

    @Then("final eligible capacity is 200, ice stock is {long} and total ice lost is {long}")
    public void replacement(long stock, long lost) {
        capacityAndStock(200, stock);
        boundaryIceLoss(lost);
    }

    @Then("a single advance across both boundaries gives the same loss and effective time if any")
    public void directSwap() {
        var direct = colony.fresh();
        direct.advance(second(61));
        equivalent(direct);
    }
}
