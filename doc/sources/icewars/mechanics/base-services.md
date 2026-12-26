---
type: historical-mechanic
title: Kampfbasis services, upgrades and exceptions
sources:
  - id: Q2104
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4975
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4971
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3422
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3772
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3773
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4408
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4998
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3629
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3633
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4384
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q1899
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3634
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4247
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q2025
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q5109
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q1042
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4276
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q2714
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3269
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q5041
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q0630
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4391
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q2101
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3904
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4162
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3132
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q2289
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q5179
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q1746
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4455
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q1947
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4046
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4449
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q1054
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4425
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4792
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4040
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4790
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
---
# Kampfbasis services, upgrades and exceptions

A larger base lets a player provision a larger fleet. The Beta
author singles out the point where even one flight can cost more
than Alpha can store. An upgrade can match some values without
changing the [ship type](base-deployment.md). Capacity is only one
condition for [the first fuel withdrawal](../scenarios/base-transfer.md).[^Q2104][^Q4975][^Q4971]

## Bring the right ship

**Article data, before deployment.** Sol and Gal are the two
speed columns. The three detailed cards below allow leaving the
galaxy. Their consumption fields are distinct from the prices to
build the ships and from an actual [flight quote](flight.md).
The Alpha speed comes from the speed list, which also agrees on
Beta and Gamma.[^Q3422][^Q3772][^Q4975][^Q3773][^Q4408][^Q4998][^Q3629][^Q3633][^Q4384]

| Ship             | Evolution and yard | Sol / Gal   | Chemie / Energie | Duration and people |
| ---------------- | ------------------ | ----------- | ---------------- | ------------------- |
| Kampfbasis Alpha | Unspecified here   | 450 / 3,600 | Unspecified      | Unspecified         |
| Kampfbasis Beta  | 4, mittlere        | 500 / 4,250 | 45 / blank       | 12 h, 300           |
| Kampfbasis Gamma | 7, Dreadnought     | 430 / 3,600 | 120 / 45         | 16 h, 900           |
| Robominer V1     | 3, mittlere        | 450 / 3,600 | 35 / dash        | 10 h, 150           |

The same cards give these [yard inputs](ship-orders.md).
Dashes for Eis, Wasser and Credits and the empty Beta energy
consumption field are preserved as such. The earlier Robominer
explicitly gives zero for the three costs.[^Q3772][^Q4975][^Q4998][^Q1899][^Q4384]

| Ship         | Eisen   | Stahl   | VV4A   | Chemie  | Energie |
| ------------ | ------- | ------- | ------ | ------- | ------- |
| Beta         | 50,000  | 45,500  | 5,750  | 30,000  | 25,000  |
| Gamma        | 190,000 | 176,000 | 65,000 | 210,000 | 200,000 |
| Robominer V1 | 10,000  | 7,500   | 750    | 5,900   | 10,000  |

The 2006 Robominer entry specifies no camouflage and names
*Robotermining*, *Hyperraumphotonenantrieb* and *Robominer V1*
research plus a medium yard. Revision 10694 labels it
*Spezialschiff* and adds flight data. Its three structures do
not independently confirm the older prerequisites. Likewise
Gamma's three cards share revision 10927. The two longer Beta
cards have the same reading across 10562 and 11764.[^Q1899][^Q3629][^Q3633][^Q4384][^Q3773][^Q4408][^Q4998][^Q3772][^Q4975]

## What works on arrival?

**Built in.** Each combat base has storage and three hours of
*Flottenscanner* range. Beta adds *kleine Kommunikationsanlage*.
Gamma also has *Flottenkontrollzentrum* level 2 and reportedly
more hit points than Beta. The general article's HTML groups these
lines in three cells. It says the functions are active, individually
indestructible and absent from the building overview. The general
scanner article warns of supply outages and recovery time on
planets. It does not settle whether an integral scanner can go
offline. The [whole site can fall](../scenarios/bomb-damage.md).[^Q3634][^Q4971][^Q4975][^Q4998][^Q4247]

**Who can act?** These are the separate command descriptions.
Their exact application at a base still needs a transaction record.

