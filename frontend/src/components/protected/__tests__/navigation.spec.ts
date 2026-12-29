import { flushPromises, mount } from '@vue/test-utils'
import { expect, test, vi } from 'vitest'
import App from '../../../App.vue'
import router from '../../../router'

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
