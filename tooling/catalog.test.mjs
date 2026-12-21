import assert from 'node:assert/strict'
import { cpSync, mkdtempSync, readFileSync, renameSync, rmSync, writeFileSync } from 'node:fs'
import { tmpdir } from 'node:os'
import { join } from 'node:path'
import test from 'node:test'
import { compile, run } from './catalog.mjs'

const source = join(import.meta.dirname, '../doc/game-design')
const read = (file) => readFileSync(file, 'utf8')

// Target the two editable iron lines independently of their current quantities.
const cost = /(?<=^    )iron: .+$/m
const rate = /(?<=^  )iron: .+$/m

function fixture(t) {
  const temp = mkdtempSync(join(tmpdir(), 'buildings-'))
  t.after(() => rmSync(temp, { recursive: true, force: true }))
  const root = join(temp, 'game-design')
  for (const name of [
    'buildings',
    'catalog.yaml',
    'economy.md',
    'icewars-references.md',
    '../architecture/adr/0006-mining-energy.md',
    '../sources/icewars-buildings.md',
  ]) {
    cpSync(join(source, name), join(root, name), { recursive: true })
  }
  const dir = join(root, 'buildings/iron-mine')
  const file = join(dir, 'building.yaml')
  const original = read(file)
  const out = join(root, 'out')
  const warnings = []
  return {
    dir,
    file,
    original,
    out,
    warnings,
    select: (ids) => writeFileSync(join(root, 'catalog.yaml'), 'buildings: [' + ids + ']'),
    edit: (from, to) => {
      assert(from instanceof RegExp ? from.test(original) : original.includes(from), String(from))
      writeFileSync(file, original.replace(from, to))
    },
    compile: (id) => compile(root, id, (message) => warnings.push(message)),
    run: (command) => run(command, root, out),
  }
}

test('explicit selection, independent review status and clean regeneration', (t) => {
  const f = fixture(t)
  const concept = join(f.dir, 'iron-mine.md')
  writeFileSync(concept, read(concept).replace('type: building', 'type: building\nstatus: draft'))
  const { playable, players } = f.compile()
  assert.deepEqual(Object.keys(playable), ['IRON_MINE'])
  assert.deepEqual(
    players.map((p) => p.id),
    ['iron-mine'],
  )
  assert(!JSON.stringify(players).includes('historical inventory'))
  assert(!JSON.stringify(playable).includes('speaker'))
  f.run('generate')
  f.run('check')
  f.select('')
  assert.deepEqual(f.compile('iron-mine'), { playable: {}, players: [] })
  assert.throws(() => f.run('check'), /stale/)
  f.run('generate')
  assert.deepEqual(JSON.parse(read(join(f.out, 'playable.json'))), {})
  assert.deepEqual(JSON.parse(read(join(f.out, 'players.json'))), [])
  f.select('founding-habitat')
  assert.throws(() => f.compile(), /founding-habitat.*building.yaml.*regular file/)
  f.select('unknown')
  assert.throws(() => f.compile(), /catalog.yaml.*unknown building 'unknown'/)
  f.select('iron-mine, iron-mine')
  assert.throws(() => f.compile(), /catalog.yaml.*duplicate ID 'iron-mine'/)
})

test('slug, filename, stable identity and duplicate definitions', (t) => {
  const f = fixture(t)
  f.edit('id: iron-mine', 'id: another')
  assert.throws(() => f.compile(), /id.*match directory/)
  writeFileSync(f.file, f.original)
  cpSync(f.file, join(f.dir, '../founding-habitat/building.yaml'))
  assert.throws(() => f.compile(), /duplicate 'iron-mine'/)
  renameSync(join(f.dir, 'iron-mine.md'), join(f.dir, 'wrong.md'))
  assert.throws(() => f.compile(), /iron-mine.md.*regular file/)
})

