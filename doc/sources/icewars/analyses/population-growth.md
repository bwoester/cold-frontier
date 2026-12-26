---
type: historical-analysis
title: Bevölkerungswachstum and the FAQ formulas
sources:
  - id: Q5067
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q0222
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q0553
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q1030
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q1222
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q2335
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q2883
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3519
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3657
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3721
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4121
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4201
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4882
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q5193
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q0074
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q1368
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q0081
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q0207
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q1672
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3430
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4159
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q5095
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q5179
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q1350
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q0513
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q1746
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4047
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4455
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
---
# Bevölkerungswachstum and the FAQ formulas

**One more resident could sharply reduce the displayed growth rate.**
*[Bevölkerung](../resources/bev.md)* says larger populations grow faster and directs readers
to the FAQ. There the rate rises within bands and drops at boundaries.
The population article also names satisfaction. None of the following
expressions contains an explicit *[Zufriedenheit](../resources/zufriedenheit.md)* term.[^Q5067][^Q0222][^Q5193]

## Four readings of the growth rule

Let P count residents, L be *Lebensbedingungen* expressed as a ratio
(100% = 1), G the stated *Gravitation* and B the additive
*Bevwachstummodifikator*. The symbols and normalization are ours.
Read each “bis” as including the upper endpoint. The table gives
divisors for the **whole** population. It reconstructs the written
rate with room and water available, without assuming when it was
recomputed, rounded or credited. The witnesses for each version
follow the table.

| FAQ edit | Rate expression             | P ≤ 1,000 | Through 10,000 | Through 100,000 | Above 100,000 |
| -------- | --------------------------- | --------- | -------------- | --------------- | ------------- |
| Dec 2004 | P / d                       | 20        | 50             | Unknown         | Unknown       |
| Feb 2005 | P / d                       | 20        | 50             | 95              | 95            |
| Jan 2008 | P × L / (d × G)             | 20        | 50             | 95              | 190           |
| May 2011 | P × L / (d × max(1, G)) + B | 20        | 50             | 100             | 200           |

- The first account prints a question mark above 10,000. The February
  text supplies 95. By June 2005 the FAQ warns that lack of housing
  can explain a fall. The two 7512 layouts preserve that caveat.[^Q0222][^Q0553][^Q1030][^Q1222][^Q2335]
- All four 10089 layouts add conditions, gravity and the fourth band.
  The introduction still highlights only two drops. Low gravity would
  help under the literal expression, which is undefined at zero.
  *Planetenmerkmale* already denied a benefit below one.[^Q2883][^Q3519][^Q3657][^Q3721][^Q0074][^Q1368]
- In 11900 and 11974 the denominator has a floor and the author
  attributes B to research, visible in *Produktionsübersicht*. The
  text still rules out growth at 0% conditions. With positive B the
  formula alone would give B there. An overriding stop, an inapplicable
  bonus or stale prose are possibilities. The FAQ identifies no
  research values or precedence rule.[^Q4121][^Q4201][^Q4882][^Q5193]

**Calculated probes.** At L = G = 1 and B = 0 the last expression gives
50 at 1,000 residents and 20.02 at 1,001. At 19,000 the 2008 reading
gives 200 and the 2011 reading 190. At 500 residents and G = 0.5
the same two readings yield 50 and 25. Compare otherwise matched
colonies on both sides of each boundary with spare housing, known
research, identical mood and sufficient water. Then change mood alone.
A growth difference could identify a missing input. The rate by itself
cannot distinguish a direct multiplier from an indirect effect.[^Q2883][^Q5193][^Q5067]

