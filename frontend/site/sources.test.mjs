import assert from 'node:assert/strict'
import { execFileSync, spawnSync } from 'node:child_process'
import {
  mkdirSync,
  mkdtempSync,
  readdirSync,
  readFileSync,
  renameSync,
  rmSync,
  symlinkSync,
  writeFileSync,
} from 'node:fs'
import { resolve } from 'node:path'
import test from 'node:test'
import { JSDOM } from 'jsdom'

test('build and validate the checked-out merge tree', (t) => {
  mkdirSync('dist', { recursive: true })
  const root = mkdtempSync('dist/links-')
  t.after(() => rmSync(root, { recursive: true, force: true }))
  const cwd = root + '/frontend'
  const out = cwd + '/dist/site'
  const git = (...args) => execFileSync('git', args, { cwd: root, encoding: 'utf8' }).trim()
  const write = (file, body) => writeFileSync(root + '/' + file, body)
  mkdirSync(root + '/doc/nested', { recursive: true })
  mkdirSync(cwd + '/site', { recursive: true })
  mkdirSync(cwd + '/public')
  mkdirSync(cwd + '/node_modules/mermaid/dist', { recursive: true })
  write('frontend/site/index.html', '')
  write('frontend/site/site.css', '')
  write('frontend/node_modules/mermaid/dist/mermaid.min.js', '')
  write('doc/README.md', '# Home')
  mkdirSync(root + '/doc/sources/icewars/mechanics', { recursive: true })
  write('doc/sources/icewars/sources.csv', 'SYNTHETIC_PRIVATE_SENTINEL')
  write(
    'doc/sources/icewars/mechanics/test.md',
    '---\ntype: historical-mechanic\n---\n# Sample\n\nClaim.[^Q1]\n\n[^Q1]: [Q1](../sources.csv) Z2-5, L7\n',
  )
  mkdirSync(root + '/doc/game-design/buildings/unlisted', { recursive: true })
  write('doc/game-design/buildings/README.md', '# PrivateBuildingIndex')
  write(
    'doc/game-design/buildings/unlisted/unlisted.md',
    '# PrivateBuildingDraft\n![draft](artwork.webp)',
  )
  write('doc/game-design/buildings/unlisted/artwork.webp', 'PrivateBuildingArtwork')
  git('init', '-q')
  git('config', 'user.name', 'Fixture')
  git('config', 'user.email', 'fixture@example.org')
  git('add', 'doc')
  git('commit', '-qm', 'base')
  const base = git('rev-parse', 'HEAD')
  const escaped = 'caf%C3%A9%20%23%25%3F.feature'
  const history = 'https://github.com/example/project/blob/' + base + '/doc/README.md'
  write('doc/nested/café #%?.feature', 'example')
  write('doc/nested/icon #.svg', '<svg/>')
  write(
    'doc/nested/A #%.md',
    `# Page

[dir](../nested) [slash](../nested/) [file](${escaped}?raw=1#L2-L4)
[home](../README.md#home) ![icon](icon%20%23.svg)
[history](${history}) [external](https://example.net/storybook/)
[hub](https://bwoester.github.io/cold-frontier/)
[story](https://bwoester.github.io/cold-frontier/storybook/?path=/story/demo&x=1#test)

\`[literal](missing.feature)\`

~~~
[fenced](missing.md)
~~~
`,
  )
  git('add', 'doc')
  git('commit', '-qm', 'head')
  const head = git('rev-parse', 'HEAD')
  const sha = git('commit-tree', 'HEAD^{tree}', '-p', base, '-p', head, '-m', 'merge')
  git('checkout', '-q', '--detach', sha)
  const env = {
    ...process.env,
    GITHUB_ACTIONS: 'true',
    GITHUB_REPOSITORY: 'example/project',
    GITHUB_SHA: sha,
  }
  function run(script, args = [], overrides = {}, failure) {
    const result = spawnSync(process.execPath, [resolve('site/' + script + '.mjs'), ...args], {
      cwd,
      env: { ...env, ...overrides },
      encoding: 'utf8',
    })
    if (!failure) return assert.equal(result.status, 0, result.stderr)
    assert.notEqual(result.status, 0)
    assert.match(result.stderr, failure)
  }
  run('build', [], { GITHUB_SHA: '' }, /GITHUB_SHA/)
  run('build', [], { GITHUB_SHA: head }, /GITHUB_SHA/)
  run('build', ['--clean'])
  mkdirSync(out + '/storybook')
  writeFileSync(out + '/storybook/index.html', '<html>')
  writeFileSync(out + '/storybook/index.json', '{"entries":{"kolonie-holocard--frosthafen":{}}}')
  writeFileSync(out + '/storybook/iframe.html', '<html>')
  const page = out + '/docs/nested/A #%.html'
  const html = readFileSync(page, 'utf8')
  const claim = readFileSync(out + '/docs/sources/icewars/mechanics/test.html', 'utf8')
  assert(claim.includes('Q1 Z2-5, L7</a>'))
  assert(claim.includes('data-source="doc/sources/icewars/sources.csv"'))
  assert(!claim.includes('[^Q1]'))
  const repo = 'https://github.com/example/project/'
  const file = repo + 'blob/' + sha + '/doc/nested/' + escaped
  const dir = repo + 'tree/' + sha + '/doc/nested'
  for (const prefix of ['/cold-frontier/', '/cold-frontier/pr/123/']) {
    const site = 'https://example.org' + prefix
    const { document } = new JSDOM(html, { url: site + 'docs/nested/A%20%23%25.html' }).window
    const links = Object.fromEntries([...document.links].map((a) => [a.textContent, a.href]))
    assert.equal(links['Source ↗'], repo + 'blob/' + sha + '/doc/nested/A%20%23%25.md')
    assert.equal(links.dir, dir)
    assert.equal(links.slash, dir)
    assert.equal(links.file, file + '?raw=1#L2-L4')
    assert.equal(links.home, site + 'docs/index.html#home')
    assert.equal(document.images[0].src, site + 'docs/nested/icon%20%23.svg')
    assert.equal(links.history, history)
    assert.equal(links.external, 'https://example.net/storybook/')
    assert.equal(links.hub, site)
    assert.equal(links.story, site + 'storybook/?path=/story/demo&x=1#test')
    assert.deepEqual(
      [...document.querySelectorAll('code')].map((c) => c.textContent.trim()),
      ['[literal](missing.feature)', '[fenced](missing.md)'],
    )
    run('check', [prefix])
    for (const bad of [
      file.replace(sha, head),
      file.replace(sha, 'main'),
      file.replace(escaped, 'missing'),
      file.replace('blob/', 'tree/'),
      file.replace('example/project', 'wrong/project'),
    ]) {
      writeFileSync(page, html.replace(file, bad))
      run('check', [prefix], {}, /A #%.html →/)
    }
    writeFileSync(page, html.replace(dir, dir.replace('tree/', 'blob/')))
    run('check', [prefix], {}, /A #%.html →/)
    writeFileSync(page, html.replace('blob/' + sha, 'blob/main'))
    run('check', [prefix], {}, /A #%.html Source/)
    writeFileSync(page, html.replace('../index.html#home', '../missing.html#home'))
    run('check', [prefix], {}, /missing.html/)
    writeFileSync(page, html)
  }
  const local = { GITHUB_ACTIONS: 'false' }
  const fragments = () => readdirSync(out + '/docs/pagefind/fragment')
  const original = fragments()
  writeFileSync(out + '/docs/pagefind/unexpected.js', '')
  run('check', [], {}, /unexpected.js/)
  write('doc/nested/search.md', '# Temporary article')
  run('build', [], local)
  assert.equal(fragments().length, original.length + 1)
  function menu(path) {
    const html = readFileSync(out + '/docs/' + path, 'utf8')
    return new JSDOM(html).window.document.querySelector('.documents nav')
  }
  const temporary = (home) =>
    [...home.querySelectorAll('a')]
      .filter((a) => a.textContent === 'Temporary article')
      .map((a) => a.getAttribute('href'))
  assert.deepEqual(temporary(menu('index.html')), ['./nested/search.html'])
  assert.doesNotMatch(menu('nested/A #%.html').textContent, /Temporary article/)
  renameSync(root + '/doc/nested/search.md', root + '/doc/sources/moved.md')
  run('build', [], local)
  assert.equal(fragments().length, original.length + 1)
  assert(!readdirSync(out + '/docs/nested').includes('search.html'))
  assert.deepEqual(temporary(menu('index.html')), ['./sources/moved.html'])
  assert.equal(
    menu('sources/moved.html').querySelector('[aria-current]').textContent,
    'Temporary article',
  )
  rmSync(root + '/doc/sources/moved.md')
  run('build', [], local)
  assert.deepEqual(temporary(menu('index.html')), [])
  assert.deepEqual(fragments(), original)
  run('check', [], local) // Storybook survived the rebuilds.

  assert.deepEqual(readdirSync(out + '/docs').sort(), [
    'index.html',
    'mermaid.min.js',
    'nested',
    'pagefind',
    'sources',
  ])
  write('doc/leak.md', '![draft](game-design/buildings/unlisted/artwork.webp)')
  run('build', [], local, /Private building source/)
  rmSync(root + '/doc/leak.md')
  symlinkSync('game-design/buildings/unlisted/unlisted.md', root + '/doc/alias.md')
  run('build', [], local, /Private building source/)
  rmSync(root + '/doc/alias.md')

  write('doc/draft.md', '[draft](draft.canvas)')
  write('doc/draft.canvas', '{}')
  run('build', [], local)
  run('check', [], local, /Missing or unsupported target/)
  run('build', ['--clean'], local, /Missing or unsupported target/)
  run('build', [], {}, /Uncommitted documentation/)
})
