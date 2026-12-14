package de.bwoester.coldfrontier.economycore.simulation;

import de.bwoester.coldfrontier.economycore.catalog.ResourceCatalog;
import de.bwoester.coldfrontier.economycore.production.Extraction;
import de.bwoester.coldfrontier.economycore.production.Recipe;
import de.bwoester.coldfrontier.economycore.production.RecipePool;
import de.bwoester.coldfrontier.economycore.quantity.Quantity;
import de.bwoester.coldfrontier.economycore.simulation.ColonySimulation.*;
import de.bwoester.coldfrontier.economycore.simulation.Upkeep.Facility;
import de.bwoester.coldfrontier.economycore.stock.Stock;
import de.bwoester.coldfrontier.economycore.stock.Storage;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static de.bwoester.coldfrontier.economycore.catalog.ResourceCatalog.*;
import static de.bwoester.coldfrontier.economycore.catalog.ResourceCatalog.Settlement.*;
import static de.bwoester.coldfrontier.economycore.quantity.Quantity.*;

/** Settled, already funded checkpoints. No opening or fixture generation in timed calls. */
final class AdvancementFixtures {
    private static final Quantity ONE = of(1);
    private static final Residents PEOPLE = new Residents(100);
    private static final Extraction WATER_SOURCE = new Extraction(WATER, 1, PEOPLE.hourlyDemand());
    private static final Upkeep.Selection SUPPLIED = d -> { throw new AssertionError("Unexpected shortage"); };

    record Case(String name, Snapshot start, ResourceCatalog catalog, Upkeep.Selection selection, List<EffectiveInput> inputs) {}

    enum Mode { CONTROL, FUNDING, OUTPUT, UPKEEP, COMBINED }

    static Case stable(Mode mode, int rate, int count, boolean stagger, boolean generalist) {
        return stable(mode, rate, count, stagger, generalist, rate, ONE);
    }

    /** The generalist has one colony-wide ice claim shared by 200 extractors. */
    static Case generalist(Mode mode, int rate, int iceRate, Quantity paid, boolean stagger) {
        var fixture = stable(mode, rate, 25, stagger, true, iceRate, paid);
        String coverage = fixture.start().upkeep().paidCoverage().isEmpty() ? ""
                : "-c" + paid.numerator() + "of" + paid.denominator();
        String name = "G25-" + mode + "-r" + rate + "-u" + iceRate + coverage + (stagger ? "-stagger" : "-aligned");
        return new Case(name, fixture.start(), fixture.catalog(), fixture.selection(), fixture.inputs());
    }

