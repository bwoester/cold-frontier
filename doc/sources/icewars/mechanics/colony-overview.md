---
type: historical-mechanic
title: Startseite and the limits of a warning
sources:
  - id: Q0061
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q1691
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3153
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3668
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q0180
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q0577
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q1027
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q0149
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3319
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4654
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4918
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q5224
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q5226
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3234
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q0008
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q2866
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4970
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4391
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4105
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3114
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q2521
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q2901
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3125
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q5128
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q0145
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q1104
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q2400
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q2714
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q5004
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
---
# Startseite and the limits of a warning

An empty incoming list admits several readings. Nobody is coming.
An approach is still outside local sight. A scanner has power again
but has yet to recover. Or the fleet is cloaked. The overview promises
only **visible** arrivals. The separate [scanner](fleet-warning.md)
and [cloaking](../ships/nightcrawler.md) accounts explain why a player might
miss one.[^Q0061][^Q1691][^Q3153][^Q3668]

For the community documentation page that linked to this topic,
see [Hauptseite](../history/wiki-navigation.md).

## What was on screen?

The April and December 2004 texts describe current and produced goods,
message notices leading to *Nachrichten*, colony name and location,
picture and living conditions, ships, installed defences, research,
beginner protection, construction time remaining, flights and block
ordering. A repeated title disappears and the *Lebensbedinungen*
link spelling becomes *Lebensbedingungen*. An early account already
puts strike warnings on both this page and *Produktionsübersicht*,
even though the contemporary overview omits that example.[^Q0061][^Q0180][^Q0577][^Q1027][^Q0149]

The three layouts of 7336 (May 2006) and two of 12435 (February 2012)
give the same expanded reading. Q3319 marks *Credits* and
*[Forschungspunkte](../resources/fp.md)* as redirects where Q1691 does not. They add alliance and diary notices,
scanner range, a name and date for the last successful *Feindscan*
and current versus maximum colonies. The scan label alone leaves
direction and freshness uncertain. Neither edit identifies a change
during Runde XII.[^Q1691][^Q3319][^Q4654][^Q4918][^Q5224][^Q5226]

- **Rates.** Parentheses give hourly production. Red and a minus flag
  a drain such as building costs or high conversion. The text extends
  the display to residents, satisfaction, Credits and a modified form
  for FP. *Produktionsübersicht* separates income from recurring costs
  and reports the hourly change in satisfaction. A negative rate alone
  cannot establish empty stock.[^Q1691][^Q3234]
- **Capacity.** The next lines show Lager and Bunker development,
  planetary and orbital defence occupancy (examples *PlaDef 0/10*
  and *OrbDef 0/10*) and yard utilisation (*klplW 1/1*). They supply
  no firepower or hull completion formula. The profile allows the
  current planet's ship status to give way to a full *Werftübersicht*
  across planets, where green indicates spare capacity. Bases can also
  be kept in the construction overview.[^Q4918][^Q0008][^Q2866][^Q4970]

## When might the display mislead?

| Observation                                                                 | Independent check                                                                                                                                                                                                                         | Limit of inference                                                                                                          |
| --------------------------------------------------------------------------- | ----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | --------------------------------------------------------------------------------------------------------------------------- |
| *Scannerausfall* attributed to [Chemie](../resources/chemische-elemente.md) | The building row requires *Raumfahrt*, lists −20 Chemie and −25 [Energie](../resources/energie.md), +1 hour except in special nebulae and a limit of 30.[^Q1691][^Q4391]                                                                  | The example singles out one cause. The row supplies no warning threshold or recovery duration.                              |
| *Mittlerer Streik*                                                          | The strike account associates falling satisfaction at 20 with a 10% cut to [Eisen](../resources/eisen.md), [Stahl](../resources/stahl.md), Chemie and VV4A. Check taxes, water and unpaid unemployment support.[^Q5224][^Q4105][^Q3234]   | The message alone identifies neither the cause nor the next stock change.                                                   |
| Positive FP or production                                                   | *Fallen* reports displayed FP without powered research and a persistent extraction rate with a full store. It also warns about conversions and unpaid support.[^Q3114]                                                                    | A rate can persist after useful work stops. The [display evidence](production-display.md) leaves the refresh interval open. |
| Remaining *Noobschutz*                                                      | The short three-week account expands to 21 days from first login, extended by vacation. An attack even on an empty world, settling a second world or probing ships can end it early. Geo and building scans are excluded.[^Q2521][^Q2901] | The ship-probing warning can be suppressed. Silence gives no assurance that protection will survive the action.             |
| Red text **instead** of the page                                            | A separate account describes a lock with a reason on attempted login.[^Q3125]                                                                                                                                                             | No observation of conditions inside that colony follows.                                                                    |

