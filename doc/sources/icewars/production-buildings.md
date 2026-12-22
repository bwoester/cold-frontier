---
type: historical-mechanic
title: Reading the Liste von Förderungsgebäuden
sources:
  - id: Q3882
    resource: sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4026
    resource: sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4113
    resource: sources.csv
    x-cf-aspects: [mechanics]
  - id: Q5141
    resource: sources.csv
    x-cf-aspects: [mechanics]
  - id: Q2508
    resource: sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3973
    resource: sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3977
    resource: sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3997
    resource: sources.csv
    x-cf-aspects: [mechanics]
  - id: Q0992
    resource: sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4221
    resource: sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4006
    resource: sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3974
    resource: sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3999
    resource: sources.csv
    x-cf-aspects: [mechanics]
  - id: Q2786
    resource: sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3967
    resource: sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4020
    resource: sources.csv
    x-cf-aspects: [mechanics]
---
# Reading the Liste von Förderungsgebäuden

**What can a production row prove?** Each of the four states has
two tables. The first mixes extraction, tax effects and power generation.
The second describes conversion. In revision 11338 check the two HTML
headers at lines 80 and 150. A duration is a build time. Rate columns
describe benefits and expenses per hour, including conversion in the
second table. They show neither storage acceptance nor payment order.[^Q3882]

## Which differences survived the redirect?

- The earlier separate *Förderungsgebäude* page has the same small
  and large [iron and steel](iron-and-steel.md) rates but different
  [ice rates](ice-extraction.md). Its small chemical complex takes
  eight hours to build. The later list gives ten for the same flow.[^Q2508][^Q3882]
- Between 11338 and 11618 the orbital solar research spelling changes
  from *Microwelle* to *Mikrowelle*. The rates and the note about
  deliberately withheld late research remain. A dash alone does not
  resolve an expense or an unlock.[^Q3882][^Q4026]
- Both 11652 layouts add the Mond and Asteroidengürtel conditions
  and drop that research note. One arrival is via *Förderungsgebäude*,
  as in Q4026. The table still gives the same [conversion bills](conversion.md)
  including the disputed water power cost. A redirect supplies another
  path to the claim.[^Q4113][^Q5141][^Q4026]

## Which inputs can change another production line?

**Special sites.** At the stated benchmarks (Z12–14, Z35) a Mondbergwerk gives 40
Eisen, 40 Chemie and 23 Eis together for 20 Energie/h, up to ten
with extraterrestrischer Bergbau. Asteroidenminen supply 160 Eisen
for 50 Energie/h, up to 25 with Asteroidenmining. The individual
entry ties this output to the host's iron concentration. These are
features of the host, distinct from settling an asteroid.[^Q4113][^Q4221]
A Goldmine requires Gold and Robotik, is limited to one and gives a
50% tax benefit. The individual account calls it local credit income.
There is no gold inventory in that comparison.[^Q3882][^Q0992]

**Staff and scale.** At 100% and without bonuses the chemical tiers
give 20, 80 and 160 Chemie for 5, 25 and 50 Energie/h. The first two
require *chemische Reaktionen* and *chemische Ungezieferbekämpfung*,
the complex *wir brauchen Extra-Käse*. Individual descriptions put
10, 5 and 25 people respectively on those lines. The larger factory
therefore claims four times the small output with half the staff.
No part-staffed yield follows.[^Q4113][^Q3973][^Q3977][^Q3997]
The ten-hour *kleiner Eisenminenkomplex* lists 200 Eisen/h, research
beginning *Das Loch* and *Ein Berg* as a building requirement. The
expense dash leaves its power demand uncertain.[^Q3882]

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

**Inference.** A chemical factory may depend on power from its own
product. A water plant can feed generation that powers ice processing.
A fuel cell can supply both power and water. To establish self-start,
trace an empty store and a seeded store separately. The table supplies
no priority, minimum input, first debit, or rule for a blocked co-product.

[Storage and timing](storage.md) · [Historical questions](README.md)

[^Q3882]: [Q3882](sources.csv) Z1-14, Z15-23, Z24-37, L80, L150
[^Q4026]: [Q4026](sources.csv) Z2-4, Z12-17, Z25-37
[^Q4113]: [Q4113](sources.csv) Z2-14, Z15-23, Z25-36
[^Q5141]: [Q5141](sources.csv) Z2-14, Z15-23, Z25-36
[^Q2508]: [Q2508](sources.csv) Z2-11, Z20-28
[^Q3973]: [Q3973](sources.csv) Z1
[^Q3977]: [Q3977](sources.csv) Z1
[^Q3997]: [Q3997](sources.csv) Z1
[^Q0992]: [Q0992](sources.csv) Z28-30
[^Q4221]: [Q4221](sources.csv) Z14-23
[^Q4006]: [Q4006](sources.csv) Z1
[^Q3974]: [Q3974](sources.csv) Z1
[^Q3999]: [Q3999](sources.csv) Z1
[^Q2786]: [Q2786](sources.csv) Z1
[^Q3967]: [Q3967](sources.csv) Z1
[^Q4020]: [Q4020](sources.csv) Z1
