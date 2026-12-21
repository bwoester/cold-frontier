---
type: building
---

# Iron Mine

The prototype models a steady supply of iron. Its [definition](building.yaml)
owns the construction terms, operating rates and encyclopedia text.

Compare [construction and staffing](../../economy.md#construction-costs-ongoing-consumption-and-staffing)
and [production and upkeep](../../economy.md#production-and-upkeep-definitions).
The fixed energy bill belongs to the legacy simulation. The
[work-based mining decision](../../../architecture/adr/0006-mining-energy.md)
describes a separate model.

## Design notes

The [historical inventory](../../../sources/icewars-buildings.md) records a
small iron mine. Its name alone tells us nothing about construction costs.
Keep the prototype figures for behavioral comparison until balancing is reviewed.
