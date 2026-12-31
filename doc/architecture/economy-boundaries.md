# When must the economy be reassessed?

[Economy mathematics](economy-mathematics.md) · [Production networks](production-networks.md)

A rate calculation answers how fast a given set of buildings can work now. A colony advance also needs a legal operating set, the first boundary at which its assumptions change and an exact rule for simultaneous events.

## Operating decisions

### Fixed service and variable work

**Rule.** A fixed claim buys the whole service or the service is disabled. A funded recipe can slow down to zero and retain its bill and progress. Fixed upkeep takes priority over ordinary draws of the **same resource** after drinking protection. That priority does not automatically reserve the ingredients of a supplier. Evaluate actual supported outputs before accepting an operating proposal. Trials spend nothing. Commit only the validated outcome.

**Energy.** A lab needs 100 energy/h. With 120/h independently supplied, no reserve and an ordinary steel request of 80/h, the lab operates and steel runs at ¼. At 90/h and no reserve, the lab cannot run at 90%. If it is the only fixed load and removing it loses no supply, steel can run at full rate. This differs from a paid steel operation simply waiting for power.

**Discrete upkeep.** Prepay a whole unit for a positive pooled discrete demand when paid coverage runs out. At a combined 2 ice/h, one prepaid ice covers half an hour at that rate. After 15 minutes, ½ of paid coverage remains. If demand then falls to 1/h it lasts another 30 minutes. Paid coverage is distinct from spendable stock and survives loss of all current contributors. Check [mixed upkeep](../game-design/scenarios/mixed-upkeep.feature).

