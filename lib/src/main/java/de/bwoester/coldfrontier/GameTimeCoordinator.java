package de.bwoester.coldfrontier;

import de.bwoester.coldfrontier.data.Value;
import de.bwoester.coldfrontier.planet.Planet;
import de.bwoester.coldfrontier.time.GameTime;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.NavigableMap;
import java.util.TreeMap;

/**
 * Advances registered colonies on a shared game clock. The coordinator gives
 * simultaneous actions and economic changes a consistent order regardless of how
 * a caller subdivides an advance.
 *
 * <p>The next boundary is the earliest scheduled input or colony work threshold.
 * Colonies accrue work at the rates in effect before that boundary. They then
 * process system inputs, player actions, earned output, supply, shutdowns and
 * new work in that order. All colonies finish each phase before the next starts.
 *
 * <p>For example, if a power plant produces one energy unit at the instant upkeep needs
 * one, the supply phase can spend that unit. A caller can stop just before that
 * instant to observe partial progress. The same payment is still due at the
 * original instant.
 */
public final class GameTimeCoordinator {
    private final Value<GameTime> savedTime;
    private final List<Planet> planets = new ArrayList<>();
    private final NavigableMap<GameTime, BoundaryInputs> inputs = new TreeMap<>();
    private GameTime now;
    private boolean opened;
    private boolean processing;
    private boolean interruptedAdvance;

    /**
     * Restores the game clock from storage or uses the supplied starting time.
     * A saved clock marks an already opened simulation. A fresh clock runs its
     * opening phases the first time it advances.
     *
     * @param savedTime storage for the exact game clock
     * @param initialTime starting time used when storage has no value
     */
    public GameTimeCoordinator(Value<GameTime> savedTime, GameTime initialTime) {
        this.savedTime = savedTime;
        opened = savedTime.isPresent();
        now = opened ? savedTime.get() : initialTime;
    }

    /**
     * Registers a planet whose colony will advance and settle with the shared clock.
     *
     * @param planet planet with a game-time economy enabled via
     *         {@link Planet#enableGameTime}
     */
    public synchronized void add(Planet planet) {
        planets.add(planet);
    }

    /**
     * Reads the simulation clock for timestamping observations or scheduling inputs.
     *
     * @return the current time in game nanoseconds
     */
    public synchronized GameTime now() {
        return now;
    }

    /**
     * Queues an opening system input, such as due resident demand. Inputs at the
     * same time run in registration order before any scheduled player actions.
     * The callback queue is held in memory.
     *
     * @param time absolute game time before its phases have opened
     * @param input work to perform in the opening system phase
     * @throws IllegalArgumentException if the time is in the past or already open
     */
    public synchronized void scheduleSystemInput(GameTime time, Runnable input) {
        inputsAt(time).system().add(input);
    }

    /**
     * Queues a player action so it sees opening system changes and the stock
     * available before earned output is credited. Actions at the same time run in
     * registration order. If an action throws a runtime exception, the other
     * actions and phases at that time still run. The coordinator reports the
     * failure after saving the boundary. Callbacks are responsible for keeping
     * their own changes consistent on failure. The queue is held in memory.
     *
     * @param time absolute game time before its phases have opened
     * @param action work to perform in the player phase
     * @throws IllegalArgumentException if the time is in the past or already open
     */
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

    /**
     * Advances to an absolute time expressed as a Java duration. Conversion to
     * exact game nanoseconds delegates scheduling to {@link #advanceTo(GameTime)}.
     *
     * @param target time measured from game time zero
     * @throws IllegalArgumentException if the target precedes the clock or an advance is running
     * @see #advanceTo(GameTime)
     */
    public synchronized void advanceTo(Duration target) {
        advanceTo(GameTime.of(target));
    }

    /**
     * Advances through every due boundary up to and including the given time.
     * After each boundary the coordinator reads the resulting rates and schedules
     * again. At a target between events it saves elapsed progress without running
     * another set of phases. The initial opening and queued legacy player inputs
     * are processed at the current clock before advancing elapsed work.
     *
     * <p>For example, if a player action throws at the first production event,
     * that event and any due upkeep are settled before the failure is reported.
     * A subsequent advance starts from the settled time. A failure outside
     * player callbacks can leave the advance incomplete and prevents this
     * coordinator from advancing again.
     *
     * @param target absolute time in game nanoseconds, including fractional nanoseconds
     * @throws IllegalArgumentException if the target precedes the clock or an advance is running
     * @throws IllegalStateException if an earlier advance was left incomplete
     * @throws RuntimeException the first player callback failure after settlement, with later failures suppressed
     */
    public synchronized void advanceTo(GameTime target) {
        if (processing || target.compareTo(now) < 0) {
            throw new IllegalArgumentException("Cannot advance backwards or during an advance");
        }
        if (interruptedAdvance) {
            throw new IllegalStateException("Cannot continue after an incomplete advance");
        }

        RuntimeException actionFailure;
        processing = true;
        try {
            actionFailure = advanceUntil(target);
        } catch (RuntimeException | Error failure) {
            interruptedAdvance = true;
            throw failure;
        } finally {
            processing = false;
        }
        if (actionFailure != null) {
            throw actionFailure;
        }
    }

    private RuntimeException advanceUntil(GameTime target) {
        // Legacy commands without effective times enter at the current time when submitted.
        RuntimeException actionFailure = null;
        if (!opened || planets.stream().anyMatch(Planet::hasPendingPlayerInput)) {
            actionFailure = processBoundary(now);
        }
        while (actionFailure == null && now.compareTo(target) < 0) {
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
                actionFailure = processBoundary(boundary);
            }
        }
        return actionFailure;
    }

    private void advanceElapsed(GameTime end) {
        GameTime elapsed = end.subtract(now);
        planets.forEach(planet -> planet.colony().advanceWork(elapsed));
        now = end;
    }

    private RuntimeException processBoundary(GameTime time) {
        BoundaryInputs due = inputs.remove(time);
        RuntimeException actionFailure = null;
        if (due != null) {
            due.system().forEach(Runnable::run);
            actionFailure = runPlayerActions(due.player());
        }
        planets.forEach(Planet::handleInput);
        planets.forEach(planet -> planet.colony().settleEarnedWork(time));
        planets.forEach(planet -> planet.colony().settleSupply(time));
        planets.forEach(planet -> planet.colony().applyShortfall(time));
        planets.forEach(Planet::handleQueuedUnits);
        planets.forEach(planet -> planet.colony().activateWork(time));
        save();
        opened = true;
        return actionFailure;
    }

    private static RuntimeException runPlayerActions(List<Runnable> actions) {
        RuntimeException firstFailure = null;
        for (Runnable action : actions) {
            try {
                action.run();
            } catch (RuntimeException failure) {
                if (firstFailure == null) {
                    firstFailure = failure;
                } else if (firstFailure != failure) {
                    firstFailure.addSuppressed(failure);
                }
            }
        }
        return firstFailure;
    }

    private void save() {
        planets.forEach(planet -> planet.colony().save());
        savedTime.set(now);
    }

    private record BoundaryInputs(List<Runnable> system, List<Runnable> player) {}
}
