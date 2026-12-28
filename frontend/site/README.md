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
It does not publish or test GitHub permissions, build ordering or retention.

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

Only `frontend/dist/site/` is deployed. It contains the hub, rendered Markdown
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
   `github-pages` environment to main. Allow the official actions in the workflow.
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

[Publish project site](../../.github/workflows/publish-site.yml) runs on main after
Project site completes, daily at 03:37 UTC and on manual dispatch. The same
`PUBLISH_PAGES` switch gates both main and previews. After merging, check the
first **Project site** main run, then **Publish project site**. For a manual
retry, run the publisher on main. If no checked main archive exists, run
Project site on main first.

Only open PRs targeting main from this repository and authored by its individual
owner qualify, including drafts. The current head must have passed the relevant
Project site PR workflow. Writers to these branches must be trusted to serve
active content under the same public origin as main. Preview builds use the
head SHA for source links and run with read-only permissions on separate
runners without a shared npm cache. The normal PR check still tests the merge.
Forks and other authors get no public preview. Never put secrets in site output.

One serialized publisher reconciles all slots even if pending events coalesce.
It takes checked main artifacts in increasing workflow run order and rechecks
open PR heads before accepting their files. The assembly job runs main code
and treats archives as data. Only the deploy job receives Pages and OIDC
permissions. The links job creates a **Project site preview #N** check on the
published commit. Its Details link opens `/cold-frontier/pr/N/`. No comments
are sent. A failed build leaves the last successful version at that URL.
Check the revision badge before reviewing.

Reserve the orphan branch `pages-snapshots` for Actions. Allow the publisher
to create and replace it with a lease. It stores one ZIP per retained site
and a manifest. Never use it as the Pages source. Each replacement drops
the previous snapshot from reachable history. GitHub controls garbage
collection. The publisher limits each archive to 95 MB and the combined
uncompressed input to 950 MB. Inspect the Actions log and retained previews
if either limit is reached. A bundle saved before a failed deployment is
retried by manual dispatch or daily reconciliation.

Closing or merging retains every deep link by default. After owner review,
set `CLEANUP_PR_PREVIEWS=true` to remove only closed slots at least seven
days past closure on the next reconciliation. This includes previously
closed PRs. Their old URLs then return 404. Reopening before expiry keeps
the current files. After expiry the next successful eligible build recreates
the same path. Unset the variable to suspend removal.

Run `python3 -B -m unittest discover -s .github/pages` from the repository
root with Python 3.11+ to check snapshot storage, selection and cleanup.
