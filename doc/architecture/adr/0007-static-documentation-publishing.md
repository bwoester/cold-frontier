# ADR 0007 — Static documentation publishing

Status: Accepted  
Date: 2026-12-19  
Last reviewed: 2026-12-29  
Scope: publishing the repository knowledge base on GitHub Pages

## Context

Contributors read and edit the same Markdown on GitHub and in Obsidian.
Published pages need stable heading links, equations, diagrams and navigation
that follows the directory tree. The hub, documentation and Storybook share a
static artifact that must work at different URL prefixes. We want full-text
search without maintaining a search service or a second content hierarchy.

## Decision

Keep the existing Node-based [site build](../../../frontend/site/README.md).
Keep relative repository links in authored Markdown. Render published pages
and local assets within the active site prefix. Retain the current heading
IDs, build-time KaTeX rendering and locally served Mermaid diagrams.

### Directory navigation

Derive the hierarchy from `doc/` at build time. The documentation home
page contains the full tree. Each directory README shows its subtree.
Other articles show only the path to the current page. Ancestors with a
README link to their overview. Directories without one remain collapsible
groups. **All documents** links to the full tree on the home page.
Native links and disclosure controls work without JavaScript. See the
[reader guide](../../../frontend/site/README.md#directory-navigation)
and [PR #299](https://github.com/bwoester/cold-frontier/pull/299).

### Revision-specific source links

Each published page’s Source link and generated links to repository-only
files and directories use the full commit ID of the checkout. This keeps
references aligned with the documentation even as the branch advances.
For pull requests the checkout can be a synthetic merge commit. The build
checks the revision in CI and validates paths and target types against that
commit’s Git tree. Links to the hub and Storybook stay within the current
site prefix. See [issue #156](https://github.com/bwoester/cold-frontier/issues/156)
and [PR #159](https://github.com/bwoester/cold-frontier/pull/159).

### Static search

Both full and documentation-only builds regenerate the Pagefind index from
rendered article titles and text. Navigation, page controls, front matter,
Mermaid source, the hub and Storybook stay out of the index. Replacing the
index on each build removes stale results without rebuilding Storybook
during a documentation-only update. The site serves the index and search UI
locally under the active prefix. Search requires JavaScript. Articles and
directory navigation remain usable without it. See
[issue #157](https://github.com/bwoester/cold-frontier/issues/157) and
[PR #160](https://github.com/bwoester/cold-frontier/pull/160).

Preview deployment and interactive examples remain separate concerns.

## Alternatives

Embedding the full tree on every page makes any branch immediately
available, but total navigation markup grows quadratically with page
count. In the [535-page comparison](https://github.com/bwoester/cold-frontier/issues/297#issuecomment-8165798528),
contextual navigation reduced uncompressed menu markup from 26.66 to
0.46 MB and the complete site from 42.32 to 16.15 MB. Article HTML was
byte-identical. These are build sizes, not estimates of network latency.

Zensical can preserve the routes, heading IDs and revision-specific links.
Its built-in pruning still repeats siblings in wide directories. The
smallest tested variant (20.17 MB overall) required a custom navigation
template and minification. Preserving relative Markdown links and strict
validation still required [staging and access to a version-sensitive link
collector](https://github.com/bwoester/cold-frontier/issues/151#issuecomment-7866557195).
Search exclusions and keyboard behavior would need further work. These
integration costs and a second publishing toolchain outweigh the benefits
of adopting the framework for the current requirements.

## Consequences

For bounded directory depth and label lengths, total navigation markup
grows roughly linearly with document count. Deeply nested overviews still
repeat descendants. Switching branches can require an extra visit to an
overview. [Issue #300](https://github.com/bwoester/cold-frontier/issues/300)
explores optional JavaScript enhancement while retaining the static path.

We own navigation, responsive styling, accessibility and link validation.
Check the expected links and expanded path on every page. Exercise keyboard,
mobile and JavaScript-free navigation under both standard and nested prefixes.
Git tree checks cannot guarantee remote access to a temporary merge commit
or verify fragments on GitHub. Search adds build time and static assets.
Review the allowed search assets when upgrading Pagefind or adding languages.

Revisit the framework choice if maintaining the theme and accessibility
becomes costly, navigation size impairs page loading, or a supported link API
and additional framework features substantially reduce integration work.
