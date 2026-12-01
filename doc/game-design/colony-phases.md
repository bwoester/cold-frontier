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
    Earned["Settle earned work · credit mining, funded recipe output and completed deliveries, register completed buildings"]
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

**Settlement ordering (#27).** With unchanged storage capacity and no intervening withdrawals, competing same-time credits have the same total accepted quantity and overflow regardless of order. Use a deterministic order for attribution in individual audit events. Proposed convention: extraction, recipe output, construction completion, then deliveries; stable domain identifiers within a group where needed. Exact ordering convention awaits confirmation; no new allocation strategy or earlier activation of storage benefits is implied.

See the [phase scenarios](scenarios/colony-phases.feature) for a combined
boundary and the [resource simulation contract](../architecture/resource-simulation-contract.md)
for coordination responsibilities.
