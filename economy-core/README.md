# Economy core

The core advances one settled colony under constant, supplied extraction rates and sufficient storage. This bounded increment verifies settlement. Density-dependent yield and planetary deposit accounting are tracked in [#80](https://github.com/bwoester/cold-frontier/issues/80). It returns spendable stock, gross extraction during the advance and ordered purchase outcomes. The accepted [architecture and ADRs](../doc/architecture/economy-core.md) define the module boundary. The [scenario index](../doc/game-design/scenarios/README.md) lists executable behavior and deferred work.

Call `ColonySimulation.advance` with an immutable `Snapshot`, a target `Instant` or elapsed `Duration`, a resource catalog and the complete purchase window `(S, T]`. The caller orders same-time purchases by their position in the input list. The service accrues through each action time before checking spendable stock. A restored snapshot and the same future inputs give the same result. An empty repeat emits empty movements and outcomes. Eligibility and order pricing are caller inputs. Purchase outcomes contain the actual debit and the spendable quantity visible at the action.

- `simulation` coordinates effective time and purchase settlement.
- `production` pools rates across operating extractor groups and calculates gross yield.
- `stock` holds spendable balances and applies atomic charges.
- `catalog` supplies explicit resource settlement modes.
- `quantity` provides exact nonnegative amounts shared by those components.

A group count is a positive `long`. Quantities and intermediate products use reduced `BigInteger` fractions. Rates are per game hour. Whole seconds and nanoseconds are converted to rational hours separately to avoid overflowing a single nanosecond counter. Time inputs have the Java `Instant` and `Duration` ranges and nanosecond resolution. If a duration would place the target outside the `Instant` range, the Java time API rejects it. Amount comparison is exact. Fixed-point would require a scale that preserves all supported rate/time products, including recurring fractions. The rational approach trades allocation and normalization cost for exact partitioning and affordability.

In the brine fixture the combined rate is 36/h, or 1/100 per second. Thus the available amounts at 99, 100 and 101 seconds are 99/100, 1 and 101/100 respectively. One chemical element per hour for half an hour gives 1/2. These independent calculations are the oracles for the four canonical rows and the restore check.

Build and test on JDK 25 with `bash gradlew :economy-core:build`. The module has an empty production classpath beyond the JDK. The Gradle check verifies classpath isolation and the architecture test verifies source-package dependencies. Cucumber reads the canonical `@economy-core` cases and uses a test adapter to drive the public service. The legacy build targets Java 21.
