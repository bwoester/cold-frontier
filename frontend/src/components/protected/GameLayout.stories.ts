import type { Meta, StoryObj } from '@storybook/vue3-vite'
import ColonyNavigation from './ColonyNavigation.vue'
import ColonyOverview from './ColonyOverview.vue'
import StarsBackground from '../StarsBackground.vue'

const meta = {
  title: 'Layout/GameLayout',
  component: ColonyNavigation,
  argTypes: {
    variant: { control: 'inline-radio', options: ['IceWars Modern', 'Cold Frontier'] },
    alternating: { name: 'Gruppen abwechselnd ausrichten', control: 'boolean' },
  },
  render: (args) => ({
    components: { ColonyNavigation, ColonyOverview, StarsBackground },
    setup: () => ({ args }),
    template: `
      <div class="relative isolate min-h-screen">
        <StarsBackground />
        <ColonyNavigation v-bind="args" v-slot="{ colony, page }" class="mx-auto min-h-screen max-w-screen-2xl">
          <ColonyOverview :colony="colony" :page="page" />
        </ColonyNavigation>
      </div>`,
  }),
} satisfies Meta<typeof ColonyNavigation>

export default meta
type Story = StoryObj<typeof meta>
export const IceWarsModern: Story = {
  name: 'IceWars Modern',
  args: { variant: 'IceWars Modern', alternating: true },
}
export const ColdFrontier: Story = { args: { variant: 'Cold Frontier', alternating: false } }
