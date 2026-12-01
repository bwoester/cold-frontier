# Colony gameplay phases

**Maturity:** Main phase order decided and implemented for the current economy in #67, with acceptance and audit coverage extended in #70. Research-specific effects and delivery lifecycle remain unimplemented; delivery placement is decided in #36 but not implemented (#27).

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
  Funded work uses the colony's current rate over each interval and credits
  output against the storage limit in effect at completion.

**Transport cancellation (decided, not implemented; #27).** A valid cancellation effective at or before unloading completion prevents the transfer and leaves the cargo aboard. At equal effective times, player actions take precedence. A later cancellation cannot undo a settled transfer; this does not authorize retroactive late commands.

**Settlement ordering (decided; #27, #75).** Settle extraction output, recipe output, delivery completion, then construction completion. Use stable domain identifiers within groups where needed for deterministic audit attribution. With unchanged capacity and no intervening withdrawals, aggregate stock and overflow are independent of the order of credits. Construction completion is last for clarity, not to enforce the activation rule.

**Operational benefits (decided gameplay rule, partial implementation; #75).** A completed building exists but remains pending activation until the activation phase after supply and shutdown evaluation. All operational benefits (including extraction, processing, storage capacity, scanner range, research and operating unlocks) require operational status, not merely a completed building count. A pending building can be selected for shutdown without contributing to the already accrued bill. If selected, it never grants operating benefits at that boundary; otherwise it becomes operational at the same effective time. This rule must hold independently of the ordering of earned-work substeps. Existing extraction, recipe and upkeep rates already use operating counts; full enforcement and storage boundary tests are tracked in #75.

**Example (test values).** Stock 90, operational storage capacity 100, earned output 15 and a storage building completing at the same time that would add 20 capacity. Credit only 10, lose 5; if activated, capacity becomes 120 but stock remains 100. Later credits can use the new space. If the building is selected for shutdown, its additional capacity never becomes available.

### Storage loss and balancing considerations

**Decided rule (#75).** Discard stock exceeding reduced effective capacity immediately when that decrease takes effect. Do not defer the loss until activation or the end of the effective timestamp. A later activation cannot recover lost stock. Preserve the causal order of capacity changes and losses even when timestamps are equal.

Example (fixture values): two operational stores provide 100 capacity each; stock is 180. A third store providing 100 completes. An upkeep shortfall selects one previously operating store for shutdown, while the pending replacement survives (e.g. the replacement has no upkeep). Shutdown reduces capacity to 100 and immediately discards 80. Activation then restores capacity to 200; stock remains 100. The ordered audit must explain the construction completion, shortfall, shutdown, capacity decrease, loss and later activation/capacity increase.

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
