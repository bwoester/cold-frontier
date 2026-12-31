import { expect } from '@playwright/test'

// A single CSS opacity animation per halo, with no clock on the parent or content.
export async function expectSynchronousPulse(group, seconds = 5) {
  const count = await group.locator('.holo-card').count()
  expect(count).toBeGreaterThan(1)
  const aligned = () =>
    group.evaluate(
      (el) => el.getAnimations({ subtree: true }).filter((a) => a.startTime === 0).length,
    )
  await expect.poll(aligned).toBe(count)
  // Reinsert an existing card with its Vue listeners, after the others have started.
  await group.evaluate(async (el) => {
    const card = el.querySelector('.holo-card')
    const anchor = document.createComment('late display')
    card.replaceWith(anchor)
    await new Promise((resolve) => requestAnimationFrame(() => requestAnimationFrame(resolve)))
    anchor.replaceWith(card)
  })
  await expect.poll(aligned).toBe(count)
  const { animations, levels } = await group.evaluate((el) => {
    const all = el.getAnimations({ subtree: true })
    const animations = all.map((a) => ({
      pseudo: a.effect.pseudoElement,
      duration: a.effect.getTiming().duration,
      properties: Object.keys(a.effect.getKeyframes()[0]).filter(
        (key) => !['offset', 'computedOffset', 'easing', 'composite'].includes(key),
      ),
    }))
    const cards = [...el.querySelectorAll('.holo-card')]
    const levels = [0, 0.25, 0.5].map((stage) => {
      for (const a of all) {
        a.pause()
        a.currentTime = a.effect.getTiming().duration * stage
      }
      return cards.map((card) => Number(getComputedStyle(card, '::before').opacity))
    })
    return { animations, levels }
  })
  expect(animations).toEqual(
    Array(count).fill({ pseudo: '::before', duration: seconds * 1000, properties: ['opacity'] }),
  )
  for (const [i, level] of [0.4, 0.7, 1].entries()) {
    for (const opacity of levels[i]) expect(opacity).toBeCloseTo(level)
  }
}

// Read real descendants, including both sides of each progress bar and the divider.
export async function checkProjection(story, count, attack) {
  const cards = story.locator('main .holo-card')
  await expect(cards).toHaveCount(4)
  await expect(story.locator('aside .holo-card')).toHaveCount(1)
  await expect(story.locator('.holo-card .holo-card')).toHaveCount(0)
  await expect(cards.first().getByText('Frosthafen · Lager')).toBeVisible()
  // The stocks lead straight into the panorama, with no separate notice or disclosure.
  await expect(story.locator('.holo-card:first-child + .holo-card.flush')).toHaveCount(1)
  await expect(story.locator('main details, main [role="alert"]')).toHaveCount(0)
  await expect(cards.locator('.card-title')).toHaveText(['« Bauaufträge »', '« Flotten »'])
  const panorama = cards.nth(1)
  await expect(panorama).toHaveCSS('padding', '0px')
  await expect(panorama.locator('.corner-accent')).toHaveCount(4)
  await expect(panorama.getByRole('heading', { name: 'Frosthafen' })).toBeVisible()
  const image = panorama.locator('header img')
  await expect.poll(() => image.evaluate((el) => el.naturalWidth)).toBeGreaterThan(0)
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
  const frames = await story.locator('.holo-card').evaluateAll((els) =>
    els.map((el) => {
      const css = getComputedStyle(el)
      const halo = getComputedStyle(el, '::before')
      return [
        css.getPropertyValue('--holo-light'),
        css.borderTopColor,
        halo.boxShadow,
        halo.animationName,
        halo.opacity,
      ]
    }),
  )
  expect(frames).toEqual(Array(5).fill(frames[0]))
  expect(frames[0].slice(-2)).toEqual(['none', '1'])

  const light = await story
    .locator('html')
    .evaluate(
      (el, token) => getComputedStyle(el).getPropertyValue(token),
      attack ? '--cf-attack' : '--cf-ice',
    )
  expect(frames[0][0]).toBe(light)
  return { ...(await checkStocks(cards.first(), count)), overlay, frames }
}

