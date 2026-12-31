# frontend

## Project site

See [publishing and local review](site/README.md) for the documentation and Storybook build.

## Storybook

From this directory with Node 22.12+ or 24, run `npm ci` and `npm run storybook`.
Open [Design System → Overview](http://localhost:6006/?path=/story/design-system--overview)
to compare the current styles. For individual controls, select **Kolonie → HoloCard → Frosthafen**.
Change the title and corner accents in Controls. Compare the same stocks
without a frame under **Kolonie → ResourcePanel → Frosthafen**.
The figures are illustrative. No backend or account is required.

Open **Kolonie → Frosthafen → Normalbetrieb** for the game dashboard.
**Navigation → ColonyNavigation → Cold Frontier** isolates the same menu.
One HoloCard holds the wordmark, native colony picker and three groups of
links aligned left, right and left. The sticky phone header keeps the status
visible with **Spielmenü** closed. Escape and route selection close the menu
and return focus to the toggle. Select Ignis Prime and open
**Flotten verwalten** for the compact table. The other destinations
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
on dark surfaces. Apply `text-muted` for context. Reuse
[ProductionRate](src/components/protected/ProductionRate.vue) for signed
hourly rates and `text-warning` for deficits.
The shared gap and padding steps are two, three and four quarter-rem units
(`--cf-tight`, `--cf-gap`, `--cf-pad`). Use the tight step around group
dividers and the middle step between menu icons and labels. Keep targets
at least 44 px tall on phones and 40 px on desktop at the default font size.
The outer inset and gap between navigation and colony displays use the
same 16 px step in both layouts.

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
  be confused, as in the Iron Mine entry.
- **Plain layout.** Use spacing, type and a divider for related rows, as in
  the construction queue.
- **Illustration.** Use a plain `cf-panel` for a quiet image or compose
  `<HoloCard flush>` with [ColonyPanorama](src/components/protected/ColonyPanorama.vue)
  to project it to the inner edge. Place `cf-illustration` on the positioned
  image layer. Keep the caption above it so scanlines only cross the scene.

[ResourcePanel](src/components/protected/ResourcePanel.vue) always shows a
single continuous group. It aligns hourly rates with labels, reserves a full
line for stock and capacity, and shows storage fill on each meter. Fine
dividers sit in the column gaps. Narrow columns use normal case and spacing
so wider system fonts leave room for the rate.

The parent chooses the frame. [ColonyOverview](src/components/protected/ColonyOverview.vue)
keeps the colony name, capacity caption and ResourcePanel in one HoloCard
at the top of every colony page. The overview adds the full-bleed panorama,
construction and fleets below. Other routes start their own content with
a section heading below the stocks. Check [Flotten](http://localhost:6006/?path=/story/kolonie-frosthafen--flotten)
under the same local light.

The [Frosthafen stories](src/components/protected/ColonyOverview.stories.ts)
use the same composition as the game. Compare [four stocks](http://localhost:6006/?path=/story/kolonie-frosthafen--normalbetrieb)
with [twelve](http://localhost:6006/?path=/story/kolonie-frosthafen--lager).
The [indicators example](http://localhost:6006/?path=/story/kolonie-frosthafen--kennzahlen)
fills the optional `indicators` slot with colony and account figures.
Only the stories supply extra readings. They define no gameplay rules.

Use [Design System → HoloCard Playground](http://localhost:6006/?path=/story/design-system--holo-card-playground)
to inspect the light inherited by two cards and compare it with a third
outside the group. On phones open Controls with the bottom-right button.
The readouts use the rendered cards. **Zurücksetzen** resets the story args.

### Colour roles and review

Choose colours by purpose. The parent sets the light and
[HoloCard](src/components/protected/holoCard/README.md#local-lighting)
maps it to shared roles throughout the subtree. Icons and positive hourly
rates use `text-accent` (ice blue or light coral), zero uses `text-muted`
and a deficit uses `text-warning`. Preserve the sign. Leave the independent
`text-gain` role for other gains unchanged.

Use this checklist when implementing or reviewing display content.

1. **Check the source.** Use shared roles and controls such as `cf-label`
   and `game-meter`. Flag fixed hues, `text-ice` or `--cf-ice` on neutral
   content, selectors that reach into child markup for lighting, and attack
   props used only for styling. Explain any fixed decoration.
2. **Change only the light.** Compare the same twelve stocks in
   [ice blue](http://localhost:6006/?path=/story/kolonie-frosthafen--lager)
   and [attack lighting](http://localhost:6006/?path=/story/kolonie-frosthafen--lager-puls).
   Check labels, icons, quantities, meters, borders, surfaces and hourly
   rates, including water (+40/h), ice (+120/h), chips (0/h) and tools (−12/h).
3. **Check what stays stable.** Deficits, warnings, unrelated selection and
   keyboard focus retain their colours. Check an independent sibling in the
   playground. Follow the fleet link and check the same stock frame, light
   and readings above the table.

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

**Frosthafen.** Compare [normal operation](http://localhost:6006/?path=/story/kolonie-frosthafen--normalbetrieb),
[static red](http://localhost:6006/?path=/story/kolonie-frosthafen--angriffsalarm)
and [pulsing red](http://localhost:6006/?path=/story/kolonie-frosthafen--angriffsalarm-puls)
with the same four readings. Water stays at −60/h in the warning colour.

**[Imperium](http://localhost:6006/?path=/story/kolonie-frosthafen--imperium).**
The navigation shows `--cf-attack` while any owned colony is under attack.
Only the viewed colony sets the light for stocks and page content. Start on
safe Frosthafen, select **⚠ Angriff · Ignis Prime** and open **Flotten**.
Switch to Verdant Echo. In Controls enable the second target and clear them
one by one. The header names one target, counts multiple colonies and clears
after the last attack. Prefixes affect the displayed options only. Keep the
native values and the user's selection stable.

**Puls** synchronises illuminated red frames across both areas, including
newly mounted cards. Only the halos pulse. Reduced motion keeps peak intensity
and stops the stars. Attacks are Storybook fixtures. Detection and notifications
remain in [#311](https://github.com/bwoester/cold-frontier/issues/311), the
game's lighting preference in [#304](https://github.com/bwoester/cold-frontier/issues/304).
See [synchronisation](src/components/protected/holoCard/README.md#motion)
and [manual profiling](site/README.md#profile-the-halo-pulse).

**Deliberate distinctions**

- Links, selection and gains share the Ice hue through independent roles.
  Only the navigation changes its selection under alarm. Use the local
  interactive highlight for the bold label and icon, the accent for the
  solid side marker and translucent red for the fill. Hover brightens
  the fill without underlining the current link. The white keyboard focus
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

Review the two alarm presentations and use of frames on other screens in [#191](https://github.com/bwoester/cold-frontier/issues/191).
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
   `args: { title: '' }` to exercise the missing heading with the same
   ResourcePanel. Preserve existing exports for stable links.
3. In `npm run storybook`, edit Frosthafen's title and accent and check
   the resource readings. A story's `play` can use its `canvas` and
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
