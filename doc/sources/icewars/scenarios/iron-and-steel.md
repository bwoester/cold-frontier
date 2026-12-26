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

## What if demand grows?

Hold the steel target fixed and compare repeating the chain with changing
tiers. The linked comparison covers operation alone.

<!-- icewars:links -->

[IceWars](../README.md) › [Scenarios](README.md)

**Referenced by**

- [Small or large steelworks?](../analyses/steel-at-scale.md)
- [Umwandlung from input to output](../mechanics/conversion.md)

<!-- /icewars:links -->

[^Q3882]: [Q3882](../sources.csv) Z2-4, Z25-27, Z34-35
