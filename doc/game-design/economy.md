---
status: under-discussion
type: game-design
focus: true
---
# Planetary Economy

**Status.** Design exploration with some explicitly confirmed rules and directions. A complete rules specification has yet to be accepted.

The [resource settlement catalog](#resource-settlement-catalog) and [pooled recipe rules](#pooled-processing-per-colony-and-recipe) specify the accepted model. The [open decisions](#open-resource-model-decisions) list cases that still need gameplay choices.

The [project stages overview](project-stages.md) gives the planned development scope and discussion status. On this page, each initial version refers to the mechanic being described.

## Target Experience (Project Goal)

The economy should go beyond constant income rates. Buildings produce and consume resources, shortages affect other sectors, and planetary deposits can be depleted. Players should be able to trace causes and effects.

## Distinctions Observed in the Current Code

| Level | In the prototype | Interpretation |
| --- | --- | --- |
| Player-wide | **Credits** in `UserAccount`; `ResourceSetMsg` contains `credits` | Available player-wide per project context. Other currency operations remain open. |
| Planetary stock | `PlanetResourceSetMsg`: amounts keyed by `ResourceType` | Local stock covers resources such as iron, energy, population, ice, and water. The resource list is provisional. |
| Planetary deposits | `MiningResourcesMsg`: **iron, deepIron, chemicals, ice, deepIce** | Deposit structure. Depletion logic is a TODO. |

**Stock** and **deposit** describe different concepts. Whether energy and population should behave like storable consumables also remains open.

Source code: [ResourceSetMsg](../../lib/src/main/java/de/bwoester/coldfrontier/accounting/ResourceSetMsg.java), [PlanetResourceSetMsg](../../lib/src/main/java/de/bwoester/coldfrontier/accounting/PlanetResourceSetMsg.java), [MiningResourcesMsg](../../lib/src/main/java/de/bwoester/coldfrontier/planet/MiningResourcesMsg.java), [UserAccount](../../lib/src/main/java/de/bwoester/coldfrontier/accounting/UserAccount.java).

## Production and Dependencies

### Production and upkeep definitions

Players see hourly rates. The building definition explicitly identifies **two production rules** and a separate **upkeep obligation**. The distinction determines what is charged. The [resource catalog](#resource-settlement-catalog) separately determines when quantities settle.

| Declared kind                                                      | What the definition specifies                                                                                             | What happens when work stops                                                   |
| ------------------------------------------------------------------ | ------------------------------------------------------------------------------------------------------------------------- | ------------------------------------------------------------------------------ |
| [Fixed-ratio conversion](#pooled-processing-per-colony-and-recipe) | Inputs and outputs per completed operation, plus processing capacity                                                      | Continuous use stops. Discrete inputs can already be committed and stay bound. |
| [Extraction](#pooled-extraction-per-colony-and-resource)           | Deposit, rated work per hour and an explicit work cost, either none or energy per unit of work. Density determines yield. | No work energy is consumed. The deposit retains its remaining reserve.         |
| [Fixed upkeep](#pooled-upkeep-settlement)                          | Resources due per hour of operating service, independent of production                                                    | An operating service still requires coverage even at zero throughput.          |

**Waterworks · confirmed conversion.** One operation converts 1 ice and 2 energy into 1 water. A larger building can increase operations per hour without changing this ratio. At half progress the ice is committed, 1 energy has been used and 0.5 water delivered to the shared flow.

**Mine · illustrative extraction.** At 100 supported work units/h and 1 energy per work unit, the mine draws 100 energy/h. At 50% density its instantaneous gross rate is 50 units/h. At 25% it is 25 units/h for the same power. At half the work rate, both instantaneous rates halve at a given density. These are sample rates, not a balance decision.

**Mining energy (accepted rule, implementation pending).** The [extraction definition](#production-and-upkeep-definitions) prices supported work before density reduces yield. [ADR 0006](../architecture/adr/0006-mining-energy.md#why-we-chose-b) explains why this lets the simulation allocate power independently of changing density during stable operation. [#142](https://github.com/bwoester/cold-frontier/issues/142) tracks implementation and tests.

**Scanner · illustrative service.** A powered scanner pays for operating time even when it detects nothing. Whether a producer may also carry fixed upkeep remains open.

**Current prototype (whole-unit settlement).** The game-time economy pools nonnegative output rates per resource from operating buildings on a planet. It retains fractional production progress and credits finished output within operating storage capacity. Credits generated on the planet go to the owning player account. The iron mine produces iron and draws energy as fixed upkeep.

### Resource settlement catalog

Every physical resource definition must declare how quantities settle. The declaration governs generic extraction, recipe processing and stock accounting on both sides of any recipe, including newly introduced resources. A name, storage building or place in a recipe cannot supply a missing classification. [Owner decision in #95](https://github.com/bwoester/cold-frontier/issues/95#issuecomment-7426248636)

| Resource | Settlement | What becomes available |
| --- | --- | --- |
| Iron, steel, VV4A, ice | Discrete | Whole goods. Unfinished work toward a good stays with its pool. |
| Water, energy, chemical elements | Continuous | The quantity actually produced is available as it accrues. Consumption draws the quantity actually used. |

Each additional physical resource needs an explicit decision. Residents requiring water is a gameplay rule about a particular resource. Each recipe still settles all inputs and outputs by their declared properties. Settlement determines neither storage capacity, display precision, permitted order or cargo increments, nor the conditions for paying upkeep. The catalog describes the accepted design. The prototype currently uses whole stock credits and full recipe prepayment.

**Player order quantities (#108).** Player-specified physical resource quantities in orders, trade offers and cargo requests are whole units irrespective of settlement mode. Reject fractional requests rather than rounding or reducing them; check affordability against actual spendable stock. With 10.75 water, a request for 10 can succeed, 10.5 is invalid and 11 is unaffordable. This does not quantize continuous stock or automatic resource movements; fees, refunds, losses and other derived amounts follow their mechanic-specific rules and the applicable resource semantics. Display precision is a separate deferred UX choice: show spendable quantities unambiguously and make slow economic progress visible, potentially through context-sensitive decimals or progress indicators. Distinguish continuous fractional stock from unfinished discrete work. No numeric representation is prescribed.

**Other economic quantities (#108).** Credits accrue continuously in the account-wide balance and cannot be looted. They are not physical colony or fleet stock; their scope resembles account-wide research progress, but their use differs. Do not require integration into the physical resource model or a shared abstraction with research points. Account-wide settlement, credit transfers and coordination remain to be specified separately. Population follows its own demographic rules for growth, decline, housing, drinking water and whole-person eligibility rather than generic commodity settlement. Mathematical mechanisms may be reused where justified.

## Declining Yield and Time as a Resource

**Status.** The quadratic density law for mineable planetary deposits and the positive minimum-density rule for ice are accepted. Historical IceWars values are documented separately in [[icewars-references#Player Recollection – Ice Extraction and Competing Construction Priorities|the IceWars account of ice extraction and competing construction priorities]].

**Starting planets ([#148](https://github.com/bwoester/cold-frontier/issues/148)).** Every planet on which a player starts the game has **30% initial ice density** at game start, before extraction. This decision leaves later colonies, other planets, deposit sizes, minimum densities and mine capacities open. See the [worked expansion example](extraction-balancing-scenarios.md#stepwise-ice-mining).

**Confirmed depletion rule.** Above the configured minimum density, actual extraction reduces the planetary deposit, including output discarded because storage is full or unavailable. Storage acceptance affects only the stock credited to the colony. At the minimum density, the [minimum-yield rule](#minimum-yield-and-survival-during-absence) applies. [Storage decision in #76](https://github.com/bwoester/cold-frontier/issues/76#issuecomment-7315275944)

**Verification.** The [economy-core scenarios](scenarios/deposit-extraction.feature) exercise depletion and continued extraction at the floor with different storage limits. Their deposits and capacities are test fixtures.

Declining deposit yields should increase the effort required to maintain supply. Additional extraction facilities compete with research, military, and other economic buildings for limited construction capacity. Technologies can temporarily ease that pressure. Alternative sources should restore room for long-term development.

**Time as a resource** refers to the limited ability to put up buildings over a given period. Even with enough materials, a player cannot build hundreds of additional mines in a short time. Compensating for declining yield delays other projects. The number of construction queues and whether to model time as a storable resource remain open.

- **Design intent.** Encourage adaptation and forward planning for supply, and use humor to communicate the consequences of overexploitation.
- **Short-term options.** Alternative technologies or extraction methods should offer initial relief. Their exact effects remain open.
- **Strategic alternatives.** Colonization or large-scale mining. The latter is a separate destructive mechanic whose rules and interactions still need design.
- **Implication.** A positive minimum yield can still provide meaningful pressure to adapt. Building more mines may be technically possible while their build time and the development they displace make a new source strategically necessary.
- **Open question.** How early do players notice the pressure, and which responses remain within reach? Avoid a downward spiral that players notice too late to recover from.

### Continuous Extraction Between Events

For mineable planetary deposits, density above the minimum is proportional to the square of the remaining deposit share. Resource and planet type determine the deposit parameters. Ice is the first implementation and verification case. [ADR 0005](../architecture/adr/0005-quadratic-deposit-density.md) gives the arithmetic, decision rationale and worked examples. The preliminary balancing direction is for ice depletion to become noticeable around one-third of a round and strategically relevant around two-thirds. For other mineable resources, tune the same quadratic law so yield loss has little practical effect across the intended round length and plausible expansion paths, including fast expansion. Round duration, representative expansion and demand, and the remaining balancing values are open.

**Player-facing explanation.** Explain declining yield and its cause in the mine or planet view. Show the current per-mine yield or a qualitative trend, and indicate when yield has stabilized. Keep exact underground reserves, curve parameters and predicted dates out of the explanation. Suggested copy: “The richest ice layers have already been mined. Each mine now recovers less ice in the same time. As the easily accessible ice dwindles, the yield settles at a lower, steady level.” Qualitative feedback should distinguish declining density from staffing, power or storage problems.

### Minimum Yield and Survival During Absence

**Accepted survival goal.** During a prolonged absence, each previously inhabited colony under the S11 conditions must retain an independently supported path to enough drinking water for a viable population. An autonomous headquarters is a proposed way to supply that water even when the ordinary ice-to-water chain stops. Its capacity and the viable population remain open. [Colony survival](#colony-survival-and-critical-supply) · [#30](https://github.com/bwoester/cold-frontier/issues/30)

**Accepted minimum-density rule.** Ice retains a positive minimum effective resource density and thus a positive potential extraction yield under otherwise supported operating conditions. The headquarters is not a substitute for this long-term economic supply. Minimum resource density is differentiated by planet type and resource, so planet types can retain distinct economic advantages into the endgame; ice worlds are an intended example for ice extraction. This does not guarantee actual output without staffing, power or other required inputs, or refill colony stocks. When density reaches its configured minimum, the remaining deposit stops decreasing. Eligible mines continue producing the resource at that efficiency without further deposit debits. In an interval that crosses the threshold, only extraction earned before the threshold reduces the deposit. Ordinary stock and overflow rules apply throughout. Exact minimum densities and which other resources have positive floors remain open in [#80](https://github.com/bwoester/cold-frontier/issues/80). [Decision on deposit accounting at the floor](https://github.com/bwoester/cold-frontier/issues/80#issuecomment-7476643176)

## Population, Housing, and Water Supply

**Source and status.** The rules and protection goal were explicitly confirmed in the project discussion on 2026-11-02. No formulas were carried over from IceWars sources.

| Situation | Confirmed behavior |
| --- | --- |
| Free housing and sufficient water | The population grows. The growth rate and exact conditions remain open. |
| Housing is lost | The population immediately drops to remaining housing capacity if it exceeds it. Losing unused capacity leaves the population intact. |
| Water production falls below consumption while stocks still cover demand | The stock covers demand. The production deficit alone causes no population loss. |
| The stock can no longer meet water demand | The population shrinks over time until supply is sufficient for the remaining population. Actual service can be partial. The initial strategy to investigate scales population-proportional decline by the uncovered share. Its parameters and behavior at marginal supply remain open. |

**Confirmed protection goal.** A previously inhabited world should retain a viable population without player intervention despite a water shortage and the resulting feedback between production and labor. Protection applies per planet. The survival of a separate colony does not satisfy it.

**Scope.** The protection goal concerns supply and leaves the confirmed housing cap in force. Whether it applies when all housing is lost, facilities are destroyed, or the planet suffers military annihilation is a separate open rule. The primary test case assumes positive housing capacity and existing supply facilities.

### Feedback Case: Water Production Needs Labor

**Risk to evaluate in simulation.** A water shortage reduces population. A smaller population can mean fewer workers and lower ice or water production. Declining supply could then cause additional losses. Prioritization alone cannot guarantee stability when total supply capacity shrinks with the population.

**Two proposed approaches:**

1. **Autonomous ice and water production.** These facilities require no population as labor. This removes the labor dependency. Other dependencies, such as energy or inputs, still need consideration.
2. **Guaranteed basic supply.** A supply mechanism to be defined sustains at least a viable remaining population. Scope, triggers, dependencies, costs, and interaction with regular production are open.

Other options or combinations remain possible. Include labor demand for energy supply and other inputs in the evaluation. Positive minimum ice density alone does not establish that the protection goal is met.

**Domain test criteria to define.** What remaining population is viable? Can it sustain its basic needs indefinitely and grow again when conditions improve? A mathematically positive population that approaches zero or becomes unable to act because of rounding is insufficient. A numerical population floor or a free production bonus has yet to be decided.

### Autonomous Starting Habitat (Proposal)

**Historical distinction.** The [IceWars headquarters](icewars-references.md#historical-buildings-and-headquarters) relocated the player's home planet; it is not evidence for the proposed autonomous starting habitat.

**Proposed design (2026-11-24).** At founding, the colony ship becomes an indestructible colony headquarters. It provides shelter and housing, and it produces basic drinking water without external deliveries, stocked inputs, power, or staffing. The basic service would be permanently available so the player cannot remove the last independent source. The scope of shelter and protection for stored materials remains open.

**Minimum service.** With other water production stopped and water stocks empty, the headquarters must deliver water in time to sustain a viable remaining population. Competing consumers cannot take the residents' share. Dimension the protected population and effective water output using the confirmed drinking-water rate below (#41). An average rate that meets demand is necessary. The timed scenario also has to account for when usable flow begins and how population changes before it covers demand.

**Balancing candidates.** Housing for 200 and slow growth starting from a surviving population of at least two, given spare housing and sufficient water. These figures are provisional. Housing capacity and the population that the water output can sustain are separate. If two residents can survive on the basic output, growth beyond two also requires water for the additional population.

**Recovery scope.** Basic water production can restore drinking-water service directly while the regular waterworks is offline. The player is responsible for providing any additional infrastructure and inputs that the regular waterworks needs. The headquarters does not need to provide startup energy to meet its basic service requirement. The first construction materials arrive as a one-time shipment on the colony ship. Rebuilding may require a transport with missing materials.

### Priority During Water Shortages

**Confirmed rule (2026-11-03).** Available water first meets the drinking water needs of the entire current population. Other consumers can use the remainder. If the water is insufficient for the population, apply the stock and population decline rules.

**Accepted timing.** Residents continuously receive available water up to actual demand. Stock covers a flow deficit until it runs out. At empty stock, supply of 2 water/h against demand of 4 water/h leaves half the demand uncovered immediately. A shortage ends when current supply covers current demand. Later production does not pay missed drinks. The prototype serves explicitly supplied demand at boundaries. The economy core settles elapsed demand for a fixed resident population. [Drinking-water examples](scenarios/drinking-water-timing.feature) · [#74](https://github.com/bwoester/cold-frontier/issues/74) · [#30](https://github.com/bwoester/cold-frontier/issues/30)

A shortage has different consequences for [fixed upkeep](#pooled-upkeep-settlement) and [recipe work](#sharing-resources-between-upkeep-and-recipes). A facility needs full upkeep to operate. An eligible recipe can slow down or wait for water. Additional effects such as cooling damage remain proposals.

**Test case for S11.** With 300 residents, an empty store and production sufficient for 200, residents receive all available water. None remains for other consumers.

### Colony Survival and Critical Supply

**Game rule.** Each colony automatically prioritizes sustaining its own population during a shortage. Drinking water is the currently defined ongoing survival need. Available drinking water goes to the entire current population first. Upstream production gets priority when ordinary allocation would leave actual drinking demand uncovered. An ongoing deficit can still exhaust stocks and cause population decline. [S11](#s11--survival-despite-water-and-labor-feedback) defines the goal of sustaining a viable remaining population.

**Confirmed requirement (2026-11-24).** The player must retain the colony's last independent recovery path for essential supply. An independent path can use the colony's own stocks and operable infrastructure without a new shipment, construction order, or manual restart. The [headquarters proposal](#autonomous-starting-habitat-proposal) would meet the minimum drinking-water requirement directly. The guarantee covers the survival needs of a viable remaining population. Beyond that minimum, the player is responsible for designing and sizing the colony's production chains. Restart and full utilization of ordinary facilities depend on their actual supply, staffing, and operating conditions.

**Demand.** Drinking water is an ongoing consumption process with water as its input and no material output. Staffing does not exempt a resident from this demand. **Confirmed initial balancing ([#41](https://github.com/bwoester/cold-frontier/issues/41)): 1 unit of drinking water per 50 residents per game hour.** This is a proportional continuous rate, not a requirement for complete groups of 50 residents. Smaller populations also consume water. For example, 150 residents require 3 water per hour and 200 require 4. Use this ratio in player-facing communication and documentation; fractional values may be used where they clarify an example. The rate adopts the historically supported interpretation of the [IceWars wiki evidence](icewars-references.md#drinking-water-and-population). It is an initial balancing value, not a claim about a fixed real-world volume or an immutable game constant. The economy core implements this rate for fixed populations (#74). Shortage effects and survival sizing remain in #30.

```mermaid
flowchart LR
    Mine["Ice extraction"] -->|Ice| Waterworks["Waterworks"]
    Power["Power generation"] -->|Energy| Waterworks
    Waterworks -->|Water| Residents["Residents"]
    Waterworks -->|Water| Cooling["Industrial cooling"]
```

**Reactive protection.** Use ordinary allocation while usable water stock covers any deficit. If ordinary service would fall short, protect a causally supported supply path up to current drinking demand. Keep that preference while it is needed. Release it when ordinary allocation can sustain both the established path and resident service, even at the same effective time. Whole crews and binary upkeep still apply. [Ordinary industrial claims](#sharing-resources-between-upkeep-and-recipes) have no equivalent upstream protection.

A running loop may continue while its gross inputs, eligibility and higher-priority claims are supported. After collapse, a restart needs usable stock, independent production or imports from outside the loop. A static balance around a waterworks and a cooled generator cannot start either from empty stocks by itself. The outcome under partial support remains open. [Allocation and release decision](https://github.com/bwoester/cold-frontier/issues/95#issuecomment-7416963726) · [Owner clarification](https://github.com/bwoester/cold-frontier/issues/95#issuecomment-7417660140)

**Example for #30.** Residents need 2 water/h. A funded waterworks uses 4 energy/h to make 2 water/h at full capacity. Ice is sufficient. A steel recipe requests 2 energy/h. With 4 energy/h supplied, no stored energy and no other claims, ordinary sharing gives each pool two thirds of capacity. The waterworks makes 4/3 water/h. One stored water covers the deficit for exactly 90 minutes. At exhaustion all 4 energy/h go to the waterworks. The steel recipe waits. If the competing 2 energy/h are instead a building's fixed upkeep, releasing them requires a [building decision](https://github.com/bwoester/cold-frontier/issues/129). If the available ice supports only 1 water/h after exhaustion, residents receive that amount and the remaining demand goes unmet.

**Power example.** Self-sufficient power generation is a design direction. Solar panels or solar power plants are candidates that can produce energy once built without ongoing supplies such as cooling water. The player can choose water-cooled generation instead. If the colony runs out of power and its only water is needed for drinking, its water-cooled plant and regular waterworks can remain idle while the protected supply keeps residents alive. An installed, operable independent power source can help restart the regular chain if it supplies enough energy and the waterworks also has ice and staffing. See #30 for the recovery scenarios.

**Industrial example.** Test values: A steelworks needs 10 iron per hour at full capacity. Its mines supply 6 per hour and no stock or delivery makes up the gap. The colony can operate only within that input budget over time. The player can add extraction capacity, arrange imports, or accept idle time. The exact timing and output depend on whole-unit starts and the effective recipes.

**Accepted upkeep rules.** Service eligibility is binary. At the effective time of shutdown the affected function stops providing its service and stops accruing the upkeep associated with that operation. Missed payments create no arrears, and amounts actually paid for earlier operation stay spent. Building-specific rules determine further consequences and recovery conditions. For example, a research facility loses its contribution to the research rate while the player keeps progress already earned.

**Automatic recovery.** The policy for requesting recovery of upkeep-disabled facilities is interchangeable. Each facility's first automatic attempt is due eight elapsed game hours after its shutdown. An unsuccessful attempt schedules that facility's next opportunity eight hours later. Facilities due at the same instant share the available supply. A retry requires full current upkeep support for a positive interval. There is no minimum operating duration or stock reservation. Output from facilities recovering at that instant becomes available to actual work during the ensuing interval and cannot support another admission in the same retry round. A retry applies ordinary supply, staffing, allocation and building-specific eligibility checks. Only success restores the service. An optional manual request uses the same checks. A recipe paused solely for lack of an input can resume as soon as its supported work can continue. [Recovery policy](https://github.com/bwoester/cold-frontier/issues/96)

### Pooled upkeep settlement

**Accepted target (#106).** Aggregate applicable upkeep rates per colony and resource, according to the actual operating states. Use each resource's declared settlement property, not its identity. An idle recipe does not waive fixed upkeep. Apply [resource priority](#sharing-resources-between-upkeep-and-recipes) to each proposed set.

- **Continuous resources:** Consume actual upkeep throughout supported operation. Available stock bridges a deficit between supported inflow and demand. At empty stock, full ongoing demand must be supported by flow; otherwise the affected operation cannot continue. For example, 1 energy in stock, 10 energy/h upkeep and 8 energy/h independent supply support full operation for 30 minutes. At exhaustion, shut down unless supply at that effective boundary restores full coverage.
- **Discrete resources:** Withdraw a whole unit into a paid upkeep pool before uncovered positive demand starts or paid coverage expires. Consume the paid balance at the aggregate applicable rate. One unit supports all contributors to that resource pool for the corresponding duration, not one unit per facility. Paid coverage is not spendable or transportable stock, does not occupy ordinary storage, and is never refunded. Retain the unused balance through changes of rate, shutdown, destruction of all contributing buildings and subsequent recovery. At zero demand, consumption of coverage stops. No reset grants free operation.
- **Mixed upkeep:** Commit discrete funding only for a configuration with supported positive operation, including full continuous upkeep and all other applicable eligibility conditions. No forecast or reserve covering the entire prepaid period is required. A discrete pool consuming 2/h prepays one unit; if continuous support fails after 6 minutes, 0.8 paid units remain for future use. If continuous support is absent from the outset, do not buy a discrete unit merely to attempt activation.
- **Atomic funding:** At the effective boundary assess the whole proposed operating set after resident priority, including existing paid coverage and all required new discrete units. If any requirement cannot be supported, make no new discrete debit for that failed assessment. A separate strategy returns a complete feasible shutdown/activation selection together with the proposed order for checking the selected automatic restarts in one invocation. Reevaluate the resulting supply and demand, including lost or gained operating contributions and causal support, at the same effective time. Validate the result and commit the required new discrete funding atomically for the supported set. Trial selections do not debit stock, consume coverage, advance work or trigger actual building consequences. Already earned work and actual elapsed payments are not reversed.
- **Activation and recovery:** Newly completed buildings and eligible recovery candidates may compete with existing operating buildings; there is no unconditional incumbent protection. Individual activation prerequisites, resident priority and causal support still apply. A rejected or disabled facility provides no operating benefits. The strategy need not optimize output or minimize shutdowns; the returned set must be fully supportable. The exact policy and proposed quality goals (including avoiding pointless exchanges) are tracked in [#47](https://github.com/bwoester/cold-frontier/issues/47). Newly disabled buildings cannot automatically retry at the same instant.

**Example of pooled coverage.** Two buildings together need 2 discrete units/h. One unit is prepaid at opening. After 15 minutes one building is destroyed; the remaining 0.5 paid units support the surviving 1/h demand until minute 45. If all contributors disappear instead, the balance remains until eligible demand resumes.

**Current prototype (#53, #67, #70; superseded settlement).** The engine instead accrues demand retrospectively and pools whole amounts due into one atomic bill. It retains fractional unpaid carry, and its initial selection policy uses newest eligible contributors. These are implementation facts, not the target prepayment rules. The existing bound tests document that behavior until the target is implemented.

**Shutdown effects.** Apply the validated selection at the effective boundary before new work. Stop the affected services and their associated upkeep; retain paid coverage and earned progress according to the rules above.

- **Extraction.** A stopped building ends its contribution to shared extraction.
  Earned quantities settle according to the resource definition and storage rules.
- **Recipe processing.** A stopped building ends its contribution to shared
  processing. Other operating buildings can finish the funded unit while its continuous inputs are supported. If capacity
  falls to zero, the operation retains its committed discrete ingredients and progress. Work can resume only with supported continuous inputs.
- **Activation boundary (decided gameplay rule; partial implementation, #75).** Construction completion establishes physical existence, not operational benefits. All operational effects, including storage capacity and scanner range, require operational status after supply and shutdown evaluation. A newly completed building selected for shutdown never grants its benefits. The rule is independent of the ordering of earned-work substeps; completing construction last is a readability convention. See [colony phases](colony-phases.md).

- **Building-specific effects (not implemented).** Research capacity and recovery follow the [decided research rules](#account-wide-research). Orbital shipyards are a [deferred feature concept](#orbital-shipyards-deferred-feature); their earlier agreed upkeep effects remain useful context, but pooled shipbuilding is still a proposal.

The [colony phase order](colony-phases.md) and
[accepted upkeep scenarios](scenarios/mixed-upkeep.feature) specify target behavior; [fixed upkeep prototype regressions](scenarios/fixed-upkeep.feature) preserve the earlier implementation expectations.

### Resource Allocation Audit

For the same inputs and effective times, direct and subdivided advancement must preserve which decisions took effect, their causes, and their consequences. Record layout, aggregation, retention and historical replay are separate questions in [#78](https://github.com/bwoester/cold-frontier/issues/78).

- **Drinking-water priority.** When it is triggered, record what the normal allocation would have produced or supplied, the projected shortfall that triggered the change, the strategy chosen, and its effect on supply and affected operations. In the steelworks example, show the competing energy demand, the energy redirected to the waterworks, and the change in drinking-water output.
- **Fixed upkeep.** Record the demand, the amount paid, and any shortfall. Record the eligible stock for a failed bill, the buildings selected for shutdown, and any building-specific transition that follows. For the future orbital shipyard feature, this would include the controlled descent and loss of that yard's capacity. Colony-level totals can summarize demand, payment, and unmet upkeep by resource.
- **Mining and recipes.** Show what mining and recipes do with the remaining eligible stock and operational infrastructure, including relevant output, recipe starts or blocks, and their effective order when they share a game time.

### Planned Verification

S9–S11 below are domain test specifications. Once production, consumption, labor, and population rules are defined, implement S11 in particular as an automated simulation regression test. **Documented, awaiting simulation.** The necessary formulas and protection mechanism remain open. An example implementation now would have to invent undecided game rules.

## Population and Labor

**Clarified by the project owner on 2026-11-02:**

- Every citizen is available to work in principle. The initial design has no separate labor participation rate or population groups.
- Buildings create ongoing labor demand. Economic work does not consume citizens as a material.
- If population exceeds ongoing staffing needs, the surplus is **free population**. It enables orders with a population cost.
- If population falls below staffing needs, the economy is understaffed. Release whole crews as needed. The choice among competing jobs remains open.
- Whether individual construction and research orders need ongoing staff or only their operating buildings do remains open.

**Terms.** For population P and total ongoing building staffing demand D, the surplus is max(0, P − D) and the shortfall max(0, D − P). These figures describe demand and leave staffing order and productivity formulas open. With demand of 1,000 and 800 citizens, the shortfall is 200 workers.

### Construction Costs, Ongoing Consumption, and Staffing

**Confirmed distinction, 2026-11-02.** Buildings and vehicles can have construction costs and ongoing operating costs. Define which costs apply to each type.

| Cost or requirement | Unit and meaning | Effect |
| --- | --- | --- |
| Construction cost | One-time resource amount, optionally including population | Deducted from the respective stock. Cancellation refunds follow the separately defined refund rule. |
| Ongoing resource consumption | Amount per unit of time, likely shown per hour according to the project owner | The stock falls by the amount actually consumed during operation. Exact rates, partial operation, and behavior during shortages remain open. |
| Ongoing staffing demand | Number of citizens assigned at the same time | Citizens remain part of the population and are unavailable for other work or as free population while assigned. There is no repeated hourly deduction. |

**Population as a construction cost.** A one-time population cost removes citizens from the population stock being charged. Ongoing staffing ties up citizens without consuming them. Both may apply to the same type. A fleet crew system remains open. The narrative explanation for spending population, such as assignment to a crew, does not establish that the citizens died.

**Example to clarify the terms.** With 1,000 residents and a staffing need of 800, 200 are free. A one-time population cost of 100 reduces the population to 900 and leaves 100 free if demand stays the same. An additional ongoing staffing need of 100 leaves 1,000 residents and raises demand to 900, also leaving 100 free. Those assigned in the second case still count toward water and housing demand. Any separate supply for the people removed from the planet's stock in the first case remains undefined.

**Still open.** Releasing staff when facilities close, casualties from destruction, refunding one-time population costs on cancellation, and assigning population stocks to vehicles. Ongoing staffing does not automatically reserve people for queued construction orders.

**Deferred ideas:**

- Model fleet personnel separately or solely through population construction costs.
- Reassign staff between the economy and fleet, and temporarily deactivate ships.
- These options remain open. Fleet crew management is outside the scope of the first economy model.

### Allocation and Productivity During Understaffing

**Accepted direction.** Assign whole crews. A building function is either eligible or ineligible. When the available workforce falls below occupied jobs, release whole crews immediately. Workers reassigned elsewhere retain those jobs on recovery. A crew assigned to an eligible facility remains part of resident water demand. Actual throughput still depends on supported inputs and pooled capacity. Losing one of two identical crews can reduce the pool's capacity without making either crew fractional. [Staffing decision and study](../resource-model-study.md#gameplay-requirements-and-model-status)

**Open.** Which whole crew is released when several jobs compete, and what happens exactly at a population threshold? Selectable priority profiles and manual assignment are possible future controls. The exact allocation policy must preserve critical supply, worker exclusivity and reproducibility.

**Specialization idea.** Genetics could support economic specialization and reward collaboration. See [[icewars-references#Player Recollection – Specialization Through Genetics|the IceWars account of genetic specializations]]. A switchable allocation profile and a permanent specialization bonus have different effects. Their integration, costs, and whether specializations can change remain open.

Verify that splitting an advance around a crew release preserves its effective time and that adding workers cannot make unsupported production feasible.

## Buildings and Construction

**Confirmed general rule.** Players cannot voluntarily demolish completed stationary buildings. Construction cancellation is a separate operation. Reversible deployment of [mobile stations](#mobile-stations-deferred-concepts) is not building demolition.

**Confirmed initial combat scope.** Players cannot select individual buildings for destruction in an attack. Ordinary raids fight defending ships and defensive structures and leave ordinary buildings outside the set of targets. Ordinary buildings can be destroyed only if the attacker explicitly chooses to attack infrastructure instead of raiding for resources and the fleet includes bombers or other ship classes capable of attacking infrastructure. Combat resolution determines which eligible buildings are lost. The exact selection method remains open.

**Deferred idea.** Let players manually mothball individual buildings. The effects on operating benefits and upkeep would need a separate decision if this is revisited.

**Current code.** The enum includes an iron mine, a solar cell, solar, coal, and nuclear power plants, a steelworks, an observatory, energy storage, housing, a bunker, a town center, a defense platform, and a shipyard. A construction queue and construction progress exist. The building list remains provisional.

### Costs, Cancellation, and Progress

**Source and status.** The project owner clarified these points on 2026-11-02. The table identifies confirmed rules and design directions.

| Aspect | Documented behavior | Status and scope |
| --- | --- | --- |
| Construction costs | Deduct costs when the order enters the queue, even if it must wait. | Confirmed rule. The point at which research costs are deducted has not been separately confirmed. |
| Voluntary construction cancellation | The player receives only part of the resources spent, even for an order that is still waiting. | Confirmed rule. A fixed share applies regardless of progress. The share, rounding, and affected resources remain open. |
| Purpose of cancellation losses | Construction slots should not provide lossless protection against raids. | Confirmed design intent. Partial refunds alone might still leave profitable protection strategies. |
| Buildings and research under impaired conditions | Progress should slow, for example when power is scarce. | Confirmed design direction. Define triggers, severity, combined effects, and recovery. The preliminary preference is to avoid a complete stop. Research with zero research capacity pauses under the confirmed upkeep rule. No general loss of existing progress has been established. |
| Orbital shipyards | Earlier yard-local rule: destruction also destroys ships being built there; waiting orders are treated as voluntarily canceled. | Previously agreed in the yard-local model; revisit against the later pooled shipbuilding proposal. See [deferred orbital shipyard concept](#orbital-shipyards-deferred-feature). |
| Different order types | Conditions and consequences can differ for construction, research, and shipbuilding. Other rules can follow. | Game design flexibility. There is no requirement for a universal job framework or plugin system. |

**Time and costs.** Prepaid construction costs and progress over time are separate domain quantities. Limited construction capacity makes time strategically valuable without requiring a shared account that spends both time and materials. The earlier model of consuming time continuously as a resource is historical design work. Ongoing staffing is defined as an assigned number of people. Consumable operating inputs are expressed as amounts per unit of time. Specific energy, consumption, and progress rules remain open.

**Open edge cases and checks on design intent:**

- **Queue.** Costs are deducted when the order is queued. Starting the work later does not charge it again.
- **Refunds.** The same fixed share applies to active and waiting construction orders, based on the price actually paid including the queue surcharge. The share is independent of progress. Its size, rounding, and storage limits when crediting the refund remain open.
- **Correction window (proposal).** Players might be able to reverse a mistaken order within a few minutes without loss. This must not provide extra protection against raids. Test queuing construction shortly before an attack, reversing the order before or during the attack, and receiving a full refund afterward. Also test repeated queuing and reversal. Duration and exact rules remain open.
- **Resource protection.** Even with losses, investing resources in construction orders can pay off if the expected refund exceeds the stock that would survive an attack. Test whether this happens under the rules.
- **Cancellation, incidents, and destruction.** The partial refund applies to voluntary construction cancellation. Destroyed shipyards lose ships under construction per S8. Refunds after destruction remain open.
- **Progress.** Specific slowdown triggers, a possible zero rate, resumption, and the order of other simultaneous events remain open. The timing boundary is documented under [Construction Completion and Production Progress](#construction-completion-and-production-progress).
- **Free construction minutes.** The [[icewars-references#Player Recollection – Free Construction Minutes|historical acceleration mechanic]] is separate from the rules for Cold Frontier.

### Construction Completion and Production Progress

**Confirmed rules (2026-11-17):**

1. Until the effective completion time, calculate production with the facilities that were already in place. The construction site contributes no production.
2. At the effective time, account for the new building as complete. Completion itself creates no resources and does not change production retroactively during the construction period.
3. An eligible completed building contributes from operational activation onward. A tick or advancement call must not introduce an additional delay.

This sequence defines when the gameplay effects apply. The current implementation uses the colony gameplay phases. Other actions that can take effect at the same time still need their own priority rules.

**Rates and availability.** Hourly rates apply over elapsed game time under actual operating conditions. Discrete production retains unfinished progress until a whole good becomes available. Continuous output is available as earned. Additional queries, shorter advances and construction completion preserve both stock and unfinished work. A newly activated building contributes only from activation onward.

**Discrete iron example.** A new operating mine starts from zero with sufficient storage. Each of two consecutive intervals yields half an iron.

| Checkpoint | Total produced | Available for player actions | Remaining fractional progress |
| --- | ---: | ---: | ---: |
| At completion | 0 | 0 | 0 |
| After the first interval | 0.5 | 0 | 0.5 |
| After the second interval | 1 | 1 | 0 |

Advancing directly across both intervals must yield the same state and effective time of availability. Evaluating the same game time again creates no further production. The duration of each interval follows from the rate and operating conditions in the test and establishes no general rule.

### Pooled Extraction per Colony and Resource

**Confirmed rule (2026-11-17).** Pool all amounts of the same extracted resource within a colony, including fractions. For a discrete resource, whole units of the total are available and the remainder is shared extraction progress. For a continuous resource, the pooled yield enters stock as extracted, subject to consumption and storage. Individual mines need not complete whole units. Keep resources and colonies separate.

Each building contributes according to its actual operating time and output. A new building adds extraction from operational activation onward. The pool retains the progress it earned before activation. The same total extraction under the same conditions yields the same available quantities and remaining progress, regardless of the distribution across buildings. Use effective rates so pooling accounts for actual shortages and operating conditions.

**Player experience.** Availability follows the colony's total extraction. Many slow mines together regularly yield usable units without waiting for individual mines to finish.

The [pooled extraction Gherkin scenarios](scenarios/pooled-extraction.feature) explicitly compare one mine at 6 iron per hour with two mines at 3 iron per hour each. They also test retention of the shared remainder and completing a new mine when fractional progress already exists. All rates and times are test values.

### Pooled Processing per Colony and Recipe

Buildings in one colony running the same effective recipe contribute their supported rates to one shared operation. Different recipes and colonies retain separate progress even when their outputs coincide. At an effective boundary, earned extraction settles before eligible recipe funding. An operationally eligible pool can fund one operation from shared spendable stock. A funded operation at zero progress occupies that same position in the pool.

| Moment | Discrete resources | Continuous resources |
| --- | --- | --- |
| Funding | An eligible pool with no funded operation commits its complete discrete bill together once if all items are available. An incomplete bill leaves all items in stock. | Funding uses no continuous inputs. It can occur with zero continuous supply. |
| During work | Committed inputs stay with the operation. Discrete outputs are still unavailable. | For each increment of actual work, debit each continuous input and credit each continuous output in recipe proportions, subject to storage and priority. |
| Interruption and restart | Retain commitments and progress. On resumption use the remaining work, with no second start payment. | While work is paused, the recipe draws and produces zero. Previously earned output and actual consumption stand. |
| Completion | Credit each discrete output once. Evaluate funding for the next operation at the same instant, even if the completed operation exhausted a continuous input. | Only the final increment of work earns flow. Completion adds no second credit. |

Determine actual work for the following elapsed interval from eligible capacity and causally usable supply, with resident priority. Funding takes zero game time and establishes no work, output or causal support. With zero work there are no continuous debits or credits. Funded operations retain their discrete inputs even if they have never worked. There is no automatic expiration, release or reassignment of those inputs.

**Shared continuous ingredients ([#130](https://github.com/bwoester/cold-frontier/issues/130), accepted target).** Different recipe pools can draw the same continuous resource from one colony stock at the same time. Each pool keeps its own progress and discrete commitments. Charge the shared stock for the sum of actual withdrawals, including any fixed upkeep. When available supply covers every claim, all otherwise eligible pools work at their supported rates. If stock bridges a deficit, calculate exhaustion from the combined net draw and reassess all affected rates at that instant. See [sharing resources between upkeep and recipes](#sharing-resources-between-upkeep-and-recipes) for the initial allocation strategy.

**Energy example.** A waterworks consumes 4 energy/h and a steelworks consumes 2 energy/h at full output. With 6 stored energy, no inflow and no other claims, both run for one hour. After 30 minutes the waterworks has used 2 energy and the steelworks 1, leaving 3. With only 3 energy at opening, both instead reach exhaustion at minute 30. Discrete ingredients for the next operation can still be committed then. Further work needs energy. [Shared input scenarios](scenarios/resource-settlement.feature)

When eligible pools compete for discrete inputs, the deterministic funding strategy may choose a pool with no currently usable continuous input. For example, it may give the last ice to a waterworks without energy while a second recipe could otherwise use it immediately. This is a valid outcome. Actual work still obeys capacity, priority and supply constraints. [Funding decision](https://github.com/bwoester/cold-frontier/issues/105#issuecomment-7460992027) · [Allocation #47](https://github.com/bwoester/cold-frontier/issues/47) · [Broader reservation question #44](https://github.com/bwoester/cold-frontier/issues/44)

**Waterworks example.** At 10 operations/h, an eligible plant commits 1 ice at minute 0. With adequate energy, by minute 3 it has used 1 energy and supplied 0.5 water. If a second identical plant activates then and all inputs remain supported, they finish the remaining half in 1.5 minutes. The operation has used 1 ice and 2 energy and supplied 1 water in total. With no more ice, another operation cannot start. A pause at minute 3 would instead preserve half an operation and its committed ice.

The same rules apply to any mixture of ingredients and products, including recipes with only one settlement mode. [Mixed-resource acceptance examples](scenarios/resource-settlement.feature) · [Effective-time phases](colony-phases.md)

### Sharing resources between upkeep and recipes

**Accepted priority.** After [drinking-water protection](#colony-survival-and-critical-supply), fixed upkeep has priority over ordinary recipes drawing **the same resource**. A building that needs cooling water takes water before ordinary water-consuming recipes. The waterworks still competes for energy on equal terms with other ordinary producers. This rule applies to all resources. The [upkeep](#pooled-upkeep-settlement) and [recipe funding](#pooled-processing-per-colony-and-recipe) rules still govern whole-unit commitments.

**First strategy for ordinary work ([#130](https://github.com/bwoester/cold-frontier/issues/130#issuecomment-7672017928)).** Share scarce continuous inputs by joint progressive filling. Raise the utilization of all eligible, funded pools by equal percentage points. When the available flow of an input is fully allocated, hold each pool using it at the rate reached. Handle simultaneous limits together. Continue raising the others with the remaining supply. A pool blocked on one input leaves the other inputs it cannot use available to its peers.

| Example with empty, usable stores | Result |
| --- | --- |
| 5 energy/h available, 2 energy/h fixed upkeep. Two recipes request 4 and 2 energy/h. | Upkeep receives 2. Both pools reach 50% utilization, drawing 2 and 1 energy/h. |
| 2 energy/h available. A pump and an industrial recipe each request 2 energy/h. Each unit of energy used by the pump yields one water. A facility needs 2 water/h as fixed upkeep. No other water supply or residents. | Each pool draws 1 energy/h. The pump supplies only 1 water/h, so this operating set fails the upkeep check. With the competing recipe capacity removed, the pump can cover the full claim. |

**Check the whole operating set.** Count the actual continuous output of supported recipes through shared stock, including at zero balance with positive capacity. A usable reserve can cover a deficit until its exact exhaustion. If the chosen rates leave any fixed claim unsupported, reassess a complete operating selection at that instant. Another split might have avoided a shutdown. The colony has no obligation to search all such splits. [Allocation scenarios](scenarios/shared-input-allocation.feature) · [Selection policy](https://github.com/bwoester/cold-frontier/issues/123)

**Single water producer.** The [drinking-water regression example](scenarios/shared-input-allocation.feature) tests a minimum share for a single waterworks. Count protected work toward its utilization at the original full capacity. With empty, usable stores, residents need 2 water/h. The waterworks can convert 4 energy/h into 4 water/h and industry requests 8 energy/h. At 4 energy/h supply the waterworks must run at 50% to serve residents. The remaining 2 energy/h bring industry to 25%. At 9 energy/h ordinary sharing supports 75% for both, so protection ends and the waterworks makes 3 water/h.

**Scope.** In #130, continuous recipe inputs come from usable stock or supply independent of recipe work for the proposed set. A supported recipe can supply fixed upkeep through shared stock. Using that product as a continuous recipe ingredient is a [separate case](https://github.com/bwoester/cold-frontier/issues/131).

### Delayed Cancellation and Loss of Prerequisites

**Clarified by the project owner on 2026-11-02:**

- **Confirmed rule for voluntary cancellation.** When cancellation is accepted, an active or waiting construction order moves to **“canceling”**. Active progress stops immediately. A waiting order cannot start in that state even if a construction slot opens. The construction or waiting slot stays occupied until cancellation finishes. Then the partial refund is credited and the slot is freed. **5 minutes** remains a preliminary balancing value.
- **Open cancellation questions.** Can cancellation be withdrawn? How do attacks, destroyed construction slots, or storage limits affect a cancellation in progress?
- **Operating conditions.** Power and free population are initial candidates. Other conditions can be added, and the list remains open. Free population is the surplus above ongoing building staffing needs. See [[economy#Population and Labor|Population and Labor]]. Its use in orders remains open.
- **Preliminary preference to avoid standstill.** The project owner would initially prefer to avoid complete standstill during shortages so accounts cannot become entirely stuck. Minimum progress and its rationale and limits remain open. A positive rate without power or population has not been specified.
- **Proposed pooled ship construction.** The colony owns ship construction work. Operating shipyards contribute to throughput, like mines contributing to extraction. Losing a shipyard reduces subsequent throughput. Funded work retains its progress and pauses if there is no remaining capacity.
- **Design tension.** Losing a prerequisite could wipe out weeks of saved-up investment. The historical frequency of such cases is unknown. Assuming they are rare does not establish that the loss is acceptable.

**Proposed distinction.** Consider start prerequisites such as unlocks, operating conditions that affect progress, and the physical facility that carries out an order separately. Losing a research prerequisite can have different consequences from losing a shipyard’s contribution to pooled construction. Classify each prerequisite in the context of its mechanic. A general cancellation rule for all prerequisite losses remains open.

**Additional check for blocked progress.** If delayed cancellation holds a construction slot until it completes, determine whether lack of power or staff can also slow cancellation. One proposal keeps voluntary cancellation available as a time-bounded way out. The rule remains open.

### Queue Surcharges and Collaboration

**Timing for construction modifiers.** An order retains the queue time factor set on entry. At actual construction start, the other modifiers in effect at that time apply. If they change during construction, the default is to apply them to the remaining work from their effective game time. Existing progress is retained. Sources may include research, genetics, planet attributes changed through terraforming, and operating conditions. The applicable modifiers remain open.

**Proposed combination.** Multiply simultaneous speed factors. A 20% speed increase and a 25% speed decrease yield 1.20 × 0.75 = 0.90. The queue factor increases the work required. If the surcharge is represented through speed, a time factor of 1.21 corresponds to a speed factor of 1 / 1.21. Apply the surcharge exactly once. Changes affect remaining work from their respective effective times.

**Model requirement.** Calculate progress from effective influences and their timestamps regardless of their source. It should be possible to add sources without tailoring progress rules to each one.

**Test case.** An order enters waiting slot 2 with a time factor of 1.21. Before construction starts, research affecting build time takes effect. At the start, use both the stored factor of 1.21 and the new research modifier. Moving up the queue leaves the stored factor intact.

**Test case for construction in progress.** An order takes two hours under initial conditions. After one hour, half the work is done and build speed increases by 20%. With all else equal, the remaining work takes 50 minutes. The same effective speed change yields the same result whether it comes from research, genetics, or terraforming. The queue factor stays in effect.

**Confirmed design direction, 2026-11-02.** The project owner wants to retain the queue surcharge. Time and limited construction capacity should remain strategically valuable. Planning ahead can cost more than submitting orders promptly by hand. Brief logins without meaningful decisions are not a goal.

**Additional design intent, 2026-11-08.** Players can pay queue surcharges to take longer breaks when needed. Timely manual orders cost less and reward active play, and planning ahead allows longer absences. Players can switch between the two as needed. Together with longer build times later in the game, this reduces the demands on players. The resource and time surcharges remain balancing questions. See [Evolution and Play Rhythm](evolution-and-balancing.md#4-construction-time-and-a-less-demanding-play-rhythm).

**Confirmed rule.** Each planet has its own building construction queue. Initially, exactly one building order can wait in addition to the active order. A queued order costs more and takes longer to build. The preliminary balancing value is a multiplicative 10% surcharge per waiting slot on cost and time. Slot 1 has factor 1.1, and slot 2 has 1.1 × 1.1 = 1.21. Deduct the increased cost on entry. The time surcharge determined by the slot on entry remains in effect when the order moves up and starts. A second waiting slot can be unlocked later, for example through optional genetics.

**Construction duration.** Apply the time multiplier in effect at construction start to the base duration. Construction reaches one whole building at the resulting effective time, including fractional game seconds. For a 10-second base duration, factors of 1.24, 1.25, and 1.26 give 12.4, 12.5, and 12.6 game seconds. Mid-construction speed changes and rounding of costs and refunds are separate rules.

**Open.** Affected resources, interaction with free construction minutes (BFM), and the unlock mechanism.

**Possible relief.** Delegating account care could reduce individual time pressure and reward collaboration and coordination. Historical inspiration comes from the [[icewars-references#Player Recollection – Sitter Login|restricted sitter login]]. Cold Frontier has yet to decide on specific permissions or sitter rules.

**Analysis.** Restricting direct interactions with other accounts limits direct resource funneling through these permissions. Multi-account use and indirect benefits can still be possible. Define allowed actions and limits on delegated account care before choosing technical protections.

Historical inspiration: [[icewars-references#Player Recollection – Planetary Construction Queues|the account of planetary construction queues]].

**Further open questions.** Which queue and concurrency rules apply to shipbuilding? Which other prerequisites must hold only at the start of research or shipbuilding, and which until completion?

## Account-Wide Research

**Maturity:** Decided rules, not implemented. Candidate for near-term development once the economy and a running prototype are ready. Follow-up: [#72](https://github.com/bwoester/cold-frontier/issues/72).

**Confirmed rules.** A player can have one research topic in progress across the entire account. Research has no waiting queue. An otherwise eligible topic can start with zero research points per hour if the account has no topic in progress. It occupies the account's research slot immediately and begins to accumulate progress automatically when capacity becomes positive. A paused topic still occupies the slot. The next topic needs its own start order once the slot is free. Other start prerequisites and research costs remain open.

**Example.** A player's research facilities contribute zero points per hour because their upkeep is unpaid. The player starts a topic while a resupply transport is en route. A second start order from another colony is refused because the first topic already occupies the account's slot. When the supplies arrive and upkeep is covered, the first topic starts gaining progress automatically. The player does not need to return to issue another order.

**Capacity and recovery (decided).** Operating research facilities contribute to the account-wide rate. An unpaid upkeep shutdown removes the affected contribution at its effective game time. Remaining capacity continues work; zero capacity pauses the topic without losing earned points. Contributions resume once the facilities are supplied and meet their other operating requirements, without arrears or a new research order. The concrete facility recovery trigger, costs, prerequisites, unlock lifetime and cross-colony coordination remain open.

**Same-time eligibility (decided example, not implemented).** An action evaluated in the player phase cannot use a research unlock that becomes available later at the same time. A completing facility that is selected for shutdown does not grant its operating unlock; a surviving facility can grant it after settlement. Start eligibility is distinct from research progress capacity. See the [phase scenarios](scenarios/colony-phases.feature) and [upkeep scenarios](scenarios/fixed-upkeep.feature).

## Orbital Shipyards (Deferred Feature)

**Maturity:** Deferred feature concept; not implemented. Earlier agreed design context is retained here, not a commitment to implement or refine it now. Follow-up: [#73](https://github.com/bwoester/cold-frontier/issues/73).

**Earlier agreed design.** Planetary and orbital yards of different sizes support different ship classes. Orbital construction is faster and less expensive. Orbital yards require continuous fuel upkeep. When selected for shutdown after a pooled shortfall, a yard makes a controlled descent, lands undamaged, loses its contribution to shipbuilding and incurs no orbital upkeep while grounded. The player can order ascent by paying a one-time fuel cost at order entry; ascent takes time and occupies the colony building construction queue. The yard contributes again once in orbit and supplied. No automatic ascent; no loss of earned work merely due to upkeep shutdown.

**Proposal / unresolved conflict.** The original yard-local model lost ships under construction when their yard was destroyed and treated waiting orders as voluntarily canceled. The later pooled shipbuilding proposal instead retains funded shared progress and reduces capacity, pausing if none remains. Reconcile these models when shipbuilding is designed; the two-yard 40% scenario is provisional. The scope of queues, capacity, ascent/descent timing, destruction consequences and balancing values remains open. See [#49](https://github.com/bwoester/cold-frontier/issues/49) for historical context; its earlier per-building payment model was superseded by pooled upkeep in #53/#67.

## Storage and Bunkers

**Confirmed rules.** Each colony keeps one shared stock per resource. Producers credit that stock and consumers withdraw from it. Every transfer of discrete goods or continuous resources between buildings goes through this stock. Storage facilities increase capacity. Bunkers protect a fixed quantity per supported resource and can add storage capacity. The colony can spend protected stock. [Storage decision](https://github.com/bwoester/cold-frontier/issues/95#issuecomment-7356027001)

**Capacity source (decided 2026-12-01, implementation tracked in #75).** For each resource requiring storage, capacity is the sum of contributions of operational buildings only. There is no separate intrinsic colony base capacity; the headquarters can supply starting capacity through its ordinary building definition. Distinguish unlimited storage from limited storage with zero available capacity. Ordinary passive storage is the current design preference, not a restriction: future storage buildings may require upkeep.

For resources that require storage, capacity caps stock regardless of resource origin. Consistent enforcement across extraction, recipe output and other credits is tracked in [#76](https://github.com/bwoester/cold-frontier/issues/76). Full storage does not throttle otherwise supported work. Consumption can absorb concurrent production at positive capacity. Discard surplus that cannot fit after eligible uses. Storage facilities and bunkers can support one or more resources. Capacity applies separately to each supported type. An ice and water store with capacity 100 holds 100 ice and 100 water at the same time. Free ice space cannot add water capacity. Energy has its own storage. Bunker protection applies separately per supported resource in the same way.

For the initial storage rules, chemical elements and energy each provisionally have their own storage. Ice and water share a building with separate capacity for each. Iron, steel, and VV4A can be stored without limit on the surface. Housing caps population.

**Configurability requirement.** Resource types, whether they require storage, and building contributions to storage and protection should be configurable in game data within the supported rules. It should be possible to add resources or change assignments without changing the simulation.

**Deferred architecture idea (2026-12-01).** A resource definition could declare whether the resource requires storage, allowing new resource types and storage assignments to be introduced through game data. A later extension could make that rule depend on planet type: for example, iron and steel can be piled up on a solid planet, whereas a hypothetical colony on a gas giant might need dedicated storage for them. Gas-giant colonization and its storage rules are illustrative ideas, not decided gameplay. The existing configurability goal does not prescribe a resource registry, rule hierarchy, dynamic resource loading or planet-specific override mechanism. These ideas are explicitly outside #75 and are not required for #76; revisit when justified by game design.

**Confirmed rule for initial bunkers.** Bunkers can also protect iron, steel, and VV4A up to a fixed amount per resource. For these resources with unlimited storage, bunkers provide protection capacity. The protected quantity is independent of storage capacity.

**During elapsed time ([#107](https://github.com/bwoester/cold-frontier/issues/107)).** Enforce actual capacity throughout the interval. At positive capacity, supported inflow and withdrawals can occur together through shared stock, even when it starts empty. For example, with 6 energy/h arriving and 6 energy/h consumed, stock can stay at zero. At zero capacity the same inflow is lost and consumers receive zero. Record overflow when it occurs. A later withdrawal cannot recover it. A [collapsed loop](#colony-survival-and-critical-supply) needs independently usable supply to restart.

**At one effective instant.** Credit earned goods and authorized deliveries to common stock in [phase order](colony-phases.md). Defer the capacity limit until after eligible instantaneous claims, including discrete upkeep and recipe funding. Even at zero opening and final ice capacity, a delivered ice unit can enter stock and fund an eligible waterworks at that instant. No game time passes, so the waterworks consumes no energy and produces no water during settlement. Discard only the spendable surplus above final operational capacity. If this final step discards any surplus, the closing stock equals the final capacity. A pending building contributes capacity only upon activation. Paid upkeep coverage and committed ingredients are outside spendable stock. These rules apply with or without a headquarters. [Boundary cases](scenarios/storage-settlement.feature) · [Decision on zero capacity](https://github.com/bwoester/cold-frontier/issues/107#issuecomment-7437826700)

The [legacy prototype](colony-phases.md#storage-loss-and-balancing-considerations) clips incoming credits immediately and drops excess stock upon shutdown.

**Gross movements and losses.** Quantities of the same resource in the common stock are interchangeable. Record gross extraction/production, individual completed delivery quantities, actual withdrawals or funding, and aggregate storage losses per resource. Do not assign consumption or loss to particular incoming units or original stock. For example, 90 opening ice + 5 extraction + 15 delivery − 4 recipe funding − 6 overflow = 100 closing ice. Meaningful contribution breakdowns and explanations are desirable; exact reporting granularity and representation remain [#78](https://github.com/bwoester/cold-frontier/issues/78). [Storage decision](https://github.com/bwoester/cold-frontier/issues/95#issuecomment-7356996140) · [Replacement example](colony-phases.md#storage-loss-and-balancing-considerations)

**Confirmed balancing direction.** Upgrade costs rise more than proportionally for storage and even more steeply for bunkers. Bunkers should protect only a small emergency reserve relative to normal stocks. Protection per resource and level is a balancing value. Small storage buildings should be cheap, level 5 should already cost much more, and level 10 should require longer saving. Level 15 should be practically unaffordable. Prices and capacity curves remain open. Capacity may grow nonlinearly.

**Pace of development.** Storage capacity should limit milestones such as building a colony ship. If its costs for resources that require storage must all be paid at once from the local pool, the required capacity can follow directly from those costs. Check each such cost against available capacity for that resource. Whether to add a specific minimum storage level remains open.

**Test case.** A colony ship should be affordable with the intended storage capacity. The required storage upgrade must itself be affordable from the stock available before it. At smaller storage levels, test whether bunker upgrades or combining storage buildings affects the milestone as intended.

## Colonization

**Confirmed rule.** The level of the colonization center determines how many colonies a player can found. The limit per level remains open.

Colonization flights occupy no colony slot en route. On arrival, check the colony limit and destination availability. A founding in progress already counts against the limit. From its start, it occupies the target planet exclusively. At most one founding can be in progress on a planet. Check and allocate together for simultaneous arrivals so that a free slot is occupied at most once. Founding takes time. 15 minutes is a preliminary balancing value. If the ship cannot start founding on arrival, it stays in orbit regardless of fuel and waits for a new command. This includes a blocked destination or a reached colony limit. Follow-up commands remain open.

**Crew proposal.** Building a colony ship costs a fixed number of people from the construction planet's population stock, for example 20. They form the crew and count toward the initial population at founding. The player can take additional settlers at departure. Only those additional people are deducted from the origin planet at that time. Crew size is a balancing example. Crew and settlers share the ship's passenger capacity. In the initial version of colonization, the starting habitat's housing equals that total capacity. The fixed crew remains aboard at departure. The player chooses only the number of additional settlers. Departure without the required crew is invalid. For example, 200 places and a crew of 20 allow 0 to 180 additional settlers. What happens to the crew on construction cancellation remains open.

**Loading at departure.** The player chooses settlers and construction materials for the colony ship. Settlers come from the origin planet's free population, and cargo comes from its resource pool. At effective departure, the chosen amounts move aboard and are no longer available on the origin planet. At successful founding, settlers join the initial population and materials become the colony's one-time starting cargo. While the ship waits in orbit, both stay aboard.

**Starting cargo limits.** The selected cargo must fit the ship's cargo capacity at departure. For each resource that requires storage, it must also fit the target colony's initial capacity for that resource. Valid starting cargo therefore fits in the new resource pool in full if founding succeeds.

**Quality criterion for ship types.** Match cargo capacity and initial storage capacities so usable starting cargo supports the intended start for the colony. Capacities per ship type remain balancing values.

**Initial version of colonization.** Each founding that begins completes successfully after the founding duration. Interruptions or failure during founding and the resulting release of the planet and colony slot are ideas for later.

**Proposal.** A small number of colony ship types could differ in range and starting cargo. Whether to tie their capacity to the colonization center level remains open.

**Idea for later review.** A purpose-specific fleet order could combine destination, flight, and action on arrival. A dedicated mission system remains an open design idea.

## Mobile Stations (Deferred Concepts)

Combat bases and robot mining installations are mobile game objects between ships and buildings. They fly to planets, deploy as temporary stations, and can be packed up and converted back into ships after use. This reversible lifecycle is a distinct gameplay operation, not an exception allowing demolition of stationary buildings.

- **Combat bases:** fleet logistics hubs; planetary blockade is a possible additional role, not an agreed mechanic.
- **Robot mining:** orbital extraction with very high short-term output but extremely poor utilization of planetary deposits. The intended trade-off is rapid gain at the expense of severe deposit depletion and lasting economic damage to planets over weeks. Exact yield, depletion rates and duration remain balancing questions.

Deployment, packing, operating conditions, destruction, cargo continuity, mining competition and interactions with the protected survival path remain to be designed in [#88](https://github.com/bwoester/cold-frontier/issues/88). No shared technical abstraction or implementation is decided.

## Trade and Transport

### Intergalactic Exchange (Idea)

**Status.** Later feature idea. Market access, the unlocking research, and the role of an exchange building still need design. The [IceWars research and trading records](icewars-references.md#historical-reference--resource-trading-and-its-unlocks) provide historical context.

**Access variants.** Research and construction could grant a permanent trading license. Alternatively, an operational exchange facility could be required to submit orders. For continuing access, decide whether one operational facility grants access across the account or only to the colony it serves.

**Candidate for a loss of access.** Refuse new orders while access is unavailable. Already accepted orders remain eligible for settlement and can be canceled under the usual rules. Compare this with requiring continuing access for outstanding orders as well.

**Timing example.** An exchange accepts a sale at 11:59. The supplying facility loses access for unpaid upkeep at 12:00. Under the candidate rule, the sale can still settle at 12:02, while a new order at 12:01 is refused. Decide what happens to an order effective at exactly 12:00 or at restoration, and whether an operational facility on a second colony keeps access available. Once those rules are decided, [#38](https://github.com/bwoester/cold-frontier/issues/38) can use them to specify how the colony, account, and market coordinate.

### Fleet Logistics

**Destination and expected recipient.** A shipment order records its destination and the expected recipient, such as a colony's owner when the order is placed. On arrival, the destination must still belong to the expected recipient and allow unloading. If ownership has changed, unloading does not start. The ship waits in orbit with its cargo for a new order. The same requirement is recorded for future destinations such as mobile orbital bases.

**Check at unloading completion.** Recheck the expected recipient and permission to unload immediately before transfer. If the check fails, all cargo remains aboard. The ship waits in orbit for a new order. The audit records the failed transfer and its reason.

**Sending cargo.** When a shipment order takes effect, load the selected cargo immediately from the origin planet's resource pool. In the initial shipment rules, the ship departs at the same game time.

**Pickup as a later idea.** A dedicated pickup order is intended for a later transport version. Consider landing, unloading or loading, and departing again for that version. Timing and rules for these phases remain open.

Production and consumption on a planet directly affect its resource pool. Transports travel between planets.

**Confirmed initial rule.** Unloading from orbit takes 15 minutes. On completion, cargo moves to the destination pool. The gross transferred quantities enter the common stock. Reconcile remaining stock against final eligible capacity after subsequent claims. Record the effective completion time, transport, destination and gross quantities per resource; storage overflow is a separate aggregate loss.

**Decided phase placement (2026-11-30, #36; not implemented).** Successful unloading settles as earned work after player actions and before resident supply, upkeep and new recipe starts. Cargo is unavailable to player actions at that instant; those actions can free storage before the transfer. Recheck recipient and permission. On successful unloading, credit the gross authorized cargo to the common stock and remove it from the fleet. Later eligible claims can use it; only the remaining stock is reconciled against final capacity under the [storage rules](#storage-and-bunkers). No loss is attributed to a particular delivery. A valid cancellation effective at or before unloading completion prevents the transfer and leaves the cargo aboard; later cancellation cannot undo completion. Same-phase credits are additive; loss attribution does not depend on credit order. The decided order is extraction, recipes, deliveries, then construction completion (#27, #75). Newly completed storage does not increase capacity until activation. See [delivery scenarios](scenarios/delivery-completion.feature).

**After successful unloading.** With a delivery-only order, the transport waits in destination orbit for instructions. If the player included a return flight or onward leg, it follows successful unloading. Fuel for every leg specified in the order is loaded at the first departure, including a planned return flight or a route with several stops.

**Fuel for waiting fleets.** A stranded ship should be able to fly again even at an uninhabited or foreign planet in the initial version of fleet logistics. Which supply and transfer operations in orbit are supported remains open.

**Orbital fleet management proposal.** Fleets in the same orbit are listed separately. Players can merge individual ships or an entire fleet into another fleet and split ships off into a new fleet. The initial discussion considers the player's own waiting fleets in the same orbit. Other eligible fleets and order states remain open.

**Confirmed cargo distribution rule.** Cargo is a shared stock per fleet. When fleets merge completely, add their stocks per resource. When splitting, the player chooses the distribution per resource across the resulting fleets. Total cargo is preserved and must fit the respective cargo capacities. The client could optionally leave a new fleet empty, fill it, or distribute cargo proportionally. How to fit mixed cargo remains open.

**Confirmed propulsion direction.** Propulsion resources come from shared fleet cargo and occupy the same space as the delivery cargo. Load the requirements for all ordered legs at the first departure. Before the first departure, verify onboard stock covers the entire ordered route. Deduct the full requirement for each leg from cargo when that leg's departure takes effect. Unused resources for a later leg remain aboard if it is canceled. If a longer route needs more propulsion resources, maximum delivery capacity falls. If the same resource is also delivery cargo, distinguish delivery and flight amounts in planning. For example, load 100 chemical elements to deliver 80 and consume 10 on each of the outbound and return legs. Unload 80 after the outbound leg and keep 10 aboard for the return.

**Selectable flight speed.** The player chooses fleet speed and thereby influences arrival time. Flying slower can save propulsion resources. Permitted speeds, consumption curves, and possible input by desired arrival time remain open.

**Propulsion by ship type.** The propulsion resource depends on ship class and technology level. Early solid boosters are intended to use chemical elements. Later ships can run entirely on energy. Hybrid drives remain an idea. Whether they require both resources or can switch between them remains open.

**Confirmed rule for mixed fleets.** All ships flying under their own power use the selected common speed. The lowest top speed among them caps the available options. Sum their propulsion requirements by resource at the chosen speed and draw them from the shared cargo stock. A solid-booster freighter and an electric escort therefore need chemical elements and energy. If the freighter is slower, it caps the common speed.

**Confirmed carrier rule.** The fleet automatically uses as much carrier capacity as possible for eligible ships. Carried ships consume no propulsion resources of their own and their top speeds do not limit fleet speed. Determine consumption and attainable speed based on self-powered ships and carrier assignments. Whether and how loading affects carrier stats remains open.

**Departure check per leg.** Before departure, every ship flying under its own power must meet the leg's prerequisites. A ship that cannot leave a galaxy under its own power can ride aboard a suitable carrier. If a ship unable to fly the leg has no carrier slot, the fleet in that configuration cannot depart. In the first carrier version, each carrier type has a fixed number of slots for eligible small ships. Each eligible ship takes one slot. Eligible types remain open. Size classes and multi-slot ships can be added later when needed.

**Automatic carrier assignments.** The game suggests a valid assignment for the planned flight if one exists. Prioritize ships that need a carrier to fly the leg. Among valid assignments, the suggestion uses as much capacity as possible. Departure remains blocked if there is no valid assignment.

**Optional optimization and manual changes.** Players should be able to adjust the suggested assignment, subject to the same departure check. Goals such as shorter flight time or lower consumption could be saved preferences or one-click actions when dispatching. Default objective, interaction, and iteration remain open.

**Test case.** A carrier has one free slot. A fighter can cross between galaxies only aboard the carrier, and a slow freighter can fly under its own power. The game suggests carrying the fighter. A manual assignment carrying the freighter is invalid for this flight.

General chains of fleet orders remain an idea for later. Actual cargo can differ from the plan on pickup. How follow-up orders handle that remains open, as do ownership in transit, trade rules, credit transfers, and attacks on convoys.

## Initial Scenarios (Expected Values Where Defined)

### S1 – Energy Shortage

**Given** two mines each need energy and the power plant supplies less than their combined demand.\
**When** a production interval elapses.\
**Then decide** how much energy each mine receives. Is supply proportional, prioritized, or is partial operation unavailable? What does the player see?

### S2 – Depleted Deposit (Open Variant for Other Resources)

Ice retains a positive minimum density. Finite exhaustion for other resources remains open in [#80](https://github.com/bwoester/cold-frontier/issues/80). S5 examines survival during absence.

**Given** a mine extracts iron from a finite deposit.\
**When** it empties before the end of the production interval.\
**Then decide** the exact depletion time, partial extraction, reopening, and effects on dependent facilities.

### S3 – Two Concurrent Spending Attempts

**Given** two construction orders need the same planetary resources.\
**When** both arrive almost simultaneously.\
**Then the candidate invariant is** that the same stock cannot be spent twice. Ordering, rejection, and player feedback remain open.

### S4 – Declining Yield Ties Up Construction Capacity

**Given** declining ice density reduces extraction on a developed planet. Research, military, and economic development also need construction.\
**When** the player builds additional ice mines to maintain the previous yield.\
**Then the design direction is** for expansion to take time and compete with other construction, and for alternative supplies to free up room for development.\
**Still to determine** construction capacity, compensation time, attainable responses, and clear advance warnings. This assumes no particular queue model.

### S5 – Minimum Yield During a Prolonged Absence

**Given** a planet has a working ice and water supply and its player is absent for a long time.\
**When** initial rich ice deposits decline to their minimum density and stocks run low.\
**Then** verify that otherwise supported ice extraction retains a positive potential yield and that actual water service can sustain a viable population without player intervention. Verify the survival path separately; a density floor does not by itself ensure service.\
**Still to determine** duration, initial conditions, minimum supply, energy and workforce dependencies, consumer priorities, and behavior during shortages. Compare two planet types with different configured minimum ice densities and identical supported mining capacity; the higher floor must preserve a long-term yield advantage. The precise balancing values remain open.

### S6 – Cost Deduction and Voluntary Cancellation

**Given** the player has the resources for an order.\
**When** the player queues it while the construction slot is occupied.\
**Then** deduct the construction cost immediately (confirmed rule).\
**When** the player cancels while the order is waiting or active.\
**Then** the order becomes “canceling”. Progress stops and it cannot start from the queue. Only when cancellation completes is the partial refund credited and the respective slot freed. If the previously expected completion falls within the cancellation phase, construction does not complete.
**Still to determine** duration and its modifiers, fixed refund share, rounding, and treatment of different cost types.

### S7 – Impaired Construction or Research Progress

**Given** construction or research is in progress.\
**When** a condition that affects the rate, such as power supply, is impaired.\
**Then the design direction is** for progress to slow. Slowdown alone has no agreed automatic failure rule.\
**Still to determine** exact triggers, minimum rate, combined shortages, and recovery. Power and free population are initial candidates. The preliminary preference is to avoid a full stop that blocks account development. A minimum speed is not guaranteed yet.

**Research upkeep example.** Two supplied facilities contribute 10 and 5 research points per hour to a player with no other research capacity. When upkeep for the first facility goes unpaid, capacity falls from 15 to 5 and ongoing research progresses more slowly. If both facilities go unpaid, capacity falls to zero and progress pauses. When the first facility becomes fully supplied again and can operate, research advances from its retained progress at 10 points per hour as long as the second facility remains unpaid. The rates are test values.

### S8 – Shipyard Destruction During Construction

Under the pooled shipbuilding proposal, destroying an orbital shipyard reduces
the colony's shipbuilding throughput. Funded ship construction retains its
progress and pauses if the colony loses all contributing capacity. Rules for
damaged facilities and voluntary order cancellation remain separate.

**Later idea from IceWars recollections.** Salvaging and reusing space debris could soften costly losses. Whether shipyards generate debris on destruction, how much, who can salvage it, and what materials are recovered remain open.

### S9 – Housing Loss Caps Population

**Given** 1,000 residents and housing for 1,200.\
**When** 400 housing places are lost.\
**Then** there are immediately 800 residents and 800 housing places.\
**Cross-check.** If only 100 unused places are lost, 1,000 residents and 1,100 places remain. These are confirmed example values and leave planet size balancing open.

### S10 – Stocks Cover a Water Deficit

**Given** water consumption exceeds production and stock still covers actual demand fully.\
**When** this lasts for an interval.\
**Then** stocks fall by the deficit and the population remains supplied. Ordinary allocation can continue while stock covers actual demand.\
**When** available stock can no longer meet demand.\
**Then** a water shortage and population decline begin at the effective time when eligible supply falls short of current demand. The decline rate remains open.

### S11 – Survival Despite Water and Labor Feedback

**Given** an inhabited planet with positive housing capacity, existing ice and water facilities, and low water supply. The test specifies production, consumption, and population rules, including labor requirements if the production chain needs workers.\
**When** water stocks run out, population declines, and the simulation advances a long time without player intervention.\
**Then the confirmed protection goal is** that the feedback loop leaves a viable population under criteria still to be defined. Normal supply or protected basic supply can sustain it indefinitely.\
**Still open** the floor, time to equilibrium, growth and decline formulas, and protection mechanism.

| Test variant | What to check |
| --- | --- |
| Very low population, empty water stock | Protection takes effect in time to prevent labor shortages from collapsing the entire chain. |
| Ice extraction at minimum yield | Verify the actual water supply even when some ice remains. |
| Energy supply also requires workers | Autonomous water facilities must not merely move the feedback loop to power generation. |
| No available energy and empty water stock | Test whether the proposed headquarters can keep a viable population supplied while the regular waterworks is stopped. |
| Attempt to disable the last independent recovery path | The colony retains that path. The headquarters proposal makes basic supply permanent. |
| Only water-cooled generation and the regular waterworks has stalled | Residents receive the protected drinking-water supply. The regular chain may stay idle until it has the means to restart. |
| An independent power source is available | The ordinary waterworks can resume once sufficient energy, ice, and effective operating capacity are available. |
| Repeated short steps and a long advance | Step size or skipped shortage thresholds do not bypass protection or affect the balance. Compare within defined numerical tolerances. |
| Small quantities and rounding near zero | Rounding or the order of production, consumption, and decline does not wipe out the population. |
| Supply improves again | With spare housing and sufficient water, growth can resume. The surviving population does not stay permanently stuck. |
| Long absence / repeated advancement | The surviving population remains supplied indefinitely. Merely delaying extinction is insufficient. |

**Traceability for development and support.** Given the initial state, active rules and effective interventions, the labor allocation, water balance and consequential transitions must be reproducible. The [resource allocation audit](#resource-allocation-audit) explains which allocation decisions affected the outcome. Event sourcing and storage of every intermediate state remain open.

### S12 – Ice Stock Runs Out During Water Production

**Waterworks example.** Under the [general recipe processing rules](#pooled-processing-per-colony-and-recipe), a waterworks with no ice in stock cannot start another unit and withdraws no energy for it. An already funded operation can finish while both its pooled capacity and its continuous energy input remain supported.

**Test example.** The [settlement contract](../architecture/resource-simulation-contract.md#inputs-for-a-unit-in-progress) gives the accepted minute-by-minute balances. The [prototype regression](scenarios/water-production.feature) checks its earlier whole-unit behavior.

The example rates are test values. Building parameters remain open. The time resolution should capture the transition when stock runs out. Time unit, rounding, and technical advancement remain open.

**Audit requirement.** If the water plant cannot start another unit after completion because ice is missing, the shortage must be traceable to its effective game time, affected colony and missing resource. The scenario's time applies even if the simulation processes the event later. The explanation should connect the blocked start to its effect on recipe energy use and to any observed changes in other consumers. Possible reallocation alone is not an observed change. Event structure, retention, and persistence remain architecture questions.

### S13 – Unloading with Limited Storage Capacity

A transport unloads 30 ice from orbit. After 15 minutes the destination has 90 ice and capacity for 100. On completion, all 30 ice enter the common pool and none remains aboard. With unchanged capacity and no other claims, final stock is 100 and aggregate ice loss is 20. Record the gross delivery of 30 separately from aggregate loss. Changes in stock, eligible claims or capacity at settlement can change the final balance.

### S14 – Immediate Loss When Capacity Drops

A colony has 90 ice, capacity for 100, and bunker protection for 20 ice. If ordinary storage with capacity for 20 is lost, 10 ice is lost immediately. Of the remaining 80 ice, 20 stays protected. If a bunker with capacity for 20 can be destroyed and is lost, 10 ice is likewise lost immediately and the protection disappears. A subsequent raid can therefore loot up to 80 ice. The second variant assumes bunker loss. Whether the game allows it remains open.

### S15 – Rebuilding with Resupply

After an explicitly ordered infrastructure attack by a fleet with eligible ships, combat resolution destroys the mine. The proposed habitat supplies the remaining population. Construction stock cannot pay for rebuilding the mine, so the colony needs a transport with the missing materials. After unloading, the usual construction prerequisites apply. In the resource-raid variant, the mine survives even if the fleet includes bombers. The mine also survives an attempted infrastructure attack by a fleet with no ships capable of attacking infrastructure. How the game handles such an order remains open.

### S16 – Two Colonization Flights with One Free Colony Slot

A player has one free colony slot and sends two colony ships to different candidates. Both can depart. If the first destination is blocked on arrival, that approach occupies no slot. If the second ship can found a colony, it occupies the slot when founding begins. If the first ship starts founding, the slot is occupied throughout the process. The second ship then cannot begin another founding. If the arrivals share a game time, the ship dispatched first has priority if it meets the founding prerequisites. If it occupies the last free slot, the second ship stays in orbit. It waits for a new player order regardless of fuel. Ordering for identical departure times and other actions in orbit remain open.

The [cross-cutting architecture question on command ordering](../architecture/command-ordering.md) also applies to this case.

**Proposal for S16.** With equal arrival times, earlier effective departure has priority. With identical departure times, a binding order of commands that can be traced in the audit decides. How to establish that order, combine commands from different tabs, and handle retries remains open.

**Test case.** Two tabs send separate founding orders for one player. Both departures have the same game time and both arrivals have the same game time. Only one colony slot is free. Requests can arrive in any order and be retried. Once the ordering rule is defined, verify which command has priority, that the slot is occupied at most once, and that retrying does not launch an additional flight.

### S17 – Two Players Approach the Same Planet

Player A begins founding on a free planet. Player B arrives during the founding period. The planet is already occupied. B cannot start founding and waits in orbit for a new order. In the initial colonization rules, A finishes founding successfully. The finished colony keeps the planet occupied.

### S18 – Bunker Protection for Steel with Unlimited Storage

A colony holds 5,000 steel and has bunker protection for 1,000. At most 4,000 steel can be looted. If protection is lost, all 5,000 steel remains in stock and can be looted. The quantities are test values.

## Open resource-model decisions

| Decision still needed | Example that distinguishes possible rules | Tracking |
| --- | --- | --- |
| Resource display UX | Context-sensitive decimals or progress indicators should explain spendable whole units and slow economic progress without confusing stock with unfinished work. | [#108](https://github.com/bwoester/cold-frontier/issues/108) |
| Upkeep selection and recovery details | Which supported operating set is preferred when a new facility competes with an incumbent? How do optional manual attempts interact with the automatic retry timer? | [#47](https://github.com/bwoester/cold-frontier/issues/47), [#96](https://github.com/bwoester/cold-frontier/issues/96) |
| Growth at marginal supply and viable recovery | With empty stock, spare housing and supply for 150 residents, does a growing colony reach 150 in finite time and hold, or slow as its water margin vanishes? What independent supply sustains the viable population? | [#30](https://github.com/bwoester/cold-frontier/issues/30), [#74](https://github.com/bwoester/cold-frontier/issues/74) |
| Coupled production and startup | After protecting drinking water, how should spare energy be shared when extra water could start a cooled power plant? Which supply paths should receive protection when several compete? | [#131](https://github.com/bwoester/cold-frontier/issues/131), [#47](https://github.com/bwoester/cold-frontier/issues/47) |
| Partial continuation and collapse | If cooling scales with work, which reduced rate can a running generator maintain after a supply loss? What support survives a change and when is independent restart required? | [#131](https://github.com/bwoester/cold-frontier/issues/131), [#47](https://github.com/bwoester/cold-frontier/issues/47) |

Generic settlement and verification of accepted examples are tracked in [#105](https://github.com/bwoester/cold-frontier/issues/105). Deposit depletion implementation and balancing, including planet-type/resource minimum-density values, are tracked in [#80](https://github.com/bwoester/cold-frontier/issues/80). Bunker protection levels, workforce thresholds and cross-mechanic command ordering also need their own gameplay examples. The [mathematical study](../resource-model-study.md) records evidence and fixture assumptions. Audit history and retrieval remain with [#78](https://github.com/bwoester/cold-frontier/issues/78).
