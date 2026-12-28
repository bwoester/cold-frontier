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
  Energie. That leaves **185 Energie** before other uses, with the
  [satisfaction cost](../mechanics/power-generation.md#which-inputs-can-change-another-production-line). Starting with neither resource, this loop
  needs some way to make the first input. Whether half production in
  a [power shortage](../mechanics/shortages.md) can supply it is unknown.[^Q4113][^Q3999]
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

**Open test.** Compare an empty colony with one receiving a small
delivery, then steady imports. An operating solar plant could supply
the first energy. A [special water source](../mechanics/conversion.md#water-without-ice)
could supply the first water. Check whether each plant starts, what
remains after household demand and which output stops when only one
store fills. No minimum input, payment order, automatic start or rule
for a blocked co-product follows from these balances.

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
