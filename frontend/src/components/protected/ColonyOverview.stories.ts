import type { Meta, StoryObj } from '@storybook/vue3-vite'
import ColonyOverview from './ColonyOverview.vue'
import ProtectedLayout from './ProtectedLayout.vue'
import { colonies } from './gameNavigationData'
import './ColonyOverview.stories.css'

const meta = {
  title: 'Kolonie/Frosthafen',
  component: ColonyOverview,
  args: { colony: colonies[0], waterShortage: true, underAttack: false },
  argTypes: { colony: { table: { disable: true } } },
  render: (args, { parameters }) => ({
    components: { ColonyOverview, ProtectedLayout },
    setup: () => ({ args, pulse: parameters.pulse }),
    template: `
      <ProtectedLayout v-slot="{ colony }">
        <ColonyOverview v-bind="args" :colony="colony" :class="{ 'frosthafen-pulse': pulse }" />
      </ProtectedLayout>`,
  }),
} satisfies Meta<typeof ColonyOverview>

export default meta
type Story = StoryObj<typeof meta>
export const Normalbetrieb: Story = { args: { waterShortage: false } }
export const Wasserknappheit: Story = { name: 'Eisblau · Wasserknappheit' }
export const Angriffsalarm: Story = {
  name: 'Angriffsalarm · Statisches Rot',
  args: { underAttack: true },
}
export const AngriffsalarmPuls: Story = {
  name: 'Angriffsalarm · Pulsierendes Rot',
  args: { underAttack: true },
  parameters: { pulse: true },
}
