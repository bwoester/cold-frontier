---
type: historical-scenario
title: From Eisen to Stahl
sources:
  - id: Q3882
    resource: ../sources.csv
    x-cf-aspects: [buildings, mechanics, resources, research]
---
# From Eisen to Stahl

**Can the works run without drawing down the iron stock?** Start with
the small buildings already in operation. Follow one hour
at the rates in *Liste von Förderungsgebäuden*, revision 11338.

## One hour at full output

Use the list's 100% deposits (30% for ice), with no Genetik or Staatsform
adjustments. Set [Umwandlung](../mechanics/conversion.md#three-chains-and-two-water-bills)
to the listed throughput. Assume continuous operation and enough power.
The works' bill already includes conversion.[^Q3882]

<!-- icewars:calculation -->

1. 2 × [Kleine Eisenmine](../buildings/kleine-eisenmine.md) supply 2 × 20 = **40 Eisen**.
2. One [Kleines Stahlwerk](../buildings/kleines-stahlwerk.md) uses all 40 Eisen to make **20 Stahl**.
3. Extraction and conversion together cost 2 × 1 + 20 = **22 Energie**.

<!-- /icewars:calculation -->

The net change in iron stock is zero over that hour. A late shipment or an
empty initial store could still matter. The rates give no order for
consumption and delivery. They settle neither [shortage behaviour](../mechanics/shortages.md)
nor [overflow](../mechanics/storage.md). The [build prerequisite](../mechanics/steelworks.md)
is a separate question.

## How much iron reaches the rolling mill?

**A worked comparison.** Keep the same list and one-hour interval.
Run two copies of the small chain and one [VV4A-Walzwerk](../buildings/walzwerk.md).
Assume all prerequisites, crews and capacity are in place, the listed
rates are attainable, no other flows occur and there is room for the
output. Start with 80 iron, 40 steel, no VV4A and 64 energy. This covers
even a full hour's inputs before any deliveries.[^Q3882]

1. Four mines deliver 4 × 20 = 80 iron for 4 × 1 = 4 energy.
2. Two works take 2 × 40 = 80 iron and deliver 2 × 20 = 40 steel for 2 × 20 = 40 energy.
3. The mill takes 40 steel and delivers 20 VV4A for 20 energy.

**Closing stocks** are 80 iron, 40 steel, 20 VV4A and zero energy.
The two intermediate stocks are unchanged. The bill is
4 + 40 + 20 = **64 energy**. Count conversion once. Working backwards,
each VV4A needs two steel, hence four iron and three conversion energy
before extraction. In the other direction, 80 iron covers 40 steel,
then 20 VV4A. Equal hourly flows cannot show that this chain starts
from empty stores or continues without fresh power.[^Q3882]

**What if the player cuts both rates?** Keep all four mines running.
Assume the controls permit half and zero, costs scale with actual
conversion and there is no standing charge. At half, 40 iron makes
20 steel, which makes 10 VV4A. Iron rises by 40, steel stays level
and power use is 4 + 20 + 10 = 34 energy in the hour. At zero, iron
rises by 80, neither product changes and mining alone costs 4 energy.
These are test cases for the [controls](../mechanics/conversion.md).

## What if the steel runs out?

**Keep just one small chain and the mill.** Start with 40 iron,
20 steel, no VV4A and 42 energy. With continuous delivery and use over
one hour, 40 iron replaces the works' draw. The steel stock goes from
20 to 20 + 20 − 40 = 0. VV4A rises to 20. The three stages spend
2 + 20 + 20 = 42 energy. The opening steel covered a deficit.[^Q3882]

Now supply ample power and start with no steel. If the mill can use
current receipts immediately and pays proportionally, 20 steel/h
would support **10 VV4A/h**. Asking for that rate while steel is
plentiful would cost the same 2 + 20 + 10 = 32 energy/h under these
assumptions. Only the second player has chosen to leave capacity idle.
Restore the full steel supply without touching either setting. Does the
first mill speed up by itself? Observe actual debits and credits as well
as the [displayed rates](../mechanics/conversion.md#which-shortage).
The historical list specifies neither a half-rate setting nor this
response to an empty store.[^Q3882]

## What if demand grows?

Hold the steel target fixed and compare repeating the chain with changing
tiers. The linked comparison covers operation alone.

<!-- icewars:links -->

[IceWars](../README.md) › [Scenarios](README.md)

**Referenced by**

- [Small or large steelworks?](../analyses/steel-at-scale.md)
- [Starting a colony without power or fuel](cold-start.md)
- [Umwandlung from input to output](../mechanics/conversion.md)

<!-- /icewars:links -->

[^Q3882]: [Q3882](../sources.csv) Z2-4, Z25-27, Z29, Z34-35
