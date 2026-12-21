import type { Meta, StoryObj } from '@storybook/vue3-vite'
import catalog from '../../../../tooling/generated/players.json'
import BuildingEncyclopediaEntry, { type Entry } from './BuildingEncyclopediaEntry.vue'

const entries: Entry[] = catalog
const entry = entries.find((building) => building.id === 'iron-mine')
const meta = {
  title: 'Encyclopedia/Buildings',
  component: BuildingEncyclopediaEntry,
  parameters: { layout: 'padded' },
  args: { entry },
} satisfies Meta<typeof BuildingEncyclopediaEntry>

export default meta
type Story = StoryObj<typeof meta>

export const IronMine: Story = {}
export const Narrow: Story = {
  decorators: [() => ({ template: '<div style="max-width: 20rem"><story /></div>' })],
}
export const WithoutAdvisorsOrArtwork: Story = {
  args: { entry: entry && { ...entry, comments: undefined, dialogue: undefined } },
}
