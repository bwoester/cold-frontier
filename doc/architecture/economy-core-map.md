# Economy core map

**Review snapshot · 16 December 2026 · [main at 2d6fefc](https://github.com/bwoester/cold-frontier/tree/2d6fefcc0f96ee52064ca9d0277e8fa13c655c67)**

Start with the player question. Follow the links to the rule, the implementation and a scenario that could falsify the answer. [Policy choices](#policy-choices) distinguish extension points from fixed rules. [Cost evidence](#cost-evidence) separates measurements from open questions. [Research findings](#research-findings) and [rule changes](#rule-changes) describe alternatives under review.

| Player question | Area | What we can rely on | Main limit |
|---|---|---|---|
| Can I spend this unit now? | [Time and orders](#time-and-orders) | **Covered** for ordered purchases | Cross-colony coordination |
| Why did the mine slow down? | [Extraction](#extraction) | **Covered** for quadratic deposits | Energy-dependent work |
| Where did my iron go? | [Production](#production) | **Covered** for pooled commitments | Competing starts and reservation policy |
| Why are both factories slow? | [Shared inputs](#shared-inputs) | **Bounded** shared supply | Continuous chains |
| Why did a facility stop? | [Operation and recovery](#operation-and-recovery) | **Bounded** admission checks | Shutdown policy and trial costs |
| Why are residents thirsty? | [Survival and labor](#survival-and-labor) | **Bounded** service accounting | Upstream protection and staffing |
| Why was cargo lost? | [Storage and deliveries](#storage-and-deliveries) | **Bounded** local settlement | Shipment lifecycle |
| Will the new building help in time? | [Construction and services](#construction-and-services) | **Bounded** activation | Queues and service effects |
| Will I see the same history tomorrow? | [Advancement and history](#advancement-and-history) | **Bounded** checkpoint continuation | Durable audit, CPU and memory |

**Covered** means executable core scenarios support the named behavior. **Bounded** highlights a specific missing interaction or external responsibility. Neither label certifies throughput or every edge case. The [scenario index](../game-design/scenarios/README.md) distinguishes core, legacy and pending examples. [Architecture guidelines](economy-core.md) define the target. This map adds no rule.

### Follow a change across areas

| Starting point | Follow the consequences | Evidence to inspect |
|---|---|---|
| Remove fixed costs from mines | [Upkeep](#producer-upkeep) → [retries](#operation-and-recovery) → [settlement count](#cost-evidence) | G25 aligned and staggered, synthesis §10 |
| Add a power ingredient | [Extraction](#extraction) → [shared inputs](#shared-inputs) → [water](#survival-and-labor) | ADR 0005, PR #143, [studies 00 and 04](#research-findings) for coupling risks |
| Let industry use partial steel | [Production](#production) → [stock](#storage-and-deliveries) → [buyer](#time-and-orders) | [Studies 00, 03 and 04](#research-findings), cases A and E |
| Reserve supplies for residents | [Water](#survival-and-labor) → [funding](#production) → [exports](#storage-and-deliveries) | [Studies 01, 02 and 05](#research-findings), cases B, C and K |
| Advance fourteen offline days | [Time](#time-and-orders) → [payments](#operation-and-recovery) → [restore](#advancement-and-history) | [Cost evidence](#cost-evidence), [study 06](#research-findings) |

## Dependencies

Read arrows as “can change”. The [phase diagram](../game-design/colony-phases.md) separately defines event order. Time, exact balances and replay span the entire graph.

```mermaid
flowchart TD
    Orders["Orders and deliveries"] --> Stock["Usable stock"]
    Mine["Deposit and extraction"] --> Stock
    Build["Building completion"] --> Active["Operating facilities"]
    Stock --> Active
    Stock --> Water["Resident water service"]
    Active --> Space["Storage capacity"]
    Space --> Stock
    Active --> Rates["Supported work rates"]
    Stock --> Paid["Funded operations"]
    Paid --> Rates
    Rates --> Output["Products and consumption"]
    Output --> Stock
    Output --> Water
    Water -->|Priority| Rates
    Labor["Whole crews"] -.-> Active
    Water -.->|Population effects| Labor
```

Solid edges describe dependencies exercised in the core. Dashed edges show the wider design. A cycle can pass through stock or a later decision. It does not imply a supported instantaneous flow loop.

**Trace a shortage.** A new scanner draws fixed power. Less power may reach an already funded waterworks. The ice remains committed while water production slows. A full tank can hide the problem until it empties. At that boundary check [resident protection](#survival-and-labor) before attributing the shortage to too little ice. This is a diagnostic example using a hypothetical scanner.

## Time and orders

[Phase rules](../game-design/colony-phases.md) · [SettlementRun](../../economy-core/src/main/java/de/bwoester/coldfrontier/economycore/simulation/SettlementRun.java) · [Boundary scenarios](../game-design/scenarios/resource-settlement.feature) · [Command ordering](command-ordering.md)

A player may use continuous yield earned up to the boundary. A discrete unit finishing there settles after the action. The caller supplies the order of simultaneous purchases. Changing the tie rule can change the buyer at equal final stock. Compare receipts immediately before, at and after a credit. Any batching proof must preserve these distinctions.

## Extraction

[Pooling](../game-design/economy.md#pooled-extraction-per-colony-and-resource) · [ADR 0005](adr/0005-quadratic-deposit-density.md) · [Deposit](../../economy-core/src/main/java/de/bwoester/coldfrontier/economycore/production/Deposit.java) · [Floor and restore](../game-design/scenarios/deposit-extraction.feature)

Interchangeable miners share progress. Supported work and remaining reserve determine gross yield. At the configured floor, reserve debit stops while extraction continues. Overflow still counts as work. The core scenarios demonstrate depletion despite older deferred wording in the [design overview](../game-design/economy.md#declining-yield-and-time-as-a-resource).

**Separate decisions.** With no power ingredient, the two charging rules coincide. If configured, [#142](https://github.com/bwoester/cold-frontier/issues/142) and [PR #143](https://github.com/bwoester/cold-frontier/pull/143) describe charging supported work before density. A catalog ban on fixed producer upkeep is a [different proposal](#producer-upkeep). Neither implies that mines require energy.

## Production

[Funding rules](../game-design/economy.md#pooled-processing-per-colony-and-recipe) · [RecipeWork](../../economy-core/src/main/java/de/bwoester/coldfrontier/economycore/production/RecipeWork.java) · [Funding and interruptions](../game-design/scenarios/resource-settlement.feature) · [Reservation study #44](https://github.com/bwoester/cold-frontier/issues/44)

One effective recipe shares one operation per colony. A full discrete bill can be committed even with zero power. Funded progress of zero differs from an unfunded operation. A pause preserves inputs and progress. Continuous inputs follow work. Completion can trigger a new bill at the same instant. This coupling limits the benefit of grouping outputs alone.

## Shared inputs

[Priority](../game-design/economy.md#sharing-resources-between-upkeep-and-recipes) · [RecipeRates](../../economy-core/src/main/java/de/bwoester/coldfrontier/economycore/simulation/RecipeRates.java) · [Shared-input scenarios](../game-design/scenarios/shared-input-allocation.feature) · [Current exclusions](../../economy-core/README.md#sharing-continuous-inputs)

At empty input stores, joint progressive filling raises relative utilization together and freezes users of binding constraints. Multiple funded recipes can share energy even though [#130](https://github.com/bwoester/cold-frontier/issues/130) remains open. A continuous product may support upkeep. Feeding it directly into another continuous recipe and using variable deposit supply as a continuous recipe input remain excluded. [#131](https://github.com/bwoester/cold-frontier/issues/131) concerns the former. Adding a water-cooled generator to a powered waterworks therefore changes the supported problem.

## Operation and recovery

[Upkeep](../game-design/economy.md#pooled-upkeep-settlement) · [OperatingAssessment](../../economy-core/src/main/java/de/bwoester/coldfrontier/economycore/simulation/OperatingAssessment.java) · [Payment and restart scenarios](../game-design/scenarios/mixed-upkeep.feature) · [Strategy contract](simulation-decision-strategies.md#operating-selection-and-restart-order)

Fixed claims require full support. Discrete coverage is prepaid per resource and retained across changes. If the full proposal fails, the selected set must still work after lost contributions are removed. A due restart cannot rely on another simultaneous restart's output for admission. Ingredient starvation alone needs no eight-hour retry. See [policy choices](#policy-choices) and [recovery measurements](#cost-evidence).

## Survival and labor

[Survival rule](../game-design/economy.md#colony-survival-and-critical-supply) · [Whole crews](../game-design/economy.md#allocation-and-productivity-during-understaffing) · [Drinking scenarios](../game-design/scenarios/drinking-water-timing.feature) · [Supply conflict #129](https://github.com/bwoester/cold-frontier/issues/129)

With a fixed population the core records served and unmet water. For 100 residents consuming two units per hour, one stored unit covers 30 minutes without inflow. Protecting available water alone cannot guarantee power for its production. [#129](https://github.com/bwoester/cold-frontier/issues/129) identifies avoidable thirst even with priority checks. Whole-crew reassignment and subsequent population changes extend beyond this fixed-demand model. A [starting habitat](../game-design/economy.md#autonomous-starting-habitat-proposal) is a proposal for a minimum recovery path, not a solution for the full population.

## Storage and deliveries

[Capacity rules](../game-design/economy.md#storage-and-bunkers) · [Storage](../../economy-core/src/main/java/de/bwoester/coldfrontier/economycore/stock/Storage.java) · [Local scenarios](../game-design/scenarios/storage-settlement.feature) · [Pending delivery lifecycle](../game-design/scenarios/delivery-completion.feature)

An instantaneous delivery can fund a bill before excess is discarded. Zero capacity blocks elapsed flow through that store. Removing an operating warehouse can reduce capacity and cause loss. Local settlement accepts identified deliveries. Authorization, cancellation and fleet coordination need separate evidence. A full store currently allows otherwise supported work to continue.

## Construction and services

[Completion rules](../game-design/economy.md#construction-completion-and-production-progress) · [Activation checks](../../economy-core/README.md#automatic-recovery-and-operating-selection) · [Mixed scenarios](../game-design/scenarios/mixed-upkeep.feature) · [Research](../game-design/economy.md#account-wide-research) · [Exchange concept](../game-design/economy.md#intergalactic-exchange-idea)

A completion introduces a candidate. Benefits depend on operation. The single new completion limit bounds admission work at one instant. Queue planning, account-wide research progress and permissions such as trading require their own rules. A paid service can affect players without adding a resource rate. A paid store also changes what other facilities can do.

## Advancement and history

[Colony boundary](adr/0002-colony-stateless-computation.md) · [Exact quantities](../../economy-core/src/main/java/de/bwoester/coldfrontier/economycore/quantity/Quantity.java) · [Advance API](../../economy-core/src/main/java/de/bwoester/coldfrontier/economycore/simulation/ColonySimulation.java) · [Audit requirements](../game-design/economy.md#resource-allocation-audit) · [#78](https://github.com/bwoester/cold-frontier/issues/78)

Advance from a settled checkpoint to the next consequential boundary. Compare a direct call with split calls and a restored checkpoint. Check balances, funded progress, remaining coverage, deposit, deadlines, ordered outcomes and what happens on the next action. A snapshot sufficient for continuation cannot by itself answer which earlier purchase failed. Persistent ordered retrieval is separate work.

## Policy choices

| Decision | Who chooses today? | What stays mandatory? |
|---|---|---|
| Shortfall and restart order | Public [Upkeep.Selection](../../economy-core/src/main/java/de/bwoester/coldfrontier/economycore/simulation/Upkeep.java). The [default constructor](../../economy-core/src/main/java/de/bwoester/coldfrontier/economycore/simulation/ColonySimulation.java) throws if selection is needed. First policy [#123](https://github.com/bwoester/cold-frontier/issues/123). | Core validates the complete set and ordered retries. Invalid proposals cannot spend stock. |
| Next retry | Public `Upkeep.Recovery` supplies the delay. Default eight game hours per affected facility. | At the deadline the core checks actual eligibility again. |
| Relative utilization | Internal [RecipeAllocation](../../economy-core/src/main/java/de/bwoester/coldfrontier/economycore/simulation/RecipeAllocation.java) defaults to progressive filling. Stable ID priority is a benchmark comparator. | Respect all shared budgets. Changing allocation can starve peers. |
| Competing discrete bills | [Input order](../../economy-core/README.md#recipe-funding-and-work) determines first appearance of each pool. | Commit a complete bill atomically. Funding and throughput are separate. |
| Crews and broader priorities | [Design candidates](simulation-decision-strategies.md#candidate-decisions), [#47](https://github.com/bwoester/cold-frontier/issues/47). | Distinguish whole staffing from fractional utilization. |

## Cost evidence

The [workload model](workload-model.md#reference-colonies) describes assumptions. The G25 and recovery figures below come from [draft PR #140](https://github.com/bwoester/cold-frontier/pull/140) at [749348a](https://github.com/bwoester/cold-frontier/blob/749348a1455c4c24846969962cfc43c357017d58/doc/architecture/advancement.md). These synthetic runs start from settled colonies. They measure simulation calls, excluding persistence and server scheduling.

```mermaid
flowchart TD
    Output["Finished units"] --> Times["Distinct settlement times"]
    Bills["New input bills"] --> Times
    Renewal["Upkeep renewals"] --> Times
    Retry["Retry deadlines"] --> Times
    Times --> Checks["Operating assessments"]
    Checks --> Solve["Flow and allocation work"]
    Checks --> Trials["Extra admission trials"]
    Trials --> Solve
```

**Read the overlap first.** In [G25](https://github.com/bwoester/cold-frontier/blob/749348a1455c4c24846969962cfc43c357017d58/doc/architecture/advancement.md#measured-24-hours-at-r--u--25), 1,000 facilities and 25 pools complete 600 operations over 24 game hours. Each pair below shows aligned → staggered production. The [G25 measurements](https://github.com/bwoester/cold-frontier/commit/f52994e369c020d5039732af2644dee718a1da5b) use the same production sources as the earlier recovery runs. CPU is median thread time. MB sums allocation over the call.

| Isolated or combined cause | Boundaries | Assessments | CPU ms | Allocated MB |
|---|---:|---:|---:|---:|
| Output only | 24 → 600 | 25 → 601 | 49.9 → 1,059 | 21.5 → 561 |
| Funding only | 24 → 600 | 25 → 601 | 98.5 → 1,462 | 23.4 → 578 |
| Upkeep only | 600 → 600 | 601 → 601 | 1,045 → 1,212 | 589 → 589 |
| Combined | 600 → 600 | 601 → 601 | 948 → 1,114 | 527 → 528 |

These controls change settlement types. Do not subtract rows to estimate savings. In the aligned combined run, 576 boundaries contain only an upkeep renewal. In the staggered run, every renewal coincides with a completion and a new bill. Removing the same upkeep can therefore remove many scheduled stops or none. Test both schedules.

| Cost question | Evidence and next check |
|---|---|
| Can we skip work? | [#81](https://github.com/bwoester/cold-frontier/issues/81) · [Joint funding test](https://github.com/bwoester/cold-frontier/blob/749348a1455c4c24846969962cfc43c357017d58/doc/architecture/advancement.md#which-work-could-be-avoided). Test grouped payments separately from reusing unchanged allocation when accounting must still run. Include failed proofs. |
| Is the solver the bottleneck? | [Core measurements](../../economy-core/README.md#allocation-measurements). At 125 pools in the dense cascade, progressive allocation alone took 1.056 ms versus 31.9 ms for the eight-retry scenario together and 120.9 ms staggered. These are different workloads. Profile the repeated calls before replacing the policy. |
| How costly are shutdowns? | [Recovery stress](https://github.com/bwoester/cold-frontier/blob/749348a1455c4c24846969962cfc43c357017d58/doc/architecture/advancement.md#recovery-and-validation) with 6,000 facilities and eight failed retries in one versus eight waves saw 24 → 192 pending scans and 89 → 574 ms CPU over a day. [#138](https://github.com/bwoester/cold-frontier/issues/138) isolates proposal selection and validation. |
| Which operations create garbage? | [#135](https://github.com/bwoester/cold-frontier/issues/135) tracks allocation sites and GC. Cumulative MB above cannot establish GC pauses, peak live memory or a leak. |
| How many colonies fit? | [#136](https://github.com/bwoester/cold-frontier/issues/136) tracks retained heap per checkpoint. Measure shared definitions separately from per-colony state. No capacity estimate follows from G25 allocation. |
| Can exact arithmetic grow expensive? | [#137](https://github.com/bwoester/cold-frontier/issues/137) tracks numerator and denominator growth over long runs. Measure bit lengths and CPU across restore before deciding on precision changes. |

## Research findings

[Investigation #141](https://github.com/bwoester/cold-frontier/issues/141) · [Earlier A–D comparison](../resource-model-study.md) · [Common tests A–M](https://drive.google.com/file/d/1VxXOttD_oavdxuQk4PVugq9FY4FbDcm8/view) · [Synthesis v2](https://drive.google.com/file/d/1I2MOIn_npn0Rc2wMk7euKBpn0xZgsRAK/view). Drive links require existing access. Each numbered report is paired with its validation. Here D means whole and continuous goods with separate settlement rules. A different game may change the buyer. An optimization of D must preserve the buyer.

| Evidence | Candidate and area | Boundary of the result |
|---|---|---|
| [00](https://drive.google.com/file/d/12Yq6u57tZnHXnVPIaAuwEqRCGHwvi9Pt/view) · synthesis §§5–6 | Work backwards from demand through [continuous chains](#shared-inputs) in an acyclic network with one controllable producer per intermediate. | Two alternative routes can lack a single least resource load. Continuous intermediate availability changes the game. |
| [01](https://drive.google.com/file/d/1XxgY4lfgbJFoXdDMavvE25t-gKYNCfJR/view) · [test](https://drive.google.com/file/d/1Jq3m0rYZVSLDdXxLa_Z4hwlJMAFDP7VH/view) | Timed Petri nets reserve inputs and destination space for [production](#production). Accelerate certain repeating networks. | A finite mine can invalidate the unbounded matrix prediction after one unit. Bound the jump by reserves. The event model survives this counterexample. |
| [02](https://drive.google.com/file/d/1wELDHz3P0DadeUdDqtLoW--Z_mLDdvUM/view) · [test](https://drive.google.com/file/d/1AunMeSJLjG5hm9BfgfpZBR8F7eQlLZ4T/view) | Fixed routes with backpressure support long jumps for [storage](#storage-and-deliveries). | A fixed initial space check can reject energy despite later consumption. In B/C, less offered power delivered more water. A throughput bound alone cannot choose among competing claimants. |
| [03](https://drive.google.com/file/d/14x0c_ZmS8yMXMi3b8vHHC248vhpCUBFw/view) · [test](https://drive.google.com/file/d/1Tqd2L9FA9TolsrI0-GY-JEsTUUULwLY3/view) | Ordered shifts make [allocation](#policy-choices) explicit. Skip proven repeated decisions. | Case E changed the buyer with equal hourly totals. Shift timing is a rule choice. Original validation CPU samples are unavailable. |
| [04](https://drive.google.com/file/d/1jfCMtObS2x8E5LyHLpzQj4LdG24QLcLC/view) · [test](https://drive.google.com/file/d/12uhoMxoDEwY2smXd2LqOxGpOHBnRK75m/view) | Periodic starts and positive durations model [production windows](#time-and-orders). | In K service resumed at minute 91, drinking at 723. Small industrial lots repeatedly took energy before a water lot could start. General restore equivalence remains unproven. |
| [05](https://drive.google.com/file/d/1LIH97ytoWWWs88LpdHdkyfF1sVCnoZiW/view) · [test](https://drive.google.com/file/d/1fHrP-oog_SgEIpc_fjXnE1JdntGiK4B8/view) | Test a proposed withdrawal against the [survival plan](#survival-and-labor). | Validation §4.1 refutes the general guarantee. A reserve can block its own beneficiary. Check combined orders and exemption rights. |
| [06 §10](https://drive.google.com/file/d/1I2MOIn_npn0Rc2wMk7euKBpn0xZgsRAK/view) | Certify safe groups of payments for [D](#advancement-and-history) and fall back at the first uncertain group. | 2,080 constructed cases agreed with the single-event check, 1,002 reached the target under the certificate. No production speedup or general success rate follows. |

In K, designs differ in depletion floors, cadence and storage semantics. Use the first divergent decision to locate a cause. Ranking by final water alone confounds these changes. The rejected claims above are narrower than the mathematical methods.

## Rule changes

### Producer upkeep

**Proposal under discussion.** Forbid fixed upkeep on extractors and processors. Whether mines consume a work ingredient remains independent. If the ban is adopted, validate combined building contributions in the catalog and revisit mixed fixtures. The existing [legacy example](../game-design/scenarios/fixed-upkeep.feature) uses an iron mine with fixed power.

```mermaid
flowchart TD
    Ban["Remove producer upkeep"] --> Claims["Fewer fixed claims"]
    Claims --> Trials["Fewer candidates for shutdown"]
    Claims --> Stops["Fewer renewal claims"]
    Ban --> Idle["Idle plants cost less"]
    Idle --> Expansion["Extra capacity becomes cheaper"]
    Services["Paid storage and services remain"] --> Check["Still validate lost capacity"]
    Crews["Whole crews remain"] --> Check
    Other["Recipe bills still fall due"] --> Limit["Limited reduction in total stops"]
    Stops --> Limit
```

**What would change in G25?** Its 200 extractors pay the entire fixed ice bill. Removing that bill while freezing all other scheduled activity leaves 24 aligned or 600 staggered production instants. These counts follow from the fixture. The runtime change is unmeasured. If a surviving service still renews at those same instants, the gain can vanish. If a paid warehouse shuts down, losing storage can still break another facility's supply. Removing one more building can still make another facility infeasible.

### Other decisions to compare

Each row is a separate experiment. Change one rule at a time and replay the same orders.

| Rule under review | Potential gain | Player cost or remaining coupling | Discriminating check |
|---|---|---|---|
| [Add energy per mining work](#extraction) | With constant supported work, power demand stays constant as density falls. | Energy per unit rises. A later iron shortage can still slow steel. | At half density and 80 work/h compare no charge, 40 energy/h per-output pricing and 80 energy/h per-work pricing at coefficient one. |
| [Bind on first work](#production) | A powerless mill leaves iron available for repairs. | Joint admission of material and power. Even tiny positive work can bind the full bill. | Request the last iron during an outage, then repeat with a trickle of power. |
| [Allow continuous intermediates](#shared-inputs) | Fewer whole-unit handoffs. | Earlier spending and possible feedback. Storage still matters for reserves. | Two one-hour stages from empty intermediates. Compare first finished unit after two hours with one hour under immediate flow and no transport delay. |
| [Add protected reserves](#survival-and-labor) | Prevent repeated small consumers from starving a larger critical start. | Excess protection can idle industry. | Repeat K with a protected waterworks input, then sell two jointly needed resources together. |
| [Group retries](#operation-and-recovery) | Potentially fewer scans. | A shared schedule can change time offline and winners. | Compare facilities shut down one minute apart. Reuse computations first while retaining both deadlines. |
| [Throttle on full stock](#storage-and-deliveries) | Save deposit and inputs currently discarded. | Downstream demand now feeds back into upstream work. | Open a full warehouse to a simultaneous withdrawal. Check loss, remaining deposit and next completion. |

**Keeping this map current.** When changing a rule, update the affected row and link the decisive scenario. When reporting measurements include revision, workload and metric. Keep decisions in [ADRs](adr/README.md), evidence in the linked studies and outstanding choices in issues.
