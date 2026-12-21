import { mount } from '@vue/test-utils'
import { expect, test } from 'vitest'
import BuildingEncyclopediaEntry from '../BuildingEncyclopediaEntry.vue'

test('shows localized text, ordered voices and survives an unavailable image', async () => {
  const entry = {
    id: 'iron-mine',
    title: 'Iron Mine',
    description: 'Test mine',
    construction: {
      baseGameSeconds: 3,
      planetResources: { iron: 7, energy: 2 },
      population: 4,
      accountCredits: 5,
    },
    productionPerGameHour: { iron: 4173 },
    fixedUpkeepPerGameHour: { energy: 3500 },
    storageCapacity: {},
    comments: [{ speaker: 'quentin-quibble', text: 'A footnote.' }],
    dialogue: [
      { speaker: 'elara-vex', text: 'Ready?' },
      { speaker: 'arminius-von-bolt', text: 'Ready.' },
    ],
  }
  const wrapper = mount(BuildingEncyclopediaEntry, { props: { entry, artwork: 'missing.webp' } })
  expect(wrapper.findAll('dd')[1]?.text()).toBe('7 iron · 2 energy')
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

test('shows the empty selection without a placeholder building', () => {
  const wrapper = mount(BuildingEncyclopediaEntry)
  expect(wrapper.text()).toBe('No building selected.')
  expect(wrapper.find('.entry').exists()).toBe(false)
})
