import type { Meta, StoryObj } from '@storybook/vue3-vite'
import { gameCanvas } from '../gameCanvas'
import catalog from '../../../../tooling/generated/players.json'
import BuildingEncyclopediaEntry, { type Entry } from './BuildingEncyclopediaEntry.vue'

const entries: Entry[] = catalog
const entry = entries.find((building) => building.id === 'iron-mine')
const meta = {
  title: 'Encyclopedia/Buildings',
  component: BuildingEncyclopediaEntry,
  decorators: [gameCanvas],
  args: { entry },
} satisfies Meta<typeof BuildingEncyclopediaEntry>

export default meta
type Story = StoryObj<typeof meta>

export const IronMine: Story = {}
export const Neutral: Story = { parameters: { starfield: false } }
export const Narrow: Story = {
  decorators: [() => ({ template: '<div class="mx-auto max-w-xs"><story /></div>' })],
}
export const WithoutAdvisorsOrArtwork: Story = {
  args: { entry: entry && { ...entry, comments: undefined, dialogue: undefined } },
}