    private static Case stable(Mode mode, int rate, int count, boolean stagger, boolean generalist,
                               int iceRate, Quantity paid) {
        if (generalist && 250 % count != 0) throw new IllegalArgumentException("Expected equal processor groups");
        boolean bills = mode == Mode.FUNDING || mode == Mode.COMBINED;
        boolean whole = mode == Mode.OUTPUT || mode == Mode.COMBINED;
        boolean prepaid = mode == Mode.UPKEEP || mode == Mode.COMBINED;
        var catalog = mode == Mode.COMBINED ? coldFrontier() : new ResourceCatalog(Map.of(
                WATER, CONTINUOUS, CHEMICAL_ELEMENTS, CONTINUOUS, IRON, bills ? DISCRETE : CONTINUOUS,
                STEEL, whole ? DISCRETE : CONTINUOUS, ICE, prepaid ? DISCRETE : CONTINUOUS));
        var facilities = new HashMap<String, Facility>();
        var pools = new ArrayList<RecipePool>();
        for (int i = 0; i < count; i++) {
            var recipe = new Recipe("r" + i, Map.of(IRON, ONE, CHEMICAL_ELEMENTS, ONE), Map.of(STEEL, ONE));
            pools.add(new RecipePool(recipe, of(rate, count), Optional.of(stagger ? of(i, count) : ZERO)));
        }
        var groups = new ArrayList<>(List.of(WATER_SOURCE));
        var storage = Storage.UNLIMITED;
        // Contributions are pooled before applying the opening coverage.
        if (generalist) {
            for (int i = 0; i < 1000; i++) {
                String id = "b" + i;
                var outputs = i < 200 ? List.of(new Extraction(CHEMICAL_ELEMENTS, 1, of(rate, 200)))
                        : i < 300 ? List.of(new Extraction(WATER, 1, PEOPLE.hourlyDemand().divide(of(100))))
                        : List.<Extraction>of();
                Map<String, Quantity> capacity = i >= 300 && i < 550 ? Map.of("r" + i % count, of(rate, 250)) : Map.of();
                Map<ResourceId, Quantity> stores = i >= 550 && i < 650 ? Map.of(STEEL, of(4L * rate)) : Map.of();
                Map<ResourceId, Quantity> upkeep = i < 200 ? Map.of(ICE, of(iceRate, 200)) : Map.of();
                facilities.put(id, new Facility(id, upkeep, outputs, capacity, stores));
            }
            groups.clear();
            groups.add(new Extraction(CHEMICAL_ELEMENTS, 200, of(rate, 200)));
            groups.add(new Extraction(WATER, 100, PEOPLE.hourlyDemand().divide(of(100))));
            storage = new Storage(Map.of(STEEL, of(400L * rate)));
        } else {
            groups.add(new Extraction(CHEMICAL_ELEMENTS, 1, of(rate)));
            facilities.put("plant", new Facility("plant", Map.of(ICE, of(iceRate)), List.of(), Map.of(), Map.of()));
        }
        var balances = Map.of(IRON, of(rate * 400L), ICE, of(iceRate * 400L));
        var state = new Upkeep.State(facilities, facilities.keySet(), prepaid ? Map.of(ICE, paid) : Map.of(), Map.of());
        var start = new Snapshot(Instant.EPOCH, new Stock(balances), groups, Map.of(),
                pools, storage, Map.of(), PEOPLE, state);
        return new Case((generalist ? "generalist-" : "") + mode + "-" + rate + "-" + count
                + (stagger ? "-stagger" : "-aligned"), start, catalog, SUPPLIED, List.of());
    }

    enum Retry { DIRECT, RECIPE, FAIL }

    static Case recovery(Retry kind, int deadlines, int due) {
        var facilities = new HashMap<String, Facility>();
        var pending = new HashMap<String, Quantity>();
        var active = new HashSet<String>();
        for (int i = due; i < 6000; i++) {
            String id = "installed" + i;
            facilities.put(id, new Facility(id, Map.of(), List.of(), Map.of(), Map.of()));
            active.add(id);
        }
        for (int i = 0; i < due; i++) {
            String id = "retry" + i;
            facilities.put(id, new Facility(id, Map.of(ENERGY, ONE), List.of(), Map.of(), Map.of()));
            pending.put(id, of(8L * (1 + i % deadlines), deadlines));
        }
        // Start each new increment of recipe supply exactly when needed. Otherwise a prefilled
        // energy buffer could satisfy the direct check and hide the recipe-dependent path.
        var groups = new ArrayList<>(List.of(WATER_SOURCE));
        var inputs = new ArrayList<EffectiveInput>();
        if (kind == Retry.RECIPE) {
            for (int wave = 1; wave <= deadlines; wave++) {
                inputs.add(new Activation(Instant.EPOCH.plusSeconds(28800L * wave / deadlines),
                        new Extraction(CHEMICAL_ELEMENTS, 1, of(due, deadlines))));
            }
        } else groups.add(new Extraction(CHEMICAL_ELEMENTS, 1, of(due)));
        var product = kind == Retry.RECIPE ? ENERGY : WATER;
        if (kind == Retry.DIRECT) groups.add(new Extraction(ENERGY, 1, of(due)));
        var recipe = new Recipe("plant", Map.of(CHEMICAL_ELEMENTS, ONE), Map.of(product, ONE));
        var pool = new RecipePool(recipe, of(due), Optional.of(ZERO));
        var start = new Snapshot(Instant.EPOCH, new Stock(Map.of()), groups, Map.of(), List.of(pool),
                Storage.UNLIMITED, Map.of(), PEOPLE, new Upkeep.State(facilities, active, Map.of(), pending));
        Upkeep.Selection reject = d -> new Upkeep.Proposal(active, List.of());
        return new Case(kind + "-" + deadlines + "-" + due, start, coldFrontier(), kind == Retry.FAIL ? reject : SUPPLIED, inputs);
    }

