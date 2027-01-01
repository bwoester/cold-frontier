# Cold Frontier Knowledge Base

This documentation is a **working model that evolves with the project**. It does not constitute a finished requirements specification or a complete target architecture; explicitly accepted decisions are binding within their stated scope.

## Browse online

The [project hub](https://bwoester.github.io/cold-frontier/) links the published documentation and [Storybook](https://bwoester.github.io/cold-frontier/storybook/). In [Frosthafen](https://bwoester.github.io/cold-frontier/storybook/?path=/story/kolonie-holocard--frosthafen), use Controls to change the title and corner accents of a HoloCard containing four sample stocks. The example runs without a game account or backend.

## Getting Started in Obsidian

Open the repository (or the `doc/` directory) as an Obsidian vault. Start with [Game Mechanics Overview](game-design/overview.md) or the visual map [Game Design Canvas](game-design/game-design.canvas). Internal links refer to files in `doc/`.

## Sections

- [Frontend Design Vision](game-design/frontend-design-vision.md) – IceWars layout heritage, cold deep-space atmosphere, holographic identity and modern usability.
- [Game Mechanics](game-design/overview.md) – map of topics and current understanding.
- [Resource-model study #95](resource-model-study.md) – measured comparisons and mathematical evidence for the accepted direction.
- [Economy core map](architecture/economy-core-map.md) – trace a rule change from player decisions to scenarios, measurements and research.
- [Planetary Economy](game-design/economy.md) – accepted [resource settlement catalog](game-design/economy.md#resource-settlement-catalog), open decisions and [scenario coverage](game-design/scenarios/README.md).
- [Building Encyclopedia](game-design/building-encyclopedia.md) – construction, operation and advisor comments for the selected prototype.
- [Continuous Ice Extraction](game-design/continuous-ice-extraction.md) – formulas, parameters, examples, and charts for advancing the simulation between events.
- [Extraction Over a Round](game-design/extraction-balancing-scenarios.md) – [explore ice mining](game-design/extraction-balancing-scenarios.md#stepwise-ice-mining), long-term scenarios and open balancing assumptions.
- [Historical Sources](sources/README.md) – historical inventories, reconstructed data, source analysis, and archival boundaries.
- [IceWars Research](game-design/icewars-references.md) – historical inspiration rather than Cold Frontier requirements.
- [Architecture overview](architecture/README.md) – accepted new-core guidelines, ADRs and observed prototype architecture.
- [Current Technical State](architecture/current-state.md) – observations of the prototype, with no architectural decision implied.
- [Command Ordering and Concurrent Actions](architecture/command-ordering.md) – an open architecture question for the entire game.
- [Earlier Technical Notes](notes.md) – the original collection of ideas.
- [Narrative Tone](personas/overall-tone.md) and [Advisor Relationships](personas/interpersonal-dynamics.md) – existing character concepts.

## Development and quality exploration

- [Component reuse and review](agent-assisted-development.md#component-reuse-and-review) – what the HoloCard pilot demonstrated and what still needs human review.
- [Agent-assisted development and game design](agent-assisted-development.md) – optional agent roles, creative and knowledge workflows, and open integration questions.
- [Automated verification and quality engineering](automated-verification.md) – current project site checks and candidate methods for further experiments.

## Quality Priority

**Clarified by the project owner on 2026-11-01.** The simulation should be easy to understand, trace, and manage. Technical sophistication or speculative resource savings do not justify hard-to-follow processing. Evaluate the time model and execution strategy against gameplay scenarios and realistic operational goals. The continuous domain-time contract requires semantic partition independence; technical scheduling and execution strategy remain open. The [[sources/icewars-catalog#RD-01 Context – Earlier Lazy Approach and Current Priority|source catalog]] records lessons from the earlier lazy design.

## Conventions

**Evidence labels.** `Project goal` (stated by the project), `Current code` (observed in source code), `IceWars source` (historical inspiration), `Proposal`, `Open question`. Observations of current code and historical sources do not establish binding game rules.

**Interactive explainers.** Start with the question a player should be able to answer. Use a simple teaching model that preserves the relevant causes, effects and trade-offs. Label illustrative assumptions and explain where actual game outcomes may differ. Keep the model and its tests independent of the game implementation and its test fixtures. Revisit the example when the mechanic or the lesson changes. A change to the simulation algorithm alone requires no update.

**When the calculation is the lesson.** If the purpose is to explain a particular calculation, name it, link its authoritative definition and verify the worked examples against it. Review those examples when the calculation changes. Make clear which parts of the example are still illustrative.

**Maturity.** `Idea` → `Under discussion` → `Decided`. A rule remains open until explicitly decided. Introduce ADRs and formal requirement IDs when needed.

**Workflow.** Navigate from the overview to a mechanic, then refine its gameplay goals, rules, examples, and questions in Markdown. The canvas provides a visual view of the Markdown documentation. Record new findings in the relevant Markdown pages and version changes with Git.

**Working with sources.** After reviewing historical materials, update the [source catalog](sources/icewars-catalog.md) with links to the results. Review, adoption into the game design, and archiving are separate milestones.

**Git collaboration.** Small, straightforward changes can go directly to `main`. Discuss larger changes together first and choose a branch and pull request according to their scope. Account for concurrent changes when updating existing files.

**Next focus.** Planetary economy, including dependencies, stocks, energy, and resource depletion. Timing and concurrency follow.
