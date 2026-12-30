import type { Meta, StoryObj } from '@storybook/vue3-vite'
import ResourceComparison from './ResourceComparison.vue'

const meta = {
  title: 'Kolonie/Ressourcenvergleich',
  component: ResourceComparison,
  args: {
    surface: 'continuous',
    count: 4,
    metrics: false,
    waterShortage: false,
    first: 'resources',
    lighting: 'ice',
  },
  parameters: { controls: { disable: true } },
} satisfies Meta<typeof ResourceComparison>

export default meta
type Story = StoryObj<typeof meta>
export const Ressourcen: Story = { name: '4 · Ressourcen zuerst' }
export const Panorama: Story = { name: '4 · Panorama zuerst', args: { first: 'panorama' } }
export const Dicht: Story = { name: '12 · Durchgehend', args: { count: 12 } }
export const DichtPanorama: Story = {
  name: '12 · Panorama zuerst',
  args: { count: 12, first: 'panorama' },
}
export const Felder: Story = { name: '12 · Einzelfelder', args: { count: 12, surface: 'insets' } }
export const Kennzahlen: Story = { name: '12 + Kennzahlen', args: { count: 12, metrics: true } }
export const Alarm: Story = { name: '12 · Angriff', args: { count: 12, lighting: 'attack' } }
export const Puls: Story = { name: '12 · Angriff mit Puls', args: { count: 12, lighting: 'pulse' } }
