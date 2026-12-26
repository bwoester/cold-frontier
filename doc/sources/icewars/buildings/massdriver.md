---
type: historical-building
title: Massdriver packages without a transport fleet
sources:
  - id: Q1345
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q2543
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3284
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3404
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q2908
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4280
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q5111
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3405
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3414
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4281
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4786
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4723
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
---
# Massdriver packages without a transport fleet

A *Massdriver* sends goods to another world, including another
player's, without exposing a ship. No hull, passenger seats or
return load are specified. The sender needs the building, uses
*Wirtschaft* and faces a six-hour pause after each dispatch. Even
a sitter with fleet permissions has a separate switch for this.
The account gives one capacity across both resource classes. Whether
ordinary [unit weights](../analyses/transporters.md) apply remains open.[^Q1345][^Q2543][^Q3284][^Q3404][^Q2908]

## Three ways to lose goods

1. **On launch.** The detailed building description gives a loss
   interval at each speed, separately from inaccurate aim.[^Q4280][^Q5111]
2. **In flight.** It also gives approximate miss rates per package.
   The menu calls level two more accurate and larger. It never gives
   a reliable delivery guarantee.[^Q3405][^Q3414][^Q4280]
3. **At the receiver.** The menu suggests 50% loss without a catch,
   calls for matching levels and jokes about impact damage. The
   building account instead requires at least level one, recommends
   equal or higher and describes missing the world altogether without
   a catcher. No evidence that a neighbour can spend the goods, that
   the recipient can reject a package or that a miss refunds energy.
   Do not add these percentages together.[^Q4281][^Q4786][^Q4280][^Q5111]

| Level | Ges   | Maximum TransportEinheiten | [Energie](../resources/energie.md) per 1,000 | Launch loss | Miss estimate |
| ----- | ----- | -------------------------- | -------------------------------------------- | ----------- | ------------- |
| 1     | 10000 | 750.000                    | 200                                          | 0–8%        | about 10%     |
| 2     | 18000 | 3.000.000                  | 180                                          | 2–12%       | 1–5%          |

**Check against the building figures.** If the energy rate applies to
the initial load, full launches cost 750 × 200 = 150,000 or 3,000 ×
180 = 540,000. For 1,000 homogeneous units, assuming the percentage
acts on that count, 920–1,000 or 880–980 survive launch before any
miss or catch. Greater accuracy can coexist with greater initial loss.
No fractional pricing, rounding or final storage rule is given.[^Q4280][^Q5111]

The claim of distance-independent launch cost is separate from the
reported speed advantage over [Kamel Z-98](../ships/kamel-z-98.md). Dividing 10,000 by its Sol
500 gives 20 and by Gal 4500 about 2.22. That resembles the stated
comparison, but *Ges* lacks a matching distance law and a
same-galaxy route can cross systems. A measured travel time ratio remains open.[^Q4280][^Q4723]

[Orders and receipt](../mechanics/freight.md) · [Flight through gates](../mechanics/flight.md)

<!-- icewars:links -->

[IceWars](../README.md) › [Buildings](README.md)

**Referenced by**

- [Flight time, fuel and the last chance to turn back](../mechanics/flight.md)
- [Who could see, stop or retrieve a shipment?](../mechanics/freight.md)

<!-- /icewars:links -->

[^Q1345]: [Q1345](../sources.csv) Z1-7
[^Q2543]: [Q2543](../sources.csv) Z1-8
[^Q3284]: [Q3284](../sources.csv) Z1
[^Q3404]: [Q3404](../sources.csv) Z1
[^Q2908]: [Q2908](../sources.csv) Z41-42
[^Q4280]: [Q4280](../sources.csv) Z1-10
[^Q5111]: [Q5111](../sources.csv) Z1-10
[^Q3405]: [Q3405](../sources.csv) Z1-8
[^Q3414]: [Q3414](../sources.csv) Z1-8
[^Q4281]: [Q4281](../sources.csv) Z1-8
[^Q4786]: [Q4786](../sources.csv) Z1-8
[^Q4723]: [Q4723](../sources.csv) Z6-9