**Design limit.** A known fixed cost can be deducted for a fixed operating proposal. Reopening the operating choice can remove supply or storage. A general prohibition on producer upkeep does not follow from the allocation proof. [#185](https://github.com/bwoester/cold-frontier/issues/185) owns building combinations.

### Drinking water

**Single-producer rule.** With an empty usable store, residents have first claim on actual water. For one feasible funded producer, compare ordinary service with current need. If insufficient, compute the minimum work required after independent inflow, bounded by supportable inputs and capacity. Count it against original capacity, charge inputs once and distribute remaining supply. With a positive water buffer, a net deficit can be bridged until exhaustion.

**Example.** 100 residents need 2 water/h. A waterworks at 2 energy per water and capacity 2 water/h competes with a 2 energy/h steel request. With 4 energy/h, empty usable water and energy stores and ample ice, ordinary sharing gives each ⅔ utilization. The waterworks makes 4/3 water/h. Protection redirects all four energy to water. If the steel demand is instead **fixed** upkeep of 2/h, [#129](https://github.com/bwoester/cold-frontier/issues/129) reproduces the current gap. The mill can stay on while residents receive only one water/h. Protecting upstream inputs against fixed claims and choosing among multiple water paths ([#47](https://github.com/bwoester/cold-frontier/issues/47)) require separate decisions. The calculation does not prove colony survival.

### Shutdown and recovery

**Contract.** A shortage must produce one reproducible, supported operating set or a defined failure. Hypothetical shutdowns and retries cannot change stock, start a deadline or grant another draw. Retain the incumbent set and validate ordered additions against the same available supply. A final balance alone can hide an unsupported intermediate admission.

- **Actual shortage.** Assess without due retries first. [#123](https://github.com/bwoester/cold-frontier/issues/123#issuecomment-8123609239) draws uniformly without replacement among remaining eligible buildings owing fixed upkeep of the scarce resource. Weight groups by count. With 100 small labs and one large lab, the large one has a 1/101 first-draw chance. Recipe power alone does not qualify. Replay must reproduce the same draw. Reassess lost production, capacity, priority and changed shortages after each removal.
- **Bound.** With N operating buildings in the initial shortage proposal, each removal strictly reduces the remaining set. At most N removals and N further outer assessments follow an initial failure, before independent validation. No minimum shutdown set is promised. Removing a supplier can worsen support. Simultaneous shortages and a failure without an eligible removal still need defined outcomes. Never commit an infeasible result.
- **Automatic recovery.** [#96](https://github.com/bwoester/cold-frontier/issues/96#issuecomment-8124307260) protects otherwise supported incumbents. For automatic policies the default eight-hour delay after shutdown or failed retry spaces attempts and prevents rapid on/off oscillation. Due candidates share one admission budget. Their new contributions cannot qualify themselves or each other in that round. Check the selected order, then validate actual operation. A later real shortage may still interrupt service. [Manual restarts](https://github.com/bwoester/cold-frontier/issues/285) and the [orbital yard](https://github.com/bwoester/cold-frontier/issues/73) have separate scope.
- **Example.** A running lab needs 10 energy/h. At 10/h with no reserve, an identical due lab waits without a new shutdown draw. At 20/h both can operate. With two due labs only one additional place is available. If an incumbent warehouse disappears, recalculate which stores can carry continuous flow before admitting anyone.

With p individual retries, one ordered assessment can require up to p positive prefixes. A later claim can free an input for another producer by throttling a competitor. A successful endpoint need not certify the intermediate prefixes. Report strategy trials, prefix checks, allocation calls and their costs separately. For a fixed sequence of trials the removal pass needs at most N further assessments, each with its own prefix work. A proposed memory target is one reusable assessment workspace plus the opening state, remaining counts and the selected order. Do not retain a full colony copy for every rejected trial. Any additional audit history needs its own size bound. A custom delay must guarantee progress. In continuous time, positive delays of ½, ¼, ⅛ hours and so on can accumulate within one hour. On an integer grid require a future deadline and terminating work at each instant.

## Numbers and time

### Why exact fractions?

[Quantity](https://github.com/bwoester/cold-frontier/blob/d55baff536f689a6369e75e67899fb999bccdcd4/economy-core/src/main/java/de/bwoester/coldfrontier/economycore/quantity/Quantity.java) represents a nonnegative amount as a reduced fraction of `BigInteger` values with a positive denominator. Rational addition, multiplication, comparison, division by a positive value and subtraction of a covered amount stay represented. Compare before subtracting and carry a deficit separately. One third of a unit cannot be stored exactly at any finite decimal scale. Three exact thirds can fund one whole unit without an epsilon or accumulated display rounding. Large numerators and denominators still cost time and memory ([#137](https://github.com/bwoester/cold-frontier/issues/137)).

| Boundary                            | Conversion                                                                                             | Guarantee to preserve                                                              |
| ----------------------------------- | ------------------------------------------------------------------------------------------------------ | ---------------------------------------------------------------------------------- |
| Public instant or duration to hours | Convert whole seconds and remaining nanoseconds separately, then add exact fractions                   | Avoid overflow from first packing the duration into a fixed-width nanosecond count |
| Rate to quantity                    | Multiply by elapsed game hours, with 3,600,000,000,000 ns/h                                            | Keep work and resource units distinct                                              |
| Unfinished discrete work to goods   | Release whole earnings and retain the fraction                                                         | No drift, no premature spending                                                    |
| Continuous stock to a player order  | Compare the requested whole count to exact eligible stock                                              | 10.75 water funds 10, never 11                                                     |
| State to display or snapshot        | Round only for display. Preserve exact fractions, deadlines, commitments and ordering state on restore | Reading a value cannot change the next action                                      |

A rational crossing can be mapped to the next grid point by integer ceiling division. For an irrational crossing, test an exact predicate at grid points if possible. Neither method converts an arbitrary irrational **quantity** into a rational one. For example, demanding an exact 5% density floor at unit starting density would require a reserve share `√(1/20)`. [ADR 0005](adr/0005-quadratic-deposit-density.md) instead configures a rational reserve threshold. Choosing 28/125 yields 5.0176%. This is a balancing choice.

A [two-pool counterexample](production-over-time.md#an-irrational-stock-at-a-whole-hour) gives an irrational reserve after exactly one hour of continuous reallocation. Compare it with the [day on the mixed colony](production-over-time.md#one-day-on-the-same-colony), where known extraction work and piecewise affine rates allow exact rational totals under explicit assumptions.

### Why a time grid?

**Ordering problem.** Public timestamps have nanosecond resolution. Internal rational sub-nanosecond events can have an order invisible in the public timestamp. At 7 iron/h the first whole unit crosses at `3,600,000,000,000 / 7` ns. A purchase at 514,285,714,286 ns currently sees that earlier credit.

**Decided target [#286](https://github.com/bwoester/cold-frontier/issues/286).** Group all crossings in `(n − 1 ns, n]` at n. The [phase order](../game-design/colony-phases.md) now puts the purchase before that iron credit. With zero opening iron it fails. Keep fractional progress so seven iron are still earned in one hour. Two construction completions mapped to one instant would violate the single-completion rule. Validate before debiting. Coarser grids create different ties and can change outcomes. The grid defines observable game time while allowing jumps between events.

For fixed upkeep check support through the **next full nanosecond** at n, after eligible current changes. Exact coverage is enough. An insufficient positive remainder stays available when the service shuts down. A delivery at n can help, one at n + 1 ns cannot pay for elapsed work. Rounding an exhaustion time upward and paying the full interval regardless of stock would overspend. Implementation, migration of tests and split/restore evidence remain open.

## Irrational crossings

**Question.** Can we detect a shortage without storing its real-valued time? Consider an illustrative continuous chemical deposit with `S = R₀ = d₀ = P = 1` and floor reserve 1/10. Start with ¼ chemical in a store of capacity one. A fixed process consumes ½ chemical/h. Assume unchanged supported work and no other boundaries over the first two hours. This is a mathematical probe. The current [deposit-backed upkeep guard](https://github.com/bwoester/cold-frontier/blob/d55baff536f689a6369e75e67899fb999bccdcd4/economy-core/src/main/java/de/bwoester/coldfrontier/economycore/simulation/SettlementRun.java#L145-L150) excludes this configuration.

1. Above the floor, reserve is `1/(1+t)` and cumulative production is `t/(1+t)`. The floor is nine hours away. The unconstrained stock is `L(t) = ¼ + t/(1+t) − t/2`.
2. Rate balance occurs at `t = √2 − 1`. The peak is below capacity one. Solving `L(t) = 0` gives the positive root `(3 + √17)/4` hours. Both instants are irrational.
3. Put `H = 3,600,000,000,000` and `t = k/H`. Multiplying by the positive denominator `4H²(1+t)` reduces the sign test to `H² + 3Hk − 2k² ≥ 0`. The left side is 13,277,148,133,950 at `k = 6,410,795,063,055` and −1,566,032,118,272 one nanosecond later.
4. The last covered endpoint is therefore k. Without an intervening change the service fails the **next** interval check at k. Reassess there, without ever storing the radical or committing a negative stock.

**Generalization.** At constant work under the quadratic law and constant withdrawal, cumulative unconstrained net change `G(k)` has nonincreasing grid increments until the floor and constant increments thereafter. Locate the maximum by comparing adjacent values. For opening stock `L₀` within positive capacity C and before the first lower failure, cumulative overflow through k is `max(0, L₀ + max_{0≤j≤k} G(j) − C)`. Subtract it from `L₀ + G(k)`. Each new high above capacity discards exactly the additional excess. On the decreasing side search for the first strictly negative projected endpoint. Each monotone search takes `O(log N)` exact comparisons over N grid intervals. In the example, reducing capacity to 0.3 would force loss before the decline and bring failure forward.

**Limit.** This proof uses grid settlement, exact evaluation, one change of sign in the increments and unchanged work. Check the grid maximum even if both endpoints fit. Variable feedback, additional events or an integral that remains irrational at rational endpoints require a new argument. Rounding a floating-point root cannot certify a tie.

## Safe advancement

A changing rate can still admit an exact jump. See the [fuelled generator example](production-loops.md#a-direct-jump-with-changing-yield) for a decreasing chemical yield and the last supported interval.

**Constant regime.** For stock `E > 0` and constant net deficit `D > 0`, exhaustion takes `E/D` hours. At one energy stored, 10/h inflow, 6/h upkeep and 8/h ordinary work, the deficit is 4/h. After 15 minutes the usable store is empty. Fixed upkeep continues and work can draw 4/h. Over the hour that is 6 energy for upkeep and 5 for work. Averaging the initial reserve across the requested hour would change earlier results.

**Stopping rule.** Compare all resources and pools. Stop at the earliest effective change to funding, supported work, priority, capacity, retry, player input or other observable result. Include the last supported interval for fixed claims. A full store need only force a stop if something depends on it or the lost amount cannot be reconstructed. Direct advancement is justified where exact work, losses and state compose and no earlier decision changes. Under a deterministic terminating boundary rule, identical next boundaries and state imply identical continuation by induction. A proof for every reachable state and policy is still open.

**Scale.** [The advancement study](https://github.com/bwoester/cold-frontier/blob/749348a1455c4c24846962cfc43c357017d58/doc/architecture/advancement.md) reports 600 intervals in both combined daily schedules at 25/h in its synthetic case. Output, new funding and discrete upkeep overlap. Skipping output events alone saves no boundary there. A finite time grid gives a bound far too large to iterate. Measure boundaries per advance, trials per boundary, work per trial, operand sizes and retained events separately ([#81](https://github.com/bwoester/cold-frontier/issues/81), [#137](https://github.com/bwoester/cold-frontier/issues/137), [#138](https://github.com/bwoester/cold-frontier/issues/138)). No colony-wide latency bound follows from a single allocation.
