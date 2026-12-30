import { expect } from '@playwright/test'

// Seek the shared clock, so a late joiner or an out-of-phase display fails deterministically.
export async function expectSynchronousPulse(group, seconds = 5) {
  await expect(group).toHaveCSS('animation-duration', seconds + 's')
  const levels = await group.evaluate(async (el) => {
    const [clock] = el.getAnimations()
    await clock.ready
    clock.pause()
    const cards = [...el.querySelectorAll('.holo-card')]
    return [0, 0.25, 0.5].map((stage) => {
      clock.currentTime = clock.effect.getTiming().duration * stage
      return cards.map((card) => Number(getComputedStyle(card, '::before').opacity))
    })
  })
  const [low, middle, high] = levels
  expect(low.length).toBeGreaterThan(1)
  expect(low.every((value) => value === 0.4)).toBe(true)
  expect(middle[0]).toBeCloseTo(0.7)
  expect(new Set(middle).size).toBe(1)
  expect(high.every((value) => value === 1)).toBe(true)
}

// Read the actual nested elements, including the SVG and both sides of each progress bar.
function stockColours(stocks) {
  return stocks.locator(':scope > div').evaluateAll((groups) =>
    groups.map((group) => {
      const style = (selector) => getComputedStyle(group.querySelector(selector))
      const neutral = {
        label: style('dt').color,
        icon: style('svg').color,
        stock: style('strong').color,
        capacity: style('.text-muted').color,
        meter: style('progress').color,
        track: style('progress').backgroundColor,
        contour: style('progress').boxShadow,
      }
      if (!group.classList.contains('cf-inset')) return neutral
      return {
        ...neutral,
        line: getComputedStyle(group).borderTopColor,
        fill: getComputedStyle(group).backgroundColor,
      }
    }),
  )
}