test('rejected edits preserve both last good outputs, unlisted mistakes are advisory', (t) => {
  const f = fixture(t)
  f.run('generate')
  const snapshot = () => ['players', 'playable'].map((name) => read(join(f.out, name + '.json')))
  const before = snapshot()
  for (const [from, to, reason] of [
    [cost, 'iron: -1', /planetResources\/iron.*>= 0/],
    [cost, 'iron: null', /iron.*integer/],
    [cost, 'iron: 1.5', /iron.*integer/],
    [cost, 'iron: 9007199254740992', /iron.*<=/],
    [cost, 'unknown: 1', /unknown/],
    [cost, 'iron: 1\n    iron: 2', /unique/],
    [rate, 'iron: [', /flow sequence/i],
    ['baseGameSeconds: 2', 'baseGameSeconds: 0', /baseGameSeconds.*>= 1/],
    ['population: 1', '', /required property 'population'/],
    ['energy: 3600', 'credits: 1', /credits/],
    ['productionPerGameHour', 'productionPerDay', /productionPerDay/],
    ['storageCapacity: {}', 'storageCapacity: {iron: 5}', /storageCapacity.*iron/],
    ['storageCapacity: {}', '', /required property 'storageCapacity'/],
    ['presentation:', 'energyPerWork: 1\npresentation:', /energyPerWork/],
    [
      'presentation:',
      'prerequisites: [founding-habitat]\npresentation:',
      /prerequisites\/0.*not selected/,
    ],
    ['presentation:', 'prerequisites: [iron-mine]\npresentation:', /cannot enforce/],
    ['quentin-quibble', 'unknown', /comments\/1\/speaker/],
    ['dialogue:', 'privateNotes: secret\n  dialogue:', /privateNotes/],
  ]) {
    f.edit(from, to)
    assert.throws(
      () => f.run('generate'),
      (error) => {
        assert.match(error.message, /iron-mine.*building.yaml/)
        assert.match(error.message, reason)
        return true
      },
    )
    assert.deepEqual(snapshot(), before)
  }
  f.select('')
  assert.deepEqual(f.compile().players, [])
  assert(f.warnings.some((w) => w.includes('privateNotes')))
  assert.throws(() => f.compile('iron-mine'), /privateNotes/)
})

test('edited rates reach both outputs, explicit zero and optional content are preserved', (t) => {
  const f = fixture(t)
  f.edit(rate, 'iron: 4173')
  f.run('generate')
  const first = read(join(f.out, 'players.json'))
  f.run('generate')
  assert.equal(first, read(join(f.out, 'players.json')))
  assert.equal(JSON.parse(first)[0].productionPerGameHour.iron, 4173)
  assert.equal(
    JSON.parse(read(join(f.out, 'playable.json'))).IRON_MINE.productionPerHour.planetResources
      .amounts.IRON,
    4173,
  )
  f.edit(cost, 'iron: 0')
  assert.equal(f.compile().playable.IRON_MINE.costs.planetResources.amounts.IRON, 0)
  writeFileSync(f.file, f.original.split('  comments:')[0])
  assert.equal(f.compile().players[0].comments, undefined)
  writeFileSync(join(f.dir, 'iron-mine.md'), '---\ntype: building\n---\n![art](missing.webp)')
  writeFileSync(join(f.dir, 'artwork.webp'), '')
  assert(f.compile().playable.IRON_MINE)
  assert(f.warnings.some((w) => w.includes('missing.webp')))
  assert(f.warnings.some((w) => w.includes('invalid WebP')))
})

test('read-only dialogue review preserves comments, order and a one-line translation diff', (t) => {
  const f = fixture(t)
  f.edit('Understood.', 'Verstanden. # review')
  const text = read(f.file)
  const { players, playable } = f.compile()
  assert.deepEqual(
    players[0].dialogue.map((line) => line.speaker),
    ['arminius-von-bolt', 'elara-vex', 'arminius-von-bolt'],
  )
  assert.equal(players[0].dialogue[2].text, 'Verstanden.')
  assert.equal(read(f.file), text)
  assert.equal(text.split('\n').filter((line, i) => line !== f.original.split('\n')[i]).length, 1)
  writeFileSync(f.file, f.original)
  assert.deepEqual(f.compile().playable, playable)
})
