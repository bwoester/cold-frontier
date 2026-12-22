---
type: historical-building
title: Kleine Eisenmine and Kleines Stahlwerk
sources:
  - id: Q2894
    resource: sources.csv
    x-cf-aspects: [buildings, mechanics, resources, narrative]
  - id: Q3254
    resource: sources.csv
    x-cf-aspects: [buildings, mechanics, resources, society, balancing]
  - id: Q3882
    resource: sources.csv
    x-cf-aspects: [buildings, mechanics, resources, research]
  - id: Q2999
    resource: sources.csv
    x-cf-aspects: [buildings]
  - id: Q3263
    resource: sources.csv
    x-cf-aspects: [buildings]
  - id: Q3978
    resource: sources.csv
    x-cf-aspects: [buildings, resources, research]
  - id: Q2890
    resource: sources.csv
    x-cf-aspects: [buildings, resources]
  - id: Q4103
    resource: sources.csv
    x-cf-aspects: [buildings, research]
  - id: Q1424
    resource: sources.csv
    x-cf-aspects: [buildings, resources]
---
# Kleine Eisenmine and Kleines Stahlwerk

**IceWars evidence.** Can a planet with only a *Große Eisenmine* start a
*Kleines Stahlwerk*? The descriptions support two readings. The production
arithmetic is much better attested than the unlock condition.

## What one chain consumed

The *Kleine Eisenmine* article (revision 10325) reports a three-hour build
for 100 Eisen, 50 Stahl and 50 Energie. It employs ten people, produces
20 Eisen and uses one Energie per hour. The opening dialogue invents an
accidental discovery underground. The subsequent figures are wiki claims.
Neither the story nor the staffing figure establishes a one-time population charge.[^Q2894]

The *Kleines Stahlwerk* article (10307) describes the smallest tier turning
iron into 20 Stahl per hour before conversion bonuses. It explicitly mentions
Genetik and Staatsform as modifiers, without giving their sizes or stacking
order. It supplies neither an input quantity nor construction terms.[^Q3254]

The two tables in *Liste von Förderungsgebäuden* (11338) distinguish
construction duration from hourly expense. They agree with both output
figures. The small works takes three hours to build and uses 40 Eisen and
20 Energie per hour **including conversion**. Conversion settings affect
consumption. The comparison assumes 100% deposits (30% for ice) and no
genetic or government adjustment.[^Q3882]

**Calculation.** At those rates two small mines supply exactly one small
works. Net hourly output is 20 Stahl at an energy cost of 2 × 1 + 20 = 22.
The comparison says nothing about startup stocks, stoppages or storage.
For a control, the large mine takes eight hours and delivers 80 Eisen
for five Energie per hour. The large works takes eight hours and converts
160 Eisen and 80 Energie into 80 Stahl per hour. Two large mines plus
one large works therefore use 90 Energie against 88 for four small chains.[^Q3882][^Q2890]
The large mine article lists five workers, half the small mine's staffing.
That comparison excludes the unknown workforce of the works.[^Q3978][^Q2894]

## Which prerequisite counts?

- **Specific tier.** The small mine explicitly identifies itself as required
  for both steelworks. The large mine article requires Robotik for its own
  construction and gives no substitution rule.[^Q2894][^Q3978]
- **Any mine.** The overview uses *Eisenmine* for both works, adding research
  *VV4A* only for the large one. It shows a dash for the small mine and
  lists no research for the small works. A dash alone cannot establish
  unrestricted availability in every round.[^Q3882] *Eisenmine* and
  *Stahlwerk* have separate generic definitions.[^Q2999][^Q3263]
  *Forschung* also describes a generic chain from mine to works to
  Forschungslabor.[^Q4103]

**Inference.** *Die ersten Stunden* gives 150 Eisen, 50 Stahl, 50 Energie,
a deduction labelled *Fab* of 10 and three hours for an unqualified
*Stahlwerk*. The start context and duration suggest the small tier. Its
exact cost and staffing remain open. Neither a link nor the abbreviation
settles them.[^Q1424]

Look for a dated build menu or report from a colony that never owned
a small mine. Distinguish current ownership from prior construction.
These revisions span different edits and give no common effective round.
For the separate question of shortening the three hours see
[Baufreiminuten](construction-minutes.md). Return to the [pilot](README.md).

[^Q2894]: [Q2894](sources.csv) Z1-17
[^Q3254]: [Q3254](sources.csv) Z1
[^Q3882]: [Q3882](sources.csv) Z2-4, Z25-27, Z34-35
[^Q2999]: [Q2999](sources.csv) Z1
[^Q3263]: [Q3263](sources.csv) Z1
[^Q3978]: [Q3978](sources.csv) Z1-8
[^Q2890]: [Q2890](sources.csv) Z1
[^Q4103]: [Q4103](sources.csv) Z1-5
[^Q1424]: [Q1424](sources.csv) Z12-13
