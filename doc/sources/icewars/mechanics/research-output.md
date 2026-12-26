---
type: historical-mechanic
title: Forschungsmodifikator and research gates
sources:
  - id: Q0074
    resource: ../sources.csv
    x-cf-aspects: [mechanics, research]
  - id: Q1368
    resource: ../sources.csv
    x-cf-aspects: [mechanics, research]
  - id: Q0122
    resource: ../sources.csv
    x-cf-aspects: [mechanics, research]
  - id: Q0295
    resource: ../sources.csv
    x-cf-aspects: [mechanics, research]
  - id: Q2936
    resource: ../sources.csv
    x-cf-aspects: [mechanics, research]
  - id: Q0504
    resource: ../sources.csv
    x-cf-aspects: [mechanics, research]
  - id: Q2849
    resource: ../sources.csv
    x-cf-aspects: [mechanics, research]
  - id: Q0508
    resource: ../sources.csv
    x-cf-aspects: [mechanics, research]
  - id: Q1096
    resource: ../sources.csv
    x-cf-aspects: [mechanics, research]
  - id: Q1941
    resource: ../sources.csv
    x-cf-aspects: [mechanics, research]
  - id: Q2851
    resource: ../sources.csv
    x-cf-aspects: [mechanics, research]
  - id: Q4034
    resource: ../sources.csv
    x-cf-aspects: [mechanics, research]
  - id: Q4216
    resource: ../sources.csv
    x-cf-aspects: [mechanics, research]
  - id: Q0118
    resource: ../sources.csv
    x-cf-aspects: [mechanics, research]
  - id: Q0252
    resource: ../sources.csv
    x-cf-aspects: [mechanics, research]
  - id: Q4126
    resource: ../sources.csv
    x-cf-aspects: [mechanics, research]
  - id: Q5179
    resource: ../sources.csv
    x-cf-aspects: [mechanics, research]
  - id: Q1884
    resource: ../sources.csv
    x-cf-aspects: [mechanics, research]
  - id: Q3206
    resource: ../sources.csv
    x-cf-aspects: [mechanics, research]
  - id: Q3274
    resource: ../sources.csv
    x-cf-aspects: [mechanics, research]
  - id: Q3901
    resource: ../sources.csv
    x-cf-aspects: [history, buildings]
  - id: Q4334
    resource: ../sources.csv
    x-cf-aspects: [history, buildings]
  - id: Q0304
    resource: ../sources.csv
    x-cf-aspects: [mechanics, research]
  - id: Q0984
    resource: ../sources.csv
    x-cf-aspects: [mechanics, research]
  - id: Q1932
    resource: ../sources.csv
    x-cf-aspects: [mechanics, research]
  - id: Q3369
    resource: ../sources.csv
    x-cf-aspects: [mechanics, research]
  - id: Q4295
    resource: ../sources.csv
    x-cf-aspects: [mechanics, research]
  - id: Q5137
    resource: ../sources.csv
    x-cf-aspects: [mechanics, research]
  - id: Q2010
    resource: ../sources.csv
    x-cf-aspects: [mechanics, research]
  - id: Q3275
    resource: ../sources.csv
    x-cf-aspects: [mechanics, research]
  - id: Q3876
    resource: ../sources.csv
    x-cf-aspects: [mechanics, research]
  - id: Q3955
    resource: ../sources.csv
    x-cf-aspects: [mechanics, research]
  - id: Q4271
    resource: ../sources.csv
    x-cf-aspects: [mechanics, research]
  - id: Q1366
    resource: ../sources.csv
    x-cf-aspects: [history]
  - id: Q1581
    resource: ../sources.csv
    x-cf-aspects: [mechanics, research]
  - id: Q1879
    resource: ../sources.csv
    x-cf-aspects: [mechanics, research]
  - id: Q2667
    resource: ../sources.csv
    x-cf-aspects: [mechanics, research]
  - id: Q2678
    resource: ../sources.csv
    x-cf-aspects: [mechanics, research]
  - id: Q3887
    resource: ../sources.csv
    x-cf-aspects: [mechanics, research]
  - id: Q3960
    resource: ../sources.csv
    x-cf-aspects: [mechanics, research]
  - id: Q4217
    resource: ../sources.csv
    x-cf-aspects: [mechanics, research]
  - id: Q4343
    resource: ../sources.csv
    x-cf-aspects: [mechanics, research]
  - id: Q1386
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q1355
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3367
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
---
# Forschungsmodifikator and research gates

