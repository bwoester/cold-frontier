package de.bwoester.coldfrontier.economycore.acceptance;

import de.bwoester.coldfrontier.economycore.catalog.ResourceCatalog.ResourceId;
import de.bwoester.coldfrontier.economycore.production.Deposit;
import de.bwoester.coldfrontier.economycore.production.Extraction;
import de.bwoester.coldfrontier.economycore.quantity.Quantity;
import de.bwoester.coldfrontier.economycore.simulation.ColonySimulation.*;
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
import static org.junit.jupiter.api.Assertions.*;

public class DepositSteps {
    private static final ResourceId ICE = id("ice"), ENERGY = id("energy"), WATER = id("water");
    private static final Quantity ONE = of(1);
    private final ColonyFixture direct;

    public DepositSteps(ColonyFixture direct) {
        this.direct = direct;
    }

    private static Quantity amount(String value) {
        var parts = value.split("/");
        return of(Long.parseLong(parts[0]), parts.length == 1 ? 1 : Long.parseLong(parts[1]));
    }

    private static Instant second(long value) {
        return Instant.EPOCH.plusSeconds(value);
    }

    @Given("a full ice deposit of {long} at reference density 1, with floor reserve {word} and rated capacity {long} per hour")
    public void deposit(long reference, String floor, long rate) {
        var parameters = new Deposit.Parameters(of(reference), ONE, amount(floor));
        direct.deposits = Map.of(ICE, new Deposit(parameters, of(reference)));
        direct.groups = List.of(new Extraction(ICE, 1, of(rate)));
    }

    @Given("a one-minute water operation requires {long} ice and uses the colony's 2 energy")
    public void waterworks(long bill) {
        direct.singlePool(60, Map.of(ICE, of(bill), ENERGY, of(2)), Map.of(WATER, ONE));
        direct.initial = new Stock(Map.of(ENERGY, of(2)));
    }

    @Given("one-water orders are due at nanoseconds {long} and {long}")
    public void waterOrders(long before, long after) {
        direct.inputs.add(new Purchase("early", Instant.EPOCH.plusNanos(before), 1, WATER, ONE));
        direct.inputs.add(new Purchase("late", Instant.EPOCH.plusNanos(after), 1, WATER, ONE));
    }

    @When("mining advances directly through second {long}")
    public void mine(long time) {
        direct.advance(second(time));
    }

    private static List<PurchaseOutcome> orders(ColonyFixture run) {
        return run.results.stream().flatMap(result -> result.purchases().stream()).toList();
    }

    private static Quantity ice(ColonyFixture run, Function<AdvanceResult, Map<ResourceId, Quantity>> movements) {
        return run.results.stream().map(result -> movements.apply(result).getOrDefault(ICE, ZERO))
                .reduce(ZERO, Quantity::add);
    }

    private static void purchase(PurchaseOutcome result, String id, Quantity available, Quantity charged) {
        assertEquals(id, result.purchase().orderId());
        assertEquals(available, result.available());
        assertEquals(charged, result.charged());
        assertEquals(charged.equals(ZERO) ? Decision.INSUFFICIENT_STOCK : Decision.ACCEPTED, result.decision());
    }

    @Then("the earlier order fails with exactly {word} water visible and the later order spends 1 water")
    public void crossing(String visible) {
        var orders = orders(direct);
        assertEquals(2, orders.size());
        purchase(orders.getFirst(), "early", amount(visible), ZERO);
        purchase(orders.getLast(), "late", ONE, ONE);
    }

    @Then("one water operation has completed, paying {long} ice and 2 energy, and no stock remains")
    public void completed(long bill) {
        assertEquals(new RecipeMovements(Map.of(ICE, of(bill), ENERGY, of(2)), Map.of(WATER, ONE), ONE),
                direct.total("A"));
        assertTrue(direct.pool("A").fundedProgress().isEmpty());
        assertTrue(direct.state.stock().balances().isEmpty());
    }

