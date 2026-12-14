# Economy workload and quality scenarios

**Proposed planning model.** These estimates guide experiments. Gameplay limits, measured capacity and deployment choices remain open. See the [economy core guidelines](economy-core.md) and [historical coordinator baseline](simulation-baseline/README.md).

## Operating goals

Keep a privately funded hobby game inexpensive to run even for a handful of players. Compare idle resource use, work per operation and operational complexity. No monthly budget or revenue assumption applies. Aim to accommodate threefold growth by adding capacity. Measure how well independent colonies can share work across instances before selecting a topology.

| Scenario | Active players | Colonies at eight per active player |
|---|---:|---:|
| Development | 1–10 | 8–80 |
| Closed test | 50 | 400 |
| Small community | 250 | 2,000 |
| Reference world | 2,500 | 20,000 |
| Growth | 7,500 | 60,000 |

The reference assumes half of 5,000 registered players are active. Vary expansion from one to eight planets including home. Count economically relevant colonies of inactive accounts separately. Offline colonies may still receive deliveries or affect other players. The activity window and the treatment of abandoned colonies remain open.

Separate four quantities when reporting capacity.

- **World size** counts all relevant colonies, including unloaded ones.
- **Concurrency** counts online players. Trial inputs of 10% and 30% of active players give 250 and 750 in the reference world. Replace these guesses with observed sessions when available.
- **Work** depends on actions per second, external events, scheduled work and elapsed simulation time per request. Report each input. A session count alone gives no request rate.
- **Resident state** depends on which colonies each instance holds. Estimate live colony bytes by summing resident counts times measured checkpoint bytes per profile. Account separately for shared definitions, runtime overhead and peak working memory.

Test growth and short bursts separately. Threefold growth implies no fixed per-instance headroom requirement.

## Construction estimate

Model 730 days (17,520 hours), one construction slot per planet and no build-time reduction. Start planets at months 0, 3, 6, 9, 12, 15, 18 and 21 using equal model months of 730 hours. The eight-planet interpretation includes home.

| Phase | Duration | Mean hours per building tested | Central value |
|---|---:|---:|---:|
| Early | 5,840 h | 3–4 | 3.5 |
| Middle | 5,840 h | 6–8 | 7 |
| Late | 5,840 h | 10–12 | 11 |

For each planet, sum the hours it exists within each phase divided by that phase's mean build time. Multiply by queue utilization and round only after summing. This estimates construction volume, ignoring initial structures, losses, demolition and other uses of the queue. At full utilization the home planet yields about 3,034 buildings at central values and 3,504 at the shortest means.

| Phase clock | Eight planets at 100% | At 75% | Reference world at 75% | Growth at 75% |
|---|---:|---:|---:|---:|
| Global round thirds | 10,666 | 7,999 | 20.0 million | 60.0 million |
| First 8, next 8 and remaining months of each colony | 16,638 | 12,479 | 31.2 million | 93.6 million |

A planet founded in month 21 gets 2,190 hours. It builds about 199 late buildings under the global clock or 626 early ones under the local clock at full utilization. Both clocks are sensitivity cases. The world totals assume every active player expands on schedule and 75% utilization is illustrative. Neither predicts average player behavior.

## Reference colonies

Use 10, 100, 500, 1,000, 1,500, 2,000 and 3,000 buildings to sample growth, 4,000 for the upper range and 6,000 for stress. Assume a catalog of at least 100 types, potentially all present together. Players choose their mix. These synthetic percentages by building count describe possible workloads.

| Profile | Types | Extraction | Processing | Energy | Housing | Storage | Other |
|---|---:|---:|---:|---:|---:|---:|---:|
| Generalist | 100 | 20% | 25% | 10% | 15% | 10% | 20% |
| Industry | 30 | 10% | 60% | 10% | 10% | 8% | 2% |
| Extraction | 10 | 65% | 5% | 10% | 10% | 8% | 2% |

Start with 1,000 buildings per profile. Compare a dominant single mine type plus support with a 200-type expansion stress case at 3,000. Use supported definitions and positive population. Record actual counts, supply and any substitutions. Keep unsupported categories explicit as gaps. Do not invent mechanics to fill them.

Hold building count and mix fixed while varying aligned versus staggered progress and retry deadlines. Report distinct pools, deposits and operating states. Compare surplus, near balance, one shortage, coupled shortages, widespread shutdown, recovery and declining yields selectively. Reuse existing fixtures and vary one dimension at a time where feasible. Avoid a full Cartesian product.

## Quality scenarios

The following are measurement proposals. Preserve domain results throughout. Set latency and resource thresholds after baseline measurements.

| Investigation | Stimulus and expected response | Evidence |
|---|---|---|
| [#81](https://github.com/bwoester/cold-frontier/issues/81) Advancement | Advance stable and staggered production by 1 s, 1 h, 12 h and 14 days where feasible. Compare one advance with partitioned execution including a timed delivery. Preserve effective order, outcomes and continuation state. | CPU and elapsed time, internal boundaries, work per simulated hour, costs of restore and output separately. Record infeasible runs and distinguish legacy from core. |
| [#135](https://github.com/bwoester/cold-frontier/issues/135) Allocation | Repeat steady work and aligned versus staggered recovery after warmup. | Temporary bytes per operation, dominant sites, GC time and pauses. |
| [#136](https://github.com/bwoester/cold-frontier/issues/136) Residency | Retain checkpoints after releasing transient results. Resume and compare with uninterrupted execution. | Live bytes per colony by size and state diversity, shared data counted once. |
| [#137](https://github.com/bwoester/cold-frontier/issues/137) Aging | Repeat comparable work over two simulated years with stable and changing supply. Keep exact arithmetic. | Numerator and denominator bit lengths, intermediate peaks and time for equal work at successive ages. |
| [#138](https://github.com/bwoester/cold-frontier/issues/138) Shutdown | Compare a feasible control with one removal, many removals and cascading shortages. Replay the decision. | Candidate trials, validation cost and total time relative to control. |

## System experiments

These later experiments require application coordination beyond the core studies.

- **Small deployment and growth.** Replay a fixed action and external event trace per player at the operating points above. Compare one and several workers on equivalent hardware where feasible. Report idle memory, CPU, throughput, queue growth and p50/p95/p99 response times alongside worker counts. Check results against a serial reference.
- **Cold return.** Compare resident execution with restoring after 12 hours offline, including an intervening delivery and an externally visible event. Measure reads, writes, restore, catch-up and end-to-end delay. Affected parties must observe effects at the correct effective time even before the owner returns. Pure login-triggered execution may fail this case.
- **Restart burst.** After a simulated outage, replay synchronized and spread-out returns with identical inputs. Report peak memory, backlog drain time and tail latency. Verify no lost or duplicate effects during handoff.

Persistence, eviction, partitioning and scheduling remain open. Report revision, commands, fixture inputs, environment, warmup, repetitions, raw results and limitations. Keep stress runs outside routine CI.
