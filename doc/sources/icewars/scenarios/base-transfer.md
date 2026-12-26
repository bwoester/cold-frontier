---
type: historical-scenario
title: From orbital delivery to the first fuelled departure
sources:
  - id: Q3634
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4971
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q2392
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q0630
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4975
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4998
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3250
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q5041
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4276
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q5221
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q5096
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q5004
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4620
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q1054
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q5204
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q5226
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q2289
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q0403
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q1104
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q2870
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
---
# From orbital delivery to the first fuelled departure

**When could a fleet use a delivery?** For [Chemie](../resources/chemische-elemente.md) transported
to a built *Kampfbasis*, arrival was too early according to both
general accounts. The fuel first had to enter storage from orbit.
The wiki times the filling of an empty basic store. It leaves the
first **spendable** increment undated.[^Q3634][^Q4971]

## What was being timed?

The June 2008 edit (Q3634, revision 10966, captured April 2009)
covers *lagergebundene Ressourcen*. The June 2010 edit (Q4971,
11802, captured November 2013) singles out *chemische Elemente*.
Both contrast colonies. The narrower wording leaves the treatment
of [Energie](../resources/energie.md) and [Eis](../resources/eis.md)/[Wasser](../resources/wasser.md) open. The ordinary storage account lists
all four resources but discusses production at capacity. Its
wording cannot settle incoming [freight](../mechanics/freight.md). There is
no matched round XII dispatch here.[^Q3634][^Q4971][^Q2392]

The rows for *Chemielager*, *Eis/Wasserlager* and *Energielager*
each give the amount below. One *Temp. Lagertransfer* row follows
them. The HTML puts the hourly units on this row. Gamma's separate
article gives the magnitude without the time unit. Alpha and Beta
corroborate the basic amounts.[^Q3634][^Q4971][^Q0630][^Q4975][^Q4998]

| Type  | Per listed store | Listed units/h | One store | Half       | Twice basic |
| ----- | ---------------- | -------------- | --------- | ---------- | ----------- |
| Alpha | 50,000           | 200,000        | 15 min    | 7 min 30 s | 30 min      |
| Beta  | 500,000          | 2,000,000      | 15 min    | 7 min 30 s | 30 min      |
| Gamma | 5,000,000        | 20,000,000     | 15 min    | 7 min 30 s | 30 min      |

**Calculation.** Divide load by uninterrupted hourly throughput
and multiply by 60 for minutes. The authors tie throughput to four
times **basic** capacity. The 15-minute result agrees with the
later text. The other columns assume the same rate and enough
room. A full doubled store would still take 15 minutes if upgrades
also doubled throughput. A fixed 15-minute hold per consignment
could agree on the basic load yet disagree on both other tests.
No expansion example establishes either alternative.[^Q3634][^Q4971][^Q4975]

## Follow the goods

1. **Load.** Send compatible ships. With the published cargo
   weights, 25,000 Chemie occupies 75,000 class 1 freight units.
   The same amount of Energie occupies 25,000 class 2 units.
   Budget flight fuel separately. The base ship cannot carry this
   consignment.[^Q3250][^Q5041][^Q0630]
2. **Arrive.** Record the target and order. The small communications
   installation can reveal an incoming fleet or its goods depending
   on level. Neither a sighting nor a base's
   [built-in equipment](../mechanics/base-services.md) documents a receipt.
   The transport account leaves open whether the orbital amount
   remains aboard, moves to separate custody or is partly returned.[^Q4276][^Q4971][^Q5041]
3. **Try to spend.** Hold route, ships, reactor output and action
   fixed. Record the quote, acceptance, resource debit and actual
   departure separately. Route and output affect fuel. An order
   confirmation with unchanged coordinates is weak evidence of
   movement.[^Q5221][^Q5096][^Q5004]
4. **Control.** For a stranded parked fleet, the guide sends class 1
   carriers to *station* at the fleet with Chemie for both groups,
   then withdraws them together. This differs from delivering into
   a built store. Neither a bypass for base deliveries nor a need
   to wait 15 minutes for every [parked fleet](../mechanics/stationing.md)
   follows. The mining guide separately requires enough Chemie for
   return. Q5204 retains that advice in an August 2012 edit
   during XII (28 April 2012 to 27 April 2013), captured in 2014.
   This dates the advice for a resource base, leaving the timing
   of combat-base credit open.[^Q5004][^Q4620][^Q1054][^Q5204][^Q5226]

## Which observation would distinguish the models?

**Counterfactual tests.** Start each run independently with empty
Alpha storage, one accepted 50,000 Chemie load at time zero, no
other demand and a hypothetical quote of 10,000 Chemie. Assume
proportional credit up to the cap and immediate debit on success.
The values are predictions from the rate above, with no historical
tick, order priority or rounding rule assumed.[^Q4971]

| Time after arrival | Still in orbit | Usable before attempt | Test for a 10,000 departure                             |
| ------------------ | -------------- | --------------------- | ------------------------------------------------------- |
| 2 min 51 s         | 40,500         | 9,500                 | Short by 500                                            |
| 3 min              | 40,000         | 10,000                | Exactly enough if credited first and equality qualifies |
| 3 min 9 s          | 39,500         | 10,500                | Would leave 500 usable                                  |
| 15 min             | 0              | 50,000                | Would leave 40,000 usable                               |

