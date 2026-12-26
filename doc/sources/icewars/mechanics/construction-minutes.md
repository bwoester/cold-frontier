---
type: historical-mechanic
title: Baufreiminuten
sources:
  - id: Q0216
    resource: ../sources.csv
    x-cf-aspects: [mechanics, history]
  - id: Q2401
    resource: ../sources.csv
    x-cf-aspects: [mechanics, history]
  - id: Q1424
    resource: ../sources.csv
    x-cf-aspects: [research, mechanics]
  - id: Q5225
    resource: ../sources.csv
    x-cf-aspects: [mechanics, buildings, resources]
  - id: Q2866
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4123
    resource: ../sources.csv
    x-cf-aspects: [mechanics, planets, history]
  - id: Q5179
    resource: ../sources.csv
    x-cf-aspects: [mechanics, planets, history]
  - id: Q4946
    resource: ../sources.csv
    x-cf-aspects: [mechanics, combat, society, history]
  - id: Q4930
    resource: ../sources.csv
    x-cf-aspects: [mechanics, combat, society, history]
  - id: Q5226
    resource: ../sources.csv
    x-cf-aspects: [history]
  - id: Q0692
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q1187
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q2572
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3334
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4134
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4795
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q0050
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q1408
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3142
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3185
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3641
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q5054
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q2908
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q5119
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q0091
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q0234
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q0691
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q1045
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q1125
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q1333
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q1490
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q2580
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q2611
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
---
# Baufreiminuten

**IceWars evidence.** A balance of construction minutes (BFM) could shorten
a build. Three different questions matter. How did the balance arise?
On which planet could it be spent? Which buildings were eligible at redemption?

## Starting, spending and queueing

The December 2004 and February 2005 texts (no recovered revisions)
and 8450 give an unspecified initial grant and one extra minute per
six elapsed minutes for late entrants. They also name research and
genetics. Revision 8780 adds occasional grants after extended outages.
The *BFM* redirects lead to the same later wording. No starting amount
or rounding rule is supplied.[^Q0216][^Q0692][^Q1187][^Q2401][^Q2572][^Q3334][^Q4134][^Q4795]

