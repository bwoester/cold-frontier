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

## Measured results

The Gradle test compiled and passed on the pinned revision. Both engines reached the expected closing iron balance for every colony in all five workloads, including warmups. Each counter was identical across the three reported repetitions. The [raw observations](results.csv) include all 30 measured rows and their wall times in nanoseconds.

| Workload | Engine | Boundaries | Colony evaluations | Ledger attempts | Transactions | Audit | Checkpoint writes | Total writes | Median wall ms |
| --- | --- | ---: | ---: | ---: | ---: | ---: | ---: | ---: | ---: |
| Idle | fixed-tick | 3,600 | 3,600 | 3,600 | 3,600 | 0 | 3,600 | 21,600 | 3,459.9 |
| Idle | game-time | 1 | 1 | 0 | 0 | 0 | 4 | 6 | 0.3 |
| 10/h | fixed-tick | 3,600 | 3,600 | 3,600 | 3,600 | 0 | 7,200 | 25,200 | 3,572.1 |
| 10/h | game-time | 11 | 10 | 10 | 10 | 10 | 22 | 84 | 0.8 |
| 3,600/h | fixed-tick | 3,600 | 3,600 | 3,600 | 3,600 | 0 | 3,600 | 21,600 | 2,691.9 |
| 3,600/h | game-time | 3,601 | 3,600 | 3,600 | 3,600 | 3,600 | 7,202 | 28,804 | 5,323.1 |
| 10,000/h | fixed-tick | 3,600 | 3,600 | 3,600 | 3,600 | 0 | 7,200 | 25,200 | 3,242.7 |
| 10,000/h | game-time | 10,001 | 10,000 | 10,000 | 10,000 | 10,000 | 20,002 | 80,004 | 33,689.0 |
| Ten staggered colonies | fixed-tick | 3,600 | 36,000 | 36,000 | 36,000 | 0 | 39,600 | 219,600 | 22,082.2 |
| Ten staggered colonies | game-time | 1,208 | 12,070 | 1,216 | 1,216 | 1,216 | 13,288 | 42,312 | 1,789.5 |

The game-time engine reduced colony evaluations from 3,600 to 1 when idle and from 3,600 to 10 at 10 units/hour. At 3,600/hour the evaluations matched, while game-time wrote roughly twice as many checkpoints and emitted an audit record for each credit. At 10,000/hour the fixed-tick engine combined credits into 3,600 transactions. Game-time processed 10,000 separate credits and their audit records. With ten staggered colonies, game-time evaluated every colony at each threshold search, for 12,070 evaluations against 36,000 on fixed tick.

As a cross-check on the measured boundary counts, the one-second ticker has 3,600 boundaries in each workload. The ten prime rates total 1,216 unit crossings. Nine duplicate end-of-hour crossings collapse into one boundary, and the opening adds one, giving 1,208 game-time boundaries. The idle game-time workload also saves at the target, so its one phase boundary produces two sets of checkpoint writes. The fixed-tick ledger attempts and successful transactions include zero-unit updates.

The run used Eclipse Temurin 21.0.13.1 on Linux 6.18.64 x86-64, on an AMD EPYC 9V45 host with two CPUs visible to the JVM. The worktree used the Gradle wrapper with the environment's HTTPS proxy and system trust store. The timer covered advancement only, including counter instrumentation, in-memory history lookups and appends. Some verification ran concurrently during the benchmark. The in-memory implementation scans its growing history for values, so the timings are supplementary and specific to these fixtures and this run. The counters record logical work and writes. Persistence-backed measurements and interval optimization analysis remain in [#81](https://github.com/bwoester/cold-frontier/issues/81).