**A planetary display could omit part of the effect.**
*Planetenmerkmale* gives a baseline of 100 for laboratory output.
Buildings can raise it and local conditions can reduce it.
*Planeteninfo* and the later *Kolonieinfo* say the research field
includes buildings and planet features. Government and research
effects also apply but do not appear in that value. Do not copy
the neighbouring breakdown for extraction onto research.[^Q0074][^Q1368][^Q0122][^Q0295][^Q2936]

## Which quantity changes?

- **Local output.** *Instabiler Kern* gives a factor of 0.5. The
  later description also makes this feature a condition for one
  district heating complex. The *Planetarer Ring* texts separately
  halve the performance of research facilities on that planet.
  The story about distracted scientists supplies no random failure
  rate. Whether both features can coincide and how modifiers combine
  remain open.[^Q0504][^Q2849][^Q0508][^Q1096][^Q1941][^Q2851][^Q4034][^Q4216]
- **Government.** The early *Staatsform* gives democracy a 15%
  research bonus. It mentions enslaved people becoming residents
  there and specifically excludes their conversion to FP under
  dictatorship. This is a lead for an older mechanic with no
  exchange rate here. Later texts give *Demokratie* +15% research,
  −10% construction time and −15% construction costs for research
  buildings. The later account calls the choice permanent. It does
  not say that a shorter build also discounts a topic.[^Q0118][^Q0252][^Q4126]
