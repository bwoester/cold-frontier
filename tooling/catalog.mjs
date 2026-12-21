import fs, {
  copyFileSync,
  existsSync,
  lstatSync,
  mkdirSync,
  mkdtempSync,
  readFileSync,
  readdirSync,
  rmSync,
} from 'node:fs'
import { join, resolve } from 'node:path'
import Ajv from 'ajv'
import { parseDocument } from 'yaml'
import schema from './building.schema.json' with { type: 'json' }

const ajv = new Ajv({ allErrors: true, ownProperties: true })
const building = ajv.compile(schema)
const slug = ajv.compile(schema.properties.id)
const selection = ajv.compile({
  type: 'object',
  required: ['buildings'],
  additionalProperties: false,
  properties: { buildings: { type: 'array', uniqueItems: true, items: schema.properties.id } },
})

function fail(file, field, reason) {
  throw new Error(`${file} ${field}: ${reason}`)
}

function read(file) {
  if (!lstatSync(file, { throwIfNoEntry: false })?.isFile())
    fail(file, '/', 'expected a regular file')
  return readFileSync(file, 'utf8')
}

function yaml(file, text = read(file)) {
  const doc = parseDocument(text)
  const problem = doc.errors[0] ?? doc.warnings[0]
  if (problem) fail(file, '/', problem.message)
  try {
    return doc.toJS({ maxAliasCount: 0 })
  } catch (error) {
    fail(file, '/', error.message)
  }
}

function validate(check, value, file) {
  if (check(value)) return
  const messages = check.errors.map(({ instancePath, params, message, keyword }) => {
    const path = instancePath || '/'
    if (keyword === 'additionalProperties')
      return `${path} unsupported property or resource '${params.additionalProperty}'`
    if (keyword === 'uniqueItems') return `${path} duplicate ID '${value.buildings[params.i]}'`
    return `${path} ${message}`
  })
  fail(file, '', messages.join(', '))
}

