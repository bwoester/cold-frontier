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
    setup: () => ({ args, lighting: parameters.lighting }),
    template: `
      <ProtectedLayout v-slot="{ colony }">
        <ColonyOverview v-bind="args" :colony="colony" :data-frosthafen-light="lighting" />
      </ProtectedLayout>`,
  }),
} satisfies Meta<typeof ColonyOverview>

export default meta
type Story = StoryObj<typeof meta>
export const Normalbetrieb: Story = { args: { waterShortage: false } }
export const Wasserknappheit: Story = {}

// Keep the original export for existing links to the reference.
export const Angriffsalarm: Story = {
  name: 'A · Angriffsalarm',
  args: { underAttack: true },
}
export const AngriffsalarmDezent: Story = {
  name: 'B · Dezentes Rot',
  args: { underAttack: true },
  parameters: { lighting: 'subtle' },
}
export const AngriffsalarmStark: Story = {
  name: 'C · Starkes Rot',
  args: { underAttack: true },
  parameters: { lighting: 'strong' },
}
export const AngriffsalarmPuls: Story = {
  name: 'D · Langsamer Puls',
  args: { underAttack: true },
  parameters: { lighting: 'pulse' },
}
