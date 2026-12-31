# Cold Frontier — Agent guidelines

## Documentation and knowledge management

- Treat the repository as the versioned source of truth. Read the relevant existing design, requirements, architecture and tests before changing them.
- Game design and requirements describe current gameplay rules, requirements and verifiable scenarios, plus relevant open questions and ideas. Architecture describes the current implementation, target design, quality goals and active concepts. Clearly distinguish implemented, accepted, proposed and open work.
- Consolidate existing documentation when decisions change. Replace superseded rules, remove obsolete alternatives and repair references rather than appending a chronological decision log. Retain rationale or alternatives in the main documentation only when necessary to understand current rules, constraints or active trade-offs.
- Keep detailed discussions, worked comparisons and decision rationale in GitHub issues. Use ADRs for significant architectural decisions, including their consequences and status. Git history preserves earlier document versions.
- Follow the [explainer conventions](doc/README.md#conventions). Teach mechanics with independent examples. Match a specific calculation only when teaching that calculation is the stated goal.
- Avoid redundant documents and speculative rules. Link to the authoritative location. Track unresolved questions in issues with enough context and examples for later review.
- Maintain a concise README.md or equivalent index in each documentation directory, explaining its purpose, scope, boundaries and navigation to relevant contents, similar to Java package-info. Reuse an existing suitable overview instead of duplicating it; keep indexes current when adding or moving documents. Asset-only or generated directories need only an index when it adds useful context.
- When creating or editing a Markdown table, align the pipes across the header, delimiter and data rows with spaces so columns are readable in plain text. Use leading and trailing pipes, at least three hyphens per delimiter cell and the intended alignment markers. Reformat the whole affected table and preserve existing content and alignment when padding cells.

## Development and architecture

- Follow the [accepted economy-core guidelines](doc/architecture/economy-core.md) for new-core work. Keep legacy and new implementation isolated. Do not treat proposed architecture or current code as accepted gameplay.
- Prioritize implementation-independent business acceptance tests, independent mathematical verification and lean architecture checks. Keep regular builds practical; run extensive performance and stress checks when warranted.
- Prefer cohesive domain components, narrow public contracts, package-private implementation details and established domain terminology. Document responsibility and invariants; avoid speculative interfaces, layers and generic infrastructure abstractions.
- Aggregate interchangeable units before introducing individual identities. Justify distinctions by actual game rules. Document significant numeric choices, limits and worked examples.
- During current development there is no general technical backward compatibility or prototype-data migration requirement. Replace obsolete APIs and formats rather than introducing compatibility wrappers unless a concrete requirement exists. Preserve accepted gameplay contracts and agreed legacy build isolation. Reassess compatibility before operating a persistent product.
- Keep changes small, understandable and independently reviewable. For consequential architecture changes, present alternatives and obtain owner approval before implementation; do not merge or close issues on behalf of the owner without authorization. Report tests actually executed, limitations and unresolved questions. Agent choice is task-dependent; the same rules apply to all agents.

## Frontend components

- Start with the player's task and the states they need to distinguish. Read the [design vision](doc/game-design/frontend-design-vision.md) and [shared presentation guidance](frontend/README.md#shared-presentation). Search the [Storybook catalogue and Vue source](frontend/README.md#reuse-and-review-a-component) for existing examples and check the actual component contracts.
- Compose existing elements first. If a state is missing, consider extending the closest component. Reuse [shared tokens and styles](frontend/README.md#design-system-inventory) for typography, spacing, surfaces and interaction. Explain the gap that requires a new component, variant or one-off value.
- Add or update relevant [stories](frontend/README.md#storybook) for UI changes. Report the checks actually run, visual findings and remaining gaps separately.
- Use [shared colour roles](frontend/README.md#colour-roles-and-review) for new and changed UI. HoloCard maps the parent's light to local roles. Keep reusable children independent of the frame and attack state. Use ProductionRate for hourly readings. Positive rates follow the local accent, zero follows muted text and deficits stay amber. Preserve unrelated status, selection and focus colours.
- When changing or reviewing display content, compare the rendered component under ice and attack lighting with the same data. Flag fixed hues on neutral content, lighting logic in children and changes leaking outside the display. Report the story, states checked and any justified exceptions or gaps.

## GitHub workflow

- In pull request descriptions, use GitHub's closing keyword `Closes #<issue-number>` for each issue fully resolved by the PR, so merging into the default branch closes it automatically. Use `Refs #<issue-number>` for partial work, related issues, or overarching tracking issues with remaining scope. Verify acceptance criteria before using a closing keyword; this convention does not authorize merging or manually closing issues without owner approval.
