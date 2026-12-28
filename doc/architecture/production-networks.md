# Which recipes can share supply?

[Economy mathematics](economy-mathematics.md) · [Operating decisions and event times](economy-boundaries.md)

A steelworks and a waterworks can share scarce energy today. Using the waterworks to supply another variable recipe is a different problem. This page separates the guarantee for **one allocation** from the guarantee for **advancing time**.

| Question                                      | Family A                               | Family B                                                                           |
| --------------------------------------------- | -------------------------------------- | ---------------------------------------------------------------------------------- |
| Where do constrained input budgets come from? | Known before solving ordinary work     | Earlier complete groups can supply later groups                                    |
| What can compete?                             | Any finite set of funded pools         | All ordinary users of a shared budget must be solved together in this construction |
| What is proved?                               | One deterministic, feasible allocation | A finite sequence of such allocations under the conditions below                   |
| Current core                                  | Implemented with extra guards          | Proposal, continuous recipe overlap rejected                                       |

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

### The IceWars boundary

The [small chemical factory](../sources/icewars/buildings/kleine-chemiefabrik.md) lists 5 energy for 20 chemicals/h. The [nuclear plant](../sources/icewars/buildings/kraftwerk-atom.md) lists 400 energy/h against 20 chemicals, 5 water and a satisfaction cost. These figures do not settle which terms scale with work in Cold Frontier.

If chemical production consumes energy and the reactor turns continuous chemicals into that same energy, the two stages form a cycle. Producing cooling water with that energy adds another path back. Even independent solar supply does not delete these edges. A steady balance cannot by itself authorize a cold start. If chemicals instead come from independent constant supply and cooling is independently available, a fuel-driven generator supplying industry can fit B. An unbuffered declining chemical yield still violates the constant-rate premise. Fixed plant upkeep needs a separate operating assessment.

## Where the proof ends

Within an unchanged regime each group returns constant rates. Integrate once until the first relevant stock, funding, protection or external change. A downstream store may empty earlier than any upstream store. Compare all candidate boundaries, settle ties together and reassess. Recomputing a zero balance without a change of state is not a new event.

A declining source may be integrable in isolation yet continuously change downstream utilization. Even if every instantaneous allocation is rational at grid times, that alone does not give the accumulated work or a fast next-event search. Neither this proof nor acyclicity bounds the number of regimes. Before relaxing the guard, test the [operating and time assumptions](economy-boundaries.md), joined producers, shared consumers, zero capacity, changing buffers, ties, restore and the rejected shared-energy example.