**Test by changing one condition.** Keep an ordinary fleet on direct
approach within normal range and restore the missing consumable.
The scanner article allows an interval without detection even after
resupply. It gives no duration. A persistent warning would warrant
checking both supplies and actual sightings. No account here says
whether the warning clears on delivery, on restart or on a later
page view. Even with a working local scanner a route through a gate
may become visible only after exit in the destination galaxy. The
author's two to three hours near a gate depend on the fleet. They
are no guaranteed minimum.[^Q3153][^Q5128][^Q4391][^Q1691]

Likewise the later *Fallen* account distinguishes server countdowns
from local time on the start clock and dispatch screen. A difference
between clock readings cannot establish simulation order.[^Q3114]

## Which clicks change anything?

- Clicking the name opens a list of owned planets. Names and individual
  colours can change, visible in the selector, development status and
  fleet overview. *Abbauen* is a separate choice. Giving up a planet
  can leave ships in orbit and lose goods or residents without transport.
  A dismantled base has a return route through stationed fleets.[^Q0145][^Q1104]
- A guide recommends changing the default name, setting profile details
  and writing a role-playing introduction. Its closing joke has a veteran
  doing the opposite. It also recommends independent building choices,
  a nearby alliance, account care, reading and forum search, and warns
  that insults can lead to suspension. Presentation is a poor test
  of experience or protection.[^Q2400][^Q2901]
- A player can put foreign fleets first through *Einstellungen*. This
  changes reading order. To turn an own flight, open *Flotteninfo*
  under *Aktionen*. The recall account requires a large communications
  facility and excludes flights through the first gate. The precise
  boundary at the gate is unclear. Returning from orbit takes a
  [fresh dispatch](fleet-control.md) with its own destination and fuel
  checks. See also the [FAQ shortcuts](../analyses/player-help.md).[^Q0008][^Q5224][^Q2714][^Q5004]

<!-- icewars:links -->

[IceWars](../README.md) › [Mechanics](README.md)

**Referenced by**

- [Allgemeines Profil and what other players could see](player-settings.md)
- [FAQ and Kleine Hilfen as evidence for player actions](../analyses/player-help.md)
- [Highscore-Spieler and what counted](../analyses/highscore.md)
- [Produktionsübersicht and Fallen](production-display.md)
- [What can Hauptseite tell us about play?](../history/wiki-navigation.md)

<!-- /icewars:links -->

[^Q0061]: [Q0061](../sources.csv) Z1-9
[^Q1691]: [Q1691](../sources.csv) Z1-9
[^Q3153]: [Q3153](../sources.csv) Z5-9
[^Q3668]: [Q3668](../sources.csv) Z10-12
[^Q0180]: [Q0180](../sources.csv) Z1-8
[^Q0577]: [Q0577](../sources.csv) Z1-8
[^Q1027]: [Q1027](../sources.csv) Z1-8
[^Q0149]: [Q0149](../sources.csv) Z2-4
[^Q3319]: [Q3319](../sources.csv) Z1-9
[^Q4654]: [Q4654](../sources.csv) Z1-9
[^Q4918]: [Q4918](../sources.csv) Z1-9
[^Q5224]: [Q5224](../sources.csv) Z1-9
[^Q5226]: [Q5226](../sources.csv) Z6-7
[^Q3234]: [Q3234](../sources.csv) Z9-18
[^Q0008]: [Q0008](../sources.csv) Z29-30, Z65
[^Q2866]: [Q2866](../sources.csv) Z36-37, Z46-49
[^Q4970]: [Q4970](../sources.csv) Z1-2
[^Q4391]: [Q4391](../sources.csv) Z22-23
[^Q4105]: [Q4105](../sources.csv) Z1-8, Z23-29
[^Q3114]: [Q3114](../sources.csv) Z2-7
[^Q2521]: [Q2521](../sources.csv) Z2
[^Q2901]: [Q2901](../sources.csv) Z18-34
[^Q3125]: [Q3125](../sources.csv) Z1-6
[^Q5128]: [Q5128](../sources.csv) Z5-9
[^Q0145]: [Q0145](../sources.csv) Z1-2
[^Q1104]: [Q1104](../sources.csv) Z3-10, Z16-30
[^Q2400]: [Q2400](../sources.csv) Z1-9, Z10-22
[^Q2714]: [Q2714](../sources.csv) Z1-2
[^Q5004]: [Q5004](../sources.csv) Z1-11
