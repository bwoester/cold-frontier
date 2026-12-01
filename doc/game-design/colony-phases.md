# Colony gameplay phases

**Maturity:** The current economy implements the main phase order (#67, #70), the activation boundary, recipe output capacity checks and immediate stock loss on storage shutdown (#75). Signed extraction credits still bypass the storage cap. [#76](https://github.com/bwoester/cold-frontier/issues/76) tracks consistent cap enforcement across stock credits. Research effects (#72) and delivery (#27, #36) remain deferred.

A colony advances to the earliest due action or work threshold. All phases at
that time take zero game time. Later phases can use stock and capacity changes
committed by earlier phases. Earned output and accrued upkeep use the rates in
effect over the elapsed interval. An advance that ends between events reports
the progress at that time.

```mermaid
flowchart TD
    System["Opening system input · register due inputs"]
    Player["Player actions · check available stock and prerequisites, commit accepted actions"]
    Earned["Settle earned work · credit extraction, recipes, deliveries; then register completed buildings"]
    Supply["Supply · serve residents, then attempt the pooled upkeep bill"]
    Shutdown["Shortfall · record the bill and eligible stock, apply selected shutdowns"]
    Start["Activate supplied facilities · start queued construction and eligible prepaid recipes"]
    System --> Player --> Earned --> Supply
    Supply -->|"No bill or bill paid"| Start
    Supply -->|"Bill unpaid"| Shutdown --> Start
```

- Due unloading settles with earned work after player actions and before supply and new recipe starts. Player actions cannot use cargo that only becomes available during settlement. Unloading checks free storage at settlement, including changes committed by earlier player actions. The [delivery scenarios](scenarios/delivery-completion.feature) specify this decided but unimplemented behavior (#27).
- Earned work includes construction that reaches one whole building. A completed
  facility can be selected for shutdown immediately. It adds no demand to the
  bill already accrued and triggers no additional charge. Its operating effects
  become visible after supply evaluation if it stays supplied. A player action at
  that time uses the prerequisites available in the player phase. The
  research-specific case is tracked in [#72](https://github.com/bwoester/cold-frontier/issues/72).
- Newly completed water can satisfy demand immediately. Residents have first
  claim before upkeep or cooling. Upkeep can use any eligible output that remains. The current engine allocates explicitly supplied resident demand; autonomous continuous demand generation is tracked in #74 and shortage reactions in #30.
- New recipe starts can use any remaining whole units, including another recipe's
  output. When ready recipes compete for inputs, the recipe start strategy
  orders the attempts. The first strategy uses stable recipe ID order.
  Each start checks and prepays its inputs against the remaining stock.
  Funded work uses the colony's current rate over each interval. Completed
  recipes credit the portion of output that fits at settlement. For each
  resource requiring storage, capacity is the sum of operating building
  contributions and can be zero. Resources that need no storage have unlimited
  capacity.

**Transport cancellation (decided, not implemented; #27).** A valid cancellation effective at or before unloading completion prevents the transfer and leaves the cargo aboard. At equal effective times, player actions take precedence. A later cancellation cannot undo a settled transfer; this does not authorize retroactive late commands.

**Settlement ordering (decided; #27, #75).** Settle extraction output, recipe output, delivery completion, then construction completion. Use stable domain identifiers within groups where needed for deterministic audit attribution. With unchanged capacity and no intervening withdrawals, aggregate stock and overflow are independent of the order of credits. Construction completion is last for clarity, not to enforce the activation rule.

**Operational benefits (#75).** A physically completed facility stays pending until activation, after supply and shutdown evaluation. It is eligible for shutdown without adding to the upkeep bill already accrued. A survivor becomes operational at the same effective time. Extraction and upkeep rates, facility-backed recipe rates and storage capacity all use the operating count, regardless of the ordering of earned-work substeps. Future effects such as research unlocks and scanner range follow the same activation rule.

**Recipe settlement example (fixture values).** A colony holds 90 ice with 100 capacity when a recipe yields 15 ice and a store that can add 20 capacity completes. The recipe credits 10 and discards 5. Activation raises capacity to 120 and stock stays at 100. Later recipe credits can use the space. A store shut down while pending never adds capacity.

### Storage loss and balancing considerations

**Storage shutdown (#75).** The game-time economy discards excess stock as soon as shutdown lowers effective capacity. A later activation at the same effective time leaves that loss in place. The audit records the cause, old and new capacity, and discarded amounts by resource before any later activation at that timestamp.

Example (fixture values): two operational stores provide 100 capacity each; stock is 180. A third store providing 100 completes. An upkeep shortfall selects one previously operating store for shutdown, while the pending replacement survives (e.g. the replacement has no upkeep). Shutdown reduces capacity to 100 and immediately discards 80. Activation then restores capacity to 200; stock remains 100. The engine emits the construction completion, shortfall, shutdown, capacity decrease, loss, activation and capacity increase in that order.

Executable scenarios verify the emitted order. Settled-checkpoint restore tests verify that losses are not applied again. The runtime keeps at most ten revisions for the colony audit key and has no history read API. Historical audit retrieval after restart is tracked in [#78](https://github.com/bwoester/cold-frontier/issues/78).

**Trade-offs to revisit during balancing (not open implementation decisions).**

| Rule | Advantages | Player-facing cost / balancing consideration |
| --- | --- | --- |
| Player actions before earned settlement | Actions cannot use not-yet-settled benefits; cancellation wins equal-time ties; actions may free space for delivery | An action can fail even though sufficient resources arrive at the same effective time |
| Earned settlement before supply | Same-time production can meet resident demand and upkeep | Full storage may discard output before later consumption frees room |
| Supply and shutdown before activation | New facilities cannot confer effects before supply evaluation; newly completed facilities can be selected for shutdown; consistent operational state | Newly completed storage cannot save incoming overflow; simultaneous replacement cannot save stock lost to earlier shutdown |
| Immediate loss on capacity decrease | Uniform capacity invariant, deterministic consequences, no special grace period | Harsh for temporary shutdowns; loss may surprise players when final capacity is unchanged or increased |
| Alternative considered: defer capacity-loss evaluation until activation | More forgiving when replacement capacity becomes operational at the same time | Temporarily allows unsupported stock; adds a storage-specific exception; not selected |

Keep these consequences visible during later balancing, particularly when deciding which storage technologies require upkeep. Revisit rules explicitly if playtesting justifies a change; do not silently alter phase order. No grace period or advanced storage technology is decided.

See the [phase scenarios](scenarios/colony-phases.feature) for a combined
boundary and the [resource simulation contract](../architecture/resource-simulation-contract.md)
for coordination responsibilities.
