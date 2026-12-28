# Which recipes can share supply?

[Economy mathematics](economy-mathematics.md) · [Operating decisions and event times](economy-boundaries.md)

A steelworks and a waterworks can share scarce energy today. Using the waterworks to supply another variable recipe is a different problem. This page separates the guarantee for **one allocation** from the guarantee for **advancing time**.

| Question                                      | Family A                               | Family B                                                                           | Family C                                     |
| --------------------------------------------- | -------------------------------------- | ---------------------------------------------------------------------------------- | -------------------------------------------- |
| Where do constrained input budgets come from? | Known before solving ordinary work     | Earlier complete groups can supply later groups                                    | Joint balances across stages                 |
| What can compete?                             | Any finite set of funded pools         | All ordinary users of a shared budget must be solved together in this construction | Dependent stages can compete for inputs      |
| What is proved?                               | One deterministic, feasible allocation | A finite sequence of such allocations under the conditions below                   | Unique global leximin under fixed conditions |
| Current core                                  | Implemented with extra guards          | Proposal, continuous recipe overlap rejected                                       | Proposal, overlap rejected                   |

## Independent budgets

**Family A.** Fix the operating proposal, usable stores, funded operations, capacity and any protected draws for this allocation. For `n` eligible pools and `m` constrained continuous resources let `a(r,i) ≥ 0` be full hourly demand of pool i for resource r. Let `B(r) ≥ 0` be the remaining hourly budget determined independently of the unknown utilizations. All inputs are finite rationals. A positive stock normally limits how long rates hold. An empty usable store limits the current rate. Zero capacity blocks use.

Ordinary work can slow continuously to zero. At fraction `x(i)`, each continuous draw is `a(r,i) x(i)`. Require

- `0 ≤ x(i) ≤ 1` for every pool.
- `Σᵢ a(r,i) x(i) ≤ B(r)` for every constrained resource.

Zero ordinary work is feasible. Decreasing any subset of shares preserves feasibility because every coefficient is nonnegative. This does not establish that the proposed fixed claims can all be paid. A pool required to run either at zero or at least 30% would lose the property that every smaller share is allowed.