The nine-second offsets give whole quantities. Also probe just to
either side of the exact threshold at the available clock precision.
A single release at completion would fail all three early attempts.
A 25,000 load released together after 7 min 30 s distinguishes
completion at the listed rate from a fixed quarter-hour hold.
Record the first successful send again at the completion boundary,
including whether a simultaneous withdrawal was processed first.

**Two shipments.** Deliver 25,000 Chemie at zero and another
25,000 three minutes later. At 7 min 30 s, a shared rate serving
the first load first would credit 25,000 and zero. Equal sharing
after the second arrival would credit 17,500 and 7,500. Both show
25,000 total, so inspect individual residuals or interrupt one
shipment. Independent rates would credit 25,000 and 15,000.
At 10 min 30 s compare 35,000 total shared with 50,000 independent.
These numbers assume progressive credit throughout.

**Two resources.** Instead send 25,000 each of Chemie and Energie
at zero. After 7 min 30 s, equal sharing predicts 12,500 each.
Independent resource rates predict 25,000 each, as would independent
shipment rates. Repeat with two loads of the same kind to separate
those cases. Check Energie immediately too. The later text could
also fit instant energy use.[^Q3634][^Q4971]

**No room.** Start full with 10,000 more offered. Try withdrawing
10,000 just before arrival, at arrival in both orders, and three
minutes later. Immediately after an isolated successful withdrawal
40,000 remains. If the load waits and work starts only with space,
refilling takes three more minutes. Test an immediate refill for
work already done in orbit, or inspect the sender for refusal or
return. Capacity alone locates none of the excess. Repeat with
an expansion or a shield hit in place of withdrawal. The shield
can demand both fuel types.[^Q4971][^Q2289]

## Interrupt at three minutes

**Balance each resource separately.** Start with the accepted
load once. Add opening stock and any verified new recovery from
dismantled assets. Subtract remaining ship cargo, separate orbital
stock, usable stock, goods on departing or returning ships, paid
fuel and verified destruction. The remainder is unexplained.
Count each unit in only one place. Add any separately reserved units to the
accounted amounts if they are excluded from usable stock.

In the single-load test just before dispatch, 50,000 is accounted
for by 40,000 in orbit and 10,000 usable. After a successful exact
debit the split would be 40,000 orbital, zero usable and 10,000
paid. If instead the owner packs before sending and only 10,000
can be traced aboard another ship, **40,000 remains unexplained**.
Finding it still aboard the original transporter would close the
balance. A missing display alone cannot classify it as destroyed.

- **Pack.** The module and on-site fleet become stationed. The
  account directing resources to a fleet does not define whether
  the 40,000 in transit qualifies. Check carrier class, room,
  ownership and material recovery separately. A parked base ship
  alone is a poor explanation for recovered cargo.[^Q0630][^Q0403][^Q1104][^Q4971]
- **Abandon.** A colony has its own no-fleet loss statement.
  Compare identical cargo approaching a colony and a base. The
  colony statement leaves the fate of goods still en route open
  and supplies no transfer clock.[^Q0403][^Q1104][^Q3634]
- **Destroy.** A successful *Plop* removes the site. No equivalent
  packing instruction establishes a surviving module, an automatic
  launch of stationed fleets, cargo loss or recovery. For each
  case trace already returning ships separately from an inbound
  delivery whose destination disappears. Seek a later landing
  report and a receiving balance before counting anything twice.
  See [withdrawal and site loss](../mechanics/base-deployment.md).[^Q2870][^Q4971]

<!-- icewars:links -->

[IceWars](../README.md) › [Scenarios](README.md)

**Referenced by**

- [Deploying and dismantling a Kampfbasis](../mechanics/base-deployment.md)
- [Kampfbasis services, upgrades and exceptions](../mechanics/base-services.md)
- [Stationieren, defence and getting home](../mechanics/stationing.md)
- [What counted as a resource in IceWars?](../analyses/resource-quantities.md)
- [Who could see, stop or retrieve a shipment?](../mechanics/freight.md)

<!-- /icewars:links -->

[^Q3634]: [Q3634](../sources.csv) Z45-53, L162-187
[^Q4971]: [Q4971](../sources.csv) Z24-27, Z45-65, L191-229
[^Q2392]: [Q2392](../sources.csv) Z1
[^Q0630]: [Q0630](../sources.csv) Z36-46
[^Q4975]: [Q4975](../sources.csv) Z18-20, Z28-29
[^Q4998]: [Q4998](../sources.csv) Z17-19, L151-153
[^Q3250]: [Q3250](../sources.csv) Z1-19
[^Q5041]: [Q5041](../sources.csv) Z1-5
[^Q4276]: [Q4276](../sources.csv) Z26-32
[^Q5221]: [Q5221](../sources.csv) Z3-12
[^Q5096]: [Q5096](../sources.csv) Z6-17
[^Q5004]: [Q5004](../sources.csv) Z1-11
[^Q4620]: [Q4620](../sources.csv) Z1-3
[^Q1054]: [Q1054](../sources.csv) Z73-80
[^Q5204]: [Q5204](../sources.csv) Z77-80
[^Q5226]: [Q5226](../sources.csv) Z6-7
[^Q2289]: [Q2289](../sources.csv) Z95-102
[^Q0403]: [Q0403](../sources.csv) Z1-10
[^Q1104]: [Q1104](../sources.csv) Z20-35, L65-69
[^Q2870]: [Q2870](../sources.csv) Z2-4
