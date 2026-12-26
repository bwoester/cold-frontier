---
type: historical-analysis
title: Forschungslabore and account-wide Kostensprünge
sources:
  - id: Q4352
    resource: ../sources.csv
    x-cf-aspects: [mechanics, research, buildings, balancing]
  - id: Q4540
    resource: ../sources.csv
    x-cf-aspects: [mechanics, research, buildings, balancing]
  - id: Q5143
    resource: ../sources.csv
    x-cf-aspects: [mechanics, research, buildings, balancing]
  - id: Q3147
    resource: ../sources.csv
    x-cf-aspects: [mechanics, research, history]
  - id: Q3833
    resource: ../sources.csv
    x-cf-aspects: [mechanics, research, history]
  - id: Q2877
    resource: ../sources.csv
    x-cf-aspects: [history]
  - id: Q2477
    resource: ../sources.csv
    x-cf-aspects: [mechanics, research]
  - id: Q2481
    resource: ../sources.csv
    x-cf-aspects: [mechanics, research]
  - id: Q2497
    resource: ../sources.csv
    x-cf-aspects: [mechanics, research]
  - id: Q2782
    resource: ../sources.csv
    x-cf-aspects: [mechanics, research]
  - id: Q3470
    resource: ../sources.csv
    x-cf-aspects: [mechanics, research]
  - id: Q3821
    resource: ../sources.csv
    x-cf-aspects: [mechanics, research]
  - id: Q5193
    resource: ../sources.csv
    x-cf-aspects: [mechanics, research]
  - id: Q3902
    resource: ../sources.csv
    x-cf-aspects: [mechanics, research]
  - id: Q4377
    resource: ../sources.csv
    x-cf-aspects: [mechanics, research]
  - id: Q3899
    resource: ../sources.csv
    x-cf-aspects: [mechanics, research]
  - id: Q4383
    resource: ../sources.csv
    x-cf-aspects: [mechanics, research]
  - id: Q4378
    resource: ../sources.csv
    x-cf-aspects: [mechanics, research]
  - id: Q4064
    resource: ../sources.csv
    x-cf-aspects: [mechanics, research]
  - id: Q4380
    resource: ../sources.csv
    x-cf-aspects: [mechanics, research]
  - id: Q2952
    resource: ../sources.csv
    x-cf-aspects: [mechanics, research]
  - id: Q4382
    resource: ../sources.csv
    x-cf-aspects: [mechanics, research]
  - id: Q4881
    resource: ../sources.csv
    x-cf-aspects: [mechanics, research]
---
# Forschungslabore and account-wide Kostensprünge

**Which small lab takes longer, number 20 or 21?** The 2010
explanation points to 20. Both detailed schedules put the first
longer build at **21**. The first twenty take four hours each,
the next fifteen take six hours and 24 minutes each. These are
unmodified examples. No queue event is specified.[^Q4352][^Q4540][^Q5143]

## A change in the quantity being reduced

*Chronik 0.696* looks back on Alpha 0.1337. Beyond a global FP
threshold, labs reportedly yielded fewer points for the same
construction cost and time. The author describes bombing removing
the full nominal contribution even where the original gain was
lower. The chronicle presents 0.696 as keeping output stable and
increasing resource cost and duration by lab type instead. Both
layouts have revision 11086. The *Chronik Alpha 0.696* stub redirects
readers to this account. No earlier yield curve or loss calculation
survives here. The later numerical steps cannot be dated to that
transition from this account.[^Q3147][^Q3833][^Q2877]

By March 2007 *Forschungsgebäude* explicitly counts across colonies.
The wording distinguishes repeatable buildings from *[Universität](../buildings/universitaet.md)*
and *planetarer Supercomputer*. Early rows supply neither steps
nor precise Vulkanlabor figures. Revision 9135 adds the volcano
prerequisite. Revision 9990 explains the missing figures as deliberate
secrecy about late discoveries. Both 10874 layouts supply the missing
values, retaining the warning about question marks.[^Q2477][^Q2481][^Q2497][^Q2782][^Q3470][^Q3821]

## What was being built?

The comparison reconstructs the later base rows. FP is the listed
addition. Chemistry and energy are **hourly expenses**. A dash means
no chemistry amount shown. Build hours come from the 2011 and 2013
edits. The FAQ separately calls for a local iron mine and steelworks
even for types whose table row names only research.[^Q3470][^Q4352][^Q4540][^Q5143][^Q5193]

[Kleines Forschungslabor](../buildings/kleines-forschungslabor.md) · [Großes Forschungslabor](../buildings/grosses-forschungslabor.md) · [Orbitaler Forschungskomplex](../buildings/orbitaler-forschungskomplex.md) · [Area 42 (unterirdischer Forschungskomplex)](../buildings/area-42-unterirdischer-forschungskomplex.md) · [Geheimes Vulkanlabor](../buildings/geheimes-vulkanlabor.md)