The 2011 edits predate [round XII](../mechanics/research-penalty.md#how-strong-is-the-dating).
Captures in August 2013 and March 2014 preserve 11974. They cannot
establish which expression ran in XII. A separate account remembers
paying for temporary growth through *Freibier* under the explicitly
obsolete *Deklarationen*. Keep that anecdote outside the FAQ formulas.[^Q4882][^Q5193][^Q1350]

## Planet and genetics

The early spellings *Lebensbedinungen* and *Lebensbedingungen*
describe deaths at negative conditions. Both recommend good sites,
describe stronger mood buildings and mention terraforming unsettled
worlds up to 100% and special actions.[^Q0081][^Q0207]

Revision 5224 instead gives a minimum of 0%, normal 100% and possible
values well above 200%. At zero, growth stops. The advice is to import
people regularly or improve conditions. The author still describes
terraforming **unsettled** worlds and warns beginners away from very
poor sites, leaving the timing of improvement ambiguous.[^Q1672][^Q3430][^Q4159][^Q5095]

For mood buildings the same account gives one percent effect change
per two percentage points away from 100. Its examples imply factors
1.25 at 150% and 0.80 at 60%. This is a separate relationship from
the growth rate. The late *Genetik* edit lists *[Ich will es hübsch](../genetics/ich-will-es-huebsch.md)*
for two points. The one-time home planet example goes from 200% to
250%, consistent with adding 50 percentage points. Moving the capital
after selection reportedly has no effect.[^Q5095][^Q5179]

## Sources of population outside ordinary growth

- **[Ureinwohner](../features/ureinwohner.md).** An early account describes 200 potential workers
  with their own housing, an unnamed special building and 10–40 water
  without ice or energy. Revision 8528 adds 500 ice and water capacity.
  A *Kampfbasis* gets the water and storage benefits while the people
  stay on the planet.[^Q0513][^Q1746] In 11639 the narrative still mentions
  a spring, yet the figures omit its yield and deny universal pairing
  with *[Natürliche Quelle](../features/natuerliche-quelle.md)*. Revision 11819 again lists the yield and
  specifies that water only accrues after the colony centre finishes.
  No rule settles extra taxation, drinking or the planet cap for the
  200 people.[^Q4047][^Q4455]
- The [Klonzentrum](../buildings/klonzentrum.md) command requires a building. The player’s expenditure affects a reported chance, with no established yield.

[Housing and transport](../mechanics/population.md) · [Water shortage](../mechanics/water-shortage.md) · [Satisfaction and strikes](../mechanics/strikes.md)

<!-- icewars:links -->

[IceWars](../README.md) › [Analyses](README.md)

**Referenced by**

- [Bevölkerung, housing and crews](../mechanics/population.md)
- [FAQ and Kleine Hilfen as evidence for player actions](player-help.md)
- [Klonzentrum](../buildings/klonzentrum.md)
- [Reading a planet before committing a ship](planet-survey.md)
- [What can Hauptseite tell us about play?](../history/wiki-navigation.md)
- [Zufriedenheit, Streik and Aufstände](../mechanics/strikes.md)

<!-- /icewars:links -->

[^Q5067]: [Q5067](../sources.csv) Z3-5, Z13
[^Q0222]: [Q0222](../sources.csv) Z21-26
[^Q0553]: [Q0553](../sources.csv) Z24-28
[^Q1030]: [Q1030](../sources.csv) Z31-38
[^Q1222]: [Q1222](../sources.csv) Z34-41
[^Q2335]: [Q2335](../sources.csv) Z34-41
[^Q2883]: [Q2883](../sources.csv) Z34-42
[^Q3519]: [Q3519](../sources.csv) Z34-42
[^Q3657]: [Q3657](../sources.csv) Z34-42
[^Q3721]: [Q3721](../sources.csv) Z34-42
[^Q4121]: [Q4121](../sources.csv) Z34-43
[^Q4201]: [Q4201](../sources.csv) Z34-43
[^Q4882]: [Q4882](../sources.csv) Z34-43
[^Q5193]: [Q5193](../sources.csv) Z33-42, L95-98
[^Q0074]: [Q0074](../sources.csv) Z19-23
[^Q1368]: [Q1368](../sources.csv) Z26-28
[^Q0081]: [Q0081](../sources.csv) Z1-3
[^Q0207]: [Q0207](../sources.csv) Z1-3
[^Q1672]: [Q1672](../sources.csv) Z1-15
[^Q3430]: [Q3430](../sources.csv) Z1-15
[^Q4159]: [Q4159](../sources.csv) Z1-15
[^Q5095]: [Q5095](../sources.csv) Z1-15
[^Q5179]: [Q5179](../sources.csv) Z47-52
[^Q1350]: [Q1350](../sources.csv) Z1, Z20
[^Q0513]: [Q0513](../sources.csv) Z3-12
[^Q1746]: [Q1746](../sources.csv) Z3-15
[^Q4047]: [Q4047](../sources.csv) Z3-13
[^Q4455]: [Q4455](../sources.csv) Z9-23
