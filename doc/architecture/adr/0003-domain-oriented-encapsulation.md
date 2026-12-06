# ADR 0003 — Domain-oriented encapsulation

Status: Accepted

Context: technical layering matters, but Java package-private does not extend to subpackages. Owner wants cohesive, consistent components with compiler-enforced encapsulation.

Alternatives: technical layer packages scatter related concepts; feature plus technical subpackages can force public visibility; cohesive feature packages retain package-private access.

Decision: pragmatic hexagonal principles, cohesive domain packages without mandatory technical subpackages, explicit meaningful public contracts and narrow visibility. Architecture tests enforce essential boundaries. See [component conventions](../economy-core.md#2-component-conventions).

Consequences: technical responsibilities require documentation and dependency discipline, not merely directory names. Repositories at application boundaries and service interfaces for acceptance contracts are welcome when needed. Concrete structure and tooling remain proposed until reviewed.

Revisit subdivision if a component grows and benefits justify it. [Owner clarification](https://github.com/bwoester/cold-frontier/issues/105#issuecomment-7454998712).