The individual articles for the two conventional labs, the orbital
complex and Area 42 confirm only their FP role. The volcano article
jokes about secrecy. None supplies independent cost steps, staffing
or a planetary restriction implied by a name.[^Q3902][^Q4377][^Q3899][^Q4383][^Q4378][^Q4064][^Q4380][^Q2952][^Q4382]

## Checking every boundary

The five rows of *Kostensprünge* in 11808, 11986 and 12918 agree on
all **29** pairs. Each factor is relative to the base, applied to
construction cost and time. Read the count across all colonies of
the account **separately for each type**. The explanation advertises
a preview in the building information. It gives no prices per material
and does not extend the factor to running expenses.[^Q4352][^Q4540][^Q5143]

**Calculated probes.** At each threshold T, the two factors below
read as previous → new. Under the detailed list interpretation,
orders numbered T−1 and T use the previous factor and T+1 uses the
new one. Under the older literal wording only T changes sides.
Ordinals assume consecutive builds with no overlap or loss.
Multiply either factor by the base hours above.[^Q4352][^Q4540][^Q5143]
The last column extrapolates beyond the detailed examples. It has
weaker support.

| Type    | T and factor change in the detailed examples                                     | Further pairs in the step table only           |
| ------- | -------------------------------------------------------------------------------- | ---------------------------------------------- |
| Small   | 20 (1 → 1.6), 35 (1.6 → 2.5), 50 (2.5 → 5)                                       | 70 (5 → 12.5), 160 (12.5 → 30), 250 (30 → 100) |
| Large   | 35 (1 → 1.4), 50 (1.4 → 2), 60 (2 → 3.4), 80 (3.4 → 10)                          | 140 (10 → 30), 250 (30 → 100)                  |
| Orbital | 20 (1 → 1.2), 40 (1.2 → 1.4), 65 (1.4 → 1.8), 80 (1.8 → 2.9), 110 (2.9 → 20)     | 250 (20 → 80)                                  |
| Area 42 | 50 (1 → 1.5), 80 (1.5 → 1.8), 110 (1.8 → 2.2), 140 (2.2 → 3.4), 165 (3.4 → 18.5) | 300 (18.5 → 50)                                |
| Volcano | 50 (1 → 1.3), 75 (1.3 → 1.9), 105 (1.9 → 3), 140 (3 → 5.5), 170 (5.5 → 20)       | No further step listed                         |

For instance, orbital 64, 65 and 66 take 8 h 24 min, 8 h 24 min
and 10 h 48 min under the later list. The inclusive interpretation moves
the last duration to 65 too. For small labs 69, 70 and 71 the step
table suggests 20, 20 and 50 hours on the later convention. The
short summary says 51 and above at factor 5. Its open-ended ranges
also obscure later jumps for large, orbital and Area 42. The last
volcano step is at 170. The split between 195 and 196 changes no
factor.[^Q4352][^Q4540][^Q5143]

## Why two tables disagree

- **Wording.** Compare 11808 Z41 with 11986 and 12918 Z52. The
  illustrative 100 at factor 4.5 becomes ambiguous in the later
  wording (*ab nach*). That example is absent from the actual
  schedules. The ordinal rows resolve the authors' examples, leaving
  the historical charging event open.[^Q4352][^Q4540][^Q5143]
- **Expansion.** The 2011 table (Z58–669) and the two preformatted
  lists (Z671 and Z87) agree entry by entry. Each has 610 records,
  605 distinct type/ordinal pairs. Small 50, large 80, orbital 110,
  Area 42 number 165 and volcano 195 each appear twice. They supply
  no extra buildings or independent observations. Across the 22
  covered thresholds, every duration agrees with base hours times
  the factor **after** T.[^Q4540][^Q5143]
- **Compression.** The August 2013 summary (Z68) gives orbital 41–80
  factor 1.8. The detailed table (Z378–402), both lists and the
  step columns give 41–65 factor 1.4, then 66–80 factor 1.8.
  Inspect the later HTML at L687–712. A real rule change cannot be
  inferred from the condensed row alone.[^Q4540][^Q5143]

## Is FP/h the production rate?

**Interpretation.** Under *Optimale Baureihenfolge* the column
behaves like added FP capacity divided by construction hours.
Small lab 1 gives 25 / 4 = 6.25 and lab 21 gives 25 / 6.4 ≈ 3.91.
It would be misleading to replace the earlier +25 with either
quotient. The heading alone does not establish a settlement interval.[^Q4540][^Q5143]

**Precision check.** Using the printed times, 85 of 610 entries
differ by more than 0.005 from the exact quotient. Orbital 41–65
gives 100 / 8.4 ≈ 11.90476 against 11.91. Area 42 numbers 51–80
give 185 / 9 ≈ 20.55556 against 20.55 and 111–140 give
185 / 13.2 ≈ 14.01515 against 14.01. No single ordinary rounding
rule to two decimals explains these values. The author mentions a
program on the discussion page. Its arithmetic remains unverified.[^Q4540][^Q5143]

