# Review historical IceWars evidence

The [encyclopedia](../../doc/sources/icewars/README.md) is a small
[OKF 0.3](https://github.com/open-knowledge-format/open-knowledge-format/blob/main/SPEC.md)
bundle. Markdown owns the findings. Git records decisions over time.
The register owns capture metadata and the matrix owns coverage. Run
from the repository root with Python 3.10+ and its standard library.

```sh
python3 -B -m unittest discover -s tooling/icewars
python3 -B tooling/icewars/icewars.py validate
python3 -B tooling/icewars/icewars.py report
python3 -B tooling/icewars/icewars.py report --captures | grep -F 'Q4103'
python3 -B tooling/icewars/icewars.py report --captures | grep -F 'Kleines Stahlwerk'
```

The report shows overall and per-group counts of **states**, then capture
detail (tab separated). Each aspect has the same denominator. Its completed
count is `done` plus `irrelevant`. The default lists cited captures after
the totals. With `--captures`, include every index entry. `cited_by` means
that exact witness, with paths relative to the encyclopedia root. `group_documents` suggests what to reread if another
version appears. It can miss relevant topics in unrelated groups.

## Maintain the encyclopedia

Use one entry for one object or independently explainable mechanic.
Keep costs and variants with the object, shared conditions with the
mechanic, assumptions and interactions with the scenario. Put comparisons
in analyses and advice in strategies. A [worked chain](../../doc/sources/icewars/scenarios/iron-and-steel.md)
can connect several objects. A material and a technology can share
a German name and a slug. Use the directory to distinguish them.

1. Choose a folder. The supported pairs are `buildings` / `historical-building`,
   `resources` / `historical-resource`, `research` / `historical-research`,
   `defences` / `historical-defence`, `planet-types` / `historical-planet`,
   `features` / `historical-feature`, `governments` / `historical-government`,
   `genetics` / `historical-genetic`, `artifacts` / `historical-artifact`,
   `ships` / `historical-ship`, `mechanics` / `historical-mechanic`,
   `scenarios` / `historical-scenario`, `analyses` / `historical-analysis`,
   `strategies` / `historical-strategy`, `history` / `historical-history`
   and `lore` / `historical-lore`. Use history for dated developments
   and lore for stories. Give each entry one home. Link across categories
   when a question cuts across them.
2. Use a lowercase ASCII slug with hyphens. Keep the German name in
   `title` and the matching H1, aliases in the prose. Both the frontmatter
   and each claim footnote in a category use `../sources.csv`. The
   [small mine](../../doc/sources/icewars/buildings/kleine-eisenmine.md)
   is a complete example. Use ordinary inline relative Markdown links and
   simple, unique headings. Link in the text where a reference helps.
   State a prerequisite explicitly with a witness. A mention, a derived
   backlink and a category do not establish a dependency.
3. Put `<!-- icewars:links -->` and `<!-- /icewars:links -->` on separate
   lines before the footnotes. In the folder README use the same pair
   with `entries` in place of `links`. Link each category from home and
   give its README a heading, introduction and link home. Keep highlights
   outside the markers. Only the marked sections are regenerated.
4. Run both commands and review the diff. The generator refreshes the
   example, sorts category lists by title
   and path and derives references from links between entries. It excludes
   README lists and its own return links. Validation checks the same result
   without writing. Neither command changes coverage.

```sh
python3 -B tooling/icewars/icewars.py generate
python3 -B tooling/icewars/icewars.py validate
```

[guide.py](guide.py) allows the landing page and the two tables at the root.
Entries live one level down in named categories with their own indexes.
The checker verifies relative paths, the approved
cross-document destinations and simple heading fragments. Use the site
build for rendered anchors and incoming links from the rest of the project.
External HTTPS availability is outside the offline check.

**The steel example.** The four `**Per hour**` lines are the only maintained
operating inputs. Keep each on one line in the existing units and cite
Q3882. [steel.py](steel.py) calculates whole mine counts and equal-output
chains for that revision only. It writes the `calculation` sections in
the scenario and analysis. Validation detects a stale result. The tests
also check the reviewed totals independently after regeneration. If a
new witness differs, record its period separately. Recheck the assumptions
and unit ratios before changing the example.

**Later migrations.** Add a category to `KINDS` in [guide.py](guide.py)
with its first supported entry. Extract an object when an existing claim
establishes a property, function or prerequisite. Leave mere names in context.
Keep the competing readings together as in the
[Wasserwerk](../../doc/sources/icewars/buildings/wasserwerk.md). Link from
the worked case and state which reading the calculation uses. Keep a combined account
when the interaction itself needs explanation. Compare the union of
(source, content, aspect, locator) before and after splitting, check each
qualification and repair incoming links. One citation may support several
claims. The number of footnotes is a poor measure of preservation.

## Resume a review

1. Filter capture detail by group, Q alias or S key. For *Forschung* compare
   Q4103 and Q4922. Inspect `open`, the C key, revision and public replay.
   Find all rows with that C key before counting independent witnesses.
   For an uncited new state use the group's existing documents as leads.
2. Open the corresponding private v1 Q record or match a new capture by
   exact original URL and timestamp. Verify the raw digest. For a Z span
   use the V2 text file named by `text_sha256`. Compare its structure JSON
   by `structure_sha256` and inspect the HTML. Check the whole state for the
   chosen aspect, including qualifiers, captions and footnotes. Record
   what would resolve a contradiction. Never copy article text into Git.
3. Edit the concept that owns the finding, linking related concepts with
   ordinary relative links. Add a new concept only for a distinct question
   under the relevant category. Cite the exact capture. This example
   illustrates a claim under `mechanics/` before generation.

```markdown
---
type: historical-mechanic
title: Forschungsmalus
sources:
  - id: Q4103
    resource: ../sources.csv
    x-cf-aspects: [research, balancing]
---
# Forschungsmalus

The least common third-level predecessor governs the penalty.[^Q4103]

<!-- icewars:links -->
<!-- /icewars:links -->

[^Q4103]: [Q4103](../sources.csv) Z19-22
```

4. Use the same ID in the source, claim and footnote (OKF §5.1). A new
   capture without a v1 alias uses its full S key. Put each footnote on
   its own line. List multiple ranges as `Z3-5, Z11, L58`. The extension
   scopes a citation to aspects, with no review decision. Keep this exact
   frontmatter layout. The checker reads this restricted authoring
   profile. Verify the meaning and bounds of locators
   against private materials. Public checks cover syntax and resolution.
5. Edit only the corresponding C row in `review.csv`. Leave unrelated
   cells alone. Run validation, inspect the report and diff, then commit
   findings and decisions together. For example Q3254 is a one-line
   account of conversion. Its other layouts needed separate checks of
   the bonus qualification and links. A blanket update by title, revision
   or text would overclaim.

### What each aspect asks

- `mechanics` covers rules, timing, interactions and exceptions.
- `buildings` covers structures, requirements, attributes and unlocks.
- `resources` covers quantities, flows, stores and conversion.
- `research` covers technologies, dependencies, progress and effects.
- `planets` covers location, colonization and planetary restrictions.
- `ships` covers units, fleets and transport.
- `combat` covers attacks, war rules and compensation.
- `society` covers player roles, alliances, government and cooperation.
- `balancing` covers relative advantages, scaling and incentives.
- `narrative` covers voice, humour, attribution and fiction.
- `history` covers chronology, revisions, round applicability and changes.

### When work is complete

- `pending` means no recorded assessment. A citation, atlas card, link
  or search hit alone leaves it pending.
- `partial` records work on part of the scope. Leave follow-up questions
  in the concept or issue.
- `done` requires a full review of this state for this aspect with findings
  traced to a cited witness of the state. A documented conflict may stand.
- `irrelevant` requires a reviewed negative finding. Give a concise public
  `irrelevant_reason` covering those aspects. Name individual aspects in
  the reason if their explanations differ.
- `blocked` means an obstacle prevents progress. Record what is needed in
  `blocked_reason`. Remove a reason when its last applicable cell changes.

An all-pending row is pending. Any blocker takes precedence over partial
work. All cells done or irrelevant means complete, including an entirely
irrelevant article. Other combinations are partial. Open work includes
pending, partial and blocked rows. Exclusions have no review row. To add
an aspect, append its name to `ASPECTS` in [review.py](review.py), document
its scope and run `python3 -B tooling/icewars/icewars.py extend` once.
Choose a unique name using only lowercase ASCII letters, as in the
citation list. The fields `content`, `irrelevant_reason` and
`blocked_reason` are reserved. Invalid names stop the command before
either CSV is opened.
Only the new column starts pending. Ordinary import refuses missing columns.

## Import a full snapshot

Keep all four ZIPs outside the checkout. The private working catalog already
includes the atlas register, redirect decisions, V2 hashes and factual
exclusions. Set `CATALOG` to the local path of the **Arbeitskatalog** ZIP
with exactly one `daten/Quellen.csv` (semicolon-delimited UTF-8 with optional
BOM). Use a complete reviewed export of the same format for updates.

```sh
python3 -B tooling/icewars/icewars.py import "$CATALOG"
python3 -B tooling/icewars/icewars.py validate
git diff --stat -- doc/sources/icewars
python3 -B tooling/icewars/icewars.py report --captures
```

The initial command `init-v1 "$CATALOG"` is only for a new empty pair with
the frozen v1.0 catalog dated 2026-12-21. It assigns `q_v1` once. For a
reproduction use a disposable checkout before adding the tables. The
initial review has only pending cells. Keep the Git version for subsequent
imports. Verify an unchanged import with
`git diff --exit-code -- doc/sources/icewars` from a clean checkout.

Every register read checks the original Q-to-S mapping before resolving
claims or merging an update. The SHA-256 in [register.py](register.py)
pins the v1 pairs verified against both private catalogs. Sort nonempty
`q_v1` values lexically and hash UTF-8 lines of `q_v1<TAB>source<LF>`.
New captures have no v1 alias and do not enter this check. On a mismatch,
compare with the frozen catalog and recover the original assignments.
Never recompute the pin from an edited register or a later catalog.

- [register.py](register.py) selects fields explicitly. `index_title`
  preserves the raw index spelling, including damaged characters.
  `title` is the catalog request, `page` the observed title, and `group`
  the resolved name. Preserve the upstream spreadsheet protection apostrophe.
  `captured` is the 14-digit Wayback time. `edited` is the footer display
  without an inferred zone. Empty means unknown. The replay URL retains
  the original request, including historical encoding quirks.
- S and C use the first 20 lowercase hexadecimal digits of SHA-256 over
  NUL-separated UTF-8 fields. S uses original URL then capture time.
  C uses exact group then text and structure hashes. Duplicate S keys and
  colliding C tuples fail closed. Sort rows by key and write UTF-8 with LF.
  Later Q numbers can shift. Resolve a new private Q by URL and time.
- `article` and `redirect-target` qualify unless marked unrelated.
  `index-only` means missing. Other reasons preserve the technical
  classification, including `redirect` for an unresolved redirect.
  A recovered missing file can join a matching state. New combinations
  start pending. Only an exact match reuses existing decisions.
- The importer trusts the upstream technical extraction. Reconcile index
  membership and file hashes privately before accepting an export. Review
  new labels, URLs, reasons and prose for disclosure before committing.
  The allowlist cannot detect every sensitive value inside an allowed field.
- Work from a clean revision with one writer. A missing capture, changed
  association or conflicting metadata stops the import. Compare old and
  new manifests, restore incomplete input, and handle genuine corrections
  in a reviewed change preserving the S/Q mapping and rechecking citations.
  Stage both tables together. Handled replacement failures roll back the
  first file. After interruption restore the last consistent pair from Git
  before rerunning. There is no crash or concurrent writer guarantee.

## What the format buys

The private atlas remains better for full-text search, markup comparison
and cross-article discovery. Ordinary project Markdown already supports
links, diffs and Pages. OKF adds explicit concept kinds and a standard
claim-to-source join. The aspect extension enables a check for unsupported
completion. The report derives reverse navigation without a second list
of edges. README owns the route. An OKF index would collide with it.

The [#178 experiments](https://github.com/bwoester/cold-frontier/issues/178)
found tool-specific lint rewrites and warnings. No optional `okf-schema`
rewrite is needed. The local generator maintains entry links. Duplicate authoring
of IDs and restrictive formatting cost effort. Before expanding, measure
review time on structurally noisy revisions, check citations against
private line ranges automatically and sample independent reviewers'
agreement on negative results. Keep evidence independent of the
[game catalog](../README.md).
