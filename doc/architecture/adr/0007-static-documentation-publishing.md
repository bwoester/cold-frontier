# ADR 0007 — Static documentation publishing

Status: Accepted  
Date: 2026-12-19  
Scope: publishing the repository knowledge base on GitHub Pages

## Context

Contributors read and edit the same Markdown on GitHub and in Obsidian.
Published pages need stable heading links, equations, diagrams and navigation
that follows the directory tree. The hub, documentation and Storybook share a
static artifact that must work at different URL prefixes. We want full-text
search without maintaining a search service or a second content hierarchy.

## Decision

Keep the existing Node-based [site build](../../../frontend/site/README.md).
Derive navigation from the Markdown files and directories under `doc/` as
implemented in [PR #155](https://github.com/bwoester/cold-frontier/pull/155).
Keep relative repository links in authored Markdown. Render published pages
and local assets within the active site prefix. Retain the current heading
IDs, build-time KaTeX rendering and locally served Mermaid diagrams.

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

The [comparison](https://github.com/bwoester/cold-frontier/issues/151#issuecomment-7866090824)
showed that Zensical could provide navigation, a theme and search while
preserving existing heading IDs. It would add a Python toolchain alongside
Node. Replacing relative repository links with fixed GitHub URLs would
weaken branch-local reading and require ongoing edits for revision accuracy.

The [staging experiment](https://github.com/bwoester/cold-frontier/issues/151#issuecomment-7866557195)
preserved relative links and passed strict validation. It still required a
temporary copy, a source template and version-sensitive access to Zensical's
link collector. For the features we need today, that integration offers
little maintenance benefit over the working renderer and a standalone index.

## Consequences

We own navigation, responsive styling, accessibility and link validation.
Git tree checks cannot guarantee remote access to a temporary merge commit
or verify fragments on GitHub. Repeated navigation increases total output
as the corpus grows. Search adds build time and static assets. Keep browser
and artifact checks for both standard and nested prefixes. Review the
allowed search assets when upgrading Pagefind or adding languages.

Revisit the framework choice if maintaining the theme and accessibility
becomes costly, navigation size impairs page loading, or a supported link API
and additional framework features substantially reduce integration work.
