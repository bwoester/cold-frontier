# Cold Frontier — Agent guidelines

## Documentation and knowledge management

- Treat the repository as the versioned source of truth. Read the relevant existing design, requirements, architecture and tests before changing them.
- Game design and requirements describe current gameplay rules, requirements and verifiable scenarios, plus relevant open questions and ideas. Architecture describes the current implementation, target design, quality goals and active concepts. Clearly distinguish implemented, accepted, proposed and open work.
- Consolidate existing documentation when decisions change. Replace superseded rules, remove obsolete alternatives and repair references rather than appending a chronological decision log. Retain rationale or alternatives in the main documentation only when necessary to understand current rules, constraints or active trade-offs.
- Keep detailed discussions, worked comparisons and decision rationale in GitHub issues. Use ADRs for significant architectural decisions, including their consequences and status. Git history preserves earlier document versions.
- Avoid redundant documents and speculative rules. Link to the authoritative location. Track unresolved questions in issues with enough context and examples for later review.
- Maintain a concise README.md or equivalent index in each documentation directory, explaining its purpose, scope, boundaries and navigation to relevant contents, similar to Java package-info. Reuse an existing suitable overview instead of duplicating it; keep indexes current when adding or moving documents. Asset-only or generated directories need only an index when it adds useful context.