The author assumes common multiplicative research and building
modifiers and acknowledges technology limits. A common positive
multiplier preserves ratios' ordering. This alone proves no optimum
with different planets, competing resources, parallel queues or a
deadline. Compare [local output modifiers](../mechanics/research-output.md).[^Q4540][^Q5143]

**Unsettled cases.** With 19 small labs and [simultaneous orders on two
colonies](../mechanics/building-unlocks.md#two-colonies-competing-for-number-20), a completed-only count could quote both as number 20.
Reservation could separate 20 and 21. Compare the quotes, debits and
durations again at start, after cancelling either order, after reversed
completion order and after losing or disabling one lab. The general
production example starts a mine at completion. It cannot settle
which labs count before then, whether destruction reduces the count
or whether existing orders are repriced.[^Q4881][^Q3147][^Q5143]

[Research progress](../mechanics/research.md) · [Technology costs](../mechanics/research-penalty.md)

<!-- icewars:links -->

[IceWars](../README.md) › [Analyses](README.md)

**Referenced by**

- [Area 42 (unterirdischer Forschungskomplex)](../buildings/area-42-unterirdischer-forschungskomplex.md)
- [Buddler, Fleeter and the financing of research](../scenarios/alliance-support.md)
- [Building prerequisites, unlocks and limits](../mechanics/building-unlocks.md)
- [FAQ and Kleine Hilfen as evidence for player actions](player-help.md)
- [Forschung, progress and unlocks](../mechanics/research.md)
- [Forschungsmodifikator and research gates](../mechanics/research-output.md)
- [Geheimes Vulkanlabor](../buildings/geheimes-vulkanlabor.md)
- [Großes Forschungslabor](../buildings/grosses-forschungslabor.md)
- [Kleines Forschungslabor](../buildings/kleines-forschungslabor.md)
- [Müllentsorgung in einem Vulkan](../research/muellentsorgung-in-einem-vulkan.md)
- [Orbitaler Forschungskomplex](../buildings/orbitaler-forschungskomplex.md)
- [Pushen, late entry and Raumstation deliveries](../scenarios/research-support.md)
- [Rundenlänge and the two alien chronicles](../history/round-history.md)
- [semiintelligente KI-Technik](../research/semiintelligente-ki-technik.md)
- [Wir brauchen bessere Forscher](../research/wir-brauchen-bessere-forscher.md)
- [Zero G Forschung](../research/zero-g-forschung.md)

<!-- /icewars:links -->

[^Q4352]: [Q4352](../sources.csv) Z1-3, Z4-10, Z11-18, Z19-27, Z28-34, Z35-42, L80-137
[^Q4540]: [Q4540](../sources.csv) Z1-11, Z12-26, Z27-50, Z51-57, Z58-182, Z183-212, Z213-292, Z293-322, Z323-377, Z378-402, Z403-417, Z418-527, Z528-582, Z583-632, Z633-669, Z671, L92-146, L153-1992, L1994-2607
[^Q5143]: [Q5143](../sources.csv) Z1-11, Z12-18, Z19-26, Z27-35, Z36-43, Z44-50, Z51-57, Z58-67, Z68, Z69-79, Z80-85, Z87, L70-154, L161-364, L366-686, L687-712, L713-979
[^Q3147]: [Q3147](../sources.csv) Z35-39, L127
[^Q3833]: [Q3833](../sources.csv) Z38-39
[^Q2877]: [Q2877](../sources.csv) Z1-2
[^Q2477]: [Q2477](../sources.csv) Z1-15, L84
[^Q2481]: [Q2481](../sources.csv) Z1-15
[^Q2497]: [Q2497](../sources.csv) Z1-15
[^Q2782]: [Q2782](../sources.csv) Z1-16, L61-84
[^Q3470]: [Q3470](../sources.csv) Z1-14, L77-100
[^Q3821]: [Q3821](../sources.csv) Z1-14
[^Q5193]: [Q5193](../sources.csv) Z22-23
[^Q3902]: [Q3902](../sources.csv) Z1
[^Q4377]: [Q4377](../sources.csv) Z1
[^Q3899]: [Q3899](../sources.csv) Z1
[^Q4383]: [Q4383](../sources.csv) Z1
[^Q4378]: [Q4378](../sources.csv) Z1
[^Q4064]: [Q4064](../sources.csv) Z1
[^Q4380]: [Q4380](../sources.csv) Z1
[^Q2952]: [Q2952](../sources.csv) Z1-2
[^Q4382]: [Q4382](../sources.csv) Z1-2
[^Q4881]: [Q4881](../sources.csv) Z16
