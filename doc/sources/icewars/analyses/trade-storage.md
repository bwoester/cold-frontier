---
type: historical-analysis
title: Handelsgesellschaft and the monarch's trade limit
sources:
  - id: Q0005
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q1014
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q1079
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q1236
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q1440
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4154
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4126
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q5057
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q0336
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q0695
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q1578
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q2784
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3231
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3312
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3787
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4330
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
---
# Handelsgesellschaft and the monarch's trade limit

**What can I sell right now?** The *[Handelsgesellschaft](../buildings/handelsgesellschaft.md)* (HG) trades
resources for credits. Its *[Handelslager](../buildings/handelslager.md)* limits trades per resource.
The filled portion is available to **buy**, empty space to **sell**.
Read *Ankauf* from the HG side. Supply and demand move prices, so the
author cautions against reliance on one export. A trade costs 100 credits
plus 4% of its value. Selling cheap energy could cost more than it
earns. The prices and fee rounding are not specified here.[^Q0005][^Q1014][^Q1079][^Q1236][^Q1440]

## Change the capacity, then follow the stock

Initially half full, a 5,000-unit market accepts a sale of 1,000,
leaving 3,500 to buy and 1,500 to sell. It moves towards the midpoint
by 3% of **total capacity** per hour. This explains the printed 150
per hour. The text gives no schedule for the individual adjustments.[^Q0005][^Q4154]

[Monarchie](../mechanics/government.md) adds 50% to this limit.
A fresh 7,500-unit market starts with 3,750 on each side.
**Calculation** under the same return rule gives 225 per hour.
After the same sale and one full hour without trades it would hold
4,525, leaving 2,975 to sell. If the player chose government only
after trading, neither rescaling nor preservation of existing stock
is specified. No extra [colony storage](../mechanics/storage.md) follows.[^Q4126][^Q0005][^Q5057]

## Does the published total add up?

- An early list adds 5, 10, 20, 30, 40 and 50 thousand. Another
  replaces the last three with 40, 80 and 120 thousand.[^Q0336][^Q0695]
- The latter series sums to 275,000 at level six. The articles' half
  stock of 137,500 and royal limit of 412,500 agree.[^Q1578][^Q2784][^Q3231][^Q3312]
- The seventh increment of 240,000 brings the base to 515,000.
  Multiplying by 1.5 gives **772,500**. The versions listing that
  increment print **765,000**. Check a level-seven market before
  choosing between a sum error, a different increment and an
  undocumented limit.[^Q3787][^Q4154][^Q4330][^Q5057]

[Orders and fees](../mechanics/trade-orders.md)

<!-- icewars:links -->

[IceWars](../README.md) › [Analyses](README.md)

**Referenced by**

- [Handel, ship sales and the destination of payment](../mechanics/trade-orders.md)
- [Handelsgesellschaft](../buildings/handelsgesellschaft.md)
- [Handelslager](../buildings/handelslager.md)
- [Opening choices under Noobschutz](../strategies/opening-strategies.md)
- [Staatsform and the limits of specialisation](../mechanics/government.md)
- [What counted as a resource in IceWars?](resource-quantities.md)

<!-- /icewars:links -->

[^Q0005]: [Q0005](../sources.csv) Z1-7
[^Q1014]: [Q1014](../sources.csv) Z1-6, Z8-14
[^Q1079]: [Q1079](../sources.csv) Z1-6, Z8-14
[^Q1236]: [Q1236](../sources.csv) Z1-6, Z8-14
[^Q1440]: [Q1440](../sources.csv) Z1-6, Z8-14
[^Q4154]: [Q4154](../sources.csv) Z2, Z8-15
[^Q4126]: [Q4126](../sources.csv) Z13-15
[^Q5057]: [Q5057](../sources.csv) Z2, Z8-15
[^Q0336]: [Q0336](../sources.csv) Z2, Z7-9
[^Q0695]: [Q0695](../sources.csv) Z2, Z7-9
[^Q1578]: [Q1578](../sources.csv) Z8-14
[^Q2784]: [Q2784](../sources.csv) Z8-14
[^Q3231]: [Q3231](../sources.csv) Z8-14
[^Q3312]: [Q3312](../sources.csv) Z8-14
[^Q3787]: [Q3787](../sources.csv) Z2, Z8-15
[^Q4330]: [Q4330](../sources.csv) Z2, Z8-15
