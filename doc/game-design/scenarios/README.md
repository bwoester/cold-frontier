# Colony economy scenarios

The [economy rules](../economy.md#resource-settlement-catalog) and [phase order](../colony-phases.md) define accepted behavior. Features tagged `@pending` describe cases awaiting implementation. The prototype suite excludes pending cases and cases tagged `@economy-core`. Both suites run the `@shared-extraction` cases. The core suite also runs `@economy-core` cases against the public colony simulation API.

| Scope | Features | How to read the expectations |
| --- | --- | --- |
| Planetary deposit depletion, bound in the core | [Quadratic ice extraction](deposit-extraction.feature) | Exact credit and funding times, the frozen floor, storage loss and a change of active mining capacity across restore. |
| Accepted mixed recipes, bound in the core | [Extraction and recipe settlement](resource-settlement.feature) | Both resource vocabularies, atomic funding, interrupted work and restore, competing discrete bills and 59/60/61-second player visibility. |
| Ordinary sharing and resident protection, pending [#130](https://github.com/bwoester/cold-frontier/issues/130) | [Shared input allocation](shared-input-allocation.feature) | Direct upkeep priority, joint progressive filling, cooling from actual work, an industrial expansion and drinking-water protection across exhaustion and restore. |
| Shared continuous ingredients, pending [#130](https://github.com/bwoester/cold-frontier/issues/130) | [Extraction and recipe settlement](resource-settlement.feature) | Waterworks and steelworks draw from one energy stock, with simultaneous inflow or exhaustion at a shared boundary. |
| Resident drinking water, bound in the core | [Drinking water](drinking-water-timing.feature) | Population-derived demand, exact exhaustion and immediate recovery across checkpoints. |
| Accepted continuous extraction, bound in the core | [Extraction and recipe settlement](resource-settlement.feature) | Three exact brine purchase outcomes at 99, 100 and 101 seconds, plus fractional chemical extraction with subdivision and restore. |
| Mixed upkeep, bound in the core | [Mixed upkeep](mixed-upkeep.feature) | Continuous exhaustion, pooled prepayment and retained coverage, mixed funding, feasible operating selection, activation and eight-hour retries against shared supply. Includes empty and already replenished water storage for a pump and generator due together. |
| Accepted discrete extraction, bound in both suites | [Pooled iron extraction](pooled-extraction.feature), [iron progress](production-progress.feature) | Whole iron becomes available at the pooled crossing. Construction and repeated observations preserve prior progress. |
| Shared storage, bound in the core | [Storage settlement](storage-settlement.feature) | Zero-capacity transitions, instantaneous funding, elapsed flow, identified deliveries and aggregate loss. Includes delivery-funded store activation. Restart of a collapsed flow loop remains pending. |
| Accepted delivery timing, pending | [Delivery completion](delivery-completion.feature) | Authorization, cancellation, action visibility, gross transfer and aggregate overflow. |
| Bound prototype regressions | [Water production](water-production.feature), [restart](water-production-restart.feature), [pooled processing](pooled-processing.feature) | The engine prepays energy and credits water at completion. Shared capacity and funded progress carry forward into the accepted model. |
| Phase and billing coverage | [Colony phases](colony-phases.feature), [fixed upkeep](fixed-upkeep.feature) | The bound cases include whole-unit bill or credit timing and immediate storage loss. The core runs the #107 replacement outline at the same instant and one second later. Activation and player-action ordering still apply. |

## Resource names in tests

Use Cold Frontier resource names in gameplay scenarios where they make the story easier to read or where the rule concerns a specific game resource. For example, residents drink water, and a waterworks uses ice and energy. Scenario rates and quantities are illustrative unless the scenario explicitly specifies catalog values.

Use synthetic resources for targeted checks that generic settlement follows each resource definition when the names change. Declare the mode explicitly in the fixture. The generic settlement scenarios share these names:

| Name | Settlement | Role in the current scenarios |
| --- | --- | --- |
| `brine` | Continuous | Pooled extraction and exact purchase affordability. Also the continuous output in the renamed mixed recipe. |
| `charge` | Continuous | Continuous input in the renamed mixed recipe. |
| `pellet` | Discrete | First discrete ingredient in the renamed mixed recipe. |
| `sleeve` | Discrete | Second discrete ingredient, so atomic funding covers two distinct stock balances. |
| `insert` | Discrete | Discrete output, tracked independently of the two funded inputs. |

Reuse these names in new generic settlement scenarios. Add a name to this list only when a specific test needs a distinct resource that the existing set cannot represent, and explain its role. These names are local to test catalogs.
