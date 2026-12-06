package de.bwoester.coldfrontier.economycore.acceptance;

import de.bwoester.coldfrontier.acceptance.ExtractionTestEngine;
import de.bwoester.coldfrontier.economycore.catalog.ResourceCatalog;
import de.bwoester.coldfrontier.economycore.catalog.ResourceCatalog.ResourceId;
import de.bwoester.coldfrontier.economycore.production.Extraction;
import de.bwoester.coldfrontier.economycore.quantity.Quantity;
import de.bwoester.coldfrontier.economycore.simulation.ColonySimulation;
import de.bwoester.coldfrontier.economycore.simulation.ColonySimulation.Activation;
import de.bwoester.coldfrontier.economycore.simulation.ColonySimulation.AdvanceResult;
import de.bwoester.coldfrontier.economycore.simulation.ColonySimulation.Snapshot;
import de.bwoester.coldfrontier.economycore.stock.Stock;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;

/** Adapter for the shared, prepaid and independently eligible mine fixtures. */
public final class IronExtractionAdapter implements ExtractionTestEngine {
    private static final ResourceId IRON = new ResourceId("iron");
    private Snapshot state;
    private List<Activation> calendar;
    private AdvanceResult latest;

    @Override
    public void startWithCompletedMines(MineFixture fixture, long completedMines) {
        BigDecimal carry = fixture.retainedIron().setScale(Math.max(0, fixture.retainedIron().scale()));
        Quantity progress = new Quantity(carry.unscaledValue(), BigInteger.TEN.pow(carry.scale()));
        var groups = completedMines == 0 ? List.<Extraction>of()
                : List.of(new Extraction(IRON, completedMines, Quantity.of(fixture.ironPerHour())));
        state = new Snapshot(Instant.EPOCH.plus(fixture.startTime()),
                new Stock(Map.of(IRON, Quantity.of(fixture.availableIron()))), groups, Map.of(IRON, progress));
        calendar = List.of();
    }

    @Override
    public void startWithMineUnderConstruction(MineFixture fixture, long completedMines, Duration completionTime) {
        startWithCompletedMines(fixture, completedMines);
        calendar = List.of(new Activation(Instant.EPOCH.plus(completionTime),
                new Extraction(IRON, 1, Quantity.of(fixture.ironPerHour()))));
    }

    @Override
    public void advanceTo(Duration gameTime) {
        Instant target = Instant.EPOCH.plus(gameTime);
        var due = calendar.stream().filter(input -> input.effectiveAt().isAfter(state.settledThrough())
                && !input.effectiveAt().isAfter(target)).toList();
        latest = new ColonySimulation().advance(state, target, ResourceCatalog.coldFrontier(), due);
        state = latest.state();
    }

    @Override
    public IronState readIron() {
        Quantity available = state.stock().available(IRON);
        Quantity carry = state.remainder().getOrDefault(IRON, Quantity.ZERO);
        return new IronState(Duration.between(Instant.EPOCH, state.settledThrough()),
                available.numerator().longValueExact(),
                new BigDecimal(carry.numerator()).divide(new BigDecimal(carry.denominator())));
    }

    @Override
    public MineStatus readMineStatus(long mineNumber) {
        long operating = state.extraction().stream().mapToLong(Extraction::operatingCount).sum();
        return mineNumber <= operating ? MineStatus.OPERATIONAL : MineStatus.UNDER_CONSTRUCTION;
    }

    @Override
    public boolean latestAdvanceHasEffects() {
        return !latest.grossExtraction().isEmpty() || !latest.purchases().isEmpty();
    }
}
