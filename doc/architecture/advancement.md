# Advancement work in economy-core

[Investigation #81](https://github.com/bwoester/cold-frontier/issues/81) · 14 December 2026 · [Measurement rows](advancement.csv) · [Workload assumptions](workload-model.md) · [Reproduction](#reproduction-and-limits)

**Optimizing discrete output alone would remove zero settlement times in every combined workload here.** Each steel completion also starts the next operation and pays its iron bill. In the 1,000-facility reference colony, pooled ice upkeep already requires 600 settlements per day at 25 ice/h. Aligning the 600 recipe completions reduces the output-only case from 600 intervals to 24. With all three resources discrete, both schedules still take 600 intervals and 601 full assessments.

**Two experiments deserve priority.** Test whether a common interval can cover production, funding and upkeep safely. Separately test whether a settlement can update accounting while reusing an unchanged allocation. The latter could help even when an observable event requires the scheduler to stop. Isolated output remains a useful small proof exercise. The measurements establish current costs only. None of the candidate optimizations has been implemented.

## What was measured

The [historical coordinator measurements](simulation-baseline/README.md) cover the removed ticker separately. The current [core](../../economy-core/README.md) implements different resource semantics. No timing ratio between the two engines would isolate a scheduler change.

All durations are game time unless marked CPU or wall time. Each case starts from a settled checkpoint with 100 residents consuming 2 water/h, fully supplied. The opening payment for an already active operation or coverage unit is outside the window. An immediate next start at the closing instant is inside it.

- **Logical events** include individual completed operations, credits, new bills and renewals. The CSV counts whole completions even on continuous work. Renewals sum newly prepaid whole units across upkeep pools. Transitions include failed recoveries. In a fully supplied pool with discrete iron, every completion triggers a new bill. The one-hour regression tests verify actual iron movements.
- A **boundary** is one actual positive interval in `SettlementRun.advance`, including a caller endpoint or an input. Tied causes count once. Call entry validates the checkpoint separately. For stable runs, assessments equal boundaries plus calls. A blocked proposal can require several assessments per boundary.
- **Pending scans** count individual retry delays examined to choose the next interval. Delay updates and candidate collection are additional work. **Claims** count actual ordered prefix or completion checks. **Flows** count calls to `FlowRates.calculate`, including direct checks. **Allocation solves** count actual calls to the progressive allocation policy. A direct check without recipe requests needs no allocation solve. Allocated bytes are a separate measurement.

### Generalist workload

The G25 rows use 1,000 operating identities. 200 extract chemicals and share one ice upkeep pool, 250 contribute equal processing capacity to 25 distinct recipe IDs, 100 supply drinking water in place of the energy category and 100 provide steel storage. Housing and other categories occupy 350 inert entries. The core has no building-type catalog. Distinct recipe pools stand in for processing types. These are synthetic inputs, with no claims about real player mixes or production capacity.

R is total operations per hour and U is total ice demand per hour. Each operation consumes one iron and one chemical unit and produces one steel. Independent chemical supply matches throughput exactly, keeping an empty input in the allocation calculation. Each extractor pays U/200 ice/h. Iron starts at 400R, ice at 400U and steel storage totals 400R. These buffers isolate rate and phase effects from shortages. Opening funded progress in pool i is either zero for all (aligned) or i/25 for i = 0…24 (staggered). Only this progress changes within a pair. Initial paid coverage c is one unit unless specified.

COMBINED uses `ResourceCatalog.coldFrontier()` with discrete iron, steel and ice. The other modes vary settlement definitions to isolate costs. CONTROL treats all three as continuous. FUNDING, OUTPUT and UPKEEP make only iron, steel or ice respectively discrete. The synthetic modes change availability or payment semantics. Differences in their timings cannot predict the savings of an equivalent implementation.

## Overlapping causes

### Measured 24 hours at R = U = 25

Every run completed 600 operations. Pairs are **aligned / staggered**. In these stable direct calls the number of assessments, flow calculations and allocation solves was identical. All transition, scan and claim counts were zero. Times are medians. MB means 10⁶ bytes of cumulative thread allocation.

| Mode | Renewals | Boundaries | Assessments | CPU ms | Wall ms | MB |
| --- | ---: | ---: | ---: | ---: | ---: | ---: |
| CONTROL | 0 | 1 / 1 | 2 / 2 | 28.8 / 8.2 | 38.2 / 8.2 | 2.4 / 2.5 |
| FUNDING | 0 | 24 / 600 | 25 / 601 | 98.5 / 1,462 | 117.2 / 1,508 | 23.4 / 578 |
| OUTPUT | 0 | 24 / 600 | 25 / 601 | 49.9 / 1,059 | 49.9 / 1,077 | 21.5 / 561 |
| UPKEEP | 600 | 600 / 600 | 601 / 601 | 1,045 / 1,212 | 1,049 / 1,219 | 589 / 589 |
| COMBINED | 600 | 600 / 600 | 601 / 601 | 948 / 1,114 | 955 / 1,120 | 527 / 528 |

With aligned COMBINED production, 24 instants each have 25 outputs, 25 new bills and one renewal. The other 576 have a renewal alone. With staggered production every instant has one output, one bill and one renewal. Paying 200 extractors through one shared ice pool yields one renewal every 144 seconds. Neither scheduling one event per facility nor summing all causes gives the observed count.

### Independent rates and phases

Let P = 25 and T be an integer number of hours. The measured rates here are multiples of P for production. The following counts are **analytical** for fully supplied, constant operation without external inputs.

- A funded pool with progress q completes operation n at (n − q)P/R. A discrete output or the immediately following discrete bill requires this instant. Both use the same grid. The union across pools has frequency f = R/P when aligned and f = R when uniformly staggered.
- Ice renews at (c + k)/U for integers k ≥ 0. Over (0,T] there are UT renewals. With full coverage the two grids coincide T × gcd(f,U) times. For fractional c, write g = gcd(f,U). A tie requires f(c + k)/U to be an integer. This has solutions exactly when (f/g)c is integral, then once per U/g consecutive k. Otherwise there are no ties.
- COMBINED therefore takes fT + UT − ties intervals. T is already a recipe instant here. For partial windows, add all caller cuts to the union and count each time once. If all internal causes disappear a direct call still has one endpoint.

**Direct COMBINED measurements and analytical savings over 24 h.** The measured counts matched the formula in every row. Ties count distinct instants with all three causes. Savings are hypothetical numbers of removable boundaries while keeping all logical payments, outputs and the final endpoint. A = output, B = funding and C = prepaid upkeep. Each pair is aligned / staggered.

| R | U | c | Triple ties (derived) | Measured boundaries | Saved by A+B | Saved by C | Saved by A+B+C |
| ---: | ---: | ---: | ---: | ---: | ---: | ---: | ---: |
| 25 | 25 | 1 | 24 / 600 | 600 / 600 | 0 / 0 | 576 / 0 | 599 / 599 |
| 25 | 37 | 1 | 24 / 24 | 888 / 1,464 | 0 / 576 | 864 / 864 | 887 / 1,463 |
| 25 | 100 | 1 | 24 / 600 | 2,400 / 2,400 | 0 / 0 | 2,376 / 1,800 | 2,399 / 2,399 |
| 100 | 25 | 1 | 24 / 600 | 672 / 2,400 | 72 / 1,800 | 576 / 0 | 671 / 2,399 |
| 25 | 25 | ½ | 0 / 0 | 624 / 1,200 | 23 / 599 | 600 / 600 | 623 / 1,199 |

Optimizing just A or just B removes no boundaries. A+C and B+C each save exactly as much as C. A+B leaves all renewals plus an endpoint if c < 1. With half coverage the last of the 24 aligned recipe times is also the endpoint, so only 23 disappear. Marginal savings need not add up. With 600 staggered triple ties, neither A+B nor C alone removes anything, yet removing both requirements leaves just one endpoint. Under today's one-assessment-per-interval structure each avoided interval also avoids one assessment, flow calculation and allocation solve, before any cost of proving safety.

Half coverage shifts the first 25/h renewal to 72 s. At R = 25 it misses every recipe instant. A separate **one-hour** measurement at R = 100, U = 25 and c = ½ still had 28 / 100 boundaries. Aligned work and upkeep now coincide at half an hour, and all 25 shifted renewals still coincide with staggered work. A phase shift alone does not ensure independence.

Caller cuts matter as well. At 25/37 staggered, direct advancement through one hour took 61 intervals and 62 assessments. Four quarter-hour calls took 64 intervals and 68 assessments. At 25/25 staggered with half coverage, the half-hour cut was already a renewal, giving 50 versus 52 intervals. In both cases split and restored results matched direct execution.

## High throughput in a large colony

**Measured, direct, 1,000 facilities and 25 pools.** These cases keep U = R, with full initial coverage where applicable. Each row represents two runs, aligned / staggered. The number of operations is R per simulated hour in both phases. Every direct run has one more assessment, flow calculation and allocation solve than the boundary count.

| Hours | R | Mode | Boundaries | CPU ms | Wall ms | Allocated MB |
| ---: | ---: | --- | ---: | ---: | ---: | ---: |
| 1 | 100 | OUTPUT | 4 / 100 | 14.9 / 246 | 14.9 / 248 | 5.1 / 99 |
| 1 | 100 | COMBINED | 100 / 100 | 181 / 166 | 187 / 171 | 91 / 91 |
| 1 | 1,000 | OUTPUT | 40 / 1,000 | 115 / 1,521 | 121 / 1,536 | 28 / 704 |
| 1 | 1,000 | COMBINED | 1,000 / 1,000 | 2,021 / 1,966 | 2,028 / 1,974 | 647 / 648 |
| 1 | 10,000 | OUTPUT | 400 / 10,000 | 1,370 / 24,747 | 1,490 / 31,907 | 241 / 6,835 |
| 1 | 10,000 | COMBINED | 10,000 / 10,000 | 18,585 / 22,727 | 18,706 / 22,835 | 6,265 / 6,276 |
| 12 | 100 | OUTPUT | 48 / 1,200 | 268 / 2,748 | 299 / 2,766 | 44 / 1,095 |
| 12 | 100 | COMBINED | 1,200 / 1,200 | 3,232 / 2,322 | 3,248 / 2,331 | 1,027 / 1,028 |

Across a 100-fold rate increase the one-hour boundary count grew 100-fold for every schedule. At 10,000/h the aligned COMBINED case has only 400 recipe times. The other 9,600 boundaries are solely for coverage. In the staggered case all 10,000 are shared. The two cases have the same number of colony assessments, even though their per-boundary accounting differs. Timings vary substantially, including when counters are identical. These samples do not establish which phase pattern is faster for COMBINED.

The 36-second pilots include partial cycles. At 100/h the aligned pools have made progress but completed nothing by the endpoint. The staggered pools have completed one operation. This difference is required by the opening phases. Only compare equivalent observation paths within a given fixture.

## Other controls and workloads

### Single-pool control

Here one operating facility pays ice at R/h. The recipe consumes one iron and one chemical unit per operation and produces one steel. Independent chemical supply matches total work R/h exactly, keeping an empty input in the allocation calculation. Iron and ice start with 400R spendable units each. Storage is unlimited. The mode definitions match G25. Initially progress is zero, the operation is funded and any discrete upkeep has one paid unit.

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

### Longer output-only controls

The generalist rows labelled `generalist-OUTPUT` and the ten-pool single-facility runs isolate discrete steel with continuous iron and ice. For each direct window below the counts agree with the same recipe grid. Timings for these controls and G25 were taken in separate runs.

| Direct workload | Completions | Boundaries aligned / staggered | CPU ms aligned / staggered | Allocated MB aligned / staggered |
| --- | ---: | ---: | ---: | ---: |
| One facility, 10 pools, 1,000/h, 24 h | 24,000 | 2,400 / 24,000 | 287 / 1,440 | 276 / 3,528 |
| Generalist, 25 pools, 25/h, 1 h | 25 | 1 / 25 | 5.7 / 51.8 | 2.3 / 23.9 |
| Same, 12 h | 300 | 12 / 300 | 28 / 616 | 11 / 271 |
| Same, 24 h | 600 | 24 / 600 | 57 / 1,458 | 21 / 541 |
| Same, 14 days | 8,400 | 336 / 8,400 | 695 / 14,018 | 270 / 7,562 |

A separate 125-pool stress case assigns two processors per pool. It completed 3,000 operations at 24 aligned boundaries with 25 assessments.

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

### A joint proof for the buffered generalist

For the unperturbed G25 COMBINED workloads, consider any prefix t ≤ T ≤ 336 hours with R,U ≥ 25. Assume no external inputs, pending recovery, construction, rate or capacity changes, competing demands beyond the stated pools, or intermediate observations. All 25 operations in progress are paid. This proof applies only to these stable fixtures.

1. Total chemical supply and full-rate consumption match, water covers residents exactly and no recipe produces an input. Given funding and operation, the continuous budget permits full work throughout.
2. Pool i with progress qᵢ completes floor(qᵢ + Rt/25) operations. Its residual progress is the fractional part. The sum of completions is at most Rt + 25. The same bound covers all new iron bills including eligible next starts at the endpoint. Iron starts at 400R. Even if every pool needs funding simultaneously, the total fits. The same inequality rules out overflow in the empty 400R steel store, and steel has no consumer.
3. At demand U and initial coverage c in (0,1], renewals total floor(1 − c + Ut), including an expiry exactly at t. Closing coverage is c plus renewals minus Ut. Ice starts at 400U, more than UT + 1, and has no competing use. It can cover every prefix.

Consequently there can be no first interruption due to any of these claims. The formulas reconstruct the accounting over a common interval without iterating over units. They do not prove the cost of a generalized implementation. At a purchase on a crossing, withhold the tied credits until after the player phase. Recheck all assumptions after any input.

### First failure with constrained supply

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

## Which work could be avoided?

These are estimates of scheduling opportunities under explicit proofs. No estimate includes the cost of constructing, maintaining or invalidating those proofs. Retain the current event-by-event computation from the last certified state whenever an assumption fails. If the certificate gives no positive interval, process the next exact event. Never infer feasibility from an unfinished search.

### Accounting and decisions

A credit can change stock, carry and history while leaving the operating set and all work rates unchanged. A renewal can transfer one unit into coverage without changing any priority or supply decision. Those facts must be established for the **whole affected interval**. Identical closing balances alone cannot show whether a claim failed, stock spilled or a purchase was refused earlier.

A [test-only allocation probe](../../economy-core/src/test/java/de/bwoester/coldfrontier/economycore/simulation/GeneralistSettlementTest.java) observed the same request matrix and chemical budget on all 26 solves in one staggered COMBINED hour at 25/25. A counterexample adds a building at the first simultaneous credit, funding and renewal at second 144. Its direct chemical claim leaves the requests unchanged but cuts the budget from 25 to 24/h. All 25 pools drop to 24/25 utilization and the next completion moves from second 288 to 294. A check based on unchanged requests or facility locality alone would miss this change.

### Candidates and evidence needed

**A. Discrete output alone.** Low complexity in the isolated constant-rate case. At 25/h, batching all unobserved, nonbinding OUTPUT credits could save 23 / 599 daily intervals and the same number of assessments and solves. In COMBINED it saves zero of each. Funding still requires every recipe time. Bookkeeping inside those boundaries might shrink, but the measured mode differences do not isolate that cost. Bound storage at every phase, retain progress per pool and stop before spending or a dependent consumer can observe supply. Test a prototype against exact overflow, purchase and eligibility outcomes and measure its own overhead.

**B. Uninterrupted funding.** The same 23 / 599 savings are possible in FUNDING alone. In COMBINED the tied output still requires every recipe time. Even with A, the savings depend on surviving upkeep deadlines. A single independent bill admits the narrow proof above. Multiple shared bills raise complexity substantially. A newly eligible competitor, reduced capacity or redirected inputs can change which pool receives the last unit. Preserve the paid operation through interruptions. Stop at the first uncertain claim, then execute funding in actual priority order. Compare proof costs and first failures with multi-input, shared-stock and partially completed reference runs. Do not shift prepayment to completion of the operation it funds.

**C. Uninterrupted prepaid upkeep.** One stable prepaid pool with a sufficient exclusive reserve has a simple counting proof. At 25/25 it could remove 576 / 0 COMBINED intervals and their full assessments and solves. At 25/100 it could remove 2,376 / 1,800. Recipe events still require their own work. With multiple resources, shared stock or changing facilities, settle all due claims atomically. An unsupported claim can disable the very source or storage used by the proof. Stop at exhaustion, a possible shortage or any change of the active set. Measure mixed bills and shutdown chains before extending this proof.

**D. Common safe interval.** Highest potential in fully buffered COMBINED operation, with the largest joint proof obligation. At 25/25 the ideal direct day has one endpoint and two assessments and solves instead of 600 and 601. Combine the resource guarantees above by taking the earliest limit across all of them. A lower bound must protect claims and an upper bound must rule out consequential overflow throughout. Stop at an earlier external action, construction, recovery, new eligibility, a deposit or rate change outside the proof, or a resident or storage constraint. A bound for one pool cannot certify its downstream consumers. First compare a test-only calculation for the whole buffered fixture against the reference at arbitrary cuts. Then stress barely sufficient stock, coupled shortages, declining supply and exact ties. Measure how often conservative proofs fall back and whether their overhead exceeds stepping.

**E. Less work at retained boundaries.** Zero scheduler savings by construction. A test could retain all 26 assessments in the probe while testing reuse of one allocation result for the other 25 identical calls. This only bounds the number of duplicate solves. Even checking equality can require rebuilding the input matrix. Avoiding complete reassessments requires a much stronger dependency proof. Track direct and indirect supplies, competing consumers, resident priority, shared storage, active capacity, funded work, coverage and depletion. Invalidate affected groups on changes, including completions or retries, and fall back to colony-wide validation wherever independence is uncertain. This is especially difficult with common inputs. Measure invalidations, affected facilities, remaining full assessments and total cost in independent, weakly coupled and tightly coupled colonies. No caching or partitioning architecture is selected.

### Verification contract and scope

For all candidates, reconcile earlier overflow before player actions, settle actions in order before same-time discrete credits, then account for earned output, receipts and effective changes, priority claims, atomic upkeep and eligible funding before final storage reconciliation. Preserve resident service, exact carries, prepaid balances, effective order, gross movements, losses and the continuation state. A purchase at the first triple tie in the test sees zero steel. A second purchase one nanosecond later can spend that credit. The direct, partitioned and restored observations agree. Existing tests also cover competing waiting recipes, spending after overflow and a buffered two-stage chain.

Keep external observations and shared account interactions as coordination points. History representation belongs to [#78](https://github.com/bwoester/cold-frontier/issues/78). Use these fixtures as controls for [allocation and GC attribution](https://github.com/bwoester/cold-frontier/issues/135), [retained checkpoint memory](https://github.com/bwoester/cold-frontier/issues/136), [long-run arithmetic growth](https://github.com/bwoester/cold-frontier/issues/137) and [shutdown trials](https://github.com/bwoester/cold-frontier/issues/138). Indexing retry deadlines might reduce scans but would leave assessments and solves at the surviving deadlines. No gameplay, shutdown policy or performance threshold follows from this study.

## Reproduction and limits

The initial 152 rows use [c873703](https://github.com/bwoester/cold-frontier/commit/c873703e1aaf683bf40367daf8fb1ee473d54682), including the work observer on top of [2d6fefc](https://github.com/bwoester/cold-frontier/commit/2d6fefcc0f96ee52064ca9d0277e8fa13c655c67). The 60 G25 rows use [f52994e](https://github.com/bwoester/cold-frontier/commit/f52994e369c020d5039732af2644dee718a1da5b). The production sources are identical between these revisions. [Fixtures](../../economy-core/src/test/java/de/bwoester/coldfrontier/economycore/simulation/AdvancementFixtures.java) and [runner](../../economy-core/src/test/java/de/bwoester/coldfrontier/economycore/simulation/AdvancementBenchmark.java) live in test sources. G25 labels encode mode, R, U, opening coverage as numerator and denominator when prepaid, and recipe phase.

Debian 13 Linux, Intel Xeon Platinum 8573C, four CPU quota, 16 GiB container limit, Temurin 25.0.5.1+2, one caller thread per JVM, default collector. From the repository root with JDK 25, run the checks and the standalone measurement. The recorded runs used direct compilation. The equivalent Gradle classpath is `economy-core/build/classes/java/main:economy-core/build/classes/java/test`.

```sh
bash gradlew :economy-core:check --configure-on-demand
src=economy-core/src
tests=$src/test/java/de/bwoester/coldfrontier/economycore/simulation
classes=$(mktemp -d)
javac -d "$classes" $(find "$src/main/java" -name '*.java') \
  "$tests/AdvancementFixtures.java" "$tests/AdvancementBenchmark.java"
bench=de.bwoester.coldfrontier.economycore.simulation.AdvancementBenchmark
measure() {
  budget=$1
  shift
  timeout "$budget" java -Xms512m -Xmx1g -cp "$classes" "$bench" "$@"
}
# Initial rows
measure 360 production > production.csv
measure 120 recovery > recovery.csv
# G25
measure 60 scale-pilot > scale-pilot.csv
measure 120 overlap > overlap.csv
measure 240 rates > rates.csv
measure 100 scale 100 > scale-100.csv
measure 100 scale 1000 > scale-1000.csv
measure 450 scale 10000 > scale-10000.csv
measure 120 long > long.csv
```

Combine in the order shown, keeping the header once. Budgets are wall seconds per JVM. In the initial investigation one process completed production then timed out during an earlier recovery sweep. The separate recovery run replaced that sweep, holding direct and failure supply fixed across deadlines. A replay verified the 13 deterministic columns of the original 95 production and 57 recovery rows. All G25 series completed within their respective budgets. An independent check enumerated exact rational deadlines from opening phases, added caller cuts and matched all 60 rows for completions, renewals, distinct boundaries and the associated work counters. The [regression tests](../../economy-core/src/test/java/de/bwoester/coldfrontier/economycore/simulation/GeneralistSettlementTest.java) check the 24-hour counterfactuals and run one-hour periods against the core. The full economy-core check passed 146 module and 96 acceptance tests. A 36-second game window was piloted before the longer experiments. Only 100/h was extended to 12 hours in the scale series. At 10,000/h the combined 12-hour case alone would require 120,000 intervals by the formula. This is an estimate for an unrun workload.

Each process warms up by advancing a small combined 10/h colony for one day 100 times. Each row then has one observed pass for counts, one unobserved warmup and three unobserved timed samples with independent medians. Wall time uses `nanoTime`, CPU and allocated bytes use the current thread's `ThreadMXBean`. The allocation total can exceed the heap many times. Timings include constructing the service, selecting inputs, all validations, results and any restores. They exclude fixture creation, equality checks and combining results. The default observer is a no-op. The host was shared. The 10,000/h process overlapped other series and part of the test run. JIT, GC, contention and measurement order affect timings. There is no timing assertion.

DIRECT uses one call, SPLIT four equal calls and RESTORE four calls with a fresh service and reconstructed immutable snapshot at each cut. Each observed result must equal its timed counterparts. Multi-path cases compare the complete closing snapshot, summed movements, closing water service and concatenated ordered observations. G25 uses all three paths for the one-hour 25/37 and half-covered 25/25 cases. Other G25 rows use direct calls only. The core exposes aggregate movements and consequential observations. It has no persistent audit, serialization, physical I/O or separate output writer to measure. This study does not estimate those costs, a multi-colony scheduler or the full range of workload profiles.
