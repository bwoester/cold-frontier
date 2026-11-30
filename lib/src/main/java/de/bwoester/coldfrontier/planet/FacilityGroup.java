package de.bwoester.coldfrontier.planet;

import de.bwoester.coldfrontier.time.GameTime;

import java.math.BigInteger;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Counts completed buildings of one type and retains the ages needed for
 * shutdown decisions. Prepared buildings share a count at game time zero.
 * Later operating completions normally cost one primitive long each.
 * An exact timestamp outside that representation uses the sparse side map.
 * Stopped buildings need only a count because they cannot be selected again.
 *
 * @param preparedOperating operating buildings prepared at time zero
 * @param shutDown completed buildings that no longer contribute capacity
 * @param completedNanos whole-nanosecond completion times in chronological order
 * @param exactCompletions exact timestamps for array positions that cannot use a long
 */
public record FacilityGroup(long preparedOperating, long shutDown, long[] completedNanos,
                            Map<Integer, GameTime> exactCompletions) {
    /** Creates an immutable snapshot that can be shared between advances. */
    public FacilityGroup {
        completedNanos = completedNanos.clone();
        exactCompletions = Map.copyOf(exactCompletions);
    }

    /** Returns a copy of the compact timestamp array for persistence. */
    @Override
    public long[] completedNanos() {
        return completedNanos.clone();
    }

    /**
     * Prepares a group with no construction history after time zero.
     * @param operating number of initially operating buildings
     * @return the prepared group
     */
    public static FacilityGroup prepared(long operating) {
        return new FacilityGroup(operating, 0, new long[0], Map.of());
    }

    /**
     * Counts the buildings contributing to pooled rates in constant time.
     * @return the operating count
     */
    public long operatingCount() {
        return Math.addExact(preparedOperating, completedNanos.length);
    }

    /**
     * Reads an exact completion time without materializing a building record.
     * Prepared buildings occupy the first positions and share time zero.
     * @param index zero-based index among operating buildings
     * @return the construction completion time
     */
    public GameTime completionAt(long index) {
        if (index < 0 || index >= operatingCount()) {
            throw new IndexOutOfBoundsException(Long.toString(index));
        }
        return index < preparedOperating ? GameTime.ZERO : historyAt(Math.toIntExact(index - preparedOperating));
    }

    /**
     * Finds the newest operating completion for the default shutdown strategy.
     * @return the most recent completion, or empty when none operate
     */
    public Optional<GameTime> newestCompletion() {
        long count = operatingCount();
        return count == 0 ? Optional.empty() : Optional.of(completionAt(count - 1));
    }

    FacilityGroup activate(GameTime time) {
        long[] next = Arrays.copyOf(completedNanos, completedNanos.length + 1);
        Map<Integer, GameTime> exact = exactCompletions;
        if (time.denominator().equals(BigInteger.ONE) && time.numerator().bitLength() < Long.SIZE) {
            next[next.length - 1] = time.numerator().longValueExact();
        } else {
            exact = new HashMap<>(exactCompletions);
            exact.put(next.length - 1, time);
        }
        return new FacilityGroup(preparedOperating, shutDown, next, exact);
    }

    boolean canStop(GameTime completion) {
        return historyIndex(completion) >= 0 || (preparedOperating > 0 && GameTime.ZERO.equals(completion));
    }

    FacilityGroup stop(GameTime completion) {
        int index = historyIndex(completion);
        if (index < 0) {
            if (preparedOperating == 0 || !GameTime.ZERO.equals(completion)) {
                throw new IllegalArgumentException("No operating building completed at " + completion);
            }
            return new FacilityGroup(preparedOperating - 1, Math.incrementExact(shutDown),
                    completedNanos, exactCompletions);
        }
        long[] next = new long[completedNanos.length - 1];
        System.arraycopy(completedNanos, 0, next, 0, index);
        System.arraycopy(completedNanos, index + 1, next, index, next.length - index);
        var exact = new HashMap<Integer, GameTime>();
        exactCompletions.forEach((position, time) -> {
            if (position != index) {
                exact.put(position > index ? position - 1 : position, time);
            }
        });
        return new FacilityGroup(preparedOperating, Math.incrementExact(shutDown), next, exact);
    }

    FacilityGroup stopPending() {
        return new FacilityGroup(preparedOperating, Math.incrementExact(shutDown), completedNanos, exactCompletions);
    }

    private int historyIndex(GameTime time) {
        for (int i = completedNanos.length - 1; i >= 0; i--) {
            int order = historyAt(i).compareTo(time);
            if (order == 0) {
                return i;
            }
            if (order < 0) {
                break;
            }
        }
        return -1;
    }

    private GameTime historyAt(int index) {
        GameTime exact = exactCompletions.get(index);
        return exact != null ? exact : GameTime.of(completedNanos[index]);
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof FacilityGroup group
                && preparedOperating == group.preparedOperating && shutDown == group.shutDown
                && Arrays.equals(completedNanos, group.completedNanos) && exactCompletions.equals(group.exactCompletions);
    }

    @Override
    public int hashCode() {
        return 31 * java.util.Objects.hash(preparedOperating, shutDown, exactCompletions) + Arrays.hashCode(completedNanos);
    }
}
