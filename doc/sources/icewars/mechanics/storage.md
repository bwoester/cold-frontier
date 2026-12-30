---
type: historical-mechanic
title: Lager and the last free slot
sources:
  - id: Q0079
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q0206
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q0729
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q2392
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q2584
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q2797
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3496
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4131
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4801
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q0060
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3114
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q0057
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3333
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q1331
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q5008
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q2941
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3556
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3634
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4971
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4881
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3234
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q2505
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q2651
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3529
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3688
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4229
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4345
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q5192
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
---
# Lager and the last free slot

**What stopped?** In [Lager](../buildings/lager.md) the author says that no further extraction is
possible once the store is full, even though the rate stays on screen.
The sentence in revision 8819 belongs to the general storage paragraph
(edited 12 April 2007, captured 23 April, HTML line 58). It names no
remote base. Reading it as ordinary colony advice fits the separate
[Robotermining](robot-mining.md) instructions.[^Q2392]

*Fallen* also warns that the display can show potential production.
Its full-store wording closely follows *Lager*. Treat this as a parallel
warning, possibly copied. The same list mentions misleading research and
conversion displays without power. The early version names [Stahl](../resources/stahl.md) and VV4A,
the later one adds [Wasser](../resources/wasser.md).[^Q0060][^Q3114] *Produktionsübersicht* separates
income from upkeep, conversion and resident expenses. A displayed positive
income need not even mean positive net flow. Compare the
[display warnings across revisions](production-display.md).[^Q3234]

See [what counted as a resource](../analyses/resource-quantities.md) for the difference
between available, reserved and protected goods.

## Which limit?

