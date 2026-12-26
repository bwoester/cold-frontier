---
type: historical-analysis
title: Construction time, price and queue capacity
sources:
  - id: Q5225
    resource: ../sources.csv
    x-cf-aspects: [mechanics, buildings]
  - id: Q5179
    resource: ../sources.csv
    x-cf-aspects: [mechanics, buildings]
  - id: Q2941
    resource: ../sources.csv
    x-cf-aspects: [mechanics, buildings]
  - id: Q1421
    resource: ../sources.csv
    x-cf-aspects: [mechanics, buildings]
  - id: Q3728
    resource: ../sources.csv
    x-cf-aspects: [mechanics, buildings]
  - id: Q5119
    resource: ../sources.csv
    x-cf-aspects: [mechanics, buildings]
  - id: Q1022
    resource: ../sources.csv
    x-cf-aspects: [mechanics, buildings]
  - id: Q2470
    resource: ../sources.csv
    x-cf-aspects: [mechanics, buildings]
  - id: Q2509
    resource: ../sources.csv
    x-cf-aspects: [mechanics, buildings]
  - id: Q0091
    resource: ../sources.csv
    x-cf-aspects: [mechanics, buildings]
  - id: Q1045
    resource: ../sources.csv
    x-cf-aspects: [mechanics, buildings]
  - id: Q1125
    resource: ../sources.csv
    x-cf-aspects: [mechanics, buildings]
  - id: Q1951
    resource: ../sources.csv
    x-cf-aspects: [mechanics, buildings]
  - id: Q2611
    resource: ../sources.csv
    x-cf-aspects: [mechanics, buildings]
  - id: Q3343
    resource: ../sources.csv
    x-cf-aspects: [mechanics, buildings]
  - id: Q4123
    resource: ../sources.csv
    x-cf-aspects: [mechanics, buildings]
  - id: Q4868
    resource: ../sources.csv
    x-cf-aspects: [mechanics, buildings]
  - id: Q0118
    resource: ../sources.csv
    x-cf-aspects: [mechanics, buildings]
  - id: Q0252
    resource: ../sources.csv
    x-cf-aspects: [mechanics, buildings]
  - id: Q4126
    resource: ../sources.csv
    x-cf-aspects: [mechanics, buildings]
  - id: Q2858
    resource: ../sources.csv
    x-cf-aspects: [mechanics, planets, buildings]
  - id: Q4443
    resource: ../sources.csv
    x-cf-aspects: [mechanics, planets, buildings]
  - id: Q3556
    resource: ../sources.csv
    x-cf-aspects: [mechanics, planets, buildings]
  - id: Q5171
    resource: ../sources.csv
    x-cf-aspects: [mechanics, buildings]
  - id: Q3103
    resource: ../sources.csv
    x-cf-aspects: [mechanics, history]
---
# Construction time, price and queue capacity

An extra place extends the time a player can leave a colony unattended.
A waiver removes the cost of planning ahead. A duration reduction changes
the work calendar even for the first order. Spending
[Baufreiminuten](../mechanics/construction-minutes.md) draws on a balance. The wiki
describes all four effects without specifying a general order of calculation.[^Q5225][^Q5179][^Q2941]

## What did a Bauarbeitersiedlung buy?

The *[Bauarbeitersiedlung aus Containern und einem Plumsklo](../buildings/bauarbeitersiedlung.md)* account
(revision 6995, edited April 2006) grants its effects once built.
One active plus **two waiting** replaces one plus one. It waives both
price and time penalties. The settlement itself costs resources and time.
Researching **[Race Into Space](../research/race.md)** ends the advantages. The two layouts
repeat one revision.[^Q1421][^Q3728]

The *Plumpsklo* spelling (11782, edited March 2010) instead names
**[Staatsform](../research/staatsform.md)** research. Choosing a particular government is a separate
question. The example uses two *Kleine Eisenminen*. Before the camp,
180 + 198 = 378 minutes and no space remains. Afterwards, 180 + 180 = 360
and a third order would fit. The author excludes resource prices from
the calculation. Delaying research until after genetics is advice for
players without continuous coverage.[^Q5119]

**Test the transition.** Order the camp, then queue a mine while it is
unfinished. Does the mine keep the old price or duration when the camp
finishes? Conversely, with three jobs admitted, finish the relevant
research before the first job ends. Would the third job survive a capacity
drop? Neither text describes the fate of accepted work, which colonies
benefit, or stacking with equivalent genetic options. The edit dates cannot
date a rules change.[^Q1421][^Q5119]

## How many jobs could fit?

*Bauen* describes three total without penalties in Q1022 and 8784, then
four in 9283 and 10799. Each number includes the job in progress.
The separately edited *Genetik* lists complicate that history.[^Q1022][^Q2470][^Q2509][^Q5225]

- *[Meister der Peitschen](../genetics/meister-der-peitschen.md)* removes both surcharges. *[Ich will mehr Zeit](../genetics/ich-will-mehr-zeit.md)*
  adds a place. A second increment, *[Ich will noch mehr Zeit](../genetics/mehr.md)*, already
  appears in the October 2005 genetics text. Later wording explicitly
  requires the first increment.[^Q0091][^Q1045][^Q1125][^Q1951]
- In 9669 and 10904 the italic prerequisite labels and nested lists
  put *Meister der Peitschen* (4 points) **before** the first increase
  (5). They repeat that dependency for the second (6) and third
  (*[Und noch viel mehr Zeit](../genetics/noch-mehr.md)*, 7). The marked rows repeat prerequisites,
  not additional purchases.[^Q2611][^Q3343]
