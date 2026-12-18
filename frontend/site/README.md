# Project site

The hub links the [knowledge base](../../doc/README.md) and [Storybook](../README.md#storybook).
Markdown stays authoritative. Edit files in `doc/` with ordinary relative links.
Keep the index current and include a textual explanation with diagrams.

## Local review

Run these commands from `frontend/` with Node 24.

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

For browser checks install Chromium once with `npx playwright install chromium`
or set `CHROMIUM` to an installed Chrome or Chromium executable.
Run `npm run test:site` or `npm run test:site -- /cold-frontier/pr/123/`.
Each starts a temporary server on port 4190 and saves desktop and mobile captures
in `test-results/site/`. The same output works at any directory prefix with a trailing slash.

## Publication boundary

Only `frontend/dist/site/` is deployed. It contains the hub, rendered Markdown
from `doc/`, referenced images, CSS, Mermaid and the static Storybook catalogue
including its story index, mock data and bundled component code. Storybook 11
also ships static JSON for Controls and story examples under
`services/core/{docgen,story-docs}/`. These files can contain relative paths,
prop metadata and source snippets. The build excludes the optional component
manifest, project.json and the game's public directory. Review the generated files
as public content before enabling Pages. Never put secrets in examples or docs.

[build.mjs](build.mjs) maps README files to directory indexes, preserves front
matter as visible text and converts the existing Obsidian links and math for browsers.
Canvas, scenario, data and code links open the source on GitHub main and may
require repository access. Mermaid needs JavaScript. Wide diagrams and tables
scroll horizontally. On phones open Storybook's bottom navigation menu to find
the Cold Frontier link.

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

Pages replaces the entire site on each deployment. Before enabling #147, serialize
publication across all writers and assemble main and all retained preview directories
from durable, trusted build outputs into one artifact. Updating main alone would
otherwise remove previews.