*Bauen* shows a toggle. With use enabled and enough credit the build
takes 15 minutes. In its *[Kleines Stahlwerk](../buildings/kleines-stahlwerk.md)* example the debit is
180 − 15 = 165 and the balance falls from 800 to 635. The 800 is an
example. The 15-minute floor is more specific than the
[player's tentative recollection](../../../game-design/icewars-references.md#player-recollection--free-construction-minutes)
of five or fifteen minutes.[^Q0050][^Q5225][^Q2401]

*Schnellstart* tells a late entrant to check the active setting,
click once, adjust taxes towards stable satisfaction during the wait
and order another mine after 15 minutes. It suggests tents if labour
runs short and a goal of at least five mines. These are instructions,
including an illustrative 20% tax rate. They support automatic use
when enabled for an immediate order. They show no separate redemption
click or unconditional default.[^Q1408][^Q3142][^Q3185][^Q3641][^Q5054]
A profile option disables use when an order empties the balance.
A sitter may have permission to change the setting.[^Q2866][^Q2908]

## If an order waits

The minutes article warns that the [queue surcharge](construction-orders.md)
also consumes extra minutes. The warning against queueing is strategy.[^Q0216][^Q2401]
Take a 180-minute job in second place. With the ordinary time surcharge
the forecast is 198 minutes. **If** the 15-minute floor is applied last,
183 BFM would leave 15 minutes of work after promotion. That is 18 more
BFM than for the immediate order. Adding 10% to the immediate debit
instead would give 181.5. The warning alone cannot settle that difference
or fractional credits.[^Q5225][^Q5119]

**Boundary test.** Enable use with 170 BFM when placing that second
order, then switch it off before the first finishes. Is anything held
or spent at admission? Is use checked again on promotion? If the setting
stays on, spending all 170 against 198 would leave 28 minutes. Refusing
a partial debit would leave 198. Neither result is attested. The
deactivation option cannot tell us whether the final debit was exact.
There is no demonstrated way to accelerate a running job manually,
or to recover credit by cancelling it.[^Q2401][^Q2866][^Q5225]

## What could a player earn by choosing a different opening?

*Die ersten Stunden* suggests obtaining *Bautechnik* for minutes.
The alternative of six mines before steel delays research and the award,
potentially gaining [cheaper research](research-penalty.md). The guide
even suggests filling a labour gap with a solar panel order. A third
strategy pursues an early score with small houses. Three points in
15 minutes versus six in three hours implies 12 versus two points
per hour of uninterrupted construction. The author's leaderboard
prediction depends on competition. None of these strategies quantifies
the *Bautechnik* grant.[^Q1424]

## How the two Ikea choices changed

- In early versions *[Meister des Ikea](../genetics/meister-des-ikea.md)* (5 points) converts all idle
  time but limits use to extraction. *[Der Lehrling von Ikea](../genetics/der-lehrling-von-ikea.md)* (4)
  converts one sixth on the home planet for any building. This fraction
  concerns idle time, independently of the late entrant grant.[^Q0091][^Q0234][^Q0691]
- The October 2005 account switches the restriction to the apprentice
  (5 points), with 90% through hour 96 and 80% for the next ten. The
  master (9) gets 80%. Revision 7538 changes the apprentice to 100%
  through hour 72, then 80% for ten hours. It restricts all minutes
  and calls the master's balance planet-bound.[^Q1045][^Q1125]
- Account-wide idle wording appears for both choices. Revision 9170
  changes the apprentice to local accrual while retaining account wording
  for the master. Even 9669 combines that wording with planet-bound
  spending. A local balance alone cannot prove a local trigger.[^Q1333][^Q1490][^Q2580][^Q2611]

Two [Genetik accounts](../analyses/genetic-unlocks.md#genetik) (11868 and 12916) describe mutually exclusive
choices. Their editorial note reports an observation of accrual per idle
planet and disputes an earlier account-wide reading. Other planets could
still be building. This is community testimony, with no server trace.[^Q4123][^Q5179]

- *Der Lehrling von Ikea* (5 points) credits 100% for the first 72 continuous
  idle hours. The example credits the next ten at 80% and describes further
  drops every ten hours. Building resets the timer. The eventual floor and
  later drop calculation are unclear. Credit stays local. Even previously
  held and war-related minutes are restricted to *Förderungsanlagen*.
  Additional *Baugruppe* choices extend eligibility to categories including
  research, storage and defence.[^Q5179]
- *Meister des Ikea* (9 points) gives 80% locally for any building.
  The Club Card sequence lists 85%, 90% and 100%. For the apprentice,
  *[Einführung von Montageanleitungen](../genetics/anleitungen.md)* delays tapering by 48 hours to day
  five. Activation warnings describe loss of accrued minutes on idle
  planets. Whether this reaches already booked balances is unclear.
  The master's base description does not specify the apprentice's taper.[^Q4123][^Q5179]

**Interpretation.** A change can affect what an existing balance buys as
well as the rate of new credit. Compare a planet midway through idle hour
73 with a second one still building. A before-and-after balance for each
would help distinguish an unposted interval from stored credit.

## Bomb damage and round limits

Follow the [war terms and a replacement order](bomb-recovery.md#which-terms-did-the-alliances-accept)
to distinguish eligibility at peace from spending later.

*Krieg V2* explicitly warns that its description concerns **0.696**
and was already out of date. It describes an optional 0–100% conversion
after war, based on destroyed buildings' construction time including genetic
and local modifiers. Membership at capitulation matters. A rate below
95% is listed among grounds for rejecting the proposal.[^Q4946]

*Krieg V3 - War of the Universe* shows 95% as an option, calls the range
conjectural and treats membership as a suboption. Its text says no option
is preselected. Neither account establishes a universal reimbursement,
its destination planet or an unchanged entitlement in round XII.[^Q4930]
*Rundenlänge* puts 0.696 in 2007–08 and XII in 2012–13.[^Q5226]
The May 2013 *Genetik* edit still mentions war credit. Its overlap with
the 2010 passage supports continuity of wording only.[^Q4123][^Q5179]

[Queue upgrades and their expiry](../analyses/construction-modifiers.md)

<!-- icewars:links -->

[IceWars](../README.md) › [Mechanics](README.md)

**Referenced by**

- [Abkürzungsfimmel and the meaning of player reports](../analyses/player-shorthand.md)
- [Bauen and the Bauschleife](construction-orders.md)
- [Baufreiminuten balance](../resources/baufreiminuten-balance.md)
- [Bomb losses and post-war recovery](bomb-recovery.md)
- [Construction time, price and queue capacity](../analyses/construction-modifiers.md)
- [Forschungsmodifikator and research gates](research-output.md)
- [Genetik prices, combinations and changes](genetics.md)
- [Kleine Eisenmine](../buildings/kleine-eisenmine.md)
- [Krieg, declarations and peace terms](war-declarations.md)
- [Opening choices under Noobschutz](../strategies/opening-strategies.md)
- [Permanent Genetik choices and one-time grants](../analyses/genetic-unlocks.md)
- [Player shortcuts, warnings and order settings](player-controls.md)
- [Pushen, late entry and Raumstation deliveries](../scenarios/research-support.md)
- [Recycling after destruction](recycling.md)
- [What counted as a resource in IceWars?](../analyses/resource-quantities.md)

<!-- /icewars:links -->

[^Q0216]: [Q0216](../sources.csv) Z1-8
[^Q2401]: [Q2401](../sources.csv) Z1-9
[^Q1424]: [Q1424](../sources.csv) Z32-48
[^Q5225]: [Q5225](../sources.csv) Z39-46, Z48-61
[^Q2866]: [Q2866](../sources.csv) Z32-33
[^Q4123]: [Q4123](../sources.csv) Z26-32, Z93-96
[^Q5179]: [Q5179](../sources.csv) Z25-34, Z66-104
[^Q4946]: [Q4946](../sources.csv) Z1, Z13-25, Z31-35
[^Q4930]: [Q4930](../sources.csv) Z1-13
[^Q5226]: [Q5226](../sources.csv) Z6-12
[^Q0692]: [Q0692](../sources.csv) Z1-8
[^Q1187]: [Q1187](../sources.csv) Z1-9
[^Q2572]: [Q2572](../sources.csv) Z1-9
[^Q3334]: [Q3334](../sources.csv) Z1-9
[^Q4134]: [Q4134](../sources.csv) Z1-9
[^Q4795]: [Q4795](../sources.csv) Z1-9
[^Q0050]: [Q0050](../sources.csv) Z11-13
[^Q1408]: [Q1408](../sources.csv) Z1-11
[^Q3142]: [Q3142](../sources.csv) Z1-11
[^Q3185]: [Q3185](../sources.csv) Z1-11
[^Q3641]: [Q3641](../sources.csv) Z1-11
[^Q5054]: [Q5054](../sources.csv) Z1-11
[^Q2908]: [Q2908](../sources.csv) Z19-20
[^Q5119]: [Q5119](../sources.csv) Z11-21
[^Q0091]: [Q0091](../sources.csv) Z7-8, Z15-16
[^Q0234]: [Q0234](../sources.csv) Z14-17, Z34-38
[^Q0691]: [Q0691](../sources.csv) Z14-17, Z37-41
[^Q1045]: [Q1045](../sources.csv) Z14-17
[^Q1125]: [Q1125](../sources.csv) Z14-17
[^Q1333]: [Q1333](../sources.csv) Z15-19
[^Q1490]: [Q1490](../sources.csv) Z18-22
[^Q2580]: [Q2580](../sources.csv) Z20-23, Z53-54
[^Q2611]: [Q2611](../sources.csv) Z26-32
