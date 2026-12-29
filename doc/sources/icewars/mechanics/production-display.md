---
type: historical-mechanic
title: Produktionsübersicht and Fallen
sources:
  - id: Q0149
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q0300
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3234
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3316
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4288
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q1691
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q0060
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q0223
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q0554
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q1028
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q1133
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q2601
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3114
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3163
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3520
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4122
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4886
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q5197
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3089
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q0200
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q1218
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q0326
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q2621
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3233
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q2505
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q2651
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4881
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4139
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q5006
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q5324
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4078
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
---
# Produktionsübersicht and Fallen

**How much can I spend?** *Startseite* describes current holdings,
hourly figures in parentheses and red negatives for drains. Under
*Wirtschaft*, *Produktionsübersicht* separates income from standing
expenses for buildings, conversion and residents. Its population section
calls attention to housing limits and planet size. A positive income
line can coexist with a deficit and a displayed rate can persist
through a complete stoppage.[^Q1691][^Q3234][^Q3114]

*Statistiken/Ressourcen* describes account statistics for iron made
and water used. A running total of water consumed could increase even
with unchanged holdings if production replaces every unit. The entry
gives no reset window or way to distinguish potential output from
[goods actually stored](../analyses/resource-quantities.md).[^Q3089]

## Did opening the overview update every planet?

*PlaniRessÜbersicht* appears in the 2004 and 2006 *Wirtschaft*
menus. Its August 2004 edit describes production by material and
planet, totals and hourly figures. A separate click shows storage
and bunker capacities. The lower panel reports FP, Credits,
population and satisfaction, with local research modifiers and
growth figures. A modifier on screen gives no bonus for visiting.[^Q0200][^Q1218][^Q0326]

