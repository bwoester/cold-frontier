---
type: historical-building
title: Mondbergwerk
sources:
  - id: Q0428
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q1948
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q2430
    resource: ../sources.csv
    x-cf-aspects: [buildings, mechanics]
  - id: Q2535
    resource: ../sources.csv
    x-cf-aspects: [buildings, mechanics]
  - id: Q4025
    resource: ../sources.csv
    x-cf-aspects: [buildings, mechanics]
  - id: Q2941
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q2473
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q2508
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3882
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4113
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q5141
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4283
    resource: ../sources.csv
    x-cf-aspects: [buildings, mechanics]
  - id: Q5107
    resource: ../sources.csv
    x-cf-aspects: [buildings, mechanics]
  - id: Q2490
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3285
    resource: ../sources.csv
    x-cf-aspects: [buildings, mechanics]
---
# Mondbergwerk

**Access.** The player needs a [moon](../features/mond.md) of their own, prerequisite
research and buildings, then must build the mine there. A foreign
moon is explicitly excluded. Output depends on the planet's
extraction values.[^Q0428][^Q1948] Up to ten mines fit on a moon.
The products reach the planet without a pickup flight. The writer
jokes about power cables to explain why the moon needs no reactor
of its own. No transmission loss is quantified.[^Q2430][^Q2535][^Q4025]

**Construction.** The guide writer went
from a launch pad to mining research and found the mines expensive
in [steel](../resources/stahl.md). That sequence cannot identify the mandatory buildings
or a bill of materials. Neither the account nor the list row gives
a crew size for the mine.[^Q2941][^Q4113]

**When could you build it?** The tables name *[extraterrestrischer Bergbau](../research/extraterrestrischer-bergbau.md)*
and give three hours to build. The row first appears here in 8869.
It lacks a limit there and in 8934. Revision 9425 specifies ten.
Both layouts of 11652 explicitly require *Mond*. The earlier omissions
do not establish unrestricted access.[^Q2473][^Q2490][^Q2508][^Q3882][^Q4113][^Q5141]

**What to budget.** The figures stay the same as the
[reference conditions](../analyses/production-buildings.md#which-differences-survived-the-redirect)
become more precise. Only from 8934 does the list specify 30% for ice.
At 100% [iron](../resources/eisen.md) and [chemicals](../resources/chemische-elemente.md), 30% [ice](../resources/eis.md) and
no genetic or government adjustment, one mine supplies **40 Eisen,
40 Chemie and 23 Eis together per hour** for 20 [Energie](../resources/energie.md)/h.
That is one expense for all three products. The row gives no separate
controls or energy figures for idle or part-loaded work.[^Q2473][^Q2490][^Q2508][^Q3882][^Q4113][^Q5141]

**Where the ice comes from.** The 2006 *Mondbergwerk* edit describes
continuing production. Revision 8868 already charges extracted
ice to the planet's [ice density](../mechanics/ice-extraction.md#a-floor-on-decline).
Both layouts of 10253 retain the statement.
The 2011 edit adds uncertainty about why, while retaining the effect.
Automatic delivery can still coincide with declining yield. The
accounts give no corresponding lunar depletion rule for iron or
chemicals.[^Q2430][^Q2535][^Q3285][^Q4025][^Q4283][^Q5107]

**If only the ice store fills.** An unchanged ice balance would fit
both a stop and continued extraction with loss. To tell them apart,
check the [other stocks and energy use](../mechanics/storage.md#what-would-distinguish-a-stop-from-waste)
and compare ice density above its floor. The [full remote base](../mechanics/robot-mining.md)
and the [power shortage affecting other mines](../mechanics/shortages.md#which-output-was-halved)
leave the lunar response open.[^Q4113][^Q5107]

**Context** · [Reading the Liste von Förderungsgebäuden](../analyses/production-buildings.md)

<!-- icewars:links -->

[IceWars](../README.md) › [Buildings](README.md)

**Referenced by**

- [Eisabbau and changing Eisdichte](../mechanics/ice-extraction.md)
- [extraterrestrischer Bergbau](../research/extraterrestrischer-bergbau.md)
- [Mond](../features/mond.md)
- [Reading the Liste von Förderungsgebäuden](../analyses/production-buildings.md)

<!-- /icewars:links -->

[^Q0428]: [Q0428](../sources.csv) Z11-18
[^Q1948]: [Q1948](../sources.csv) Z11-20
[^Q2430]: [Q2430](../sources.csv) Z3-12
[^Q2535]: [Q2535](../sources.csv) Z3-13, L71
[^Q4025]: [Q4025](../sources.csv) Z3-13
[^Q2941]: [Q2941](../sources.csv) Z15
[^Q2473]: [Q2473](../sources.csv) Z2, Z10, Z26-27
[^Q2508]: [Q2508](../sources.csv) Z2, Z10, Z27-28
[^Q3882]: [Q3882](../sources.csv) Z2, Z13, Z34-35
[^Q4113]: [Q4113](../sources.csv) Z2, Z13, Z34-35
[^Q5141]: [Q5141](../sources.csv) Z2, Z13, Z34-35
[^Q4283]: [Q4283](../sources.csv) Z3-13
[^Q5107]: [Q5107](../sources.csv) Z3-13, L66
[^Q2490]: [Q2490](../sources.csv) Z2, Z10, Z27
[^Q3285]: [Q3285](../sources.csv) Z3-13
