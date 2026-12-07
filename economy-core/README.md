# Economy core

The core advances one settled colony with pooled extraction, mixed recipes, resident drinking-water service and shared per-resource storage. Configured planetary deposits use the [quadratic density law](../doc/architecture/adr/0005-quadratic-deposit-density.md). It returns spendable stock, unfinished work, gross extraction and supply, identified deliveries, actual recipe movements and completions, purchase outcomes and aggregate storage loss. The accepted [architecture and ADRs](../doc/architecture/economy-core.md) define the module boundary. The [scenario index](../doc/game-design/scenarios/README.md) lists executable behavior and deferred work.

Call `ColonySimulation.advance` with an immutable `Snapshot`, a target `Instant` or elapsed `Duration`, a resource catalog and all effective inputs in the window `(S, T]`. The caller orders same-time purchases by their position in the input list. The service settles continuous yield and earlier discrete completions before the player phase. A whole unit completed exactly at the boundary enters stock after all same-time purchases. Mining activations and shutdowns change the pooled rate for subsequent elapsed time. A restored snapshot and the same future inputs give the same result. An empty repeat emits empty movements and outcomes. Eligibility and order pricing are caller inputs. Purchase outcomes contain the actual debit and the spendable quantity visible at the action.

- `simulation` coordinates effective time and purchase settlement.
- `production` pools extractor rates and computes recipe work from capacity, resource definitions and causal supply.
- `stock` holds spendable balances, applies atomic charges and reconciles balances against operational capacity.
- `catalog` supplies explicit resource settlement modes.
- `quantity` provides exact nonnegative amounts shared by those components.

A group count is a positive `long`. Quantities and intermediate products use reduced `BigInteger` fractions. Rates are per game hour. Whole seconds and nanoseconds are converted to rational hours separately to avoid overflowing a single nanosecond counter. Time inputs have the Java `Instant` and `Duration` ranges and nanosecond resolution. If a duration would place the target outside the `Instant` range, the Java time API rejects it. Amount comparison is exact. Fixed-point would require a scale that preserves all supported rate/time products, including recurring fractions. The rational approach trades allocation and normalization cost for exact partitioning and affordability.

### Recipe funding and work

Use `ColonySimulation.open` to settle the opening stock and fund initial operations. Supply unfunded eligible capacities in funding priority order. Contributions with the same effective recipe share one capacity, one bill and one progress balance. Their first appearance sets the priority for competing discrete bills. A dated `Capacity` sets the new total effective rate. The snapshot retains priority, capacity and optional funded progress. Present zero means the discrete bill is already committed. Restore by passing the settled snapshot to `advance`.

Each funded pool works at its capacity while its flow inputs are stocked. At an empty input buffer its rate is also bounded by independent hourly supply divided by the amount needed per operation. The calculation stops at the first buffer exhaustion, consequential completion, affordable discrete bill or dated input. For example, 1 energy in stock and 4/h independent supply support a 20/h draw for precisely 1/16 hour. Subsequent work can draw only 4/h. A continuous-only recipe integrates across full operations in one span. A mixed recipe settles consequential completions individually.

A purchase sees elapsed flow and all strictly earlier discrete credits. After players, whole-unit production and dated stock receipts enter stock, capacity changes take effect, and eligible pools can pay their whole discrete bill. The result groups actual debits, credits and completions by recipe for each call. Gross extraction stays separate from recipe output and independent stock receipts.

Recipes use independent continuous supply available after higher-priority claims. Each continuous ingredient has at most one consuming pool and cannot itself be a recipe flow output. The service rejects configurations outside those flow constraints. Upkeep, coupled flow networks, general allocation and persistent audit remain follow-up work.

### Resident drinking water

Pass `Residents` to `open` to configure the fixed population and its demand. The default rate is 1 water per 50 residents per game hour, so 25 residents need ½ water/h. The snapshot retains the population and per-person rate. Each result reports resident water served and unmet during the call, plus the hourly service rate effective after the final boundary. Compare that rate with `state().residents().hourlyDemand()` to observe coverage.

Residents draw from shared water stock, independent constant-rate extraction and the continuous output of supported waterworks. Stock covers a deficit until the combined resident and industrial draw empties the store. At empty stock, residents have first claim on usable inflow and a supported industrial recipe can use the remainder. An explicit zero water capacity blocks both continuous draws. The existing recipe-input constraints still apply to industry, and resident draw from a density-dependent water deposit would require a variable-flow solver.

