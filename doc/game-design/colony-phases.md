# Colony gameplay phases

Advance the colony under the conditions in force over elapsed game time. At each effective boundary, phases take zero game time. An action can see a fraction of continuously produced water already in stock. It cannot spend a discrete good whose completion settles later in the phases at that same instant. Repeating an observation at the boundary creates no additional work, consumption or supply. [Accepted resource rules](economy.md#pooled-processing-per-colony-and-recipe)

```mermaid
flowchart TD
    Elapsed["Advance supported work, continuous supply and consumption up to the boundary"]
    System["Register due system inputs"]
    Player["Evaluate player actions against eligible stock and prerequisites"]
    Earned["Settle earned discrete output and unloading, then register completed buildings"]
    Supply["Check upkeep and actual recipe rates with resident priority"]
    Start["Commit the operating set, upkeep renewals and recipe funding together"]
    Storage["Reconcile remaining surplus against final eligible capacity"]
    Elapsed --> System --> Player --> Earned --> Supply --> Start --> Storage
```

- During elapsed time, residents consume available water continuously up to current demand. At a boundary, any newly available supply is eligible for subsequent claims. The boundary creates no extra drink or continuous recipe credit.
- Discrete extraction and recipe output settle before unloading, then construction records physical completion. A player action can free space for incoming cargo. A valid cancellation at or before unloading completion leaves the cargo aboard. Delivery and research remain deferred. [Delivery cases](scenarios/delivery-completion.feature) · [#27](https://github.com/bwoester/cold-frontier/issues/27) · [#72](https://github.com/bwoester/cold-frontier/issues/72)
- Completed facilities can be selected for shutdown. They add no demand to the preceding interval. Only an activated survivor grants storage, extraction, recipe capacity or other operating benefits. A player action at its completion cannot use a prerequisite granted on activation.
- During elapsed operation, continuous upkeep is paid and existing discrete coverage is used. At the boundary, any new discrete upkeep commitments come before recipe bills. An eligible pool can commit its complete discrete bill even when it must wait for a continuous input. [Recipe funding](economy.md#pooled-processing-per-colony-and-recipe)
- An established loop can continue while supported. A collapsed loop needs independently usable supply to resume. When checking simultaneous automatic retries, exclude the output of all facilities recovering in that round. Their supported output can contribute to actual work after admission. [Recovery rules](economy.md#colony-survival-and-critical-supply)

### Assessing supply at one instant

For each proposed operating set, including eligible completions and retries, answer three questions at the **same effective time**.

1. What supply, storage, paid coverage and fixed claims would remain? Project renewals and eligible recipe funding in order. Use the resulting usable stock and capacity for the next interval.
2. How fast could the funded recipes work? Apply [drinking-water protection](economy.md#colony-survival-and-critical-supply) and give fixed upkeep priority over ordinary draws of the same input. [Share the remaining supply](economy.md#sharing-resources-between-upkeep-and-recipes) across eligible recipe pools.
3. Do the resulting usable stocks and flows support the full upkeep of every selected building? Include continuous production at the rates just established. A pump can cover cooling as it produces water. Its nominal capacity alone cannot establish supply.

If the initial set fails, the selection strategy returns a complete proposal in one invocation. Recheck it with the same rules, including any lost production or storage. Trials consume no time or resources and trigger no building effects. Commit only the validated result. Continuous rates apply from this instant onward. [Upkeep rules](economy.md#pooled-upkeep-settlement) · [Upkeep scenarios](scenarios/mixed-upkeep.feature)

### Storage loss and balancing considerations

**Accepted rule (#107).** Positive capacity permits concurrent production and consumption through shared stock during elapsed time; zero capacity forbids continuous pass-through. A full store need not stop production. At an effective boundary, earned quantities and authorized deliveries enter common stock in their prescribed phases. Subsequent eligible instantaneous claims may use them regardless of temporary, opening or final capacity, including zero. Only remaining spendable stock is reconciled against final operational capacity after eligible recipe funding. No speculative future output, elapsed work at the boundary, or recovery of previously lost surplus. Count gross production, individual deliveries, actual withdrawals and aggregate overflow separately; no source-specific loss allocation. The headquarters is not a prerequisite of the general model. See [storage boundary scenarios](scenarios/storage-settlement.feature). [Storage decision](https://github.com/bwoester/cold-frontier/issues/95#issuecomment-7356996140)

**Replacement example.** Two operating stores hold 180 ice in 200 spaces. One 100-space store shuts down. If an eligible 100-space replacement activates at the same instant, final capacity is 200 and all 180 ice remain. If it activates one second later, the first boundary discards 80 and the colony retains 100. A completed replacement that fails supply adds no capacity. [Executable replacement cases](scenarios/colony-phases.feature) · [Storage follow-up](https://github.com/bwoester/cold-frontier/issues/107)

**Current prototype (#75, #76).** The engine clips credits on arrival and clips stock immediately on shutdown. In the simultaneous replacement example it discards 80 before activating the replacement. Its executable phase and checkpoint tests preserve that earlier behavior. It also prepays all recipe ingredients, settles whole outputs and serves explicitly supplied resident demand. The scenario index identifies which expectations still apply. Historical audit retrieval is tracked separately. [Scenario index](scenarios/README.md) · [Simulation contract](../architecture/resource-simulation-contract.md) · [#78](https://github.com/bwoester/cold-frontier/issues/78)
