Game loop
=========

These historical design notes describe the fixed-tick prototype. The [current colony gameplay phases](game-design/colony-phases.md) govern the game-time simulation.

1. Input Processing

    Example:
    - Players submit fleet movement orders, which take effect at the start of the tick.
    - Players submit building construction orders, which take effect at the start of the tick.

2. Resource Updates

    - Calculate income and subtract maintenance costs.
    - Apply effects like energy shortages or bonuses.

    Example: Mines produce resources, power plants consume fuel, research progresses.

3. Building and Unit Production

    - Check for completed buildings, units, and tech.
    - Trigger construction completion events.

   Start any queued constructions that should begin this tick.

4. Movement and Position Updates

    - Move ships, convoys, or units.
    - Update positions based on velocity, current paths, or warp mechanics.
   
   Resolve arrival events.

5. Conflict Resolution

   - Handle combat (space battles, ground combat).
   - Compute outcomes based on engagement rules.
   - Apply damage, destruction, or retreat mechanics.

6. Player Visibility & Sensor Updates

   - Update fog of war and detected objects.
   - Notify players of newly detected threats, anomalies, or fleets.

7. Cleanup & Persistence

   - Remove dead objects (destroyed ships, depleted resources).
   - Update player logs, database state, and notifications.
   - Store only the changes since the last tick.

Considerations When Ordering Phases

- Resource updates first ensures all phases have correct values.
- Building completion before combat allows finished defenses to help.
- Movement before combat ensures battles happen at the correct location.
- Combat before persistence cleanup ensures destroyed units/buildings don’t interfere.


Other
-----

- Resource **Production** depends on
  - Resource *stock*
  - Workforce (population)
    - TODO is it another *resource*?
  - Available energy (another *resource*)
  - Game modifiers
  - Player modifiers
  - Planet modifiers
    - Sol modifiers
    - Gal modifiers
  - Available buildings

```mermaid
sequenceDiagram
    GameLoop->>Production: getProduction(tick)
    Production->>Stock: getStock(tick)
    Stock->>Production: StockMsg
    Production->>Modifiers: getModifiers(tick)
    Modifiers->>Production: ModifiersMsg
    Production->>Buildings: getBuildings(tick)
    Buildings->>Production: BuildingsMsg
    Production->>Production: Logic
    Production->>GameLoop: ProductionMsg

```

- Construction **Progress** depends on
  - Item specific construction time
  - Delayed by
    - Energy shortage
    - Workforce motivation
  - Modifiers

```mermaid
sequenceDiagram
    actor Alice
    Alice->>Buildings: getBuildings(tick)
    Buildings->>Construction: getProgress(tick)
    Construction->>Buildings: ProgressMsg
    Buildings->>Teardown: getProgress(tick)
    Teardown->>Buildings: ProgressMsg
    Buildings->>Alice: BuildingsMsg

```

```mermaid
graph TD
  subgraph Player
    A[Game Client]
  end

  subgraph Galaxy Zone
    PlanetSim[Planet Simulation Service]
    FleetSim[Fleet Simulation Service]
    CombatService[Combat Service]
    ResourceLedger[Accounting / Ledger Service]
  end

  subgraph Shared Services
    Auth[Auth / Player Data]
    Market[Market & Trade]
    Notification[Event Notification / SSE]
  end

  A -->|Login| Auth
  A -->|View Planet| PlanetSim
  A -->|Send Fleet| FleetSim
  A -->|Build / Upgrade| PlanetSim
  A -->|Check Resources| ResourceLedger
  A -->|Market Info| Market
  A -->|Get Notified| Notification

  PlanetSim -->|Tick: Production| ResourceLedger
  FleetSim -->|Fleet Arrived| PlanetSim
  FleetSim -->|Fleet Entered Combat Zone| CombatService
  CombatService -->|Combat Outcome| FleetSim
  PlanetSim -->|Mining Impact| Market
  Market -->|Price Update| PlanetSim

  PlanetSim --> Notification
  FleetSim --> Notification
  CombatService --> Notification
```