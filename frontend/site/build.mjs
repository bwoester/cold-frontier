import { copyFileSync, globSync, mkdirSync, readFileSync, rmSync, writeFileSync } from 'node:fs'
import { dirname, join, relative } from 'node:path/posix'
import MarkdownIt from 'markdown-it'
import GithubSlugger, { slug } from 'github-slugger'
import { katex } from '@mdit/plugin-katex'

const repo = 'https://github.com/bwoester/cold-frontier'
const docs = '../doc'
const out = 'dist/site'
const pages = globSync('**/*.md', { cwd: docs }).sort()
const route = (file) => file.replace(/(^|\/)README\.md$/, '$1index.md').replace(/\.md$/, '.html')
const read = (file) => readFileSync(file, 'utf8')
const md = new MarkdownIt({ linkify: true }).use(katex, { output: 'mathml' })
const escape = md.utils.escapeHtml

rmSync(process.argv.includes('--clean') ? out : out + '/docs', { recursive: true, force: true })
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

function destination(url, dir) {
  if (/^(?:[a-z]+:|#|\/\/)/i.test(url)) return url
  const [path, hash] = url.split('#')
  const target = join(dir, decodeURIComponent(path))
  if (path.endsWith('.md') && !target.startsWith('../'))
    return route(path) + (hash ? '#' + hash : '')
  if (/\.(svg|png|jpe?g|webp|gif)$/i.test(path) && !target.startsWith('../')) {
    mkdirSync(join(out, 'docs', dirname(target)), { recursive: true })
    copyFileSync(join(docs, target), join(out, 'docs', target))
    return url
  }
  return repo + (path.endsWith('/') ? '/tree/main/' : '/blob/main/') + join('doc', dir, url)
}

const fence = md.renderer.rules.fence
md.renderer.rules.fence = (tokens, i, ...args) =>
  tokens[i].info === 'mermaid'
    ? '<pre class="mermaid">' + escape(tokens[i].content) + '</pre>'
    : fence(tokens, i, ...args)

const entries = pages.map((file) => {
  const source = read(join(docs, file))
  const title = source.match(/^# (.+)$/m)?.[1] || file
  return { file, source, title: escape(title) }
})

for (const { file, source, title } of entries) {
  const dir = dirname(file)
  const root = relative(dir, '.') || '.'
  const front = source.match(/^---\n([\s\S]*?)\n---\n/)
  const body = source.slice(front?.[0].length || 0)
  const tokens = md.parse(wikiLinks(body, dir), {})
  const ids = new GithubSlugger()
  const toc = []
  for (const [i, token] of tokens.entries()) {
    if (token.type === 'heading_open') {
      const heading = tokens[i + 1].children.map((t) => t.content).join('')
      const id = ids.slug(heading)
      token.attrSet('id', id)
      if (token.tag === 'h2' || token.tag === 'h3')
        toc.push(`<a href="#${id}">${escape(heading)}</a>`)
    }
    for (const child of token.children || []) {
      const attr = child.type === 'image' ? 'src' : 'href'
      if (child.attrGet(attr)) child.attrSet(attr, destination(child.attrGet(attr), dir))
    }
  }
  const content = md.renderer.render(tokens, md.options, {})
  const links = entries.map(
    (page) =>
      `<a href="${root}/${route(page.file)}" ${page.file === file ? 'aria-current="page"' : ''}>${page.title}</a>`,
  )
  mkdirSync(join(out, 'docs', dir), { recursive: true })
  writeFileSync(
    join(out, 'docs', route(file)),
    `<!doctype html>
<html lang="en"><head><meta charset="utf-8"><meta name="viewport" content="width=device-width, initial-scale=1">
<title>${title} · Cold Frontier</title><link rel="icon" href="data:,">
<link rel="stylesheet" href="${root}/../site.css">
${content.includes('class="mermaid"') ? `<script src="${root}/mermaid.min.js"></script><script>mermaid.initialize({startOnLoad:true,theme:'neutral',flowchart:{useMaxWidth:false},sequence:{useMaxWidth:false}})</script>` : ''}
</head><body>
<header><nav><a href="${root}/../">← Cold Frontier</a><a href="${root}/">Docs</a>
<a href="${root}/../storybook/">Storybook</a><a href="${repo}/blob/main/doc/${file}">Source ↗</a></nav></header>
<main class="reader"><aside>
<details><summary>All documents</summary>${links.join('\n')}</details>
${toc.length ? `<details open><summary>On this page</summary>${toc.join('\n')}</details>` : ''}
</aside>
<script>if(matchMedia("(max-width:760px)").matches) document.querySelectorAll("details").forEach(d => d.open=false)</script>
<article>${front ? `<small>${escape(front[1].replaceAll('\n', ' · '))}</small>` : ''}${content}
<a href="#">↑ Back to top</a></article></main></body></html>`,
  )
}
console.log('Rendered', pages.length, 'documents')
