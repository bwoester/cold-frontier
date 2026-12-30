import type { Meta, StoryObj } from '@storybook/vue3-vite'
import HoloCard from './HoloCard.vue'
import ResourcePanel from '../ResourcePanel.vue'
import { resources } from '../colonyResources'
import { gameCanvas } from '../../gameCanvas'

const meta = {
  title: 'Kolonie/HoloCard',
  component: HoloCard,
  decorators: [gameCanvas],
  args: { title: 'Frosthafen', accent: 'all' },
  argTypes: {
    accent: { control: 'select', options: ['all', 'none', 'top', 'bottom', 'left', 'right'] },
  },
  render: (args) => ({
    components: { HoloCard, ResourcePanel },
    setup: () => ({ args, resources }),
    template: `
      <HoloCard v-bind="args">
        <ResourcePanel :resources="resources" />
      </HoloCard>`,
  }),
} satisfies Meta<typeof HoloCard>

export default meta
type Story = StoryObj<typeof meta>
export const Frosthafen: Story = {}
export const Neutral: Story = { parameters: { starfield: false } }
export const OhneEckakzente: Story = { args: { accent: 'none' } }
export const OhneTitel: Story = { args: { title: '' } }
