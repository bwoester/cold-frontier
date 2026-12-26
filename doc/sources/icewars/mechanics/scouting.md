---
type: historical-mechanic
title: Sondieren and the limits of sight
sources:
  - id: Q0068
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q0186
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q0669
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q1012
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q1215
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3370
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3755
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4423
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4885
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q5196
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q2381
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3753
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4252
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q5056
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4279
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q1325
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q2726
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3338
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4344
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q5020
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3868
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4985
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4945
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4414
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q5106
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4422
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4467
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
---
# Sondieren and the limits of sight

First find the system. Then choose a scan. The *Universum* view
shows the local system, planet count, types and owners, with adjacent
systems limited by sight. Early accounts give five systems each way.
Later ones say little initial sight and point to research and buildings
for extended reach, even across galaxies. Compare [travel restrictions](site-changes.md)
and [what a geoscan reveals](../analyses/planet-survey.md).[^Q0068][^Q0186][^Q0669][^Q1012][^Q1215][^Q3370][^Q3755][^Q4423][^Q4885][^Q5196]

## Could the new world reveal the next one?

*Sichtweite* gives every planet its own two-sided Sol range of 5,
+10 for *[Kontrollzentrum mit Startrampe](../buildings/kontrollzentrum-mit-startrampe.md)* and +4 per *[Sternwarte](../buildings/sternwarte.md)*.
Stronger observatories need research. *[Galaxiescanner](../buildings/galaxiescanner.md)* and *[Flottenscanner](../buildings/flottenscanner.md)*
do other work. Excess at a galaxy edge is lost. Building near a frontier
can extend sight more than adding a building inside an existing span.[^Q2381][^Q3753][^Q4252][^Q5056]

**Check the examples.** At system 100 the centre and two observatories
give 5 + 10 + 8 = 23, covering 77–123. A second radius of 9 at 90
adds nothing. At 72 it reaches 63–81 and extends the combined interval
to 63–123. The text describes the outer extremes, but neither example
tests a gap between disjoint intervals.[^Q5056]

At system 20 a radius of 24 covers 1–44 after clipping. A fresh world
at 40 reaches 45 even with just 5. The guide then gives it **20**
with the launch centre, reaching 60. The listed additions give
**15**, reaching 55. Four more observatories at the old location
do reach 60 (44 + 4 × 4). An unmentioned bonus or an arithmetic slip
could explain the new world's extra five. The example alone cannot
establish an automatic launch centre or a larger founding bonus.
The building's own summary confirms access to orbital construction
without quantifying sight.[^Q2381][^Q5056][^Q4279]

For warning in hours, see [Flottenscanner and cloaking](fleet-warning.md).
For what a ship scan might miss, see [parked cargo](stationing.md).

## Which report?