[Kolonisation](../analyses/colony-ships.md#what-could-the-colony-use) assigns a new colony **5,000 each** for Wasser, [Eis](../resources/eis.md),
[chemische Elemente](../resources/chemische-elemente.md) and [Energie](../resources/energie.md), and unlimited [Eisen](../resources/eisen.md), Stahl and VV4A.
It recommends bringing water and expansion materials first and staging
the rest. A normal colony ship supplies a [Kolozentrale](../buildings/koloniezentrale.md) with some iron,
power and steel conversion plus an Eiscrusher and [Tauchsieder](../analyses/colony-ships.md#what-could-the-colony-use). The
interstellar case lacks the latter pair. The later account suspends
deductions during construction of the centre, without enumerating them.[^Q0057][^Q3333]
A Bunker protects stock within storage. It adds no space.[^Q1331]

The nine *Lager* states all retain the display warning. Their capacity
descriptions differ.

- Two early renderings name Eis, Wasser and chemical elements and say both
  price and capacity double per level. Silence on power leaves its earlier
  limit open.[^Q0079][^Q0206]
- The 2005 edit includes Energie. Price doubles, capacity rises by 5,000,
  then the text gives `(n−1)+10000` from level three. It leaves the meaning
  of the preceding term unclear.[^Q0729]
- Revision 8819 keeps price doubling and says storage construction earns
  no Highscore points. Read literally as an **increment** at level n, its
  rule for chemicals and power gives `5,000 × (n(n−2)+2)`, half for ice
  and water. For n = 1, 2 and 3, the calculated capacity increases for
  chemicals and power are 5,000, 10,000 and 25,000 respectively. The text
  does not establish level numbering relative to the starting allowance.[^Q2392]
- The more heavily linked 9401 and an undated witness retain that rule.[^Q2584][^Q2797]
  The three 10396 layouts change redirect marking, link paths or the
  page wrapper without adding an operational qualification.[^Q3496][^Q4131][^Q4801]

**Strategy testimony.** A Buddler guide recommends a day's buffer on
gas and ice worlds and little storage for an iron specialist. Another
guide anticipates daily imports to poor worlds.[^Q5008][^Q3556] The
Mantarrochen guide describes overflowing power from orbital generation,
suggests flying some away and warns that large stores invite raids.
This may describe lost potential or actual excess. Power generation
alone cannot settle what happens underground.[^Q2941]

## Delivery is a separate event

For an example with a simultaneous attack, see [raid losses and delivery](../scenarios/raid-stock.md).

*Kampfbasis* 10966 requires transfer from orbit for storage-bound
resources. Revision 11802 explicitly names chemical elements and contrasts
colony access. Alpha, Beta and Gamma start at 50,000, 500,000 and
5,000,000 respectively per listed store. Transfer per hour is four times
**base** capacity, hence 15 minutes for one base load. Expandable storage
does not establish higher throughput. Neither account resolves access
during transfer, nor supplies a mining rule for a combat base. Both
exclude extraction there. See the [water exceptions](conversion.md).[^Q3634][^Q4971]

## What would distinguish a stop from waste?

These are diagnostic comparisons. No matched play log accompanies the
warnings.[^Q2392][^Q3114]

- **Empty, with room.** Z7 credits 50 iron over five minutes at 600/h,
  starting at 1,000. From zero, the same 50 is an extrapolation.
  Iron is a useful time control with no binding cap.
  It cannot test the last slot of an ice store.[^Q4881][^Q3333]
- **Full and idle.** Take the author's stop claim seriously. Without
  withdrawals there is no evidence for additional spendable stock. Both
  zero work and work followed by loss could leave the same display and
  balance. Gross units, discarded units, work, energy and [ice density](ice-extraction.md)
  change remain unmeasured.[^Q2392]
- **Zero capacity.** No matched case. An unlimited metal store, a full
  positive store and a colony under construction are poor substitutes.[^Q3333]
- **Withdraw one repeatedly, then expand.** Neither immediate restart,
  delayed recalculation, partial throttling nor recovery of earlier
  output is documented. Try a staffed, powered ice colony above its
  floor. Record stock, conversion debits, power and successive scans
  against an idle twin. Vary the interval and keep refreshes identical.
- **Delivery at completion.** Repeat with a shipment filling the last
  slot when a mine or store finishes. Check cargo left in orbit, usable
  stock, losses and the first subsequent credit separately. The advice
  to stagger shipments supplies no tie order.[^Q3333][^Q4971]

## Why even a scan matters

For the dates of the guide and the earlier link to it, see
[the May 2007 directory](../history/wiki-navigation.md#what-did-the-may-links-add).

*Ressourcenproduktionsberechnung* describes elapsed-time updates using
the last rates and more precision than normally displayed. In its
ten-hour example (Z12) population caps midway, but water still gains 200
at the old net 20/h. Applying the new 10/h after five hours would
give 150 instead. A newly finished mine, however, earns from completion
even during absence (Z16). A single blanket rule for all changes would miss
one of those examples.[^Q4881]

Both readings, including all checked layouts of revisions 9461
and 11971, also contrast the mine with an orbital habitat. The display
can still show full satisfaction alongside a negative change after
construction. In the two-colony example one hour of −100 Credits takes
1,000 to 900 in the building view. Updating the other colony adds 300,
giving 1,200. A single-colony figure need not reflect all earnings.
The example gives no rule for deciding whether to accept a new
[building order](construction-orders.md) in between.[^Q2505][^Q2651][^Q3529][^Q3688][^Q4229][^Q4345][^Q4881][^Q5192]

In Z15 the author includes logins, sitters, scans and raids as update triggers,
with the affected planet distinguished from the all-colony view. Two
planets can even show their [account credit changes](taxes.md#which-balance-pays)
at different times.
A weekend comparison needs the intervening actions as well as both
balances. Whether mining depletion or [input shortages](conversion.md)
were recalculated this way remains open.[^Q4881]

[Delivery and retrieval](freight.md)

<!-- icewars:links -->

[IceWars](../README.md) › [Mechanics](README.md)

**Referenced by**

- [Bauen and the Bauschleife](construction-orders.md)
- [Bevölkerung, housing and crews](population.md)
- [Chemische Kriegsführung and recovery of orbital yards](../scenarios/orbital-recovery.md)
- [Eisabbau and changing Eisdichte](ice-extraction.md)
- [Eisen](../resources/eisen.md)
- [Energiemangel and other supply failures](shortages.md)
- [From Eisen to Stahl](../scenarios/iron-and-steel.md)
- [Handelsgesellschaft and the monarch's trade limit](../analyses/trade-storage.md)
- [Koloniezentrale](../buildings/koloniezentrale.md)
- [Lager](../buildings/lager.md)
- [Mondbergwerk](../buildings/mondbergwerk.md)
- [Produktionsübersicht and Fallen](production-display.md)
- [Raid losses, protected stock and delivery](../scenarios/raid-stock.md)
- [Reading the Liste von Förderungsgebäuden](../analyses/production-buildings.md)
- [Robotermining at a full Ressbasis](robot-mining.md)
- [Stahl](../resources/stahl.md)
- [Starting a colony without power or fuel](../scenarios/cold-start.md)
- [Umwandlung from input to output](conversion.md)
- [What arrived with a colony ship?](../analyses/colony-ships.md)
- [What can Hauptseite tell us about play?](../history/wiki-navigation.md)
- [What counted as a resource in IceWars?](../analyses/resource-quantities.md)
- [Who could see, stop or retrieve a shipment?](freight.md)

<!-- /icewars:links -->

[^Q0079]: [Q0079](../sources.csv) Z1
[^Q0206]: [Q0206](../sources.csv) Z1
[^Q0729]: [Q0729](../sources.csv) Z1
[^Q2392]: [Q2392](../sources.csv) Z1, L58-61
[^Q2584]: [Q2584](../sources.csv) Z1
[^Q2797]: [Q2797](../sources.csv) Z1
[^Q3496]: [Q3496](../sources.csv) Z1
[^Q4131]: [Q4131](../sources.csv) Z1
[^Q4801]: [Q4801](../sources.csv) Z1
[^Q0060]: [Q0060](../sources.csv) Z2-5
[^Q3114]: [Q3114](../sources.csv) Z2-5
[^Q0057]: [Q0057](../sources.csv) Z12-18
[^Q3333]: [Q3333](../sources.csv) Z25-32
[^Q1331]: [Q1331](../sources.csv) Z1-2
[^Q5008]: [Q5008](../sources.csv) Z13-18, Z25-26
[^Q2941]: [Q2941](../sources.csv) Z18-19
[^Q3556]: [Q3556](../sources.csv) Z6
[^Q3634]: [Q3634](../sources.csv) Z44-53
[^Q4971]: [Q4971](../sources.csv) Z56-65
[^Q4881]: [Q4881](../sources.csv) Z6-9, Z12-16
[^Q3234]: [Q3234](../sources.csv) Z10
[^Q2505]: [Q2505](../sources.csv) Z1-9, Z12-16
[^Q2651]: [Q2651](../sources.csv) Z1-9, Z12-16
[^Q3529]: [Q3529](../sources.csv) Z1-9, Z12-16
[^Q3688]: [Q3688](../sources.csv) Z1-9, Z12-16
[^Q4229]: [Q4229](../sources.csv) Z1-9, Z12-16
[^Q4345]: [Q4345](../sources.csv) Z1-9, Z12-16
[^Q5192]: [Q5192](../sources.csv) Z1-9, Z12-16
