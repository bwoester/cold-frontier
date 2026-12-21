import { execFileSync } from 'node:child_process'
import { globSync, statSync } from 'node:fs'
import assert from 'node:assert/strict'

export const published =
  /^https:\/\/bwoester\.github\.io\/cold-frontier(?:\/(storybook))?\/?(?=[?#]|$)/
export const encodePath = (path) => path.split('/').map(encodeURIComponent).join('/')
export const route = (file) =>
  file.replace(/(^|\/)README\.md$/, '$1index.md').replace(/\.md$/, '.html')

const git = (...args) => execFileSync('git', args, { cwd: '..', encoding: 'utf8' })
const { GITHUB_ACTIONS, GITHUB_REPOSITORY, GITHUB_SHA } = process.env
const actions = GITHUB_ACTIONS === 'true'
export const repo = 'https://github.com/' + (actions ? GITHUB_REPOSITORY : 'bwoester/cold-frontier')
// Actions checks out the base repository's synthetic merge commit for pull_request.
export const revision = git('rev-parse', '--verify', 'HEAD^{commit}').trim()
if (actions) {
  assert(/^[\w.-]+\/[\w.-]+$/.test(GITHUB_REPOSITORY), 'Missing or invalid GITHUB_REPOSITORY')
  assert.equal(GITHUB_SHA, revision, 'GITHUB_SHA must match the checked-out HEAD')
  assert.equal(git('status', '--porcelain', '--', 'doc'), '', 'Uncommitted documentation in CI')
}

// Include directories and keep Git from quoting whitespace or non-ASCII names.
const kinds = new Map([['.', 'tree']])
for (const entry of git('ls-tree', '-rtz', revision).split('\0')) {
  if (!entry) continue
  const [, kind, path] = entry.match(/^\d+ (\w+) \w+\t(.+)$/s)
  kinds.set(path, kind)
}

export const isDirectory = (path) => kinds.get(path) === 'tree'
// The catalog publishes an explicit projection. Raw notes and assets stay in Git.
export const buildingSource = (file) =>
  file === 'game-design/buildings' || file.startsWith('game-design/buildings/')
export const markdownFiles = globSync('**/*.md', { cwd: '../doc' })
  .filter((file) => !buildingSource(file) && !isDirectory('doc/' + file))
  .sort()

export function sourceURL(path, preview = false) {
  let kind = kinds.get(path)
  if (!kind && preview && !actions && !path.startsWith('../') && path !== '..') {
    const local = statSync('../' + path, { throwIfNoEntry: false })
    if (local) {
      console.warn('Local preview only, missing from HEAD:', path)
      kind = local.isDirectory() ? 'tree' : 'blob'
    }
  }
  assert(
    kind === 'blob' || kind === 'tree',
    `Missing or unsupported target at ${revision}: ${path}`,
  )
  return `${repo}/${kind}/${revision}` + (path === '.' ? '' : '/' + encodePath(path))
}
