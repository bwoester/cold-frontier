---
type: historical-mechanic
title: Robotermining at a full Ressbasis
sources:
  - id: Q0041
    resource: ../sources.csv
    x-cf-aspects: [buildings, mechanics]
  - id: Q0224
    resource: ../sources.csv
    x-cf-aspects: [buildings, mechanics]
  - id: Q1054
    resource: ../sources.csv
    x-cf-aspects: [buildings, mechanics]
  - id: Q1127
    resource: ../sources.csv
    x-cf-aspects: [buildings, mechanics]
  - id: Q1359
    resource: ../sources.csv
    x-cf-aspects: [buildings, mechanics]
  - id: Q2284
    resource: ../sources.csv
    x-cf-aspects: [buildings, mechanics]
  - id: Q3336
    resource: ../sources.csv
    x-cf-aspects: [buildings, mechanics]
  - id: Q3628
    resource: ../sources.csv
    x-cf-aspects: [buildings, mechanics]
  - id: Q4116
    resource: ../sources.csv
    x-cf-aspects: [buildings, mechanics]
  - id: Q4548
    resource: ../sources.csv
    x-cf-aspects: [buildings, mechanics]
  - id: Q4894
    resource: ../sources.csv
    x-cf-aspects: [buildings, mechanics]
  - id: Q5204
    resource: ../sources.csv
    x-cf-aspects: [buildings, mechanics]
  - id: Q1899
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3629
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4921
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q5226
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
---
# Robotermining at a full Ressbasis

**The deposit keeps falling.** The commissioning instructions say
a full base keeps extracting and runs down density to no benefit.
This is explicit for the remote operation in the paragraph about
chemical and ice storage (revision 12904, Z75–76, HTML line 299).
It does not quantify discarded units, show an energy debit, or establish
whether a full secondary store affects the primary flow.[^Q5204]
Compare the [ordinary storage warning](storage.md).

## From a ship to a working base

- The early forum-derived account includes its own corrections. A
  moderator disputes both the homeworld-only control centre and the
  restricted target list. The highest [Robominerzentrale](../buildings/robominerzentrale.md) level counts.
  Multiple sites might protect against bombing. The author mentions a
  miner from research and a small yard.[^Q0041] A later *[Robominer V1](../ships/robominer-v1.md)*
  entry names a medium yard and adds [Hyperraumphotonenantrieb](../research/hyperraumphotonenantrieb.md). The
  descriptions do not resolve whether both yards could build one.[^Q1899]
- In Z28–37 the later guide puts [Robotermining](../research/robotermining.md) and the [prototype](../research/robominer-v1.md) at Evo 3.
  The former unlocks the centre and devices, the latter allows building
  the ship. The highest centre level (at most three) limits simultaneous
  bases across the player. A Robominer V1 with the Sammelbasis order
  establishes a base on free space. Scout for iron on asteroids, chemicals
  on gas giants and ice on Eisplaneten. A [Steinklumpen](../planet-types/steinklumpen.md) may also pay.[^Q5204]
- Ship materials in advance for **one** device. Compare the [Abbaugerät (Eisen)](../buildings/abbau-eisen.md), [Abbaugerät (Chemie)](../buildings/abbau-chemie.md) and [Abbaugerät (Eis)](../buildings/abbau-eis.md) bills (Z40–58, Z73–75). The ice device doubles the four main inputs. These are installation figures.[^Q5204]
- Check the starting stores and scanner reach of Robominer V1.[^Q3629] In Z76–80 the guide recommends expansion for infrequent
  pickups, using roughly twelve hours as a planning interval. Iron
  needs no store. Dispatching a fleet from the base itself
  requires chemical fuel. Dismantle through the colony list,
  then recall the miner and escorts from stationed fleets with fuel
  available. Automatic evacuation of stock is unproven.[^Q5204]

**Check the bill against earlier layouts.** All ten long accounts give
the ice device 2,500 VV4A against 1,000 for either alternative.
That ratio is 2.5 even though the other positive costs double.
The twelve hours and zero population entry describe construction.
They leave staffing, running power, water and restart open.[^Q1054][^Q1127][^Q1359][^Q2284][^Q3336][^Q3628][^Q4116][^Q4548][^Q4894][^Q5204]

## What does one device extract?

Read the scan as percentage **points**. Z88–98 gives ten times the
matching iron or chemical value, eight times the matching ice value
and half each other value as by-products. With iron 110, chemicals 168
and ice 78, an ice device yields 624 ice, 55 iron and 84 chemicals.
A chemical device instead yields 1,680 chemicals, 55 iron and 39 ice.
These are hourly rates before any further bonus. The author favours
the chemical device here but prefers long-term settlement.[^Q5204]

Z60–70 discounts living conditions, gravity and research, ship and
construction modifiers for base output. It allows special features,
[Diktatur](../governments/diktatur.md) and Genetik, with no stacking formula. The similarly named
[Roboterminenkomplex](ice-extraction.md) helps its colony alone.[^Q5204]

## The daily example fails a units check

The early attribution to Cirdan and the later guide give the same
case (Z32 and Z101–105 respectively). Repetition suggests transmission.[^Q0041][^Q5204]

1. Start at 380% chemical concentration and 3,800/h. For each 500/h
   the prose implies 1.5 **points** lost per day in this example.
   Thus `3,800 / 500 × 1.5 = 11.4` points, leaving 368.6%.