The May 2007 *Kolo-/Ressübersicht* describes the same two panels.
The evidence for an update comes from *Ressourcenproduktionsberechnung*.
The author says this view updates **all planets**. A building page
updates the planet concerned. In the example the player starts
with 1,000 Credits. After an idle hour the losing planet alone
shows a balance of 900 (−100). Updating the other planet adds
300 for a total of 1,200. See [the two rates and the offline counterexample](storage.md#why-even-a-scan-matters).
Whether a player could spend the difference before the second update
is open. Similar layouts cannot establish the same trigger for
the earlier page, nor a change in outcome on rereading at the same
time.[^Q2621][^Q3233][^Q2505][^Q2651][^Q4881]

*Statistiken* under *Herrscherinfo* points to account records for
resources and research among other subjects. The two surviving
targets describe quantities produced or used and the times research
finished. These records cannot tell us whether opening a statistics
page also updated the planets.[^Q4139][^Q5006][^Q5324][^Q3089][^Q4078]

## Warnings a player could see

- *[Zufriedenheit](../resources/zufriedenheit.md) (pro Stunde)* explains the change per hour. To know
  the level one needs another reading. The early guide advises revisiting
  taxes as the population grows. It connects excessive taxation and lack
  of water with strikes visible here and on *Startseite*.[^Q0149]
- A second layout places the tax control on the right instead of the
  left. It describes steps in tax discontent every 500 workers. It
  calls 1–500 normal, 501–1,000 the first increase and 1,001–1,500 the
  second. It adds insufficient Credits to the problems to watch.[^Q0300]
- The three layouts of 9021 (edited May 2007) retain the advice and
  problem list without repeating the 500-worker bands. Their omission
  does not date a rule change.[^Q3234][^Q3316][^Q4288]

The [tax comparison](taxes.md#what-changes-at-worker-501) tests whether the
bands count employees or residents. For the distinction between mood
level and hourly change, see [strike thresholds](strikes.md).

For missing alerts, delayed detection and protection timers, see
[what the Startseite could tell a player](colony-overview.md).

## When the display misleads

The early *Fallen* checklist describes potential extraction, qualifies
the generalisation for converted goods and says population growth
shows zero at the housing limit. Four checks matter even with a
healthy looking display.[^Q0060][^Q0223]

1. Can the colony pay unemployment support? Satisfaction can fall
   despite a positive modifier.
2. Is there power? Laboratories and other research buildings can show
   [FP and produce none](research.md#when-a-rate-misleads). The same warning covers [Stahl](../resources/stahl.md) and VV4A.
3. Is there space? The displayed rate survives a
   [full store](storage.md) where the author says extraction stops.
4. Was a ship type selected? Even with only one option production
   requires selection. An idle yard need not have run out of fuel.[^Q0060][^Q0223]

The intermediate texts retain these tests. Their clock warning
distinguishes local countdowns from server messages, mentioning both
MEZ and MESZ where the earliest accounts mention MESZ.[^Q0554][^Q1028][^Q1133][^Q0060]
In 9393 the power warning includes **[Wasser](../resources/wasser.md)**. The author now describes
server countdowns (GMT+1) with two local exceptions, the start page
clock and fleet dispatch. Check which display a player recorded before
comparing times.[^Q2601]

The May 2008 edit 10894, captured that September, keeps the expanded
warning. The matching text without a revision and the other layouts
agree on all five items. They supply no independent outage measurements
or delay until recovery.[^Q3114][^Q3163][^Q3520][^Q4122][^Q4886][^Q5197]

[Shortage matrix](shortages.md) · [Drinking water](water-shortage.md) · [Orbital yards](../scenarios/orbital-recovery.md)

<!-- icewars:links -->

[IceWars](../README.md) › [Mechanics](README.md)

**Referenced by**

- [Energiemangel and other supply failures](shortages.md)
- [Lager and the last free slot](storage.md)
- [Startseite and the limits of a warning](colony-overview.md)
- [Steuern, Credits and unemployment support](taxes.md)
- [Umwandlung from input to output](conversion.md)
- [Wassermangel from the store to the workforce](water-shortage.md)
- [What can Hauptseite tell us about play?](../history/wiki-navigation.md)
- [Zufriedenheit, Streik and Aufstände](strikes.md)

<!-- /icewars:links -->

[^Q0149]: [Q0149](../sources.csv) Z1-4
[^Q0300]: [Q0300](../sources.csv) Z1-9
[^Q3234]: [Q3234](../sources.csv) Z1-19
[^Q3316]: [Q3316](../sources.csv) Z9-19
[^Q4288]: [Q4288](../sources.csv) Z9-19
[^Q1691]: [Q1691](../sources.csv) Z2, Z6
[^Q0060]: [Q0060](../sources.csv) Z1-7
[^Q0223]: [Q0223](../sources.csv) Z2-7
[^Q0554]: [Q0554](../sources.csv) Z2-7
[^Q1028]: [Q1028](../sources.csv) Z2-7
[^Q1133]: [Q1133](../sources.csv) Z2-7
[^Q2601]: [Q2601](../sources.csv) Z2-7
[^Q3114]: [Q3114](../sources.csv) Z2-7, L64
[^Q3163]: [Q3163](../sources.csv) Z2-7
[^Q3520]: [Q3520](../sources.csv) Z2-7
[^Q4122]: [Q4122](../sources.csv) Z2-7
[^Q4886]: [Q4886](../sources.csv) Z2-7
[^Q5197]: [Q5197](../sources.csv) Z2-7
[^Q3089]: [Q3089](../sources.csv) Z1-3
[^Q0200]: [Q0200](../sources.csv) Z1-6
[^Q1218]: [Q1218](../sources.csv) Z1-11
[^Q0326]: [Q0326](../sources.csv) Z1-3
[^Q2621]: [Q2621](../sources.csv) Z1
[^Q3233]: [Q3233](../sources.csv) Z1-6
[^Q2505]: [Q2505](../sources.csv) Z7, Z12-16
[^Q2651]: [Q2651](../sources.csv) Z7, Z12-16
[^Q4881]: [Q4881](../sources.csv) Z7, Z12-16
[^Q4139]: [Q4139](../sources.csv) Z1-7
[^Q5006]: [Q5006](../sources.csv) Z1-7
[^Q5324]: [Q5324](../sources.csv) Z1-7
[^Q4078]: [Q4078](../sources.csv) Z1-3
