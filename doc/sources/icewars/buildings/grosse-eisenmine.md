---
type: historical-building
title: Große Eisenmine
sources:
  - id: Q3656
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3978
    resource: ../sources.csv
    x-cf-aspects: [buildings, mechanics, resources, research]
  - id: Q2511
    resource: ../sources.csv
    x-cf-aspects: [buildings, mechanics]
  - id: Q3882
    resource: ../sources.csv
    x-cf-aspects: [buildings, mechanics, resources, research]
  - id: Q2508
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4113
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
---
# Große Eisenmine

The large mine (*grfe*) extracts [Eisen](../resources/eisen.md).
Compare it with the distinct
[Kleiner Eisenminenkomplex](kleiner-eisenminenkomplex.md) in the [production comparison](../analyses/production-buildings.md#was-the-kleiner-eisenminenkomplex-a-separate-building).[^Q3656][^Q3978]

## Building and operation

**Construction** · Research [Robotik](../research/robotik.md) and allow eight hours.
Both revisions 8601 and 10876 give the same bill of 500 Eisen,
300 [Stahl](../resources/stahl.md), 50 [Chemie](../resources/chemische-elemente.md) and 300 Energie.
Both report five employees and rule out building the mine at the start.
The Chemie link changes from *Chemie* to *Ressourcen*.[^Q2511][^Q3978][^Q2508][^Q3882][^Q4113]

**Per hour** 80 Eisen for 5 Energie.[^Q3882]

Both revisions agree on iron output and [Energie](../resources/energie.md)
consumption. The production list supplies the hourly unit and assumes
100% density with no genetic or government adjustments. A
[density example](../mechanics/ice-extraction.md) uses a different starting point.[^Q2511][^Q3978][^Q3882]

The mine's own prerequisite says nothing about [substitution at a steelworks](../mechanics/steelworks.md#which-prerequisite-counts).[^Q3978]

<!-- icewars:links -->

[IceWars](../README.md) › [Buildings](README.md)

**Referenced by**

- [Buddler and the race to 16,800 Eisen per hour](../scenarios/mining-race.md)
- [Eisabbau and changing Eisdichte](../mechanics/ice-extraction.md)
- [Kleine Eisenmine](kleine-eisenmine.md)
- [Kleiner Eisenminenkomplex](kleiner-eisenminenkomplex.md)
- [Reading the Liste von Förderungsgebäuden](../analyses/production-buildings.md)
- [Robotik](../research/robotik.md)
- [Small or large steelworks?](../analyses/steel-at-scale.md)
- [Which mine unlocks a steelworks?](../mechanics/steelworks.md)

<!-- /icewars:links -->

[^Q3656]: [Q3656](../sources.csv) Z48
[^Q3978]: [Q3978](../sources.csv) Z1-8
[^Q2511]: [Q2511](../sources.csv) Z1-8
[^Q3882]: [Q3882](../sources.csv) Z2-4, Z34-35
[^Q2508]: [Q2508](../sources.csv) Z2, Z4, Z27-28
[^Q4113]: [Q4113](../sources.csv) Z2, Z4, Z34-35
