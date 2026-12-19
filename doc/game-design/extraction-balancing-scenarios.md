---
status: under-discussion
type: balancing-exploration
---
# Resource Extraction Over a Round: Scenarios and Extreme Cases

## Stepwise Ice Mining

**Why does each mine produce less ice over time?** All ice mines on a planet tap the same deposit. As they extract ice, the reserve shrinks and the ice becomes less dense. At lower density, each fully supplied mine produces less ice per hour.

A new mine increases total output immediately. More active mines draw down the reserve faster, so density and the yield of each mine fall sooner. At the [minimum density](economy.md#minimum-yield-and-survival-during-absence), the reserve stops shrinking. Supplied mines keep producing at a steady rate.

**Try it.** Compare **Ice density** and **Per mine** on the same day. Delay the second mine on planet B and see how that changes the yield of its first mine. The curves are illustrative. Actual dates and yields in the game may differ.

### Worked comparison

Every [starting planet](economy.md#declining-yield-and-time-as-a-resource) begins at **30% ice density**. In this example, each planet has its own deposit of 72,000 ice and each mine initially produces **30 ice/h**. The deposit size and production rates are illustrative.

A keeps one mine running. B adds a second on day 50 and a third on day 100. Compare the density and hourly yield of an individual mine just after any activation.

| Day | A density | A per mine (ice/h) | B mines | B density | B per mine (ice/h) |
| ---: | ---: | ---: | ---: | ---: | ---: |
| 0 | 30% | 30 | 1 | 30% | 30 |
| 50 | 18.196% | 18.196 | 2 | 18.196% | 18.196 |
| 100 | 11.036% | 11.036 | 3 | 6.694% | 6.694 |
| 150 | 6.694% | 6.694 | 3 | 1.875% | 1.875 |
| 210 | 3.674% | 3.674 | 3 | 1.875% | 1.875 |

On day 50, B’s second mine doubles total output without changing density at that instant. Over the next 50 days the two mines extract more ice together. By day 100 each mine on B produces only 6.694 ice/h, while A’s mine still produces 11.036 ice/h. B reaches minimum density first.

**Optional comparison on day 150.** Switch between **Gross extracted** (all ice extracted so far) and **Total rate** (all mines combined right now).

| Planet | Gross extracted (ice) | Total rate (ice/h) |
| --- | ---: | ---: |
| A | 55,934.628 | 6.694 |
| B | 68,523.351 | 5.625 |

B has extracted more ice overall, even though its mines temporarily produce less per hour in this example. The timing and whether this happens at all depend on the plan and the illustrative settings.

The example assumes continuous supply, a rated capacity of 100 ice/h per mine, a floor reserve of 4,500 ice and a minimum density of 1.875%. These settings, the schedules and the 365-day window are illustrative. Gross extraction includes unfinished fractions before stock credits, consumption or overflow. Construction, interruptions, upkeep and storage are outside the example.

For the game’s calculation and verification, see [ADR 0005](../architecture/adr/0005-quadratic-deposit-density.md) and the [executable scenarios](scenarios/deposit-extraction.feature).

## Historical proportional model

**Balancing goal.** Ice yield loss should become noticeable around the first third of the round and strategically relevant around the second third. These timings remain preliminary. For other mineable resources, tune the common quadratic law so the yield decline has little practical impact over the intended round length, including plausible fast expansion. For both goals, compare per-mine yield, supply against demand and the capacity needed to compensate. The timing targets and mine capacities remain open.

The charts below use the [historical proportional model](continuous-ice-extraction.md) to explore the effect of different expansion paths and deposit sizes. Apply these scenarios to the [accepted quadratic model](../architecture/adr/0005-quadratic-deposit-density.md) when balancing production values. The charts model extraction only and make no prediction about actual player behavior.

## Comparison Without a Fixed Round Length

Normalize time as x = t/T for a round length T still to be defined. For these examples, the deposit starts at R₀ = S and d₀ = 1. All mines use this deposit, are supplied, and can use their extraction capacity. The charts omit minimum yield, alternative deposits, and feedback from storage and consumers. Curves near zero illustrate where the base model falls short of the intended game behavior.

| Quantity | Meaning |
| --- | --- |
| x = t/T | Elapsed fraction of the round, 0 to 1 |
| P₀ | Initial capacity at full reference yield, for example in ice/h |
| m(x) = P(t)/P₀ | Expansion path as a multiple of that capacity |
| α = P₀T/S | Dimensionless extraction intensity. Larger S means smaller α. |
| J(x) = ∫₀ˣ m(v) dv | Dimensionless cumulative reference extraction |

For the predefined expansion plans:

$$
d(x)=e^{-\alpha J(x)},\qquad \frac{q(x)}{P_0}=m(x)e^{-\alpha J(x)}.
$$

Plans are piecewise constant. Each jump in capacity represents assumed completions or upgrades. Between events, compute extraction directly with the simple interval formula. Sampling points serve only the charts. **The capacity multiplier can include mine types, levels, and technologies** as well as mine count.

## Reading the Charts: Why the Curves Have Pronounced Kinks

**Plotting assumption.** The plans group all expansion into three large capacity changes at 1/4, 1/2, and 3/4 of the round. In the fast plan, for example, P/P₀ rises from 3 to 8 at mid-round. This represents an assumed batch of expansions. Actual players could build more often, in smaller increments.

| Quantity shown | Effect of a completion |
| --- | --- |
| Reference capacity P | Jumps to the newly assumed value. |
| Instantaneous extraction rate q | Also jumps because more capacity operates at the same remaining density. Further density loss then slows extraction again. |
| Remaining deposit R and relative density d | Remain continuous and decline faster immediately after the expansion. The slopes change without jumps in quantity. |
| Cumulative extraction A | Remains continuous. Its slope rises abruptly with q. Expansion leaves quantities already extracted intact. |

The vertical dashed lines mark **thirds of the round as comparison points**. The pronounced kinks lie at the quarter boundaries of the assumed expansions.

**Purpose of the charts.** Show how expansion, faster density decline, later extraction rates, and cumulative output interact. Scenario A varies deposit size, B varies expansion plans, and C shows idealized compensation. A few large changes make the effects visible and exaggerate individual completions compared with gradual expansion. Timing and grouping also affect depletion and total yield, so the plans do not reproduce a known sequence of actual construction.

**Project owner's working hypothesis (2026-11-08).** In an assumed one-year round, a player might build around 50–100 ice mines, probably toward the high end. This preliminary estimate is independent of the building model, and round length remains open. Distribution across colonies, mine types, and technologies remains open, as does the distinction between mines built over a round and mines operating at the same time. The current charts have no expansion plan based on this estimate.

Many staggered completions would create more and usually smaller kinks. For similar mines, an extra mine's relative contribution falls as the installed base grows. New mine types or technologies can still have larger effects. Plausible mine counts and timing depend on available buildings, output, infrastructure requirements, competing construction, and build times. For now, the charts show hypothetical model responses. Feasible strategies and the intended player experience still need validation.

## Scenario A: Very Large, Medium, and Very Small Deposits

All three curves use the same expansion plan:

| Fraction of the round | 0 to 1/4 | 1/4 to 1/2 | 1/2 to 3/4 | 3/4 to end |
| --- | ---: | ---: | ---: | ---: |
| m = P/P₀ | 1 | 2 | 4 | 8 |

The capacity changes are deliberately at quarter boundaries and the comparison markers at thirds, so the target times do not coincide with a capacity jump.

![Very large to very small deposits, showing efficiency, actual extraction, and detail of the barely visible loss](assets/ice-extraction/round-extremes.svg)

| Hypothetical parameters | α | Density at 1/3 | Density at 2/3 | Final density |
| --- | ---: | ---: | ---: | ---: |
| Large deposit, possible iron comparison | 0.001 | 99.96% | 99.86% | 99.63% |
| Medium deposit, ice example | 0.5 | 81.19% | 49.25% | 15.34% |
| Small deposit, severe scarcity too early | 4 | 18.89% | 0.35% | 0.000031% |

In the middle example, matching the throughput of an undepleted deposit takes around **1.23 times the capacity at one-third**, **2.03 times at two-thirds**, and **6.52 times at the end**. These are instantaneous comparisons using 1/d at each point. Adding actual capacity would itself change later density.

**Interpretation.** The model can produce a nearly invisible yield loss for a large deposit and an increasingly important efficiency loss for ice. The intended player experience still needs testing. Actual extraction can increase through expansion even as efficiency falls. A shortage also depends on demand and the evolution of stocks.

With the large deposit and this plan, the final loss is below 0.4 percentage points. Evaluate whether that is negligible against display resolution and economic impact. Higher expansion can raise the loss. For the small deposit, the base model approaches zero, a region the planned minimum yield will need to handle differently.

## Scenario B: Same Deposit, Different Expansion Plans

All curves use α = 0.5 and vary only the predefined expansion:

| Plan | First quarter | Second quarter | Third quarter | Last quarter |
| --- | ---: | ---: | ---: | ---: |
| Slow | 1 | 1.5 | 2 | 3 |
| Medium | 1 | 2 | 4 | 8 |
| Fast | 1 | 3 | 8 | 20 |
| Stop expanding at 1/3 | 1 | 2 | 2 | 2 |

The stopped plan follows the medium plan until 1/3. The last completion was at 1/4. Expansion scheduled from 1/2 onward does not occur. Existing mines keep running. Broader effects of player absence and mine shutdowns are outside this scenario.

![Expansion plans and their effects on density and actual extraction](assets/ice-extraction/round-growth.svg)

| Plan | Density at 1/3 | Density at 2/3 | Final density | Final extraction in units of P₀ |
| --- | ---: | ---: | ---: | ---: |
| Slow | 82.90% | 61.93% | 39.16% | 1.175 |
| Medium | 81.19% | 49.25% | 15.34% | 1.227 |
| Fast | 77.88% | 31.14% | 1.83% | 0.366 |
| Stop expanding | 81.19% | 58.18% | 41.69% | 0.834 |

**Observation.** The fast plan ends below its initial extraction rate despite twenty times the reference capacity. Slower expansion yields more at that point despite having less capacity. The instantaneous rate alone does not establish which player extracted more in total or developed a stronger economy. The next chart compares cumulative extraction. A better final rate alone does not establish a better strategy.

A deposit sized for the medium plan could become a problem too early under fast expansion. Whether this rewards restraint or penalizes active players depends on reachable responses, quality of information, and actual economic trajectories. Scarcity tied only to the calendar would behave differently from extraction-driven depletion.

### Cumulative Extraction: How Much Has Been Extracted in Total?

The instantaneous rate q gives current extraction per hour. Cumulative A gives total extraction from the deposit since the start of the round. With the assumptions in scenario B and R₀ = S:

$$
A(t)=\int_0^t q(u)\,du=S-R(t),\qquad
\frac{A(x)}{S}=1-e^{-\alpha J(x)}=1-d(x).
$$

The chart shows the amount over a whole round for the same four expansion plans. The left axis gives the extracted share of the original deposit. The right axis expresses the same curves in thousands of units for the **scaling example S = 864,000 units** (T = 180 days, P₀ = 100 units/h, α = 0.5). Round length remains open.

**Reading the chart.** Kinks at 1/4, 1/2, and 3/4 come from the grouped expansions. The slope changes while the cumulative quantity stays continuous. Individual mine completions are not resolved.

![Cumulative extraction over the round under slow, medium, and fast expansion and an expansion stop](assets/ice-extraction/round-cumulative.svg)

| Plan | Extracted by 1/3, share of S | Extracted by 2/3, share of S | Extracted by round end, share of S | Total for example S = 864,000 |
| --- | ---: | ---: | ---: | ---: |
| Slow | 17.10% | 38.07% | 60.84% | 525,652.74 |
| Medium | 18.81% | 50.75% | 84.66% | 731,501.31 |
| Fast | 22.12% | 68.86% | 98.17% | 848,175.29 |
| Stop expanding | 18.81% | 41.82% | 58.31% | 503,831.21 |

**Observation.** Fast expansion leads in total quantity despite a lower instantaneous rate at round end. Extra early extraction remains in the total. A declining rate slows cumulative growth without decreasing the total. At mine completion A stays continuous while its slope can change with q. The curve flattens as it approaches S. This base model yields at most the initial quantity from one finite deposit.

**Model property.** Given the same S, initial deposit, and proportional law, A increases with cumulative reference extraction ∫P du. If one plan always has at least as much P as another, its gross cumulative extraction cannot fall behind. The fast, medium, and slow plans are ordered that way here. The stopped and slow plans are not consistently ordered by P, so their cumulative curves can cross. A lower late rate can therefore coexist with higher total extraction. If expansion timings differ, cumulative capacity up to the point of comparison determines the outcome.

**Scope.** A is gross extraction from the deposit. Consumed resources and losses due to storage limits count toward it. Construction costs and displaced build time are not deducted and belong to a separate strategy evaluation. Stocks can fall as A rises. Different extraction laws, minimum yields, or additional deposits may change the ranking.

## Scenario C: Maintaining Throughput as Yield Declines

This extreme case asks how much capacity would maintain q = P₀. In the calculation, the player can change capacity continuously, without costs or construction time. The curve describes an idealized capacity requirement.

As long as throughput is fully maintained and no minimum yield applies:

$$
R(t)=S-P_0t,\qquad d(x)=1-\alpha x,\qquad
\frac{P_{\mathrm{required}}(x)}{P_0}=\frac{1}{1-\alpha x},\quad \alpha x<1.
$$

![Idealized compensation requirement, with linear density decline and increasingly steep growth in required capacity](assets/ice-extraction/round-compensation.svg)

For α = 0.9, the required capacity multipliers are 1.82 at mid-round, 2.5 at two-thirds, and 10 at round end. For α = 1.2, the finite deposit would run out at x = 5/6 if throughput could be maintained that long. Required capacity grows without bound before that point, and real expansion would hit its limits sooner. The chart caps the display at factor 12 and stops at the depletion boundary.

The asymptotic curve for constant P uses a different capacity path. Here P rises continuously and tends to infinity. The assumption cannot be met at the boundary.

**Connection to gameplay.** Mine types, costs, technologies, and build times determine attainable capacity and displaced construction time. Deriving mine counts or lost research or military development requires those inputs. Growing demand would also change the pressure to compensate.

## Deriving Parameters from Targets

For an assumed expansion plan, derive S from a desired relative density d* at x*:

$$
\alpha=\frac{-\ln d_{\ast}}{J(x_{\ast})},\qquad
S=\frac{P_0T\,J(x_{\ast})}{-\ln d_{\ast}}.
$$

This applies to d₀ = 1, 0 < d* < 1, and positive J(x*). With a different initial density use d*/d₀ in the logarithm. A single target fixes α. Two chosen targets can be met by the same deposit and expansion plan only if:

$$
\frac{-\ln d_1}{J(x_1)}=\frac{-\ln d_2}{J(x_2)}.
$$

For example, the medium plan needs α ≈ 0.536 for 80% density at one-third and α ≈ 0.489 for 50% at two-thirds. The comparison value α = 0.5 is close to both. These percentages illustrate the calculation. The meaning of “noticeable” and “problem” remains open.

### Conversion to Real Days: Scaling Examples

With the same normalized expansion plan and α = 0.5, choosing an illustrative starting capacity of P₀ = 100 units/h gives:

| Assumed round length T | One-third | Two-thirds | Reference quantity S |
| --- | ---: | ---: | ---: |
| 90 days | Day 30 | Day 60 | 432,000 units |
| 180 days | Day 60 | Day 120 | 864,000 units |
| 360 days | Day 120 | Day 240 | 1,728,000 units |

Scaling fixes the expansion plan relative to the round. If absolute build times stay the same, recalculate the expansion plan for each round length to see what players could build. S stays fixed across expansions.

## Open Balancing Assumptions

| Question | Why it changes the curve |
| --- | --- |
| How long is a round, and what happens at its end? | Determines the absolute time scale and intended pace. |
| How do mine types, technologies, and build times develop? | Determines a plausible capacity path in place of arbitrary jumps. |
| How much capacity do slow, moderate, and highly active players build? | Determines the range that balancing must cover. |
| How do ice and water demand and stocks evolve? | Reveals actual supply gaps and warning times. |
| When do players reach other deposits, and what minimum densities should each planet type have? | Determines available responses and the later part of the curve. Eligible mines continue producing at the floor without drawing down the deposit. See the [minimum-yield rule](economy.md#minimum-yield-and-survival-during-absence). |
| Do targets apply to round age or colony or player age? | Late entrants and new colonies need the correct reference time. |

**Proposed measurable criteria.** From around one-third, maintaining output takes a noticeable share of available construction time. From around two-thirds, a shortage is foreseeable unless the player changes sources or substantially reduces investment elsewhere. Define thresholds, warning time, and player types together. The charts alone cannot verify these effects.

The next balancing iteration needs at least one plausible expansion path with build times and one demand path. Start with ranges so uncertainty in player behavior stays visible.

## To-Do: Charts for Specific Balancing Iterations

- [ ] Generate separate balancing charts for concrete building and planet values when balancing them or starting a first iteration with ad hoc values. Preliminary values can be used if explicitly marked as assumptions. Record building parameters (extraction capacity, build times, and operating needs), planet parameters (deposits and density), round length, and expansion plans per iteration. Produce separate SVGs for density, instantaneous extraction rate, and cumulative extraction across several expansion paths. Record parameter versions and assumptions next to the charts so results can be reproduced and compared across iterations. Model staggered completions at a finer scale. The existing large expansion batches illustrate the relationships in the model.

## Reproduction and Verification Scope

```sh
python -m pip install matplotlib
python doc/game-design/tools/plot_extraction_scenarios.py
```

The [script](tools/plot_extraction_scenarios.py) generates the four SVGs and local PNG previews. It checks that the integral, products of interval formulas, and further subdivisions agree for all expansion plans and intensities. It checks a linear increase in capacity and the compensation equation separately. It also verifies cumulative extraction against the sum of exact interval yields and checks monotonicity and material balance. Runtime performance, the Java engine, and the full economy are outside these checks.
