# ADR 0004 — Aggregated state and immutable boundary contracts

Status: Accepted

Context: colonies may contain thousands of interchangeable buildings; pooled processing and upkeep do not require per-unit identities. Recovery deadlines and other distinct states still matter. Boundary records support reproducibility and later serialization.

Alternatives: individual entities provide fine-grained identity at cost of state and processing; simple independent counters can lose relevant correlations; grouped counts preserve distinctions only where required. Fully immutable internal computation can add allocations; encapsulated mutable work state can reduce them.

Decision: aggregate interchangeable units by type and relevant state, introduce individual identity only for domain need. Deeply immutable boundary data, records preferred; mutable internal work allowed. Separate immutable shared definitions from state; initial Java catalog, no live changes or migration infrastructure. See [guidelines](../economy-core.md#4-data-and-definitions).

Consequences: preserve relevant timing and state correlations, monitor group growth, avoid premature per-unit models. No commitment to future damage/fleet mechanics or external format. No technical backward compatibility requirement during current development.

Revisit for concrete mechanics, measured allocation costs or operated-product requirements. [Owner agreement](https://github.com/bwoester/cold-frontier/issues/105#issuecomment-7457385219).
