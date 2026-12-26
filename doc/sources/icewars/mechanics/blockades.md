---
type: historical-mechanic
title: Unbekannte Flotten and blocked transports
sources:
  - id: Q2917
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q1410
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q2455
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3103
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3516
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4005
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4663
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4852
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q5169
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3223
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3408
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4198
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q5088
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3250
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4914
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q5221
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q5080
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q5020
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3102
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q5207
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q1307
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q5232
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4932
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4404
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q2969
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4991
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q0656
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q1732
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4938
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3147
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3833
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q5226
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q2545
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q5121
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
---
# Unbekannte Flotten and blocked transports

**A period-specific warning.** Revision 9104 opens by warning that
unknown changes may invalidate the entire account. Its retained
description and the earlier revision 8474 place unknown fleets
intermittently on occupied and empty sites in galaxies 4, 8, 12,
16 and 20. The authors recommend a ship scan before settlement.
No schedule, advance warning or lasting guarantee after a clear
scan is documented.[^Q2917][^Q1410]

## At which point does movement fail?

| Witness                                | Claimed effect                                                                                                                                                             | What remains unresolved                                                                 |
| -------------------------------------- | -------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | --------------------------------------------------------------------------------------- |
| *Unbekannte Flotten*                   | Every ship reaching a planet with these visitors is attacked. Transports in **both** directions are described as intercepted and destroyed.[^Q1410][^Q2917]                | Attack need not destroy every kind of ship. No dispatch or detection protocol.          |
| *Chronik Alpha 0.1337*                 | Describes planets inaccessible in both directions and widespread transporter losses.[^Q2455][^Q3103][^Q3516][^Q4005][^Q4663][^Q4852][^Q5169]                               | Retrospective shorthand cannot distinguish a rejected command from a failed voyage.     |
| *[Chaosgalaxie](../features/chaos.md)* | Outgoing resource shipments prevented until the aliens were removed. The same account excludes local [Stargates](../features/stargate.md).[^Q3223][^Q3408][^Q4198][^Q5088] | Clearance ends the stated obstacle. No replay of earlier orders or refund is described. |

