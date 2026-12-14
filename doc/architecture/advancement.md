# Advancement work in economy-core

[Investigation #81](https://github.com/bwoester/cold-frontier/issues/81) · 14 December 2026 · [Measurement rows](advancement.csv) · [Workload assumptions](workload-model.md)

**Distinct settlement times drive work.** In an inhabited 1,000-facility colony, moving the same 600 daily recipe completions from 24 groups of simultaneous completions to 600 separate times raised thread CPU from 57 to 1,458 ms and cumulative thread allocation from 21 to 541 MB. Both profiles produced 600 steel. The timing of availability differed by design. Within each fixture, changing the caller's partitions or restoring the checkpoint preserved the complete result.

**Recommendation.** Investigate isolated discrete output first. When nobody can spend that output, storage cannot bind, all inputs stay available and the allocation is fixed, the number of earned units can grow independently of the number of full colony assessments. Then investigate individually funded recipes with a proof of uninterrupted operation. Preserve event stepping wherever the proof ends. This study changes no scheduling, funding, recovery policy or gameplay rule.

## What was measured

The [historical coordinator measurements](simulation-baseline/README.md) already cover the removed ticker. The current [core](../../economy-core/README.md) implements different resource semantics. No timing ratio between the two engines would isolate a scheduler change.

All durations below are game time unless marked CPU or wall time. Each case starts from a settled checkpoint with 100 residents consuming 2 water/h, fully supplied. The opening payment for an already active operation or coverage unit is outside the window. An immediate next start at the closing instant is inside it.

- A **boundary** is one actual positive interval in `SettlementRun.advance`, including a caller endpoint or an input. Tied causes count once. Call entry validates the checkpoint separately. For stable runs, assessments equal boundaries plus calls. A blocked proposal can require several assessments per boundary.
- **Completed** counts whole operations even when work is continuous. **Renewals** sum newly prepaid whole units across upkeep pools. **Transitions** include unsuccessful recoveries. These come from actual movements. Continuous consumption and prepaid inputs remain distinct.
- **Pending scans** count individual retry delays examined to choose the next interval. Delay updates and candidate collection are additional work. **Claims** count actual ordered prefix or completion checks. **Flows** count calls to `FlowRates.calculate`, including direct checks. **Allocation solves** count actual calls to the progressive allocation policy. A direct check without recipe requests needs no allocation solve. Allocated bytes are a separate measurement.

### Constant production

One operating facility pays ice at R/h. The recipe consumes one iron and one chemical unit per operation and produces one steel. Independent chemical supply matches total work R/h exactly, keeping an empty input in the allocation calculation. Iron and ice start with 400R spendable units each. Storage is unlimited. The synthetic catalog changes settlement independently for iron (funding), steel (output) and ice (upkeep). The control treats all three as continuous. Combined makes all three discrete. Initially progress is zero, the operation is funded and any discrete upkeep has one paid unit.

The one-hour sweep uses a single pool. At 10, 1,000, 3,600 and 10,000/h the control always takes one interval. Each discrete variant takes exactly R intervals of 3,600/R seconds. At 10,000/h the combined case sees 10,000 completions, 10,000 new recipe bills and 10,000 renewals at the same 10,000 instants. It performs 10,001 assessments. An isolated continuous completion causes no extra boundary.

**Doubling R from 100 to 200/h over 24 hours** doubles completions from 2,400 to 4,800. Direct calls, medians, ratios computed before rounding.

| Settlement | Boundaries | Assessments | Thread CPU ms | CPU ratio | Wall ratio | Allocated MB | Bytes ratio |
| --- | ---: | ---: | ---: | ---: | ---: | ---: | ---: |
| Continuous | 1 → 1 | 2 → 2 | 0.196 → 0.091 | 0.47 | 0.15 | 0.049 → 0.050 | 1.00 |
| Funding | 2,400 → 4,800 | 2,401 → 4,801 | 32.69 → 57.10 | 1.75 | 1.65 | 79.5 → 158.4 | 1.99 |
| Output | 2,400 → 4,800 | 2,401 → 4,801 | 28.34 → 62.09 | 2.19 | 2.20 | 79.2 → 158.4 | 2.00 |
| Upkeep | 2,400 → 4,800 | 2,401 → 4,801 | 33.98 → 60.08 | 1.77 | 1.83 | 77.2 → 154.4 | 2.00 |
| Combined | 2,400 → 4,800 | 2,401 → 4,801 | 30.21 → 85.53 | 2.83 | 2.84 | 79.4 → 158.7 | 2.00 |

The near-constant-work hypothesis currently holds only for the continuous control here. Sub-millisecond timing ratios are particularly noisy. The combined 200/h split run took 62.7 ms CPU despite three extra validations. Use the deterministic counts for comparisons.

### Aligned and staggered output

With P equal pools, initial funded progress is either zero for all or i/P for pool i starting at zero. These are valid settled histories with distinct recipe IDs. Only steel is discrete. Over complete cycles, R operations/h give R/P aligned boundaries/h or R staggered boundaries/h. Each interval revisits the pools, rebuilds candidates and contributions and computes a new plan. The cost of this work grows with the colony too.

| Direct workload | Completions | Boundaries aligned / staggered | CPU ms aligned / staggered | Allocated MB aligned / staggered |
| --- | ---: | ---: | ---: | ---: |
| One facility, 10 pools, 1,000/h, 24 h | 24,000 | 2,400 / 24,000 | 287 / 1,440 | 276 / 3,528 |
| Generalist, 25 pools, 25/h, 1 h | 25 | 1 / 25 | 5.7 / 51.8 | 2.3 / 23.9 |
| Same, 12 h | 300 | 12 / 300 | 28 / 616 | 11 / 271 |
| Same, 24 h | 600 | 24 / 600 | 57 / 1,458 | 21 / 541 |
| Same, 14 days | 8,400 | 336 / 8,400 | 695 / 14,018 | 270 / 7,562 |

The generalist approximation uses 1,000 operating identities. 200 extract chemicals and share ice upkeep, 250 contribute equal processing capacity, 100 supply drinking water in place of the energy category, 100 contribute steel storage totalling 400R. Housing and other categories occupy 350 inert entries. The core has no building-type catalog. Distinct recipe pools stand in for processing types. A separate 125-pool stress case assigns two processors per pool. It completed 3,000 operations at 24 aligned boundaries with 25 assessments. These are synthetic inputs, with no claims about real player mixes or production capacity.

At one second, neither generalist schedule has a completion. Four caller cuts turn one interval and two assessments into four intervals and eight assessments. At 24 h the quarter-day cuts already coincide with completions. A seven-iron delivery at second 12,345 introduces one extra boundary in either profile. Split and restore costs include constructing four results. Reconstructing the snapshot and simulation on three resumes added about 3 KB over the combined 100/h split run. This measures immutable in-memory reconstruction only.

### Recovery and validation

The [allocation study](../../economy-core/README.md#allocation-measurements) motivated a separate 6,000-facility stress test. Hold 5,992 inert incumbents and eight disabled energy consumers fixed. Divide the eight deadlines evenly across D waves at 8k/D hours for k = 1…D. Failed retries repeat eight hours later. With D = 1 and D = 8 the direct 24-hour runs gave the following counts.

| Supply | Boundaries | Pending scans | Restart claims | Assessments | Flows | Allocation solves | CPU ms |
| --- | ---: | ---: | ---: | ---: | ---: | ---: | ---: |
| Direct | 2 → 9 | 8 → 36 | 8 → 8 | 3 → 10 | 11 → 18 | 3 → 10 | 35 → 120 |
| Recipe | 2 → 9 | 8 → 36 | 8 → 8 | 3 → 10 | 19 → 26 | 11 → 18 | 32 → 172 |
| Repeated failure | 3 → 24 | 24 → 192 | 3 → 24 | 7 → 49 | 10 → 73 | 7 → 49 | 89 → 574 |

Direct supplies 8 energy/h. Failure supplies none. Both have an independent chemical-to-water recipe running at 8/h. In the recipe-backed case it produces energy instead. Chemical inflow increases at each deadline just enough to supply the cumulative claims. This keeps stored energy at zero and forces a recipe calculation after each direct check. Supply timing also changes output, so compare prefix costs separately. Failure rejects the first unsupported prefix, retains all incumbents and reschedules every due facility. All 24 failures are reported even when only three prefixes are attempted.

The current ordered admission contract supersedes the older subset-search hypothesis. In the coupled fixtures all candidates are due at hour eight. One external energy/h supports only the first pump, whether the 20 pumps produce 1 or 1.001–1.020 water/h each. Their generator requires 10 water/h. The rejected proposal checks two prefixes. The selected pump is checked once in a strategy trial and once on commit. With 20 independent, weakly coupled or stock-backed mines ahead of two pumps and a generator, the count is 22 + 20 + 20 = 62. All three use four assessments and 65 flows. Mine output cannot finance a later restart at that instant. These runs stop at admission. Existing ordered-recovery tests cover subsequent stock exhaustion. A separate single completion tied with production and renewal adds one completion claim and one flow without adding an interval. No exponential enumeration or search budget applies to these fixtures.

## Where can an interval safely end?

For the generalist OUTPUT fixture, consider a window of T ≤ 336 hours without inputs. Total chemical supply and consumption match, water covers residents exactly, and iron and ice each draw RT from a 400R buffer. No stock driving a choice can run out. With opening progress qᵢ, pool i earns floor(qᵢ + RT/P) units. Even the sum of the upper bounds RT + P fits the 400R steel store. Output has no consumer. Every earlier prefix has the same guarantees. Thus P floor calculations and P remainders suffice for these outputs, regardless of stagger, under the stated assumptions. At a purchase on a crossing, withhold the last tied unit of each completing pool until after the player phase. Recheck all assumptions after any input.

Similarly, if a discrete upkeep pool has paid coverage c in (0,1] and unchanged aggregate demand u, uninterrupted operation needs floor(1 − c + uT) renewals including a renewal exactly at T. Closing coverage equals c plus renewals minus uT. This is safe in the single-pool combined measurement because ice suffices for every prefix, consumption is monotone and no other use competes. The formula alone cannot authorize spending scarce stock.

The [test-only funding experiment](../../economy-core/src/test/java/de/bwoester/coldfrontier/economycore/simulation/FundingHorizon.java) compares three approaches on identical inputs. It predicts the first missed **next start**. Its result has no effect on production. One recipe already paid in full has progress q in [0,1), constant capacity d > 0 and a bill of one whole unit. Its only input starts with integer stock S, pooled extraction carry p and independent cumulative extraction E(t). Output cannot feed back. Stores are unlimited and no other demands or inputs intervene.

At completion n, time tₙ = (n − q)/d, the completed item is earned regardless of the next payment. Continued operation through n requires

    S + floor(p + E(tᵢ)) ≥ i     for every i from 1 to n.

For constant production E(t) = rt. For a quadratic deposit starting at reserve B with density one and zero floor, E(t) = Brt/(B + rt). Both are concave. Keep the fractional part of p + E and of q + dt at the **pool** level. Count the input for the next operation even at an exact endpoint if eligible. Before the first failure, each additional completion corresponds to one additional funding debit.

1. **Event reference.** Check each bill in order. With these restrictions extraction alone cannot change a choice before a bill comes due. This costs up to n probes.
2. **Exact first failure.** Compare unrounded availability to the integer bill index. The difference is concave in the index, so success at 1 and n proves every intermediate claim. If the last fails after the first succeeds, binary search for the first failure. Two probes suffice on a long successful run, O(log n) on a late failure. Checking the first is essential. With half an operation already completed, 8/h supply and 6/h demand, later supply can hide an initial failure.
3. **Conservative interval.** Require S + p + E(t) − 1 − q − dt ≥ 0 throughout. The one-unit margin covers credit rounding and the continuous demand envelope includes every due claim. Concavity again permits endpoint checks. Find a certified prefix by bisection and step through the uncertified suffix, including when no prefix is provable. The bound can cost more than stepping. It says nothing about overflow in a finite store.

| 24-hour projection | Reference | Exact | Conservative |
| --- | ---: | ---: | ---: |
| 100 stock, 60/h in and out | 1,440 checks | 2 checks | 2 checks |
| Empty, aligned 60/h in and out | 1,440 checks | 2 checks | 1 failed proof + 1,440 steps |
| Empty, 60/h with first claim at 30 s | Fails at 1 | Fails at 1 | Falls back at 1 |
| 100 stock, 60/h in, 80/h out | Fails at 401 | First failure by bisection | Proves 396, then 5 steps |

Probe counts measure arithmetic work. Engine speedups remain untested. The [checks](../../economy-core/src/test/java/de/bwoester/coldfrontier/economycore/simulation/AdvancementStudyTest.java) compare both predictions with sequential checks on 120 combinations of initial stock, carry, progress, supply and depletion. They also run the actual core through the first failure or the twelfth successful bill. They verify stock, carry, funding and earned output, replaying one nanosecond before and after the critical instant. A blocked recipe can become affordable again later. Restart the calculation from the actual new state at each decision.

### Limits and next experiments

1. **Output only.** Repeat the 100 → 200/h and 25-pool trials in an isolated prototype. Aim for unchanged internal work at fixed external observations in the proven stable case, comparing full assessments, CPU and bytes independently. For a constant pool a single floor and remainder suffice up to the next observation. Require either unlimited storage or a proof that every intermediate credit fits. At finite capacity, an upper bound on stock must include credits before spending in the applicable phase. An earlier overflow cannot be recovered by a later purchase.
2. **Bills and paid coverage.** Extend only with per-resource proofs for every relevant phase. At the same instant players see earlier credits, then earned whole goods become available, upkeep has priority over new recipe bills and funded work can restart. Prepaid coverage is separate from spendable stock. A fractional remainder of coverage sets the next expiry. Simultaneous renewals must be assessed atomically. A blocked competitor may start on a credit that the aggregate balance would hide. Stop at such eligibility, storage, depletion, supply, construction, delivery, recovery or allocation changes. The tests include an overflowing store followed by spending, two waiting consumers, a tied purchase and a buffered two-stage chain. Those cases exercise the reference fallback only.
3. **Recovery.** Investigate indexing the next deadline, preserving stable same-time order. Removing pending scans alone leaves repeated assessments and allocation solves. Compare the same eight attempts over 1/2/4/8 waves before choosing a data structure. Keep trial and shutdown policy separate under #123 and #138.
4. **Observations and costs.** Retain effective times, ordered transitions, gross movements, losses and continuation state. A compact explanation must still answer intermediate queries. No inference about ledger batching, physical writes or cross-colony visibility follows from fewer arithmetic probes. Stop at interactions with shared accounts or research until coordination is specified. History belongs to #78, allocation and GC attribution to #135, retained memory to #136 and longer arithmetic growth to #137. No latency threshold or gameplay change is proposed.

## Reproduction and limits

Base [2d6fefc](https://github.com/bwoester/cold-frontier/commit/2d6fefcc0f96ee52064ca9d0277e8fa13c655c67) plus the diagnostics and test sources accompanying this report. Debian 13 Linux, Intel Xeon Platinum 8573C, four CPU quota, 16 GiB container limit, Temurin 25.0.5.1+2, one caller thread, default JVM collector. [Fixtures](../../economy-core/src/test/java/de/bwoester/coldfrontier/economycore/simulation/AdvancementFixtures.java) and [runner](../../economy-core/src/test/java/de/bwoester/coldfrontier/economycore/simulation/AdvancementBenchmark.java) live in test sources. Only the package-private observer gains events in production.

From the repository root with JDK 25, run the checks and the standalone measurement. The recorded runs used direct compilation. The equivalent Gradle classpath is `economy-core/build/classes/java/main:economy-core/build/classes/java/test`.

```sh
bash gradlew :economy-core:check --configure-on-demand
src=economy-core/src
tests=$src/test/java/de/bwoester/coldfrontier/economycore/simulation
classes=$(mktemp -d)
javac -d "$classes" $(find "$src/main/java" -name '*.java') \
  "$tests/AdvancementFixtures.java" "$tests/AdvancementBenchmark.java"
bench=de.bwoester.coldfrontier.economycore.simulation.AdvancementBenchmark
java -Xms512m -Xmx1g -cp "$classes" "$bench" pilot
timeout 360 java -Xms512m -Xmx1g -cp "$classes" "$bench" production > production.csv
timeout 120 java -Xms512m -Xmx1g -cp "$classes" "$bench" recovery > recovery.csv
```

The CSV combines 95 production and 57 recovery rows with one header. A separate replay of the observed passes reproduced all 13 non-timing and non-memory columns exactly. A short pilot preceded the sweep. The first 360 s process finished production, then reached its limit in an earlier recovery sweep. The separate recovery run replaces that entire sweep, keeping supply fixed across deadlines in the direct and failure controls. All reported windows completed. The runner also accepts `catchup` and `delivery` for the two expensive staggered cases. The timeboxes limit experiments only.

Each process warms up on 100 direct combined 10/h days. Each row then has one observed pass for counts, one unobserved warmup and three unobserved timed samples with independent medians. Wall time uses `nanoTime`, CPU and allocated bytes use the current thread's `ThreadMXBean`. MB means 10⁶ bytes. The allocation total can exceed the heap many times. Timings include constructing the service, selecting inputs, all validations, results and any restores. They exclude fixture creation, equality checks and combining results. The default observer is a no-op. The host was shared and some long samples overlapped verification or the second process. JIT, GC and measurement order affect timings. There is no timing assertion.

DIRECT uses one call, SPLIT four equal calls and RESTORE four calls with a fresh service and reconstructed immutable snapshot at each cut. Each observed result must equal its timed counterparts. Multi-path cases compare the complete closing snapshot, summed movements, closing water service and concatenated ordered observations. The one-hour rate sweep is direct only. The core exposes aggregate movements and consequential observations. It has no persistent audit, serialization, physical I/O or separate output writer to measure. This study does not estimate those costs, a multi-colony scheduler or the full range of workload profiles.
