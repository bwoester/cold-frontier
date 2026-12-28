import { existsSync, globSync, readFileSync, readdirSync } from 'node:fs'
import { gunzipSync } from 'node:zlib'
import { JSDOM } from 'jsdom'
import { join, relative, resolve } from 'node:path'
import assert from 'node:assert/strict'

import { encodePath, markdownFiles, published, repo, route, sourceURL } from './sources.mjs'

const root = 'dist/site/'
const origin = 'https://site.invalid'
const base = origin + (process.argv[2] || '/cold-frontier/pr/123/')
const read = (path) => readFileSync(root + path, 'utf8')
const documents = new Map()
const links = []
const pages = globSync('docs/**/*.html', { cwd: root }).sort()

const sources = new Map(markdownFiles.map((file) => ['docs/' + route(file), 'doc/' + file]))
assert.deepEqual(pages, [...sources.keys()].sort())
let references = 0

function checkNavigation(document, file) {
  const menu = document.querySelector('.documents nav')
  const target = (link) => decodeURIComponent(link.href.slice(base.length).split('#')[0])
  // Check exact coverage from the source paths, independent of corpus size.
  // A full tree on an ordinary article would include unrelated pages here.
  const expected = new Set(['docs/index.html', file])
  const folders = file.split('/').slice(1, -1)
  let directory = 'docs/'
  for (const folder of folders) {
    directory += folder + '/'
    if (sources.get(directory + 'index.html')?.endsWith('/README.md')) {
      expected.add(directory + 'index.html')
    }
  }
  if (sources.get(file).endsWith('/README.md')) {
    for (const page of pages) if (page.startsWith(directory)) expected.add(page)
  }
  assert.deepEqual([...menu.querySelectorAll('a')].map(target).sort(), [...expected].sort(), file)
  assert.deepEqual([...menu.querySelectorAll('[aria-current="page"]')].map(target), [file])
  assert.equal(menu.querySelectorAll('details[open]').length, folders.length, file)
  for (const group of menu.querySelectorAll('details')) {
    assert.equal(group.open, !!group.querySelector('[aria-current]'), file)
  }
  for (const level of [menu, ...menu.querySelectorAll('div')]) {
    const items = [...level.children]
    if (level === menu) assert.equal(target(items.shift()), 'docs/index.html')
    const label = (item) => (item.querySelector('summary') || item).textContent
    const sorted = items.toSorted(
      (a, b) =>
        Number(b.matches('details')) - Number(a.matches('details')) ||
        label(a).localeCompare(label(b), 'en'),
    )
    assert(
      items.every((item, i) => item === sorted[i]),
      file + ' navigation order',
    )
  }
  assert.deepEqual(
    [...document.querySelectorAll('aside a[href^="#"]')].map((a) => [
      a.className,
      a.getAttribute('href'),
    ]),
    [...document.querySelectorAll('article h2, article h3')].map((h) => [h.localName, '#' + h.id]),
    file,
  )
}

