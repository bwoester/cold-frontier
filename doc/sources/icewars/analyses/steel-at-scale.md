---
type: historical-analysis
title: Small or large steelworks?
sources:
  - id: Q3882
    resource: ../sources.csv
    x-cf-aspects: [buildings, mechanics, resources, research]
  - id: Q3978
    resource: ../sources.csv
    x-cf-aspects: [buildings, mechanics]
  - id: Q2894
    resource: ../sources.csv
    x-cf-aspects: [buildings, mechanics]
---
# Small or large steelworks?

**Which layout uses less power for the same steel output?** Compare
one hour at full settings, 100% deposits and no modifiers. Use the
two larger rows of the same production list (revision 11338).
Assume the buildings already exist.[^Q3882]

## One hour with the larger buildings

<!-- icewars:calculation -->

1. 2 × [Große Eisenmine](../buildings/grosse-eisenmine.md) supply 2 × 80 = **160 Eisen**.
2. One [Großes Stahlwerk](../buildings/grosses-stahlwerk.md) uses all 160 Eisen to make **80 Stahl**.
3. Extraction and conversion together cost 2 × 5 + 80 = **90 Energie**.

Match **80 Stahl/h** with 4 × 20 Stahl/h from the [small chain](../scenarios/iron-and-steel.md).
That costs 4 × 22 = **88 Energie/h** against **90 Energie/h** for the large chain.
The small chains save **2 Energie/h**.

<!-- /icewars:calculation -->

## What the saving leaves out

The difference comes from extraction. The works use the same energy
per unit. Yet each large mine lists half the workforce of a small mine. The staffing descriptions come from separate edits. With
no reliable workforce for the works, a total labour comparison would
go beyond the evidence.[^Q3882][^Q3978][^Q2894]

Construction time, available technology and [which mine qualifies](../mechanics/steelworks.md)
can change the choice. This comparison alone cannot recommend a build order.

<!-- icewars:links -->

[IceWars](../README.md) › [Analyses](README.md)

**Referenced by**

- [Reading the Liste von Förderungsgebäuden](../production-buildings.md)

<!-- /icewars:links -->

[^Q3882]: [Q3882](../sources.csv) Z2-4, Z25-27, Z34-35
[^Q3978]: [Q3978](../sources.csv) Z5
[^Q2894]: [Q2894](../sources.csv) Z14