// Inspect the same readings with and without a surrounding HoloCard.
export async function checkStocks(scope, count) {
  const stocks = scope.locator('dl[aria-label="Ressourcen"]')
  const rows = stocks.locator(':scope > div')
  await expect(rows).toHaveCount(count)
  const readings = await rows.evaluateAll((groups) =>
    groups.map((group) => {
      const css = getComputedStyle(group)
      const label = group.querySelector('dt')
      const rate = group.querySelector('dd > .cf-figure')
      const bar = group.querySelector('progress')
      const style = (selector) => getComputedStyle(group.querySelector(selector))
      return {
        name: label.textContent,
        rate: rate.textContent,
        rateColour: getComputedStyle(rate).color,
        value: [group.textContent, bar.value, bar.max],
        light: {
          label: style('dt').color,
          icon: style('svg').color,
          stock: style('strong').color,
          capacity: style('.text-muted').color,
          meter: style('progress').color,
          track: style('progress').backgroundColor,
          contour: style('progress').boxShadow,
        },
        gain: css.getPropertyValue('--cf-gain'),
        unframed:
          css.backgroundColor === 'rgba(0, 0, 0, 0)' &&
          css.backgroundImage === 'none' &&
          css.borderWidth === '0px' &&
          css.borderRadius === '0px',
        overflow: group.scrollWidth - group.clientWidth,
        lines: Math.round(label.offsetHeight / parseFloat(getComputedStyle(label).lineHeight)),
        y: bar.getBoundingClientRect().y,
      }
    }),
  )
  const divider = await rows
    .nth(1)
    .evaluate((el) => getComputedStyle(el, '::before').borderInlineStart)
  expect(divider).toContain('solid')
  for (const [i, row] of readings.entries()) {
    expect(row, row.name).toMatchObject({ unframed: true, overflow: 0, lines: 1 })
    if (i % 2) expect(row.y).toBeCloseTo(readings[i - 1].y)
    if (row.rate.startsWith('-')) {
      await expect(stocks.getByText(row.rate, { exact: true })).toHaveClass(/text-warning/)
    }
    if (row.rate.startsWith('+')) expect(row.rateColour).toBe(row.light.label)
    if (row.rate === '0/h') expect(row.rateColour).toBe(row.light.capacity)
  }
  return { readings, divider }
}

export function expectRelit(cool, warm) {
  expect(warm.divider).not.toBe(cool.divider)
  expect(warm.overlay.tint).not.toBe(cool.overlay.tint)
  expect(warm.readings.map((row) => row.value)).toEqual(cool.readings.map((row) => row.value))
  warm.readings.forEach((row, i) => {
    const original = cool.readings[i]
    for (const key of Object.keys(row.light))
      expect(row.light[key], key).not.toBe(original.light[key])
    expect(row.gain).toBe(original.gain)
    if (row.rate.startsWith('-')) expect(row.rateColour).toBe(original.rateColour)
    else expect(row.rateColour).not.toBe(original.rateColour)
  })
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
      .locator('span.cf-compact.text-accent, span.cf-compact.text-warning')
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
  const changedRates = await rates()
  expect(changedRates[1]).not.toBe(originalRates[1])
  expect([changedRates[0], changedRates[2]]).toEqual([originalRates[0], originalRates[2]])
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

  let ice
  for (const scenario of ['lager', 'lager-puls', 'kennzahlen']) {
    await page.goto('storybook/?path=/story/kolonie-frosthafen--' + scenario)
    await expect(cards).toHaveCount(5)
    if (mobile) await page.setViewportSize({ width: 320, height: 844 })
    const projection = await checkProjection(story, 12, scenario === 'lager-puls')
    const rates = projection.readings.map((row) => row.rate)
    expect(rates).toEqual(expect.arrayContaining(['+40/h', '+120/h', '0/h', '-12/h']))
    const stocks = story.locator('main .holo-card').first()
    await expect(stocks.locator('progress')).toHaveCount(12)
    for (const title of ['Kolonie', 'Spielerkonto']) {
      await expect(stocks.locator('dl[aria-label="' + title + '"]')).toHaveCount(
        scenario === 'kennzahlen' ? 1 : 0,
      )
    }
    await fits()
    if (scenario === 'lager') ice = projection
    else if (scenario === 'lager-puls') {
      expectRelit(ice, projection)
      await page.emulateMedia({ reducedMotion: 'no-preference' })
      await expectSynchronousPulse(story.locator('main').locator('..'))
      await page.emulateMedia({ reducedMotion: 'reduce' })
    } else expect(projection).toEqual(ice)
    if (mobile) {
      await page.setViewportSize({ width: 390, height: 844 })
      await fits()
    }
    await capture(scenario)
  }
}