for (const file of ['index.html', ...pages]) {
  const { document } = new JSDOM(read(file), { url: base + encodePath(file) }).window
  if (file !== 'index.html') {
    checkNavigation(document, file)
    assert.equal(
      document.querySelector('[data-pagefind-body]'),
      document.querySelector('article'),
      file,
    )
    const source = document.querySelector('header a[data-source]')
    assert.equal(source?.dataset.source, sources.get(file), file + ' Source')
    assert.equal(source.href, sourceURL(sources.get(file)), file + ' Source')
  }
  documents.set(file, new Set([...document.querySelectorAll('[id]')].map((node) => node.id)))
  for (const node of document.querySelectorAll(
    '[data-source], a[href], img, script[src], link[rel="stylesheet"]',
  )) {
    const url = new URL(node.href || node.src)
    if (url.origin === origin) {
      assert(url.href.startsWith(base), file + ' escapes prefix ' + url)
      const path = decodeURIComponent(url.href.slice(base.length).split(/[?#]/, 1)[0]).replace(
        /(^|\/)$/,
        '$1index.html',
      )
      // Storybook handles its own fragments in the browser.
      const anchor = path === 'storybook/index.html' ? '' : decodeURIComponent(url.hash.slice(1))
      links.push({ file, path, anchor })
    }
    if (node.hasAttribute('data-source')) {
      assert.equal(url.href.split(/[?#]/, 1)[0], sourceURL(node.dataset.source), file + ' → ' + url)
      references++
    } else if (url.href.startsWith(repo + '/')) {
      // Only explicit historical references may bypass checkout validation.
      const path = url.pathname.slice(new URL(repo).pathname.length)
      if (/^\/(blob|tree)\//.test(path))
        assert.match(path, /^\/(blob|tree)\/[a-f0-9]{7,40}(\/|$)/, file + ' → ' + url)
    }
    assert(!published.test(url.href), file + ' → ' + url)
  }
}
for (const { file, path, anchor } of links) {
  if (!existsSync(root + path) || (anchor && !documents.get(path)?.has(anchor))) {
    console.error(file, '→', path, '#' + anchor)
    process.exitCode = 1
  }
}
assert(JSON.parse(read('storybook/index.json')).entries['kolonie-holocard--frosthafen'])
assert(read('storybook/iframe.html').includes('<html'))
console.log(
  `Checked ${documents.size} pages, ${links.length} local references and ${references} source links under ${base}`,
)

for (const name of readdirSync('public')) {
  assert(!existsSync(root + 'storybook/' + name), 'Unexpected app asset: ' + name)
}

const search = 'docs/pagefind/'
const { en } = JSON.parse(read(search + 'pagefind-entry.json')).languages
assert.equal(en.page_count, pages.length)
assert(existsSync(root + search + 'pagefind.' + en.hash + '.pf_meta'))

function pagefindAsset(path) {
  return (
    /^(pagefind(-worker|-highlight)?\.js|pagefind-entry\.json|wasm\.(en|unknown)\.pagefind)$/.test(
      path,
    ) ||
    /^pagefind-(component-|modular-)?ui\.(css|js)$/.test(path) ||
    /^pagefind\.en_[a-f0-9]+\.pf_meta$/.test(path) ||
    /^fragment\/en_[a-f0-9]+\.pf_fragment$/.test(path) ||
    /^index\/en_[a-f0-9]+\.pf_index$/.test(path)
  )
}

const workspace = resolve('..').replaceAll('\\', '/')
for (const path of readdirSync(root, { recursive: true, withFileTypes: true })) {
  assert(!path.name.startsWith('.'), path.name)
  assert(!path.isSymbolicLink(), path.name)
  if (path.isFile()) {
    const file = relative(root, join(path.parentPath, path.name)).replaceAll('\\', '/')
    // Pagefind stores searchable article bodies in gzip-compressed fragments.
    const body = file.endsWith('.pf_fragment')
      ? gunzipSync(readFileSync(root + file)).toString()
      : read(file)
    assert(
      !/drive\.google\.com\/(?:file|drive|open)|docs\.google\.com\/\w+\/d\/|resourcekey=|SYNTHETIC_PRIVATE/i.test(
        body,
      ),
      'Private source material in ' + file,
    )
    for (const marker of [
      'PrivateBuilding',
      'game-design/buildings/',
      'Could a landed colony ship',
      'Its name alone tells us nothing',
    ]) {
      assert(!body.includes(marker), 'Internal building content in ' + file)
    }
    if (file.startsWith(search)) {
      assert(pagefindAsset(file.slice(search.length)), file)
      continue
    }
    if (file.startsWith('storybook/')) {
      assert(!body.replaceAll('\\', '/').includes(workspace), 'Workspace path in ' + file)
    }
    assert(
      /\.(html|css|js|svg|png|jpe?g|webp|gif|woff2)$/.test(path.name) ||
        file === 'storybook/index.json' ||
        /^storybook\/services\/core\/(docgen|story-docs)\/[\w-]+\.json$/.test(file),
      file,
    )
  }
}
