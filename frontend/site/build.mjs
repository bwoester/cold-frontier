import { copyFileSync, mkdirSync, readFileSync, realpathSync, rmSync, writeFileSync } from 'node:fs'
import { basename, dirname, join, relative } from 'node:path/posix'
import { build } from 'vite'
import vue from '@vitejs/plugin-vue'
import * as pagefind from 'pagefind'
import MarkdownIt from 'markdown-it'
import GithubSlugger, { slug } from 'github-slugger'
import { katex } from '@mdit/plugin-katex'

import {
  buildingSource,
  encodePath,
  isDirectory,
  markdownFiles,
  published,
  route,
  sourceURL,
} from './sources.mjs'

const preview = !process.argv.includes('--clean')
const docs = '../doc'
const out = 'dist/site'
const read = (file) => readFileSync(file, 'utf8')
const md = new MarkdownIt({ linkify: true }).use(katex, { output: 'mathml' })
const escape = md.utils.escapeHtml

rmSync(preview ? out + '/docs' : out, { recursive: true, force: true })
mkdirSync(out + '/docs', { recursive: true })
for (const name of ['index.html', 'site.css']) copyFileSync('site/' + name, out + '/' + name)
copyFileSync('node_modules/mermaid/dist/mermaid.min.js', out + '/docs/mermaid.min.js')

