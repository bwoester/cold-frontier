# Colony economy scenarios

The [economy rules](../economy.md#resource-settlement-catalog) and [phase order](../colony-phases.md) define accepted behavior. Features tagged `@pending` describe cases awaiting implementation. The prototype suite executes the bound cases and excludes pending cases.

| Scope | Features | How to read the expectations |
| --- | --- | --- |
| Accepted mixed settlement, pending | [Extraction and recipe settlement](resource-settlement.feature), [drinking water](drinking-water-timing.feature) | Per-resource settlement, interrupted work, resident priority, and exact stock for a valid whole-unit order against a synthetic continuous resource. |
| Accepted mixed upkeep, pending | [Mixed upkeep](mixed-upkeep.feature) | Continuous exhaustion, pooled prepayment and retained coverage, mixed funding, feasible shutdown selection, activation and recovery. |
| Accepted discrete extraction, bound | [Pooled iron extraction](pooled-extraction.feature), [iron progress](production-progress.feature) | Whole iron becomes available at the pooled crossing. Construction and repeated observations preserve prior progress. |
| Accepted delivery timing, pending | [Delivery completion](delivery-completion.feature) | Authorization, cancellation, action visibility and ordinary capacity limits. |
| Bound prototype regressions | [Water production](water-production.feature), [restart](water-production-restart.feature), [pooled processing](pooled-processing.feature) | The engine prepays energy and credits water at completion. Shared capacity and funded progress carry forward into the accepted model. |
| Phase and billing coverage | [Colony phases](colony-phases.feature), [fixed upkeep](fixed-upkeep.feature) | The bound cases include whole-unit bill or credit timing and immediate storage loss. The pending #107 outline specifies accepted positive-capacity replacement at the same instant and one second later. Activation and player-action ordering still apply. |