*Sondieren* lists *Geologische Analyse*, *Spionage Gebäude & Ress*
and *Spionage Schiffe, Türme & Ress*. The player sees a percentage
before dispatch. Scanning takes five minutes plus flight. Older
accounts warn the displayed chance ignores probe defence. The August
2013 edit describes total failure by message, incomplete fields marked
with question marks, and further processing as XML. The available
modes need not all apply to every vessel. A ship scan can end
[Noobschutz](colonisation.md#protection-can-end-before-settlement).[^Q1325][^Q2726][^Q3338][^Q4344][^Q5020][^Q3868]

The **safe counts** on the linked pages are the undefended minima reported in that edit.
The other figures come from the individual later small-yard sheets.
The consumption pair is listed consumption, [Chemie](../resources/chemische-elemente.md) / [Energie](../resources/energie.md).
A dash preserves the source notation.[^Q5020][^Q4985][^Q4945][^Q4414][^Q5106]

Compare the safe counts and the ship cards · [Scout](../ships/scout.md) · [Sonde X11](../ships/sonde-x11.md) · [Terminus Sonde](../ships/terminus-sonde.md) · [Sonde X13](../ships/sonde-x13.md).

A scout on an empty world and expendable probes sent to an inhabited one answer different questions. X13’s comparison with X11 illustrates the risks of mixing speed scales.

## Testing the defence arithmetic

*Sondenverteidigung* is built in orbital positions but reportedly
survives destruction of those positions. The text gives 100% accuracy
and the following destroyed quantities per weapon. It recommends
20–50 Gatlings against casual espionage. At 5 chemical elements per
hour each, 100 cost **500 per hour**.[^Q4422][^Q4467]

| Weapon                                | X11 | Terminus | X13  |
| ------------------------------------- | --- | -------- | ---- |
| [SD01 Gatling](../defences/sd01.md)   | 1   | 0.83     | 0.5  |
| [SD02 Pulslaser](../defences/sd02.md) | 2.5 | 2.08     | 1.25 |

Let D = SD01 count + 2.5 × SD02 count. The later guide gives
ceil(D / 1.2 + 10) for Terminus, ceil(D / 2 + 8) for X13 and simply
**D** for X11. For 20 Gatlings this yields 27, 18 and 20. The older
example instead adds 20 to the minimum. With 20 undefended X11 that
would mean **40**. Under the loss table, sending 20 could lose all
20. Interpreting D as extra X11 would reconcile the accounts, but the
written row omits both the base and a rounding instruction. One SD02
alone would give 2.5 X11. Rounding fractional losses, aggregating
mixed fleets and timing against changing defences remain open.[^Q1325][^Q5020][^Q4422]

<!-- icewars:links -->

[IceWars](../README.md) › [Mechanics](README.md)

**Referenced by**

- [Allgemeines Profil and what other players could see](player-settings.md)
- [Flottenscanner, Tarnen and the first warning](fleet-warning.md)
- [Galaxy access and the hazards of travel](site-changes.md)
- [Kolonisation from dispatch to resettlement](colonisation.md)
- [Ordnermanagement and message retention](message-folders.md)
- [Raids and the empty return](raids.md)
- [Reading a planet before committing a ship](../analyses/planet-survey.md)
- [Scout](../ships/scout.md)
- [SD01 Gatling](../defences/sd01.md)
- [SD02 Pulslaser](../defences/sd02.md)
- [Sonde X11](../ships/sonde-x11.md)
- [Sonde X13](../ships/sonde-x13.md)
- [Terminus Sonde](../ships/terminus-sonde.md)
- [Verteidigungsstellungen and the limits of the Simulator](defence.md)
- [What can Hauptseite tell us about play?](../history/wiki-navigation.md)

<!-- /icewars:links -->

[^Q0068]: [Q0068](../sources.csv) Z1
[^Q0186]: [Q0186](../sources.csv) Z1-5
[^Q0669]: [Q0669](../sources.csv) Z3-16
[^Q1012]: [Q1012](../sources.csv) Z3-16
[^Q1215]: [Q1215](../sources.csv) Z3-16
[^Q3370]: [Q3370](../sources.csv) Z3-12
[^Q3755]: [Q3755](../sources.csv) Z3-12
[^Q4423]: [Q4423](../sources.csv) Z3-12
[^Q4885]: [Q4885](../sources.csv) Z3-12
[^Q5196]: [Q5196](../sources.csv) Z3-12
[^Q2381]: [Q2381](../sources.csv) Z20-36
[^Q3753]: [Q3753](../sources.csv) Z20-36
[^Q4252]: [Q4252](../sources.csv) Z20-36
[^Q5056]: [Q5056](../sources.csv) Z20-36
[^Q4279]: [Q4279](../sources.csv) Z23-24
[^Q1325]: [Q1325](../sources.csv) Z1-12
[^Q2726]: [Q2726](../sources.csv) Z1-12
[^Q3338]: [Q3338](../sources.csv) Z1-12
[^Q4344]: [Q4344](../sources.csv) Z1-12
[^Q5020]: [Q5020](../sources.csv) Z9-36, L119-121
[^Q3868]: [Q3868](../sources.csv) Z24-31
[^Q4985]: [Q4985](../sources.csv) Z2-21
[^Q4945]: [Q4945](../sources.csv) Z2-28
[^Q4414]: [Q4414](../sources.csv) Z2-33
[^Q5106]: [Q5106](../sources.csv) Z2-20, L78
[^Q4422]: [Q4422](../sources.csv) Z1-16
[^Q4467]: [Q4467](../sources.csv) Z1-16
