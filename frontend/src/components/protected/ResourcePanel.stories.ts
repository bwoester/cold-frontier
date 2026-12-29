import type { Meta, StoryObj } from '@storybook/vue3-vite'
import { gameCanvas } from '../gameCanvas'
import { resources } from './colonyResources'
import ResourcePanel from './ResourcePanel.vue'

const meta = {
  title: 'Kolonie/ResourcePanel',
  component: ResourcePanel,
  decorators: [gameCanvas],
  args: { resources },
  argTypes: { resources: { control: false } },
} satisfies Meta<typeof ResourcePanel>

export default meta
type Story = StoryObj<typeof meta>
export const Frosthafen: Story = {}
export const Neutral: Story = { parameters: { starfield: false } }
