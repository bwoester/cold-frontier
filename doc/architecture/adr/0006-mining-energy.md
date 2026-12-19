# ADR 0006 — Mining energy follows supported work

Status: Accepted  
Date: 2026-12-16  
Scope: Explicit work-based energy costs in extraction recipes. [Implementation and scenarios #142](https://github.com/bwoester/cold-frontier/issues/142) · [Study #141](https://github.com/bwoester/cold-frontier/issues/141)

## Context

The colony must be able to advance through long periods of stable operation even as its deposits deplete. The design question is whether a continuously changing yield should force us to solve for the work rates of the mine and every competing energy consumer together.

[ADR 0005](0005-quadratic-deposit-density.md) defines density above the floor as `d(R) = d₀ × (R/S)²`, with reference reserve S, remaining reserve R and initial density d₀. If power and other inputs support P units of mining work per hour, gross yield per hour is `P × d(R)`. We considered two ways to price that work.

- **A — Energy per unit extracted.** Charge `e × P × d(R)` per hour, where e is the energy cost per gross unit.
- **B — Energy per unit of work.** Charge `e × P` per hour, where e is the energy cost per work unit.

[Compare unit costs at full operation](#alternatives-at-full-operation). Both options coincide for a mine with no energy cost. The legacy iron mine's fixed upkeep is a separate mechanism.

## Decision

Choose [B — energy per unit of work](#context) for the **extraction recipe**. The building definition explicitly declares a deposit, rated work capacity and a work cost (none or a specified amount of energy per work unit). A fixed-ratio conversion declares quantities per operation instead. Fixed upkeep declares a charge per operating time. See [production and upkeep definitions](../../game-design/economy.md#production-and-upkeep-definitions) and the [catalog contract](../economy-core.md#building-definitions).

Charge actual work, including progress before a whole unit is credited. Idle capacity costs zero production energy. Which mines consume energy and the coefficients remain open. This decision does not settle whether producers may also provide a service with fixed upkeep. Implementation is pending.

## Why we chose B

**B lets the simulation allocate power once for a stable interval and then advance the deposit independently.** Density still changes continuously. Removing it from the power request breaks a feedback loop that would otherwise couple depletion to the progress of unrelated production.

```mermaid
flowchart TD
    Supply["Available power"] --> Allocation["Power allocation"]
    Allocation --> Work["Supported mining work"]
    Work --> Yield["Gross extraction"]
    Yield --> Reserve["Remaining deposit"]
    Reserve --> Density["Density"]
    Density --> Yield
    Density -.->|A only| Demand["Mine power request"]
    Demand --> Allocation
    Allocation --> Mill["Steel mill progress"]
```

With A, even a mill with ample iron can speed up as the deposit depletes. Its completion time depends on how power is redistributed throughout the interval. With B, removing the dashed dependency leaves the depletion calculation from ADR 0005 intact. A later shortage of iron can still affect the mill.

### What the core must guarantee

Only extraction may debit a planetary deposit. Its energy request is a function of work and a fixed coefficient. Neither current density nor instantaneous yield may feed back into the allocation of that work within a stable interval, including through another consumer or supplier. Otherwise the simplification above would fail even with B. See the [proposed enforcement in the core](../economy-core.md#enforcing-the-extraction-boundary) for the distinction between forbidden feedback and a later stock event.

## Why this matters for shared supply

An independent generator supplies 100 energy/h. The energy store is empty and has positive capacity. An iron mine can perform 80 work units/h and a funded steel mill requests 60 energy/h at full speed. Assume e = 1 in each option, ample iron, equal relative utilization and no other constraint.

For A, the shared utilization is `min(1, 100 / (80 × d + 60))`. The current density determines how fast both facilities can work. For B it stays at `100 / (80 + 60) = 5/7`. The four middle columns show energy/h. Each row shows instantaneous rates at the same density, rounded to two decimals. The two options may reach that density at different times.

| Density |  A · Mine |  A · Mill |  B · Mine |  B · Mill |  B · Iron/h |
| ------: | --------: | --------: | --------: | --------: | ----------: |
|    100% |     57.14 |     42.86 |     57.14 |     42.86 |       57.14 |
|     90% |     54.55 |     45.45 |     57.14 |     42.86 |       51.43 |
|     80% |     51.61 |     48.39 |     57.14 |     42.86 |       45.71 |
|     70% |     48.28 |     51.72 |     57.14 |     42.86 |       40.00 |
|     60% |     44.44 |     55.56 |     57.14 |     42.86 |       34.29 |
|     50% |     40.00 |     60.00 |     57.14 |     42.86 |       28.57 |

With B the mine and mill keep drawing 400/7 and 300/7 energy/h respectively. If the mill needs one more full-speed hour of work, it finishes in 7/5 hours provided no other constraint changes. With A, extrapolating its initial speed would miss the acceleration.

## Advancing a stable interval

Let Δt be the duration in hours before another consequential boundary. Assume constant supply, capacities, competing requests and allocation constraints. Under B the supported work rate P stays constant in this example. Above the density floor we can compute all four quantities directly.

| Quantity                | Value over the interval                         |
| ----------------------- | ----------------------------------------------- |
| Supported mining work H | `P × Δt`                                        |
| Energy consumed         | `e × H`                                         |
| Remaining reserve       | `R_end = R_start / (1 + d₀ × R_start × H / S²)` |
| Gross extraction        | `R_start − R_end`                               |

For example, start with S = R_start = 100, d₀ = 1 and floor reserve 20. At P = 10 and e = 1, ten hours of uninterrupted work consume 100 energy and extract 50 units. The instantaneous yield falls from 10 to 2.5 units/h. Multiplying opening yield by elapsed time would incorrectly predict 100 units.

At the floor, split the calculation and apply floor yield to the remaining work. Supply changes, new bills, storage limits and material shortages can still require earlier settlement. This decision removes one continuous coupling. It establishes neither a general batching algorithm nor a measured speedup.

### Why the remaining feedback is tractable

Extraction reduces the reserve, which lowers density and hence the next extraction rate. Above the floor, `dR/dt = −P × d₀ × R² / S²`. Taking the reciprocal gives `d(1/R)/dt = P × d₀ / S²`. The right side no longer contains R. Over two consecutive intervals the increments in 1/R simply add, so using total work H₁ + H₂ gives the same reserve as two separate advances. This holds even for different supported rates if the work in each interval is known.

In the preceding example the mine reaches reserve 20 after 400 work units (40 hours). Over 14 days at 10 work units/h, it extracts 80 units before the floor and 2,960 × 0.04 = 118.4 units afterwards. The final reserve is 20 and gross output is 198.4. A direct calculation needs one floor split. The same reserve and gross output must result from 336 hourly advances.

[Deposit](../../../economy-core/src/main/java/de/bwoester/coldfrontier/economycore/production/Deposit.java) already implements the direct and inverse calculations. The inverse gives the work needed for a target yield. If the next whole unit can start a waiting recipe, the simulation must account for that event before assuming the same allocation for the rest of the period.

### Exact arithmetic at a boundary

Even one mine can change the arithmetic. In normalized units take S = R at opening = 1, initial density 1, floor reserve 1/5, full capacity 1/h, e = 1, opening energy 1/4 and independent supply 1/8 per hour. Assume no storage loss or other draws. Before the floor or energy exhaustion, gross extraction by time t is t/(1+t).

- A empties the energy store at the first root of 1/4 + t/8 − t/(1+t) = 0, or (5 − √17)/2 hours.
- B empties it at 1/4 + t/8 − t = 0, or 2/7 hours.

Both crossings precede the full-capacity floor time of four hours. B removes this source of irrational event times. It gives no general guarantee about other coupled events or total runtime.

## Consequences

**Storage remains strategic under both rules.** Stored energy bridges a supply deficit until the buffer runs out. Stored iron lets the mill keep working when extraction falls below demand. Players can still build reserves for trade and investment. The time at which a buffer runs out can differ. The choice of B rests on the simpler calculation, with preservation of these storage functions as a gameplay constraint.

At the density floor, reserve debit stops while supported work and its energy cost continue. Under the [storage rules](../../game-design/economy.md#storage-and-bunkers), discarded output still costs work. Neither stock credits nor reserve debit reliably measure work.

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
