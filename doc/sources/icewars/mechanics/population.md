---
type: historical-mechanic
title: Bevölkerung, housing and crews
sources:
  - id: Q0101
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q0217
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q0612
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q2108
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q2562
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q2669
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3308
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3836
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4130
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q5067
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4881
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q1424
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q0106
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q0386
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q0381
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q1891
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q1892
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3156
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3225
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3736
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q1080
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q2476
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4393
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q1022
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q2470
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q5225
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q2908
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q0299
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q0403
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q1331
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q1813
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4311
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q2324
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q2540
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3371
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3392
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4392
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3400
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3398
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3389
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3397
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3390
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3376
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3377
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3391
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q2845
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3393
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3394
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3387
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3385
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q1421
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3728
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q5119
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
---
# Bevölkerung, housing and crews

**A place to live, a resident and an available recruit are three
different things.** In *Bevölkerung* the display gives free people
without work, total residents and housing, in that order. A further
number gives growth per hour. This reading goes back to the April
2004 edit and survives the more heavily linked January 2005 text.[^Q0101][^Q0217][^Q0612]

In the wiki's water example, 0 / 2,000 / 2,500 with growth 100 means
no free workers despite 500 empty places. At the stated constant rate,
the space lasts five hours. That example tests [water accounting](storage.md#why-even-a-scan-matters).
It cannot calibrate a [growth equation](../analyses/population-growth.md).[^Q4881][^Q5067]

## How did people arrive?

Tents provide people on completion. Houses offer more room and the
population grows into it, subject to water and satisfaction. The
opening guide attributes 20 of a gain of 26 to two tents and six to
ordinary growth. This agrees with ten occupants per tent in the
housing list. It gives no general six-person rate.[^Q0101][^Q1424][^Q3371]

Revision 7151 and the undated matching account add training and
migration. One person takes one cargo place. The author says settlers
disappear if there is no vacant housing at the destination. The
partially fitting case is unspecified.[^Q2108][^Q2562] Revision 9766 calls
the carriers *Kolonisten-Transporter* and keeps those warnings. The
five layouts include a November 2013 capture of a July 2007 edit.[^Q2669][^Q3308][^Q3836][^Q4130][^Q5067]
*Crux* carries 500 within the galaxy and *Kolpor* 1,000 with
intergalactic reach. The 15 and 5 people in their respective **cost**
tables are separate from cargo capacity. Both short *Crux* accounts
and the early *Kolpor* text already give the capacities and recommend
these ships for repopulation after bombing.[^Q1891][^Q1892][^Q0106][^Q0386][^Q0381]

[Colony ships](../analyses/colony-ships.md) also distinguish places from costs. KISS-01 and INS-03A
list 150 and 500 passenger places respectively, yet both list 50
people among their costs. *Settlers Delight* has 200 places and is
marked unavailable for player construction. When giving up a planet,
people without transport reportedly disappear too.[^Q3156][^Q3225][^Q3736][^Q0403]

## Does training free a bed?

- **Mining.** During building construction unemployed residents can
  train as miners. They keep their housing. Workers generate tax
  revenue and unassigned people cost support. The account recommends
  employing them quickly. The [water sources](water-shortage.md) do
  not establish exemptions for either group.[^Q5067]
- **Shipbuilding.** Crews also train from the unemployed. They cease
  needing housing, allowing growth again. The exact moment of recruitment
  or departure is unknown. A dialogue jokes about untaxed pilots paid
  in beer. It cannot settle crew taxes, support or water consumption.[^Q2108][^Q5067][^Q0299]
- **No recruits.** The text says most buildings need workers and
  that without unemployed people few buildings and no ships can be
  built. That restriction on new orders gives no priority for existing
  posts when residents die. It leaves assignment order, shutdown release,
  reassignment and the fate of crews after ship loss unspecified.[^Q5067]

## Could the player free workers by demolishing a building?

Both spellings of [*Gebäude abreissen*](construction-orders.md#which-cancellation-account-applies) deny ordinary demolition after
completion. The 2005 account allows cancellation before completion
with confirmation, but a second queued building blocks it. Its example
shows 10% extra cost and time at one order and 20% at two. The later
*Gebäude abreißen* texts retain the single-order example with zero
recycling, dropping the second-order warning.[^Q1080][^Q2476][^Q4393]
*Bauen* also gives the early restriction, then describes cancelling
the **last** addition and recovering some spent material with special
recycling facilities. Sitter permissions explicitly distinguish a
nonfunctional building removal option from removable defences.
No passage promises to return recruits.[^Q1022][^Q2470][^Q5225][^Q2908]

The authors suggest arranging bombing after beginner protection,
moving the fleet away and dismantling defences. They warn of
collateral losses, a missed target, possible ambush and raids.
This desperate suggestion even depends on the type of target.[^Q1080][^Q2476][^Q4393]

**Losses need a cause.** A bombing guide lists population buildings,
ice and water buildings and power plants as protected. A population
bunker is separately described as protecting people from enemy bombs.
Neither establishes protection from [civil unrest](strikes.md) or
the fate of existing residents after loss of housing. Test removal
of unused space, occupied space and a staffed workplace separately.
Compare free and total people, housing, credited output and the first
subsequent tax and support entries.[^Q1813][^Q4311][^Q1331]

## What limits settlement?

*Planetengröße* caps inhabitants even if housing is available. The
author gives a scan limit of 10,000 with fifty large houses. At 500
places apiece these would offer 25,000 places. The smaller limit
binds. *Bevölkerung* points to *Wirtschaft* and highlights asteroids.[^Q2324][^Q3371][^Q5067]

The 2006 *Bevölkerung - Gebäude* table predates the two 10882 layouts
(one via *Bevölkerungsgebäude*) and 11806. The latter three agree on
the figures. Their header separates capacity from hourly expense.
A dash alone leaves the expense unresolved. The figures
below follow 11806 with abbreviated prerequisites.[^Q2540][^Q3371][^Q3392][^Q4392]

| Housing              | Places | Listed hourly draw     | Research or restriction         |
| -------------------- | ------ | ---------------------- | ------------------------------- |
| Zelt                 | 10     | —                      | Immediate occupants             |
| kleines Haus         | 50     | 5 Energie              | —                               |
| mittleres Haus       | 150    | 10 Energie             | Städtebau                       |
| großes Haus          | 500    | 15 Energie             | Menschliches Zusammenleben      |
| Villenkomplex        | 500    | 5 Chemie, 40 Energie   | verbesserte Bautechnik          |
| Villenkomplex V2     | 2,500  | 10 Chemie, 100 Energie | Ein Berg plus research          |
| Siedlungskomplex     | 2,000  | —                      | Moving research                 |
| Orbitales Habitat    | 5,000  | —                      | Launch centre, restricted sites |
| Asteroidenwohnanlage | 1,500  | 100 Energie            | Asteroids                       |
| Gasriesenwohndingens | 3,000  | 500 Energie            | Gas giants                      |
| Biosphären           | 2,500  | 350 Energie            | Ice planets                     |

The tent, three houses and settlement complex have very short articles
confirming classification alone. The complex's research name begins
*Irgendwer sollte mal wieder aufräumen*. Both villa articles specify
a second role. The list gives +0.05 and +0.1 Zufriedenheit, adding
*Villenkomplex V2* with *Wir bauen da was tolles rein* and *Ein Berg*
after the earlier list.[^Q3400][^Q3398][^Q3389][^Q3397][^Q3390][^Q3377][^Q3391][^Q2540][^Q4392]

*Wie benutze ich eine Toilette bei Schwerelosigkeit* underlies the
orbital, asteroid and gas options. The orbital habitat also requires
*Kontrollzentrum mit Startrampe* and excludes gas giants, asteroids
and ice planets. The latter have the *Biosphären* research route.
The gas and ice articles repeat the site limits.[^Q3376][^Q3387][^Q3385][^Q4392]
Both *Asteroidenwohnanlage* layouts merely classify it. The separate
*Asteroidenwohnplattform*, absent from the 2006 list, raises **planet
size** on asteroids. The later table puts +500 under special effects,
with a dash for housing. The continuation line belongs to that row.[^Q2845][^Q3393][^Q3394][^Q2540][^Q3371]

## A misleading settlement name

*Bauarbeitersiedlung aus Containern und einem Plumsklo* belongs to
*Wirtschaft & Verwaltung*. Revision 6995 describes three queue places
instead of two and waives queue price and time penalties until
*Race Into Space*. It compares the benefits to *Ich will mehr Zeit*
and *Meister der Peitschen*. Construction itself still costs time and
resources.[^Q1421][^Q3728]

The spelling *Plumpsklo* leads to 11782. Two three-hour small mines
take 6 h 18 min with a 10% time penalty on the second and six hours
without it, leaving another queue place. The example excludes prices.
Here the benefit ends at **Staatsform**. Delaying that research until
after genetics unless active or covered by sitters is advice. Neither
spelling establishes an influx of workers. Compare the [change of queue
benefits](../analyses/construction-modifiers.md).[^Q5119]

[Other sources of residents](../analyses/population-growth.md) · [Taxes and support](taxes.md)

<!-- icewars:links -->

[IceWars](../README.md) › [Mechanics](README.md)

**Referenced by**

- [Bevölkerungswachstum and the FAQ formulas](../analyses/population-growth.md)
- [Recycling after destruction](recycling.md)
- [Schiffsbauschleife and the last ship in a batch](../scenarios/ship-queue.md)
- [Steuern, Credits and unemployment support](taxes.md)
- [Wassermangel from the store to the workforce](water-shortage.md)
- [What arrived with a colony ship?](../analyses/colony-ships.md)
- [What counted as a resource in IceWars?](../analyses/resource-quantities.md)
- [Zufriedenheit, Streik and Aufstände](strikes.md)

<!-- /icewars:links -->

[^Q0101]: [Q0101](../sources.csv) Z2-5
[^Q0217]: [Q0217](../sources.csv) Z2-5
[^Q0612]: [Q0612](../sources.csv) Z2-5
[^Q2108]: [Q2108](../sources.csv) Z2-13
[^Q2562]: [Q2562](../sources.csv) Z2-13
[^Q2669]: [Q2669](../sources.csv) Z2-13
[^Q3308]: [Q3308](../sources.csv) Z2-13
[^Q3836]: [Q3836](../sources.csv) Z2-13
[^Q4130]: [Q4130](../sources.csv) Z2-13
[^Q5067]: [Q5067](../sources.csv) Z2-5, Z6-8, Z9-13, L54-61
[^Q4881]: [Q4881](../sources.csv) Z12
[^Q1424]: [Q1424](../sources.csv) Z25-30
[^Q0106]: [Q0106](../sources.csv) Z1-5
[^Q0386]: [Q0386](../sources.csv) Z1-7
[^Q0381]: [Q0381](../sources.csv) Z1-4
[^Q1891]: [Q1891](../sources.csv) Z9-21
[^Q1892]: [Q1892](../sources.csv) Z9-20
[^Q3156]: [Q3156](../sources.csv) Z8-10, Z18, Z24
[^Q3225]: [Q3225](../sources.csv) Z8-11, Z19
[^Q3736]: [Q3736](../sources.csv) Z8-11, Z19
[^Q1080]: [Q1080](../sources.csv) Z1-11, Z13-34, Z35-45
[^Q2476]: [Q2476](../sources.csv) Z1-11, Z13-25, Z27-37
[^Q4393]: [Q4393](../sources.csv) Z1-11, Z13-25, Z27-37
[^Q1022]: [Q1022](../sources.csv) Z8-10
[^Q2470]: [Q2470](../sources.csv) Z8-9
[^Q5225]: [Q5225](../sources.csv) Z44-46
[^Q2908]: [Q2908](../sources.csv) Z11-12, Z31-32
[^Q0299]: [Q0299](../sources.csv) Z38-42
[^Q0403]: [Q0403](../sources.csv) Z5
[^Q1331]: [Q1331](../sources.csv) Z1
[^Q1813]: [Q1813](../sources.csv) Z28-32
[^Q4311]: [Q4311](../sources.csv) Z28-32
[^Q2324]: [Q2324](../sources.csv) Z1
[^Q2540]: [Q2540](../sources.csv) Z2-13
[^Q3371]: [Q3371](../sources.csv) Z2-8, Z9-16, L109
[^Q3392]: [Q3392](../sources.csv) Z2-16
[^Q4392]: [Q4392](../sources.csv) Z2-16
[^Q3400]: [Q3400](../sources.csv) Z1
[^Q3398]: [Q3398](../sources.csv) Z1
[^Q3389]: [Q3389](../sources.csv) Z1
[^Q3397]: [Q3397](../sources.csv) Z1
[^Q3390]: [Q3390](../sources.csv) Z1
[^Q3376]: [Q3376](../sources.csv) Z1
[^Q3377]: [Q3377](../sources.csv) Z1
[^Q3391]: [Q3391](../sources.csv) Z1
[^Q2845]: [Q2845](../sources.csv) Z1
[^Q3393]: [Q3393](../sources.csv) Z1
[^Q3394]: [Q3394](../sources.csv) Z1
[^Q3387]: [Q3387](../sources.csv) Z1
[^Q3385]: [Q3385](../sources.csv) Z1
[^Q1421]: [Q1421](../sources.csv) Z1-3
[^Q3728]: [Q3728](../sources.csv) Z1-3
[^Q5119]: [Q5119](../sources.csv) Z1, Z9-25
