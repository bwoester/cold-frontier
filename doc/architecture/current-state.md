---
status: observed-prototype
type: architecture-notes
---
# Current Technical State of the Prototype

This page summarizes **observed prototype code**. The accepted new-core direction is documented separately in [Economy core](economy-core.md); this page is not its design.

- `lib/` is a Java 21 library with `GameTimeCoordinator`, `Planet`, and services for production, buildings, construction progress, accounting, and inputs.
- `GameTimeCoordinator` advances colonies on a shared exact clock and settles economic changes in ordered phases.
- `Planet` owns input and queue handling and connects the colony economy to the ledger, inventory, and construction progress.
- `Value<T>`: State-oriented access with in-memory and NATS KV implementations. A value with history does not automatically constitute a domain event.
- `AccountingService`: Checks and updates player and planet accounts. Multiple writes in the observed flow are not protected by a shared transaction.
- `backend/`: Quarkus prototype with REST and OIDC dependencies.
- `frontend/` contains the Vue SPA prototype with public and protected pages and game navigation. [Storybook](../../frontend/README.md#storybook) renders selected components in isolation with mock data and in-memory navigation. The [project site](../../frontend/site/README.md#publication-boundary) publishes the catalogue alongside the rendered Markdown on GitHub Pages. It does not deploy the game client or backend.

## Prototype Game Time

`ColdFrontier.create()` initializes the game-time coordinator.

`advanceTo(Duration)` advances to an exact elapsed game time. Construction completes at its exact duration, and new facilities start contributing after the activation phase. Production and upkeep accrue using hourly rates and keep exact fractional carry in the colony checkpoint.

## Known Gaps and Discussion Points

- The rules for bottlenecks and resource depletion are incomplete.
- Verify concurrent commands and the remaining game-design scenarios for construction and production end to end.
- Event sourcing, technical scheduling, database, messaging, RPC, backend framework, and CSS approach remain open. The new core has an accepted continuous domain-time contract.
- A framework-independent domain engine is an **accepted new-core constraint**. The current `lib` also has NATS-specific dependencies.

## References

[Planetary Economy](../game-design/economy.md) · [Earlier Technical Notes](../notes.md)

Sources: `lib/src/main/java/de/bwoester/coldfrontier/`, `backend/build.gradle.kts`, `frontend/package.json` (repository state when this page was written).
