# ADR 0001 — Isolated economy core

Status: Accepted

Context: the prototype couples business logic to fine-grained stored values and NATS-specific abstractions; accepted settlement differs from legacy behavior. Owner values familiar tooling and independent maintainability.

Alternatives: refactor in place (reuse but risks mixing incompatible semantics); isolated module (clear boundary, unfamiliar new code); new complete backend structure (premature scope).

Decision: isolated new Java/Gradle module in the same repository, separate namespace and no legacy dependency. Current LTS Java and current stable compatible Gradle; precise versions pending planning. Legacy remains runnable; new tests in overall build/CI. See [guidelines](../economy-core.md#1-isolation-and-build).

Consequences: selective reuse needs justification; integration comes later. Small vertical increments and review mitigate unfamiliar code. No speculative language bridges or compatibility layer.

Revisit if actual integration or measured performance warrants changes. [Owner decision and discussion](https://github.com/bwoester/cold-frontier/issues/105#issuecomment-7453215932).
