---
status: proposed
type: architecture-notes
---
# Domain Contract for Resource Simulation

**Historical motivation.** The archived [IceWars resource calculation article](../game-design/icewars-references.md#historical-resource-simulation) describes elapsed-time materialization with stale rates for coupled quantities during absence. Our effective-time and subdivision-invariance requirements intentionally avoid that approximation; the historical description does not prescribe a runtime architecture. Population-dependent accrual and shortage effects remain to be specified and implemented (#74, #30).

## Stage 1

The resource simulation advances the economy of a prepared colony with predefined facilities. It receives the economically relevant state at a known game time and a target game time. The game rules are available to the simulation. It computes production, consumption, and the resulting transitions from the evolving state.

The result contains the updated state and the game time reached, along with the domain events that occurred and their effective game times. The resulting state is the starting point for the next interval. In the absence of external interventions, advancing directly or in segments yields the same final domain state and the same events over the full interval.

**Independence from intermediate timestamps.** Given the same initial state and no external interventions, additional queries or advancement intervals must not create or destroy resources. At the same target game time, stocks, production, consumption, and domain events with their effective game times match. Dividing advancement into segments must preserve fractional quantities. Produced resources become available in whole units. Fractions remain in the updated state as production progress. Numeric representation, including a possible integer scale, remains open.

Facilities advance together in the context of the colony. The caller does not specify rates or the order of individual facilities.

**Waterworks example.** In the [water production acceptance case](../game-design/scenarios/water-production.feature), the recipe ingredient shortage belongs to the interval that reaches minute 36. A subsequent interval starting at minute 36 does not report it again.

### Construction Completion, Fractions, and Availability

The [confirmed rules for construction completion and production progress](../game-design/economy.md#construction-completion-and-production-progress) apply regardless of the engine. When advancement crosses construction completion, it accounts for the existing facilities up to completion and the new building after that, subject to its operating conditions. Completion itself creates no resource unit. Processing in phases must introduce neither retroactive production nor an additional delay.

In addition to available whole units, the result must preserve unfinished production progress or allow it to be reconstructed without loss. Two intervals that each produce half a unit of progress yield one available unit together. Intermediate evaluations must not shift that time. This leaves numeric format and storage layout open. Showing rates per hour leaves internal time resolution and advancement intervals open.

### Pooled Extraction

Extraction follows the [pooling rules per colony and resource](../game-design/economy.md#pooled-extraction-per-colony-and-resource). Derive available whole units from pooled extraction quantities before rounding any building's output. The shared remainder persists through construction completion. The internal aggregation and storage structures remain open. Processing also uses shared capacity per colony and recipe, as described below.

### Inputs for a Unit in Progress

Every building that runs a recipe follows the [pooling rules per colony and recipe](../game-design/economy.md#pooled-processing-per-colony-and-recipe). Start a unit when the shared operation has effective processing capacity and all required input quantities are available. Withdraw the full set of inputs together exactly once. If any input is missing, leave all ingredients in stock and wait.

The shared operation accumulates progress in game time at its effective pooled rate. Retain fractional progress in the unit in progress. On completion, credit the whole unit exactly once to its designated stock. Evaluate the next unit at that same game time. The [restart acceptance case](../game-design/scenarios/water-production-restart.feature) illustrates automatic restart once the ingredients and capacity are available.

**Waterworks example.** The following timeline uses a recipe of 1 ice and 2 energy per unit of water, with enough energy for six units. Each finished unit enters the colony stock.

- **Minute 0:** Before production first starts, the prepared pool contains 6 ice and 0 water. On initialization, the plant withdraws 1 ice and 2 energy and starts the first unit. The initialized state at minute 0 contains 5 ice and 0 water in the pool and the first unit in progress. Advancing to the game time already reached returns that state without new events. The first unit becomes available at minute 6.
- **Minute 30:** The fifth unit of water becomes available. The plant withdraws the last unit of ice and 2 energy for the sixth unit. The pool has no ice left.
- **Minute 33:** The pool contains 5 water and 0 ice. The sixth unit is half finished.
- **Minute 36:** The sixth unit of water becomes available. The plant cannot start another unit because both ice and energy are insufficient. The recipe reports an ingredient shortage at this time.

The ingredient shortage marks the failed start of the next unit. Both ingredients reach zero at minute 30 when they are withdrawn for the last funded unit. What happens to inputs already withdrawn if production is canceled remains open.

## Responsibilities When Adding Other Game Mechanics

| Role | Responsibility | Boundary |
| --- | --- | --- |
| Resource simulation | Compute stocks, production, consumption, and the resulting economic transitions. | Has no knowledge of transport plans, combat rules, or player commands. Advances only the state it owns. |
| Game mechanic that owns the action | Plan or evaluate its own action and determine its effect. Examples include transport, combat, construction, and research. | A mechanic does not directly change stocks or other state it does not own. For example, completing unloading hands off cargo for acceptance according to the rules, and the outcome depends on available storage capacity. |
| Game flow coordination | Account for the next relevant change, advance affected states to its effective game time, apply actions and consequences in the order specified by the rules, then continue. | Production and combat rules belong to their respective mechanics. The colony game-time coordinator applies the implemented phase order. Other mechanics require their own priority rules. |

A time can be known in advance or follow from the progress of a mechanic. For example, the expected completion time of a construction order can shift because of an economic bottleneck. A spontaneous player command receives an effective game time under the rules for game flow coordination. Handling late and simultaneous actions remains part of the [open question on command ordering](command-ordering.md).

See [Strategy Pattern for Simulation Decisions](simulation-decision-strategies.md) for choosing among valid allocations, including staffing and competing upkeep demands.

For drinking-water demand, apply the [confirmed availability rule](../game-design/economy.md#priority-during-water-shortages) at the effective game time. The [drinking-water timing scenarios](../game-design/scenarios/drinking-water-timing.feature) specify the outcomes for water completed at that time and water completed later.

### Building Activation Boundary

**Implemented for current game-time facility effects (#75).** Construction records physical completion and leaves the facility pending. Shutdown evaluation can select a pending facility. After supply and shutdown, activation adds each survivor to the operating group at the same effective time. Operating counts govern extraction, upkeep, facility-backed recipe rates and storage contributions. The activation gate holds independently of the order of earned-work substeps, where construction currently settles last. The pending completion is local to the boundary. Settled checkpoints retain the facility groups, and future operating effects such as research and scanner range follow the same gate. See the [colony gameplay phases](../game-design/colony-phases.md).

### Storage Capacity Loss and Ordered Audit

For resources that require storage, sum contributions from operating facilities. The sum can be zero. Other resources have unlimited storage. Pooled production and recipe completions credit only the amount that fits at settlement, using the stock after player actions and before supply and activation. Finished overflow is discarded and fractional production progress carries forward. Production and recipe completion events report produced, accepted and lost quantities per resource, including fully rejected output. The colony ID and resource key identify pooled production, and recipe completions record the stable recipe ID.

Game-time production rates are nonnegative. Operational resource consumption is charged through pooled upkeep or prepaid recipe inputs. The iron mine's former signed energy rate is now energy upkeep. A settled checkpoint from the old live catalog can carry a negative energy production fraction. Restore moves that accrued demand to upkeep before resuming the clock. The next settled save stores it only as upkeep. A conflicting energy upkeep fraction or another negative resource carry requires a migration decision.

An upkeep shutdown that reduces capacity immediately discards excess stock for each affected resource. A later increase at the same effective game time cannot recover the loss. The gameplay rule also applies to future causes of capacity loss. For a shutdown, the engine emits the shortfall and shutdown before the capacity change and any discarded quantities. A subsequent activation and its capacity increase follow at the same timestamp. Capacity changes include the previous and resulting capacity by resource. See the [phase trade-offs](../game-design/colony-phases.md#storage-loss-and-balancing-considerations).

In-memory tests verify emission order and confirm that restore from a settled checkpoint does not apply the loss again. Serialization tests round-trip individual audit payloads. Runtime audit writes use one NATS key-value key per colony with up to ten revisions per key, and the runtime read API does not expose that history. Retrieval of a historical sequence after restart remains unverified and is tracked in [#78](https://github.com/bwoester/cold-frontier/issues/78).

### Building-Specific Upkeep Effects

**Maturity:** Generic pooled upkeep, shortfall and shutdown for extraction and processing are implemented (#67, #70). The extension design below is a goal, not an implemented dispatch mechanism. Research-specific behavior is decided but deferred until research is implemented ([#72](https://github.com/bwoester/cold-frontier/issues/72)); orbital shipyards are a deferred concept ([#73](https://github.com/bwoester/cold-frontier/issues/73)).

The [fixed upkeep rules](../game-design/economy.md#colony-survival-and-critical-supply) pool accrual by resource. Apply all-or-nothing withdrawal to the colony bill. On failure, shut down the buildings selected by the strategy at the effective shortage time. Stop its contributions to extraction and recipe processing at that boundary. End upkeep for the stopped operation and retain progress already earned. A missed payment creates no arrears. Building-specific rules govern any additional effects of the shutdown and the conditions for resuming operation.

**Architecture goal.** Follow the open–closed principle for reactions to unpaid upkeep. The evaluator attempts one pooled bill and reports its due amounts and eligible stock at the effective game time. A separate strategy selects eligible buildings for shutdown. The simulation applies the common shutdown rule. Separate domain components own the building-specific consequences and recovery. A new consequence should extend that logic without requiring a building-specific branch in the evaluator.

The game flow applies the relevant effect before advancing work that depends on the affected building or service. The same state and allocation outcome must produce the same transition on replay. Repeated evaluation of a building already in the same shortage state must avoid starting the transition again. For example, future orbital shipyard logic would start a controlled descent and remove the yard's contribution to construction (the pooled shipbuilding model remains proposed), while future research logic would remove the facility's contribution to the player's research rate.

The prototype keeps building counts by type for pooled rates. Shutdown
strategies can inspect operating completion times, stored as a count for
prepared buildings and a compact chronological history for later completions.
The default strategy uses completion time and compares building type names
only for same-time ties. A shutdown removes one eligible completion and
adds one to the shut-down count.

**Implementation options.** A listener, registered handler, or plugin can receive the shutdown outcome by building type and apply its domain rule. The dispatch mechanism, execution boundary, and plugin loading model remain open. See [fixed upkeep rules](../game-design/economy.md#colony-survival-and-critical-supply) and [#49](https://github.com/bwoester/cold-frontier/issues/49).

## Phase Order of the Tick Prototype

The [historical fixed-tick coordinator](https://github.com/bwoester/cold-frontier/blob/9e1273c4d65479ffe8a6fbba236a16feef19fd25/lib/src/main/java/de/bwoester/coldfrontier/TickCoordinator.java) incremented the tick counter before running these phases.

| No. | Prototype phase | Domain rationale and open questions |
| ---: | --- | --- |
| 1 | Inputs (`handleInput`) | A defined time for player commands determines the stocks they see and the consequences the economy takes into account afterward. Running inputs before the resource phase is a proposal. |
| 2 | Resources (`handleResourceUpdates`) | Each planet advances elapsed recipe work and books net production. It then [evaluates new recipe starts](../game-design/economy.md#pooled-processing-per-colony-and-recipe) using the updated stock. A start funded by newly produced whole units begins with zero progress. The prototype ledger books production and recipe changes separately. How producers and recipes share inputs at the same game time is open ([#30](https://github.com/bwoester/cold-frontier/issues/30)). |
| 3 | Completions (`handleFinishedUnits`) | The prototype takes completed buildings into account after the resource phase, so they contribute to production in the following tick at the earliest. The rule is defined by the [timing boundary at construction completion](../game-design/economy.md#construction-completion-and-production-progress). Whether the implementation satisfies it also depends on the interval assigned to the resource phase and the time assigned to completion. |
| 4 | Queues (`handleQueuedUnits`) | After completion, the freed construction slot can go directly to the next order. That local order suffices within the same construction queue as long as no other mechanic needs to intervene between completion and the start of the next order. |
| 5 | Movement (`handleMovement`) | A separate phase makes sense if conflicts should use positions reached after movement. The prototype's phase order alone leaves arrival and interception rules open. |
| 6 | Conflicts (`handleConflicts`) | Resolution can build on movement results and change stocks or facilities. Priority relative to other changes at the same game time needs concrete test cases. |
| 7 | Visibility (`handleVisibilityUpdates`) | A domain phase makes sense if visibility determines which actions are allowed at the same game time. A display-only view can be derived from game state. |
| 8 | Persistence (`handlePersistence`) | Technical step. Saving at a given point does not establish a gameplay priority rule by itself. |
| 9 | Cleanup (`handleCleanup`) | Technical cleanup needs no domain phase. An expiry with a gameplay effect, such as the end of a bonus, needs a rule defining when it takes effect. |

### When a Separate Phase Makes Sense

The [colony gameplay phase diagram](../game-design/colony-phases.md) describes the game-time sequence for the colony economy. The tick table above describes the earlier coordinator. The retirement and coverage mapping are documented in [#68](https://github.com/bwoester/cold-frontier/issues/68).

A domain phase defines **what state subsequent game rules see at the same game time**. A separate phase makes sense when ordering groups of actions changes an observable result and can be explained as a shared rule. A suitable test compares orderings that produce different stocks, permitted actions, or domain events.

Service responsibilities alone do not establish this order. A resource pool can receive cargo, pay construction costs, and supply inputs for production at the same game time. The same colony remains responsible for its stock rules. Processing all planets before all fleets would implicitly let service order decide whether newly unloaded ice is available for construction and production at that time. A local sequence within a construction order or water plant needs its own phase only if another mechanic must see a relevant state in between. Independent actions at the same time need no global ordering solely because they are simultaneous.

### Unloading Completion and Crediting Cargo

Unloading starts on arrival. Approach, docking, and unloading share one time window. The [initial rule](../game-design/economy.md#s13--unloading-with-limited-storage-capacity) uses 15 minutes. Five minutes was a value discussed earlier. The sequence applies regardless of duration.

**Decided gameplay rule (#36), not implemented (#27).** Game flow coordination processes due unloading completion in earned-work settlement, after player actions and before resident supply, upkeep and new recipe starts. If unloading is still in progress, it checks the recipient, authorization to unload, and free storage capacity. On successful completion, cargo leaves the ship. The accepted quantity is available immediately to subsequent phases in the destination pool, and any overflow is lost. Player actions at the same instant cannot spend the incoming cargo but may free storage before settlement. The **Unloading Completed** event records the outcome. Crediting requires no additional input.

A valid cancellation effective at or before completion stops unloading. At equal effective times, the player action precedes settlement. All cargo stays with the fleet and the scheduled completion does not credit any cargo. A later action cannot undo an already settled transfer; retroactive late commands are not authorized by this rule. With unchanged capacity and no intervening withdrawals, the total credited amount and overflow are independent of same-phase credit ordering, but individual audit attribution must be deterministic. The decided internal order is extraction, recipe output, delivery completion, then construction completion (#27, #75). Stable domain identifiers resolve within-group ties where needed. Combat, ship destruction, and possible cargo losses during unloading remain open. Once completion has been processed successfully, a subsequent action against the transport cannot prevent the transfer. This includes an attack in a later phase at the same game time.

If ice is credited at minute 36 and at least 1 ice and 2 energy are eligible after supply and upkeep, the water plant starts the seventh unit as soon as the sixth finishes. No ingredient shortage occurs for the water recipe. The [unloading completion Gherkin scenarios](../game-design/scenarios/delivery-completion.feature) test the actions taking effect together. Ordering within a group remains part of the [open question on command ordering](command-ordering.md).

## Events from the Economy

The result can report a transition handled within the economy. For example, in the waterworks scenario the recipe stops starting new units when there is no ice left for the next unit. The audit event records the effective game time.

### Recipe output and storage overflow

`RECIPE_COMPLETED` records the recipe ID, effective time and quantities accepted into stock. The configured output for that operation is needed to calculate rejected output, as the event and the ledger credit both carry only accepted quantities. Explicit per-resource produced, accepted and lost quantities for incoming credits are tracked in [#76](https://github.com/bwoester/cold-frontier/issues/76).

### Recipe shortage episodes

During recipe activation, an unfunded recipe with positive effective capacity
enters a shortage episode when the eligible stock cannot cover atomic prepayment.
This can happen at initialization, when capacity becomes available, or when
trying to start the next unit. Eligibility reflects earlier phases and the
existing recipe start order. The event records the recipe, effective game time,
and required and eligible quantities for every ingredient. Compare those
quantities to identify the deficits at entry.

Stock reaching zero and funded work pausing for lack of capacity are separate
outcomes. An open shortage episode persists through changes in ingredient
availability and temporary loss of capacity. It remains open in saved state
until a successful start, after which a later blocked start can emit a new event.
Older snapshots without episode state can emit at their next eligible blocked
evaluation. The event records the original conditions for audit purposes.
Current ingredient availability and capacity can change independently.

The [restart examples](../game-design/scenarios/water-production-restart.feature)
cover both automatic restart and the lifecycle of a shortage episode.

If a transition can affect another mechanic at an earlier time, game flow coordination must account for it at that point before finalizing dependent states at later times. This also applies to feedback into the economy. A log evaluated only at the end is insufficient for this purpose.

**Example for discussion.** An economic bottleneck takes effect at minute 36 and, under the assumed game rule, slows down construction in progress. Construction advances at its previous rate up to that point. From minute 36 onward, the bottleneck affects the remaining work. A completion previously expected at minute 45 can move, which can in turn change when the new building starts producing. The existing water plant acceptance case has no construction of this kind.

**Proposal for a later extension.** A run can stop at a transition relevant to coordination and return the state at the game time reached. Game flow coordination processes the consequence at that time and resumes the run. The meaning of the reached game time and the events must remain unambiguous. The first concrete case involving feedback will help determine whether an early return or another coordination mechanism fits.

Ordering simultaneous effects, handling chains of consequences at the same game time, and deciding which transitions require coordination all remain open. Stage 1 requires neither a general event interface nor a decision on the technical time model.

## Mathematics of Ice Extraction

[Continuous ice extraction](../game-design/continuous-ice-extraction.md) shows how to calculate a proportional extraction model directly within a valid interval and why direct and segmented advancement are mathematically equivalent. It starts with the deposit and extracted quantity. Stocks, available whole units, bottlenecks, and feedback into other mechanics still need to be evaluated together under this contract. Advancement to the next external event must still account for any intervening internal transitions.

## Fleet Detection and Arrival

Fleet visibility is a server-side game-flow decision. A future detection
mechanic can predict when an approaching fleet enters scanner range from
its arrival time and the colony's operating scanner capacity. A scanner
capacity change requires reevaluating that prediction. Any scheduled
detection should recheck current eligibility before publishing a result.
When detection coincides with a change in scanner availability, the
visibility mechanic needs a defined order relative to supply and activation.

Detection can be a boundary even when stock and production rates stay the
same. The server publishes an incoming-fleet update or notification only
after detection. Client responses and event streams must omit hidden fleet
data until then. An actual arrival or resolved attack is a separate boundary
that can change colony stock. The ordering of an attack against other
same-time changes belongs to the conflict rules.