    private void compare(ColonyFixture run) {
        run.advance(direct.state.settledThrough());
        assertEquals(direct.state, run.state);
        assertEquals(orders(direct), orders(run));
        assertEquals(direct.total("A"), run.total("A"));
        assertEquals(ice(direct, AdvanceResult::grossExtraction), ice(run, AdvanceResult::grossExtraction));
        assertEquals(ice(direct, AdvanceResult::depositDebits), ice(run, AdvanceResult::depositDebits));
        assertEquals(ice(direct, AdvanceResult::storageLoss), ice(run, AdvanceResult::storageLoss));
        run.checkRepeat();
    }

    @Then("a checkpoint at second 390 holds the paid operation at progress {word} and recreates the same outcome")
    public void paidRestore(String progress) {
        var run = direct.fresh();
        run.advance(second(390));
        assertEquals(Optional.of(amount(progress)), run.pool("A").fundedProgress());
        assertEquals(Map.of(ENERGY, of(37, 33), WATER, amount(progress)), run.state.stock().balances());
        assertEquals(of(120000, 1213), run.state.deposits().get(ICE).remaining());
        compare(run.restore());
    }

    @Given("the colony opens with {long} ice and {word} ice storage")
    public void storage(long initial, String limit) {
        direct.initial = new Stock(Map.of(ICE, of(initial)));
        direct.storage = limit.equals("unlimited") ? Storage.UNLIMITED : new Storage(Map.of(ICE, amount(limit)));
    }

    @Then("the remaining deposit is {word} with {word} debited, {long} whole ice earned and {word} unfinished")
    public void balance(String reserve, String debit, long gross, String carry) {
        assertEquals(amount(reserve), direct.state.deposits().get(ICE).remaining());
        assertEquals(amount(debit), ice(direct, AdvanceResult::depositDebits));
        assertEquals(of(gross), ice(direct, AdvanceResult::grossExtraction));
        assertEquals(Map.of(ICE, amount(carry)), direct.state.remainder());
    }

    @Then("the colony holds {long} ice and lost {long} ice to overflow")
    public void overflow(long held, long lost) {
        assertEquals(of(held), direct.state.stock().available(ICE));
        assertEquals(of(lost), ice(direct, AdvanceResult::storageLoss));
    }

    @Then("observing the floor at minute 9 and restoring there preserves the final movements")
    public void frozenReserve() {
        var run = direct.fresh();
        run.advance(second(540));
        assertEquals(of(5, 2), run.state.deposits().get(ICE).remaining());
        assertEquals(of(1, 2), run.state.remainder().get(ICE));
        assertEquals(of(3, 2), ice(run, AdvanceResult::depositDebits));
        compare(run.restore());
    }

    @Given("another mine rated at {long} per hour starts at second {long}")
    public void activate(long rate, long time) {
        direct.inputs.add(new Activation(second(time), new Extraction(ICE, 1, of(rate))));
    }

    @Given("orders cost 1 ice at second 300, 2 ice at second 564 and 1 water at second 624")
    public void datedOrders() {
        direct.inputs.add(new Purchase("first ice", second(300), 1, ICE, ONE));
        direct.inputs.add(new Purchase("bill", second(564), 1, ICE, of(2)));
        direct.inputs.add(new Purchase("water", second(624), 1, WATER, ONE));
    }

    @Then("the two ice orders see 0 and 1 ice and both fail, and the water order succeeds at completion")
    public void phases() {
        var orders = orders(direct);
        assertEquals(3, orders.size());
        purchase(orders.get(0), "first ice", ZERO, ZERO);
        purchase(orders.get(1), "bill", ONE, ZERO);
        purchase(orders.get(2), "water", ONE, ONE);
    }

    @Then("splitting and restoring around activation, floor and funding preserves stock, paid work, withdrawals and order")
    public void compareCalendar() {
        var split = direct.fresh();
        for (long at : List.of(299L, 300L, 420L, 564L, 594L, 624L)) {
            split.advance(second(at));
            if (at == 564) {
                assertEquals(Optional.of(ZERO), split.pool("A").fundedProgress());
            }
            if (at == 594) {
                assertEquals(Optional.of(of(1, 2)), split.pool("A").fundedProgress());
            }
            compare(split.restore());
        }
        compare(split);
    }
}
