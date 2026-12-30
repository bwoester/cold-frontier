---
type: historical-building
title: Kleines Stahlwerk
sources:
  - id: Q3656
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3254
    resource: ../sources.csv
    x-cf-aspects: [buildings, mechanics, resources, society, balancing]
  - id: Q3882
    resource: ../sources.csv
    x-cf-aspects: [buildings, mechanics, resources, research]
  - id: Q3878
    resource: ../sources.csv
    x-cf-aspects: [buildings, mechanics]
  - id: Q3929
    resource: ../sources.csv
    x-cf-aspects: [buildings, mechanics]
  - id: Q4374
    resource: ../sources.csv
    x-cf-aspects: [buildings, mechanics]
  - id: Q5139
    resource: ../sources.csv
    x-cf-aspects: [buildings, mechanics]
  - id: Q1424
    resource: ../sources.csv
    x-cf-aspects: [buildings, resources]
  - id: Q2508
    resource: ../sources.csv
    x-cf-aspects: [buildings, mechanics]
  - id: Q4113
    resource: ../sources.csv
    x-cf-aspects: [buildings, mechanics]
---
# Kleines Stahlwerk

The smallest steelworks (*klst*) turns [Eisen](../resources/eisen.md)
into [Stahl](../resources/stahl.md). The overview requires an *Eisenmine*
and lists no research. [Which mine counts?](../mechanics/steelworks.md#which-prerequisite-counts)[^Q3656][^Q3254][^Q3882]

## Building and operation

**Construction** · Allow three hours according to the overview. The individual
article (10307) gives neither construction terms nor the amount of iron
needed to operate.[^Q2508][^Q3882][^Q4113][^Q3254]

**Per hour** 20 Stahl for 40 Eisen and 20 Energie.[^Q3882]

The [Energie](../resources/energie.md) cost already includes conversion
at the listed setting. All five layouts agree on the output before
bonuses. Link paths and wrappers vary. Q3929 lacks an edit time.
The article names Genetik and Staatsform
without specifying the amounts or stacking order. Compare [the throughput
example](../mechanics/conversion.md#faster-conversion-or-cheaper-units).[^Q3254][^Q3878][^Q3929][^Q4374][^Q5139][^Q3882]

## Is the opening price known?

*Die ersten Stunden* records 150 Eisen, 50 Stahl, 50 Energie, a deduction
of 10 labelled *Fab* and three hours for an unqualified *Stahlwerk*.
The guide says this opens the Forschungslabor. The timing
and starting context suggest the small tier. This attribution is an inference. Neither the abbreviation
nor a link settles the exact price or staffing.[^Q1424][^Q3882]

<!-- icewars:links -->

[IceWars](../README.md) › [Buildings](README.md)

**Referenced by**

- [Bauen and the Bauschleife](../mechanics/construction-orders.md)
- [Baufreiminuten](../mechanics/construction-minutes.md)
- [Baufreiminuten balance](../resources/baufreiminuten-balance.md)
- [Building prerequisites, unlocks and limits](../mechanics/building-unlocks.md)
- [From Eisen to Stahl](../scenarios/iron-and-steel.md)
- [Großes Forschungslabor](grosses-forschungslabor.md)
- [Kleine Eisenmine](kleine-eisenmine.md)
- [Kleines Forschungslabor](kleines-forschungslabor.md)
- [Reading the Liste von Förderungsgebäuden](../analyses/production-buildings.md)
- [Umwandlung from input to output](../mechanics/conversion.md)
- [Which mine unlocks a steelworks?](../mechanics/steelworks.md)

<!-- /icewars:links -->

[^Q3656]: [Q3656](../sources.csv) Z66
[^Q3254]: [Q3254](../sources.csv) Z1
[^Q3882]: [Q3882](../sources.csv) Z25-27, Z34-35
[^Q3878]: [Q3878](../sources.csv) Z1
[^Q3929]: [Q3929](../sources.csv) Z1
[^Q4374]: [Q4374](../sources.csv) Z1
[^Q5139]: [Q5139](../sources.csv) Z1
[^Q1424]: [Q1424](../sources.csv) Z12-13
[^Q2508]: [Q2508](../sources.csv) Z20, Z21, Z27-28
[^Q4113]: [Q4113](../sources.csv) Z25, Z26, Z34-35
