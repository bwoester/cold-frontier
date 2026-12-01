package de.bwoester.coldfrontier.acceptance.prototype;

import de.bwoester.coldfrontier.acceptance.SimulationAudit;
import de.bwoester.coldfrontier.planet.ColonyEvent;
import de.bwoester.coldfrontier.prototype.testing.InMemoryPlanetSimulation;
import de.bwoester.coldfrontier.resources.ResourceType;
import de.bwoester.coldfrontier.time.GameTime;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

final class GameTimeAudit implements SimulationAudit {
    private final InMemoryPlanetSimulation simulation;
    private List<Audit> latest = List.of();

    GameTimeAudit(InMemoryPlanetSimulation simulation) {
        this.simulation = simulation;
    }

    void advanceTo(Duration time) {
        int before = simulation.colonyEvents().size();
        simulation.coordinator().advanceTo(time);
        var after = simulation.colonyEvents();
        latest = after.subList(before, after.size()).stream().map(GameTimeAudit::project).toList();
    }

    @Override
    public List<Audit> audit() {
        return simulation.colonyEvents().stream().map(GameTimeAudit::project).toList();
    }

    @Override
    public List<Audit> latestAudit() {
        return latest;
    }

    static Duration duration(GameTime time) {
        var parts = time.numerator().divideAndRemainder(time.denominator());
        if (parts[1].signum() != 0) {
            throw new IllegalStateException("Scenario requires whole-nanosecond timestamps");
        }
        return Duration.ofNanos(parts[0].longValueExact());
    }

    private static Audit project(ColonyEvent event) {
        return new Audit(event.kind().name(), duration(event.time()), event.subject(),
                names(event.amounts()), names(event.eligibleStock()), names(event.previousCapacity()),
                names(event.output()));
    }

    private static <T> Map<String, T> names(Map<ResourceType, T> amounts) {
        var result = new TreeMap<String, T>();
        amounts.forEach((type, amount) -> result.put(type.name(), amount));
        return Map.copyOf(result);
    }
}
