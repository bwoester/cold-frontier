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
  // Read the actual nested elements, including the SVG and both sides of each progress bar.
  const stockColours = () =>
    stocks.locator('.cf-inset').evaluateAll((groups) =>
      groups.map((group) => {
        const style = (selector) => getComputedStyle(group.querySelector(selector))
        return {
          label: style('dt').color,
          icon: style('svg').color,
          stock: style('strong').color,
          capacity: style('.text-muted').color,
          meter: style('progress').color,
          track: style('progress').backgroundColor,
          contour: style('progress').boxShadow,
          line: getComputedStyle(group).borderTopColor,
          fill: getComputedStyle(group).backgroundColor,
        }
      }),
    )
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
  const cool = await stockColours()
  await menu('Beleuchtung').selectOption({ label: 'Angriff' })
  await expect(story.locator('.game-attack')).toBeVisible()
  expect((await projections()).map((p) => p.glow)).toEqual([red.glow, red.glow, red.glow])
  const warm = await stockColours()
  expect(warm).toHaveLength(4)
  warm.forEach((group, i) => {
    for (const key of Object.keys(group)) expect(group[key], key).not.toBe(cool[i][key])
  })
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
  expect(await stockColours()).toEqual(cool)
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
    expect(await stockColours()).toEqual(alarm ? warm : cool)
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
}
