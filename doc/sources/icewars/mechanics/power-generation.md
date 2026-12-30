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
  - id: Q4196
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4393
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q5305
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3572
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q5306
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q5291
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4318
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q2508
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3882
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
---
# Stromerzeugung and the limits of each Kraftwerk

Read the [production tables](../analyses/production-buildings.md) alongside the
individual accounts. A plant can depend on the very factories it powers.
[Test the starting conditions](../scenarios/cold-start.md).

## What could supply the first energy?

The automatic [Koloniezentrale](../buildings/koloniezentrale.md) contributes some power.
The founding account gives storage limits and distinguishes ship equipment,
but gives no rate for the centre. Unpacking an imperial energy crate adds
1,000 energy once. Either source could change the first payment.[^Q5305][^Q3572]

Separate [placing an order](construction-orders.md) from running a plant.
The queue account charges materials on selection, even for the waiting
order, and describes a possible 10% surcharge on cost and time.
Production and operating costs begin on completion. A menu quote alone
cannot establish a base price, a permanent staff assignment or an
extra ignition charge.[^Q5306][^Q5291]

## Which inputs can change another production line?

**Staff and scale.** The articles on [Kleine Chemiefabrik](../buildings/kleine-chemiefabrik.md),
[Große Chemiefabrik](../buildings/grosse-chemiefabrik.md) and [Kleiner chemischer Fabrikkomplex](../buildings/kleiner-chemischer-fabrikkomplex.md)
describe increasing production. The list rates give the factor
of four between large and small factories. The large factory employs
half as many people as one small factory. Compare [equal output](../analyses/production-buildings.md#which-producers-could-replace-each-other)
before scaling the power bill. No part-staffed yield follows.[^Q4113][^Q3973][^Q3977][^Q3997]

**Power can feed its own inputs.** Compare these hourly examples from
the generation rows (Z15–23), grouped by technology.[^Q4113]

- [Solarplatten](../buildings/solarplatten.md), [Kraftwerk (Solar)](../buildings/kraftwerk-solar.md) and [Kraftwerk (Solar) (orbital)](../buildings/kraftwerk-solar-orbital.md) offer paths without reported running costs.[^Q2786][^Q3967][^Q4020][^Q4113]
- [Kraftwerk (Verbrennung)](../buildings/kraftwerk-verbrennung.md) and [Kraftwerk (Atom)](../buildings/kraftwerk-atom.md) consume chemicals and reduce satisfaction. The latter also draws water.[^Q3999][^Q3974][^Q4113]
- Compare the joint outputs of [Kraftwerk (Brennstoffzellen)](../buildings/kraftwerk-brennstoffzellen.md) with [Kraftwerk (Fusionsreaktor)](../buildings/kraftwerk-fusionsreaktor.md).[^Q4006][^Q4113]
- [Fernwärmekraftwerk](../buildings/fernwaermekraftwerk.md) and [Kraftwerk (Fernwärmekomplex)](../buildings/kraftwerk-fernwaermekomplex.md) depend on the water supply. The complex adds chemicals.[^Q4113]

Read *spl*, *skw* and *oskw* as panels, ground solar and orbital solar.
The same list uses *vkw*, *akw* and *bkw* for combustion, nuclear and
fuel cells. The demolition example uses *Verbrennungskraftwerk*.
Check the [date of *fkw*](../analyses/player-shorthand.md#which-fuel-did-fkw-need)
before inferring a fuel.[^Q4196][^Q4393]

## Which plant can run here?

Revision 9425 points the building names to edit forms. In 11338 the
rows link to articles. The research link goes to *Forschung* and the
feature link to *Besonderheiten*. Read the specific requirement from
the text beside the link. A construction prerequisite alone cannot
establish an ongoing research cost or a shutdown condition.[^Q2508][^Q3882]

Separate the price warning after panel ten from the orbital plant limit. [Sonnenschein ohh du mein Sonnenschein](../genetics/sonnen.md) changes the latter, with no stated change to output per plant. The option appears in October 2005 and in revision 12916 in the [final round window](research-penalty.md#how-strong-is-the-dating).[^Q2786][^Q3477][^Q5252][^Q4113][^Q1045][^Q5179]

One player prefers solar to unpopular combustion and nuclear plants.
The *[Zufriedenheit](../resources/zufriedenheit.md)* table confirms both penalties. Their
[timing and response to fuel loss](strikes.md#does-a-plant-change-the-level-or-the-hourly-trend) remain open. The extraction and conversion bonuses
in *Genetik* and *Staatsform* could change fuel supply. No direct
generator multiplier, throttle, staffing rule or own power draw
appears in these rows.[^Q2941][^Q2790][^Q5179][^Q4126][^Q4113]

The [Instabiler Kern](../features/instabiler-kern.md) requirement distinguishes the complex from ordinary district heating. The feature halves research on that planet. This is a site effect.
There is no stated reduction in electricity per plant or evidence that a
second complex would halve research again.[^Q4318]

<!-- icewars:links -->

[IceWars](../README.md) › [Mechanics](README.md)

**Referenced by**

- [Abkürzungsfimmel and the meaning of player reports](../analyses/player-shorthand.md)
- [Alternative Energiekonzepte](../research/alternative-energiekonzepte.md)
- [Atomkraft](../research/atomkraft.md)
- [chemische Reaktionen](../research/chemische-reaktionen.md)
- [chemische Ungezieferbekämpfung](../research/chemische-ungezieferbekaempfung.md)
- [Energie](../resources/energie.md)
- [Fernwärmekraftwerk](../buildings/fernwaermekraftwerk.md)
- [Fusionstechnologie](../research/fusionstechnologie.md)
- [Große Chemiefabrik](../buildings/grosse-chemiefabrik.md)
- [Heißer öhm hust Rauch](../research/heisser-oehm-hust-rauch.md)
- [Instabiler Kern](../features/instabiler-kern.md)
- [Kleine Chemiefabrik](../buildings/kleine-chemiefabrik.md)
- [Kleiner chemischer Fabrikkomplex](../buildings/kleiner-chemischer-fabrikkomplex.md)
- [Kraftwerk (Atom)](../buildings/kraftwerk-atom.md)
- [Kraftwerk (Brennstoffzellen)](../buildings/kraftwerk-brennstoffzellen.md)
- [Kraftwerk (Fernwärmekomplex)](../buildings/kraftwerk-fernwaermekomplex.md)
- [Kraftwerk (Fusionsreaktor)](../buildings/kraftwerk-fusionsreaktor.md)
- [Kraftwerk (Solar)](../buildings/kraftwerk-solar.md)
- [Kraftwerk (Solar) (orbital)](../buildings/kraftwerk-solar-orbital.md)
- [Kraftwerk (Verbrennung)](../buildings/kraftwerk-verbrennung.md)
- [Mikrowelle](../research/mikrowelle.md)
- [Reading the Liste von Förderungsgebäuden](../analyses/production-buildings.md)
- [Solarplatten](../buildings/solarplatten.md)
- [Starting a colony without power or fuel](../scenarios/cold-start.md)
- [Verbesserte Nutzung der Solarenergie](../research/verbesserte-nutzung-der-solarenergie.md)
- [Verbrennungstechnik](../research/verbrennungstechnik.md)
- [wir brauchen Extra-Käse](../research/wir-brauchen-extra-kaese.md)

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
[^Q2790]: [Q2790](../sources.csv) Z25-28, Z35
[^Q2941]: [Q2941](../sources.csv) Z10-11, Z15, Z19
[^Q1045]: [Q1045](../sources.csv) Z53-54
[^Q5179]: [Q5179](../sources.csv) Z125-126, Z132-139
[^Q4126]: [Q4126](../sources.csv) Z9-14
[^Q5252]: [Q5252](../sources.csv) Z35-37, Z84-88, Z103-105
[^Q4196]: [Q4196](../sources.csv) Z15, Z26, Z40-41, Z45, Z98, Z109, Z111, Z126
[^Q4393]: [Q4393](../sources.csv) Z8-14
[^Q5305]: [Q5305](../sources.csv) Z27-32
[^Q3572]: [Q3572](../sources.csv) Z2-8
[^Q5306]: [Q5306](../sources.csv) Z12-17, Z39-44
[^Q5291]: [Q5291](../sources.csv) Z16
[^Q4318]: [Q4318](../sources.csv) Z2-9
[^Q2508]: [Q2508](../sources.csv) Z2, Z12-18, Z27-28
[^Q3882]: [Q3882](../sources.csv) Z2, Z15-23, Z34-35