function concept(dir, id, warn) {
  if (!slug(id)) fail(dir, '/id', 'use an English kebab-case directory name')
  const file = join(dir, id + '.md')
  const text = read(file)
  const front = text.match(/^---\r?\n([\s\S]*?)\r?\n---\r?\n/)
  if (!front || yaml(file, front[1])?.type !== 'building')
    fail(file, '/type', 'expected building frontmatter')
  // Navigation and illustration problems do not change gameplay eligibility.
  for (const [, target] of text.matchAll(/\]\(([^\s)#?]+)/g)) {
    if (!/^[\w+.-]+:/.test(target) && !existsSync(resolve(dir, target))) {
      warn(`${file} link: missing ${target}`)
    }
  }
  const art = join(dir, 'artwork.webp')
  if (existsSync(art)) {
    try {
      const header = lstatSync(art).isFile() && readFileSync(art).subarray(0, 16).toString('latin1')
      if (!header || !/^RIFF[\s\S]{4}WEBPVP8[ LX]/.test(header)) warn(`${art}: invalid WebP header`)
    } catch (error) {
      warn(`${art}: ${error.message}`)
    }
  }
}

function playerEntry({
  id,
  construction,
  productionPerGameHour,
  fixedUpkeepPerGameHour,
  storageCapacity,
  presentation,
}) {
  const title = id
    .split('-')
    .map((word) => word[0].toUpperCase() + word.slice(1))
    .join(' ')
  const { description, story, comments, dialogue } = presentation
  const { iron, energy } = construction.planetResources
  return {
    id,
    title,
    // Preserve the established display order regardless of YAML mapping order.
    construction: { ...construction, planetResources: { iron, energy } },
    productionPerGameHour,
    fixedUpkeepPerGameHour,
    storageCapacity,
    description,
    story,
    comments,
    dialogue,
  }
}

// This is the record shape of BuildingMsg. The legacy planet account books population.
function legacyMine({
  construction,
  productionPerGameHour,
  fixedUpkeepPerGameHour,
  storageCapacity,
}) {
  const { baseGameSeconds, planetResources, population, accountCredits } = construction
  const amounts = {
    IRON: planetResources.iron,
    ENERGY: planetResources.energy,
    POPULATION: population,
  }
  return {
    id: 'IRON_MINE',
    buildTimeSeconds: baseGameSeconds,
    costs: { planetResources: { amounts }, credits: accountCredits },
    productionPerHour: {
      planetResources: { amounts: { IRON: productionPerGameHour.iron } },
      credits: 0,
    },
    upkeepPerHour: { amounts: { ENERGY: fixedUpkeepPerGameHour.energy } },
    storageCapacity: {
      amounts: storageCapacity.energy === undefined ? {} : { ENERGY: storageCapacity.energy },
    },
  }
}

export function compile(root, inspect, warn = console.warn) {
  const catalog = join(root, 'catalog.yaml')
  const data = yaml(catalog)
  validate(selection, data, catalog)
  const selected = new Set(data.buildings)
  const folders = join(root, 'buildings')
  const names = readdirSync(folders, { withFileTypes: true })
    .filter((d) => d.isDirectory())
    .map((d) => d.name)
    .sort()
  const requiredIds = new Set(selected)
  if (inspect) requiredIds.add(inspect)
  for (const id of requiredIds) {
    if (!names.includes(id)) fail(catalog, '/buildings', `unknown building '${id}'`)
  }

  const playable = {}
  const players = []
  const owners = new Map()
  const duplicates = []
  for (const id of names) {
    const dir = join(folders, id)
    const file = join(dir, 'building.yaml')
    const required = requiredIds.has(id)
    try {
      concept(dir, id, warn)
      if (!required && !existsSync(file)) continue
      const value = yaml(file)
      if (typeof value?.id === 'string') {
        if (owners.has(value.id))
          duplicates.push(`${file} /id: duplicate '${value.id}' in ${owners.get(value.id)}`)
        owners.set(value.id, file)
      }
      if (value?.prerequisites !== undefined) {
        const ref = value.prerequisites
        if (Array.isArray(ref)) {
          for (const [index, target] of ref.entries()) {
            if (!selected.has(target))
              fail(file, '/prerequisites/' + index, `'${target}' is not selected`)
          }
        }
        fail(file, '/prerequisites', 'the legacy provider cannot enforce prerequisites')
      }
      validate(building, value, file)
      if (id !== value.id) fail(file, '/id', `'${value.id}' must match directory '${id}'`)
      if (id !== 'iron-mine') fail(file, '/id', 'only the legacy IRON_MINE has a supported mapping')
      if (!selected.has(id)) continue

      players.push(playerEntry(value))
      playable.IRON_MINE = legacyMine(value)
    } catch (error) {
      if (required) throw error
      warn('Unlisted: ' + error.message)
    }
  }
  if (duplicates.length) throw new Error(duplicates.join('\n'))
  return { playable, players }
}

// Each rename is atomic. Keep the previous first file until the second rename succeeds.
function publish(output, [first, second]) {
  mkdirSync(output, { recursive: true })
  const stage = mkdtempSync(join(output, '.catalog-'))
  const backup = join(stage, 'previous.json')
  let firstInstalled = false
  let keepBackup = false
  try {
    fs.writeFileSync(join(stage, first.name), first.content)
    fs.writeFileSync(join(stage, second.name), second.content)
    if (existsSync(first.path)) copyFileSync(first.path, backup)
    fs.renameSync(join(stage, first.name), first.path)
    firstInstalled = true
    fs.renameSync(join(stage, second.name), second.path)
  } catch (error) {
    if (!firstInstalled) throw error
    try {
      if (existsSync(backup)) fs.renameSync(backup, first.path)
      else rmSync(first.path)
    } catch (rollback) {
      keepBackup = existsSync(backup)
      throw new Error(`${error.message}. Rollback failed: ${rollback.message}`, { cause: error })
    }
    throw error
  } finally {
    if (!keepBackup) rmSync(stage, { recursive: true, force: true })
  }
}

export function run(command, root, output, inspect) {
  if (!['validate', 'generate', 'check'].includes(command) || (inspect && command !== 'validate')) {
    throw new Error('Expected validate [id], generate or check')
  }
  // Finish all validation before touching either previously successful handoff.
  const artifacts = compile(root, inspect)
  if (command === 'validate') return
  const files = Object.entries(artifacts).map(([name, data]) => ({
    name: name + '.json',
    path: join(output, name + '.json'),
    content: JSON.stringify(data, null, 2) + '\n',
  }))
  if (command === 'generate') return publish(output, files)
  for (const { path, content } of files) {
    if (!existsSync(path) || read(path) !== content)
      fail(path, '/', 'stale catalog, run npm run generate')
  }
}

if (import.meta.main) {
  try {
    run(
      process.argv[2],
      join(import.meta.dirname, '../doc/game-design'),
      join(import.meta.dirname, 'generated'),
      process.argv[3],
    )
    console.log('Catalog', process.argv[2], 'OK')
  } catch (error) {
    console.error(error.message)
    process.exitCode = 1
  }
}
