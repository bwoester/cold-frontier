# Which economies can the core simulate?

Start with the change a player would notice. Find the relevant calculation, then check its assumptions before adding a building. The reference economy in [#141](https://github.com/bwoester/cold-frontier/issues/141) is the design target. Extra resources are useful only if the same argument still applies. The [game rules](../game-design/economy.md) and [boundary order](../game-design/colony-phases.md) define the outcomes to preserve.

| Economic question                                      | Read first                                                                        | Scope                              |
| ------------------------------------------------------ | --------------------------------------------------------------------------------- | ---------------------------------- |
| Can another mine make iron available sooner?           | [Extraction and depletion](#extraction-and-depletion)                             | Decided density law                |
| Can I spend this fraction of water or iron?            | [Goods and flows](#goods-and-flows)                                               | Settlement rule                    |
| What happens to paid iron when power fails?            | [Conversion](#conversion)                                                         | Pooled commitment                  |
| Who slows down when steel and water compete?           | [Independent budgets](production-networks.md#independent-budgets)                 | Initial ordinary policy            |
| Can several stages use each other's continuous output? | [One-way chains](production-networks.md#one-way-chains)                           | Proposed sufficient test           |
| Can a supplier compete with its customer for power?    | [Shared inputs across stages](production-networks.md#shared-inputs-across-stages) | Proposed joint allocation          |
| Can generators power their own suppliers?              | [Closed production loops](production-loops.md)                                    | Conditional support                |
| Do single-plant results scale to a whole colony?       | [Competing generators](production-loops.md#one-colony-with-competing-generators)  | Shared budgets and limits          |
| What is lost at a full store?                          | [Storage](#storage)                                                               | Decided rule                       |
| What shuts down, who restarts and who drinks?          | [Operating decisions](economy-boundaries.md#operating-decisions)                  | Priority and admission rules       |
| Why fractions and nanoseconds?                         | [Numbers and time](economy-boundaries.md#numbers-and-time)                        | Exactness and event order          |
| What did the colony produce while I was away?          | [Production over time](production-over-time.md)                                   | Affine rates and irrational stocks |
| Can we skip a day of production?                       | [Safe advancement](economy-boundaries.md#safe-advancement)                        | Conditional proof and limits       |

**How to read the guarantees.** The rules define the required outcomes. Each derivation shows one way to achieve them within stated limits. Implementation evidence refers to the [isolated core at d55baff](https://github.com/bwoester/cold-frontier/blob/d55baff536f689a6369e75e67899fb999bccdcd4/economy-core/README.md). Decided includes owner decisions awaiting implementation. Proposed means the argument is conditional and grants no catalog permission. Examples use game hours and illustrative values unless identified as historical. Families A through D below classify **dependencies in ordinary work**. Settlement choices in [the resource study](../resource-model-study.md) and energy pricing in [ADR 0006](adr/0006-mining-energy.md) have separate names.

## Goods and flows

**General rule.** Settlement describes when a quantity becomes usable. Depletion describes what work produces. These choices are independent. For a discrete good with pooled unfinished yield `p` in [0,1) and gross new yield `Y`, credit `floor(p + Y)` whole units and keep the remainder. For a continuous resource credit the supported yield as it accrues. Repeatedly taking the floor without keeping the remainder loses goods.

**Iron and chemicals.** Two interchangeable mines each contributing ½ iron per hour produce one spendable iron after an hour. At half time, the ½ is unfinished. The same ½ unit of continuous chemicals is usable by eligible continuous consumers. Player orders still specify whole units under [#108](https://github.com/bwoester/cold-frontier/issues/108). The half chemical alone cannot pay for a one-unit shipment.

[Current resource choices](../game-design/economy.md#resource-settlement-catalog) put iron, steel, VV4A and ice on the discrete side, water, energy and chemical elements on the continuous side. The category alone says nothing about a particular recipe being supported.

## Extraction and depletion

**Requirement.** More mines can raise current gross output and accelerate later loss of yield. Apply one law to all mineable deposits. Tune the decline primarily for ice and keep it small for iron and chemicals over a typical round. A weak effect still participates in the calculation. Finite exhaustion of every deposit is not implied.

**Decided and implemented.** [ADR 0005](adr/0005-quadratic-deposit-density.md) defines reference reserve `S > 0`, opening reserve `R₀`, reference density `d₀ > 0` and rational floor reserve `F` with `0 ≤ F ≤ R₀ ≤ S`. For positive reserve above the floor, let `H` be accumulated supported work before density. Each increment removes its yield.

- Density is `d(R) = d₀ (R/S)²`, so `dR/dH = −d₀ R²/S²`.
- Hence `d(1/R)/dH = d₀/S²`. Integrating gives `R(H) = 1 / (1/R₀ + d₀ H/S²)`.
- Gross yield above the floor is `R₀ − R(H)`. For a reachable positive target reserve `T`, required work is `(S²/d₀)(1/T − 1/R₀)`. Dividing by a positive constant work rate converts that work to hours. A changing rate requires a known work schedule.

**Why quadratic?** Reciprocal reserve advances by addition. Splitting work into two pieces gives exactly the same reserve as their sum. Proportional density instead gives exponential decay and a logarithm to invert. Even the reserve at a rational time could then exceed the expressive power of rational arithmetic. The quadratic choice preserves a declining yield, with a different late tail, and keeps both directions rational for these inputs.

**Ice.** Start with `S = R₀ = 100`, `d₀ = 1` and `F = 20`. After 100 work, 50 remain. Another 100 leaves 100/3. One jump of 200 gives the same answer. The floor is reached after 400 work. Another 25 work yields one ice at density 1/25 and leaves 20 underground. Gross yield is now 81, reserve debit 80. The actual starting-planet ice density is 30%. This unit-density exercise isolates the formula.

At a positive floor, split the work once and apply the constant floor density to the rest. An initially reached floor goes straight to that branch. Ice requires a positive floor. With zero floor and positive opening reserve the reserve approaches zero asymptotically. A finite stop needs an explicit rule. See [deposit scenarios](../game-design/scenarios/deposit-extraction.feature) and [Deposit](https://github.com/bwoester/cold-frontier/blob/d55baff536f689a6369e75e67899fb999bccdcd4/economy-core/src/main/java/de/bwoester/coldfrontier/economycore/production/Deposit.java).

**Power.** [ADR 0006](adr/0006-mining-energy.md) prices supported work. At 80 work/h and one energy per work, a density drop from ½ to ¼ changes gross extraction from 40 to 20/h while draw stays at 80/h. Pricing output instead would continuously change the budget for competitors. Powered extraction remains [implementation work](https://github.com/bwoester/cold-frontier/issues/142). A variable chemical yield used immediately as fuel still needs a separate analysis even under work pricing.

## Conversion

**General rule.** Pool capacity per colony and effective recipe. Keep at most one funded operation per pool, including one at zero progress. Commit all whole discrete ingredients together at start or none. For each increment of actual work, charge continuous inputs and release continuous products in their declared proportions. Release discrete products only on completion. Recheck funding then. One pool cannot spend its committed bill twice. Distinct pools competing for the last unit still need a deterministic funding order.

| Terms of a recipe                     | Example                                                       | What the calculation must remember                         |
| ------------------------------------- | ------------------------------------------------------------- | ---------------------------------------------------------- |
| Discrete ingredients and product      | Two steel for one VV4A, ignoring energy for this illustration | Paid bill and unfinished operation                         |
| Mixed ingredients, discrete product   | Two iron plus one energy per steel                            | Iron charged at start, energy as work progresses           |
| Mixed ingredients, continuous product | One ice plus two energy per water                             | Ice charged once, water released during work               |
| Continuous inputs and output          | Chemicals and water for energy                                | Rates for actual work and the source of every input budget |

**Halfway through a steel operation**, two iron are committed, ½ energy is used and no steel can be spent. At zero available power, work can wait. After power returns the remaining ½ energy finishes the steel without a second iron bill. Halfway through the water example, one ice is committed, one energy consumed and ½ water produced. Finishing it credits only the other half. See [settlement scenarios](../game-design/scenarios/resource-settlement.feature) and [RecipeWork](https://github.com/bwoester/cold-frontier/blob/d55baff536f689a6369e75e67899fb999bccdcd4/economy-core/src/main/java/de/bwoester/coldfrontier/economycore/production/RecipeWork.java).

The steel chain can continue through settled steel into VV4A without solving both work rates together for steel. The continuous fuel example requires the [network check](production-networks.md). The [IceWars tables](../sources/icewars/mechanics/conversion.md) give evidence for recipes and user controls. Conflicting water bills and unknown debit timing limit the historical claim. The two-energy water fixture follows [the Cold Frontier specification](https://github.com/bwoester/cold-frontier/issues/142).

## Storage

**General rule.** For each resource, reconcile opening stock plus actual credits against closing stock, withdrawals and discarded surplus. Account separately for ingredients already charged to work, unfinished output and deposit debits. At a positive capacity, supported inflow and withdrawal can coincide even at zero balance. Over a constant-rate interval with no earlier boundary, net the two rates before applying the upper limit. At zero capacity no elapsed flow can pass through. At the boundary, eligible instantaneous credits and payments precede final excess removal.

**Water.** Start full at five, produce nine and consume four over one hour. End with five, four consumed and five lost. At zero capacity a delivery of ice can still fund a new operation at the same instant, but continuous energy cannot pass through a zero-capacity store. See [storage scenarios](../game-design/scenarios/storage-settlement.feature).

**Decided trade-off.** A full store leaves supported production running [under #194](https://github.com/bwoester/cold-frontier/issues/194). The player bears the loss, including mining work and depletion above the floor. No free-space constraint feeds back into the allocation. If net flow changes sign before the endpoint, intermediate overflow can still change the result. See the [irrational crossing example](economy-boundaries.md#irrational-crossings).

## Admission checklist

1. **Definition.** Identify extraction, conversion, fixed service and their units explicitly. Check settlement, integral discrete bills, capacities, floor and costs. Whether producers also pay fixed upkeep remains open in [#185](https://github.com/bwoester/cold-frontier/issues/185).
2. **Combination.** Check all declared routes, including idle ones, against the [network conditions](production-networks.md). Losing power, storage or staff can invalidate an operating set even when each recipe is valid.
3. **State and input.** At opening, restore and effective changes, verify paid work, eligible stock, storage, operating counts, deadlines and simultaneous inputs. Recheck after lost contributions. Reject unsupported changes before committing side effects.
4. **Evidence.** Compare one advance, a split at a boundary, a read, a restore and the next legal command. Include tied shortages, overflow, interrupted work and retry collisions. Require a separate bound for repeated events and arithmetic size.

These are review obligations for [#165](https://github.com/bwoester/cold-frontier/issues/165). Some checks are still proposals. See the [core guidelines](economy-core.md), [draft core map](https://github.com/bwoester/cold-frontier/blob/bfb3cd371948fdee10945b0e794348c97434c6a0/doc/architecture/economy-core-map.md) and [decision strategies](simulation-decision-strategies.md) for ownership and open questions.
