# Building count measurements

[ADR 0004](../../doc/architecture/adr/0004-aggregated-state.md) · [Grouping and admission](../README.md#mixed-building-upkeep) · [Paired CSV](buildings.csv) · [Investigation #180](https://github.com/bwoester/cold-frontier/issues/180)

## Results

The two implementations produced equal normalized economic results in 32 paired cases. At fixed state diversity, checkpoint bytes and allocations stay nearly flat as the number of copies grows. Time measurements are noisier. For the one-second advance from #180, 80% operate and the remainder split evenly between two deadlines. Each cell gives the old value followed by the grouped value.

| Buildings | Opening checkpoint (B) | Allocated per advance (B) | Elapsed (ms)   |
| --------: | ---------------------: | ------------------------: | -------------: |
|       100 |           11,376 → 672 |          228,840 → 27,496 |  3.185 → 0.119 |
|     1,000 |          106,416 → 696 |        2,118,904 → 27,592 |  5.055 → 0.009 |
|     6,000 |          634,416 → 744 |       12,506,528 → 28,064 | 24.501 → 0.132 |

At 6,000 the returned result adds 336,760 → 904 bytes beyond the inputs. Subtracting these from allocation gives an estimated 12,169,768 → 27,160 transient bytes. The closing checkpoint alone takes 816,704 → 904 bytes. Cached boxed counts up to 127 account for the small steps in opening size.

### Other cases at 6,000 buildings

| Case                     | Allocated per advance (B) | Elapsed (ms)    | Retry claims  | Audit rows    |
| ------------------------ | ------------------------: | --------------: | ------------: | ------------: |
| Mixed production         |       39,726,576 → 52,464 |  36.315 → 0.039 |         0 → 0 |         0 → 0 |
| Shut down half           |       10,622,080 → 34,400 |  23.949 → 0.025 |         0 → 0 |     3,000 → 1 |
| All due, direct supply   |       33,112,320 → 23,488 |  25.911 → 0.015 |     6,000 → 1 |     6,000 → 1 |
| All due, half supported  |       20,655,544 → 30,536 |  23.571 → 0.155 |     6,001 → 2 |     6,000 → 2 |
| One variable recipe      |       75,482,128 → 45,560 |  52.458 → 0.199 |     6,000 → 1 |     6,000 → 1 |
| Competing recipes        | 124,365,440 → 102,101,560 | 59.592 → 66.608 | 6,000 → 6,000 |     6,000 → 1 |

A successful aligned retry adds 168,176 → 208 bytes of transition audit beyond the checkpoint. Partial shutdown adds 84,176 → 208 bytes. With half the retries supported, constructing the synthetic selection took 299,511 → 305 ns and allocated 184,904 → 960 bytes. A separate feasibility trial of that answer took 5,139,095 → 31,692 ns and allocated 6,369,720 → 6,224 bytes. Advancement already includes the initial assessment, strategy invocation and final validation. Do not add these isolated probe times to it.

**Competing recipes still need attention.** In this fixture, 6,000 retries all succeed, but the grouped run was slower. A retry can divert energy from a mill, freeing water for chemical production. An unsupported intermediate prefix can precede a supported endpoint. The core conservatively checks all prefixes when production is required and a changing empty input budget can affect multiple variable pools. The runnable counterexample in [OrderedRecoveryTest](../src/test/java/de/bwoester/coldfrontier/economycore/simulation/OrderedRecoveryTest.java) shows why skipping directly to the end would change admission. Work and cumulative allocation can grow linearly in the selected quantity even with one candidate and one transition. No per-unit inventory is constructed.

### Deadline diversity

Hold all 6,000 buildings off. Opening bytes and allocation for a one-second observation vary as follows.

| Deadlines | Opening checkpoint (B) | Allocated per advance (B) |
| --------: | ---------------------: | ------------------------: |
|         1 |          672,624 → 520 |        8,094,424 → 16,040 |
|         2 |          672,776 → 680 |        8,238,424 → 16,480 |
|       100 |       687,672 → 10,824 |        8,379,544 → 56,408 |
|     1,000 |      824,472 → 104,424 |       8,380,984 → 419,080 |
|     6,000 |    1,584,472 → 624,424 |     8,381,128 → 2,403,176 |

Advancing **through** 6,000 distinct deadlines took 90.54 → 1.18 seconds and allocated 50.98 GB → 143.75 MB in one stress observation. Both executed 6,001 assessments including restore and emitted 6,000 transitions. Audit memory rose from 984,040 to 1,032,040 bytes because the counted rows are larger and no two times merge. The index removes repeated full queue scans. It cannot remove distinct economic boundaries.

## Reproduction and limits

From the repository root with JDK 25 on PATH and baseline commit `0d8c20a64639d68012e62790b76dbf31425bb7bf` available, run

```sh
bash economy-core/benchmarks/buildings.sh > /tmp/buildings.csv
```

[buildings.sh](buildings.sh) compiles [Before](Before.java) against the git archive and [Grouped](Grouped.java) against the checkout, each with [the same driver](BuildingBenchmark.java). The adapters are benchmark-only alternatives. The measured production revision is `3df7e1b`. The script exits unsuccessfully if the normalized observations differ. It compares operating and waiting counts, absolute retry times, stock, extraction, storage, paid coverage, pool rates and progress, gross movements, recipe results, losses, resident service and transition counts by time and outcome. Each fixture uses one type. Unit and acceptance tests separately verify interleaved order and simultaneous roles.

- Linux x86-64, Intel Xeon Platinum 8573C, four CPU quota, Oracle HotSpot 25.0.5.1, 768 MiB fixed heap, `-Xbatch -XX:CompileThresholdScaling=0.1`. One process per revision in fixed case order. Five ten-building workloads receive 500 preliminary calls each. Each regular row has one diagnostic run, 12 warmups and 15 samples per operation. The CSV gives separate medians of wall nanoseconds and current-thread allocated bytes. The three long staggered rows each use one instrumented call after the regular rows. JIT, GC and shared machine scheduling affect these observations. No CI timing gate.
- The Java agent sums shallow sizes of identity-distinct reachable objects via `Instrumentation.getObjectSize`. Each checkpoint is traversed independently. Exclusions include the catalog, shared definitions and terms, stock seed balances, recipe definitions, epoch, default storage, enum constants, shared empty values and small cached numbers. Old short IDs and facility records are private. This estimates incremental live graphs, without measuring process RSS or GC pauses. `output_bytes` counts newly reachable result objects beyond shared and input graphs. `audit_bytes` counts the transition list beyond the closing checkpoint. Thread allocation includes the returned result. The transient estimate assumes newly reachable objects were allocated during the call.
- `steady`, `aligned`, `waiting` and `staggered` use 100 stored water and a cost of 1/60,000 water/h. Retry times start at second 3,600 and differ by one second. `steady` also advances through the first deadline. `mixed` combines counted energy and water extraction, energy and prepaid iron upkeep, ice storage and water conversion.
- `shutdown` removes half the water supply. `halfRetry` supplies water for half the due group. The injected answer keeps half in each case. The separate selection and trial columns time building the proposal and evaluating it against the captured decision. Blank columns mean no strategy call. `coupled` has an established energy-driven pump and claims on energy and water. `competing` has a mill and chemical producer sharing water with fixed claims on energy and chemicals.
- Scope is the representation change for [#81](https://github.com/bwoester/cold-frontier/issues/81). Allocation profiling, retained-heap population studies and production selection costs remain separate in [#135](https://github.com/bwoester/cold-frontier/issues/135), [#136](https://github.com/bwoester/cold-frontier/issues/136) and [#138](https://github.com/bwoester/cold-frontier/issues/138). The advancement study in [#140](https://github.com/bwoester/cold-frontier/pull/140) examines other sources of boundaries. These measurements do not skip funding or merge distinct deadlines.