- A permitted sitter can provision the owner's bases. Sending to
  foreign planets is excluded. Recall is a separate permission.
  No right to dismantle a base follows from either.[^Q2025][^Q5109]
- The small installation at level 1 reveals incoming friendly
  fleets. Level 2 shows resources on incoming foreign transports.
  The list changes from stationing to *Stationieren&Verteidigen*.
  The base table omits the level. It gives no promise of cargo
  visibility, still less of a spendable balance. In-flight recall
  calls for a **large** installation and has a gate restriction.[^Q1042][^Q4276][^Q4971][^Q2714]
- The control centre allows pickups from own planets at level 1
  and foreign planets at level 2 with a small installation there
  and the ruler's confirmation. The transport article mentions
  outposts. Gamma's equipment suggests a way to request a pickup.
  It grants no documented right to take another player's fuel
  unilaterally or to refuel visiting allies automatically.[^Q3269][^Q5041][^Q4998]

## What can be added?

**Conflict.** In 2008 the selection depends on size, with more
options on larger bases. In 2010 the general article allows all
base buildings on each type. Alpha already describes storage, sight
and defence. Beta also names special large Chemie and Energie
stores. Neither unlimited storage expansion nor the newer wording
removes individual construction limits. The following prices are
from the short Beta account. Blank VV4A in the defence list means
no amount specified. No staging fee can be inferred.[^Q3634][^Q4971][^Q0630][^Q2104][^Q4975]

| Addition        | Eisen / Stahl / VV4A   | Chemie / Energie | Time  | Limit |
| --------------- | ---------------------- | ---------------- | ----- | ----- |
| Passive scanner | 15,000 / 5,000 / 1,500 | 5,000 / 15,000   | 10 h  | 1     |
| Orbital control | 10,000 / 5,000 / —     | 5,000 / 10,000   | 6 h   | 5     |
| SIMP            | 10,000 / 2,500 / 500   | 10,000 / 25,000  | 1 day | 5     |

- *Passiver Basensonnensystemscanner* adds 15 systems of sight
  within the galaxy. The list specifies *Kampfbasis Alpha*
  research and combat bases only. Distinguish this from three
  hours of [fleet warning](fleet-warning.md).[^Q4391][^Q2104][^Q4975]
- *Orbitale Basenverteidigungskontrolle* gives 50 positions per
  level for missiles, weapons satellites or probe defence. The
  expanded account supplies the cap and cost. Five times 50 gives
  250 potential positions before fitting weapons. These say
  nothing about how many fleets can park.[^Q2101][^Q3904][^Q4162][^Q2104]
- *Strukturelle Integritätsverstärkung mittels Phasenfluxdehydrierung*
  (SIMP) describes reducing damage. Beta gives a starting destruction
  chance of 100% and a 10% reduction per level. Subtracting ten
  percentage points five times matches the general 50% endpoint
  independent of bomber count. See [the conflicting damage and
  chance accounts](../scenarios/bomb-damage.md) before applying it.[^Q3132][^Q2104][^Q4975][^Q4971]
- The four-point *SchildeSchildeSchilde* option applies at new
  construction. Its tables include all three combat bases and
  mining variants. These shields consume Chemie and Energie when
  hit and fail in nebulae. This adds a potential competitor for
  fuel. The payment order relative to dispatch is unknown.[^Q2289][^Q5179]

## Can a base supply itself?

**Combat base.** The general article rules out research, extraction
and shipbuilding. Alpha specifically excludes resource buildings.
Two location articles qualify a literal reading of the production
ban. Passive site effects would reconcile them, but the authors
give no common mechanism.[^Q0630][^Q3634][^Q4971]

- *Ureinwohner* describes water and 500 extra Eis/Wasser capacity
  for a Kampfbasis. The 200 people remain on the planet. Do not
  add them to the crew or assume that a larger store increases
  transfer speed.[^Q1746][^Q4455]
- *Natürliche Quelle* describes water while deployed, permanent
  loss of the spring on packing and, in one version, no geoscan
  indication of blockage. The pollution explanation is humorous.
  The later colony headquarters condition concerns colony
  production. Neither an exact base rate nor the effect of hostile
  destruction follows.[^Q1947][^Q4046][^Q4449]

