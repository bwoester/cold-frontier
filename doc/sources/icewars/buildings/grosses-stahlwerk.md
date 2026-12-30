---
type: historical-building
title: Großes Stahlwerk
sources:
  - id: Q3656
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q2890
    resource: ../sources.csv
    x-cf-aspects: [buildings, mechanics, resources]
  - id: Q4019
    resource: ../sources.csv
    x-cf-aspects: [buildings, mechanics]
  - id: Q3882
    resource: ../sources.csv
    x-cf-aspects: [buildings, mechanics, resources, research]
  - id: Q2508
    resource: ../sources.csv
    x-cf-aspects: [buildings, mechanics]
  - id: Q4113
    resource: ../sources.csv
    x-cf-aspects: [buildings, mechanics]
---
# Großes Stahlwerk

The second tier (*grst*) converts [Eisen](../resources/eisen.md)
to [Stahl](../resources/stahl.md). Both article layouts describe the
same output before conversion bonuses. Both carry revision 10308.[^Q3656][^Q2890][^Q4019]

## Building and operation

**Construction** · Allow eight hours. The list requires [VV4A research](../research/vv4a.md)
and an *Eisenmine*. The [eligible mine tier](../mechanics/steelworks.md#which-prerequisite-counts)
is disputed. The row supplies no construction bill or workforce.[^Q2508][^Q3882][^Q4113]

**Per hour** 80 Stahl for 160 Eisen and 80 Energie.[^Q3882]

The listed [Energie](../resources/energie.md) cost includes conversion.
The table excludes genetic and government adjustments. Changing the
setting can change input use. Neither layout defines when the works
stops or restarts under [short supply](../mechanics/conversion.md#which-shortage).[^Q3882][^Q2890][^Q4019]

<!-- icewars:links -->

[IceWars](../README.md) › [Buildings](README.md)

**Referenced by**

- [Kleine Eisenmine](kleine-eisenmine.md)
- [Small or large steelworks?](../analyses/steel-at-scale.md)
- [Umwandlung from input to output](../mechanics/conversion.md)
- [VV4A research](../research/vv4a.md)
- [Which mine unlocks a steelworks?](../mechanics/steelworks.md)

<!-- /icewars:links -->

[^Q3656]: [Q3656](../sources.csv) Z51
[^Q2890]: [Q2890](../sources.csv) Z1
[^Q4019]: [Q4019](../sources.csv) Z1
[^Q3882]: [Q3882](../sources.csv) Z25-27, Z34-35
[^Q2508]: [Q2508](../sources.csv) Z20, Z22, Z27-28
[^Q4113]: [Q4113](../sources.csv) Z25, Z27, Z34-35
