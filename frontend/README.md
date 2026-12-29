# frontend

## Project site

See [publishing and local review](site/README.md) for the documentation and Storybook build.

## Storybook

From this directory with Node 22.12+ or 24, run `npm ci` and `npm run storybook`.
Open [Design System → Overview](http://localhost:6006/?path=/story/design-system--overview)
to compare the current styles. For individual controls, select **Kolonie → HoloCard → Frosthafen**.
Change the title and corner accents in Controls and expand the supply details.
The figures are illustrative. No backend or account is required.

Open **Layout → GameLayout → Cold Frontier** for the game dashboard.
**Navigation → ColonyNavigation → Cold Frontier** isolates the same menu.
The three groups alternate left, right and left. On phones, use **Spielmenü**
and press Escape to close it. Select Ignis Prime, expand **Versorgung prüfen**
and open **Flotten verwalten** for the compact table. The other destinations
are placeholders. Storybook uses in-memory routing. In the app, open `/game`
or `/game/fleet` directly. Colony selection lasts while the dashboard is mounted.
The prototype uses sample data. Logout returns to the start page in the app
and to the overview in Storybook.

Keep `*.stories.ts` next to the components. Run `npm run build-storybook`
for a static build in `storybook-static/`. Serve that directory over HTTP.
See the [design vision](../doc/game-design/frontend-design-vision.md) for visual goals.

### Shared presentation

Start with [HoloCard](src/components/protected/holoCard/README.md) for a
titled panel. Use a quieter inset for dense values such as resources or
construction costs. Keep layout and responsive behavior near the content.

- [frontier.css](src/assets/frontier.css) defines the system font, quarter-rem
  spacing unit, colors, borders and glow. Use `cf-label` for short uppercase
  labels, `cf-heading` for section headings, `cf-panel` for the raised surface
  and `cf-inset` for data. Both surfaces use tabular figures.
- [theme.css](src/assets/theme.css) is the app and Storybook entry point.
  It maps the same values to Tailwind. Use `gap-2` for tight groups, `gap-3`
  for adjacent panels and `p-4` for a standard inset. Use `text-ice` for
  emphasis, `text-muted` for context and `text-warning` for shortages.
  Apply `cf-link` to text links on dark panels.
  [protected.css](src/assets/protected.css) defines recurring game controls,
  meters and tables. Keep one-off layout choices out of the shared styles.
- Apply the [gameCanvas](src/components/gameCanvas.ts) decorator to isolated
  stories. Compare **Frosthafen** under **Kolonie → HoloCard** and
  **Kolonie → ResourcePanel**, and **Iron Mine** under **Encyclopedia → Buildings**
  with each component's **Neutral** story. Only the starfield changes.
  The game layout already provides its own stars. Reduced motion stops their
  twinkle. The [static encyclopedia](site/README.md#building-encyclopedia)
  loads the shared plain CSS and component styles without Tailwind or the game shell.

### Design system inventory

**Observed in the prototype.** [Design System → Overview](src/designSystem/DesignSystem.vue)
uses the same CSS entry point as the app. The [examples](src/designSystem/examples.ts)
identify uses, selectors and class combinations. The [readouts](src/designSystem/readouts.ts)
come from the browser. When changing a component's choice of utilities, check the
example still represents that role. Never copy resolved values into the examples.
Resize the canvas, use Tab, hover links, switch between overview and fleet, and
compare the browser's reduced-motion settings. The contrast samples measure
opaque sRGB pairs at rest. The normal-text WCAG AA reference does not certify
text over a panorama, starfield, translucent layer or gradient.

**Deliberate distinctions**

- Plain CSS keeps the [building entry](src/components/buildings/BuildingEncyclopediaEntry.vue)
  usable in static documentation. Its content wraps by card width. It uses
  `--cf-pad` for the introduction gap and as a cap on fluid padding. The
  [HoloCard](src/components/protected/holoCard/HoloCard.vue) uses `--cf-gap`
  for padding and title separation. Its corners, blur and title glow belong
  to the frame. Quieter insets keep stock and production easy to compare.
- [ColonyOverview](src/components/protected/ColonyOverview.vue) gives the landing
  title room over the landscape. Fleet management uses `cf-heading` and a compact
  table instead. Keep the alternating groups, phone disclosure, route and focus
  handling in [ColonyNavigation](src/components/protected/ColonyNavigation.vue).
  Dense game controls and larger public calls to action serve different tasks.

**Inconsistencies and open questions**

- The Tailwind aliases for night, muted text, ice, lines, warnings, spacing
  and font point to `frontier.css`. The body still uses Slate. The
  [home page](src/views/public/HomePage.vue) mixes a separate OKLCH palette
  with Blue and Slate. Authentication already combines both families.
  `primary-dark` and `darkest` have no current app consumer. Which public
  surfaces need their own identity? Check the primary button's light text
  and primary-coloured text on dark surfaces before extending either use.
- `cf-heading`, the clock and public feature titles share a size but differ
  in weight, line height or tracking. A card label and a compact capacity
  figure also share a size but serve distinct purposes. System fonts may
  map nearby weights to the same face. Compare by task before merging roles.
- The same spacing scale drives recurring panel gaps, field padding and
  resource rows. The menu's icon gap falls between the common steps.
  Resource, warning and menu icons also have different local sizes. Check
  their alignment and target areas before introducing an icon size scale.
- [Public buttons](src/assets/public.css) still lift on hover with reduced
  motion. Stars and menu transitions respect that preference. The base focus
  outline, navigation selection, link text and positive rates all draw on ice.
  A palette edit can change all four. The native disabled select in the guide
  exposes the lack of a distinct disabled treatment. Game links have no
  disabled behaviour.

### Proposed follow-up work

These are review proposals for [#301](https://github.com/bwoester/cold-frontier/issues/301).
The [design vision](../doc/game-design/frontend-design-vision.md) sets the direction.

1. **Check interaction first.** Review public contrast and motion in context.
   Decide when focus, interactive text and status need independent semantic
   roles. Keep shared values in plain CSS and expose them through existing
   Tailwind aliases. Validate any change in game, Storybook and static cards.
2. **Test composition across tasks.** For [#191](https://github.com/bwoester/cold-frontier/issues/191)
   compare supply, Iron Mine and ResourcePanel on both backgrounds. Try a
   building overview using a heading, HoloCard, ResourcePanel, progress and an
   action. Extract a UI component when repeated markup needs shared states,
   semantics or internal spacing. Domain components own game data and labels.
   Pages own placement, density and responsive layout.
3. **Trial future agent guidance.** Give an agent only the player task
   “Find out whether I can afford a mine and see what is still missing”.
   Record what it discovers, which pieces it reuses and any custom styling.
   Fix discovery gaps before adopting the following proposed `AGENTS.md` text.

> Start from the player task and states. Search the [catalogue and Vue source](#reuse-and-review-a-component)
> and consult the [design system inventory](#design-system-inventory). Compose
> existing elements first, then consider extending one. Reuse shared styles
> for common decisions. Explain any new component, variant or one-off value.
> Update relevant stories and report the checks actually run, visual findings
> and remaining gaps.

### Reuse and review a component

Storybook 11.0.7 uses server-side Vue docgen with TypeScript 5.9. Use Node 24
as on Pages (Storybook minimum 22.12) and the locked Vite 6.3 dependencies.
Neither an account nor an agent plugin is needed. From `frontend/`:

1. Run `npx storybook tools docs list`, then
   `npx storybook tools docs show --id kolonie-holocard`. These work offline
   after install. Check the Vue source before relying on the examples. The
   CLI finds the default slot and both optional strings with defaults, but
   misses the runtime validator. `accent` allows `all` (default), `none`,
   `top`, `bottom`, `left` and `right`.
2. Read `npx storybook skills write-stories`. Reuse the adjacent story's
   typed meta and render function. For example, `OhneTitel` sets
   `args: { title: '' }` to exercise the missing heading with the same mock
   supply details. Preserve existing exports for stable links.
3. In `npm run storybook`, edit Frosthafen's title and accent and toggle
   **Versorgung prüfen** twice. A story's `play` can use its `canvas` and
   `userEvent` context with `expect` imported from `storybook/test`.
   It runs on opening the story. Keep the published interaction regression
   in [the site checks](site/README.md#local-review). Compare captures from
   both revisions at the same widths, allowing for animated stars and glow.
4. Before committing, run `npx storybook tools stories changed`. For a grouped
   local review, follow `npx storybook skills ui-review` and use
   `npx storybook tools review create` with the returned IDs and running
   dev server. Review links require access to that server. In cloud workspaces
   use loopback and share screenshots when the reviewer cannot reach it.

`npx storybook skills --help` lists the framework-specific guides. The
[Codex plugin or project skills](https://storybook.js.org/docs/ai/connect)
can surface them automatically. Personal plugins are optional. Installing
project skills would also edit agent instructions. Neither is configured here.
`tools test run` requires the Vitest addon and Vitest 4+ with browser packages.
This project uses Vitest 3 and Playwright. No automated accessibility addon
or hosted visual comparison is configured.

## Recommended IDE Setup

[VSCode](https://code.visualstudio.com/) + [Volar](https://marketplace.visualstudio.com/items?itemName=Vue.volar) (and disable Vetur).

## Type Support for `.vue` Imports in TS

TypeScript cannot handle type information for `.vue` imports by default, so we replace the `tsc` CLI with `vue-tsc` for type checking. In editors, we need [Volar](https://marketplace.visualstudio.com/items?itemName=Vue.volar) to make the TypeScript language service aware of `.vue` types.

## Customize configuration

See [Vite Configuration Reference](https://vite.dev/config/).

## Project Setup

```sh
npm ci
```

### Compile and Hot-Reload for Development

```sh
npm run dev
```

### Type-Check, Compile and Minify for Production

```sh
npm run build
```

### Run Unit Tests with [Vitest](https://vitest.dev/)

```sh
npm run test:unit
```

### Run End-to-End Tests with [Playwright](https://playwright.dev)

```sh
# Install browsers for the first run
npx playwright install

# When testing on CI, must build the project first
npm run build

# Runs the end-to-end tests
npm run test:e2e
# Runs the tests only on Chromium
npm run test:e2e -- --project=chromium
# Runs the tests of a specific file
npm run test:e2e -- tests/example.spec.ts
# Runs the tests in debug mode
npm run test:e2e -- --debug
```

### Lint with [ESLint](https://eslint.org/)

```sh
npm run lint
```