- **Construction.** In *Genetik*, *Baugruppe Resorasch* costs five
  points after *Der Lehrling von Ikea* and extends
  [Baufreiminuten](construction-minutes.md) to research buildings.
  Compare [Forschungsfreipunkte](research.md#starting-and-finishing),
  which reduce required FP directly.[^Q5179]

**Test calculation.** At a nominal contribution of 100, a ring
alone suggests 50. A further multiplicative 15% would yield 57.5.
Adding 15 percentage points to the local percentage instead would
give 65. Compare actual topic progress with and without the government
at fixed power and price. Seeing 50 in the local field could fit
both hypotheses.[^Q0508][^Q4126][^Q2936]

## A bonus need not open a branch

The [two special-building lists](building-unlocks.md) mark *Imperiale Steuerbehörde*,
*Kontrollzentrum mit Startrampe*, *planetarer Supercomputer*,
*Quantencomputer* and *Universität* as gates. They include
*interstellarer Bibokomplex* without that mark. The tax authority
article requires it for the next stage but gives no stage number.
Two category snapshots differ by the generic *Forschungslabor*
entry. Category membership alone proves neither repeatability nor
a prerequisite.[^Q1884][^Q3206][^Q3274][^Q3901][^Q4334]

- **Universität.** The story assigns 500 people to construction.
  The five counts sum to 15 + 400 + 60 + 20 + 5 = 500.
  The later student breakdown still totals 400. The extended joke
  urges construction for research. It gives no numerical FP rate
  or continuing staff requirement. The [Planetarer Supercomputer](../buildings/planetary-supercomputer.md)
  separately needs this building and *Internet* and claims +13%.[^Q0304][^Q0984][^Q1932][^Q3369][^Q4295][^Q5137]
  *Was mache ich heute Abend* jokingly requires a university for
  an evening of play. The captured target at that date ends with
  the staffing list. Later texts ask that very question in a joke
  about *Unifragen*. Neither the question cycle nor its mention of
  round end identifies a research job, entry requirement or reward.[^Q1386][^Q0984][^Q1932][^Q3369][^Q1355][^Q3367]
- **Interstellarer Bibokomplex.** Both versions put +11% inside a
  wordplay about deciding between *Bi* and *Bo*. The references
  to first small and large labs are part of the story. No dependable
  build order, bonus scope or activation condition follows.[^Q2010][^Q3275][^Q3876][^Q3955][^Q4271]
- **Quantencomputer.** The first stub promises a future description.
  Revision 8676 gives +18%, tentatively local. Revision 8713 adds
  mandatory research access. By 9453, the author explicitly says
  reaching Evo 7 requires it. Later versions retain the claim.
  The [separate B5 chart record](../../icewars-ship-research.md#research-chains-and-buildings)
  names it for *Verstehen der Zusammenhänge*. That does not date
  the stage gate or prove it is sufficient.[^Q1366][^Q1581][^Q1879][^Q2667][^Q2678][^Q3887][^Q3960][^Q4217][^Q4343]

The latter cost blocks list 850,000 Eisen, 450,000 Stahl, 250,000
VV4A, 1,000,000 chemische Elemente, 50,000 each Eis and Wasser,
1,000,000 each Energie and Credits, 900 Bevölkerung and one day.
After the bonus a separate negative line lists 1,600 chemicals,
200 water and 8,900 energy. The line lacks a time unit. Keep it
separate from the initial price and leave the operating interval
and behaviour during an outage open.[^Q2667][^Q4217]

[Lab construction](../analyses/research-laboratories.md) · [Technology costs](research-penalty.md)

<!-- icewars:links -->

[IceWars](../README.md) › [Mechanics](README.md)

**Referenced by**

- [Forschung, progress and unlocks](research.md)
- [Forschungslabore and account-wide Kostensprünge](../analyses/research-laboratories.md)
- [Planetarer Supercomputer](../buildings/planetary-supercomputer.md)
- [Reading a planet before committing a ship](../analyses/planet-survey.md)

<!-- /icewars:links -->

[^Q0074]: [Q0074](../sources.csv) Z27-30
[^Q1368]: [Q1368](../sources.csv) Z34-37
[^Q0122]: [Q0122](../sources.csv) Z1-2
[^Q0295]: [Q0295](../sources.csv) Z1-2
[^Q2936]: [Q2936](../sources.csv) Z18-23
[^Q0504]: [Q0504](../sources.csv) Z3-7
[^Q2849]: [Q2849](../sources.csv) Z3-9
[^Q0508]: [Q0508](../sources.csv) Z6-12
[^Q1096]: [Q1096](../sources.csv) Z6-13
[^Q1941]: [Q1941](../sources.csv) Z6-13
[^Q2851]: [Q2851](../sources.csv) Z6-13
[^Q4034]: [Q4034](../sources.csv) Z6-13
[^Q4216]: [Q4216](../sources.csv) Z6-13
[^Q0118]: [Q0118](../sources.csv) Z9-14
[^Q0252]: [Q0252](../sources.csv) Z9-11
[^Q4126]: [Q4126](../sources.csv) Z5-8
[^Q5179]: [Q5179](../sources.csv) Z65-74
[^Q1884]: [Q1884](../sources.csv) Z1-2, Z14-15, Z21, Z27-28, Z33
[^Q3206]: [Q3206](../sources.csv) Z1-2, Z14-15, Z22, Z28-29, Z36
[^Q3274]: [Q3274](../sources.csv) Z1-2
[^Q3901]: [Q3901](../sources.csv) Z1-25
[^Q4334]: [Q4334](../sources.csv) Z1-28
[^Q0304]: [Q0304](../sources.csv) Z1-7
[^Q0984]: [Q0984](../sources.csv) Z1-7
[^Q1932]: [Q1932](../sources.csv) Z1-9
[^Q3369]: [Q3369](../sources.csv) Z1-9
[^Q4295]: [Q4295](../sources.csv) Z1-9
[^Q5137]: [Q5137](../sources.csv) Z1-9
[^Q2010]: [Q2010](../sources.csv) Z1-9
[^Q3275]: [Q3275](../sources.csv) Z1-8
[^Q3876]: [Q3876](../sources.csv) Z1-8
[^Q3955]: [Q3955](../sources.csv) Z1-8
[^Q4271]: [Q4271](../sources.csv) Z1-8
[^Q1366]: [Q1366](../sources.csv) Z1
[^Q1581]: [Q1581](../sources.csv) Z1-2
[^Q1879]: [Q1879](../sources.csv) Z1-2
[^Q2667]: [Q2667](../sources.csv) Z1, Z2-12, Z13-15
[^Q2678]: [Q2678](../sources.csv) Z1, Z2-12, Z13-15
[^Q3887]: [Q3887](../sources.csv) Z1, Z2-12, Z13-15
[^Q3960]: [Q3960](../sources.csv) Z1, Z2-12, Z13-15
[^Q4217]: [Q4217](../sources.csv) Z1, Z2-12, Z13-15
[^Q4343]: [Q4343](../sources.csv) Z1, Z2-12, Z13-15
[^Q1386]: [Q1386](../sources.csv) Z1-2
[^Q1355]: [Q1355](../sources.csv) Z1-3
[^Q3367]: [Q3367](../sources.csv) Z1-3
