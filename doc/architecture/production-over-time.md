# What did the colony produce while I was away?

[Economy mathematics](economy-mathematics.md) · [Closed production loops](production-loops.md) · [Numbers and time](economy-boundaries.md#numbers-and-time)

**Under discussion in [#165](https://github.com/bwoester/cold-frontier/issues/165).** The [195-building colony](production-loops.md#one-colony-with-competing-generators) starts with its steelworks at 96.98%. In the example below they average 95.81% over the first hour and finish it at 94.66%. These answer three different questions. The calculations assume an established circulation and proposed joint allocation. They grant no new catalog permissions.

## From utilization to work

A snapshot describes the rates supported by the settled state at that instant. An arrival at the end of an hour cannot fund work earlier in that hour. For a pool with constant full capacity P and fraction `x(t)`, work over an interval is `P ∫ x(t) dt`. Divide the integral by elapsed time for mean utilization. If capacity changes, integrate the actual capacity times utilization and compare with available capacity-hours. For extraction, apply the [deposit law](economy-mathematics.md#extraction-and-depletion) to supported work. For discrete output, preserve prior progress, whole credits and the remainder. Gross production and closing stock can differ through consumption and loss.

**When is the fraction affine?** Fix the operating set, priorities, funding, usable storage and all binding constraints of the allocation policy. Include any frozen levels and tie decisions in a multi-stage allocation. Suppose the selected solution is uniquely determined by independent equations

`M x = b + B d`,

where M is constant and invertible, b and B are constant, and d collects known changing inputs such as yields at fixed extraction effort. Then `x = M⁻¹b + M⁻¹B d`. This works for any number of pools, including cycles. Verify the other inequalities and the policy's optimality conditions throughout. A feasible vector by itself does not establish fairness. A finite set of such branches with linear validity tests gives a piecewise affine policy. The number of branches can be large.

**When can we advance?** On one valid branch, `x = a + C d` gives `∫ x = a Δt + C ∫ d`. Each driver needs an independently evaluable integral. Exact rational advancement also needs representable results at the chosen endpoints. Multiple deposits may qualify. When extraction effort itself varies, prove how to obtain its cumulative work before using its yield elsewhere. A term `d(t) x(t)` with unknown effort puts density inside M and removes this guarantee. A separate derivation may still succeed.

Check the first change in any assumption, including intermediate overflow, funding of the next unit, a reserve floor, a claim, a retry or a player action. Even if each driver decreases, a difference of drivers need not be monotone. Averaging inputs over a caller-selected interval and solving once can cross policy changes and spend future supply early.

## One day on the same colony

**Test conditions.** Use the [same eight pools and five labs](production-loops.md#one-colony-with-competing-generators). Start with empty energy, chemical and water stores of positive capacity. Water capacity is at least three. Keep 1,000 residents, drinking priority, all five lab claims and uninterrupted discrete funding. Assume no other intervention, floor, loss or eligibility change during the day. Iron and ice may deplete too. Their work draws power before density and their output cannot constrain this example while funding is assured. The deliberately rapid decline in chemicals exposes two changes within one day. It is not a proposed balance.

Let `a, b, w` be the nuclear, combustion and waterworks fractions. Let v be the common fraction of the two remaining mining pools and both mill pools. Let c be the chemical works fraction. All rates below are per hour. Energy and chemicals balance without storage in the candidate solution. For h elapsed hours, chemical reserve starts at its reference value 20,000 at density one. At `c = 1` the works apply 200 work/h, so

- `d(h) = 1/(1 + h/100)²` and `D(h) = ∫₀ʰ d(s) ds = 100h/(100+h)`.
- Chemical output through h is `200 D(h)`. Write `g = 10d/11` for the common generator limit.
- Net water rate is `60w − 20 − 40a`. Energy available to the four industrial pools is `3200a + 200b − 500 − 50c − 120w`.

**Proposed global leximin.** Maximize the smallest eligible fraction first, then the next smallest, and so on. The following three cases justify full chemical work along this path. Times describe the continuous reference curve. See below for whole grid intervals.

1. **Water can accumulate or cover a deficit.** Both generators must fit `160a + 60b ≤ 200dc`. Thus their common minimum cannot exceed g. Attaining g forces `a = b = g` and `c = 1`. Equal sharing of the remaining power gives `w = v = u = (3400g − 550)/2620`. This maximizes the next level while `u ≥ g` and water suffices. Water stock is `W(h) = 60(3400 × 10/11 × D(h) − 550h)/2620 − 20h − 40 × 10/11 × D(h)`. Its derivative changes sign at `d = 4697/4960`, about 2.76 h. Stock peaks below 2.49 and reaches zero again at `h = 26300/4697`, about 5.60 h. The first deficit in the flow is therefore much earlier than the first constraint on work.
2. **Water binds.** Keep `a = b = g` and `c = 1`. The minimum pump fraction is now `w = (20 + 40g)/60`, above u. Any extra pumping reduces the lower industrial fraction. Splitting the residual power equally by utilization gives `v = (3320g − 590)/2500`. This works until `v = g` at `d = 649/820`, about 12.40 h.
3. **Fuel allocation changes.** For any common minimum m, `b ≥ m` and each industrial pool must reach m. Water and power require `3120a + 200b ≥ 540 + 50c + 2500m`. Eliminating a with the fuel constraint gives `(3900d − 50)c ≥ 540 + 970b + 2500m`. Since the coefficient of c is positive here, `m ≤ (3900d − 590)/3470`. Equality is attained with `c = 1`, `b = v = m`, `a = (200d − 60b)/160` and `w = (20 + 40a)/60`. These exhaust the budgets and stay in `[m,1]` through hour 24. The inequalities are affine in d, so checking both ends suffices for this last segment.

### Whole intervals and exact totals

[#286](https://github.com/bwoester/cold-frontier/issues/286) groups events at nanoseconds. The following **candidate settlement** additionally uses the mean yield `ΔD/Δh` on each elementary interval, with the opening water available for that interval. Event grouping alone does not choose this policy. The elementary interval is independent of request size and server scheduling.

When the equal split would overdraw opening water W, pump at `w = (20 + 40g − W/Δh)/60` and recompute `v = (3400g − 550 − 120w)/2500` while `v ≥ g`. This spends the remaining water exactly. On this path the first such interval begins at nanosecond 20,157,547,370,662. Much later, with water already empty, the first interval with mean density below `649/820` begins at 44,657,019,639,983 ns. For H nanoseconds per hour, interval k starts at `k/H`. Test whether

`820 × 10000 × H² ≥ 649 × (100H + k) × (100H + k + 1)`.

This compares the exact mean density to the limit by positive cross multiplication. The first false result starts case 3. No radical is stored. Changing the grid can change which interval first fails.

**Direct check.** Let T be that start in hours, `s = min(h,T)` and `L = (3900(D(h) − D(s)) − 590(h − s))/3470`. Summing the affine generator rules telescopes. With A, B, Q and V denoting accumulated utilization hours for a, b, w and v respectively,

- `A = 10D(s)/11 + (200(D(h) − D(s)) − 60L)/160` and `B = 10D(s)/11 + L`.
- Closing water is the positive part of the case 1 expression W(h) because the stock peaks once, never overflows and stays empty after the first depletion.
- Conservation gives `Q = (max(0,W(h)) + 20h + 40A)/60` and `V = (3200A + 200B − 550h − 120Q)/2500`. This also accounts for the partially funded water interval.

| Pool                 | Opening snapshot | First hour mean | Day mean | Hour 24 snapshot |
| -------------------- | ---------------- | --------------- | -------- | ---------------- |
| Chemical works       | 100%             | 100%            | 100%     | 100%             |
| Nuclear plants       | 90.91%           | 90.01%          | 73.60%   | 60.26%           |
| Combustion plant     | 90.91%           | 90.01%          | 72.55%   | 56.09%           |
| Waterworks           | 96.98%           | 95.81%          | 82.40%   | 73.51%           |
| Each industrial pool | 96.98%           | 95.81%          | 74.06%   | 56.09%           |

Snapshots use the instantaneous density. Means use the candidate nanosecond rule. Values are rounded for display. In one hour the steelworks perform about 1,149.7585 units of work at 1,200/h full capacity. At one steel per work and zero opening progress that completes 1,149 units before consumption, retaining the fraction. Over the day they perform about 21,328.92 work. Gross flows are about 3,870.97 chemicals, 60,008.41 energy and 1,186.58 water. All three stores finish empty.

**Scope and cost.** For these fixed formulas, each known monotone bracket takes `O(log N)` exact comparisons over N intervals and a constant number of fraction registers. After locating the changes, evaluating these totals takes a constant number of arithmetic operations. Count operand sizes separately. This proves neither a bound on the number of regimes in a general network nor that discrete restarts, payments or whole credits can always be skipped. Compare split, restored and uninterrupted runs at both changes including fractional progress and the next legal order. See [safe advancement](economy-boundaries.md#safe-advancement).

## An irrational stock at a whole hour

[Quantity](economy-boundaries.md#why-exact-fractions) can represent rational amounts exactly. An [irrational crossing](economy-boundaries.md#irrational-crossings) can sometimes be located by exact comparisons at adjacent grid points. A different problem occurs if the **state at a grid point** is irrational.

Consider a continuous reference model with one energy per hour, no opening chemicals, unit chemical reserve R, density `d = R²` and no floor in the interval. A chemical works at fraction x draws x energy and produces `d x` chemicals per hour. A processor at y draws y energy and y chemicals. Feasibility gives `x + y ≤ 1` and `y ≤ d x`. For `0 < d ≤ 1`, y is bounded by the smaller of `1 − x` and `d x`. Their intersection maximizes the common minimum, with `x = 1/(1+d) ≥ y = d/(1+d)`.

Consequently `dR/dt = −R²/(1+R²)`. Integrating from one gives `t = 1/R − R`, so `R(1) = (√5 − 1)/2`. Both the remaining reserve and the work completed by the processor, `1 − R(1)`, are irrational after **exactly one hour**. Even unbounded integer precision cannot store either as one fraction. Rounding the event time cannot help. This counterexample concerns exact continuous reallocation. A rule defined directly on rational grid steps could give a different trajectory and would still need a proof for large jumps.

## Would two mining speeds help?

[IceWars shortage evidence](../sources/icewars/mechanics/shortages.md) records halved output for iron mines and chemical works. The power draw, threshold, recovery and applicability to ice remain open. Under [energy per work](adr/0006-mining-energy.md), specifying output alone does not define a supported operating mode.

**Candidate for comparison.** Hold extraction effort at a known level until an explicit transition. In the last example fixed half work gives `R(t) = 1/(1+t/2)` and `R(1) = 2/3`. Each constant level restores the simple deposit calculation. A genuinely unpowered base adds a potential startup path. A half-speed mode drawing half power still needs supply. Either changes allocation relative to unconstrained joint sharing.

With 75 power/h available, a mine drawing 100 at full work and 50 at half work alternates between a deficit of 25 and a surplus of 25. An immediate upgrade on positive balance can undo each downgrade. Specify which mines change together, when the target draw is affordable, how reserves count and what bounds repeated changes. Compare event counts and player consequences with variable work and discrete funding before adopting any mode. No level, switching rule or change of resource type is decided here.
