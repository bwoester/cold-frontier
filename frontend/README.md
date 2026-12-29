# frontend

## Project site

See [publishing and local review](site/README.md) for the documentation and Storybook build.

## Storybook

From this directory with Node 22.12+ or 24, run `npm ci` and `npm run storybook`.
Open http://localhost:6006 and select **Kolonie → HoloCard → Frosthafen**.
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
