# Project site

The hub links the [knowledge base](../../doc/README.md) and [Storybook](../README.md#storybook).
Markdown stays authoritative. Edit files in `doc/` with ordinary relative links.
Keep the index current and include a textual explanation with diagrams.

## Local review

Run these commands from `frontend/` in a Git checkout with Node 24.

```sh
npm ci
npm run build:site
npm run check:site
npm run preview:site
```

Open the printed URL including `/cold-frontier/`. During editing, run
`npm run build:docs` in another terminal and refresh. This replaces the hub and
docs while keeping the last Storybook build. Run `npm run storybook` for component
development with live updates. Rebuild the whole site before reviewing both together.

Local builds render working files, including uncommitted edits. GitHub links
use the last commit in the checkout and assume `bwoester/cold-frontier`.
Changes appear there only after you commit, push and rebuild. For new pages
and repository targets, `npm run build:docs` warns and lets you preview them
before committing. Their source links may return 404. The full build and
`npm run check:site` require those paths to exist at `HEAD`.

For browser checks install Chromium once with `npx playwright install chromium`
or set `CHROMIUM` to an installed Chrome or Chromium executable.
Run `npm run test:site` or `npm run test:site -- /cold-frontier/pr/123/`.
Each starts a temporary server on port 4190 and saves desktop and mobile captures
in `test-results/site/`. The same output works at any directory prefix with a trailing slash.

Run `npm run test:previews` after the site build to exercise main and two
simulated PRs on one local origin. The test marks copies of the same output
and checks a direct article link, a reloaded Storybook story, its iframe and
the project hub. It refreshes main and one PR while retaining the other.
It also checks 404s after removal and the same URLs after reopening.
It does not publish or test GitHub permissions or build ordering.

## Profile the halo pulse

Use the [manual Chromium probe](profile-pulse.mjs) to isolate the animation
strategy on one built twelve-stock attack story. Run from `frontend/` with
Node 24. The page includes the empire navigation and four colony displays.
Set `CHROMIUM` to an installed browser or install Playwright's Chromium.
Keep other workloads off the machine during capture.

```sh
npm run build-storybook
python3 -m http.server 6006 --bind 127.0.0.1 --directory storybook-static
```

In another terminal compare steady red with the current pulse. Omit
`SCROLL_ONLY=1` to include idle samples.

```sh
SCROLL_ONLY=1 node site/profile-pulse.mjs http://127.0.0.1:6006/
```

Optionally include the inherited animation from the earlier #305 comparison.
The probe loads the historical CSS into the test page alone.

```sh
git show 9ff830d98425dcac865309c7c20c4762cfd591c5:frontend/src/components/protected/ColonyOverview.stories.css > /tmp/pulse-before.css
node site/profile-pulse.mjs http://127.0.0.1:6006/ /tmp/pulse-before.css
TRACE=1 node site/profile-pulse.mjs http://127.0.0.1:6006/ /tmp/pulse-before.css
```

Headless Chromium uses a 390 × 844 viewport and `--disable-gpu`. The same
page, readings, red light and twinkling stars stay mounted. The script rotates
the selected conditions across three runs. **steady** disables the halo animation,
the optional **before** enables the previous inherited CSS animation and **after** runs
the production opacity animation. Each sample settles for one second before
measuring three five-second cycles. Scrolling traverses the available range
and back every 2.5 seconds using `requestAnimationFrame`.

Report the median for each condition and activity. CDP style duration is part
of main-thread task duration. Frame callback counts and p95 gaps describe
scheduling. The separate trace pass counts paint, layer and draw events once
per case. Event availability varies by Chromium version. Neither measurement
establishes physical frame presentation, touch latency, GPU load or battery
cost. Avoid absolute timing thresholds in CI.

## Building encyclopedia

[Regenerate the catalog](../../tooling/README.md) after editing building content.
Open `docs/game-design/building-encyclopedia.html` under the preview prefix
or **Encyclopedia → Buildings** in Storybook. The site pre-renders the same
Vue component into the article before indexing. The raw concepts, drafts
and candidate assets under the building source directory are excluded from
discovery. Public pages must never link to those files for copying.

## Historical evidence

The [IceWars encyclopedia](../../doc/sources/icewars/README.md) renders claim footnotes
as inline register links with passage numbers. The source lists and CSV files stay in Git.
Search includes rendered entries and navigation. The site check
scans output and decompressed Pagefind fragments for private link patterns.
Keep private inputs outside the checkout even during local preview.
[Regenerate the indexes](../../tooling/icewars/README.md#maintain-the-encyclopedia)
before building. At both widths the browser check follows the steel chain,
the disputed prerequisite, specialist advice, the captain's story and Timeline
milestones across categories. The site-screenshots artifact includes both landing page widths.

## Ice mining pilot

Open `docs/game-design/extraction-balancing-scenarios.html#ice-expansion` under the
preview prefix or **Documentation → Economy → Ice expansion** in Storybook.
In the stepwise plan, compare **Ice density** and **Per mine** on day 100.
Delay the second mine and observe how the yield changes. Reset and compare
**Gross extracted** with **Total rate** on day 150. Desktop and mobile
captures are available in the Project site run’s `site-screenshots` artifact.

The article alone loads [the Vue entry](ice.js) before **Worked comparison**.
Keep that heading when editing the [source](../../doc/game-design/extraction-balancing-scenarios.md).
The Markdown comparison stays visible without JavaScript. The site build uses
Vite with only the Vue plugin and no public directory. Storybook is a separate
consumer of [the component](../src/explainers/economy/).

Follow the [explainer conventions](../../doc/README.md#conventions).
This example uses the [earlier proportional curve](../../doc/game-design/continuous-ice-extraction.md)
with a positive floor to illustrate the trade-off between immediate output and
later yield. Run `npm run test:unit -- --run` here to check those effects in
[the mining tests](../src/explainers/economy/__tests__/mining.spec.ts).
When changing the example, compare the default chart with the Markdown rows.

## Directory navigation

Open **Documents** on an article to see its path. Select a directory title
to browse its subtree, or **All documents** to open the full tree on the
documentation home page. On phones the menu opens automatically when you
follow that link. The arrow toggles a group independently of its title.
Directories without a README have a toggle and no overview link.

The build derives the tree from `doc/`. Each README lists its descendants,
with directories first and entries sorted by display title. Other pages
include only their ancestors and the current page. All links and toggles
work without JavaScript.

## Search

Use **Search docs** on any article. Type a term such as `waterworks`, then
Tab to a result and press Enter, or tap the title. Clear returns to the
current article. Search requires JavaScript. The document tree, section
links and article text remain available without it.

Both build commands run Pagefind after rendering. Each build replaces
`dist/site/docs/`, including the entire `pagefind/` directory. After adding,
moving or deleting a page, run `npm run build:docs` and reload the preview.
No separate indexing command, service or CDN is needed.

Pagefind reads rendered articles and uses their display titles. Navigation,
page controls, front matter and Mermaid source are excluded. The bundled UI
locates assets relative to its own script and opens results relative to the
docs root. When upgrading Pagefind, review its generated filenames against
the allowlist in [check.mjs](check.mjs) and run both browser checks above
against one build.

## Publication boundary

Each build contributes only `frontend/dist/site/` plus publication metadata. It contains the hub, rendered Markdown
from `doc/`, referenced images, CSS, Mermaid, the Pagefind index and UI,
and the static Storybook catalogue
including its story index, mock data and bundled component code. Storybook 11
also ships static JSON for Controls and story examples under
`services/core/{docgen,story-docs}/`. These files can contain relative paths,
prop metadata and source snippets. The build excludes the optional component
manifest, project.json and the game's public directory. Review the generated files
as public content before enabling Pages. Never put secrets in examples or docs.

[build.mjs](build.mjs) maps README files to directory indexes, preserves front
matter as visible text and converts the existing Obsidian links and math for browsers.
Use relative Markdown links for Canvas, scenarios, data, code and directories.
The renderer links these and each page’s Source action to the full Git commit.
It keeps rendered documents and images local and resolves links to the published
hub and Storybook relative to the current deployment. Explicit historical
GitHub URLs stay fixed. Mermaid needs JavaScript. Wide diagrams and tables
scroll horizontally. On phones open Storybook's bottom navigation menu to find
the Cold Frontier link.

[sources.mjs](sources.mjs) reads `HEAD` and lists files and directories in
that commit once per process. Actions uses `GITHUB_REPOSITORY` and requires
`GITHUB_SHA` to match the checkout. For a PR this normally means the synthetic
merge commit in the base repository. A dirty `doc/` tree fails in Actions.
Rebuild after switching commits. The checker verifies both prefixes and tests
a temporary Git repository with deliberately broken links. It checks paths
and kinds locally. GitHub access, commit retention and remote fragments
are outside these checks.

## Owner activation and troubleshooting

The [Project site workflow](../../.github/workflows/pages.yml) validates relevant
PRs and main pushes affecting the docs, site, frontend sources, dependencies,
Storybook, Vite or workflow. The Actions run includes a `site-screenshots` artifact.
PRs have read-only repository access and cannot deploy.

1. After approval, select **Settings → Pages → Build and deployment → GitHub Actions**.
   Confirm the repository plan and visibility support Pages and restrict the
   `github-pages` environment to main. Allow the official actions and the pinned JamesIves action after review.
2. Set the Actions repository variable `PUBLISH_PAGES` to `true` when ready to publish.
3. Run **Actions → Project site → Run workflow** on main or wait for the next
   relevant main push. Check the deployment URL, both sections and a story reload.

For a skipped deployment check the variable and branch. For build failures check
the first failing step, Node version and lockfile. [check.mjs](check.mjs) reports
missing pages and fragments. Check filename case and heading changes, then run
[browser.mjs](browser.mjs) via the test command for diagram, control or asset failures.
For a deployment error check Pages source, environment protection and token permissions.
A failed build never reaches deployment. Disabling the variable stops future
deployments and leaves the published site in place.

## PR previews

[Publish project site](../../.github/workflows/publish-site.yml) runs from main
after Project site finishes, on manual dispatch and when a PR closes, merges
or reopens. The existing `PUBLISH_PAGES` switch gates deployments and cleanup.
Keep **GitHub Actions** as the Pages source.
Reserve `gh-pages` for generated files and allow the writer’s `GITHUB_TOKEN`
to create and update it. Check branch rules and action allowlists before rollout.
No PAT, global write permission or force push is required. The branch retains
Git history. Never commit secrets, even temporarily.

Only the individual owner's same-repository PRs to main qualify, including drafts.
Every writer to those branches must be trusted with content served on the same
public origin as main. The publisher requires a successful Project site PR check
for the current head. A separate read-only job without a shared npm cache builds
that exact head for stable source links, including eligible PRs open before rollout.
The ordinary PR check still tests the synthetic merge. Forks and other authors
receive no public preview. The writer processes static files and runs main code.

One concurrency group covers planning through deployment. Pending runs can
coalesce, so each plan checks all eligible heads and the latest successful main
build. Writers run one at a time on fresh runners. JamesIves updates the root
while protecting `/pr/`, or replaces just `pr/N/`. Each directory records its
revision in `revision.json`. A corrupt, incomplete or oversized candidate fails
its own job before writing. Before accepting a preview the writer rechecks
trust, the head SHA and the latest Project site result. A pending or failed
rerun skips that update and preserves the accepted preview. Valid siblings
can still deploy. Main reserves 200 MB, open previews share 750 MB and
the remaining margin accommodates packaging. Review storage as the number
of previews grows.

### Accepted and live revisions

For an open PR, **the latest checked build accepted and stored on `gh-pages`
is the recovery point**. A successful check alone leaves the stored files
unchanged. If A is live and deployment fails after the writer stores B, A
remains live and B remains accepted. If C then fails its check, the next
deployment can serve B, even when another PR triggered the run. The badge
shows B's revision. Recovery needs no separate live revision record or
rollback to A.

A branch push with `GITHUB_TOKEN` does not trigger a Pages build. The workflow
checks out the complete `gh-pages` tip, uploads a Pages artifact and deploys
it explicitly. Just before deployment it checks the tip and PR states again.
Only the deploy job receives Pages write and OIDC permissions. Only after a
successful deployment can the links job add a **Project site preview #N**
check, and only if the deployed revision still matches the trusted PR head.
Its Details link opens `/cold-frontier/pr/N/`. Verify the badge before review.
There are no automated PR comments.

### Closing and reopening

Closing or merging triggers reconciliation immediately, even if the source
branch survives and no build follows. Each run compares stored preview numbers
with open PRs to catch missed events. The writer must confirm **closed** for
the exact PR through the API before mirroring an empty directory into
`pr/N/`. An API failure never authorizes removal. Once cleanup deploys, the
old hub and deep links can return 404. Main and other previews keep their files.

- If the writer sees the PR has reopened, it skips removal.
- If the final state check detects a reopen after removal was stored, it blocks
  the stale deployment. The next run starts from the stored tree without
  that directory. The hub and deep links can then return 404 while checks
  are pending or failing, even if the original removal never went live.
  A fresh successful admission restores the same URLs on deployment, including
  when the head SHA is unchanged.

### Rollout and recovery

After a merge, check the main run and the publisher. On an open PR, follow
the preview check, reload a documentation article and the Frosthafen
**Normalbetrieb** story on a phone, then compare both with main. Verify that
a new commit refreshes the same URL.

Check the last successful **deploy** job and its **bundle** commit to identify
the published revisions. To retry a failed deployment or recover after inactivity,
dispatch **Publish project site** on main. It reconciles eligible updates and
repacks main and open previews even if all old artifacts expired. A run with
no new writes also retries publication from the stored tree.
If a new main build lost its artifact before storage, run **Project site** on
main again. If the storage branch itself is lost, restore the complete branch
from a known good copy before resuming. Open PRs alone cannot rebuild it.

Run `python3 -B -m unittest discover -s .github/pages` from the repository root
with Python 3.11+ for the publisher tests.
