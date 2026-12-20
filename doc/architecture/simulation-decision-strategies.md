---
status: proposed
type: architecture-notes
---
# Strategy Pattern for Simulation Decisions

Use the Strategy pattern where several valid ways of making the same gameplay decision already exist. This gives each use case room to start with a simple policy and improve it once scenarios show what players need. For example, the first upkeep policy could use a stable order among equally prioritized buildings. Later, it could prefer buildings where shutdown and recovery would cost the player more.

## Where the strategy fits

The domain rules define when a decision is due, which constraints every outcome must satisfy, and what happens after the decision. The strategy receives the relevant state and constraints and selects a valid outcome. A strategy can rank individual candidates when they are independent or choose a feasible allocation when the candidates share resources. The domain validates and applies the outcome at the effective game time and records the decision and its reason where players or tests need to see it.

For competing upkeep, every strategy must respect resident priority, causal support, binary eligibility, pooled paid coverage and atomic funding. In one invocation it returns a complete feasible operating selection, considering the resulting supply as well as demand, including changes to production, storage and other services. Newly completed and eligible recovery candidates may displace incumbents. Internal iterative evaluation is permitted without trial side effects. The domain validates the selection and applies actual funding and [building-specific effects](resource-simulation-contract.md#building-specific-upkeep-effects). No requirement to maximize output or minimize shutdowns. Shared conformance tests assert feasibility, deterministic outcomes, timing and no trial effects; strategy-specific tests assert policy choices. Avoiding pointless exchanges and requiring improvement for voluntary redistribution are candidate quality goals, not accepted universal constraints; refine in [#47](https://github.com/bwoester/cold-frontier/issues/47). See [accepted upkeep rules](../game-design/economy.md#pooled-upkeep-settlement).

For competing recipe funding, a deterministic strategy can assign a feasible discrete bill to any otherwise eligible pool. It may prefer a pool currently unable to work. A feasibility check for actual work still applies to every pool before any elapsed work accrues. If an operating selection under #106 relies on recipe output, its validation must use causally feasible work under the resulting funding choices. The selection cannot count output from a recipe that lacks funding or usable inputs. Trial evaluation has no effect on stock. Funding decisions follow the [recipe rules](../game-design/economy.md#pooled-processing-per-colony-and-recipe). Broader reservation schemes remain a separate decision in [#44](https://github.com/bwoester/cold-frontier/issues/44).

**Ordinary recipe allocation ([#130](https://github.com/bwoester/cold-frontier/issues/130), [implemented in economy-core](../../economy-core/README.md#sharing-continuous-inputs)).** For a given operating set, the core determines eligible pools, usable supply and priority claims. An interchangeable strategy shares the available continuous inputs. The first strategy uses [joint progressive filling](../game-design/economy.md#sharing-resources-between-upkeep-and-recipes). The core validates the proposed work rates, derives actual withdrawals and production, and checks full upkeep. Use the same allocation policy for trials and settlement. A failed check can require a different operating set even when a different allocation policy could have kept every building running.

Give each use case an extension point shaped by its own inputs and result. A staffing policy and an upkeep policy can follow the same pattern with separate contracts. Introduce the extension point when there is a concrete choice to vary.

### Operating selection and restart order

**Accepted contract for the first iteration.** In one decision the upkeep selection strategy returns the complete proposed operating set and an explicit recovery validation order for the selected automatic restarts. The validation order is a named part of the strategy result. It is independent of the iteration order of the operating set and applies to validation at a single effective game time. Ordered batches must account for exactly the selected recovery count of every type. A type may recur in a sequence such as two pumps, one generator and three more pumps. Keep those batches in order. Continuing operation and first activation have separate eligibility and supply checks even if the same type is also due for recovery.

The core checks the supplied order against the shared supply available for recovery at the effective boundary. Each step accounts for its claim in the trial. A newly recovering facility contributes its output over the following elapsed interval. Its output cannot fund its own admission or another recovery in the same round. The core validates the resulting operating set, including resident service, shared storage, mixed upkeep and pooled renewal. Only a valid complete proposal commits funding and facility transitions. An invalid proposal fails as a whole. Checking the proposed sequence requires no search for a different recovery order.

The reusable contract tests cover order and membership, missing, excess or ineligible quantities, competition for the same supply and rejection without side effects. Equivalent candidate iteration orders, replay and checkpoint restore must reproduce both membership and order. A strategy may pick either of two legal orders according to its policy. For a pump and a cooled generator due together at empty water stock, putting the pump first cannot justify the generator. Repeat with sufficient water already delivered to allow both. [Selection policy](https://github.com/bwoester/cold-frontier/issues/123) · [Core contract tests](https://github.com/bwoester/cold-frontier/issues/124) · [Recovery rules](https://github.com/bwoester/cold-frontier/issues/126#accepted-rules-for-the-first-iteration)

## Starting with a simple strategy

A stable order by building type and eligibility or a reproducible draw can serve as a first strategy where the game rules leave candidates equally eligible. Ordering by type can repeatedly favor the same type. A draw can distribute that advantage across decisions, but the same decision must produce the same outcome on replay. Derive the draw from stable simulation inputs, such as the identity of the decision and the effective game time, with candidates in a stable order.

Given the same initial state, rules, selected strategy, and inputs, evaluate the same decision the same way regardless of candidate iteration order or whether the simulation advances directly or in segments. Compare later strategies on the same scenarios. Keep legality and timing expectations shared. Assert the chosen outcome and explanation for each strategy separately where they differ.

## Candidate decisions

| Decision | Strategies to compare | Tracking |
| --- | --- | --- |
| Assign available workers to buildings | Longest-waiting vacancy or preserving the colony's fully staffed production mix | [#47](https://github.com/bwoester/cold-frontier/issues/47) and [#48](https://github.com/bwoester/cold-frontier/issues/48) |
| Choose which facilities to shut down on a pooled shortfall | Stable ordering, reproducible draw among equally prioritized demands, or preference based on shutdown and recovery costs | [#47](https://github.com/bwoester/cold-frontier/issues/47) |
| Allocate or reserve inputs for a production restart | Accumulate unused proportional shares, reserve inputs for the next feasible batch, or plan against future stocks and completion times | [#44](https://github.com/bwoester/cold-frontier/issues/44) |

The [allocation experiment](https://github.com/bwoester/cold-frontier/issues/43) tracks the comparison of feasible allocation approaches.
