---
type: historical-mechanic
title: Stromerzeugung and the limits of each Kraftwerk
sources:
  - id: Q4113
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3973
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3977
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3997
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4006
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3974
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3999
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q2786
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3967
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4020
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3477
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3873
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3954
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q2898
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3998
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q2790
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q2941
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q1045
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q5179
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4126
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q5252
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q0504
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q1978
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q2530
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q2559
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q2849
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4037
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4214
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4318
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
---
# Stromerzeugung and the limits of each Kraftwerk

Read the [production tables](../analyses/production-buildings.md) alongside the
individual accounts. A plant can depend on the very factories it powers.
[Test the starting conditions](../scenarios/cold-start.md).

## Which inputs can change another production line?

**Staff and scale.** At 100% and without bonuses the chemical tiers
give 20, 80 and 160 Chemie for 5, 25 and 50 Energie/h. The first two
require *chemische Reaktionen* and *chemische Ungezieferbekämpfung*,
the complex *wir brauchen Extra-Käse*. Individual descriptions put
10, 5 and 25 people respectively on those lines. The larger factory
therefore claims four times the small output with half the staff.
No part-staffed yield follows.[^Q4113][^Q3973][^Q3977][^Q3997]

**Power can feed its own inputs.** Compare these hourly examples from
the generation rows (Z15–23), grouped by technology.[^Q4113]

- Solarplatten, Kraftwerk (Solar) and its orbital variant give 20,
  50 and 1,200 Energie respectively. The two plants list improved
  solar use and Mikrowelle, the latter capped at five. The short
  articles explicitly exclude running costs here.[^Q2786][^Q3967][^Q4020][^Q4113]
- Verbrennungstechnik and Atomkraft open ways to turn chemicals into
  power with listed satisfaction costs. Combustion gives 200 for 60
  Chemie and 0.1 Zufriedenheit. Nuclear gives 400 for 20 Chemie,
  5 Wasser and 0.2 Zufriedenheit.[^Q3999][^Q3974][^Q4113]
- *Alternative Energiekonzepte* leads to a fuel cell row with two
  outputs, 950 Energie **and 5 Wasser** for 150 Chemie. Fusion under
  *Fusionstechnologie* gives 6,500 Energie for 1,000 Chemie.[^Q4006][^Q4113]
- Under *Heißer öhm \*hust\* Rauch*, district heating gives 20,000
  Energie for 200 Wasser. The complex needs an *instabiler Kern*,
  allows five and lists 75,000 for 500 Wasser plus 200 Chemie.[^Q4113]

## Which plant can run here?

Both Solarplatten edits exclude running costs. *Ressourcen* warns
that panels grow expensive after the tenth. That is a price warning
about panels. The five-unit limit in the table applies to *Kraftwerk
(Solar) (orbital)*. *Genetik* describes a two-point choice,
*Sonnenschein ohh du mein Sonnenschein*, raising the orbital allowance
by five to ten per planet. This appears in October 2005 and in revision
12916 in the [final round window](research-penalty.md#how-strong-is-the-dating).
It changes the count, with no stated change to output per plant.[^Q2786][^Q3477][^Q5252][^Q4113][^Q1045][^Q5179]

One player prefers solar to unpopular combustion and nuclear plants.
The *Zufriedenheit* table confirms the two penalties. Their effect
during fuel loss is unknown. The extraction and conversion bonuses
in *Genetik* and *Staatsform* could change fuel supply. No direct
generator multiplier, throttle, staffing rule or own power draw
appears in these rows.[^Q2941][^Q2790][^Q5179][^Q4126][^Q4113]

The two *Fernwärmekraftwerk* layouts name water alone. Both
*Kraftwerk (Fernwärmekomplex)* layouts add chemicals.[^Q3873][^Q3954][^Q2898][^Q3998]
The early *Instabiler Kern* texts explain failed experiments with
earthquakes and halve the planet's research performance.[^Q0504][^Q1978]
From 8766 the feature is explicitly required for the complex, while
ordinary district heating can be built without it. The undated
version, 10128 and all three 11174 layouts preserve this distinction.
A colony exploiting the complex could therefore have reduced research
even with abundant power.[^Q2530][^Q2559][^Q2849][^Q4037][^Q4214][^Q4318]

<!-- icewars:links -->

[IceWars](../README.md) › [Mechanics](README.md)

**Referenced by**

- [Abkürzungsfimmel and the meaning of player reports](../analyses/player-shorthand.md)
- [Reading the Liste von Förderungsgebäuden](../analyses/production-buildings.md)
- [Starting a colony without power or fuel](../scenarios/cold-start.md)

<!-- /icewars:links -->

[^Q4113]: [Q4113](../sources.csv) Z2-14, Z15-23, Z24-36, L89
[^Q3973]: [Q3973](../sources.csv) Z1
[^Q3977]: [Q3977](../sources.csv) Z1
[^Q3997]: [Q3997](../sources.csv) Z1
[^Q4006]: [Q4006](../sources.csv) Z1
[^Q3974]: [Q3974](../sources.csv) Z1
[^Q3999]: [Q3999](../sources.csv) Z1
[^Q2786]: [Q2786](../sources.csv) Z1
[^Q3967]: [Q3967](../sources.csv) Z1
[^Q4020]: [Q4020](../sources.csv) Z1
[^Q3477]: [Q3477](../sources.csv) Z1
[^Q3873]: [Q3873](../sources.csv) Z1
[^Q3954]: [Q3954](../sources.csv) Z1
[^Q2898]: [Q2898](../sources.csv) Z1
[^Q3998]: [Q3998](../sources.csv) Z1
[^Q2790]: [Q2790](../sources.csv) Z27-28
[^Q2941]: [Q2941](../sources.csv) Z10-11, Z15, Z19
[^Q1045]: [Q1045](../sources.csv) Z53-54
[^Q5179]: [Q5179](../sources.csv) Z125-126, Z132-139
[^Q4126]: [Q4126](../sources.csv) Z9-14
[^Q5252]: [Q5252](../sources.csv) Z35-37, Z84-88, Z103-105
[^Q0504]: [Q0504](../sources.csv) Z2-7
[^Q1978]: [Q1978](../sources.csv) Z2-7
[^Q2530]: [Q2530](../sources.csv) Z2-9
[^Q2559]: [Q2559](../sources.csv) Z2-9
[^Q2849]: [Q2849](../sources.csv) Z2-9
[^Q4037]: [Q4037](../sources.csv) Z2-9
[^Q4214]: [Q4214](../sources.csv) Z2-9
[^Q4318]: [Q4318](../sources.csv) Z2-9
