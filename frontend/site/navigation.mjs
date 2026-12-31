import { expect } from '@playwright/test'

export async function checkNavigation(page, story, mobile, capture) {
  const menu = story.getByRole('button', { name: 'Spielmenü' })
  const colony = story.getByRole('combobox', { name: 'Kolonie' })
  const link = (name) => story.getByRole('link', { name, exact: true })
  const open = async () => {
    if (mobile) {
      await expect(menu).toHaveAttribute('aria-expanded', 'false')
      await menu.tap()
      await expect(menu).toHaveAttribute('aria-expanded', 'true')
    }
  }
  const go = async (target) => {
    if (mobile) {
      await target.tap()
      await expect(menu).toBeFocused()
    } else {
      await target.press('Enter')
    }
  }
  const checkSelection = async (name, alarm) => {
    const current = link(name)
    await expect(current).toHaveAttribute('aria-current', 'page')
    await expect(current).toHaveCSS('font-weight', '700')
    const style = () =>
      current.evaluate((el) => {
        const css = getComputedStyle(el)
        return {
          label: css.color,
          icon: getComputedStyle(el.querySelector('svg')).color,
          marker: getComputedStyle(el, '::before').backgroundColor,
          background: css.backgroundColor,
          selection: css.getPropertyValue('--cf-selection'),
        }
      })
    const normal = await style()
    const ice = await story
      .locator('html')
      .evaluate((el) => getComputedStyle(el).getPropertyValue('--cf-selection'))
    const attack = await story
      .locator('html')
      .evaluate((el) => getComputedStyle(el).getPropertyValue('--cf-attack'))
    expect(normal.selection).toBe(alarm ? attack : ice)
    expect(normal.icon).toBe(normal.label)
    if (alarm) {
      await expect(colony).toHaveCSS('color', normal.label)
      await expect(story.locator('aside header svg').first()).toHaveCSS('color', normal.marker)
      expect(normal.marker).not.toBe(normal.label)
    } else {
      expect(normal.marker).toBe(normal.label)
    }
    if (!mobile) {
      await current.hover()
      await expect(current).toHaveCSS('text-decoration-line', 'none')
      const hovered = await style()
      expect(hovered.background).not.toBe(normal.background)
      expect(hovered).toEqual({ ...normal, background: hovered.background })
      await page.mouse.move(0, 0)
    }
    return normal
  }

  await page.goto('storybook/?path=/story/kolonie-frosthafen--imperium&args=pulse:true')
  const status = story.getByRole('status')
  await expect(status).toHaveText('Angriff auf Ignis Prime')
  await expect(status).toBeInViewport({ ratio: 1 })
  const cards = story.locator('.holo-card')
  const stocks = story.locator('main .holo-card').first()
  await expect(stocks).toBeInViewport({ ratio: 1 })
  const lights = () =>
    cards.evaluateAll((elements) =>
      elements.map((el) => {
        const css = getComputedStyle(el)
        const light = css.getPropertyValue('--holo-light')
        const animations = el
          .getAnimations({ subtree: true })
          .filter((a) => a.effect.pseudoElement === '::before')
        return {
          light:
            light === css.getPropertyValue('--cf-attack')
              ? 'red'
              : light === css.getPropertyValue('--cf-ice')
                ? 'ice'
                : light,
          starts: animations.map((a) => a.startTime),
        }
      }),
    )
  const ice = { light: 'ice', starts: [] }
  const steady = { light: 'red', starts: [] }
  const pulse = { light: 'red', starts: [0] }
  // With reduced motion only the navigation shows steady red on safe Frosthafen.
  await expect.poll(lights).toEqual([steady, ice, ice, ice, ice])
  await capture('imperium')
  await open()
  await expect(colony).toHaveValue('Frosthafen')
  await expect(link('Übersicht')).toHaveCSS('flex-direction', 'row')
  await expect(link('Flotten')).toHaveCSS('flex-direction', 'row-reverse')
  await expect(link('Profil')).toHaveCSS('flex-direction', 'row')
  const options = colony.locator('option')
  await expect(options).toHaveText(['Frosthafen', '⚠ Angriff · Ignis Prime', 'Verdant Echo'])
  await colony.press('Tab')
  await expect(link('Übersicht')).toBeFocused()
  await expect(link('Übersicht')).toHaveCSS('outline-color', 'rgb(255, 255, 255)')
  await expect(link('Übersicht')).toHaveCSS('outline-style', 'solid')
  await expect(link('Übersicht')).toHaveCSS('outline-width', '2px')
  const red = await checkSelection('Übersicht', true)
  await capture('imperium-menu')
  await page.emulateMedia({ reducedMotion: 'no-preference' })
  await expect.poll(lights).toEqual([pulse, ice, ice, ice, ice])
  await colony.selectOption('Ignis Prime')
  if (mobile) await colony.press('Escape')
  await expect(stocks.getByText('Ignis Prime · Lager')).toBeVisible()
  await expect.poll(lights).toEqual(Array(5).fill(pulse))
  const position = await stocks.boundingBox()
  await open()
  await go(link('Flotten'))
  await expect(story.getByRole('table', { name: 'Flottenbewegungen' })).toBeVisible()
  await expect.poll(lights).toEqual(Array(3).fill(pulse))
  expect(await stocks.boundingBox()).toEqual(position)
  await capture('imperium-flotten')
  await page.emulateMedia({ reducedMotion: 'reduce' })
  await expect.poll(lights).toEqual(Array(3).fill(steady))
  await open()
  await expect(colony).toHaveValue('Ignis Prime')
  expect(await checkSelection('Flotten', true)).toEqual(red)
  await colony.selectOption('Verdant Echo')
  await expect(stocks.getByText('Verdant Echo · Lager')).toBeVisible()
  await expect.poll(lights).toEqual([steady, ice, ice])

  if (!mobile) {
    // Wait for both the canvas and the manager URL before changing another control.
    const frosthafen = page.locator('label[for="control-frosthafen"]')
    await frosthafen.click()
    await expect(status).toHaveText('Angriff auf 2 Kolonien')
    await expect(page).toHaveURL(/frosthafen:/)
    await expect(options).toHaveText([
      '⚠ Angriff · Frosthafen',
      '⚠ Angriff · Ignis Prime',
      'Verdant Echo',
    ])
    await page.locator('label[for="control-ignis"]').click()
    await expect(status).toHaveText('Angriff auf Frosthafen')
    await expect(page).toHaveURL(/ignis:/)
    await expect(options).toHaveText(['⚠ Angriff · Frosthafen', 'Ignis Prime', 'Verdant Echo'])
    await expect.poll(lights).toEqual([steady, ice, ice])
    await frosthafen.click()
    await expect(status).toBeEmpty()
    await expect(page).not.toHaveURL(/frosthafen:/)
    await expect(options).toHaveText(['Frosthafen', 'Ignis Prime', 'Verdant Echo'])
    await expect.poll(lights).toEqual(Array(3).fill(ice))
    await expect(colony).toHaveValue('Verdant Echo')
    const blue = await checkSelection('Flotten', false)
    expect(blue.background).not.toBe(red.background)
    expect(blue.label).not.toBe(red.label)
  } else {
    await link('Flotten').press('Escape')
    await expect(menu).toBeFocused()
    await page.setViewportSize({ width: 320, height: 480 })
    await open()
    await go(link('Übersicht'))
    await open()
    // A long native label keeps the warning at the front and its value intact.
    const name = 'Frosthafen am Südpol · Forschungsstation Nord'
    await colony.evaluate(
      (select, label) => select.add(new Option('⚠ Angriff · ' + label, label)),
      name,
    )
    await colony.selectOption(name)
    const title = story.getByRole('heading', { name })
    await expect(title).toBeVisible()
    await expect(colony).toHaveCSS('text-overflow', 'ellipsis')
    for (const element of [title, story.locator('aside'), story.locator('main')]) {
      expect(await element.evaluate((el) => el.scrollWidth <= el.clientWidth)).toBe(true)
    }
    await link('Allianzen').press('Tab')
    await expect(link('Abmelden')).toBeFocused()
    await expect(link('Abmelden')).toBeInViewport({ ratio: 1 })
    await page.keyboard.press('Tab')
    await expect(story.locator('.game-action')).toBeFocused()
    await story.locator('.game-action').click({ trial: true })
    await page.setViewportSize({ width: 390, height: 844 })
  }
}
