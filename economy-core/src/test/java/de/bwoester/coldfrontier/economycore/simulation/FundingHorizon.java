package de.bwoester.coldfrontier.economycore.simulation;

import de.bwoester.coldfrontier.economycore.quantity.Quantity;

import static de.bwoester.coldfrontier.economycore.quantity.Quantity.*;

/**
 * Test-only comparison up to the first unfunded restart of one already paid recipe.
 * One discrete input per operation, one independent source, no external interactions,
 * unlimited storage. Optional quadratic reserve has initial density one and zero floor.
 * All projections are from the same origin. A failed next start does not undo its completion.
 */
record FundingHorizon(long stock, Quantity carry, Quantity supply, long reserve,
                      Quantity progress, Quantity demand) {
    private Quantity available(Quantity hours) {
        var exposure = supply.multiply(hours);
        var earned = reserve == 0 ? exposure : of(reserve).multiply(exposure).divide(of(reserve).add(exposure));
        return of(stock).add(carry).add(earned);
    }

    Quantity due(long n) {
        return of(n).subtract(progress).divide(demand);
    }

    private boolean covered(long n) {
        // Credits at this time precede funding. Integer n makes flooring the available side redundant.
        return available(due(n)).compareTo(of(n)) >= 0;
    }

    record Search(long firstFailure, long probes, long fallbackSteps) {}

    /** Zero means all n bills succeed. Enumerate the demand instants as the differential reference. */
    Search step(long n) {
        for (long i = 1; i <= n; i++) {
            if (!covered(i)) return new Search(i, i, 0);
        }
        return new Search(0, n, 0);
    }

    /** Available minus cumulative claims is concave in the bill index. Check the first bill explicitly. */
    Search exact(long n) {
        if (n == 0) return new Search(0, 0, 0);
        if (!covered(1)) return new Search(1, 1, 0);
        if (n == 1) return new Search(0, 1, 0);
        if (covered(n)) return new Search(0, 2, 0);
        long low = 1, high = n, probes = 2;
        while (high - low > 1) {
            long mid = low + (high - low) / 2;
            if (covered(mid)) low = mid;
            else high = mid;
            probes++;
        }
        return new Search(high, probes, 0);
    }

    /** A deliberately looser all-times certificate. Drop one unit for credit rounding and
     * relax demands upwards. Check both endpoints of a proposed interval by concavity. */
    private boolean buffered(Quantity hours) {
        return available(hours).compareTo(of(1).add(progress).add(demand.multiply(hours))) >= 0;
    }

    Search bounded(long n) {
        if (n == 0) return new Search(0, 0, 0);
        long low = 0, high = n, probes = 1;
        if (buffered(ZERO)) {
            probes++;
            if (buffered(due(n))) return new Search(0, probes, 0);
            while (high - low > 1) {
                long mid = low + (high - low) / 2;
                if (buffered(due(mid))) low = mid;
                else high = mid;
                probes++;
            }
        }
        // Never retry a zero-length proof. Resolve the uncertified suffix one event at a time.
        for (long i = low + 1; i <= n; i++) {
            if (!covered(i)) return new Search(i, probes, i - low);
        }
        return new Search(0, probes, n - low);
    }
}
