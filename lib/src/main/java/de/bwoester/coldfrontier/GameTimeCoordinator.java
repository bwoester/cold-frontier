package de.bwoester.coldfrontier;

import de.bwoester.coldfrontier.data.Value;
import de.bwoester.coldfrontier.planet.Planet;
import de.bwoester.coldfrontier.time.GameTime;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.NavigableMap;
import java.util.TreeMap;

/** Advances colonies between effective game times, running each phase once at a shared boundary. */
public final class GameTimeCoordinator {
    private final Value<GameTime> savedTime;
    private final List<Planet> planets = new ArrayList<>();
    private final NavigableMap<GameTime, BoundaryInputs> inputs = new TreeMap<>();
    private GameTime now;
    private boolean opened;
    private boolean processing;

    public GameTimeCoordinator(Value<GameTime> savedTime, GameTime initialTime) {
        this.savedTime = savedTime;
        opened = savedTime.isPresent();
        now = opened ? savedTime.get() : initialTime;
    }

    public synchronized void add(Planet planet) {
        planets.add(planet);
    }

    public synchronized GameTime now() {
        return now;
    }

    public synchronized void scheduleSystemInput(GameTime time, Runnable input) {
        inputsAt(time).system().add(input);
    }

    public synchronized void schedulePlayerAction(GameTime time, Runnable action) {
        inputsAt(time).player().add(action);
    }

    private BoundaryInputs inputsAt(GameTime time) {
        int order = time.compareTo(now);
        if (order < 0 || (order == 0 && (opened || processing))) {
            throw new IllegalArgumentException("Inputs must be scheduled before processing their effective time");
        }
        return inputs.computeIfAbsent(time, ignored -> new BoundaryInputs(new ArrayList<>(), new ArrayList<>()));
    }

    public synchronized void advanceTo(Duration target) {
        advanceTo(GameTime.of(target));
    }

    public synchronized void advanceTo(GameTime target) {
        if (processing || target.compareTo(now) < 0) {
            throw new IllegalArgumentException("Cannot advance backwards or during a gameplay phase");
        }
        // Legacy commands without effective times enter at the current time when submitted.
        if (!opened || planets.stream().anyMatch(Planet::hasPendingPlayerInput)) {
            processBoundary(now);
        }
        while (now.compareTo(target) < 0) {
            GameTime boundary = inputs.isEmpty() ? null : inputs.firstKey();
            for (Planet planet : planets) {
                var change = planet.colony().nextChange().map(now::add);
                if (change.isPresent() && (boundary == null || change.get().compareTo(boundary) < 0)) {
                    boundary = change.get();
                }
            }
            if (boundary == null || boundary.compareTo(target) > 0) {
                advanceElapsed(target);
                save();
            } else {
                advanceElapsed(boundary);
                processBoundary(boundary);
            }
        }
    }

    private void advanceElapsed(GameTime end) {
        GameTime elapsed = end.subtract(now);
        planets.forEach(planet -> planet.colony().advanceWork(elapsed));
        now = end;
    }

    private void processBoundary(GameTime time) {
        processing = true;
        try {
            BoundaryInputs due = inputs.remove(time);
            if (due != null) {
                due.system().forEach(Runnable::run);
                due.player().forEach(Runnable::run);
            }
            planets.forEach(Planet::handleInput);
            planets.forEach(planet -> planet.colony().settleEarnedWork(time));
            planets.forEach(planet -> planet.colony().settleSupply(time));
            planets.forEach(planet -> planet.colony().applyShortfall(time));
            planets.forEach(Planet::handleQueuedUnits);
            planets.forEach(planet -> planet.colony().activateWork(time));
            opened = true;
            save();
        } finally {
            processing = false;
        }
    }

    private void save() {
        planets.forEach(planet -> planet.colony().save());
        savedTime.set(now);
    }

    private record BoundaryInputs(List<Runnable> system, List<Runnable> player) {}
}
