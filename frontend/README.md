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

Start with the task and the [catalogue](#reuse-and-review-a-component). For
a major display use [HoloCard](src/components/protected/holoCard/README.md).
For adjacent stocks use [ResourcePanel](src/components/protected/ResourcePanel.vue).
For game navigation use [ColonyNavigation](src/components/protected/ColonyNavigation.vue).
Each already owns its internal spacing and states.

[frontier.css](src/assets/frontier.css) owns the shared values and text and
surface classes. The [static encyclopedia](site/README.md#building-encyclopedia)
loads this plain CSS and its component styles without Tailwind or the game
shell. [theme.css](src/assets/theme.css) maps the same values to utilities for
the app and Storybook. [protected.css](src/assets/protected.css) and
[public.css](src/assets/public.css) assemble recurring controls. Components
own game content and behaviour. Pages own placement and responsive layout.

| Purpose                            | Use                                                              |
| ---------------------------------- | ---------------------------------------------------------------- |
| Colony panorama                    | `cf-title` scales with the viewport.                             |
| Fleet, building or section heading | `cf-heading` keeps more room for content.                        |
| Prose and short rows               | `cf-body` (also built into `cf-panel`) or `cf-compact` for rows. |
| Short uppercase caption            | `cf-label`                                                       |
| Stock and supporting figures       | `cf-quantity` for stock, `cf-figure` for capacity and rates.     |
| Related panels and dense data      | `cf-panel` for a frame, `cf-inset` for quieter comparisons.      |
| Tight groups, panels, padding      | `gap-tight`, `gap-panel`, `p-inset`                              |
| Text link, menu item, game action  | `cf-link`, `game-link`, `game-action`                            |
| Public actions                     | `btn-primary` or `btn-secondary`                                 |

Use a complete text role for size, weight, line height and tracking.
Both figure roles align digits in columns. `text-foreground` is the default
on dark surfaces. Apply `text-muted` for context, `text-gain` for positive rates
and `text-warning` for deficits. Use `game-warning` for a supply disclosure.
The shared gap and padding steps are two, three and four quarter-rem units
(`--cf-tight`, `--cf-gap`, `--cf-pad`). The menu uses the tight step. Comparing
8, 10 and 12 px at the default font size kept every entry on one line with
the same hit area. The tight step also groups icons and labels in game actions.

Use `gap-inset` between neighbouring HoloCards to give both halos room.
In Frosthafen the active job and timer use the panel's body type. Fleet
totals use `cf-heading` with tabular digits. Below the `2xs` container width
the totals use `text-xl` so the unit still fits beside the count with wider
system fonts. Keep the queue and supporting labels in `cf-compact`.

### Composing displays

Choose the boundary by what the player needs to read together.

- **Display.** One [HoloCard](src/components/protected/holoCard/README.md)
  frames a whole instrument such as construction or fleets. Do not frame the
  page or put another HoloCard inside. The Iron Mine already has a heading,
  so it uses one titleless display around its description, costs and output.
- **Quiet group.** Use `cf-inset` where neighbouring sets of figures could
  be confused. [ResourcePanel](src/components/protected/ResourcePanel.vue)
  keeps four readings in one description list. Below 8.25rem of content width
  per group, rates take their own line. The longest sample stock, capacity,
  gap and rate need about 130px at the default font size.
- **Plain layout.** Use spacing, type and a divider for related rows, as in
  the construction queue.
- **Illustration.** Use a plain `cf-panel` for a quiet image or compose
  `<HoloCard flush>` with [ColonyPanorama](src/components/protected/ColonyPanorama.vue)
  to project it to the inner edge. Place `cf-illustration` on the positioned
  image layer. Keep the caption above it so scanlines only cross the scene.

[Kolonie → Displayvergleich](http://localhost:6006/?path=/story/kolonie-displayvergleich--ressourcen)
is a Storybook study. The [four presets](src/components/protected/DisplayComparison.stories.ts)
let you switch the resource frame, panorama, lighting and backdrop independently.
**Display · Eis** resets the resource display to its defaults even in an attack.
The overview's `panorama` and `resources` slots keep the default game layout
and supply data in one place. The frame choices stay in the
[study](src/components/protected/DisplayComparison.vue).

Compare all four displays in [normal operation](http://localhost:6006/?path=/story/kolonie-displayvergleich--normalbetrieb),
[static alarm](http://localhost:6006/?path=/story/kolonie-displayvergleich--alarm)
and [pulsing alarm](http://localhost:6006/?path=/story/kolonie-displayvergleich--puls).
These views vary the supply situation as well as the light. To isolate
the effect of lighting, follow the [colour review](#colour-roles-and-review).

Use [Design System → HoloCard Playground](http://localhost:6006/?path=/story/design-system--holo-card-playground)
to inspect the light inherited by two cards and compare it with a third
outside the group. On phones open Controls with the bottom-right button.
The readouts use the rendered cards. **Zurücksetzen** resets the story args.

### Comparing resource summaries

Open [Kolonie → Ressourcenvergleich](http://localhost:6006/?path=/story/kolonie-ressourcenvergleich--dicht).
On a phone, expand **Vergleich** to change a setting and collapse it to see
the first screen. These controls belong to the story. They reset when
you open a new preset.

- Switch **Fläche** between **Einzelfelder** and **Durchgehend**. Both use
  one HoloCard and the same ResourcePanel description list. In continuous
  mode the hourly rate sits beside the label, leaving the full line below
  for stock and capacity. The bars still show storage fill.
- Choose four or twelve stocks under **Beispieldaten**. **Kennzahlen**
  adds a separate row for colony and account figures without storage bars.
  The extra readings are [story fixtures](src/components/protected/ResourceComparison.vue).
  They define no resources, population rules or production recipes.
- Switch **Zuerst** to move the panorama before or after the resource
  summary in reading order. The colony name stays with the stock. The
  attack banner precedes it and the supply disclosure follows it.
- Keep **Wasserknappheit** fixed while changing **Beleuchtung**. The
  shortage changes the water rate independently of the light.

### Colour roles and review

Choose colours by purpose. The parent sets the light and
[HoloCard](src/components/protected/holoCard/README.md#local-lighting)
maps it to shared roles throughout the subtree. For example, a resource
icon uses `text-accent` and SVG `currentColor`. A positive rate uses
`text-gain`. Both can look blue by default, but only the icon follows
the light. In plain CSS the corresponding roles are `--cf-accent` and
`--cf-gain`.

Use this checklist when implementing or reviewing display content.

1. **Check the source.** Use shared roles and controls such as `cf-label`
   and `game-meter`. Flag fixed colours, `text-ice` or `--cf-ice` on
   neutral content, selectors that reach into child markup for lighting,
   and attack props used only for styling. Explain any fixed decoration.
2. **Change only the light.** Render the affected component inside a card
   with the same data in both states. In [Displayvergleich → B](http://localhost:6006/?path=/story/kolonie-displayvergleich--ressourcen)
   switch **Beleuchtung** from **Eisblau** to **Angriff**. Check labels,
   icons, quantities, progress bars, borders and surfaces, including those
   inside nested components. A changing frame alone is insufficient.
3. **Check what stays stable.** Gains, deficits, warnings, selection and
   visible keyboard focus keep their own colours. An unframed sibling
   stays unchanged. In B, **Ressourcen → Display · Eis** also lets you
   reset just the resource display while the other cards stay red.

In the PR, link the story you checked and record what changed, what stayed
stable and any gaps. For regressions, follow the [browser checks](site/displays.mjs)
and compare computed styles on the affected elements across states.

### Design system inventory

[Design System → Overview](src/designSystem/DesignSystem.vue) shows the
recommended roles first. Its [examples](src/designSystem/examples.ts) identify
uses, classes and source selectors. The [readouts](src/designSystem/readouts.ts)
come from the browser. Check the embedded originals after markup changes.
The contrast figures cover opaque sRGB pairs. Check actual text over the
panorama, starfield, glow, translucent navigation and gradients separately.

**Frosthafen.** Open [Kolonie → Frosthafen](src/components/protected/ColonyOverview.stories.ts)
in Storybook. Compare **Normalbetrieb**, **Wasserknappheit** and
[**Angriffsalarm**](http://localhost:6006/?path=/story/kolonie-frosthafen--angriffsalarm).
The same dashboard first shows positive water production, then a six-hour
shortage, then both shortage and attack. Only an attack on the player's own
colony uses [AttackAlarm](src/components/protected/AttackAlarm.vue) and
`--cf-attack`. Keep errors, destructive actions, deficits and selection separate.
The siren symbol, leading position, heavier type and explicit colony name
preserve priority in grayscale. A static lit edge draws attention without
repeated motion. This is sample presentation only. Detection, visibility,
timers, updates, sound and dismissal remain outside the pilot.

Compare [ice blue](http://localhost:6006/?path=/story/kolonie-frosthafen--wasserknappheit),
[static red](http://localhost:6006/?path=/story/kolonie-frosthafen--angriffsalarm)
and the [pulse experiment](http://localhost:6006/?path=/story/kolonie-frosthafen--angriffsalarm-puls)
with the same six-hour shortage. In this layout construction and fleets
share the emergency light. The unframed resources, navigation, warning
and keyboard focus keep their own colours. Only the
[Storybook experiment](src/components/protected/ColonyOverview.stories.css)
varies halo opacity over five seconds. One animated property on the group
keeps displays in sync even when a frame is added mid-cycle. Its peak and
reduced-motion state match static red. The choice of alarm presentation remains open.

**Deliberate distinctions**

- Links, selection and gains share the Ice hue through independent roles.
  The selected row has a fill and inner edge. The white keyboard focus
  outline sits outside, even on the selected row. Reserve `text-ice` for
  decoration that is always ice blue. Public buttons use a dark opaque blue for light text.
  The lighter `text-brand` serves the wordmark and attributions on dark surfaces.
- The [building entry](src/components/buildings/BuildingEncyclopediaEntry.vue)
  wraps by card width and caps fluid padding at `--cf-pad`. Its titleless
  HoloCard keeps a compact `--cf-gap` frame. Titled cards use `--cf-pad`
  around content and beneath the title. Corner accents, scanlines
  and glow belong to the frame. The alternating navigation groups,
  mobile disclosure and focus handling belong to ColonyNavigation.
- Apply the [gameCanvas](src/components/gameCanvas.ts) decorator to isolated
  stories. Compare **Frosthafen** under **Kolonie → HoloCard** and
  **Kolonie → ResourcePanel**, and **Iron Mine** under **Encyclopedia → Buildings**
  with each **Neutral** story. The game layout already provides stars. Reduced
  motion stops twinkling, menu transitions and the public button lift.

**Existing exceptions.** The landing page still has local display sizes,
quotation styling, green check marks and generous section spacing. Provider
buttons retain their own colours. The game wordmark and clock also remain
local examples. Avoid copying these combinations into new screens.
A clearer disabled select treatment remains open. Game links have no disabled state.

### Proposed follow-up work

The choice of frames and emergency lighting in the [display study](#composing-displays)
remains open for [#191](https://github.com/bwoester/cold-frontier/issues/191).
Try a building overview with a heading, HoloCard, ResourcePanel, progress and
an action. The [colour rules](../AGENTS.md#frontend-components) already apply.
Broader migration and the proposed component discovery workflow remain open in
[#301](https://github.com/bwoester/cold-frontier/issues/301). Trial the guidance
with only the player task “Find out whether I can afford a mine and see what
is still missing”. Record discovery gaps, reuse and custom styling before
adopting the proposed `AGENTS.md` text below.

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