For 200 residents with 1 water in stock and 2 water/h of inflow, the 2 water/h deficit empties stock at minute 30. Service then falls from 4 to 2 water/h. By minute 45 residents have received 2½ water and missed ½. A later receipt or rate change can restore full service immediately for subsequent elapsed time. Missed water creates no arrears. [Executable timing scenarios](../doc/game-design/scenarios/drinking-water-timing.feature)

### Storage and delivery settlement

Pass the sum of operating store contributions per limited resource to `open` in a `Storage`. A missing resource has unlimited storage. An explicit zero permits instantaneous claims but blocks continuous consumption through that store. The snapshot retains these capacities. Dated `StorageChange` inputs add or remove already eligible contributions. All changes at the same instant take effect together.

Over each constant-rate span, positive storage permits actual consumption from independently supported inflow, including at a full store. The core reconciles the net balance under the old capacity before evaluating any endpoint action. For example, 5 water in 5 spaces with 9/h production and 4/h consumption for an hour gives 4 consumed, 5 lost and 5 still spendable. A subsequent expansion cannot recover that loss. A discrete completion due exactly at the endpoint waits for the earned-work phase.

An authorized `Delivery` supplies its identity, effective instant and cargo. The caller supplies each successful transfer once. The result preserves each transfer separately from extraction, independent supply and recipe output. After all boundary receipts, operational changes and recipe funding, only the remaining excess is lost. For discrete stock, only whole units fit. `storageLoss` totals all loss by resource in the call. `inputBoundaryLosses` identifies the instantaneous portion at dated external inputs, including a storage shutdown. These quantities are already included in the total. Fleet movement, authorization, retries across application calls and durable history belong to the application or later increments.

### Extraction

An optional deposit per resource in the colony snapshot supplies immutable reference parameters and the remaining planetary reserve. The caller selects parameters for the resource and planet type. All operating groups for that resource share the reserve. Their summed rated capacity is measured at density one. Resources without a configured deposit keep the constant-rate path.

With reference reserve `S`, reference density `d0`, opening reserve `R` and rated exposure `H = capacity × elapsed hours`, the unconstrained closing reserve is `R / (1 + R × H × d0/S²)`. Stop debiting at the configured rational floor reserve `Rf`. Apply its density `d0 × (Rf/S)²` to any remaining exposure. Ice requires a positive floor. A zero floor for another configured resource approaches exhaustion asymptotically. No production parameter values are supplied.

For a waiting discrete recipe, invert the same relation to find the required exposure, including any remaining work at floor efficiency. Compare the resulting rational hours directly to the other interval boundaries. A purchase at an exact tie precedes the whole credit. A shutdown preserves the remaining reserve and fractional work. The result reports actual fractional deposit debits independently of settled gross extraction, stock receipts and overflow. A continuous deposit can supply stock; concurrent continuous recipe draw from that same resource requires a variable-supply solver beyond the ice slice.

For a discrete resource, the snapshot holds the exact pooled remainder in `[0, 1)`. During an interval with positive pooled rate, let `x = opening remainder + actual work earned`. The pool completes `floor(x)` units and retains `x − floor(x)`. If `x` is an integer, exactly the last of those units is due at the boundary. This counts crossings without rounding their times or iterating over units. Gross extraction reports completed whole units for discrete resources and accrued quantities for continuous resources. For discrete resources the work earned during an advance equals gross extraction plus closing remainder minus opening remainder.

At 7 iron/h the first crossing is exactly 3,600,000,000,000/7 ns. A purchase for one iron at 514,285,714,285 ns fails. One nanosecond later it succeeds. At 6 iron/h the crossing is exactly at minute 10, so a purchase at that instant sees zero and the settled closing stock is one. A 3 iron/h group retains half an iron at minute 10. Activating a second such group then completes the first unit at minute 15.

In the brine fixture the combined rate is 36/h, or 1/100 per second. Thus the available amounts at 99, 100 and 101 seconds are 99/100, 1 and 101/100 respectively. One chemical element per hour for half an hour gives 1/2. These independent calculations are the oracles for the four canonical rows and the restore check.

Build and test on JDK 25 with `bash gradlew :economy-core:build`. The module has an empty production classpath beyond the JDK. The Gradle check verifies classpath isolation and the architecture test verifies source-package dependencies. Cucumber reads the canonical `@economy-core` and `@shared-extraction` cases. The latter run through the same steps against both engines via separate test adapters. The legacy build targets Java 21.
