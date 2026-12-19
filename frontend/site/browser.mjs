import { chromium, expect } from '@playwright/test'
import { preview } from 'vite'
import { mkdirSync } from 'node:fs'

import { repo, revision } from './sources.mjs'

const base = process.argv[2] || '/cold-frontier/'
const server = await preview({
  configFile: false,
  base,
  appType: 'mpa',
  build: { outDir: 'dist/site' },
  preview: { host: '127.0.0.1', port: 4190, strictPort: true },
})
const browser = await chromium.launch({ executablePath: process.env.CHROMIUM })
const errors = []
mkdirSync('test-results/site', { recursive: true })
try {
  const reader = await browser.newPage({ baseURL: server.resolvedUrls.local[0] })
  for (const doc of [
    'resource-model-study',
    'game-design/continuous-ice-extraction',
    'game-design/extraction-balancing-scenarios',
  ]) {
    const path = `docs/${doc}.html`
    await reader.goto(path)
    if (doc === 'resource-model-study') await expect(reader.locator('.mermaid svg')).toHaveCount(2)
    for (const width of [320, 390]) {
      const context = `${path} at ${width}px`
      await reader.setViewportSize({ width, height: 844 })
      const { hasMath, scrollWidth, clientWidth } = await reader.evaluate(async () => {
        await document.fonts.ready
        const hasMath = !!document.querySelector('article math[display="block"]')
        const { scrollWidth, clientWidth } = document.documentElement
        return { hasMath, scrollWidth, clientWidth }
      })
      if (!hasMath) errors.push(`${context}: missing display math`)
      if (scrollWidth > clientWidth) errors.push(`${context}: page width ${scrollWidth}px`)
    }
  }
  await reader.close()
  expect(errors).toEqual([])

  for (const width of [1366, 390]) {
    const page = await browser.newPage({
      baseURL: server.resolvedUrls.local[0],
      hasTouch: width === 390,
      viewport: { width, height: width === 390 ? 844 : 900 },
    })
    page.setDefaultTimeout(12000)
    page.on('pageerror', (e) => errors.push(e.message))
    page.on('console', (m) => {
      if (m.type() === 'error') errors.push(m.text())
    })
    page.on('response', (r) => {
      if (!r.ok() && r.status() >= 400) errors.push(r.url())
    })
    page.on('requestfailed', (r) => {
      if (r.failure().errorText !== 'net::ERR_ABORTED') errors.push(r.url())
    })
    async function capture(name) {
      await page.mouse.move(0, 0)
      await expect.poll(() => page.evaluate(() => document.documentElement.scrollWidth)).toBe(width)
      await page.screenshot({ path: `test-results/site/${name}-${width}.png` })
    }
    const mobile = width === 390
    const menu = page.locator('.documents')
    const active = menu.locator('[aria-current="page"]')
    const architecture = menu.getByRole('link', { name: 'Architecture', exact: true })
    const toggle = architecture.locator('..')
    const adr = 'docs/architecture/adr/0005-quadratic-deposit-density.html'
    await page.goto(adr)
    for (const reload of [false, true]) {
      if (reload) await page.reload()
      if (mobile) await menu.locator(':scope > summary').tap()
      await expect(active).toHaveText(/ADR 0005/)
      await expect(active).toBeInViewport()
      await expect(menu.locator('details[open] > summary')).toHaveText([
        'Architecture',
        'Architecture decision records',
      ])
    }
    await page.evaluate(() => document.fonts.ready)
    await capture('navigation')
    if (mobile) await toggle.tap({ position: { x: 16, y: 20 } })
    else await toggle.press('Space')
    await expect(active).toBeHidden()
    expect(page.url()).toContain(adr)
    if (mobile) await architecture.tap()
    else {
      await page.keyboard.press('Tab')
      await expect(architecture).toBeFocused()
      await page.keyboard.press('Enter')
    }
    await expect(page).toHaveURL(/docs\/architecture\/index.html$/)
    await expect(active).toHaveText('Architecture')
    if (mobile) await menu.locator(':scope > summary').tap()
    const game = menu.locator('summary').filter({ hasText: /^game-design$/ })
    await expect(game.locator('a')).toHaveCount(0)
    await game.click()
    await menu.getByRole('link', { name: 'Game Mechanics Overview' }).click()
    await expect(page).toHaveURL(/docs\/game-design\/overview.html$/)
    await page.goto('docs/game-design/economy.html')
    if (mobile) await page.getByText('On this page', { exact: true }).tap()
    const indent = (level) =>
      page
        .locator('aside .' + level)
        .first()
        .evaluate((a) => parseFloat(getComputedStyle(a).paddingLeft))
    expect(await indent('h3')).toBeGreaterThan(await indent('h2'))
    await capture('sections')

    await page.goto('./')
    await capture('home')
    await page.getByRole('link', { name: /Documentation/ }).click()
    await expect(page.getByText('Game Design Canvas')).toHaveAttribute(
      'href',
      `${repo}/blob/${revision}/doc/game-design/game-design.canvas`,
    )
    const site = server.resolvedUrls.local[0]
    await expect(
      page.locator('article').getByText('project hub', { exact: true }),
    ).toHaveJSProperty('href', site)
    await expect(
      page.locator('article').getByText('Frosthafen', { exact: true }).first(),
    ).toHaveJSProperty('href', site + 'storybook/?path=/story/kolonie-holocard--frosthafen')
    await page.getByRole('link', { name: 'resource settlement catalog', exact: true }).click()
    await expect(page.locator('#resource-settlement-catalog')).toBeInViewport()
    await page.goto('docs/game-design/continuous-ice-extraction.html')
    await expect(page.locator('article math').first()).toBeAttached()
    expect(
      await page
        .locator('article img')
        .evaluateAll((imgs) => imgs.map((img) => img.naturalWidth > 0)),
    ).toEqual([true, true, true])
    for (const [doc, count] of Object.entries({
      'game-design/colony-phases': 1,
      'game-design/economy': 1,
      notes: 3,
      'resource-model-study': 2,
      'game-design/project-stages': 1,
    })) {
      await page.goto('docs/' + doc + '.html')
      await expect(page.locator('.mermaid svg')).toHaveCount(count)
      await expect(page.locator('.error-icon')).toHaveCount(0)
      if (doc.endsWith('colony-phases')) await capture('diagram')
    }
    await page.getByRole('link', { name: '← Cold Frontier' }).click()
    await page.getByRole('link', { name: /Storybook/ }).click()
    await expect(page.locator('#storybook-preview-iframe')).toBeAttached()
    await page.goto('storybook/?path=/story/kolonie-holocard--frosthafen')
    const story = page.frameLocator('#storybook-preview-iframe')
    await expect(story.getByText('Frosthafen')).toBeVisible()
    await page.reload()
    await story.getByText('Versorgung prüfen').click()
    await expect(story.getByText(/Zufluss 40/)).toBeVisible()
    const explanation = story.getByText(/reicht der Vorrat noch 6 Stunden/)
    await expect(explanation).toBeVisible()
    await capture('story')
    await story.getByText('Versorgung prüfen').click()
    await expect(explanation).toBeHidden()
    if (width === 390) await page.getByRole('button', { name: 'Open navigation menu' }).click()
    if (width > 760) {
      await expect(story.locator('.corner-accent')).toHaveCount(4)
      await page.locator('#control-accent').selectOption('top')
      await expect(story.locator('.corner-accent')).toHaveCount(2)
      await page.locator('#control-title').fill('Test colony')
      await expect(story.getByText('Test colony')).toBeVisible()
    }
    await page.getByRole('link', { name: '← Cold Frontier' }).click()
    await expect(page.locator('h1')).toHaveText('Cold Frontier')
    await page.close()
    console.log(base, width, 'passed')
  }
} finally {
  console.log(errors)
  await browser.close()
  await server.close()
}
expect(errors).toEqual([])
