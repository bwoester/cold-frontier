# Content tooling

The [historical IceWars tools](icewars/README.md) manage source evidence and review coverage independently of the building catalog.

## Building catalog pilot

Authors edit [game design](../doc/game-design/buildings/README.md).
The [selection](../doc/game-design/catalog.yaml) requests inclusion.
The [compiler](catalog.mjs) validates the request and produces the two files
in [generated/](generated/). Run these commands from the repository root
with Node 24. After installation, validation and generation work offline.

```sh
npm --prefix tooling ci
npm --prefix tooling run validate
npm --prefix tooling test
```

## From evidence to a selected definition

| Example                                                            | What it owns                                        | Treatment                              |
| ------------------------------------------------------------------ | --------------------------------------------------- | -------------------------------------- |
| [Small iron mine](../doc/sources/icewars-buildings.md)             | Historical name and source revision                 | Unknown costs stay unknown             |
| [Founding Habitat](../doc/game-design/buildings/founding-habitat/) | Proposed purpose and links to unresolved rules      | Markdown only, visible to authors      |
| [Iron Mine](../doc/game-design/buildings/iron-mine/)               | Legacy terms, description, story and advisor lines  | Validated and explicitly selected      |

1. Create `doc/game-design/buildings/<slug>/<slug>.md` with an English
   kebab-case name. Start with `---`, `type: building`, optional
   `status: draft` and `---` on separate lines. Link to evidence and general
   rules with ordinary relative links. Update the building index. Open both
   concepts side by side in Obsidian or a local Markdown preview for internal
   review. Repository access still exposes Git files. Never commit secrets.
2. When terms are known, create a sibling `building.yaml` following the
   [example](../doc/game-design/buildings/iron-mine/building.yaml) and
   [JSON Schema](building.schema.json). The stable `id` must match the directory.
   The pilot admits only the legacy mine. A different type needs a reviewed
   mapping, validation and consumer tests before selection.
3. Edit the base duration in game seconds and costs in whole units.
   Population is a one-time planetary charge. Credits come from the player
   account. Separate hourly output from fixed hourly upkeep. Enter zero
   explicitly for a known zero charge. An empty `storageCapacity: {}` adds
   no capacity. The pilot also understands an energy capacity contribution.
   Only nonnegative safe integers fit the JSON handoff, with positive duration.
4. Keep public text under `presentation`. Use the [advisor profiles](../doc/personas/)
   for speaker IDs and voices. Comments, story and ordered dialogue are optional.
   Place a candidate `artwork.webp` beside the definition for inspection.
   The pilot checks the header and uses initials in public until art is reviewed.
5. Check an unlisted definition with `npm --prefix tooling run validate -- iron-mine`
   (substitute its ID). The ordinary check reports unfinished unlisted work as
   warnings. Duplicate definition IDs are errors. A selected missing file,
   unsupported effect, unknown resource or prerequisite fails the build.
   For example, a message naming `building.yaml /construction/planetResources/iron`
   means to fix the quantity there. A missing navigation link or broken image
   produces a warning. Fix it separately.
6. Review public copy and terms, then list the ID once under `buildings` in
   `catalog.yaml`. Saving, status and references never enroll a building.
   Use `buildings: []` to test an empty selection. Regenerate after every
   definition or selection edit. Commit both generated files with the source.

```sh
npm --prefix tooling run generate
npm --prefix tooling run check
git diff -- doc/game-design tooling/generated
```

The generator validates and stages both files before replacing either.
If the second replacement fails, it restores the first file or removes it
on an initial run. This recovery covers handled I/O errors. Run one generator
at a time and rerun after an interruption. Consumers read the last successful
files until the next generation. The Pages workflow checks
both byte for byte before building. The legacy JAR takes only `playable.json`.
Storybook and the static encyclopedia use `players.json`. The latter also
serves as a cross-check in Java tests. See [Proposed ADR 0008](../doc/architecture/adr/0008-building-catalog.md).

## Preview and verify a change

Change the iron construction cost or production rate in the YAML, generate,
then run the following with JDK 25 and an installed Chromium. For new source
links, commit first or use `npm --prefix frontend run build:docs` for local review.

```sh
bash gradlew :lib:test --tests '*StaticBuildingDataProviderTest.editedValuesReachTheProviderAndPlayerProjection'
npm --prefix frontend ci
npm --prefix frontend run build:site
npm --prefix frontend run check:site
CHROMIUM=/usr/bin/chromium npm --prefix frontend run test:site
npm --prefix frontend run preview:site
```

Choose **Docs → Building Encyclopedia** or **Storybook → Encyclopedia → Buildings**.
For component development use `npm --prefix frontend run storybook`.
Rebuild both surfaces after regeneration. The browser test checks the displayed
costs and rates against the gameplay output at two widths. The Java integration
test compares the provider and player entries by ID, including an empty selection.
The [frozen test inputs](fixtures/) preserve the original prototype for parity
and simulation tests. Leave them unchanged when editing content.

## Editing and schema reuse

The [OKF 0.3 specification](https://github.com/open-knowledge-format/open-knowledge-format/blob/main/SPEC.md)
allows a minimal concept and sibling assets. No bundle index is generated.
The optional okf-schema 0.20.0 experiments in [#178](https://github.com/bwoester/cold-frontier/issues/178)
and [#86](https://github.com/bwoester/cold-frontier/issues/86) found strict
metadata warnings and lint rewrites of lists and links. Keep editor autoformat
off when testing round trips. This tool never rewrites sources.

The editor can reuse the standalone draft-07 schema. YAML 2.9.1 parses YAML 1.2
with duplicate key detection, parser warnings treated as errors and aliases
disabled. Ajv 8.20.0 collects all structural errors without coercion, defaults
or deleting unknown fields. File, selection and mapping checks remain in Node.
The dialogue test checks one changed line, a retained comment, order and
unchanged gameplay. To inspect an actual edit use
`git diff -- doc/game-design/buildings/iron-mine/building.yaml`.
Keep the stable ID and speaker IDs across translations. Editor round trips
and translation catalogs remain open in [#177](https://github.com/bwoester/cold-frontier/issues/177)
and [#172](https://github.com/bwoester/cold-frontier/issues/172).