    static Case completion() {
        var fixture = stable(Mode.COMBINED, 10, 1, false, false);
        var consumer = new Facility("new", Map.of(CHEMICAL_ELEMENTS, ONE), List.of(), Map.of(), Map.of());
        var at = Instant.EPOCH.plusSeconds(3600);
        return new Case("completion", fixture.start(), fixture.catalog(), SUPPLIED,
                List.of(new Activation(at, new Extraction(CHEMICAL_ELEMENTS, 1, ONE)), new Completion(at, consumer)));
    }

    // OrderedRecoveryTest variants with an exactly supplied resident claim and an eight-hour deadline.
    enum Loop { IDENTICAL, HETEROGENEOUS, INDEPENDENT, WEAK, STOCK }

    static Case coupled(Loop kind) {
        var facilities = new HashMap<String, Facility>();
        var selected = new ArrayList<String>();
        var inputs = new ArrayList<EffectiveInput>();
        var due = Instant.EPOCH.plusSeconds(28800);
        inputs.add(new Activation(due, new Extraction(ENERGY, 1, ONE)));
        boolean mines = kind != Loop.IDENTICAL && kind != Loop.HETEROGENEOUS;
        if (mines) {
            for (int i = 0; i < 20; i++) {
                String id = "mine" + i;
                var outputs = new ArrayList<>(List.of(new Extraction(ICE, 1, ONE)));
                if (kind != Loop.INDEPENDENT) outputs.add(new Extraction(ENERGY, 1, of(1, 100)));
                facilities.put(id, new Facility(id, Map.of(CHEMICAL_ELEMENTS, ONE), outputs, Map.of(), Map.of()));
                selected.add(id);
            }
            if (kind == Loop.STOCK) inputs.add(new Supply(due, CHEMICAL_ELEMENTS, of(20)));
            else inputs.add(new Activation(due, new Extraction(CHEMICAL_ELEMENTS, 1, of(25))));
        } else selected.add("pump0");
        int pumps = mines ? 2 : 20;
        for (int i = 0; i < pumps; i++) {
            String id = "pump" + i;
            var flow = kind == Loop.HETEROGENEOUS ? of(1001 + i, 1000) : ONE;
            facilities.put(id, new Facility(id, Map.of(ENERGY, ONE),
                    List.of(new Extraction(WATER, 1, flow)), Map.of(), Map.of()));
        }
        facilities.put("z", new Facility("z", Map.of(WATER, of(mines ? 2 : 10)),
                List.of(new Extraction(ENERGY, 1, of(pumps))), Map.of(), Map.of()));
        var pending = new HashMap<String, Quantity>();
        facilities.keySet().forEach(id -> pending.put(id, of(8)));
        var state = new Upkeep.State(facilities, Set.of(), Map.of(), pending);
        var start = new Snapshot(Instant.EPOCH, new Stock(Map.of()), List.of(WATER_SOURCE), Map.of(), List.of(),
                Storage.UNLIMITED, Map.of(), PEOPLE, state);
        var keep = new Upkeep.Proposal(Set.copyOf(selected), selected);
        return new Case(kind.name(), start, coldFrontier(), decision -> {
            if (!decision.feasible().test(keep)) throw new AssertionError();
            return keep;
        }, inputs);
    }
}
