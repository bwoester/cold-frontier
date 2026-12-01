# Simulation baseline for #68

Compare both coordinators on [the pre-removal revision](https://github.com/bwoester/cold-frontier/commit/9e1273c4d65479ffe8a6fbba236a16feef19fd25). This is the reduced in-memory scope approved in [#68](https://github.com/bwoester/cold-frontier/issues/68#issuecomment-7319111502). The wider measurement and interval analysis remain in [#81](https://github.com/bwoester/cold-frontier/issues/81).

## Reproduce

From the repository root on the cleanup branch, with Java 21 and Gradle wrapper dependencies available:

```sh
git worktree add --detach ../cold-frontier-baseline 9e1273c4d65479ffe8a6fbba236a16feef19fd25
python3 doc/architecture/simulation-baseline/instrument.py ../cold-frontier-baseline
cd ../cold-frontier-baseline
./gradlew :lib:test --tests de.bwoester.coldfrontier.SimulationBaselineTest --rerun-tasks
```

See `lib/build/test-results/test/TEST-de.bwoester.coldfrontier.SimulationBaselineTest.xml` for the printed rows. The script instruments the disposable worktree only. Each row advances one shared clock for an hour. Each case warms up once per engine and reports three repetitions. Wall time includes instrumentation and the in-memory history implementation. The fixture uses independent colony accounts with no competing actions, no storage limit for iron, no upkeep, and no construction.

| Case | Expected closing iron per colony |
| --- | --- |
| Idle | 0 |
| Single colony | 10, 3,600 or 10,000 in separate runs |
| Ten colonies | 101, 103, 107, 109, 113, 127, 131, 137, 139 and 149 |

Unique prime rates in the ten-colony case yield different thresholds within the hour and coincide at its end. At 10,000 per hour, the fixed-tick engine books several units at a time and the game-time engine settles individual exact thresholds. Their closing balances should agree. Intermediate booking times and record granularity differ. Fixed-tick ledger entries have no counterpart to the game-time domain audit.

The boundary count includes the game-time opening at zero and excludes checkpoint-only advances. Fixed-tick boundaries are read from the saved tick. Evaluations count one game-time `nextChange` call or one fixed-tick resource-update call per colony visit. They describe the visit counts for those two paths and do not imply equal work per visit. Ledger attempts count calls to execute a transaction. Transactions and audit count appended records. Checkpoint writes count clock, colony state and production remainder entries. Total writes count all in-memory history entries added during advancement. Neither count measures actual persistence I/O.

## Measurement status

Benchmark execution was blocked in the task environment. There was no checkout, Git could not connect through the configured proxy, and the Gradle dependency cache was absent. The table gives fixture expectations, and no timings or measured counts are available. The pinned revision and instrumentation support completing the run under [#81](https://github.com/bwoester/cold-frontier/issues/81).