2. Reapplying the factor ten gives **3,686/h**, the reported result.
3. Substituting the same hourly rate into the printed next-rate
   expression at Z102 gives `3,800 − 1.5 × 3,800 / 500 = 3,788.6`.
   It appears to subtract density points directly from an hourly rate.[^Q5204]

A missing conversion factor is one explanation. A transcription error
or mixed rulesets would also fit. Seek dated paired scans for primary
and secondary outputs with known pickup times. No witness here fixes
a daily tick, a continuous curve, a lower bound, or how depletion
responds to bonuses. At a constant 3,800/h an empty 50,000 store lasts
about 13.2 hours. The twelve-hour figure reads as planning advice.[^Q5204]

## What changed across the twelve states?

- The early advice suggests storage up to 140,000 for rates above
  3,500/h. A postscript recommends packing below 2,000/h and bringing
  freighters for remaining stock. Neither is a forced shutdown.[^Q0041][^Q0224]
- Q1054 already warns of waste at capacity. Its ice example repeats
  ice where iron should appear. Revision 7554 gives 55 iron there,
  specifies one device and mentions bonuses even though the summary
  still counts only two factors. It calls worlds above 5 G
  uncolonisable.[^Q1054][^Q1127]
- Both 8499 renderings keep that tension and the full-store warning.
  The sample still uses 168.19% chemicals. Heading markup differs.[^Q1359][^Q2284]
  Both 11214 layouts retain the warning at Z77 and now cite 12 G.
  They also advise exploiting poor sites while preserving good ones.[^Q3336][^Q3628]
- Revision 11704 explicitly counts bonuses as a third factor. By 11985
  the sample uses 168% instead. Both still suggest Evo 5 for chemical
  and iron settlement and retain the full-store warning.[^Q4116][^Q4548]
- Revision 12904 changes that advice to Evo 4, still Evo 3 for ice.
  The August 2013 and March 2014 captures have different leading table
  markup. Read Z76–77 in the former and Z75–76 in the latter. Both
  report the same edit of 19 August 2012, within the reported Runde XII
  window. Neither capture proves a final-round change.[^Q4894][^Q5204][^Q4921][^Q5226]

The tactical section (Z107–115) recommends reserving attractive sites (especially
above 250% with suitable gravity) with a Kampfbasis, or blocking enemy
base slots with spare Ressbasen. It contrasts severe remote damage
with stable iron and chemicals and slower colony ice decline.
These are player arguments for timing settlement. The forum links
at the end are leads, with no independent play logs in the article.[^Q5204]

<!-- icewars:links -->

[IceWars](../README.md) › [Mechanics](README.md)

**Referenced by**

- [Abbaugerät (Chemie)](../buildings/abbau-chemie.md)
- [Abbaugerät (Eis)](../buildings/abbau-eis.md)
- [Abbaugerät (Eisen)](../buildings/abbau-eisen.md)
- [chemische Elemente](../resources/chemische-elemente.md)
- [Eisabbau and changing Eisdichte](ice-extraction.md)
- [Eisen](../resources/eisen.md)
- [Flotten and the limits of command](fleet-control.md)
- [Kampfbasis services, upgrades and exceptions](base-services.md)
- [Lager and the last free slot](storage.md)
- [Mondbergwerk](../buildings/mondbergwerk.md)
- [Raumschiffsdaten and ship roles](../analyses/ship-roles.md)
- [Reading the Liste von Förderungsgebäuden](../analyses/production-buildings.md)
- [Robominer V1](../ships/robominer-v1.md)
- [Robominer V1 research](../research/robominer-v1.md)
- [Robominerzentrale](../buildings/robominerzentrale.md)
- [Robotermining research](../research/robotermining.md)
- [Who could see, stop or retrieve a shipment?](freight.md)

<!-- /icewars:links -->

[^Q0041]: [Q0041](../sources.csv) Z2-14, Z16-32
[^Q0224]: [Q0224](../sources.csv) Z24-37
[^Q1054]: [Q1054](../sources.csv) Z40-58, Z70-76, Z82-85, Z95-104, Z109
[^Q1127]: [Q1127](../sources.csv) Z40-58, Z70, Z75-76, Z82-85, Z97, Z109-110
[^Q1359]: [Q1359](../sources.csv) Z40-58, Z33-35, Z70, Z75-76, Z82-85, Z95-97, Z109-110
[^Q2284]: [Q2284](../sources.csv) Z40-58, Z70, Z75-76, Z82-85, Z97, Z109-110
[^Q3336]: [Q3336](../sources.csv) Z41-59, Z71, Z76-77, Z83-86, Z98, Z110-115
[^Q3628]: [Q3628](../sources.csv) Z41-59, Z71, Z76-77, Z83-86, Z98, Z110-115
[^Q4116]: [Q4116](../sources.csv) Z41-59, Z71, Z76-77, Z83-87, Z97-99, Z111-112
[^Q4548]: [Q4548](../sources.csv) Z41-59, Z76-77, Z97-99, Z111-112
[^Q4894]: [Q4894](../sources.csv) Z41-59, Z76-77, Z97-99, Z111-112, L301
[^Q5204]: [Q5204](../sources.csv) Z27-37, Z40-58, Z60-80, Z82-105, Z107-120, L299, L366
[^Q1899]: [Q1899](../sources.csv) Z18-24
[^Q3629]: [Q3629](../sources.csv) Z17-22
[^Q4921]: [Q4921](../sources.csv) Z6-7
[^Q5226]: [Q5226](../sources.csv) Z6-7
