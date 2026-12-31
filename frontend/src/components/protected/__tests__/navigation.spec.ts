import { flushPromises, mount } from '@vue/test-utils'
import { expect, test, vi } from 'vitest'
import App from '../../../App.vue'
import router from '../../../router'
import { colonies, gamePages } from '../gameNavigationData'
import ProtectedLayout from '../ProtectedLayout.vue'

test('the game keeps a direct fleet link and the selected colony across page changes', async () => {
  const scroll = vi.spyOn(window, 'scrollTo').mockImplementation(() => {})
  await router.push('/game/fleet')
  const app = mount(App, { global: { plugins: [router] } })
  try {
    await flushPromises()
    expect(app.get('main h1').text()).toBe('Flotten')
    expect(app.get('nav [aria-current="page"]').text()).toBe('Flotten')
    expect(app.findAll('nav')).toHaveLength(1)
    for (const link of app.findAll('nav a')) {
      expect(router.resolve(link.attributes('href')!).matched.length).toBeGreaterThan(0)
    }

    await app.get('select').setValue('Verdant Echo')
    await app.get('nav a[href="/game"]').trigger('click')
    await flushPromises()
    expect(app.get('main h1').text()).toBe('Verdant Echo')
    expect(app.get('nav [aria-current="page"]').text()).toBe('Übersicht')
    await router.back()
    await vi.waitFor(() => expect(app.get('main h1').text()).toBe('Flotten'))
    expect(app.get('select').element.value).toBe('Verdant Echo')
  } finally {
    app.unmount()
    scroll.mockRestore()
  }
})

test('each game page keeps the same stock display above its own content', async () => {
  const scroll = vi.spyOn(window, 'scrollTo').mockImplementation(() => {})
  await router.push('/game')
  const app = mount(App, { global: { plugins: [router] } })
  try {
    await app.get('select').setValue('Ignis Prime')
    const stocks = app.get('main .holo-card').element
    for (const { path, name, meta } of gamePages) {
      await router.push(path)
      await flushPromises()
      expect(app.get('main .holo-card').element).toBe(stocks)
      expect(stocks.previousElementSibling).toBeNull()
      expect(stocks.querySelector('strong')?.textContent).toBe('Ignis Prime · Lager')
      expect(stocks.textContent).toContain('Bestand / Kapazität')
      expect(app.findAll('dl[aria-label="Ressourcen"]')).toHaveLength(1)
      expect(stocks.querySelectorAll('progress')).toHaveLength(4)
      expect(app.find('.holo-card .holo-card').exists()).toBe(false)
      expect(app.get('nav [aria-current="page"]').text()).toBe(meta.title)
      if (name !== 'game-dashboard') {
        expect(app.get('main h1').text()).toBe(meta.title)
        expect(app.get('main h1').element.previousElementSibling).toBe(stocks)
      }
    }
  } finally {
    app.unmount()
    scroll.mockRestore()
  }
})

test('the empire counts targets without changing colony values or the current selection', async () => {
  const scroll = vi.spyOn(window, 'scrollTo').mockImplementation(() => {})
  await router.push('/game')
  const layout = mount(ProtectedLayout, {
    props: { attacks: colonies },
    global: { plugins: [router] },
  })
  try {
    const status = layout.get('[role="status"]')
    const picker = layout.get('select')
    expect(status.text()).toBe('Angriff auf 3 Kolonien')
    expect(layout.findAll('option').map((option) => option.element.value)).toEqual(colonies)
    expect(layout.findAll('option').map((option) => option.text())).toEqual(
      colonies.map((name) => '⚠ Angriff · ' + name),
    )
    await picker.setValue('Verdant Echo')
    await layout.setProps({ attacks: ['Frosthafen', 'Ignis Prime'] })
    expect(status.text()).toBe('Angriff auf 2 Kolonien')
    expect(layout.get('aside').classes()).toContain('emergency-light')
    expect(layout.get('main').classes()).not.toContain('emergency-light')
    await layout.setProps({ attacks: ['Ignis Prime'] })
    expect(status.text()).toBe('Angriff auf Ignis Prime')
    await layout.setProps({ attacks: [] })
    expect(status.text()).toBe('')
    expect(layout.find('.emergency-light').exists()).toBe(false)
    expect(picker.element.value).toBe('Verdant Echo')
  } finally {
    layout.unmount()
    scroll.mockRestore()
  }
})
