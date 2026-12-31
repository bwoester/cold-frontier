# Can a colony supply its own power plants?

[Economy mathematics](economy-mathematics.md) · [Production networks](production-networks.md) · [Operating decisions](economy-boundaries.md)

**Family D, conditional analysis for [#165](https://github.com/bwoester/cold-frontier/issues/165).** A generator supplies power to its own fuel or cooling producers. Players should be able to sustain an established circulation, lose it and restore it from an outside source. A valid calculation must distinguish **can it run**, **may it start** and **how long can these rates hold**. Only the first is a static balance question. Neither the example recipes nor the proposed allocation policy are catalog decisions.

## What must hold for any number of buildings?

Fix one proposed operating set, currently funded work, usable storage, eligible continuous flows and resolved priorities. Pool only interchangeable capacity with the same effective terms, permissions and treatment under the policy. Keep counts and separate commitments, deadlines or eligibility where they affect the next decision. At a given density, let `x(i)` be the fraction of a pool's capacity, `a(r,i)` and `p(r,i)` its full hourly draw and output of resource r. For each flow constrained by an empty usable store require

`Σᵢ a(r,i) x(i) + F(r) ≤ B(r) + Σᵢ p(r,i) x(i)`.

Here F is the demand being checked and B is existing independent supply. A positive buffer can cover a deficit until its next boundary. A closed store cannot carry elapsed flow. Check gross movements through common stock once. Retain surplus only up to capacity. See [storage](economy-mathematics.md#storage).

- **Why this scales algebraically.** Each pool contributes a column and every shared constraint has one row. Identical columns add by distributivity. Multiplying capacities, supplies and claims by the same positive factor preserves feasible fractions for this instantaneous problem. Different fuel recipes must keep separate columns even if they both produce energy. Counting each plant's maximum against the entire fuel stock would spend the same fuel twice.
- **What carries over from C.** Cycles preserve linearity at fixed rational coefficients. On a nonempty bounded rational polytope of admissible rates, [joint leximin](production-networks.md#general-calculation) still determines unique rational shares in at most one stage per pool. This is a proposed fairness criterion. The acyclic backward pass has no such proof here. A choice between disconnected operating modes need not form one polytope.
- **What this does not authorize.** Test actual upkeep coverage under [#130](https://github.com/bwoester/cold-frontier/issues/130#issuecomment-7672017928). A requirement on the final balance must not silently give cooling upkeep preferential access to upstream power. Resolve drinking protection separately. A feasible dispatch does not oblige the policy to find it or imply that it can start.

## Running and starting

[Decided in #95](https://github.com/bwoester/cold-frontier/issues/95#issuecomment-7416963726). Two colonies can show empty energy, water and chemical stores and identical buildings. One may continue an established circulation while gross inputs, permissions and priority claims remain supported. The other, after collapse, needs usable support from outside that loop. A prior rate cannot justify a missing input. Restoring a disabled producer alone need not restart anything.

A candidate must preserve sufficient evidence of established operation through reads, subdivision and restore. Check whether a delivery or local solar supply actually covers the first inputs after priority claims. In the [startup study](../resource-model-study.md#causal-startup-and-release) all initial water can go to residents, leaving no cooling. Only settled rates accrue work. Never count the outputs of successive trial calculations as accumulated production. Automatic building admission has its own [incumbent and retry rules](economy-boundaries.md#shutdown-and-recovery).

Partial continuation, what invalidates prior support and which external inputs suffice for a restart remain open in [#131](https://github.com/bwoester/cold-frontier/issues/131). No solver may turn a static circulation into a cold start by default.

## Direct bound for a single generation recipe

Suppose one pooled generator at fraction x produces `P x` power and needs `qᵢ x` units of each input i. Each has one dedicated proportional supplier with capacity `pᵢ > 0` and full energy draw `eᵢ`. Assume positive requirements, no buffers or other input sources, no competing input use, and independently funded remaining ingredients. Other fixed power demand is F.

The least required supplier fraction is `qᵢ x / pᵢ`. Thus

- `x_max = min(1, minᵢ pᵢ/qᵢ)`.
- `net(x) = x (P − Σᵢ eᵢ qᵢ/pᵢ)` before F.

With positive net coefficient, the highest supportable external demand is `net(x_max)`. A nonpositive coefficient cannot carry a positive external load alone. A scan over k inputs needs `O(k)` arithmetic operations and `O(1)` extra scalar accumulators for the bound. Recording all supplier fractions takes `O(k)` entries. This establishes a capacity envelope, not a dispatch policy. Competing uses require their own balance.

### Chemical density and one lab

[IceWars chemical works](../sources/icewars/buildings/kleine-chemiefabrik.md) list 5 energy for 20 chemicals/h. The [nuclear plant](../sources/icewars/buildings/kraftwerk-atom.md) lists 400 energy/h for 20 chemicals and 5 water/h. Assume proportional work for this exercise, with [energy per extraction work](adr/0006-mining-energy.md), relative chemical density `0 ≤ d ≤ 1` and [two energy per water](https://github.com/bwoester/cold-frontier/issues/142). Ignore satisfaction here. These are illustrative combinations of historical figures and Cold Frontier rules.

Take empty usable stores, funded ice, 100 residents needing 2 water/h, a waterworks capable of 7/h and a lab requiring 100 energy/h. Let c and a be the chemical works and plant fractions in [0,1], and w the actual water rate in [0,7]. No other supply is available.

- Chemicals require `a ≤ dc`.
- Water requires `5a + 2 ≤ w`.
- Energy requires `5c + 2w + 100 ≤ 400a`.

Together they imply `104 ≤ 390a − 5c ≤ (390d − 5)c`. Thus `d ≥ 109/390`, about 27.95%, is necessary. It is also sufficient for this static check. Choose `c = 1`, `a = d` and `w = 5d + 2`. At full density the surplus is 281/h. At 25% even the best residual supply is 88.5/h before the lab. If it shuts down, running the pump at 7/h instead leaves 81/h. A buffer can then recharge and allow a later retry. An eight-hour delay spaces retries but cannot guarantee permanent stability.

## One colony with competing generators

**Question.** Does enough fuel for each plant in isolation imply enough fuel for the colony? Consider one established state at reference density with 1,000 residents, five active labs and all discrete operations funded. No utility reserves or solar supply. All stores are usable. The [combustion plant](../sources/icewars/buildings/kraftwerk-verbrennung.md) lists 60 chemicals for 200 energy/h. Counts, mine costs and capacities below are test inputs. All flows are per game hour at full work.

| Facilities         | Count        | Energy produced | Energy used | Other relevant flow            |
| ------------------ | ------------ | --------------- | ----------- | ------------------------------ |
| Chemical works     | 10           | 0               | 50          | Produce 200 chemicals          |
| Nuclear plants     | 8            | 3,200           | 0           | Use 160 chemicals and 40 water |
| Combustion plant   | 1            | 200             | 0           | Use 60 chemicals               |
| Waterworks         | 6            | 0               | 120         | Produce 60 water               |
| Iron and ice mines | 40 + 40      | 0               | 400 + 400   | Separate work pools            |
| Steelworks         | 60           | 0               | 1,200       | Paid iron                      |
| VV4A mills         | 25           | 0               | 500         | Paid steel                     |
| Labs               | 5            | 0               | 500         | Fixed claim                    |
| Residents          | 1,000 people | 0               | 0           | Drink 20 water                 |

The 195 buildings give eight variable pools and a fixed claim in this assessment. The labs still count as five shutdown candidates if their energy upkeep fails. Multiplying the whole example by ten gives 1,950 buildings and the same eight fractions at this instant. It may change the next discrete completion time. The generators would use 220 chemicals/h against 200. Giving nuclear plants first access permits full nuclear and ⅔ combustion output, or 3,333⅓ energy/h. The opposite order permits full combustion and ⅞ nuclear output, or 3,000/h. Full demand elsewhere is 3,170/h. Both dispatches respect the fuel limit but only the first can cover that entire demand. The second requires throttling. Neither fuel priority is decided.

**Proposed global leximin.** Let both generator fractions be at least t. Then `220t ≤ 200`. At `t = 10/11` chemical production is forced to full rate and both generator fractions are fixed at t. This floor is reachable. After the lab and chemical draws, the highest common fraction for the pump, two mining pools and two mills is

`u = (3400t − 550) / 2620 = 2795/2882`, about 96.98%.

Indeed `u ≥ t` and `60u ≥ 20 + 40t`, so drinking and cooling fit. All remaining variable loads draw energy and together exhaust it at u. Increasing any one would require reducing another. The result is a simultaneous allocation. The individual plant maxima are not additive.

**How far does it extend?** At relative density d, the same argument gives `t = 10d/11` and `u = (3400t − 550)/2620` while `t ≤ u ≤ 1` and water is sufficient. With no draw on stored water the water condition first binds at `d = 4697/4960`, about 94.70%, as density falls from one. Below it these fractions no longer certify supply from flows alone. Stored water can bridge the gap. This is a boundary of the proof, not a predicted shutdown. Other events can intervene first.

The 96.98% is an opening snapshot. [Follow the same colony through one day](production-over-time.md) to see when the water stock actually runs out, how the fuel split changes and how to recover elapsed work.

## A direct jump with changing yield

Return to one plant. Start with reference reserve 400, remaining reserve 200, reference density one, 20 work/h and a floor below this interval. Start with 19 stored energy, no chemical buffer, 7 water/h, one lab and no other loads. Full chemical work and direct conversion of its entire yield continue while supported. Assume uninterrupted ice funding and no earlier relevant boundary.

The [quadratic law](economy-mathematics.md#extraction-and-depletion) gives reserve `8000/(40+t)` and cumulative chemicals `200t/(40+t)` at t hours. Each chemical yields 20 energy. Assume energy capacity of at least 19. The balance decreases throughout.

`E(t) = 19 + 4000t/(40+t) − 119t`.

Holding density fixed predicts one hour. The actual zero solves `760 − 741t − 119t² = 0`. With `H = 3,600,000,000,000` nanoseconds/hour, the sign of `760H² − 741Hk − 119k²` is positive at `k = 3,227,595,177,369` and negative one nanosecond later. Reassess the unchanged rates at k under [#286](https://github.com/bwoester/cold-frontier/issues/286). This does not automatically shut down the lab. Test support for the next whole nanosecond with permissible throttling and simultaneous changes.

## Implementation and verification contract

- For n pools, m balance rows and k nonzero incidences, storing the sparse rates and checking one proposed vector should require `O(n + m + k)` entries and arithmetic operations. Keep separate state for stock, deposit progress, fixed claims, eligibility and due events. Count fraction sizes separately. This budget covers checking a vector only.
- Require deterministic selection, gross feasibility and a finite causal justification for any new circulation. Bound the policy's solves, temporary memory, shutdown trials and ordered retry checks separately. A cyclic component may encompass the entire colony. No general solve-time or memory budget for that case has been established.
- Compare pooled and expanded balances at identical capacities. Vary recipe diversity independently of counts. Test the same empty opening with established versus collapsed supply, lost storage, split and restored advances, discrete funding and retries. Verify the next legal action as well as closing stocks.
- Advance directly only while cumulative work, intermediate losses and the first changed assumption can be determined. Affine rates in one known density can use its integrated yield when extraction work is fixed. Other depleting deposits, changing allocations and discrete commitments still require a separate [safe advancement](economy-boundaries.md#safe-advancement) argument. No overall event or latency bound follows from the static calculation.
