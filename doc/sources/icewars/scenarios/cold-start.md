---
type: historical-scenario
title: Starting a colony without power or fuel
sources:
  - id: Q4113
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3999
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4022
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4007
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4008
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3477
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3882
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
---
# Starting a colony without power or fuel

Can a working loop start with empty stores? Follow the
[plants and their inputs](../mechanics/power-generation.md) through
three examples from the [production tables](../analyses/production-buildings.md).

## Can a colony start from nothing?

**Calculated probes.** Use the hourly rows of revision 11652 at the
listed baseline (100%, 30% for ice, no genetics or government bonus).
Assume full staffing, sufficient space and no other consumers.
The balances describe sustained operation once inputs are available.
They give no ordering within the hour.[^Q4113]

- **Power → chemicals → power.** Three small chemical factories draw 15 [Energie](../resources/energie.md)
  and make 60 [Chemie](../resources/chemische-elemente.md). One [combustion plant](../buildings/kraftwerk-verbrennung.md) uses all 60, yielding 200
  Energie. That leaves **185 Energie** before other uses. The
  [satisfaction penalty](../buildings/kraftwerk-verbrennung.md) has uncertain timing.
  The [startup comparison](#could-the-factories-power-a-mine-too) tests whether the
  first fuel payment could come from unpowered production.[^Q4113][^Q3999]
- **Power → water → power.** Five [Wasserwerke](../buildings/wasserwerk.md) take 400 [Eis](../resources/eis.md) and either
  200 or 400 Energie to make the 200 [Wasser](../resources/wasser.md) used by one
  [Fernwärmekraftwerk](../buildings/fernwaermekraftwerk.md). Its 20,000 Energie leaves **19,800 or 19,600**
  before ice extraction and drinking. Keep both
  [water bills](../mechanics/conversion.md#three-chains-and-two-water-bills).
  The first two Eiscrusher rows also draw power. The third has a dash.
  Empty ice storage can introduce another dependency.[^Q4008][^Q4113]
- **Two outputs.** The second fuel cell layout also names both products.
  The listed 5 Wasser would exactly meet one [nuclear plant](../buildings/kraftwerk-atom.md)'s hourly
  water bill while the cell also generates 950 Energie. Both plants
  still need chemicals. Fusion instead lists a chemical expense with
  power as the sole output. A full water store could matter even for
  energy if the cell must deliver both outputs together.[^Q4022][^Q4007][^Q4113]

**Include the ice bill.** Five [Glace units](../buildings/glace.md)
supply 420 ice/h for 25 energy/h. With the five waterworks and
district heating plant above, that leaves **20 ice/h, no spare water
and 19,775 or 19,575 energy/h** before other uses. The first balance
substitutes the Wasserwerk article for the list expense. These are
conditional balances across accounts. They assume the surplus fits
and say nothing about which plant starts first.[^Q4008][^Q4113]

**Vary the scan.** If [yield scales with density](../mechanics/ice-extraction.md#what-is-the-rate-measured-against)
at fixed work, five Glace units just cover 400 ice/h at
`30% × 400 / 420 ≈ 28.57%`. At 15% they supply 210 ice/h.
At 5% they supply 70. Even with ample energy those flows support
only 105 or 35 water/h at the same input ratio without stored or
imported ice. Whether the plants can run at either reduced rate
remains open.[^Q4008][^Q4113]

## Could the factories power a mine too?

**Running.** Add one [small iron mine](../buildings/kleine-eisenmine.md) to the three
[small factories](../buildings/kleine-chemiefabrik.md) and the combustion plant above.
The plant consumes all 60 chemicals/h. The [satisfaction penalty](../buildings/kraftwerk-verbrennung.md)
has uncertain timing and is excluded from the hourly balance.
The mine adds 20 iron/h. The energy surplus falls to **184 per hour**
(200 − 15 − 1). The inverse check is 60 ÷ 20 = 3 factories per plant.
This assumes simultaneous full operation, available inputs and room
for the surplus. Filling a store could break that assumption.[^Q4113][^Q3999]

**Starting.** Try a hypothetical quarter-hour with inputs prepaid and
products available only at the end. Include the mine whenever the
factories run. Ignore construction, other loads and mood feedback.[^Q4113]

- With both stores empty, neither side can pay first under this
  convention. A positive running balance cannot establish a cold start.
- Spend 4 energy on the producers alone. They deliver 15 chemicals and
  5 iron. The next interval can run the plant alone for 50 energy.
  Starting with 15 chemicals instead reverses the order. The pair of
  intervals nets 46 energy over **half an hour**. Simultaneous operation
  needs both opening inputs under this convention and nets 46 in
  **one quarter-hour**. Neither seed is a historical minimum.
- One operating [solar panel](../buildings/solarplatten.md) supplies 5 energy in a quarter-hour.
  Its first payment can fund all four producers in the next interval,
  leaving one energy before the next solar credit.[^Q4113][^Q3477]

**Alternative under the [owner’s zero-supply hypothesis](../mechanics/shortages.md#what-if-no-power-arrives).** Keep both
stores empty at the start. Allow the staffed producers to deliver
without prepaying energy while no power arrives. Keep the plant’s
fuel prepayment and end-of-interval credits. At half their normally
supplied rate the factories deliver 3 × 20 × 0.5 = 30 chemicals/h,
or 7.5 per quarter-hour. With fractional carry, room for 15 and no
other withdrawals, the first 15 chemicals are available at minute 30.
A plant able to start on fuel alone could then run from minute 30
to 45 and credit 50 energy at minute 45. Under the same hypothesis
the mine gives 10 iron/h while unpowered. Its output cannot fuel
the plant.[^Q4113]

**Restart conditions.** That credit could fund the next 4 energy
for factories and mine if usable and unclaimed. The first plant
interval uses the entire seed. A second needs another 15 chemicals.
Neither simultaneous restart nor automatic recovery follows. Check
start permissions, staff, available storage, competing loads and any
deferred bill. The wiki leaves the work and
energy charges during the hypothesized mode open.[^Q4113][^Q3999]

**Stress test.** If the factories delivered half the listed yield
at unchanged work, their combined 30 chemicals/h would leave a
30/h fuel gap. With 15 chemicals saved and continuous settlement
that buffer lasts half an hour at full plant load. After that, a
proportional plant could supply 100 energy/h. A plant requiring a
funded batch might wait instead. Compare the first debit and credit
with and without the mine. The [shortage account](../mechanics/shortages.md#which-output-was-halved)
does not tell us whether either side works without its input.[^Q4113]

**Open test.** Compare an empty colony with one receiving a small
delivery, then steady imports. An operating solar plant could supply
the first energy. A [special water source](../mechanics/conversion.md#water-without-ice)
could supply the first water. Check whether each plant starts, what
remains after household demand and which output stops when only one
store fills. No minimum input, payment order, automatic start or rule
for a blocked co-product follows from these balances.

## When could the plant run a second time?

**Continue the prepaid example.** Suppose the producers wait from
minute 30 to 45. At minute 45 the colony has 50 energy and no chemicals.
Spend 4 energy on the producers alone. At minute 60 it has **46 energy
and 15 chemicals**. Only now can the plant pay again. Run both sides
from 60 to 75. After paying 4 energy and 15 chemicals and receiving
50 energy and 15 chemicals, it has **92 energy and 15 chemicals**.
The mine adds 5 iron in each powered interval. This path requires
permission to resume work, available staff and space, no competing
withdrawals and no outstanding energy charge.[^Q4113]

**Change just the delivery time.** Start with no chemicals and bring
in 15 per quarter-hour. End credits leave the first burn unfunded.
Matching deliveries to use within the interval could fund it immediately.
At half that inflow an opening 15 pays once and leaves only 7.5 for
the second burn. The timing of payment matters even at zero net flow.

## How much power reaches the mill?

**One hour, one load.** Use revision 11338 at the same baseline.
The [rolling chain](iron-and-steel.md#how-much-iron-reaches-the-rolling-mill)
already includes four mines. Reserve **64 energy** for all seven buildings.
Assume unlocked, built and staffed plants, opening stocks for all inputs
and room for every output. Run whole buildings at the listed rates.
Exclude construction, other consumers and any mood feedback.[^Q3882]

- Four panels leave 4 × 20 − 64 = **16 energy**. Three fall short by 4.
- One combustion plant with three small factories leaves
  200 − 15 − 64 = **121 energy** and no spare chemicals.
- For one nuclear plant use one small factory, one [Design Eiscrusher](../buildings/design-eiscrusher.md)
  and one [Tauchsieder](../buildings/tauchsieder-mkiv.md). The crusher supplies 21 ice.
  The heater takes 20 ice and 20 energy for 10 water. With the full list
  expense the balance is 400 − 5 − 1 − 20 − 64 = **310 energy**,
  1 ice, 5 water and no spare chemicals. A sixth unit of household water
  would draw down a buffer.[^Q3882]
- One fuel cell with eight small factories leaves
  950 − 40 − 64 = **846 energy**, 10 chemicals and 5 water.
  With no room for water, discarding the excess would preserve the
  energy balance. Stopping joint production would remove the entire
  950 and could leave the factories without power.[^Q3882]

These surpluses can fill storage. Repeating the hour requires a use
for the excess or a rule for what happens at the limit. The calculation
gives no automatic adjustment to demand.

[Storage and timing](../mechanics/storage.md)

<!-- icewars:links -->

[IceWars](../README.md) › [Scenarios](README.md)

**Referenced by**

- [Eisabbau and changing Eisdichte](../mechanics/ice-extraction.md)
- [Energiemangel and other supply failures](../mechanics/shortages.md)
- [Reading the Liste von Förderungsgebäuden](../analyses/production-buildings.md)
- [Stromerzeugung and the limits of each Kraftwerk](../mechanics/power-generation.md)
- [Tauchsieder MkIV](../buildings/tauchsieder-mkiv.md)
- [Wasserwerk](../buildings/wasserwerk.md)

<!-- /icewars:links -->

[^Q4113]: [Q4113](../sources.csv) Z2-14, Z15-23, Z24-36, L89
[^Q3999]: [Q3999](../sources.csv) Z1
[^Q4022]: [Q4022](../sources.csv) Z1
[^Q4007]: [Q4007](../sources.csv) Z1
[^Q4008]: [Q4008](../sources.csv) Z1
[^Q3477]: [Q3477](../sources.csv) Z1
[^Q3882]: [Q3882](../sources.csv) Z2-3, Z6, Z9, Z15-23, Z25-26, Z29, Z31, Z34-35
