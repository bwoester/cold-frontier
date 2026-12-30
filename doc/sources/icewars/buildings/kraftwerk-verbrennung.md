---
type: historical-building
title: Kraftwerk (Verbrennung)
sources:
  - id: Q3999
    resource: ../sources.csv
    x-cf-aspects: [buildings, mechanics]
  - id: Q4113
    resource: ../sources.csv
    x-cf-aspects: [buildings, mechanics]
  - id: Q2508
    resource: ../sources.csv
    x-cf-aspects: [buildings, mechanics]
  - id: Q3882
    resource: ../sources.csv
    x-cf-aspects: [buildings, mechanics]
  - id: Q2790
    resource: ../sources.csv
    x-cf-aspects: [buildings, mechanics]
---
# Kraftwerk (Verbrennung)

**Construction** · 6 h.[^Q2508][^Q3882][^Q4113]

Requires [Verbrennungstechnik](../research/verbrennungstechnik.md). At the listed rate, 60 [Chemie](../resources/chemische-elemente.md)/h
supply 200 [Energie](../resources/energie.md)/h. The building article also names a
[Zufriedenheit](../resources/zufriedenheit.md) cost without giving its timing.[^Q3999][^Q4113]

The satisfaction table gives no numerical limit on the number of these plants (*beliebig*).[^Q2790]

**Satisfaction.** The production list puts −0.1 in the hourly cost
column. The satisfaction table puts it alongside energy under effects
and lists only chemicals as an hourly cost. Whether the penalty changes
the level or the hourly trend, when it applies and what happens without
fuel remain [open](../mechanics/strikes.md#does-a-plant-change-the-level-or-the-hourly-trend).[^Q4113][^Q2790]

**Context** · [Stromerzeugung and the limits of each Kraftwerk](../mechanics/power-generation.md)

<!-- icewars:links -->

[IceWars](../README.md) › [Buildings](README.md)

**Referenced by**

- [Starting a colony without power or fuel](../scenarios/cold-start.md)
- [Stromerzeugung and the limits of each Kraftwerk](../mechanics/power-generation.md)
- [Verbrennungstechnik](../research/verbrennungstechnik.md)
- [Zufriedenheit, Streik and Aufstände](../mechanics/strikes.md)

<!-- /icewars:links -->

[^Q3999]: [Q3999](../sources.csv) Z1
[^Q4113]: [Q4113](../sources.csv) Z2, Z18, Z34-35
[^Q2508]: [Q2508](../sources.csv) Z2, Z15, Z27-28
[^Q3882]: [Q3882](../sources.csv) Z2, Z18, Z34-35
[^Q2790]: [Q2790](../sources.csv) Z25-28, Z35
