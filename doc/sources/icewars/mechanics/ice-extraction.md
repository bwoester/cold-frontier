---
type: historical-mechanic
title: Eisabbau and changing Eisdichte
sources:
  - id: Q1347
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q2778
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3467
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q5112
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4011
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4263
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q5191
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q5252
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3386
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q0516
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4491
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4424
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q5171
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3569
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q2915
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3255
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3048
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3966
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q2508
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3882
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4283
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q2535
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q1309
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3290
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3890
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3962
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4290
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q5077
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4449
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4455
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
---
# Eisabbau and changing Eisdichte

**Can the same mine yield less tomorrow?** Yes, according to both
renderings of *Eisdichte*. Ice yield depends on a property of the
planet which sustained extraction itself changes. Both link the
Eiscrusher and Eisabbau accounts.[^Q4011][^Q4263] *Planetenmerkmale* contrasts
ordinary iron and chemical extraction, which leaves those concentrations
unchanged. It gives their baselines as 100% and one percent more output
per point above that. Ice has a 30% reference value.[^Q5191]
[Remote extraction](robot-mining.md) has its own depletion account.

## A floor on decline

- *Eisabbau* 7564 directs players to Planeteninfo, describes a sharp
  slowdown below 10%, rejects 2% and says production continues weakly
  at 5% with density stable. More crushers are the suggested response.[^Q1347]
- Revision 9040 points to Kolonieinfo. It compares 50 → 45% (10% less
  yield) with 10 → 5% (half). One phrase suggests mining ends at 5%.
  The immediately following sentence still reports output. The coherent
  reading is that **density loss** ends. A proportional rate fits both
  examples. They do not prove a separate threshold at 10%, a precise
  curve over time or a debit per unit.[^Q2778]
- The other two layouts retain both examples, the ambiguous ending and
  the alternative of a costly, slow-to-build [Eisplanet](../planet-types/eisplanet.md) with a 15% floor.
  The planet article also mentions the research barrier.[^Q3467][^Q5112][^Q3386]
