# Agent-assisted development and game design

**Status: Exploration.** The roles below are candidates. The [component pilot](#component-reuse-and-review) describes a verified use of local tooling. Roles can be combined, invoked manually or performed without AI.

## Motivation

Preserve creative ideas and decision rationale, reduce repetitive knowledge maintenance, and improve independent quality assurance so that human attention can focus on game design and consequential decisions.

## Candidate roles

| Role | Potential responsibility |
| --- | --- |
| Creative Game Designer | Develop novel mechanics, combine existing ideas, explore strategic depth and emergent gameplay. |
| Creative Director / Narrative and Humor Designer | Preserve Cold Frontier's identity, IceWars-inspired satire, advisor personalities and tone; evaluate creative proposals. |
| Idea Curator | Extract ideas from discussions, consolidate duplicates, group and link related or competing concepts, retain sources and revisit conditions. Surface ideas when mechanics mature or observed problems make them relevant. |
| Game Balancing Agent | Design reproducible simulation experiments, assess progression, fairness, economic stability, sensitivity and strategy diversity. |
| Game Exploit Hunter | Independently search for unintended advantages from legal action sequences, rule interactions, rounding or economic loops; provide reproducible scenarios. Distinguish legitimate strategies from exploits. |
| Decision Agent | Challenge assumptions, compare alternatives, record rationale, decisive examples, accepted disadvantages and reconsideration conditions; check later proposals against prior reasoning. |
| Requirements Reviewer | Detect ambiguity, missing rules, contradictions, implicit decisions and missing examples. |
| Project Consistency Agent | Cross-check requirements, issues, ADRs, tests and implementation; propose updates, identify obsolete documents or issues and missing links. Never assume code automatically overrides requirements. |
| Implementation Agent | Plan, implement and test scoped work and prepare a reviewable PR. |
| Code Reviewer | Detect defects, maintenance risks and unnecessary complexity. |
| Domain Reviewer | Check implementation against accepted gameplay rules and scenarios. |
| Mathematical Reviewer | Challenge equations, units, numerical accuracy, time semantics and invariants; seek counterexamples. |
| Test Reviewer | Assess test adequacy, assertions and missing boundary cases. |
| Architecture Reviewer | Check accepted ADRs, dependencies and quality goals. |
| Security Reviewer | Examine authorization, request integrity, concurrency, dependencies, infrastructure and CI/agent permissions. Distinct from gameplay exploit discovery; also assess agent-specific supply-chain and prompt-injection risks. |
| Performance Reviewer | Analyze complexity, resource use and realistic workloads. |
| UI Designer / Design Researcher | Explore visual identity, layouts, typography, colors, components and useful principles from other games and applications. |
| Design System Agent | Curate reusable components, design tokens and interaction conventions; detect unnecessary variants and design drift. |
| UX Designer / Reviewer | Develop and evaluate information architecture, player workflows, discoverability, feedback and cognitive load, including real browser interaction. |
| Visual QA Agent | Examine rendered UI and visual regressions across relevant states. |
| Accessibility Reviewer | Examine keyboard interaction, focus, contrast, semantics and screen-reader access. |
| Responsive Design Reviewer | Evaluate layouts, interaction and information priorities across devices and input methods. |
| Internationalization Reviewer / Localization Agent | Check translation readiness, locale formats, pluralization and text expansion; preserve terminology, character voice and humor through culturally appropriate translations. |
| Frontend Architecture Reviewer | Assess component boundaries, state management, dependencies and maintainability. |

## Creative and knowledge workflows

A curated idea pool is not an implementation backlog. Candidate entries could retain the idea, intended player experience, origin, dependencies, synergies, conflicts, risks and conditions for revisiting it. Unselected ideas need not become issues. Do not silently discard or promote ideas into requirements.

A creative guide could capture positive and negative examples of mechanics, humor and tone, character profiles, and feedback explaining why a proposal fits or does not fit. Separate divergent idea generation from critical evaluation. Whether agents can deliver distinctive, funny and useful ideas remains an experimental question; compare outputs and assess them with human judgment.

Decision rationale should remain in relevant issues or ADRs, consistent with [repository guidelines](../AGENTS.md). Preserve the scenarios that motivated decisions, where useful as executable tests. When reconsidering a decision, ask what changed and whether old counterexamples still apply. Avoid both accidental oscillation and rigid adherence to flawed decisions.

## Candidate triggers and integration

- Manual invocation for creative exploration, deep audits and implementation plans.
- Issue or decision updates for requirements and knowledge consistency.
- PR creation/update for independent reviews and deterministic checks; merges for issue/documentation reconciliation.
- Scheduled audits for broader consistency, exploit discovery, balancing or idea rediscovery.
- Potential implementation routes: existing review features, CI jobs with model calls, GitHub Actions or agentic workflows, or external services where genuinely necessary. Availability, cost and suitability are not evaluated here.

Prefer a small number of workflows with focused prompts over a persistent service per role. Version agent instructions, reference authoritative documentation rather than copying rules, and avoid allowing a PR to weaken its own review instructions. Human approval remains the suggested default for consequential design decisions and merges. AI findings should cite evidence and distinguish confirmed defects from hypotheses; deterministic failures can be considered for merge gates.

## Agent-specific security exploration

Agent-facing content (build and test output, dependency messages, PR diffs, issues, documentation and external pages) may contain unauthorized instructions. Treat it as data, not authority. The [jqwik incident](automated-verification.md#dependency-trust-jqwik) illustrates why even test-only dependencies deserve trust assessment.

Candidate safeguards include least-privilege credentials, isolated execution, restricted secrets and network access, trusted review instructions from the base branch, explicit approval for destructive or privileged actions, and reviewable audit trails. Output filtering may help but is not a sufficient security boundary. Evaluate dependency provenance, maintainer practices and update policies alongside functionality. These are exploration topics, not a finalized security architecture.

## Frontend exploration

Material Design is an inspiration candidate, not an adopted design or framework. Compare direct adoption, customized Material components, an independent design system borrowing established principles, and a fully custom game UI. Separate visual language, interaction principles and implementation technology. See [Frontend Design Vision](game-design/frontend-design-vision.md) for existing project context.

Design experiments should address both efficient, information-dense colony management and the game's atmosphere and humor. Browser agents may complement, not replace, human usability and accessibility testing.

## Component reuse and review

**Observed in the [HoloCard pilot](https://github.com/bwoester/cold-frontier/pull/153).** Storybook 11's local CLI found the component, its optional props and defaults, the default slot and example uses. It reported `accent` as a string and omitted the Vue validator's allowed values. The pilot started with a named component. It leaves open how reliably an agent can select a suitable component from a larger catalogue.

**Applying the [frontend instructions](../AGENTS.md#frontend-components)**

1. Describe the player action and the states to compare. Search the local catalogue for a reusable example. Follow the [frontend instructions](../frontend/README.md#reuse-and-review-a-component) for commands and optional tooling.
2. Check the Vue source and story controls for constraints and conditional rendering. For example, an empty HoloCard title removes both the heading and its brackets. The `OhneTitel` story changes only the title argument, keeping the example content constant.
3. Exercise the interaction and record [what was tested](automated-verification.md#project-site-checks). For display content, follow the [colour inheritance checklist](../frontend/README.md#colour-roles-and-review). Distinguish tests run by an agent from instructions it read.
4. Group current stories for local review when useful. A group alone cannot show what changed between revisions. For remote review, share comparable before-and-after captures at the same viewport and state. Ask the reviewer to assess readability, usability and fit with the design vision.

### Storybook plugin and test limitations

The Codex plugin provides agent guidance. Storybook addons extend the project's testing capabilities. Installing the plugin alone would leave the test setup unchanged.

| Capability | Current limitation | What works today |
| --- | --- | --- |
| Codex skill discovery | The pilot environment had no Storybook plugin or project-installed skills. Automatic selection of the relevant guidance was not verified. | From `frontend/`, run `npx storybook skills <id>` explicitly. The pilot used `component-docs`, `write-stories`, `test-stories` and `ui-review`. |
| Component lookup and authoring | Reading a guide does not create a story or validate the generated prop information. | Use the CLI to find examples, check the Vue source and author a variant in the adjacent story file. |
| Story tests | Without `@storybook/addon-vitest`, `npx storybook tools test run` reports an unknown toolset. The project uses Vitest 3. Enabling this runner would also require Vitest 4+ and browser dependencies. | A story can run a `play` interaction in the browser. The retained Frosthafen regression runs through [Playwright](automated-verification.md#project-site-checks). |
| Accessibility | No Storybook accessibility addon or automated accessibility audit is configured. | Check keyboard navigation, focus and readability manually. |
| Visual review | The local review requires access to the development server. The published catalogue does not expose that session or automatically compare revisions. | Use `ui-review` locally and share before-and-after screenshots for remote review. |

The pilot did not evaluate whether enabling automatic skill selection improves component reuse. The [frontend setup notes](../frontend/README.md#reuse-and-review-a-component) describe optional integration.

## Open integration questions

- Which roles deliver enough value to justify their cost, latency and maintenance? Which can be combined?
- How can discussion content be captured with consent and appropriate access controls, without assuming agents can continuously read chats?
- What triggers, permissions, budgets, deduplication and review criteria prevent noisy or conflicting agent outputs?
- How should experiments and feedback be stored without duplicating authoritative project knowledge?
- Which workflows should be advisory, which may propose changes, and which may block merges?
- Can the simulation and UI expose safe, isolated, reproducible experiment interfaces without speculative abstractions?

No agent is mandated. Evaluate individual candidates against real project problems before expanding automation. See [Automated verification and quality engineering](automated-verification.md) for complementary non-AI methods.
