# ADR 0002 — Colony consistency boundary and stateless computation

Status: Accepted (current scope, revisable)

Context: production, stock, staffing, upkeep and storage interact at the same effective time. Reproducibility and horizontal scalability are goals.

Alternatives: finer independent aggregates introduce coordination for shared invariants; stateful simulation service simplifies reuse but requires lifecycle and restore coordination; stateless contract makes state explicit. Sessions/cache could optimize repeated work later.

Decision: colony is primary economic consistency boundary for currently known rules. Stateless computation consumes explicit inputs and returns continuation state and domain results. Application coordinates persistence and external interactions. See [guidelines](../economy-core.md#3-consistency-and-execution).

Consequences: no repository or publication within computation; potential repeated preparation costs; caches only if measured and semantically transparent. No particular aggregate root, persistence granularity, transaction mechanism or future aggregate model selected.

Revisit when new mechanics reveal cross-boundary invariants or measurements justify caching. [Boundary discussion](https://github.com/bwoester/cold-frontier/issues/105#issuecomment-7455290935) · [Service discussion](https://github.com/bwoester/cold-frontier/issues/105#issuecomment-7456724704).
