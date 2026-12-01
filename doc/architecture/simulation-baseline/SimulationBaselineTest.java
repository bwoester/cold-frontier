package de.bwoester.coldfrontier;

import de.bwoester.coldfrontier.accounting.AccountingService;
import de.bwoester.coldfrontier.accounting.PlanetResourceSetMsg;
import de.bwoester.coldfrontier.accounting.ResourceSetMsg;
import de.bwoester.coldfrontier.buildings.Building;
import de.bwoester.coldfrontier.buildings.BuildingMsg;
import de.bwoester.coldfrontier.prototype.testing.InMemoryPlanetSimulation;
import de.bwoester.coldfrontier.resources.ResourceAmounts;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static de.bwoester.coldfrontier.resources.ResourceType.IRON;
import static org.junit.jupiter.api.Assertions.assertEquals;

class SimulationBaselineTest {
    private static final Duration HOUR = Duration.ofHours(1);
    private static final List<long[]> CASES = List.of(
            new long[]{0}, new long[]{10}, new long[]{3600}, new long[]{10000},
            new long[]{101, 103, 107, 109, 113, 127, 131, 137, 139, 149});

    @Test
    void compareOneHour() {
        System.out.printf("java=%s os=%s arch=%s cpus=%d%n", System.getProperty("java.version"),
                System.getProperty("os.name"), System.getProperty("os.arch"),
                Runtime.getRuntime().availableProcessors());
        for (long[] rates : CASES) {
            for (int repetition = 0; repetition < 4; repetition++) {
                run(rates, false, repetition);
                run(rates, true, repetition);
            }
        }
    }

    private static void run(long[] rates, boolean gameTime, int repetition) {
        var colonies = Arrays.stream(rates).mapToObj(SimulationBaselineTest::colony).toList();
        var first = colonies.getFirst();
        for (var colony : colonies.subList(1, colonies.size())) {
            first.ticker().add(colony.planet());
            first.coordinator().add(colony.planet());
        }
        var offsets = colonies.stream().map(colony -> colony.data().getData().size()).toList();

        GameTimeCoordinator.baselineBoundaries = 0;
        GameTimeCoordinator.baselineEvaluations = 0;
        TickCoordinator.baselineEvaluations = 0;
        AccountingService.baselineAttempts = 0;
        long start = System.nanoTime();
        if (gameTime) {
            first.coordinator().advanceTo(HOUR);
        } else {
            first.ticker().advanceTo(HOUR);
        }
        long wallNanos = System.nanoTime() - start;

        long writes = 0;
        long checkpoints = 0;
        long transactions = 0;
        long audit = 0;
        for (int i = 0; i < colonies.size(); i++) {
            var colony = colonies.get(i);
            assertEquals(rates[i], colony.account().getBalance().amountOf(IRON));
            var history = colony.data().getData();
            for (var entry : history.subList(offsets.get(i), history.size())) {
                writes++;
                switch (entry.bucketAndKey().key()) {
                    case "game-time", "tick", "colony-state", "remainder" -> checkpoints++;
                    case "transactions" -> transactions++;
                    case "colony-events" -> audit++;
                }
            }
        }
        long boundaries = gameTime ? GameTimeCoordinator.baselineBoundaries : first.tick().get();
        long evaluations = gameTime ? GameTimeCoordinator.baselineEvaluations : TickCoordinator.baselineEvaluations;
        if (repetition > 0) {
            System.out.printf("rates=%s engine=%s repetition=%d boundaries=%d evaluations=%d "
                            + "ledgerAttempts=%d transactions=%d audit=%d checkpointWrites=%d writes=%d wallNs=%d%n",
                    Arrays.toString(rates), gameTime ? "game-time" : "fixed-tick", repetition,
                    boundaries, evaluations, AccountingService.baselineAttempts, transactions, audit,
                    checkpoints, writes, wallNanos);
        }
    }

    private static InMemoryPlanetSimulation colony(long rate) {
        var empty = ResourceSetMsg.createDefault();
        var mine = new BuildingMsg("baseline", 1, empty,
                new ResourceSetMsg(new PlanetResourceSetMsg(Map.of(IRON, rate)), 0), ResourceAmounts.EMPTY);
        return InMemoryPlanetSimulation.create(Duration.ofSeconds(1), building -> mine,
                rate == 0 ? Map.of() : Map.of(Building.IRON_MINE, 1L), empty.planetResources(), empty);
    }
}