**Why share relative utilization?** Equal percentage points slow both small and large industries in proportion to their available capacity. Equal absolute energy grants could fully serve a small plant while barely moving a large one. The inequalities allow many answers. [The #130 policy](https://github.com/bwoester/cold-frontier/issues/130#issuecomment-7672017928) selects one, without optimizing total production value.

### Progressive filling

1. Start with all eligible pools active and keep the original full requests. Deduct only the actual draws of frozen pools from each budget.
2. For each resource with positive active demand divide its remaining budget by that demand. The next level is the minimum of these ratios and one. Use the **absolute** level, not an increment.
3. At one, finish all remaining pools. Otherwise freeze every active user of every tied limiting resource at this level. Remove its full request from active demand and deduct its actual draw once. Repeat.

**Proof.** Each computed level satisfies every remaining inequality. After freezing some pools at that level, moving their contributions to the paid side leaves the same level feasible for all survivors. Levels cannot decrease. Every nonfinal pass permanently removes at least one pool and all users of at least one previously active resource. Simultaneous freezing and exact comparisons determine the same sets regardless of iteration order. A pool with no constrained inputs can reach one. A blocked pool need not trap its other inputs.

For `k` nonzero input pairs, the [current scan](https://github.com/bwoester/cold-frontier/blob/d55baff536f689a6369e75e67899fb999bccdcd4/economy-core/src/main/java/de/bwoester/coldfrontier/economycore/simulation/RecipeAllocation.java) needs at most `min(n, m + 1)` passes, `O((n + m + k) min(n, m + 1))` arithmetic and ordinary map operations, and `O(n + m + k)` entries. This counts operations, not bit complexity or elapsed time. [RecipeRates](https://github.com/bwoester/cold-frontier/blob/d55baff536f689a6369e75e67899fb999bccdcd4/economy-core/src/main/java/de/bwoester/coldfrontier/economycore/simulation/RecipeRates.java) checks shares and budgets. A replacement strategy needs deterministic, feasible, bounded work and its own cost argument. Reproducing the initial fairness rule additionally requires matching its utilization vector.

**Steel and water.** After fixed claims, 6 energy/h remain. A steel pool requests 8 and a waterworks requests 4. With enough paid ingredients and no drinking shortfall both reach ½. If a separate input limits steel to ¼, steel uses 2 energy/h and the waterworks can use all 4. If both limits bind at ½, freeze both users of energy together. Compare [shared input scenarios](../game-design/scenarios/shared-input-allocation.feature).

### Player ceilings

**Proposal [#287](https://github.com/bwoester/cold-frontier/issues/287).** Set a rational maximum `c(i)` between zero and one on original utilization. For a common active level `u`, demand becomes `Dᵣ(u) = Σᵢ a(r,i) min(u,c(i))`. At 100 energy/h for two 100/h requests, a 60% ceiling on steel leaves the existing 50/50 split alone. Scaling its request to 60 instead would allocate 37½ and 62½. At a 20% hard ceiling, actual draws become 20 and 80. The player saves iron without necessarily saving energy overall.

**Bound.** Sort the pools by ceiling once and append their input pairs to per-resource lists in that order. Each demand curve is continuous, nondecreasing and linear between consecutive ceilings. Sweep its active pairs once per pass, removing a capped slope and adding the corresponding constant term. If capped demand fits, allow level one. Otherwise find the largest feasible level by rational division on the crossing segment. Take the smallest of the resource levels. Freeze reached caps and the remaining users of each limiting resource, accounting for each pool once. A level below one still retires at least one constrained resource. The pass bound survives with `O(n log n)` initial sorting and linear scans per pass. A separate pass per ceiling would have a different bound. No player ceiling is implemented by this analysis.

## One-way chains

**Family B, proposed sufficient conditions.** An intermediate continuous product may supply ordinary work through shared storage in the same interval. Assume fixed rational rates per unit of work, constant independent supply, proportional continuous outputs, known funded pools, and no throttling from a full output store. Determine mandatory claims before distributing the respective residual budget. Reject an unsupported proposal or handle it outside this calculation. No downstream priority, storage change, staffing decision or restart may revise an earlier allocation during this pass. Use fixed priorities only where their required inputs have already been resolved. Jointly choosing protected paths lies outside the proof.

### A check on the whole catalog

1. Group all ordinary consumers of each potentially shared continuous input. Merge overlapping groups transitively. Every recipe belongs to one group, including a singleton if it shares nothing. This conservative check includes idle routes and stores that could empty later.
2. For each continuous product used as an ordinary input, draw an edge from **each** producing group to the group consuming it. Omit discrete handoffs already separated by settlement. Keep self-edges. Check independent supplies and non-recipe effects separately.
3. Accept this construction only if the resulting group graph is acyclic. Process groups in topological order. At a usable empty store sum independent inflow and all supported upstream outputs, account once for prior claims, and allocate the residual jointly. A positive balance can cover a deficit up to the next boundary. A closed store cannot convey a flow.

**Why it works.** A source group has known budgets and is in A. Suppose all predecessors have been solved. Every producer contributing to a required continuous budget has a known output. Every competing ordinary consumer is inside this group. No later group may change those earlier rates. This supplies precisely the inputs needed by A, completing induction over any finite depth. Independent groups can be visited in either order. The result is unique for this policy, conserves each shared budget and stays rational. It need not maximize output or implement global equal utilization across stages.

**Cost for one decision.** For g nonempty groups there are g local solves in the ordinary pass. For local sizes `nⱼ, mⱼ, kⱼ` the arithmetic bound is the sum of the A bounds, plus construction, traversal and output aggregation. Each continuous resource has one consumer group. Connect each producer to that group once per product instead of enumerating all producer-consumer pairs. An incidence graph of input resources and consumers gives the groups by connected components. Group construction and topological traversal are linear in vertices and declared incidences with indexed adjacency lists. For a total of n pools, m constrained resources and k input incidences, each local pass count is at most `min(n, m + 1)`. Because consumers of a resource belong to one group, local input sizes sum to at most `n + m + k`. Thus ordinary allocation retains the A upper bound plus linear graph and output work, though a long chain may serialize many group decisions. Count all operating trials separately.

### A supported chain under the proposal

**Illustration.** Use a fixed independent 3 energy/h, enough ice, positive storage capacities and zero water in stock. A waterworks at full rate converts 2 energy/h and committed ice into 1 water/h. A hypothetical cooling process draws 2 water/h at full rate and has no energy input. No other claims apply. The waterworks runs at 100%, the second stage at 50%. The remaining 1 energy/h is available to other uses. The water balance stays zero. There is no direct building-to-building transfer.

Two cooling processes at 2 water/h each would instead receive ¼ utilization each. Another independent water producer could feed the same group. Branches, joins, many inputs and arbitrary depth are allowed when the group test passes. With zero water capacity downstream work stops. With two stored water, no supply and one 2/h consumer, storage alone can support one hour. Reassess earlier if another boundary intervenes.

**Current code.** [SettlementRun](https://github.com/bwoester/cold-frontier/blob/d55baff536f689a6369e75e67899fb999bccdcd4/economy-core/src/main/java/de/bwoester/coldfrontier/economycore/simulation/SettlementRun.java#L107-L123) rejects overlap between declared continuous products and ordinary continuous inputs, even with stored water. It also rejects continuous recipe inputs backed by configured deposits. [#131](https://github.com/bwoester/cold-frontier/issues/131) isolates the one-way case, stored stock and a feedback case. Its one-energy pump is a test fixture. Current support for water as a fixed claim or resident service does not enable arbitrary recipe chains.

### Why checking only the production arrows fails

Keep an empty usable water store, no other water supply and two energy/h. Let a waterworks at fraction `x` draw `2x` energy and make `x` water per hour. A hypothetical cooled steelworks at fraction `y` needs `2y` energy and `y` water per hour plus already committed iron.

- Energy requires `x + y ≤ 1`. Water requires `y ≤ x`.
- `(1,0)` and `(½,½)` both fit. Allocating upstream energy first gives the former. Equal feasible shares give the latter. The choice changes whether steel is produced.
- Reducing only the pump from `(½,½)` to `(¼,½)` violates water balance. The downward-closure argument of A has failed.

The production graph points from waterworks to steelworks only. Sharing energy merges the two consumers and turns the water dependency into a self-edge. This is a counterexample to the simple decomposition, **not an impossibility result**. A separate priority policy or simultaneous solver needs its own gameplay and cost argument. A working stock can mask the conflict until it empties.

## Shared inputs across stages

**Family C, proposal for [#165](https://github.com/bwoester/cold-frontier/issues/165).** Keep the directed graph of continuous production and consumption acyclic. Allow dependent stages to compete for the same input even when the group test in B fails. The current [overlap guard](https://github.com/bwoester/cold-frontier/issues/131) still rejects these paths.

An independent budget is a residual rate known **before this allocation**. Solar generation can qualify. A delivery supplies stock at a boundary. A positive chemical buffer can defer a fuel constraint until depletion, but its draw and refill still need accounting. If a fuel plant must run now to power its own fuel extraction, that is feedback. Treating its nameplate output as an independent supply would assume the answer.

### A higher upstream rate can be essential

Double the cooled steelworks' water demand from the preceding example. Normalize power by the 2 energy/h available. The pump and steelworks each need the whole power supply at full rate. The pump makes one water/h and steel needs two. Stocks are empty but usable, ice and iron are funded and there are no other claims. At utilizations x and y we need `x + y ≤ 1` and `2y ≤ x`.

Equal positive rates are impossible. Yet both can attain at least t if `3t ≤ 1`. The best common floor is ⅓, with pump ⅔ and steel ⅓. Requiring at least t instead of exactly t lets the supplier do its job.

Add a funded VV4A mill at utilization z needing the same full power. Steel for its current operation is already committed. Energy now requires `x + y + z ≤ 1`.

| Feasible allocation                                       | Pump | Steel | VV4A | Lowest utilization |
| --------------------------------------------------------- | ---- | ----- | ---- | ------------------ |
| Equal shares for pump and mill after the water constraint | 2/5  | 1/5   | 2/5  | 1/5                |
| Maximize the common floor across all three pools          | 1/2  | 1/4   | 1/4  | 1/4                |

The second row follows from `x ≥ 2t` and `y,z ≥ t`. The mill gives up power so the pump can raise steel throughput. Whether players prefer this redistribution is open. Even where B works, joint fairness can change its outcome. Remove the steelworks' direct power draw. B shares energy equally between pump and mill and supports steel at ¼. A joint floor of ⅓ instead needs pump ⅔ and mill ⅓.

### General calculation

Fix a proposed operating set, currently funded pools, capacity permissions and already resolved priorities. Within one regime all continuous coefficients and independent rates are rational constants. Full stores discard excess. No minimum on/off loads are being selected. For each constrained input r, use full consumption a, full production p, independent residual B and the original utilization fractions x with optional ceilings c from [#287](https://github.com/bwoester/cold-frontier/issues/287).

- `0 ≤ x(i) ≤ c(i) ≤ 1`
- `Σᵢ (a(r,i) − p(r,i)) x(i) ≤ B(r)`

Use only actual eligible concurrent flows through usable stores. A buffer with a deficit limits the span. Zero capacity blocks elapsed use. Discrete outputs cannot finance an earlier operation. Apply [#130](https://github.com/bwoester/cold-frontier/issues/130#issuecomment-7672017928) independently of the fairness objective. A fixed cooling claim cannot force a pump to receive upstream energy. Check actual support for that claim after ordinary allocation, as in the [cooling scenario](../game-design/scenarios/shared-input-allocation.feature). Protecting drinking water is separate.

**Leximin** maximizes the sorted utilizations from smallest to largest. A already achieves this for its ordinary pools. Negative net coefficients in C remove the guarantee that reducing a single pool remains feasible.

1. Maximize t subject to the balances, previous fixed values and `x(i) ≥ t` for all remaining pools.
2. On the optimal face, fix exactly the pools forced to equal t in every optimum. A simple reference maximizes each remaining coordinate separately while preserving the floor. Ties in one solution alone are insufficient.
3. Repeat with the rest. The previous optimum remains feasible.

The feasible region is a bounded rational polytope, nonempty when zero work is allowed and all residual budgets are nonnegative. If each remaining pool could exceed the best floor in some optimum, averaging those optima would raise them all. Thus each stage fixes at least one pool. At most n stages determine a unique vector. Rational linear programming suffices, including for several competing suppliers. Exact decisions need rational solutions or certificates, especially for equality tests. The stage count does not bound the cost of a linear program. See [Nace and Pióro, sections 1.4–1.5](https://www.hds.utc.fr/~dnace/recherche/Publication/tutorial-MMF.pdf) for binding tests and alternatives.

### A direct test with one supplier per intermediate

**Sufficient conditions for the proposed shortcut.** Each constrained intermediate has at most one variable supplier pool, plus any independent inflow. Several identical buildings can contribute to one effective pool. Keep different recipes separate. For the cost bound below, each pool supplies at most one constrained continuous intermediate. Other terminal products do not affect the test.

For a proposed floor t visit consumers before suppliers. The least necessary utilization of supplier i for resource r with positive full output P is

`x(i) = max(t, (Σⱼ a(r,j) x(j) − B(r)) / P)`.

Use t for an unfixed terminal pool. A fixed pool must keep its fixed rate and cover any required production. Reject a violated ceiling, fixed value or independent budget. Each downstream requirement is necessary and there is no alternative variable supplier to cover it. By induction the result is componentwise minimal. It passes exactly when the floor is feasible. A second noninterchangeable supplier invalidates this argument because the missing output could be split.

**Example.** In the three-pool example add 1/5 water/h from a natural spring. Required pump utilization becomes `max(t, 2t − 1/5)`. Total normalized energy demand is `3t` up to 1/5 and `4t − 1/5` thereafter. With one normalized power unit, the maximum floor is 3/10, the pump runs at 2/5 and both mills at 3/10.

**How to reach and freeze a level.** For one stage the least required rates are continuous, nondecreasing, convex piecewise-linear functions of t until infeasibility. Evaluate exact slopes to the right of a tie. Visit the next change of branch or binding limit by rational intersections. A flat segment at a limit can still permit increasing t. At the maximum floor, mark capped and previously fixed pools as unable to increase. Propagate that mark from tight independent budgets and tight intermediate balances with an immovable supplier to their consumers. Freeze newly marked pools **at the floor**. In the least solution nobody can compensate by decreasing. Conversely an unmarked increase can be supported by raising the required upstream suppliers along tight paths by a sufficiently small amount. A finite acyclic graph and positive slack on all other limits permit this step.

**Proposed operation bounds for review.** Let n count pools, m resource rows and k input and output incidences. Testing one floor costs `O(n + m + k)`. Per stage each variable supplier takes the maximum of a line and a convex requirement. The line can dominate on only one interval, adding at most two new switch points beyond inherited ones. There are at most m such suppliers. Rescanning at each change with a joint tie rule gives `O((n + m + k)(m + 1))` per stage and at most n stages including individual caps.

With uniform 100% caps there are at most `min(n, m + 1)` distinct levels. Otherwise, more than m levels below full would allow a nonzero perturbation constant within each such level and zero at full, preserving all m resource balances by linear dependence. Choose its sign to increase the lowest changed level and a small enough magnitude to preserve order and bounds. That contradicts leximin. This sharper stage count requires fixing all forced ties together. Neither estimate includes fraction bit costs, changing eligibility, solver trials or event counts. Compare against an independent optimizer before admitting a new strategy. The bounds are derivations for this proposal, not measured core performance.

## The IceWars boundary

The [small chemical factory](../sources/icewars/buildings/kleine-chemiefabrik.md) lists 5 energy for 20 chemicals/h. The [nuclear plant](../sources/icewars/buildings/kraftwerk-atom.md) lists 400 energy/h against 20 chemicals, 5 water and a satisfaction cost. These figures do not settle which terms scale with work in Cold Frontier.

If chemical production consumes energy and the reactor turns continuous chemicals into that same energy, the two stages form a cycle. Producing cooling water with that energy adds another path back. Even independent solar supply does not delete these edges. A steady balance cannot by itself authorize a cold start. The [startup study](../resource-model-study.md#causal-startup-and-release) separates prior running evidence from external support after collapse. If chemicals instead come from independent constant supply and cooling is independently available, a fuel-driven generator supplying industry can fit B. An unbuffered declining chemical yield still violates the constant-rate premise. Fixed plant upkeep needs a separate operating assessment.

## Where the proof ends

With unchanged eligibility, rates, binding stores and policy, each allocation above gives constant rates. Integrate once until the first relevant stock, funding, protection or external change. A downstream store may empty earlier than any upstream store. Compare all candidate boundaries, settle ties together and reassess. Recomputing a zero balance without a change of state is not a new event.

A declining source may be integrable in isolation yet continuously change downstream utilization. Even if every instantaneous allocation is rational at grid times, that alone does not give the accumulated work or a fast next-event search. Neither this proof nor acyclicity bounds the number of regimes. Before relaxing the guard, test the [operating and time assumptions](economy-boundaries.md), joined producers, shared consumers, zero capacity, changing buffers, ties, restore and the rejected shared-energy example.
