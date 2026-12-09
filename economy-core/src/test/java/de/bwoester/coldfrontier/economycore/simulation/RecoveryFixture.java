package de.bwoester.coldfrontier.economycore.simulation;

import de.bwoester.coldfrontier.economycore.catalog.ResourceCatalog;
import de.bwoester.coldfrontier.economycore.production.Extraction;
import de.bwoester.coldfrontier.economycore.simulation.ColonySimulation.*;
import de.bwoester.coldfrontier.economycore.simulation.Upkeep.*;
import de.bwoester.coldfrontier.economycore.stock.Stock;
import de.bwoester.coldfrontier.economycore.stock.Storage;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static de.bwoester.coldfrontier.economycore.catalog.ResourceCatalog.*;
import static de.bwoester.coldfrontier.economycore.quantity.Quantity.of;

final class RecoveryFixture {
    static final ResourceCatalog CATALOG = ResourceCatalog.coldFrontier();
    static final Instant START = Instant.EPOCH, DUE = START.plusSeconds(8 * 3600);
    static final Proposal KEEP = new Proposal(Set.of("incumbent"), List.of());

    // A, B and blocked are due together. The incumbent runs throughout. Later is due one hour later.
    static Snapshot beforeRetry() {
        var sim = new ColonySimulation(decision -> KEEP);
        var demand = Map.of(ENERGY, of(1), IRON, of(1));
        var facilities = List.of(new Facility("A", demand, List.of(), Map.of(), Map.of()),
                new Facility("B", demand, List.of(), Map.of(), Map.of()),
                new Facility("blocked", Map.of(WATER, of(1)), List.of(), Map.of(), Map.of()),
                new Facility("incumbent", Map.of(), List.of(), Map.of(), Map.of()));
        var opening = sim.openOperating(START, new Stock(Map.of()), Storage.UNLIMITED, List.of(), List.of(),
                CATALOG, Map.of(), new Residents(0), facilities);
        var later = START.plusSeconds(3600);
        return sim.advance(opening.state(), later, CATALOG, List.of(new Completion(later,
                new Facility("later", Map.of(WATER, of(1)), List.of(), Map.of(), Map.of())))).state();
    }

    static List<EffectiveInput> relief(int energy) {
        return List.of(new Supply(DUE, IRON, of(1)), new Activation(DUE, new Extraction(ENERGY, 1, of(energy))));
    }
}