**Resource base.** A *Robominer V1* founds a *Ressourcensammelbasis*
on an uncolonised planet. Three hours of scanning and expandable
50,000 stores for Chemie, Eis/Wasser and Energie resemble Alpha.
[Mining](robot-mining.md) still needs equipment. The guide
distinguishes pickup from sending a fleet from the base, calls for
Chemie even for withdrawal and treats a chemical base as a local
source. Equal capacity alone gives no combat-base transfer rate.[^Q1899][^Q3629][^Q3633][^Q4384][^Q1054]

**Artifact base.** Both structures of revision 11725 compare the
base to a Kampfbasis under *Aufbau*. They give a separate order,
free planet or other object, immediate access on arrival and a
pointer to *Planeten aufgeben*. The [artifact accounts](artifacts.md)
add a centre and excavation inputs. They give no matching table of
fuel throughput, scanner range or packing recoveries. A shared
navigation path cannot establish identical services.[^Q4425][^Q4792][^Q4040][^Q4790]

<!-- icewars:links -->

[IceWars](../README.md) › [Mechanics](README.md)

**Referenced by**

- [Deploying and dismantling a Kampfbasis](base-deployment.md)
- [From orbital delivery to the first fuelled departure](../scenarios/base-transfer.md)
- [Stationieren, defence and getting home](stationing.md)

<!-- /icewars:links -->

[^Q2104]: [Q2104](../sources.csv) Z1-10
[^Q4975]: [Q4975](../sources.csv) Z2-29, L152-172
[^Q4971]: [Q4971](../sources.csv) Z15-19, Z39-65, L155-175, L191-229
[^Q3422]: [Q3422](../sources.csv) Z1, Z19-21
[^Q3772]: [Q3772](../sources.csv) Z2-29
[^Q3773]: [Q3773](../sources.csv) Z2-19
[^Q4408]: [Q4408](../sources.csv) Z2-19
[^Q4998]: [Q4998](../sources.csv) Z2-19, L151-153
[^Q3629]: [Q3629](../sources.csv) Z2-22
[^Q3633]: [Q3633](../sources.csv) Z2-22
[^Q4384]: [Q4384](../sources.csv) Z2-22, L155-159
[^Q1899]: [Q1899](../sources.csv) Z2-14, Z18-24
[^Q3634]: [Q3634](../sources.csv) Z39-53
[^Q4247]: [Q4247](../sources.csv) Z5-8
[^Q2025]: [Q2025](../sources.csv) Z33-36
[^Q5109]: [Q5109](../sources.csv) Z33-36
[^Q1042]: [Q1042](../sources.csv) Z26-33
[^Q4276]: [Q4276](../sources.csv) Z26-33
[^Q2714]: [Q2714](../sources.csv) Z1-2
[^Q3269]: [Q3269](../sources.csv) Z54-60
[^Q5041]: [Q5041](../sources.csv) Z1-5
[^Q0630]: [Q0630](../sources.csv) Z35-45
[^Q4391]: [Q4391](../sources.csv) Z24
[^Q2101]: [Q2101](../sources.csv) Z1-2
[^Q3904]: [Q3904](../sources.csv) Z1-4
[^Q4162]: [Q4162](../sources.csv) Z1-4, L76-79
[^Q3132]: [Q3132](../sources.csv) Z1-4
[^Q2289]: [Q2289](../sources.csv) Z95-102
[^Q5179]: [Q5179](../sources.csv) Z182-189
[^Q1746]: [Q1746](../sources.csv) Z10-15
[^Q4455]: [Q4455](../sources.csv) Z16-23
[^Q1947]: [Q1947](../sources.csv) Z7-9
[^Q4046]: [Q4046](../sources.csv) Z5-12
[^Q4449]: [Q4449](../sources.csv) Z11-17
[^Q1054]: [Q1054](../sources.csv) Z72-80
[^Q4425]: [Q4425](../sources.csv) Z8-18
[^Q4792]: [Q4792](../sources.csv) Z8-18, L71-76
[^Q4040]: [Q4040](../sources.csv) Z19-21, Z37-38
[^Q4790]: [Q4790](../sources.csv) Z1-3
