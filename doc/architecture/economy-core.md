# Economy core — accepted architecture guidelines

**Status: accepted for the new core.** See the [module README](../../economy-core/README.md) for implemented scope. Scope: [#105](https://github.com/bwoester/cold-frontier/issues/105). The [prototype observations](current-state.md) remain separate. The [resource simulation contract](resource-simulation-contract.md), [gameplay rules](../game-design/economy.md) and [scenarios](../game-design/scenarios/README.md) define behavior; the [#95 study](../resource-model-study.md) supplies evidence, not implementation mandates.

## 1. Isolation and build

Develop only the new economy core initially, with later expansion to a new backend in mind. Same repository, independent build module and namespace (candidate economy-core / de.bwoester.coldfrontier.economycore), no dependency on legacy production classes. Tests run independently and in the overall build/CI. Keep legacy runnable. No empty future modules. Use Java current LTS and current stable compatible Gradle; verify exact versions and compatibility in planning. Other languages may be used for independent experiments; production extraction into another language requires concrete benefit, not speculative bridges.

## 2. Component conventions

Pragmatic hexagonal architecture: domain independent of persistence, transport and DI; dependencies point toward domain contracts. Stable service interfaces support implementation-independent acceptance tests; repositories are meaningful application-boundary ports when integration needs them, not stored-value access during calculations. Strategies are domain extension points, not necessarily infrastructure ports.

Organize packages by cohesive domain responsibilities, using established terminology from accounting, production, logistics and simulation where appropriate. **Do not split feature packages into technical layer subpackages by default**: preserve Java package-private encapsulation. Technical responsibilities are visible through contracts, dependency rules and documentation rather than directory layers. Expose only necessary public types. No mandatory interface per class, redundant DTOs, generic data layer or speculative abstractions.

Reference structure (conceptual, not a prescribed class list): each component documents its responsibility and invariants in package-info.java; public contracts and domain values form its boundary; implementation details remain package-private where possible. Identify collaborators and allowed dependencies, strategy extensions only when needed, and tests for the contract. Keep application coordination separate in responsibility; add layers/packages only with demonstrated need. Use a concise common vocabulary; distinguish available stock, funded work, paid upkeep coverage, gross movements, ledger and audit. Do not import double-entry accounting without a requirement.

Lean architecture tests in regular build/CI enforce isolation, domain independence, meaningful component acyclicity and explicit public boundaries. ArchUnit is the preferred candidate, subject to compatibility verification. Exact package layout, API and rules remain planning outputs.

## 3. Consistency and execution

The colony is the primary economic consistency boundary for current requirements; revisit as game mechanics evolve. This does not imply a giant object, single persisted document, specific aggregate root or execution model. Independent colonies offer parallelization potential. Other aggregate boundaries remain open.

Use a stateless simulation service contract: all relevant state, time, definitions, strategy inputs and effective external influences are explicitly available; return continuation state and meaningful domain results. No implicit wall clock, repository calls or event publication inside computation. The application coordinates persistence, inter-aggregate interaction and potentially batched writes subject to consistency/durability. Exact signatures, action representation and storage remain open. Optional caching or sessions are later measured optimizations, internal or external; cache misses, eviction, restart and worker changes must not alter domain semantics or lose required continuation state.

## 4. Data and definitions

Typed, human-readable IDs where meaningful: planet coordinate tuple and stable technical type names are candidates; distinguish planet and colony identities if rules require it. Aggregate interchangeable completed buildings and ships by type and integer count, grouping only by relevant state or timing. Preserve correlations between prerequisites, recovery deadlines and other relevant attributes. No default individual IDs or per-unit objects; introduce individual identity only for actual domain needs. Addressable orders, fleets and shipments are different concepts. Example: 20 mines retrying at 08:00 and 10 at 14:00 need two groups, not 30 identities. Deferred ship mechanics are not finalized here.

Boundary data deeply immutable, Java records preferred where suitable for value objects, commands, results, events and snapshots. Protect nested collections. Encapsulated mutable working representations are allowed; consider allocation, copying, boxing, GC and memory locality. Measure before complex optimization.

Separate definitions from state; supply immutable reusable catalogs, initially Java-coded. Computation independent of source and actual balancing values; test scenarios can supply small custom catalogs. Each resource explicitly declares settlement, never inferred from its name. No speculative loader, repository or plugin system. Reuse shared definitions, not per-colony copies. Long-term goal: one source for game data, generated help and documentation. External formats only for concrete benefits. No live catalog changes, temporal versioning, migration or reload in initial scope; future balancing/bug fixes during a round are open product requirements with effective-time consequences.

### Managed building state

**Implemented in economy-core.** [ADR 0004](adr/0004-aggregated-state.md) applies from inventory through settlement and restore. The caller supplies immutable `Upkeep.BuildingType` definitions. The type name identifies one set of terms. Each checkpoint stores references to exactly the definitions in use and positive counts keyed by type, operating status and optional exact retry time. The three valid states are running, disabled without a retry and waiting until a specified deadline. Contributions are fixed by type. New differences that affect eligibility or contributions must survive grouping. No accepted rule requires an individual building history.

`BuildingInventory` is local to one advance. It restores an ordered index of deadlines and separate counts for running and unscheduled buildings. Destruction decrements the caller's specified group before assessing operation. Selection keeps incumbents, completions and due retries distinct until validation. Successes merge into operating counts. Failed attempts and shutdowns with the same type and next deadline share a waiting count. Paid coverage stays with the colony and resource.

For G groups, D deadlines and T types, retained inventory space is O(G + T) plus shared definitions. Restoring the time index takes O(G log(D + 2)) work. The next deadline costs O(log(D + 2)) to find. Only the due bucket, running types and current completion enter a decision. For C candidate groups, sorting and lookup cost O(C log(C + 1)) per ordinary full assessment, plus contribution, funding, allocation and admission work. A cascade at completion can require repeated assessments of incumbent contributions. Each pass removes at least one affected group or finishes. Each distinct deadline can still require a full settlement. Strategy trials and ordered restart batches add their own work. When several recipe pools compete, economic feasibility can depend on intermediate claims within a batch. [Admission and numeric limits](../../economy-core/README.md#automatic-recovery-and-operating-selection) · [Measured behavior and limits](../../economy-core/benchmarks/README.md)

### Building definitions

**Target contract · implementation pending.** Each [production or upkeep entry](../game-design/economy.md#production-and-upkeep-definitions) declares its kind and units explicitly. The following examples describe domain data. Java types and file formats remain open.

| Kind                   | Example definition                                                       | Settlement basis                                                                             |
| ---------------------- | ------------------------------------------------------------------------ | -------------------------------------------------------------------------------------------- |
| Fixed-ratio conversion | 10 operations/h, inputs 1 ice and 2 energy, output 1 water per operation | Fund discrete inputs once. Settle continuous quantities with progress.                       |
| Extraction             | Iron deposit, 100 work units/h, cost 1 energy per work unit              | Charge actual work. Apply [deposit density](adr/0005-quadratic-deposit-density.md) to yield. |
| Extraction             | Ice deposit, 100 work units/h, explicitly no work cost                   | Apply the same yield rule without an energy claim.                                           |
| Fixed upkeep           | Scanner service, 2 energy per operating hour                             | Require service coverage under the upkeep rules.                                             |

The examples illustrate the contract. The simulation dispatches on the declared kind. A building name, energy input or resource settlement type cannot select a calculation. Reject an unclassified cost or an extraction entry specifying a fixed output ratio. Preserve different work costs when pooling capacity. For example, 10 supported work units at cost 1 and 20 at cost 2 consume 50 energy, while the shared deposit sees 30 units of work.

The allowed combinations of producer and service entries remain a separate game-design decision. [ADR 0006](adr/0006-mining-energy.md) · [#142](https://github.com/bwoester/cold-frontier/issues/142)

### Enforcing the extraction boundary

**Proposed for [#142](https://github.com/bwoester/cold-frontier/issues/142).** The [model family specification](https://github.com/bwoester/cold-frontier/issues/165) tracks the guarantees required across the entire colony. The current core separates [recipes](../../economy-core/src/main/java/de/bwoester/coldfrontier/economycore/production/Recipe.java) and [extraction](../../economy-core/src/main/java/de/bwoester/coldfrontier/economycore/production/Extraction.java). Extend this separation to powered mining. The following checks belong to the core even if the balancing editor performs the same checks earlier.

1. **Separate access to deposits from access to stock.** A conversion can only spend colony goods in fixed proportions. Only an extraction entry can reference a deposit and contribute work to its depletion. It declares rated capacity and either no work cost or a constant cost per work unit. Exclude output-priced costs, variable coefficients and generic callbacks on deposit state. A recycling recipe may produce iron from scrap without touching the iron deposit. An output ID alone cannot identify mining.
2. **Check the supported combinations.** For a first version restrict mining power to stored energy and independent constant supply between events. Keep variable deposit flows out of continuous claims that could affect allocation, including through services or other recipes. Reject unsupported combinations before advancing, with the affected definitions and dependency. An acyclic chain can still carry a variable rate. A cycle check alone is insufficient.
3. **Protect every entry point.** Validate definitions together before use. Opening, restoration, activation and capacity changes must use those definitions and respect the same restrictions. Reject incompatible inputs before committing state. Never silently reinterpret a conversion as extraction or run an unsupported case with a constant rate.
4. **Separate allocation from yield.** Allocate work using eligible capacities, fixed cost coefficients and available budgets. Pass the resulting work to the deposit calculation. A discrete credit that funds a consumer is an event where allocation may change. Do not silently extend the previous allocation beyond it.

**Counterexample.** A mine consuming one energy per work unit follows B. If its variable continuous output directly fuels the generator supplying that same energy, depletion can still change the mine's work rate. The proposed first version rejects this configuration. A mine supplying discrete iron to a mill through stock remains possible under the existing funding and phase rules.

### Serialization

Serialization is an adapter responsibility, not a domain dependency. Protobuf is a possible mapping, not a chosen format. No premature wire schemas, mappers, migrations or compatibility wrappers. During development, evolving new-core APIs and prototype formats need no backward compatibility; preserve accepted gameplay and legacy build behavior as agreed. Reassess before operating a persistent product.

## 5. Time and arithmetic

The [whole-nanosecond decision](https://github.com/bwoester/cold-frontier/issues/286) sets the target economic time grid for continuous work. The current core can still order rational sub-nanosecond events. See [numbers and time](economy-boundaries.md#numbers-and-time) for the observable difference. Prefer `Instant` and `Duration` in domain-facing contracts and relevant state. Alternatives require strong justification. No fixed technical tick is implied. Select numeric types per computation, documenting alternatives, rationale, precision, supported range, overflow, threshold and conversion behavior, error bounds/limitations and worked examples. Prefer simple analytical solutions, controlled numerical methods where necessary, and justified batching. Evaluate libraries for concrete benefits; no universal solver mandate.

Reproducibility, semantic partition independence, resource conservation, correct discrete authorization and settlement, event ordering, faithful restore and justified numerical accuracy are required. Approximate continuous values need not be bit-identical across partitions; specify defensible tolerances and discrete guarantees. Never use tolerance to grant unfunded actions. See the [domain contract](resource-simulation-contract.md).

## 6. Verification

Business acceptance scenarios have highest priority; preserve accepted rules through implementation-independent adapters. Keep legacy-only, pending and unresolved scenarios distinct. Use unit/component tests, targeted property tests (reproducible seeds and minimized failures), independent mathematical oracles and lean architecture tests. Test conservation, capacity, partitioning, repeat/restore, equivalent grouping and identity-independent settlement. Expected values must not simply reuse the implementation algorithm. Select trustworthy compatible test dependencies; see [dependency trust](../automated-verification.md#dependency-trust-jqwik).

Regular build/CI includes bounded correctness and architecture tests; larger generated runs, benchmarks, profiling, load and stress tests separately executable and run as needed. Use #43/#81 and #95 workloads, vary groups, pools, dependencies, economic events and partitions. Coverage diagnostic, no blanket threshold; no timing-based routine CI gate. Concrete tools and commands are planning outputs.

## 7. Documentation and evolution

Use [Economy mathematics](economy-mathematics.md) to check a proposed production path against the assumptions, cost bounds and counterexamples for each calculation.

Follow [AGENTS.md](../../AGENTS.md). Gameplay and scenarios own rules; architecture describes target vs observed state; ADRs record significant decisions; mathematical documentation explains derivations and examples; package-info/Javadoc document boundaries and contracts, comments explain non-obvious implementation choices. Link instead of duplicating. The [project site](../../frontend/site/README.md) publishes documentation and Storybook together. Interactive explanations of mechanics and algorithms remain a [proposed pilot](https://github.com/bwoester/cold-frontier/issues/148). Keep the core build independent of the site tooling.

Reuse requirements, scenarios and mathematical evidence; selectively reuse suitable code or concepts after checking target semantics. No wholesale legacy dependency. Planning first, owner review, then small working vertical increments with independent verification and owner merge approval. Avoid architecture-only scaffolding with no observable domain behavior. Agents (including Codex and potentially JetBrains Junie) may undertake scoped tasks; tool choice depends on task and reviewability, not a mandated provider. The owner approves consequential decisions. This document consolidates the ten alignment topics; the detailed discussion and assignment are in #105.

## Open design work

Concrete module name, Java/Gradle versions, component boundaries and public signatures, numeric/time internals, catalog structures, tool choices, future persistence/transport and deployment remain to be proposed or assessed when relevant. No new gameplay rules by assumption. The current slice is not a general allocation solver, live-balancing platform or new full backend.
