// Exercise a single Pages tree with distinguishable copies of one checked build.
// This tests path isolation, not GitHub authorization or deployment ordering.
import { chromium, expect } from '@playwright/test'
import { cpSync, mkdtempSync, readFileSync, rmSync, writeFileSync } from 'node:fs'
import { join } from 'node:path'
import { tmpdir } from 'node:os'
import { preview } from 'vite'

const root = mkdtempSync(join(tmpdir(), 'cold-frontier-pages-'))
const article = 'docs/game-design/frontend-design-vision.html'
const story = 'storybook/?path=/story/kolonie-holocard--frosthafen'

function stage(prefix, label) {
  const target = join(root, prefix)
  cpSync('dist/site', target, { recursive: true })
  for (const file of ['index.html', article, 'storybook/index.html', 'storybook/iframe.html']) {
    const path = join(target, file)
    const html = readFileSync(path, 'utf8')
    writeFileSync(path, html.replace('</head>', `<meta name="fixture" content="${label}"></head>`))
  }
}

async function check(browser, base, prefix, label) {
  const page = await browser.newPage({ baseURL: base + prefix })
  const marker = (frame) =>
    expect(frame.locator('meta[name=fixture]')).toHaveAttribute('content', label)
  try {
    await page.goto(article)
    await marker(page)
    await expect(
      page.getByRole('heading', { name: 'Frontend Design Vision', exact: true }).first(),
    ).toBeVisible()
    await page.goto(story)
    await page.reload()
    await marker(page)
    const canvas = page.frameLocator('#storybook-preview-iframe')
    await marker(canvas)
    await expect(canvas.getByText('Frosthafen')).toBeVisible()
    await page.getByRole('link', { name: '← Cold Frontier' }).click()
    await expect(page).toHaveURL(base + prefix)
    await marker(page)
    console.log(prefix || 'main', label, 'passed')
  } finally {
    await page.close()
  }
}

let server
let browser
try {
  stage('', 'main-1')
  stage('pr/123/', '123-1')
  stage('pr/456/', '456-1')
  server = await preview({
    configFile: false,
    base: '/cold-frontier/',
    appType: 'mpa',
    build: { outDir: root },
    preview: { host: '127.0.0.1', port: 4191 },
  })
  browser = await chromium.launch({ executablePath: process.env.CHROMIUM })
  const base = server.resolvedUrls.local[0]
  for (const revision of [1, 2]) {
    if (revision === 2) {
      stage('', 'main-2')
      stage('pr/123/', '123-2')
    }
    await check(browser, base, '', `main-${revision}`)
    await check(browser, base, 'pr/123/', `123-${revision}`)
    await check(browser, base, 'pr/456/', '456-1')
  }

  // Closing one PR removes its hub and deep links. Reopening at the same
  // revision restores those URLs while main and the sibling stay available.
  rmSync(join(root, 'pr/123'), { recursive: true })
  for (const path of ['', article, story, 'storybook/iframe.html']) {
    const response = await fetch(base + 'pr/123/' + path)
    expect(response.status, path).toBe(404)
  }
  await check(browser, base, '', 'main-2')
  await check(browser, base, 'pr/456/', '456-1')
  stage('pr/123/', '123-2')
  await check(browser, base, 'pr/123/', '123-2')
} finally {
  await browser?.close()
  await server?.close()
  rmSync(root, { recursive: true, force: true })
}