// Use the published manager controls, not a second set of inputs inside the story.
export async function checkDisplays(page, story, mobile, capture) {
  const cards = story.locator('.holo-card')
  const control = (name) => page.locator('#control-' + name)
  const readouts = story.locator('output')
  const fits = async () => {
    expect(await story.locator('html').evaluate((el) => el.scrollWidth <= el.clientWidth)).toBe(
      true,
    )
  }
  const projections = () =>
    cards.evaluateAll((elements) =>
      elements.map((el) => {
        const css = getComputedStyle(el)
        const halo = getComputedStyle(el, '::before')
        return {
          light: css.getPropertyValue('--holo-light'),
          strength: css.getPropertyValue('--holo-strength'),
          edge: css.borderTopColor,
          glow: halo.boxShadow,
          opacity: halo.opacity,
          lines: css.backgroundImage,
          padding: css.paddingTop,
        }
      }),
    )

  await page.goto('storybook/?path=/story/design-system--holo-card-playground')
  await expect(cards).toHaveCount(3)
  const reference = (await projections()).at(-1)
  expect(await projections()).toEqual([reference, reference, reference])
  await expect(readouts.last()).not.toBeEmpty()
  const standard = await readouts.last().innerText()
  const rates = () =>
    story
      .locator('.text-gain, .text-warning')
      .evaluateAll((els) => els.map((el) => getComputedStyle(el).color))
  const originalRates = await rates()
  expect(originalRates).toHaveLength(3)
  const action = cards.first().locator('summary')
  await action.press('Enter')
  await expect(action).toBeFocused()
  await expect(action.locator('..')).toHaveAttribute('open', '')
  const focus = await action.evaluate((el) => getComputedStyle(el).outline)
  expect(focus).toContain('solid')
  await action.press('Enter')
  await fits()
  await capture('playground')
  if (mobile) {
    await page.setViewportSize({ width: 320, height: 844 })
    await page.getByRole('button', { name: 'Open addon panel' }).tap()
  }
  await expect(control('title')).toBeVisible()
  await control('light-1').press('Space')
  await control('strength').press('End')
  await control('accent').selectOption('top')
  await control('title').fill('Frosthafen')
  await control('scanlines').press('Space')
  await control('padding').selectOption('tight')
  await control('backdrop-1').press('Space')
  await control('pulse').press('Space')
  await control('period').press('Home')
  if (mobile) await page.getByRole('button', { name: 'Close addon panel' }).tap()
  await expect(story.locator('.stars')).toHaveCount(0)
  await expect(cards.locator('.card-title')).toHaveCount(2)
  await expect(cards.locator('.corner-accent')).toHaveCount(8)
  await expect(cards.last().locator('.corner-accent')).toHaveCount(4)
  const attack = await story
    .locator('html')
    .evaluate((el) => getComputedStyle(el).getPropertyValue('--cf-attack'))
  const [red, second, outside] = await projections()
  expect(outside).toEqual(reference)
  expect(second).toEqual(red)
  expect(red).toMatchObject({ light: attack, strength: '100%', lines: 'none', opacity: '1' })
  expect(red.padding).not.toBe(reference.padding)
  expect(red.glow).not.toBe(reference.glow)
  const reading = [attack, red.strength, red.padding].join(' · ')
  await expect(readouts).toHaveText([reading, reading, standard])
  expect(await rates()).toEqual(originalRates)
  await action.press('Enter')
  await expect(action).toHaveCSS('outline', focus)
  await action.press('Enter')
  await fits()
  await page.emulateMedia({ reducedMotion: 'no-preference' })
  await expectSynchronousPulse(story.locator('.holo-pulse'), 2)
  expect((await projections()).at(-1)).toEqual(reference)
  await page.emulateMedia({ reducedMotion: 'reduce' })
  if (!mobile) {
    await control('light-2').press('Space')
    await control('custom').fill('#adff00')
    await control('custom').press('Enter')
    await control('strength').press('Home')
    await expect
      .poll(async () => (await projections()).map((p) => [p.light, p.strength]))
      .toEqual([
        ['#adff00', '0%'],
        ['#adff00', '0%'],
        [reference.light, reference.strength],
      ])
  }
  const reset = story.getByRole('button', { name: 'Zurücksetzen' })
  if (mobile) await reset.tap()
  else await reset.press('Enter')
  await expect(readouts).toHaveText([standard, standard, standard])
  expect(await projections()).toEqual([reference, reference, reference])
  await expect(cards.locator('.corner-accent')).toHaveCount(12)
  await expect(cards.locator('.card-title')).toHaveCount(0)
  await expect(story.locator('.stars')).toHaveCSS('animation-name', 'none')

  if (!mobile) {
    // Change stories via the sidebar without a reload or a reset.
    await control('light-1').press('Space')
    await expect(readouts.first()).toContainText(attack)
    await page.getByText('Overview', { exact: true }).click()
    await expect(story.locator('#Flächen .holo-card').first()).toBeVisible()
    for (const card of await projections()) expect(card.light).toBe(reference.light)
  }

  await page.goto('storybook/?path=/story/kolonie-displayvergleich--raster')
  const stocks = story.locator('dl[aria-label="Ressourcen"]')
  await expect(cards).toHaveCount(2)
  const stockText = await stocks.textContent()
  const statuses = await rates()
  expect(statuses).toHaveLength(4)
  const warning = story.locator('.game-warning')
  const amber = await warning.evaluate((el) => getComputedStyle(el).color)
  const menu = (name) => story.getByRole('combobox', { name })
  await menu('Ressourcen').selectOption('shared')
  await expect(cards).toHaveCount(3)
  await expect(cards.first().locator('.cf-inset')).toHaveCount(4)
  await expect(stocks).toHaveText(stockText)
  await expect(cards.locator('.holo-card')).toHaveCount(0)
  expect((await projections())[0]).toEqual(reference)
  const cool = await stockColours(stocks)
  await menu('Beleuchtung').selectOption({ label: 'Angriff' })
  await expect(story.locator('.game-attack')).toBeVisible()
  expect((await projections()).map((p) => p.glow)).toEqual([red.glow, red.glow, red.glow])
  const warm = await stockColours(stocks)
  expect(warm).toHaveLength(4)
  expectRelit(cool, warm)
  expect(await rates()).toEqual(statuses)
  await expect(warning).toHaveCSS('color', amber)
  if (mobile) {
    const heights = await stocks
      .locator('dd:has(.cf-quantity)')
      .evaluateAll((rows) => rows.map((el) => el.offsetHeight))
    expect(heights).toHaveLength(4)
    expect(new Set(heights).size).toBe(1)
  }
  await fits()
  await menu('Ressourcen').selectOption('ice')
  await menu('Panorama').selectOption({ label: 'Display' })
  await menu('Hintergrund').selectOption({ label: 'Neutral' })
  await expect(story.locator('.stars')).toHaveCount(0)
  await expect(cards.first().getByRole('heading', { name: 'Frosthafen' })).toBeVisible()
  expect((await projections()).map((p) => p.light)).toEqual([
    attack,
    reference.light,
    attack,
    attack,
  ])
  await fits()
  expect(await stockColours(stocks)).toEqual(cool)
  expect(await rates()).toEqual(statuses)
  const pulseGroup = story.locator('.frosthafen-pulse')
  await page.emulateMedia({ reducedMotion: 'no-preference' })
  await menu('Beleuchtung').selectOption('pulse')
  await pulseGroup.evaluate((el) => {
    const [clock] = el.getAnimations()
    clock.pause()
    clock.currentTime = 0
  })
  const opacities = async () => (await projections()).map((p) => p.opacity)
  expect(await opacities()).toEqual(['0.4', '1', '0.4', '0.4'])
  await menu('Panorama').selectOption({ label: 'Panel' })
  await menu('Ressourcen').selectOption('shared')
  await menu('Panorama').selectOption({ label: 'Display' })
  expect(await opacities()).toEqual(['0.4', '0.4', '0.4', '0.4'])
  await expectSynchronousPulse(pulseGroup)
  await page.emulateMedia({ reducedMotion: 'reduce' })
  if (mobile) await page.setViewportSize({ width: 390, height: 844 })

  let iceTint, staticAlarm
  for (const scenario of ['normalbetrieb', 'alarm', 'puls']) {
    await page.goto('storybook/?path=/story/kolonie-displayvergleich--' + scenario)
    await expect(cards).toHaveCount(4)
    const alarm = scenario !== 'normalbetrieb'
    await expect(story.locator('.game-attack')).toHaveCount(alarm ? 1 : 0)
    await expect(warning).toHaveCount(alarm ? 1 : 0)
    await expect(cards.locator('.card-title')).toHaveText(['« Bauaufträge »', '« Flotten »'])
    const frames = await projections()
    for (const frame of frames)
      expect(frame).toMatchObject({
        light: alarm ? attack : reference.light,
        glow: alarm ? red.glow : reference.glow,
        opacity: '1',
      })
    expect(await stockColours(stocks)).toEqual(alarm ? warm : cool)
    const panorama = cards.first()
    await expect(panorama).toHaveCSS('padding', '0px')
    await expect(panorama.locator('.corner-accent')).toHaveCount(4)
    await expect(panorama.getByRole('heading', { name: 'Frosthafen' })).toBeVisible()
    const illustration = panorama.locator('img')
    await expect.poll(() => illustration.evaluate((el) => el.naturalWidth)).toBeGreaterThan(0)
    const overlay = await panorama.evaluate((el) => {
      const img = el.querySelector('img')
      const filter = getComputedStyle(img.parentElement, '::after')
      const corners = getComputedStyle(el.querySelector('.corner-accent'))
      return {
        flush: img.offsetWidth === el.clientWidth && img.offsetHeight === el.clientHeight,
        cornersAbove: Number(corners.zIndex) > 0 && corners.pointerEvents === 'none',
        lines: filter.backgroundImage,
        tint: filter.backgroundColor,
      }
    })
    expect(overlay).toMatchObject({ flush: true, cornersAbove: true })
    expect(overlay.lines).toContain('repeating-linear-gradient')
    expect(overlay.tint).not.toBe('rgba(0, 0, 0, 0)')
    if (!alarm) iceTint = overlay.tint
    else expect(overlay.tint).not.toBe(iceTint)
    if (scenario === 'alarm') staticAlarm = { frames, overlay }
    await fits()
    await capture('displays-' + scenario)
    if (scenario === 'puls') {
      expect({ frames, overlay }).toEqual(staticAlarm)
      await expect(pulseGroup).toHaveCSS('animation-name', 'none')
      await page.emulateMedia({ reducedMotion: 'no-preference' })
      await expectSynchronousPulse(pulseGroup)
      await story.locator('.game-action').press('Enter')
      await expect(cards).toHaveCount(1)
      await expect(pulseGroup).toHaveCSS('animation-name', 'none')
      expect((await projections())[0]).toMatchObject({ light: reference.light, opacity: '1' })
      await page.emulateMedia({ reducedMotion: 'reduce' })
    }
  }

  await checkResourceComparison(page, story, mobile, capture)
}

