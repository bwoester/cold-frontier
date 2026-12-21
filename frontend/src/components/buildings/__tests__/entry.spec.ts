import { mount } from '@vue/test-utils'
import { expect, test } from 'vitest'
import catalog from '../../../../../tooling/generated/players.json'
import BuildingEncyclopediaEntry from '../BuildingEncyclopediaEntry.vue'

test('shows localized text, ordered voices and survives an unavailable image', async () => {
  const entry = catalog[0]!
  const wrapper = mount(BuildingEncyclopediaEntry, { props: { entry, artwork: 'missing.webp' } })
  expect(wrapper.get('img').attributes('alt')).toBe(entry.title)
  await wrapper.get('img').trigger('error')
  expect(wrapper.get('.monogram').text()).toBe('IM')
  expect(wrapper.findAll('[aria-label="Dialogue"] li').map((line) => line.text())).toEqual(
    entry.dialogue.map((line) => expect.stringContaining(line.text)),
  )
  const title = 'Eisengewinnungsanlage'
  await wrapper.setProps({ entry: { ...entry, title, comments: undefined, dialogue: undefined } })
  expect(wrapper.get('h2').text()).toBe(title)
  expect(wrapper.find('ol').exists()).toBe(false)
  expect(wrapper.text()).toContain(entry.description)
})
