import { existsSync, globSync, readFileSync, readdirSync } from 'node:fs'
import { JSDOM } from 'jsdom'
import { join, relative, resolve } from 'node:path'
import assert from 'node:assert/strict'

const root = 'dist/site/'
const base = 'https://example.org/cold-frontier/pr/123/'
const read = (path) => readFileSync(root + path, 'utf8')
const documents = new Map()
const links = []
for (const file of ['index.html', ...globSync('docs/**/*.html', { cwd: root })]) {
  const { document } = new JSDOM(read(file), { url: base + file }).window
  documents.set(file, new Set([...document.querySelectorAll('[id]')].map((node) => node.id)))
  for (const node of document.querySelectorAll(
    'a[href], img, script[src], link[rel="stylesheet"]',
  )) {
    const url = new URL(node.href || node.src)
    if (url.hostname === 'example.org') {
      assert(url.href.startsWith(base), file + ' escapes prefix ' + url)
      links.push({
        file,
        path: url.pathname.slice(new URL(base).pathname.length).replace(/(^|\/)$/, '$1index.html'),
        anchor: decodeURIComponent(url.hash.slice(1)),
      })
    }
    const source = url.href.match(
      /^https:\/\/github.com\/bwoester\/cold-frontier\/(?:blob|tree)\/main\/([^#?]+)/,
    )
    if (source && !existsSync('../' + decodeURIComponent(source[1])))
      console.warn(file, 'Missing repository target', source[1])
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
console.log('Checked', documents.size, 'pages and', links.length, 'local references')

for (const name of readdirSync('public')) {
  assert(!existsSync(root + 'storybook/' + name), 'Unexpected app asset: ' + name)
}

const workspace = resolve('..').replaceAll('\\', '/')
for (const path of readdirSync(root, { recursive: true, withFileTypes: true })) {
  assert(!path.name.startsWith('.'), path.name)
  assert(!path.isSymbolicLink(), path.name)
  if (path.isFile()) {
    const file = relative(root, join(path.parentPath, path.name)).replaceAll('\\', '/')
    if (file.startsWith('storybook/')) {
      assert(!read(file).replaceAll('\\', '/').includes(workspace), 'Workspace path in ' + file)
    }
    assert(
      /\.(html|css|js|svg|png|jpe?g|webp|gif|woff2)$/.test(path.name) ||
        file === 'storybook/index.json' ||
        /^storybook\/services\/core\/(docgen|story-docs)\/[\w-]+\.json$/.test(file),
      file,
    )
  }
}
