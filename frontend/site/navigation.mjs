import { expect } from '@playwright/test'
import { expectSynchronousPulse } from './displays.mjs'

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

  for (const variant of ['navigation-a', 'navigation-b', 'navigation-c']) {
    await page.goto('storybook/?path=/story/kolonie-frosthafen--' + variant)
    await expect(story.getByRole('heading', { name: 'Frosthafen' })).toBeVisible()
    await expect(story.locator('main .holo-card').first()).toBeInViewport({ ratio: 1 })
    await open()
    await expect(link('Übersicht')).toHaveCSS('flex-direction', 'row')
    await expect(link('Flotten')).toHaveCSS('flex-direction', 'row-reverse')
    await expect(link('Profil')).toHaveCSS('flex-direction', 'row')
    await colony.selectOption('Ignis Prime')
    await colony.press('Tab')
    await expect(link('Übersicht')).toBeFocused()
    await expect(link('Übersicht')).toHaveAttribute('aria-current', 'page')
    await expect(link('Übersicht')).toHaveCSS('outline-style', 'solid')
    await capture(variant)
    await go(link('Flotten'))
    await expect(story.getByRole('table', { name: 'Flottenbewegungen' })).toBeVisible()
    await open()
    await expect(link('Flotten')).toHaveAttribute('aria-current', 'page')
    await expect(colony).toHaveValue('Ignis Prime')
    if (mobile) {
      await link('Flotten').press('Escape')
      await expect(menu).toBeFocused()
      await open()
    }
    await go(link('Übersicht'))
    await expect(story.getByRole('heading', { name: 'Ignis Prime' })).toBeVisible()
    await open()
    await expect(link('Übersicht')).toHaveAttribute('aria-current', 'page')
    await expect(colony).toHaveValue('Ignis Prime')

    if (mobile) {
      await page.setViewportSize({ width: 320, height: 480 })
      // Supply one oversized option without changing the app's sample colonies.
      const name = 'Frosthafen am Südpol · Forschungsstation Nord'
      await colony.evaluate((select, label) => select.add(new Option(label)), name)
      await colony.selectOption(name)
      const title = story.getByRole('heading', { name })
      await expect(title).toBeVisible()
      for (const element of [title, story.locator('aside'), story.locator('main')]) {
        expect(await element.evaluate((el) => el.scrollWidth <= el.clientWidth)).toBe(true)
      }

      await link('Allianzen').press('Tab')
      await expect(link('Abmelden')).toBeFocused()
      await expect(link('Abmelden')).toBeInViewport({ ratio: 1 })
      await page.keyboard.press('Tab')
      await expect(story.locator('.game-action')).toBeFocused()
      // A sticky menu can cover an element that is technically in the viewport.
      await story.locator('.game-action').click({ trial: true })
      await page.setViewportSize({ width: 390, height: 844 })
    }
  }

  // Start on a safe colony. The empire is already under attack with the menu closed.
  await page.goto(
    'storybook/?path=/story/kolonie-frosthafen--navigation-c&args=ignis:true;pulse:true',
  )
  const status = story.getByRole('status')
  await expect(status).toHaveText('Angriff auf Ignis Prime')
  await expect(status).toBeInViewport({ ratio: 1 })
  const cards = story.locator('.holo-card')
  await expect(cards).toHaveCount(5)
  await expect(cards.locator('.holo-card')).toHaveCount(0)
  const lights = () =>
    cards.evaluateAll((elements) =>
      elements.map((el) => {
        const css = getComputedStyle(el)
        const token = (name) => css.getPropertyValue(name)
        return {
          attack: token('--holo-light') === token('--cf-attack'),
          pulse: getComputedStyle(el, '::before').animationName !== 'none',
        }
      }),
    )
  const ice = { attack: false, pulse: false }
  const alarm = { attack: true, pulse: true }
  // Reduced motion holds the light steady even when the story requests a pulse.
  expect(await lights()).toEqual([{ attack: true, pulse: false }, ice, ice, ice, ice])
  await page.emulateMedia({ reducedMotion: 'no-preference' })
  await expect.poll(lights).toEqual([alarm, ice, ice, ice, ice])
  await capture('navigation-c-empire')
  await open()
  await expect(colony).toHaveValue('Frosthafen')
  await expect(colony.locator('option')).toHaveText([
    'Frosthafen',
    'Ignis Prime · Angriff',
    'Verdant Echo',
  ])
  await colony.selectOption('Ignis Prime')
  if (mobile) await colony.press('Escape')
  await expect(story.getByRole('heading', { name: 'Ignis Prime' })).toBeVisible()
  await expect.poll(lights).toEqual(Array(5).fill(alarm))
  await expectSynchronousPulse(story.locator('main').locator('..'))
  await capture('navigation-c-local')
  await page.emulateMedia({ reducedMotion: 'reduce' })

  if (!mobile) {
    // End the local attack first. The global signal must last until the final target clears.
    const frosthafen = page.locator('label[for="control-underAttack"]')
    await frosthafen.click()
    await expect(status).toHaveText('Angriff auf Frosthafen und Ignis Prime')
    // The preview and manager update separately. Wait for the shareable URL as well.
    await expect(page).toHaveURL(/underAttack:/)
    await page.locator('label[for="control-ignis"]').click()
    await expect(status).toHaveText('Angriff auf Frosthafen')
    await expect(page).not.toHaveURL(/ignis:/)
    await expect.poll(lights).toEqual([{ attack: true, pulse: false }, ice, ice, ice, ice])
    await frosthafen.click()
    await expect(status).toBeEmpty()
    await expect(page).not.toHaveURL(/underAttack:/)
    await expect.poll(lights).toEqual(Array(5).fill(ice))
    await expect(colony).toHaveValue('Ignis Prime')
  }
}
