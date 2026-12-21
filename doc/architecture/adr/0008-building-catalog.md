# ADR 0008 — Generate separate building catalogs at authoring time

**Status — Proposed for the [building pilot](https://github.com/bwoester/cold-frontier/issues/86)**

## Context

The legacy provider, project documentation and Storybook need the same terms.
The knowledge base also holds historical evidence and unfinished proposals.
[Static publication](0007-static-documentation-publishing.md) normally discovers
every Markdown document and indexes its rendered text. The
[isolated economy core](0001-isolated-economy-core.md) must remain JDK-only.

## Proposal

Use the [independent Node project](../../../tooling/README.md) to validate
English concepts, sibling YAML and explicit catalog membership before writing
two deterministic JSON files. Commit them and check regeneration in CI so a
Java build can run without Node and frontend builds can run without Gradle.
Git supplies history. Publish only reviewed player fields from selected entries.
Keep the raw concept tree and media outside site discovery, copying and search.
Render the Vue component at build time for documentation and directly in Storybook.

The legacy adapter reads a classpath resource matching its existing Java
records through Jackson. Only the legacy iron mine has a reviewed mapping.
Population and credits use different accounts. The hourly output cannot be
expressed as core extraction without changing behavior. Fixed upkeep alone
fits the core's hourly upkeep map. There is no complete core mapping or
dependency between simulations. See [mining energy](0006-mining-energy.md)
and [building definitions](../economy-core.md#building-definitions).

## Alternatives and consequences

Parsing Markdown or YAML at runtime would couple consumers to editing choices.
Generating on every Java build would introduce a Node installation requirement.
A shared public and simulation file would carry presentation into the game
library. Two checked files add diff noise and can be stale locally until
regeneration. A failed validation preserves the last good pair.

The temporary JSON shape couples the legacy generator to Java record names
and limits integers to the exact JavaScript range. Static checks cannot prove
runtime affordability or model compatibility for new mechanics. Keep the
[production format](https://github.com/bwoester/cold-frontier/issues/174)
open, including Protobuf. Revisit the projections when another building,
a production consumer or release packaging needs a different contract.