function expectRelit(cool, warm) {
  expect(warm).toHaveLength(cool.length)
  warm.forEach((group, i) => {
    for (const key of Object.keys(group)) expect(group[key], key).not.toBe(cool[i][key])
  })
}

async function checkResourceComparison(page, story, mobile, capture) {
  await page.goto('storybook/?path=/story/kolonie-ressourcenvergleich--ressourcen')
  const cards = story.locator('.holo-card')
  const stocks = cards.locator('dl[aria-label="Ressourcen"]')
  const rows = stocks.locator(':scope > div')
  const menu = (name) => story.getByRole('combobox', { name })
  const toggle = story.getByRole('button', { name: /Vergleich/ })
  const read = () =>
    rows.evaluateAll((groups) =>
      groups.map((group) => {
        const bar = group.querySelector('progress')
        return [group.textContent, bar.value, bar.max]
      }),
    )
  const separator = () =>
    rows.nth(1).evaluate((el) => getComputedStyle(el, '::before').borderInlineStart)
  const rates = () =>
    stocks
      .locator('.text-gain, .text-warning')
      .evaluateAll((els) => els.map((el) => getComputedStyle(el).color))
  await expect(cards).toHaveCount(4)
  await expect(cards.first().locator('progress')).toHaveCount(4)
  await expect(cards.nth(1).locator('header img')).toBeVisible()
  const original = await read()
  if (mobile) {
    await page.setViewportSize({ width: 320, height: 844 })
    await toggle.tap()
  }
  await menu('Beispieldaten').selectOption({ label: '12 Vorräte' })
  await expect(rows).toHaveCount(12)
  expect((await read()).slice(0, 4)).toEqual(original)
  await story.getByLabel('Kennzahlen').check()
  await story.getByLabel('Wasserknappheit').check()
  await expect(cards.first().locator('dl')).toHaveCount(3)
  await expect(cards.first().locator('progress')).toHaveCount(12)
  const dense = await read()
  const cool = await stockColours(stocks)
  const line = await separator()
  expect(line).toContain('solid')
  const statuses = await rates()
  expect(statuses).toHaveLength(12)
  const continuousHeight = await stocks.evaluate((el) => el.offsetHeight)
  const readings = await rows.evaluateAll((groups) =>
    groups.map((group) => {
      const css = getComputedStyle(group)
      const label = group.querySelector('dt')
      return {
        name: label.textContent,
        unframed:
          css.backgroundColor === 'rgba(0, 0, 0, 0)' &&
          css.backgroundImage === 'none' &&
          css.borderWidth === '0px' &&
          css.borderRadius === '0px',
        overflow: group.scrollWidth - group.clientWidth,
        lines: Math.round(label.offsetHeight / parseFloat(getComputedStyle(label).lineHeight)),
      }
    }),
  )
  for (const { name, unframed, overflow, lines } of readings) {
    expect(unframed, name).toBe(true)
    expect(overflow, name).toBe(0)
    expect(lines, name).toBe(1)
  }
  await menu('Fläche').selectOption('insets')
  await expect(stocks.locator('.cf-inset')).toHaveCount(12)
  expect(await read()).toEqual(dense)
  expect(await stocks.evaluate((el) => el.offsetHeight)).toBeGreaterThan(continuousHeight)
  await menu('Zuerst').selectOption('panorama')
  await expect(cards.first().locator('header img')).toBeVisible()
  await expect(cards.nth(1).locator('.cf-inset')).toHaveCount(12)
  await menu('Fläche').selectOption('continuous')
  await menu('Beleuchtung').selectOption('attack')
  await expect(story.locator('.game-attack')).toContainText('Frosthafen')
  expectRelit(cool, await stockColours(stocks))
  expect(await separator()).not.toBe(line)
  expect(await rates()).toEqual(statuses)
  expect(await read()).toEqual(dense)
  await menu('Zuerst').selectOption('resources')
  await expect(cards.first().locator('progress')).toHaveCount(12)
  await expect(cards.nth(1).locator('header img')).toBeVisible()
  await menu('Beleuchtung').selectOption('pulse')
  const group = story.locator('.frosthafen-pulse')
  await expect(group).toHaveCSS('animation-name', 'none')
  if (mobile) {
    await toggle.tap()
    await page.setViewportSize({ width: 390, height: 844 })
  }
  await capture('shared-resources')
  await page.emulateMedia({ reducedMotion: 'no-preference' })
  await expectSynchronousPulse(group)
  await page.emulateMedia({ reducedMotion: 'reduce' })
}
