# ADR 0006 — Mining energy follows supported work

Status: Accepted  
Date: 2026-12-16  
Scope: Energy as a continuous mining input, if configured. [Implementation and scenarios #142](https://github.com/bwoester/cold-frontier/issues/142) · [Study #141](https://github.com/bwoester/cold-frontier/issues/141)

## Context

[ADR 0005](0005-quadratic-deposit-density.md) separates supported capacity from gross yield. For a mine that uses energy, we compare two ways to charge for extraction. Let P be the supported work per hour, d the current density and e the energy cost per unit of output or work. Gross output per hour is P × d.

- **A — Energy per unit extracted.** Charge e × P × d per hour. At the same work rate, halving density halves both output and energy use.
- **B — Energy per unit of work.** Charge e × P per hour. At the same work rate, halving density halves output and leaves energy use unchanged.

[Compare both options at five densities](#alternatives-at-full-operation). With no energy ingredient, both charge zero. The legacy iron mine's fixed upkeep is a separate mechanism.

## Decision

Use [option B — energy per unit of work](#context) whenever a mine has an energy ingredient. Charge for partial work even before the next whole unit is credited. Over an interval charge e × H, where H is the accumulated supported work from ADR 0005 for this coefficient. Idle capacity costs zero production energy.

The choice of mines, energy sources and coefficients remains open. This record neither requires energy for mining nor decides which facilities may carry fixed upkeep. The conditional rule awaits implementation.

## Alternatives at full operation

The mine performs 100 units of work per hour. Option A charges one energy per gross unit extracted. Option B charges one energy per unit of work.

| Density | Gross units/h | A · Energy/h | B · Energy/h | B · Energy per gross unit |
| ------: | ------------: | -----------: | -----------: | ------------------------: |
|    100% |           100 |          100 |          100 |                         1 |
|     75% |            75 |           75 |          100 |                       4/3 |
|     50% |            50 |           50 |          100 |                         2 |
|     25% |            25 |           25 |          100 |                         4 |
|      5% |             5 |            5 |          100 |                        20 |

A keeps unit costs stable and releases energy as yield declines. B keeps the energy required for a given work rate stable. Lower density makes each unit more expensive and may raise the cost of sustaining water supply from ice. The rows are examples, not balance targets.

## Why this matters for shared supply

Assume 100 energy/h, empty energy stock with positive storage capacity, mine capacity 80/h, and a funded mill requesting 60 energy/h. With equal relative utilization and no other constraint, at density 1 both variants give the mine 400/7 and the mill 300/7 energy/h. At density 1/2, A gives them 40 and 60. B preserves the earlier split and mine yield falls to 200/7 units/h. This comparison assumes the mill still has materials.

Even one mine can change the arithmetic. In normalized units take S = R at opening = 1, initial density 1, floor reserve 1/5, full capacity 1/h, e = 1, opening energy 1/4 and independent supply 1/8 per hour. Assume no storage loss or other draws. Before the floor or energy exhaustion, gross extraction by time t is t/(1+t).

- A empties the energy store at the first root of 1/4 + t/8 − t/(1+t) = 0, or (5 − √17)/2 hours.
- B empties it at 1/4 + t/8 − t = 0, or 2/7 hours.

Both crossings precede the full-capacity floor time of four hours. B removes this source of irrational event times. It gives no general guarantee about other coupled events or total runtime.

## Consequences

For constant supported work, energy consumption is linear in time even while yield changes. Changes in staffing, funding, supply or downstream availability can still force reassessment. Apply density to gross yield before settlement. Under the [current storage rules](../../game-design/economy.md#storage-and-bunkers), discarded output still costs work. At the density floor, reserve debit stops while supported work and its energy cost continue. Neither stock credits nor reserve debit reliably measure work.
