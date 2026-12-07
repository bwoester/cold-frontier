# ADR 0005 — Quadratic density for mineable deposits

Status: Accepted  
Date: 2026-12-07  
Scope: the shared depletion law for mineable planetary deposits. Ice is the first implementation and verification case. [Owner decision](https://github.com/bwoester/cold-frontier/issues/80#issuecomment-7481413134)

## Context

Mining should progressively reduce yield per mine. The decline should be apparent in play and remain continuous and nonincreasing under ordinary extraction, including fast expansion and long rounds. Extra capacity can increase total output immediately and accelerate later depletion. With a fixed capacity, a lower density means a lower yield. The [accepted floor rule](../../game-design/economy.md#minimum-yield-and-survival-during-absence) keeps supported mining productive at minimum efficiency and stops debiting the deposit at that boundary.

The core advances in continuous game time. Partitioning, checkpoint restoration and exact ordering of economically consequential events must preserve discrete outcomes. Public time uses `Instant` and `Duration` as the preferred types. Internal crossings can fall between public timestamps. See the [economy-core guidelines](../economy-core.md) and [boundary phases](../../game-design/colony-phases.md).

## Decision

Use the same depletion algorithm for every mineable planetary deposit. Density above the floor is proportional to the **square of the remaining deposit share**. Resource and planet type supply parameters to this shared calculation. A resource and planet type can have different reference deposits, initial densities and minimum densities. Ice requires a positive floor. Floor values and finite exhaustion rules for other resources remain open. With a zero floor, the quadratic law approaches zero but reaches neither zero reserve nor zero yield at a finite exposure. A finite stop would require an explicit rule. Let `S` be the original reference deposit, `R` the remaining deposit, `d0` the density at `S`, and `P` the pooled supported capacity before applying density. Above the floor, density is `d0 × (R/S)^2`, gross rate is `P × density`, and the deposit decreases by that gross output. Once the floor is reached, retain the deposit and continue ordinary production at floor efficiency.

Tune the shared law so the decline is noticeable for ice and has little practical impact for other mineable resources over plausible expansion paths and intended round lengths. Keep the distinction in deposit parameters. [Balancing decision](https://github.com/bwoester/cold-frontier/issues/80#issuecomment-7481577979)

Use a rational threshold reserve `Rf` for this law and derive the configured minimum density as `d0 × (Rf/S)^2`. This preserves an exact crossing with rational settings. If a target percentage gives an irrational reserve, balance against a nearby representable floor. For example, with `d0 = 1`, choosing `Rf/S = 28/125` gives 5.0176%. Exact arbitrary floor percentages would require revisiting this parameterization.

Above the floor, let `H = ∫P dt` be the accumulated rated capacity over the interval. Integrating gives `1/R = 1/R_open + d0 × H / S^2`. Invert this relation to find the required exposure for a target reserve `R_target > 0` as `H = (S^2/d0) × (1/R_target − 1/R_open)`. A next whole unit above the floor provides a rational reserve target once opening fractional work is accounted for. If it crosses the floor, take the exact work to the floor first and complete the remainder at the floor rate. Rational settings and constant rational rates within each regime give rational reserves, gross work and crossing times. Reciprocal reserve changes compose under addition of exposure. At the floor, work adds linearly. This supports direct advancement and splitting at actual capacity changes, without periodic simulation steps.

## Alternative considered: proportional to remaining deposit

The [earlier proportional model](../../game-design/continuous-ice-extraction.md) used `d0 × R/S`. Both models admit direct advancement and give monotone density curves. The proportional model gives exponential reserve decay and logarithmic crossing times. Even rational scenario inputs can produce irrational event times and continuous stock balances. The issue is propagation of those times through the economy, such as a recipe funding immediately on extraction and subsequently changing supply.

The [coupled investigation](https://github.com/bwoester/cold-frontier/issues/80#issuecomment-7478821214) demonstrated symbolic time and quantity expressions, certified interval comparisons, explicit detection of ties, and preservation of symbolic state through a checkpoint. Equal-time credits from distinct deposits can require an algebraic identity. Refining overlapping intervals alone cannot prove equality. Unresolved order needs an explicit failure contract. A rate change at an irrational instant can also introduce exponentials of symbolic exposure and exceed the prototype's supported expression family. Independent findings are recorded in the [review](https://github.com/bwoester/cold-frontier/issues/80#issuecomment-7478882241).

The quadratic law avoids that extra representation and comparison machinery for this slice. It keeps exact event comparisons and coupled settlement compatible with the existing rational core when inputs and governing rates are rational. This is a reduction in implementation and verification scope. Java performance has yet to be measured.

## Worked examples

**A whole unit funds a recipe.** Start with 100 ice in the deposit, no ice in stock, `d0 = 1`, and 10 ice/h of supported capacity. The first unit is earned at reserve 99. A funded water operation takes exactly one minute.

| Law | First usable ice, hours from start | Water operation completes, hours from start |
| --- | --- | --- |
| Proportional | `10 × ln(100/99)` ≈ 361.812090726052 seconds | `10 × ln(100/99) + 1/60` ≈ 421.812090726052 seconds |
| Quadratic | `10/99` ≈ 363.636363636364 seconds | `233/1980` ≈ 423.636363636364 seconds |

Under the proportional law the first completion falls just after 421,812,090,726 ns. Rounding down to that public instant can let a player spend one unit of continuously earned water before it exists. In the quadratic example the corresponding neighboring public instants are 423,636,363,636 and 423,636,363,637 ns. Comparing the exact fraction to both instants preserves the distinction without logarithm bounds. Existing phases decide what a player can use at a proven tie.

**A capacity change and a floor.** In the quadratic fixture, double supported capacity to 20 ice/h at the first credit and set `Rf = 20`, giving a 4% floor. Before the capacity change the reserve reaches 99 at `10/99 h`. The next regime takes `500 × (1/20 − 1/99) h` to reach the floor at `1985/99 h` from the start. The reserve then stays at 20 while the mines earn `4/5 ice/h`. A checkpoint before or after the change can retain exact remaining reserve and fractional work. Resuming adds no new earnings for time already settled. With proportional decay, even a capacity change at the first discrete credit moves the next regime's anchor to a logarithmic time.

**Balancing comparison.** On the same medium expansion path with separately tuned deposit parameters, 20% and 50% per-mine loss occur around days 63 and 119 for the proportional law, and 59 and 121 for the quadratic law. The marks are comparison points. With a common illustrative floor of 5% and capacity held constant from day 180 to day 730, the curves reach the floor around days 230 and 365 respectively. The quadratic curve preserves a longer tail at low yield. This timing difference was accepted. These comparisons do not establish production values or when a colony will experience a shortage.

## Consequences and verification

- Retain the current phase order, fractional extraction progress, and the distinction between gross extraction, deposit debits, spendable stock and overflow. At the floor, gross output continues while deposit debit is zero.
- Verify direct and subdivided advancement, restore, pauses and capacity changes, floor crossing, near-coincident events and exact ties. Keep exact internal comparisons where outcomes depend on order. Define how public timestamps project internal events.
- Check rational number growth and runtime with representative workloads before choosing implementation limits. Keep planet and building values, the timing of player-visible pressure, and production implementation separate from this decision. Revisit if new depletion mechanics or an exact arbitrary floor percentage materially change the arithmetic requirements.
