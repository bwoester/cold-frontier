package de.bwoester.coldfrontier.economycore.acceptance;

import de.bwoester.coldfrontier.economycore.catalog.ResourceCatalog;
import de.bwoester.coldfrontier.economycore.catalog.ResourceCatalog.ResourceId;
import de.bwoester.coldfrontier.economycore.catalog.ResourceCatalog.Settlement;
import de.bwoester.coldfrontier.economycore.production.Deposit;
import de.bwoester.coldfrontier.economycore.production.Extraction;
import de.bwoester.coldfrontier.economycore.production.Recipe;
import de.bwoester.coldfrontier.economycore.production.RecipePool;
import de.bwoester.coldfrontier.economycore.quantity.Quantity;
import de.bwoester.coldfrontier.economycore.simulation.ColonySimulation;
import de.bwoester.coldfrontier.economycore.simulation.ColonySimulation.*;
import de.bwoester.coldfrontier.economycore.simulation.Upkeep;
import de.bwoester.coldfrontier.economycore.stock.Stock;
import de.bwoester.coldfrontier.economycore.stock.Storage;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Supplies terms, eligible capacity and dated inputs. All observations come from public results. */
public final class ColonyFixture {
    final Map<ResourceId, Settlement> modes = new HashMap<>(ResourceCatalog.coldFrontier().resources());
    final List<EffectiveInput> inputs = new ArrayList<>();
    List<RecipePool> pools = List.of();
    List<Extraction> groups = List.of();
    Map<ResourceId, Deposit> deposits = Map.of();
    Residents residents = new Residents(0);
    Storage storage = Storage.UNLIMITED;
    Stock initial = new Stock(Map.of());
    Snapshot state;
    final List<AdvanceResult> results = new ArrayList<>();
    ColonySimulation simulation = new ColonySimulation();
    List<Upkeep.Batch> facilities = List.of();

    static ResourceId id(String name) { return new ResourceId(name); }
    static Instant minute(long value) { return Instant.EPOCH.plusSeconds(60 * value); }

    void open() {
        record(simulation.openOperating(Instant.EPOCH, initial, storage, groups, pools, new ResourceCatalog(modes), deposits,
                residents, facilities));
    }

    void advance(Instant time) {
        if (state == null) {
            open();
        }
        var start = new Upkeep.Time(state.settledThrough());
        var end = new Upkeep.Time(time);
        var window = inputs.stream().filter(input -> input.exactTime().compareTo(start) > 0
                && input.exactTime().compareTo(end) <= 0).toList();
        record(simulation.advance(state, time, new ResourceCatalog(modes), window));
    }

    private void record(AdvanceResult result) {
        results.add(result);
        state = result.state();
    }

    ColonyFixture fresh() {
        var copy = new ColonyFixture();
        copy.modes.putAll(modes);
        copy.inputs.addAll(inputs);
        copy.pools = pools;
        copy.initial = initial;
        copy.groups = groups;
        copy.deposits = deposits;
        copy.storage = storage;
        copy.residents = residents;
        copy.simulation = simulation;
        copy.facilities = facilities;
        return copy;
    }

    ColonyFixture restore() {
        var copy = fresh();
        var depositsAtRestore = new HashMap<ResourceId, Deposit>();
        state.deposits().forEach((id, deposit) -> depositsAtRestore.put(id,
                new Deposit(deposit.parameters(), deposit.remaining())));
        copy.state = new Snapshot(state.settledThrough(), new Stock(state.stock().balances()), state.extraction(),
                state.remainder(), state.pools().stream().map(pool ->
                        new RecipePool(pool.recipe(), pool.operationsPerHour(), pool.fundedProgress())).toList(),
                new Storage(state.storage().finite()), depositsAtRestore, state.residents(), state.upkeep());
        // Retain already observed results only in the test observer, outside the restored kernel.
        copy.results.addAll(results);
        return copy;
    }

    RecipePool pool(String name) {
        return state.pools().stream().filter(p -> p.recipe().id().equals(name)).findFirst().orElseThrow();
    }

    RecipeMovements total(String name) {
        var used = new HashMap<ResourceId, Quantity>();
        var made = new HashMap<ResourceId, Quantity>();
        Quantity completed = Quantity.ZERO;
        for (var result : results) {
            var movement = result.recipes().get(name);
            if (movement != null) {
                movement.consumed().forEach((id, amount) -> used.merge(id, amount, Quantity::add));
                movement.produced().forEach((id, amount) -> made.merge(id, amount, Quantity::add));
                completed = completed.add(movement.completed());
            }
        }
        return new RecipeMovements(used, made, completed);
    }

    void checkRepeat() {
        var before = state;
        var rate = results.getLast().drinkingWater().servedPerHour();
        advance(before.settledThrough());
        assertEquals(new AdvanceResult(before, Map.of(), List.of(), Map.of(), Map.of(), List.of(), Map.of(), List.of(), Map.of(),
                new DrinkingWater(Quantity.ZERO, Quantity.ZERO, rate), new Upkeep.Movements(Map.of(), Map.of(), List.of()), List.of()),
                results.getLast());
    }

    void singlePool(long rate, Map<ResourceId, Quantity> inputs, Map<ResourceId, Quantity> outputs) {
        pools = List.of(new RecipePool(new Recipe("A", inputs, outputs), Quantity.of(rate)));
    }
}
