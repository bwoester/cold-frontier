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
---
# Which mine unlocks a steelworks?

Suppose a colony has built only the [Große Eisenmine](../buildings/grosse-eisenmine.md).
Could the player now order a [Kleines Stahlwerk](../buildings/kleines-stahlwerk.md)?
**Unresolved.** Enough iron to operate the works is no proof of permission to build it.

## Which prerequisite counts?

- **A specific tier.** The [Kleine Eisenmine](../buildings/kleine-eisenmine.md)
  article (revision 10325) explicitly names itself as required for both
  works. The large mine article requires [Robotik](../research/robotik.md) for its own construction
  and gives no substitution rule.[^Q2894][^Q3978]
- **A building class.** *Liste von Förderungsgebäuden* (11338) asks for
  *Eisenmine* on both rows. Only the [large works](../buildings/grosses-stahlwerk.md)
  adds [VV4A](../research/vv4a.md). A generic label might allow either tier
  or simply abbreviate the specific one.[^Q3882]

*Eisenmine* and *Stahlwerk* have generic definitions by function. The
first extracts iron and the second turns it into steel. *Forschung* gives
the sequence Eisenmine → Stahlwerk → Forschungslabor without specifying
tiers. None of these texts resolves the ambiguity.[^Q2999][^Q3936][^Q3263][^Q4103]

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
[^Q3882]: [Q3882](../sources.csv) Z25-27
[^Q2999]: [Q2999](../sources.csv) Z1
[^Q3936]: [Q3936](../sources.csv) Z1
[^Q3263]: [Q3263](../sources.csv) Z1
[^Q4103]: [Q4103](../sources.csv) Z1-5
