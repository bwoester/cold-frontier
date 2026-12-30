---
type: historical-mechanic
title: Which mine unlocks a steelworks?
sources:
  - id: Q2894
    resource: ../sources.csv
    x-cf-aspects: [buildings, mechanics]
  - id: Q3978
    resource: ../sources.csv
    x-cf-aspects: [buildings, mechanics, research]
  - id: Q3882
    resource: ../sources.csv
    x-cf-aspects: [buildings, mechanics, resources, research]
  - id: Q2999
    resource: ../sources.csv
    x-cf-aspects: [buildings, mechanics]
  - id: Q3936
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3263
    resource: ../sources.csv
    x-cf-aspects: [buildings, mechanics]
  - id: Q4103
    resource: ../sources.csv
    x-cf-aspects: [buildings, research]
  - id: Q3984
    resource: ../sources.csv
    x-cf-aspects: [buildings, mechanics]
  - id: Q5140
    resource: ../sources.csv
    x-cf-aspects: [buildings, mechanics]
  - id: Q5143
    resource: ../sources.csv
    x-cf-aspects: [buildings, mechanics]
  - id: Q4498
    resource: ../sources.csv
    x-cf-aspects: [buildings, mechanics]
---
# Which mine unlocks a steelworks?

Suppose a colony has built only the [Große Eisenmine](../buildings/grosse-eisenmine.md).
Could the player now order a [Kleines Stahlwerk](../buildings/kleines-stahlwerk.md)?
**Unresolved.** Enough iron to operate the works is no proof of permission to build it.

## Which prerequisite counts?

- **A specific tier.** The [Kleine Eisenmine](../buildings/kleine-eisenmine.md)
  article (revision 10325) explicitly names itself as required for both
  works and says nothing about the complex. The large mine article
  requires [Robotik](../research/robotik.md) for its own construction
  and gives no substitution rule.[^Q2894][^Q3978]
- **A building class.** *Liste von Förderungsgebäuden* (11338) asks for
  *Eisenmine* on both rows. Only the [large works](../buildings/grosses-stahlwerk.md)
  adds [VV4A](../research/vv4a.md). A generic label might allow either tier
  or simply abbreviate the specific one.[^Q3882]

The [steel complex](../buildings/kleiner-stahlkomplex.md) also lists
*Eisenmine*. Both
rolling mills require *Stahlwerk* without a size. All three layouts
of its definition (9282) describe a class by function, just as
*Eisenmine* names a class of extractors.[^Q3882][^Q2999][^Q3936][^Q3263][^Q3984][^Q5140]

**What about the next unlock?** *Forschung* gives the sequence
Eisenmine → Stahlwerk → Forschungslabor. The FAQ puts both prerequisites
on the planet building the lab. For the [small](../buildings/kleines-forschungslabor.md)
and [large](../buildings/grosses-forschungslabor.md) labs the list links
the small works but qualifies it with *Gruppe*. That label leaves
substitution open. It cannot settle the rolling mills' gate or whether
an installed mill can run on imported steel alone.[^Q4103][^Q4498][^Q5143][^Q3882]

## Check the evidence

Compare **Q2894 Z16** (the mine's own description) with **Q3882 Z25–27**
(the two rows under their headings). Search for each Q in
[sources.csv](../sources.csv). Copy its **content** key into
[review.csv](../review.csv) and compare the mechanics and buildings
columns. The [reading guide](../README.md#follow-the-evidence) explains
how to find the passage. These edits give no common effective round.

A dated build menu or report from a colony that **never** had a small
mine could distinguish the readings. Losing a small mine after building
it would also leave the question of prior ownership open.

<!-- icewars:links -->

[IceWars](../README.md) › [Mechanics](README.md)

**Referenced by**

- [Area 42 (unterirdischer Forschungskomplex)](../buildings/area-42-unterirdischer-forschungskomplex.md)
- [Building prerequisites, unlocks and limits](building-unlocks.md)
- [Energiemangel and other supply failures](shortages.md)
- [From Eisen to Stahl](../scenarios/iron-and-steel.md)
- [Geheimes Vulkanlabor](../buildings/geheimes-vulkanlabor.md)
- [Große Eisenmine](../buildings/grosse-eisenmine.md)
- [Großes Forschungslabor](../buildings/grosses-forschungslabor.md)
- [Großes Stahlwerk](../buildings/grosses-stahlwerk.md)
- [Großes VV4A-Walzwerk](../buildings/grosses-vv4a-walzwerk.md)
- [Größe macht doch was aus](../research/groesse-macht-doch-was-aus.md)
- [Kleine Eisenmine](../buildings/kleine-eisenmine.md)
- [Kleiner Stahlkomplex](../buildings/kleiner-stahlkomplex.md)
- [Kleines Forschungslabor](../buildings/kleines-forschungslabor.md)
- [Kleines Stahlwerk](../buildings/kleines-stahlwerk.md)
- [Orbitaler Forschungskomplex](../buildings/orbitaler-forschungskomplex.md)
- [Reading the Liste von Förderungsgebäuden](../analyses/production-buildings.md)
- [Robotik](../research/robotik.md)
- [Small or large steelworks?](../analyses/steel-at-scale.md)
- [Stahl](../resources/stahl.md)
- [VV4A-Walzwerk](../buildings/walzwerk.md)

<!-- /icewars:links -->

[^Q2894]: [Q2894](../sources.csv) Z16
[^Q3978]: [Q3978](../sources.csv) Z6-8
[^Q3882]: [Q3882](../sources.csv) Z25-30
[^Q2999]: [Q2999](../sources.csv) Z1
[^Q3936]: [Q3936](../sources.csv) Z1
[^Q3263]: [Q3263](../sources.csv) Z1
[^Q4103]: [Q4103](../sources.csv) Z1-5
[^Q3984]: [Q3984](../sources.csv) Z1
[^Q5140]: [Q5140](../sources.csv) Z1
[^Q5143]: [Q5143](../sources.csv) Z11-12, Z19-20
[^Q4498]: [Q4498](../sources.csv) Z23-24
