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

import static de.bwoester.coldfrontier.economycore.catalog.ResourceCatalog.*;
import static de.bwoester.coldfrontier.economycore.quantity.Quantity.of;
import static de.bwoester.coldfrontier.economycore.simulation.Upkeep.Candidate.*;

final class RecoveryFixture {
    static final ResourceCatalog CATALOG = ResourceCatalog.coldFrontier();
    static final Instant START = Instant.EPOCH, DUE = START.plusSeconds(8 * 3600);
    static final Proposal KEEP = Proposal.all(Map.of(incumbent("incumbent"), 1L));

    // A, B and blocked are due together. The incumbent runs throughout. Later is due one hour later.
    static Snapshot beforeRetry() {
        var sim = new ColonySimulation(decision -> KEEP);
        var demand = Map.of(ENERGY, of(1), IRON, of(1));
        var facilities = List.of(new BuildingType("A", demand, List.of(), Map.of(), Map.of()),
                new BuildingType("B", demand, List.of(), Map.of(), Map.of()),
                new BuildingType("blocked", Map.of(WATER, of(1)), List.of(), Map.of(), Map.of()),
                new BuildingType("incumbent", Map.of(), List.of(), Map.of(), Map.of()));
        var opening = sim.openOperating(START, new Stock(Map.of()), Storage.UNLIMITED, List.of(), List.of(),
                CATALOG, Map.of(), new Residents(0), facilities.stream().map(type -> type.units(1)).toList());
        var later = START.plusSeconds(3600);
        return sim.advance(opening.state(), later, CATALOG, List.of(new Completion(later,
                new BuildingType("later", Map.of(WATER, of(1)), List.of(), Map.of(), Map.of())))).state();
    }

    static List<EffectiveInput> relief(int energy) {
        return List.of(new Supply(DUE, IRON, of(1)), new Activation(DUE, new Extraction(ENERGY, 1, of(energy))));
    }
}
