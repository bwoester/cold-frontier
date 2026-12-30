import type { Meta, StoryObj } from '@storybook/vue3-vite'
import DisplayComparison from './DisplayComparison.vue'

const meta = {
  title: 'Kolonie/Displayvergleich',
  component: DisplayComparison,
  parameters: { controls: { disable: true } },
} satisfies Meta<typeof DisplayComparison>

export default meta
type Story = StoryObj<typeof meta>
export const Raster: Story = { name: 'A · Raster und Panel' }
export const Ressourcen: Story = { name: 'B · Ressourcendisplay', args: { framedResources: true } }
export const Panorama: Story = { name: 'C · Panoramadisplay', args: { framedPanorama: true } }
export const Angriff: Story = {
  name: 'D · Ressourcendisplay bei Angriff',
  args: { framedResources: true, lighting: 'attack' },
}

const overview = { overview: true, framedResources: true, framedPanorama: true }
export const Normalbetrieb: Story = {
  name: 'Gesamtansicht · Normalbetrieb',
  args: overview,
}
export const Alarm: Story = {
  name: 'Gesamtansicht · Statischer Alarm',
  args: { ...overview, lighting: 'attack' },
}
export const Puls: Story = {
  name: 'Gesamtansicht · Pulsierender Alarm',
  args: { ...overview, lighting: 'pulse' },
}