For a relief shipment to a [stranded fleet](stationing.md), the first
account predicts danger even on approach. It supplies no exception
for friends, no ability to recall after interception and no guarantee
for ships already there. A blocked trip differs from a trip hidden
from the [target's scanner](fleet-warning.md). The gate example
cannot simply be placed in these galaxies.

## Follow one shipment

Send a [Systrans](../analyses/transporters.md) with 100 [Eisen](../resources/eisen.md) (100 freight units)
between two eligible colonies in the **same** system in galaxy 4.
Only one site gets visitors. Reverse direction for the second trial.
Keep reactor output at 100% to exclude overdrive losses. Hold ship,
fuel, free storage and permissions fixed. These are diagnostic cases
derived from the [freight rules](freight.md) and reports above. No
paired voyage log survives in these accounts.[^Q3250][^Q4914][^Q1410][^Q2917][^Q3223]

| Phase                               | Into the site                                                                         | Out of the site                                                                                                            | First useful observation                                                                                                                                   |
| ----------------------------------- | ------------------------------------------------------------------------------------- | -------------------------------------------------------------------------------------------------------------------------- | ---------------------------------------------------------------------------------------------------------------------------------------------------------- |
| Before a sighting                   | Try a normal delivery.                                                                | Reverse it with the same load.                                                                                             | Match sender stock and a flight entry to recipient stock. A quiet scanner alone proves neither passage nor receipt.[^Q5221][^Q5080][^Q5020]                |
| Visitors present                    | Arrival should draw fire. The transport account predicts destruction.[^Q1410][^Q2917] | The galaxy account only establishes inability to send goods. Interception would also explain non-delivery.[^Q4198][^Q2455] | An accepted departure from the occupied world rules out universal refusal at dispatch. A refusal message on a valid order would locate an earlier check.   |
| Already flying when visitors appear | Arrival wording puts even this ship at risk.[^Q1410]                                  | A ship already clear of the world may escape. No check time is given.[^Q2917]                                              | Compare arrival and loss times with independently confirmed occupation. A completed delivery through a still occupied site challenges blanket destruction. |
| After clearance                     | Try a fresh approach.                                                                 | Try a fresh export. Removal is the stated end of the obstacle.[^Q3223]                                                     | Separate a new dispatch from any old order. Later receipt alone cannot establish automatic resumption.                                                     |

**Three witnesses.** The sender could distinguish refusal, debit and
departure. An observer could compare ship scans before and after the
order. A later *Sondieren* guide allows failed and incomplete scans.
The recipient could check actual stock and any combat report.
A generic *Kampfbericht* describes participants, losses and loot. Its
availability for an alien interception is unknown. A destroyed transport
does not settle whether goods were lost, salvaged or refunded. No cargo
or fuel ledger, warning interval, interception location, ordering of
simultaneous events or retry delay is given.[^Q5020][^Q3102][^Q1410][^Q2917]

**Settlement after a clear scan.** Even a successful ship scan could
precede a visit to an empty site. Check that the site remains unclaimed
and free of bases. Look for an attack before inferring why the colony
failed. The introduction tells of lost colony ships. The practical
section predicts attack on arrival but never makes every colony ship
loss certain. Compare [settlement prerequisites](colonisation.md) and
the explicitly decorative *[Ionensturm](../features/ionensturm.md)*.[^Q5207][^Q1410][^Q2917][^Q1307][^Q5232]

## Could the visitors be driven off?

The writers report four enemy classes. The earlier account supplies
no detailed data. The later one singles out a sturdy, usually solitary
*Mutterschiff* and recommends destroying it. Production of smaller
ships is the writer's inference. A second small ship beside the same
survivor could also have arrived from elsewhere. No timed loss and
replacement sequence, cost, base or guarantee of lasting clearance is
given.[^Q1410][^Q2917]

- The claimed **near-total resistance to electrical weapons** rests on
  summaries of fights. [Kronk](../ships/kronk.md) and [Shark](../ships/shark.md) allegedly did no damage.
  Hunter, [Victim](../ships/victim.md) and [Vendeta](../ships/vendeta.md) are discouraged without equivalent damage
  figures. First-generation ships such as [Big Daddy](../ships/big-daddy.md) reportedly succeeded.
  Neither revision links an encounter report with force sizes, hit counts,
  damage or losses. The two versions largely repeat one account.[^Q1410][^Q2917]
- Those names identify opponents of the visitors. The ship tables call
  Kronk and Big Daddy battleships, Shark a fighter, Hunter and Victim
  corvettes and Vendeta a destroyer. Even the Victim prose says frigate
  where its table says corvette. The [unit export](../../icewars-ships.md)
  cannot supply the four enemy identities or calibrate resistance.
  Ordinary Shark raids alongside Big Daddies tell us little about this
  matchup.[^Q4932][^Q4404][^Q2969][^Q4991][^Q0656][^Q1732][^Q4938]

## Which round?

- The chronicle and galaxy descriptions place the outbreak in
  Alpha 0.1337 (round six). Q2917 reports no sightings **yet** in
  0.696. Its chronicle later reports no recurrence in that round.[^Q5169][^Q3223][^Q2917][^Q3147][^Q3833][^Q5226]
- *Chaosgalaxie* shifts its open speculation from 0.696 to round
  ten. Neither prediction documents a return. A warning in a
  late-starter guide is absent in the reworked advice. Silence there
  cannot date removal either.[^Q3223][^Q3408][^Q4198][^Q5088][^Q2545][^Q5121]
- No reviewed passage establishes a blockade rule for Runde XII
  or Runde 666. Compare the [round boundaries](../history/round-history.md) and
  the separate evidence for [pirates and Sirius Corp](../analyses/non-player-actors.md).[^Q5226]

<!-- icewars:links -->

[IceWars](../README.md) › [Mechanics](README.md)

**Referenced by**

- [Kronk](../ships/kronk.md)
- [Raid losses, protected stock and delivery](../scenarios/raid-stock.md)
- [Rundenlänge and the two alien chronicles](../history/round-history.md)
- [Stationieren, defence and getting home](stationing.md)
- [Who acted in IceWars? Aliens, Piraten and Sirius Corp](../analyses/non-player-actors.md)

<!-- /icewars:links -->

[^Q2917]: [Q2917](../sources.csv) Z1, Z15-24, L80, L87-91
[^Q1410]: [Q1410](../sources.csv) Z9, Z13-21, L56, L63-67
[^Q2455]: [Q2455](../sources.csv) Z4
[^Q3103]: [Q3103](../sources.csv) Z10
[^Q3516]: [Q3516](../sources.csv) Z10
[^Q4005]: [Q4005](../sources.csv) Z10
[^Q4663]: [Q4663](../sources.csv) Z10
[^Q4852]: [Q4852](../sources.csv) Z10
[^Q5169]: [Q5169](../sources.csv) Z9
[^Q3223]: [Q3223](../sources.csv) Z1-4
[^Q3408]: [Q3408](../sources.csv) Z1-4
[^Q4198]: [Q4198](../sources.csv) Z1-4
[^Q5088]: [Q5088](../sources.csv) Z1-4
[^Q3250]: [Q3250](../sources.csv) Z1-4, Z7, Z9-12
[^Q4914]: [Q4914](../sources.csv) Z6-10
[^Q5221]: [Q5221](../sources.csv) Z1-4
[^Q5080]: [Q5080](../sources.csv) Z1-3
[^Q5020]: [Q5020](../sources.csv) Z15-24
[^Q3102]: [Q3102](../sources.csv) Z1
[^Q5207]: [Q5207](../sources.csv) Z10-12
[^Q1307]: [Q1307](../sources.csv) Z4-5
[^Q5232]: [Q5232](../sources.csv) Z4-5
[^Q4932]: [Q4932](../sources.csv) Z3
[^Q4404]: [Q4404](../sources.csv) Z3
[^Q2969]: [Q2969](../sources.csv) Z3, Z16-20
[^Q4991]: [Q4991](../sources.csv) Z3, Z17
[^Q0656]: [Q0656](../sources.csv) Z1
[^Q1732]: [Q1732](../sources.csv) Z3, Z15-16
[^Q4938]: [Q4938](../sources.csv) Z3
[^Q3147]: [Q3147](../sources.csv) Z9-10
[^Q3833]: [Q3833](../sources.csv) Z9-10
[^Q5226]: [Q5226](../sources.csv) Z6-13
[^Q2545]: [Q2545](../sources.csv) Z3
[^Q5121]: [Q5121](../sources.csv) Z1-5