- In 11868 and 12916 the first increase stands alone. The higher options
  retain the earlier place requirements without listing the waiver.
  The first sits under *[Human Gnome Projekt](../research/human-gnome-projekt.md)*, the others under *Genetik*.
  This makes an enlarged queue **with** penalties a live question.
  A waiver and an extension need separate evidence.[^Q4123][^Q4868][^Q5179]

**Inference.** Adding all three increments to the ordinary two yields
one active plus four waiting, five total. The listed path would cost
22 points with the prerequisite waiver or 18 for the three increases
alone. No five-order screen, simultaneous purchase record or price for
the last place confirms that interpretation. The four-order description
overlaps the longer tree in editorial time. Do not combine maxima across
accounts or editions.[^Q5225][^Q2611][^Q3343][^Q5179]

## Which number does a modifier change?

**Genetics.** The [12916 price table](../mechanics/genetics.md#buying-from-neutral) puts percentages and point prices in the
same cells. Flattened lines can pair a price with the following percentage
by mistake. *[Bau auf Bau auf Bau auf Bau auf](../genetics/bau-auf-bau-auf-bau-auf-bau-auf.md)* ranges from +10% to −10%
duration. The −10% option costs 10 points. *[Ich steh auf billig](../genetics/ich-steh-auf-billig.md)* ranges
from +25% to −50% cost. The −10% option costs 4 points and −50% costs 20.
The text gives a 168-hour change interval for variable options and
*[Änderfix](../genetics/aenderfix.md)* shortens it to 24 hours. How a change reaches outstanding
orders remains unknown. *[Der Einmauerer](../genetics/der-einmauerer.md)* separately halves both cost
and duration for bunkers and stores.[^Q5179]

**Government.** The early *[Demokratie](../governments/demokratie.md)* entry lists a research bonus.
Later *Staatsform* versions also give research buildings −10% duration
and −15% cost, alongside +15% research. A 10% shorter job would take
0.9 times the duration. A 10% faster worker would take 1/1.1 times as
long for fixed work. The text names duration. The examples in
[building unlocks](../mechanics/building-unlocks.md) isolate queue and type count
without assuming these benefits.[^Q0118][^Q0252][^Q4126]

**Location.** For galaxies 4, 8, 12, 16 and 20 the same revision lists
asteroid building cost factors of 2.0 instead of 1.5 and duration factors
of 1.2 instead of 1.0. Ice planets and gas giants have the cost change
listed. The guide's comparison of 240% chemistry divided by 1.2 with
200% assumes exclusive chemical construction. Housing also uses time,
so the author's preference for the second site depends on the plan.[^Q2858][^Q4443][^Q3556]

**Different causes.** Finding storage in an artifact can save a project.
The *Chronik Alpha 0.1337* reports a changing defence against bomb damage.
Neither is a measured acceleration of a paid building order.[^Q5171][^Q3103]

[Order lifecycle](../mechanics/construction-orders.md) · [Local idle time](../mechanics/construction-minutes.md)

<!-- icewars:links -->

[IceWars](../README.md) › [Analyses](README.md)

**Referenced by**

- [Bauarbeitersiedlung aus Containern und einem Plumpsklo](../buildings/bauarbeitersiedlung.md)
- [Bauen and the Bauschleife](../mechanics/construction-orders.md)
- [Baufreiminuten](../mechanics/construction-minutes.md)
- [Building prerequisites, unlocks and limits](../mechanics/building-unlocks.md)
- [Genetik prices, combinations and changes](../mechanics/genetics.md)
- [Permanent Genetik choices and one-time grants](genetic-unlocks.md)
- [Race Into Space](../research/race.md)
- [Staatsform and the limits of specialisation](../mechanics/government.md)
- [Staatsform research](../research/staatsform.md)

<!-- /icewars:links -->

[^Q5225]: [Q5225](../sources.csv) Z39-44
[^Q5179]: [Q5179](../sources.csv) Z1-3, Z17-20, Z32-38, Z56-58, Z62-65, Z107-113, Z127-128, Z140-143, Z195-206, Z238-254, L355-378, L850-888
[^Q2941]: [Q2941](../sources.csv) Z23
[^Q1421]: [Q1421](../sources.csv) Z1-3
[^Q3728]: [Q3728](../sources.csv) Z1-3
[^Q5119]: [Q5119](../sources.csv) Z1, Z9-25
[^Q1022]: [Q1022](../sources.csv) Z2-7
[^Q2470]: [Q2470](../sources.csv) Z2-7
[^Q2509]: [Q2509](../sources.csv) Z2-7
[^Q0091]: [Q0091](../sources.csv) Z11-12, Z24
[^Q1045]: [Q1045](../sources.csv) Z23-24, Z49-52
[^Q1125]: [Q1125](../sources.csv) Z49-53
[^Q1951]: [Q1951](../sources.csv) Z55-59
[^Q2611]: [Q2611](../sources.csv) Z1-3, Z57-59, Z109-117, L163-165, L263-279
[^Q3343]: [Q3343](../sources.csv) Z57-59, Z109-117, L179-181, L279-295
[^Q4123]: [Q4123](../sources.csv) Z33-35, Z57-58, Z108-114, L280-291
[^Q4868]: [Q4868](../sources.csv) Z57-58, Z108-114, L258-269
[^Q0118]: [Q0118](../sources.csv) Z9-11
[^Q0252]: [Q0252](../sources.csv) Z9-10
[^Q4126]: [Q4126](../sources.csv) Z6-8
[^Q2858]: [Q2858](../sources.csv) Z1-10
[^Q4443]: [Q4443](../sources.csv) Z1-10
[^Q3556]: [Q3556](../sources.csv) Z7-8
[^Q5171]: [Q5171](../sources.csv) Z82-83
[^Q3103]: [Q3103](../sources.csv) Z20
