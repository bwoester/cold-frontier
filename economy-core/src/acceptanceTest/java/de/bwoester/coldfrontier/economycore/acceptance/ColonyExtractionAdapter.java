package de.bwoester.coldfrontier.economycore.acceptance;

import de.bwoester.coldfrontier.economycore.catalog.ResourceCatalog;
import de.bwoester.coldfrontier.economycore.catalog.ResourceCatalog.ResourceId;
import de.bwoester.coldfrontier.economycore.catalog.ResourceCatalog.Settlement;
import de.bwoester.coldfrontier.economycore.production.Extraction;
import de.bwoester.coldfrontier.economycore.quantity.Quantity;
import de.bwoester.coldfrontier.economycore.simulation.ColonySimulation;
import de.bwoester.coldfrontier.economycore.simulation.ColonySimulation.AdvanceResult;
import de.bwoester.coldfrontier.economycore.simulation.ColonySimulation.Decision;
import de.bwoester.coldfrontier.economycore.simulation.ColonySimulation.Purchase;
import de.bwoester.coldfrontier.economycore.simulation.ColonySimulation.Snapshot;
import de.bwoester.coldfrontier.economycore.stock.Stock;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;

final class ColonyExtractionAdapter implements ExtractionScenario {
    private final ColonySimulation simulation = new ColonySimulation();
    private ResourceId resource;
    private ResourceCatalog catalog;
    private Snapshot state;
    private Quantity price;
    private AdvanceResult latest;
    private PurchaseObservation purchase;

    @Override
    public void openWithBrine(String name, long extractorCount, long hourlyRate) {
        ResourceId brine = new ResourceId(name);
        open(brine, new ResourceCatalog(Map.of(brine, Settlement.CONTINUOUS)), extractorCount, hourlyRate);
    }

    @Override
    public void openWithChemicalElements() {
        open(new ResourceId("chemical-elements"), ResourceCatalog.coldFrontier(), 1, 1);
    }

    private void open(ResourceId id, ResourceCatalog definitions, long count, long hourlyRate) {
        resource = id;
        catalog = definitions;
        state = new Snapshot(Instant.EPOCH, new Stock(Map.of()), List.of(
                new Extraction(id, count, Quantity.of(hourlyRate))));
    }

    @Override
    public void allowOrderForOnePart() {
        price = Quantity.of(1);
    }

    @Override
    public void purchaseAt(Duration time) {
        Instant effectiveAt = Instant.EPOCH.plus(time);
        advanceTo(effectiveAt, List.of(new Purchase("one-part", effectiveAt, 1, resource, price)));
        var outcome = latest.purchases().getFirst();
        purchase = new PurchaseObservation(decimal(outcome.available()), outcome.decision() == Decision.ACCEPTED);
    }

    @Override
    public void observe(Duration time) {
        advanceTo(Instant.EPOCH.plus(time), List.of());
    }

    private void advanceTo(Instant target, List<Purchase> purchases) {
        latest = simulation.advance(state, target, catalog, purchases);
        state = latest.state();
    }

    @Override
    public ExtractionScenario restore() {
        var restored = new ColonyExtractionAdapter();
        restored.resource = resource;
        restored.catalog = catalog;
        restored.state = new Snapshot(state.settledThrough(), state.stock(), state.extraction());
        restored.price = price;
        return restored;
    }

    @Override
    public BigDecimal stock() {
        return decimal(state.stock().available(resource));
    }

    @Override
    public BigDecimal grossExtraction() {
        return decimal(latest.grossExtraction().getOrDefault(resource, Quantity.ZERO));
    }

    @Override
    public PurchaseObservation purchase() {
        return purchase;
    }

    @Override
    public boolean emittedPurchase() {
        return !latest.purchases().isEmpty();
    }

    private static BigDecimal decimal(Quantity quantity) {
        return new BigDecimal(quantity.numerator()).divide(new BigDecimal(quantity.denominator()));
    }
}
