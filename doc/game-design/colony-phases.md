# Colony gameplay phases

Advance the colony under the conditions in force over elapsed game time. At each effective boundary, phases take zero game time. An action can see a fraction of continuously produced water already in stock. It cannot spend a discrete good whose completion settles later in the phases at that same instant. Repeating an observation at the boundary creates no additional work, consumption or supply. [Accepted resource rules](economy.md#pooled-processing-per-colony-and-recipe)

```mermaid
flowchart TD
    Elapsed["Advance supported work, continuous supply and consumption up to the boundary"]
    System["Register due system inputs"]
    Player["Evaluate player actions against eligible stock and prerequisites"]
    Earned["Settle earned discrete output and unloading, then register completed buildings"]
    Supply["Evaluate supply and upkeep with resident priority"]
    Start["Apply shutdowns, activate survivors and fund eligible recipes"]
    Storage["Reconcile remaining surplus against final eligible capacity"]
    Elapsed --> System --> Player --> Earned --> Supply --> Start --> Storage
```

- During elapsed time, residents consume available water continuously up to current demand. At a boundary, any newly available supply is eligible for subsequent claims. The boundary creates no extra drink or continuous recipe credit.
- Discrete extraction and recipe output settle before unloading, then construction records physical completion. A player action can free space for incoming cargo. A valid cancellation at or before unloading completion leaves the cargo aboard. Delivery and research remain deferred. [Delivery cases](scenarios/delivery-completion.feature) · [#27](https://github.com/bwoester/cold-frontier/issues/27) · [#72](https://github.com/bwoester/cold-frontier/issues/72)
- Completed facilities can be selected for shutdown. They add no demand to the preceding interval. Only an activated survivor grants storage, extraction, recipe capacity or other operating benefits. A player action at its completion cannot use a prerequisite granted on activation.
- Eligible recipe pools can fund one operation from remaining earned goods by committing all discrete ingredients atomically. Funding can occur without continuous supply and produces zero work. Determine the work rate for the following interval from usable supply and eligible capacity after settlement, with no delay imposed by the simulation. A supported running loop can continue. A collapsed loop needs independently usable supply to resume work even if its discrete bills are funded. [Recipe funding](economy.md#pooled-processing-per-colony-and-recipe)
- Continuous upkeep is paid over supported elapsed operation; discrete paid coverage is consumed over that interval. At the boundary, assess the proposed operating set (including eligible completion and recovery candidates) after resident priority. A failed assessment commits no new discrete funding. Obtain a complete feasible selection in one strategy invocation, validate the resulting supply and demand, and fund required discrete renewals atomically before survivors provide operating benefits or work resumes. No elapsed work or trial effects occur during selection. [Upkeep rules](economy.md#pooled-upkeep-settlement) · [Executable upkeep scenarios](scenarios/mixed-upkeep.feature)

### Storage loss and balancing considerations

**Accepted rule (#107).** Positive capacity permits concurrent production and consumption through shared stock during elapsed time; zero capacity forbids continuous pass-through. A full store need not stop production. At an effective boundary, earned quantities and authorized deliveries enter common stock in their prescribed phases. Subsequent eligible instantaneous claims may use them regardless of temporary, opening or final capacity, including zero. Only remaining spendable stock is reconciled against final operational capacity after eligible recipe funding. No speculative future output, elapsed work at the boundary, or recovery of previously lost surplus. Count gross production, individual deliveries, actual withdrawals and aggregate overflow separately; no source-specific loss allocation. The headquarters is not a prerequisite of the general model. See [storage boundary scenarios](scenarios/storage-settlement.feature). [Storage decision](https://github.com/bwoester/cold-frontier/issues/95#issuecomment-7356996140)

**Replacement example.** Two operating stores hold 180 ice in 200 spaces. One 100-space store shuts down. If an eligible 100-space replacement activates at the same instant, final capacity is 200 and all 180 ice remain. If it activates one second later, the first boundary discards 80 and the colony retains 100. A completed replacement that fails supply adds no capacity. [Executable replacement cases](scenarios/colony-phases.feature) · [Storage follow-up](https://github.com/bwoester/cold-frontier/issues/107)

**Current prototype (#75, #76).** The engine clips credits on arrival and clips stock immediately on shutdown. In the simultaneous replacement example it discards 80 before activating the replacement. Its executable phase and checkpoint tests preserve that earlier behavior. It also prepays all recipe ingredients, settles whole outputs and serves explicitly supplied resident demand. The scenario index identifies which expectations still apply. Historical audit retrieval is tracked separately. [Scenario index](scenarios/README.md) · [Simulation contract](../architecture/resource-simulation-contract.md) · [#78](https://github.com/bwoester/cold-frontier/issues/78)
