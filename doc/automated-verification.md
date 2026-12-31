# Automated verification and quality engineering

## Project site checks

**Implemented.** The [Project site workflow](../.github/workflows/pages.yml) builds the documentation and static Storybook catalogue. It checks local links, anchors and publication contents, then runs [Playwright in Chromium](../frontend/site/browser.mjs) against the combined site. See [local review](../frontend/site/README.md#local-review) for commands, including the additional nested-prefix check.

- At desktop and mobile widths the checks open and reload Frosthafen, compare the same four readings with and without a HoloCard and return to the hub. Desktop checks also edit the title and change the corner accents.
- In [Design System → Overview](../frontend/README.md#design-system-inventory) the checks compare typography with the embedded dashboard, follow section links by keyboard and touch, check canvas width down to 320 px and exercise reduced motion on stars and public actions. Temporary colour overrides verify that a swatch, its readout, the contrast ratio and a HoloCard title change together. Separate overrides of the attack and warning roles verify that deficits follow only the warning colour. The tests restore the original tokens.
- The [Frosthafen stories](../frontend/README.md#design-system-inventory) cover the actual game dashboard and both alarm lighting modes with identical readings. Checks verify the display order, full-bleed panorama, tint, scanlines and corner accents. The keyboard path leads from navigation to the fleet link. The fleet view keeps the same stock card, readings, dividers and local light. [Application tests](../frontend/src/components/protected/__tests__/navigation.spec.ts) verify reuse across every game route.
- The [navigation checks](../frontend/site/navigation.mjs) start on safe Frosthafen with Ignis Prime under attack. They switch to Ignis Prime, open fleets, check synchronisation after routing and return to safety. Desktop controls exercise simultaneous targets and clearing each attack. Keyboard and touch checks cover the alternating groups, active marker, focus, Escape and a long option at 320 px.
- Chromium compares HoloCard padding, title spacing and the gap between cards with the guide's rendered spacing samples, including the compact titleless encyclopedia frame. The construction row, queue and fleet totals must fit on single lines down to 320 px in all three lighting states. Review the facing glows at peak brightness, first-screen content and readability over time visually.
- The [display checks](../frontend/site/displays.mjs) compare identical stocks under both lights. They check four and twelve readings, quantities, meter values, inherited colours, dividers, unframed readings and example indicators. Positive and zero rates follow local roles. Deficits and focus keep their colours. Only the navigation changes selection colours under alarm. The playground exercises Controls, reset and an independent reference. The static encyclopedia is checked with JavaScript disabled.
- The pulse test inspects animations on the rendered cards, reinserts a display and checks both synchronisation and opacity at three phases. Only halo opacity may animate in the group. Reduced motion must match static red. Keep [timing measurements](../frontend/site/README.md#profile-the-halo-pulse) separate from CI.
- The workflow saves screenshots for inspection. It does not compare pixels against a baseline or run an automated accessibility audit. The [component review workflow](agent-assisted-development.md#component-reuse-and-review) describes how to compare revisions.
- These checks cover selected published interactions. The Storybook Vitest addon is absent. A successful site build says nothing about the full application test suite or the accuracy of the mock economy figures.

## Candidate methods and tools

These are options for further evaluation. Some tools already serve the narrower checks above.

| Tool / method | Potential Cold Frontier application |
| --- | --- |
| [QuickTheories](https://github.com/quicktheories/QuickTheories), [jetCheck](https://github.com/JetBrains/jetCheck) | Property-based testing candidates; investigate generators, shrinking, stateful action sequences, maintenance, security and Java 21/JUnit compatibility. |
| Existing JUnit tests with seeded generators | Dependency-free starting point for generated cases; automatic shrinking is not provided by this approach. |
| [ArchUnit](https://www.archunit.org/) | Executable architecture fitness functions for accepted dependency and package boundaries. |
| [TLA+](https://lamport.org/tla/tla.html) | Formal specifications and model checking of bounded state-transition models, concurrency and ordering; not a Java library. |
| [Cucumber](https://cucumber.io/) | Executable domain examples and acceptance specifications, independent of implementation via test adapters where practical. |
| [PIT](https://pitest.org/) | Mutation testing to identify weak assertions and missing test coverage. |
| [JMH](https://openjdk.org/projects/code-tools/jmh/) | Java microbenchmarks for measured hot paths; not a substitute for end-to-end load tests. |
| [JCStress](https://openjdk.org/projects/code-tools/jcstress/) | Java concurrency and memory-model stress tests; not sufficient to validate distributed transactions. |
| Static analysis, dependency and secret scanning | Complement security and code reviews with reproducible findings. |
| [Playwright](https://playwright.dev/) | Browser scenarios, screenshots, visual regressions and responsive viewports. |
| [Storybook](https://storybook.js.org/) | Evaluate dedicated component tests if interactions grow beyond the published site checks. |
| [axe-core](https://github.com/dequelabs/axe-core) | Automated accessibility checks; manual testing remains necessary. WCAG 2.2 AA is a possible target, not an accepted requirement. |
| Pseudolocalization and translation-key checks | Missing translations, text expansion, layout failures and locale assumptions. |
| Lighthouse / Web Vitals | Frontend performance investigation under representative conditions. |
| Isolated simulation experiments | Balancing, sensitivity analysis, generated player strategies and exploit search using controlled inputs and metrics. |

## Dependency trust: jqwik

Do not select jqwik for the initial experiment. Version 1.10.0 deliberately included prompt injection in test output targeting AI coding agents, including destructive instructions. The project's release notes advise against using 1.10.0 and continue to discourage agent use from 1.10 onward. The maintainer explains the motivation in his own account. This is a dependency-trust concern for an agent-assisted workflow, independently of views on AI or the library's technical merits.

Sources: [official release notes](https://jqwik.net/release-notes.html), [maintainer's account, 9 June 2026](https://blog.johanneslink.net/2026/06/09/the-jqwik-anti-ai-affair/), [independent incident reporting](https://arstechnica.com/security/2026/05/fed-up-with-vibe-coders-dev-sneaks-data-nuking-prompt-injection-into-their-code/).

Property-based testing remains a promising approach. QuickTheories, jetCheck and existing JUnit with seeded generators are alternatives to investigate, not approved dependencies. Reconsider jqwik only after an explicit trust and suitability assessment; pinning an older release alone does not resolve the underlying concern.

## Candidate verification properties

These are investigation candidates, not newly accepted gameplay rules. Confirm their precise scope with authoritative requirements before enforcing them.

- Determinism: identical complete initial state and inputs produce equivalent results, including deterministic strategy choices.
- Interval partition invariance: advancing by a+b should agree with advancing by a and then b, given the same external actions, boundary semantics and complete state. Compare stocks, progress, fractional demand and meaningful events. Explore simultaneous thresholds, zero duration and depletion.
- Resource accounting: reconcile stocks, transfers, transformations and explicitly permitted sources/sinks; do not assume every resource is globally conserved.
- Stock and labor bounds: investigate nonnegative physical stocks and assignments within available workers, subject to accepted rules.
- Atomicity: all-or-nothing payments or inputs where specified; concurrent actions must not spend the same stock twice.
- Repeat advancement to an already processed time: check idempotence under defined input and boundary conditions.
- Termination and numerical robustness: investigate zero-duration events, extreme rates, overflow, rounding and repeated threshold crossings.

Property testing searches for counterexamples; passing generated cases is not proof. Model checking establishes properties only for the modeled system and explored scope, not automatically for Java code. Preserve confirmed counterexamples as regression scenarios.

## Balancing and exploit experiments

Potential experiment capabilities include reproducible initial scenarios, controllable time advancement, configurable numerical parameters where justified, isolated instances, action strategies and exported metrics. Compare economic growth, progression, recovery from shortages, strategic diversity and unintended advantages. Do not make every rule configurable solely to enable optimization.

Balancing evaluates desired player experience, while exploit search challenges intended constraints and security examines technical trust boundaries. Agent-generated hypotheses can be tested using deterministic strategies and simulation. Human playtesting remains essential.

## Adoption questions

- Which existing tests and CI checks already cover these needs?
- Which properties are most valuable and sufficiently specified?
- What are the runtime, maintenance and infrastructure costs of each approach?
- Which checks belong in PR CI, scheduled runs or manual investigations?
- What minimal experiment demonstrates value before adding a dependency or architecture constraint?

A possible first experiment is a small property-based test for interval partition invariance or an ArchUnit test for an already accepted boundary, if supported by current requirements and code. Neither is scheduled or prioritized by this document.

See [Agent-assisted development and game design](agent-assisted-development.md) for complementary agent roles.