- *Ressourcen* describes months of decline depending on extraction
  strength, from 30% to 5%, or to 15% on ice worlds.[^Q5252]
  The [player recollection](../../../game-design/icewars-references.md#player-recollection--ice-extraction-and-competing-construction-priorities)
  agrees on the two floors. Neither the recollection nor a comparison
  at 30% establishes the starting value on every world in every round.

**Why a scan can show less.** *[Violetter Nebel](../features/violetter-nebel.md)* and the later *Nebel*
compilation explicitly allow 0% and advise ongoing water supply.[^Q0516][^Q4491]
The June 2011 [artifact report](artifacts.md#what-changes-on-the-planet)
already describes raising a sub-5% world to 5%. The August 2013 edit
retains that example. The start of the effect remains undated.[^Q4424][^Q5171]
A floor on losses need not raise a poor initial deposit. Whether further
extraction changes a positive value already below the floor is unknown.

**Could the colony survive without an ice shipment?** The violet
account calls for continuous water supply at zero ice. Imported water
bypasses melting. Imported ice still needs [conversion](conversion.md#three-chains-and-two-water-bills).
*[Natürliche Quelle](../features/natuerliche-quelle.md)* and *[Ureinwohner](../features/ureinwohner.md)* offer
[water without ice](conversion.md#water-without-ice), but the colony
can display production before the centre finishes and water accrues.
None of these descriptions demonstrates either feature together with
zero ice in violet. Compare [what happens when water runs out](water-shortage.md).[^Q4491][^Q4449][^Q4455]

**Other interventions.** *[Techteams](../buildings/techteams.md)* describes an immediately active
building after colonisation. Pick one of iron, chemicals or ice using the
final scan values. Eligibility is described once each with the first KISS
and first INS. Abandoning the colony removes the improvement.[^Q3569]
*Toxisch* says its chemical factor of 1.3–1.6 is already in the scan.
The [worked scan](../analyses/planet-survey.md#did-the-nebula-count-twice)
shows the risk of applying it twice.[^Q2915]

## What is the rate measured against?

All three Sirius tiers explicitly depend on density.[^Q3255][^Q3048][^Q3966]
With the same stated 30% ice benchmark and no genetic or government
adjustments, *Förderungsgebäude* 9425 gives 20 and 80 [Eis](../resources/eis.md)/h for the
first two. *Liste von Förderungsgebäuden* 11338 gives 21, 84 and 252.
The first two still cost 1 and 5 [Energie](../resources/energie.md)/h. The third expense is a dash.
The shared 5% increase is arithmetic. It could reflect a correction or
a different ruleset. A dated unmodified production panel would help.[^Q2508][^Q3882]

For example, assuming proportionality and fixed work, the second list's
21 at 30% becomes 3.5 at 5%. Neither rounding nor energy at reduced
yield follows. A [Mondbergwerk](../analyses/production-buildings.md#what-did-a-moon-unlock)
supplies three resources directly to its planet without pickup. Both later accounts explicitly charge its ice
against **planetary** density. Neither explains the effect of just one
full [store](storage.md) on the other two outputs.[^Q2535][^Q4283]

## A colony bonus with two incompatible calculations

Separate the 40% local effect of the [Roboterminenkomplex](../buildings/roboterminenkomplex.md) from remote Robotermining. The colony comparison tests the stacking order.

Both examples use the [large iron mine](../buildings/grosse-eisenmine.md) at 213%
with the complex, [Diktatur](../governments/diktatur.md) and a 10% genetics advantage.

- Earlier text and all three layouts of 10947 combine the bonuses into a 1.2
  factor. Recalculation gives `80 × 2.13 × 1.4 × 1.2 = 286.272`.[^Q1309][^Q3290]
  The alternate renderings also retain the rounding caveat.[^Q3890][^Q3962]
- Both layouts of 11860 multiply them separately. The same setup yields
  `80 × 2.13 × 1.4 × 1.1 × 1.1 = 288.6576`. The gap exceeds display
  rounding. The author's further suggestion of favourable rounding
  is unverified.[^Q4290][^Q5077]

A dated comparison with one bonus removed at a time would distinguish
stacking from a documentation change. These iron examples do not fix
the ice normalisation or [conversion bonuses](conversion.md).

<!-- icewars:links -->

[IceWars](../README.md) › [Mechanics](README.md)

**Referenced by**

- [Abkürzungsfimmel and the meaning of player reports](../analyses/player-shorthand.md)
- [Artefakt from discovery to removal](artifacts.md)
- [Design Eiscrusher der Sirius Corp](../buildings/design-eiscrusher.md)
- [Eis](../resources/eis.md)
- [Eiscrusher der Sirius Corp, Typ Glace la mine](../buildings/glace.md)
- [Eisplanet](../planet-types/eisplanet.md)
- [Genetik prices, combinations and changes](genetics.md)
- [Große Eisenmine](../buildings/grosse-eisenmine.md)
- [Icecrusher V3b](../buildings/icecrusher-v3b.md)
- [Lager and the last free slot](storage.md)
- [Mondbergwerk](../buildings/mondbergwerk.md)
- [Reading the Liste von Förderungsgebäuden](../analyses/production-buildings.md)
- [Roboterminenkomplex](../buildings/roboterminenkomplex.md)
- [Robotermining at a full Ressbasis](robot-mining.md)
- [Techteams](../buildings/techteams.md)
- [Umwandlung from input to output](conversion.md)
- [Wenig Rohstoffe](../features/wenig-rohstoffe.md)
- [What can Hauptseite tell us about play?](../history/wiki-navigation.md)
- [What counted as a resource in IceWars?](../analyses/resource-quantities.md)

<!-- /icewars:links -->

[^Q1347]: [Q1347](../sources.csv) Z4-5
[^Q2778]: [Q2778](../sources.csv) Z4-6
[^Q3467]: [Q3467](../sources.csv) Z4-6
[^Q5112]: [Q5112](../sources.csv) Z4-6
[^Q4011]: [Q4011](../sources.csv) Z1-2
[^Q4263]: [Q4263](../sources.csv) Z1-2
[^Q5191]: [Q5191](../sources.csv) Z29-34
[^Q5252]: [Q5252](../sources.csv) Z68-74
[^Q3386]: [Q3386](../sources.csv) Z4-5
[^Q0516]: [Q0516](../sources.csv) Z4-10
[^Q4491]: [Q4491](../sources.csv) Z42-50
[^Q4424]: [Q4424](../sources.csv) Z84-88
[^Q5171]: [Q5171](../sources.csv) Z82-87
[^Q3569]: [Q3569](../sources.csv) Z1, Z20-26, Z33-34
[^Q2915]: [Q2915](../sources.csv) Z6-10
[^Q3255]: [Q3255](../sources.csv) Z1
[^Q3048]: [Q3048](../sources.csv) Z1
[^Q3966]: [Q3966](../sources.csv) Z1
[^Q2508]: [Q2508](../sources.csv) Z7-9, Z27-29
[^Q3882]: [Q3882](../sources.csv) Z2, Z8-11, Z35
[^Q4283]: [Q4283](../sources.csv) Z9-13
[^Q2535]: [Q2535](../sources.csv) Z10-13
[^Q1309]: [Q1309](../sources.csv) Z1-7, Z9-15
[^Q3290]: [Q3290](../sources.csv) Z1-7, Z9-15
[^Q3890]: [Q3890](../sources.csv) Z1-7, Z9-15
[^Q3962]: [Q3962](../sources.csv) Z1-7, Z9-15
[^Q4290]: [Q4290](../sources.csv) Z1-2, Z10-24
[^Q5077]: [Q5077](../sources.csv) Z1-2, Z10-24
[^Q4449]: [Q4449](../sources.csv) Z9-18
[^Q4455]: [Q4455](../sources.csv) Z15-24
