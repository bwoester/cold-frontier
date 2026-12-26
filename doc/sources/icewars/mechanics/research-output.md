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

- **Local output.** *[Instabiler Kern](../features/instabiler-kern.md)* gives a factor of 0.5. The
  later description also makes this feature a condition for one
  district heating complex. The *[Planetarer Ring](../features/planetarer-ring.md)* texts separately
  halve the performance of research facilities on that planet.
  The story about distracted scientists supplies no random failure
  rate. Whether both features can coincide and how modifiers combine
  remain open.[^Q0504][^Q2849][^Q0508][^Q1096][^Q1941][^Q2851][^Q4034][^Q4216]
- **Government.** The early *Staatsform* gives democracy a 15%
  research bonus. It mentions enslaved people becoming residents
  there and specifically excludes their conversion to FP under
  dictatorship. This is a lead for an older mechanic with no
  exchange rate here. Later texts give *[Demokratie](../governments/demokratie.md)* +15% research,
  −10% construction time and −15% construction costs for research
  buildings. The later account calls the choice permanent. It does
  not say that a shorter build also discounts a topic.[^Q0118][^Q0252][^Q4126]
- **Construction.** In *Genetik*, *[Baugruppe Resorasch](../genetics/baugruppe-resorasch.md)* costs five
  points after *[Der Lehrling von Ikea](../genetics/der-lehrling-von-ikea.md)* and extends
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

The [two special-building lists](building-unlocks.md) mark *[Imperiale Steuerbehörde](../buildings/imperiale-steuerbehoerde.md)*,
*[Kontrollzentrum mit Startrampe](../buildings/kontrollzentrum-mit-startrampe.md)*, *planetarer Supercomputer*,
*[Quantencomputer](../buildings/quantencomputer.md)* and *[Universität](../buildings/universitaet.md)* as gates. They include
*interstellarer Bibokomplex* without that mark. The tax authority
article requires it for the next stage but gives no stage number.
Two category snapshots differ by the generic *Forschungslabor*
entry. Category membership alone proves neither repeatability nor
a prerequisite.[^Q1884][^Q3206][^Q3274][^Q3901][^Q4334]

- **Universität.** The staffing joke does not give a rate. Compare its role in the [Planetarer Supercomputer](../buildings/planetary-supercomputer.md) requirement.
- **[Interstellarer Bibokomplex](../buildings/interstellarer-bibokomplex.md).** The wordplay leaves the scope of the bonus open.
- **Quantencomputer.** Follow the change from a local bonus claim to an explicit Evo gate.

[Lab construction](../analyses/research-laboratories.md) · [Technology costs](research-penalty.md)

<!-- icewars:links -->

[IceWars](../README.md) › [Mechanics](README.md)

**Referenced by**

- [Forschung, progress and unlocks](research.md)
- [Forschungslabore and account-wide Kostensprünge](../analyses/research-laboratories.md)
- [Interstellarer Bibokomplex](../buildings/interstellarer-bibokomplex.md)
- [Planetarer Ring](../features/planetarer-ring.md)
- [Planetarer Supercomputer](../buildings/planetary-supercomputer.md)
- [Quantencomputer](../buildings/quantencomputer.md)
- [Reading a planet before committing a ship](../analyses/planet-survey.md)
- [Universität](../buildings/universitaet.md)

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