// Resolve vault-root and sibling references without changing the source files.
function wikiLinks(text, dir) {
  return text.replace(
    /\[\[([^#|\]]+)(?:#([^|\]]+))?(?:\|([^\]]+))?\]\]/g,
    (_, name, heading, label) => {
      const file = name.includes('/') ? relative(dir, name) : name
      return (
        '[' +
        (label || heading || name) +
        '](' +
        file +
        '.md' +
        (heading ? '#' + slug(heading) : '') +
        ')'
      )
    },
  )
}

// Markdown-it has no footnotes by default. Show the encyclopedia's validated locators
// at each claim, retaining the normal commit-pinned link to the public register.
function icewarsClaims(text) {
  const notes = new Map()
  const body = text.replace(
    /^\[\^(\w+)\]: \[\1\]\((\.\.\/sources\.csv)\) (.+)$/gm,
    (_, id, register, location) => {
      notes.set(id, ' [' + id + ' ' + location + '](' + register + ')')
      return ''
    },
  )
  return body.replace(/\[\^(\w+)\]/g, (_, id) => {
    if (!notes.has(id)) throw new Error('Missing IceWars evidence for ' + id)
    return notes.get(id)
  })
}

// Check the resolved file as well, including links through another directory.
function publicFile(path) {
  const file = join(docs, path)
  if (buildingSource(relative(docs, realpathSync(file)))) {
    throw new Error('Private building source: ' + path)
  }
  return file
}

function destination(url, dir, token) {
  const path = url.split(/[?#]/, 1)[0]
  const suffix = url.slice(path.length)
  const site = path.match(published)
  if (site) return (relative(dir, '.') || '.') + '/../' + (site[1] ? 'storybook/' : '') + suffix
  if (/^(?:[a-z][\w+.-]*:|[?#]|\/\/)/i.test(url)) return url

  const target = join(dir, decodeURIComponent(path))
  const source = join('doc', target).replace(/\/$/, '')
  if (buildingSource(relative('doc', source))) throw new Error('Private building source: ' + target)
  if (source.startsWith('doc/') && !isDirectory(source)) {
    if (target.endsWith('.md')) return encodePath(relative(dir, route(target))) + suffix
    if (/\.(svg|png|jpe?g|webp|gif)$/i.test(target)) {
      mkdirSync(join(out, 'docs', dirname(target)), { recursive: true })
      copyFileSync(publicFile(target), join(out, 'docs', target))
      return url
    }
  }
  token.attrSet('data-source', source)
  return sourceURL(source, preview) + suffix
}

const fence = md.renderer.rules.fence
md.renderer.rules.fence = (tokens, i, ...args) =>
  tokens[i].info === 'mermaid'
    ? '<pre class="mermaid" data-pagefind-ignore>' + escape(tokens[i].content) + '</pre>'
    : fence(tokens, i, ...args)

function directory(title) {
  return { title, groups: new Map(), pages: [] }
}
const tree = directory('doc')
const entries = markdownFiles.map((file) => {
  const dir = dirname(file)
  const source = read(publicFile(file))
  const front = source.match(/^---\n([\s\S]*?)\n---\n/)
  const history = file.startsWith('sources/icewars/')
  let article = source.slice(front?.[0].length || 0)
  if (history) {
    // Drop only the generator delimiters. Markdown-it otherwise displays them as text.
    article = article.replace(/^<!-- \/?icewars:(entries|links|calculation) -->$/gm, '')
    if (front) article = icewarsClaims(article)
  }
  const tokens = md.parse(wikiLinks(article, dir), {})
  const h1 = tokens.findIndex((t) => t.type === 'heading_open' && t.tag === 'h1')
  const overview = basename(file) === 'README.md'
  const fallback = overview ? basename(join(docs, dir)) : basename(file)
  const title = h1 < 0 ? fallback : headingText(tokens[h1 + 1])
  // Source lists already appear next to the claims. Keep the full YAML in Git.
  const page = { file, title, tokens, front: history ? null : front, ancestors: [] }

  let group = tree
  for (const name of file.split('/').slice(0, -1)) {
    if (!group.groups.has(name)) group.groups.set(name, directory(name))
    group = group.groups.get(name)
    page.ancestors.push(group)
  }
  if (overview) {
    group.overview = page
    group.title = title
  } else group.pages.push(page)
  return page
})

function headingText(token) {
  return token.children.map((t) => t.content).join('')
}

const byTitle = (a, b) => a.title.localeCompare(b.title, 'en')
function navigation(current, root) {
  function link(page, label = page.title, fragment = '') {
    const active = page === current ? ' aria-current="page"' : ''
    return `<a href="${root}/${encodePath(route(page.file))}${fragment}"${active}>${escape(label)}</a>`
  }

  function branch(group, content, open = false) {
    const label = group.overview ? link(group.overview) : escape(group.title)
    return `<details${open ? ' open' : ''}><summary>${label}</summary><div>${content}</div></details>`
  }

  function children(group) {
    const groups = [...group.groups.values()].sort(byTitle)
    return [
      ...groups.map((child) => branch(child, children(child))),
      ...group.pages.toSorted(byTitle).map((page) => link(page)),
    ].join('\n')
  }

  // List each document once per ancestor overview. Ordinary articles need
  // only their own path, regardless of how many siblings they have.
  if (current === tree.overview) return link(current) + children(tree)
  const parent = current.ancestors.at(-1)
  let path = parent?.overview === current ? children(parent) : link(current)
  for (const group of current.ancestors.toReversed()) path = branch(group, path, true)
  return link(tree.overview, 'All documents', '#docs:tree') + path
}

for (const page of entries) {
  const { file, title, front, tokens } = page
  const dir = dirname(file)
  const root = relative(dir, '.') || '.'
  const ids = new GithubSlugger()
  const toc = []
  for (const [i, token] of tokens.entries()) {
    if (token.type === 'heading_open') {
      const heading = headingText(tokens[i + 1])
      const id = ids.slug(heading)
      token.attrSet('id', id)
      if (token.tag === 'h2' || token.tag === 'h3')
        toc.push(`<a class="${token.tag}" href="#${id}">${escape(heading)}</a>`)
    }
    for (const child of token.children || []) {
      const attr = child.type === 'image' ? 'src' : 'href'
      if (child.attrGet(attr)) child.attrSet(attr, destination(child.attrGet(attr), dir, child))
    }
  }
  const ice = file === 'game-design/extraction-balancing-scenarios.md'
  let content = md.renderer.render(tokens, md.options, {})
  const encyclopedia = file === 'game-design/building-encyclopedia.md'
  if (encyclopedia) {
    // Pre-render the same component as Storybook for Pagefind and readers without JS.
    // Only its stylesheet goes into the public tree alongside the rendered HTML.
    await build({
      configFile: false,
      publicDir: false,
      plugins: [vue()],
      build: {
        ssr: 'site/buildings.js',
        ssrEmitAssets: true,
        outDir: 'dist/encyclopedia',
        rollupOptions: { output: { assetFileNames: 'buildings[extname]' } },
      },
    })
    const { renderBuildings } = await import('../dist/encyclopedia/buildings.js')
    copyFileSync('dist/encyclopedia/buildings.css', out + '/docs/buildings.css')
    for (const entry of await renderBuildings()) {
      toc.push(`<a class="h2" href="#${entry.id}">${escape(entry.title)}</a>`)
      content += entry.html
    }
  }
  if (ice) {
    // Only the expansion article loads Vue in the browser. Keep the game entry, plugins and public assets out.
    await build({
      configFile: false,
      publicDir: false,
      plugins: [vue()],
      build: {
        outDir: out + '/docs/ice',
        rollupOptions: {
          input: 'site/ice.js',
          output: { entryFileNames: 'ice.js', assetFileNames: '[name][extname]' },
        },
      },
    })

    const marker = '<h3 id="worked-comparison">'
    if (!content.includes(marker)) throw new Error('Missing worked comparison in ' + file)
    content = content.replace(
      marker,
      '<div id="ice-expansion" data-pagefind-ignore></div>' + marker,
    )
  }
  mkdirSync(join(out, 'docs', dir), { recursive: true })
  writeFileSync(
    join(out, 'docs', route(file)),
    `<!doctype html>
<html lang="en"><head><meta charset="utf-8"><meta name="viewport" content="width=device-width, initial-scale=1">
<title>${escape(title)} · Cold Frontier</title><link rel="icon" href="data:,">
<link rel="stylesheet" href="${root}/pagefind/pagefind-ui.css">
<link rel="stylesheet" href="${root}/../site.css">
${encyclopedia ? `<link rel="stylesheet" href="${root}/buildings.css">` : ''}
${ice ? `<link rel="stylesheet" href="${root}/ice/ice.css"><script type="module" src="${root}/ice/ice.js"></script>` : ''}
<script defer src="${root}/pagefind/pagefind-ui.js"></script>
${content.includes('class="mermaid"') ? `<script src="${root}/mermaid.min.js"></script><script>mermaid.initialize({startOnLoad:true,theme:'neutral',flowchart:{useMaxWidth:false},sequence:{useMaxWidth:false}})</script>` : ''}
</head><body>
<header><nav><a href="${root}/../">← Cold Frontier</a><a href="${root}/">Docs</a>
<a href="${root}/../storybook/">Storybook</a><a data-source="doc/${escape(file)}" href="${sourceURL('doc/' + file, preview)}">Source ↗</a></nav></header>
<div data-pagefind-ui aria-live="polite"></div>
<main class="reader"><aside>
<details open class="documents" id="docs:tree"><summary>${page === tree.overview ? 'All documents' : 'Documents'}</summary><nav aria-label="Documents">${navigation(page, root)}</nav></details>
${toc.length ? `<details open><summary>On this page</summary>${toc.join('\n')}</details>` : ''}
</aside>
<script>
addEventListener('DOMContentLoaded', () => new PagefindUI({
  baseUrl: new URL('${root}/', location.href).pathname,
  showImages: false,
  translations: { placeholder: 'Search docs' }
}))
const menu = document.querySelector('.documents')
if (matchMedia('(max-width:760px)').matches)
  document.querySelectorAll('aside > details').forEach(d => d.open = d === menu && location.hash === '#docs:tree')
menu.addEventListener('toggle', () => {
  if (!menu.open) return
  const current = menu.querySelector('[aria-current]')
  if (current.offsetTop + current.offsetHeight > menu.clientHeight)
    menu.scrollTop = current.offsetTop + current.offsetHeight - menu.clientHeight
})
</script>
<article data-pagefind-body data-pagefind-meta="title:${escape(title)}">${front ? `<small data-pagefind-ignore>${escape(front[1].replaceAll('\n', ' · '))}</small>` : ''}${content}
<a data-pagefind-ignore href="#">↑ Back to top</a></article></main></body></html>`,
  )
}
console.log('Rendered', markdownFiles.length, 'documents')

// Keep the entire search bundle within the directory replaced by each rebuild.
function checked(result) {
  if (result.errors.length) throw new Error(result.errors.join('\n'))
  return result
}
const { index } = checked(await pagefind.createIndex())
const { page_count } = checked(await index.addDirectory({ path: out + '/docs' }))
checked(await index.writeFiles({ outputPath: out + '/docs/pagefind' }))
await pagefind.close()
console.log('Indexed', page_count, 'documents')
