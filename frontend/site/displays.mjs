import { expect } from '@playwright/test'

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
          period: halo.animationDuration,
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
  expect(red).toMatchObject({ light: attack, strength: '100%', lines: 'none', period: '0s' })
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
  await expect
    .poll(async () => (await projections()).map((p) => p.period))
    .toEqual(['2s', '2s', '0s'])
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
  const stockColours = () =>
    stocks
      .locator('progress, .text-warning, .text-gain')
      .evaluateAll((els) => els.map((el) => getComputedStyle(el).color))
  const originalColours = await stockColours()
  const menu = (name) => story.getByRole('combobox', { name })
  await menu('Ressourcen').selectOption('shared')
  await expect(cards).toHaveCount(3)
  await expect(cards.first().locator('.cf-inset')).toHaveCount(4)
  await expect(stocks).toHaveText(stockText)
  await expect(cards.locator('.holo-card')).toHaveCount(0)
  expect((await projections())[0]).toEqual(reference)
  await menu('Beleuchtung').selectOption({ label: 'Angriff' })
  await expect(story.locator('.game-attack')).toBeVisible()
  expect((await projections()).map((p) => p.glow)).toEqual([red.glow, red.glow, red.glow])
  expect(await stockColours()).toEqual(originalColours)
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
  if (mobile) await page.setViewportSize({ width: 390, height: 844 })
}
