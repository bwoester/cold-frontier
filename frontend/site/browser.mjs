import { chromium, expect } from '@playwright/test'
import { preview } from 'vite'
import { mkdirSync } from 'node:fs'

import players from '../../tooling/generated/players.json' with { type: 'json' }
import playable from '../../tooling/generated/playable.json' with { type: 'json' }
import { checkDisplays, checkProjection, expectRelit, expectSynchronousPulse } from './displays.mjs'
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
  const site = server.resolvedUrls.local[0]
  const adr = 'docs/architecture/adr/0005-quadratic-deposit-density.html'
  const article = 'docs/game-design/extraction-balancing-scenarios.html'
  const plain = await browser.newPage({
    baseURL: site,
    javaScriptEnabled: false,
    viewport: { width: 390, height: 844 },
  })
  await plain.goto(adr)
  await plain.locator('.documents').getByRole('link', { name: 'Architecture', exact: true }).click()
  await expect(plain).toHaveURL(site + 'docs/architecture/index.html')
  const directory = plain.locator('.documents')
  await directory.getByRole('link', { name: 'All documents' }).click()
  await directory
    .locator('summary')
    .filter({ hasText: /^game-design$/ })
    .press('Space')
  await directory.getByRole('link', { name: 'Game Mechanics Overview' }).press('Enter')
  await expect(plain).toHaveURL(site + 'docs/game-design/overview.html')
  await plain.goto(article + '#worked-comparison')
  await expect(plain.locator('#worked-comparison')).toBeInViewport()
  await expect(plain.getByText('Why does each mine produce less ice over time?')).toBeVisible()
  await expect(plain.getByText(/All ice mines on a planet tap the same deposit/)).toBeVisible()
  await expect(plain.getByText(/density and the yield of each mine fall sooner/)).toBeVisible()
  const encyclopedia = 'docs/game-design/building-encyclopedia.html'
  await plain.goto(encyclopedia)
  const entry = players.find((p) => p.id === 'iron-mine')
  const mine = playable.IRON_MINE
  expect(players.map((p) => p.id)).toEqual(mine ? ['iron-mine'] : [])
  await expect(plain.locator('.entry')).toHaveCount(players.length)
  if (mine) {
    const card = plain.locator('.entry .holo-card').first()
    await expect(card).toBeVisible()
    await expect(card).toHaveCSS('font-variant-numeric', 'tabular-nums')
    await expect(plain.locator('.stars, .entry .card-title')).toHaveCount(0)
    await expect(card.locator('dl.cf-inset')).toContainText('Production per game hour')
    for (const width of [320, 1366]) {
      await plain.setViewportSize({ width, height: 900 })
      // The card's halo extends over its border. Check the content and the enclosing entry.
      for (const box of [plain.locator('.entry').first(), card.locator('.sheet')]) {
        expect(await box.evaluate((el) => el.scrollWidth <= el.clientWidth)).toBe(true)
      }
    }
  }
  await plain.close()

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
      if (m.type() === 'error') errors.push(m.location().url + ' ' + m.text())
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
    const search = page.getByRole('search')
    const input = search.getByRole('textbox', { name: 'Search docs' })
    const economy = 'docs/game-design/economy.html'
    const localOnly = (request) => {
      if (!request.url().startsWith(site)) errors.push(request.url())
    }
    page.on('request', localOnly)
    await page.goto(adr)
    for (const [query, title, path] of [
      ['building encyclopedia', 'Building Encyclopedia', encyclopedia],
      ['waterworks', 'Planetary Economy', economy],
      ['quadratic density', 'ADR 0005 — Quadratic density for mineable deposits', adr],
    ]) {
      if (mobile) await input.tap()
      else {
        await page.locator('header a[data-source]').press('Tab')
        await expect(input).toBeFocused()
      }
      await page.keyboard.type(query)
      const hit = search.getByRole('link', { name: title, exact: true })
      await expect(hit).toBeVisible()
      await expect(hit).toHaveJSProperty('href', site + path)
      if (query === 'waterworks') await capture('search')
      if (mobile) await hit.tap()
      else {
        // Tab through Clear and any preceding hits without assuming result order.
        const stops = await search.locator('button, a').count()
        for (let i = 0; i < stops && !(await hit.evaluate((a) => a.matches(':focus'))); i++)
          await page.keyboard.press('Tab')
        await expect(hit).toBeFocused()
        await page.keyboard.press('Enter')
      }
      await expect(page).toHaveURL(site + path)
      await page.reload()
      await expect(page.locator('article h1').first()).toContainText(title)
    }
    // ADR 0007 mentions "All documents". Match the two sidebar labels together
    // because Pagefind skips the intervening <nav> when indexing the whole page.
    for (const query of ['zzznomatchxyz', '"All documents On this page"', '"Back to top"']) {
      await input.fill(query)
      await expect(search.getByText('No results for ' + query, { exact: true })).toBeVisible()
      await expect(search.getByRole('link')).toHaveCount(0)
    }
    await capture('empty')
    const storyUrl = 'storybook/?path=/story/encyclopedia-buildings--iron-mine'
    if (!mine) {
      await page.goto(storyUrl)
      const empty = page.frameLocator('#storybook-preview-iframe')
      await expect(empty.getByText('No building selected.')).toBeVisible()
      await expect(empty.locator('.entry')).toHaveCount(0)
    } else {
      const format = (amount) => amount.toLocaleString('en')
      const costs = mine.costs.planetResources.amounts
      const rate = mine.productionPerHour.planetResources.amounts.IRON
      const pages = {
        encyclopedia,
        building: storyUrl,
        narrow: 'storybook/?path=/story/encyclopedia-buildings--narrow',
      }
      for (const [name, path] of Object.entries(pages)) {
        await page.goto(path)
        const surface =
          name === 'encyclopedia' ? page : page.frameLocator('#storybook-preview-iframe')
        const card = surface.getByRole('region', { name: entry.title })
        await expect(card).toBeVisible()
        await expect(card.getByText(entry.description)).toBeVisible()
        await expect(card.locator('.monogram')).toBeVisible()
        const storage = mine.storageCapacity.amounts.ENERGY
        await expect(card.locator('dd')).toHaveText([
          format(mine.buildTimeSeconds) +
            (mine.buildTimeSeconds === 1 ? ' game second' : ' game seconds'),
          format(costs.IRON) + ' iron · ' + format(costs.ENERGY) + ' energy',
          format(costs.POPULATION),
          format(mine.costs.credits),
          format(rate) + ' iron',
          format(mine.upkeepPerHour.amounts.ENERGY) + ' energy',
          storage === undefined ? 'None' : format(storage) + ' energy',
        ])
        for (const [label, lines] of [
          ['Advisor comments', entry.comments],
          ['Dialogue', entry.dialogue],
        ]) {
          const items = card.getByRole('list', { name: label }).getByRole('listitem')
          await expect(items).toHaveCount(lines?.length ?? 0)
          if (lines?.length) await expect(items).toContainText(lines.map((line) => line.text))
        }
        expect(await card.evaluate((node) => node.scrollWidth <= node.clientWidth)).toBe(true)
        // A tall story scrolls inside its own frame. Capture each visible section in context.
        await capture(name)
        if (entry.dialogue?.length) {
          const last = card.locator('[aria-label="Dialogue"] li').last()
          await last.scrollIntoViewIfNeeded()
          await expect(last).toBeInViewport()
          await capture(name + '-dialogue')
        }
      }
      await page.goto('storybook/?path=/story/encyclopedia-buildings--without-advisors-or-artwork')
      const minimal = page.frameLocator('#storybook-preview-iframe')
      await expect(minimal.locator('.entry .monogram')).toBeVisible()
      await expect(minimal.locator('.entry ol')).toHaveCount(0)
    }
    await page.goto(article + '#ice-expansion')
    await page.reload()
    const lab = page.getByRole('region', { name: 'Ice mining comparison' })
    await expect(lab).toBeInViewport()
    const day = lab.getByRole('slider')
    await expect(day).toHaveValue('100')
    await expect(lab.getByRole('button', { name: 'Ice density' })).toHaveAttribute(
      'aria-pressed',
      'true',
    )
    await expect(lab.getByText('Why does each mine produce less ice over time?')).toBeVisible()
    await expect(lab.getByText(/At 6.694% density each mine produces 6.694 ice/)).toBeVisible()
    await lab.screenshot({ path: `test-results/site/expansion-${width}.png` })
    await day.press('ArrowLeft')
    await expect(day).toHaveValue('99')
    await expect(lab.getByText(/B · 2 mines/)).toBeVisible()
    for (const label of ['Total rate', 'Per mine', 'Gross extracted', 'Ice density']) {
      const button = lab.getByRole('button', { name: label })
      if (mobile) await button.tap()
      else await button.press('Enter')
      await expect(button).toHaveAttribute('aria-pressed', 'true')
      await expect(day).toHaveValue('99')
    }
    await lab.getByRole('button', { name: /B floor/ }).click()
    await expect(lab.getByText('4,500', { exact: true })).toBeVisible()
    await expect(lab.getByText(/reached the floor/)).toBeVisible()
    await lab.locator('summary').press('Enter')
    await lab.getByText('+ Add mine').click()
    await lab.getByRole('spinbutton', { name: /Mine 4/ }).fill('120')
    await expect(lab.getByText(/B · 4 mines/)).toBeVisible()
    await lab.getByRole('button', { name: 'Remove mine 4' }).click()
    await lab.getByRole('spinbutton', { name: /Mine 2/ }).fill('80')
    await lab.getByLabel('Rated ice/h').fill('200')
    await lab.getByLabel('Floor reserve').fill('90000')
    await expect(lab.getByRole('alert')).toBeVisible()
    await lab.getByRole('button', { name: 'Reset' }).press('Enter')
    await expect(lab.getByRole('spinbutton', { name: /Mine 2/ })).toHaveValue('50')
    await expect(lab.getByLabel('Rated ice/h')).toHaveValue('100')
    await expect(lab.getByLabel('Floor reserve')).toHaveValue('4500')
    await expect(day).toHaveValue('100')
    await lab.locator('summary').click()
    await day.fill('150')
    await lab.getByRole('button', { name: 'Total rate' }).click()
    await expect(lab.getByText(/B has extracted more ice overall/)).toBeVisible()
    await expect(lab.getByRole('row', { name: /Total rate/ }).getByRole('cell')).toHaveText([
      '6.694',
      '5.625',
    ])
    await lab.screenshot({ path: `test-results/site/reversal-${width}.png` })
    await lab.getByRole('button', { name: 'Gross extracted' }).click()
    await expect(day).toHaveValue('150')
    await expect(lab.getByRole('row', { name: /Gross extracted/ }).getByRole('cell')).toHaveText([
      '55,934.628',
      '68,523.351',
    ])
    await lab.getByRole('combobox').selectOption({ label: 'Second mine on day 50' })
    await expect(lab.getByText(/B · 2 mines/)).toBeVisible()
    await lab.getByRole('combobox').selectOption({ index: 0 })
    await expect(lab.getByText(/curves overlap/)).toBeVisible()
    await lab.getByRole('combobox').selectOption({ index: 3 })
    await expect(lab.getByText(/B · 4 mines/)).toBeVisible()
    await page.goto(article + '#worked-comparison')
    await expect(page.locator('#worked-comparison')).toBeInViewport()
    page.off('request', localOnly)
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
    const all = menu.getByRole('link', { name: 'All documents' })
    if (mobile) await all.tap()
    else await all.press('Enter')
    await expect(page).toHaveURL(site + 'docs/index.html#docs:tree')
    await expect(active).toBeInViewport()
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

    const icewars = 'docs/sources/icewars/'
    const entryLink = (name) => page.locator('article').getByRole('link', { name, exact: true })
    await page.goto(icewars + 'index.html')
    await expect(input).toBeVisible()
    await capture('icewars')
    await entryLink('Kleine Eisenmine').click()
    await expect(page.locator('article')).not.toContainText('x-cf-aspects')
    await entryLink('From Eisen to Stahl').click()
    await expect(page.locator('article')).toContainText('22 Energie')
    await entryLink('Small or large steelworks?').click()
    await expect(page.locator('article')).toContainText('88 Energie/h')
    await entryLink('IceWars').click()
    await entryLink('unlock a steelworks on its own').click()
    await expect(page.locator('#which-prerequisite-counts')).toBeInViewport()
    const register = (name) => `${repo}/blob/${revision}/doc/sources/icewars/${name}`
    await expect(entryLink('Q2894 Z16')).toHaveAttribute('href', register('sources.csv'))
    await expect(entryLink('review.csv')).toHaveAttribute('href', register('review.csv'))

    await entryLink('IceWars').click()
    await entryLink('Strategies').click()
    await entryLink('Choosing a world for a specialist').click()
    await entryLink("test a Buddler's priorities").click()
    await expect(page.locator('article')).toContainText('120 hours before A')
    await entryLink("specialist's trade-offs").click()
    await expect(page.locator('#what-can-a-specialist-give-up')).toBeInViewport()
    await entryLink('Strategies').click()
    await entryLink('← IceWars encyclopedia').click()

    await entryLink("Read the captain's log").click()
    await entryLink('spring account').click()
    await expect(page.locator('#water-without-ice')).toBeInViewport()
    await entryLink('Mechanics').click()
    await entryLink('Timeline and personal milestones').click()
    await entryLink('Evolutionsstufe').click()
    await expect(page.locator('#evo-and-score-are-different-progress-indicators')).toBeInViewport()
    await entryLink('IceWars').click()
    await expect(entryLink('Browse by topic')).toBeVisible()
    await entryLink('Check the Wasserwerk').click()
    await expect(page.locator('article')).toContainText('Construction · 8 h')
    await expect(page.locator('article')).toContainText('40 Energie')
    await expect(page.locator('article')).toContainText('80 Energie')
    await entryLink('VV4A research').click()
    await expect(page.locator('article h1')).toHaveText('VV4A research')
    await entryLink('Wasserwerk').click()
    await expect(page.locator('article h1')).toHaveText('Wasserwerk')
    await entryLink('Tauchsieder MkIV').first().click()
    await expect(page.locator('article')).toContainText('10 Energie')
    await expect(page.locator('article')).toContainText('20 Energie')
    await entryLink('cold start').click()
    await expect(page.locator('article')).toContainText('19,800 or 19,600')
    await entryLink('water bills').click()
    await expect(page.locator('#three-chains-and-two-water-bills')).toBeInViewport()
    await entryLink('VV4A-Walzwerk').first().click()
    await entryLink('VV4A research').first().click()
    await expect(page.locator('article h1')).toHaveText('VV4A research')
    await page.goBack()
    await entryLink('VV4A').click()
    await expect(page.locator('article h1')).toHaveText('VV4A as a material')

    await page.goto('./')
    await capture('home')
    await page.getByRole('link', { name: /Documentation/ }).click()
    await expect(page.getByText('Game Design Canvas')).toHaveAttribute(
      'href',
      `${repo}/blob/${revision}/doc/game-design/game-design.canvas`,
    )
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
    const story = page.frameLocator('#storybook-preview-iframe')
    await page.goto('storybook/?path=/story/documentation-economy-ice-expansion--stepwise')
    await expect(story.getByRole('slider')).toHaveValue('100')
    await page.reload()
    await story.getByRole('slider').press('Home')
    await expect(story.getByRole('slider')).toHaveValue('0')
    await page.goto(
      'storybook/?path=/story/documentation-economy-ice-expansion--temporary-reversal',
    )
    await expect(story.getByText(/B has extracted more ice overall/)).toBeVisible()
    await page.emulateMedia({ reducedMotion: 'reduce' })
    await page.goto('storybook/?path=/story/design-system--overview')
    const guide = story.getByRole('main')
    await expect(guide.getByRole('link', { name: 'HoloCard Playground' })).toHaveAttribute(
      'href',
      './?path=/story/design-system--holo-card-playground',
    )
    const accent = guide.locator('[data-sample="--cf-ice"]')
    const readout = accent.locator('..').locator('code').last()
    await expect(readout).toHaveText(/^#[0-9a-f]{6}$/)
    await expect(guide.getByText(/Nicht messbar|unter AA/)).toHaveCount(0)
    for (const button of ['.btn-primary', '.btn-secondary']) {
      const action = guide.locator('#Interaktion ' + button)
      await action.hover()
      await expect(action).toHaveCSS('transition-duration', '0s')
      await expect(action).toHaveCSS('translate', 'none')
      await expect(action).toHaveCSS('transform', 'none')
    }
    await guide.locator('#start').scrollIntoViewIfNeeded()
    await expect(guide.locator('.stars')).toHaveCSS('animation-name', 'none')
    if (mine) await expect(guide.locator('.entry')).toBeVisible()
    expect(await story.locator('html').evaluate((el) => el.scrollWidth <= el.clientWidth)).toBe(
      true,
    )
    await capture('design-system')

    // Locate the originals by content, independently of the guide's source selectors.
    const dashboard = guide.locator('#Interaktion')
    for (const [role, label] of [
      ['Kolonietitel', 'Frosthafen'],
      ['Gewinnrate', '+120/h'],
      ['HoloCard-Titel', '« Bauaufträge »'],
      ['Aktiver Bauauftrag', 'Eisförderanlage'],
      ['Bauzeit', '01:42:08'],
      ['Bauauftrag in Warteschlange', 'Wohnkomplex'],
      ['Flottensumme', '12 Schiffe'],
      ['Versorgungswarnung', 'Versorgung prüfen'],
      ['Link', 'Zur Übersicht'],
    ]) {
      const source =
        role === 'Kolonietitel'
          ? dashboard.getByRole('heading', { name: label })
          : dashboard.getByText(label, { exact: true })
      const sample = guide.locator(`#Typografie [data-sample="${role}"]`)
      await expect(source).toBeVisible()
      await expect(sample).toHaveText(label)
      const { fontSize, fontWeight } = await source.evaluate((el) => {
        const { fontSize, fontWeight } = getComputedStyle(el)
        return { fontSize, fontWeight }
      })
      await expect(sample).toHaveCSS('font-size', fontSize)
      await expect(sample).toHaveCSS('font-weight', fontWeight)
    }

    // Override only the iframe's shared tokens. The swatch, text, ratio and real card must follow.
    const original = await readout.textContent()
    const root = story.locator('html')
    try {
      await root.evaluate((el) => {
        el.style.setProperty('--cf-ice', 'white')
        el.style.setProperty('--cf-night', 'black')
      })
      await expect(accent).toHaveCSS('background-color', 'rgb(255, 255, 255)')
      await expect(readout).toHaveText('#ffffff')
      // The title readout resolves the mixed highlight from the rendered HoloCard.
      await expect(guide.locator('#Flächen').getByText('#ffffff', { exact: true })).toBeVisible()
      await expect(
        guide.locator('[data-sample="text-accent bg-night"]').locator('..'),
      ).toContainText('21.00 : 1')
    } finally {
      await root.evaluate((el) => {
        el.style.removeProperty('--cf-ice')
        el.style.removeProperty('--cf-night')
      })
    }
    await expect(readout).toHaveText(original)

    // Changing the alarm token must leave deficits, warnings and menu selection alone.
    const attackSwatch = guide.locator('[data-sample="--cf-attack"]')
    const alarm = guide.locator('.game-attack')
    const initial = await attackSwatch.evaluate((el) => getComputedStyle(el).backgroundColor)
    const otherRoles = () =>
      dashboard
        .locator('.game-warning, .text-warning, .game-link[aria-current="page"]')
        .evaluateAll((elements) =>
          elements.map((el) => {
            const { color, backgroundColor, boxShadow } = getComputedStyle(el)
            return [color, backgroundColor, boxShadow]
          }),
        )
    const unchanged = await otherRoles()
    expect(unchanged).toHaveLength(3)
    await expect(alarm).toHaveCSS('border-top-color', initial)
    try {
      await root.evaluate((el) => el.style.setProperty('--cf-attack', '#cc00ff'))
      await expect(attackSwatch).toHaveCSS('background-color', 'rgb(204, 0, 255)')
      await expect(attackSwatch.locator('..')).toContainText('#cc00ff')
      await expect(alarm).toHaveCSS('border-top-color', 'rgb(204, 0, 255)')
      expect(await otherRoles()).toEqual(unchanged)
    } finally {
      await root.evaluate((el) => el.style.removeProperty('--cf-attack'))
    }
    await expect(alarm).toHaveCSS('border-top-color', initial)
    const sections = guide.getByRole('navigation', { name: 'Abschnitte' })
    const back = guide.locator('#Typografie').getByRole('link', { name: 'Nach oben' }).first()
    await sections.getByRole('link', { name: 'Typografie' }).press('Enter')
    await page.keyboard.press('Tab')
    await expect(back).toBeFocused()
    await page.keyboard.press('Enter')
    await expect(sections).toBeInViewport()
    await page.keyboard.press('Tab')
    await expect(sections.getByRole('link', { name: 'Farben' })).toBeFocused()
    if (mobile) {
      await page.setViewportSize({ width: 320, height: 844 })
      await sections.getByRole('link', { name: 'Abstände' }).tap()
      await expect(guide.getByRole('heading', { name: 'Abstände' })).toBeInViewport()
      await guide.locator('#Abstände').getByRole('link', { name: 'Nach oben' }).tap()
      await expect(sections).toBeInViewport()
      expect(await root.evaluate((el) => el.scrollWidth <= el.clientWidth)).toBe(true)
      await page.setViewportSize({ width, height: 844 })
    }
    await sections.getByRole('link', { name: 'Interaktion' }).press('Enter')
    await expect(guide.getByRole('heading', { name: 'Interaktion', exact: true })).toBeInViewport()

    const spacing = (token) =>
      guide.locator(`[data-sample="${token}"]`).evaluate((el) => getComputedStyle(el).width)
    if (mine)
      await expect(guide.locator('.entry .holo-card')).toHaveCSS(
        'padding',
        await spacing('--cf-gap'),
      )
    const inset = await spacing('--cf-pad')
    const cards = story.locator('.holo-card:has(> .card-title)')
    const checkCardLayout = async () => {
      await expect(cards.first().locator('..')).toHaveCSS('gap', inset)
      for (const card of await cards.all()) {
        await expect(card).toHaveCSS('padding', inset)
        await expect(card.locator('.card-title')).toHaveCSS('margin-bottom', inset)
      }
      // Check whole rows as well as the two totals. An intact timer can still drop below its label.
      const rows = cards.locator('div:has(> strong), progress + div, dd')
      await expect(rows).toHaveCount(4)
      const wrapped = await rows.evaluateAll((elements) =>
        elements
          .filter((el) => {
            const { paddingTop, paddingBottom, lineHeight } = getComputedStyle(el)
            const content = el.clientHeight - parseFloat(paddingTop) - parseFloat(paddingBottom)
            return content > Math.ceil(parseFloat(lineHeight)) || el.scrollWidth > el.clientWidth
          })
          .map((el) => el.innerText),
      )
      expect(wrapped).toEqual([])
      expect(await root.evaluate((el) => el.scrollWidth <= el.clientWidth)).toBe(true)
    }
    const cardFrames = () =>
      cards.evaluateAll((elements) =>
        elements.map((el) => {
          const { borderTopColor: edge, background } = getComputedStyle(el)
          const { boxShadow: glow, animationName, opacity } = getComputedStyle(el, '::before')
          const title = getComputedStyle(el.querySelector('.card-title')).color
          return { edge, background, glow, title, animationName, opacity }
        }),
      )
    const colours = (selector) =>
      story.locator(selector).evaluateAll((elements) =>
        elements.map((el) => {
          const { color, backgroundColor, borderTopColor, boxShadow } = getComputedStyle(el)
          return [color, backgroundColor, borderTopColor, boxShadow]
        }),
      )
    let blue, red, unchangedRoles, blueContent, redContent, cool, warm
    for (const scenario of [
      'normalbetrieb',
      'wasserknappheit',
      'angriffsalarm',
      'angriffsalarm-puls',
    ]) {
      await page.goto('storybook/?path=/story/kolonie-frosthafen--' + scenario)
      await expect(story.getByRole('heading', { name: 'Frosthafen' })).toBeVisible()
      const warning = story.getByText('Wasser reicht noch 6 Stunden')
      const attack = story.getByText('Angriff auf Frosthafen')
      const hasAttack = scenario.startsWith('angriffsalarm')
      await expect(warning).toHaveCount(scenario === 'normalbetrieb' ? 0 : 1)
      await expect(attack).toHaveCount(hasAttack ? 1 : 0)
      await expect(cards).toHaveCount(2)
      const projection = await checkProjection(story, 4)
      if (hasAttack) await expect(story.locator('.game-attack + .holo-card dl')).toHaveCount(1)
      if (scenario === 'wasserknappheit') cool = projection
      if (scenario === 'angriffsalarm') {
        warm = projection
        expectRelit(cool, warm)
      }
      if (scenario === 'angriffsalarm-puls') expect(projection).toEqual(warm)
      // Start with reduced motion. The experiment must match static red at full intensity.
      const [frame, fleetFrame] = await cardFrames()
      expect(fleetFrame).toEqual(frame)
      expect(frame).toMatchObject({ animationName: 'none', opacity: '1' })
      if (scenario === 'normalbetrieb') {
        blue = frame
        continue
      }
      const roles = await colours('.game-warning, .game-link, .text-warning')
      const contentStyles = await colours(
        '.holo-card:has(> .card-title) :is(.game-meter, .border-line, .game-action, strong, dd, .text-muted)',
      )
      expect(contentStyles).toHaveLength(9)
      if (!hasAttack) {
        expect(frame).toEqual(blue)
        unchangedRoles = roles
        blueContent = contentStyles
      } else {
        expect(roles).toEqual(unchangedRoles)
        await expect(story.locator('.game-attack')).toHaveCSS('border-top-color', initial)
        await expect(story.locator('.game-attack svg')).toBeVisible()
        await expect(attack).toBeVisible()
      }
      if (scenario === 'angriffsalarm') {
        red = frame
        redContent = contentStyles
        for (const key of ['edge', 'background', 'glow', 'title'])
          expect(red[key]).not.toBe(blue[key])
        contentStyles.forEach((value, i) => expect(value).not.toEqual(blueContent[i]))
      }
      const pulse = scenario === 'angriffsalarm-puls'
      if (pulse) {
        expect(frame).toEqual(red)
        expect(contentStyles).toEqual(redContent)
      }
      await page.emulateMedia({ reducedMotion: 'no-preference' })
      if (pulse) {
        await expectSynchronousPulse(story.locator('.holo-pulse'))
      } else {
        expect(await cardFrames()).toEqual([frame, frame])
      }
      if (hasAttack) await expect(story.locator('.game-attack')).toHaveCSS('animation-name', 'none')
      await expect(warning).toBeVisible()
      await checkCardLayout()
      await capture(scenario === 'angriffsalarm' ? 'attack' : scenario)
      if (mobile) {
        await page.setViewportSize({ width: 320, height: 844 })
        await checkCardLayout()
      }
      const summary = story.locator('.game-warning summary')
      await summary.press('Enter')
      await expect(story.getByText(/Fehlmenge 60/)).toBeVisible()
      await summary.press('Enter')
      await page.keyboard.press('Tab')
      await expect(story.locator('.game-action')).toBeFocused()
      await page.keyboard.press('Enter')
      await expect(story.getByRole('table', { name: 'Flottenbewegungen' })).toBeVisible()
      expect(await cardFrames()).toEqual([blue])
      await expect(story.locator('.holo-pulse, .emergency-light, .game-attack')).toHaveCount(0)
      await expect(story.locator('dl[aria-label="Ressourcen"] .cf-inset')).toHaveCount(4)
      await expect(story.locator('.holo-card')).toHaveCount(1)
      if (mobile) await page.setViewportSize({ width, height: 844 })
      await page.emulateMedia({ reducedMotion: 'reduce' })
    }
    await checkDisplays(page, story, mobile, capture)
    await page.goto('storybook/?path=/story/kolonie-frosthafen--wasserknappheit')
    const gameMenu = story.getByRole('button', { name: 'Spielmenü' })
    const gameLink = (name) => story.getByRole('link', { name, exact: true })
    await expect(story.getByRole('heading', { name: 'Frosthafen' })).toBeVisible()
    await expect(story.locator('.stars')).toHaveCSS('animation-name', 'none')
    await capture('colony')
    if (mobile) await gameMenu.tap()
    await expect(gameLink('Übersicht')).toHaveAttribute('aria-current', 'page')
    await expect(gameLink('Übersicht')).toHaveCSS('flex-direction', 'row')
    await expect(gameLink('Flotten')).toHaveCSS('flex-direction', 'row-reverse')
    await expect(gameLink('Profil')).toHaveCSS('flex-direction', 'row')
    const colony = story.getByRole('combobox', { name: 'Kolonie' })
    await colony.selectOption('Ignis Prime')
    if (mobile) {
      await colony.press('Escape')
      await expect(gameMenu).toBeFocused()
    }
    await story.getByRole('link', { name: /Flotten verwalten/ }).click()
    await expect(story.getByRole('table', { name: 'Flottenbewegungen' })).toBeVisible()
    await capture('fleet')
    if (mobile) await gameMenu.tap()
    await expect(gameLink('Flotten')).toHaveAttribute('aria-current', 'page')
    await gameLink('Übersicht').click()
    await expect(story.getByRole('heading', { name: 'Ignis Prime' })).toBeVisible()
    await expect(story.locator('.holo-card').first().getByText('Ignis Prime · Lager')).toBeVisible()
    if (mobile) await expect(gameMenu).toHaveAttribute('aria-expanded', 'false')
    await page.emulateMedia({ reducedMotion: 'no-preference' })
    await page.goto('storybook/?path=/story/kolonie-holocard--frosthafen')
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
