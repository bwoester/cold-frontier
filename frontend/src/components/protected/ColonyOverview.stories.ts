import type { Meta, StoryObj } from '@storybook/vue3-vite'
import ColonyOverview from './ColonyOverview.vue'
import ProtectedLayout from './ProtectedLayout.vue'
import { colonies } from './gameNavigationData'

const meta = {
  title: 'Kolonie/Frosthafen',
  component: ColonyOverview,
  args: { colony: colonies[0], waterShortage: true, underAttack: false },
  argTypes: { colony: { table: { disable: true } } },
  render: (args) => ({
    components: { ColonyOverview, ProtectedLayout },
    setup: () => ({ args }),
    template: `
      <ProtectedLayout v-slot="{ colony }">
        <ColonyOverview v-bind="args" :colony="colony" />
      </ProtectedLayout>`,
  }),
} satisfies Meta<typeof ColonyOverview>

export default meta
type Story = StoryObj<typeof meta>
export const Normalbetrieb: Story = { args: { waterShortage: false } }
export const Wasserknappheit: Story = {}
export const Angriffsalarm: Story = { args: { underAttack: true } }
