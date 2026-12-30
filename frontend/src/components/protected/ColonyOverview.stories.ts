import type { Meta, StoryObj } from '@storybook/vue3-vite'
import { Anvil, Box, Cable, CircuitBoard, Diamond, Flame, Layers, Wrench } from '@lucide/vue'
import GameDashboard from '../../views/protected/GameDashboard.vue'
import ColonyOverview from './ColonyOverview.vue'
import ProtectedLayout from './ProtectedLayout.vue'
import ExampleIndicators from './ExampleIndicators.vue'
import { colonies } from './gameNavigationData'
import { normalSupply } from './colonyResources'

// Sample data only. Include a balanced rate and a deficit under both lights.
const dense = {
  ...normalSupply,
  steel: { name: 'Stahl', stock: 2160, production: 36, capacity: 4000, icon: Anvil },
  copper: { name: 'Kupfer', stock: 640, production: 28, capacity: 2000, icon: Cable },
  titanium: { name: 'Titan', stock: 320, production: 12, capacity: 1500, icon: Box },
  quartz: { name: 'Quarz', stock: 1850, production: 24, capacity: 2000, icon: Diamond },
  glass: { name: 'Glas', stock: 930, production: 18, capacity: 1500, icon: Layers },
  tools: { name: 'Werkzeug', stock: 560, production: -12, capacity: 1000, icon: Wrench },
  chips: { name: 'Chips', stock: 170, production: 0, capacity: 1000, icon: CircuitBoard },
  fuel: { name: 'Treibstoff', stock: 3450, production: 42, capacity: 5000, icon: Flame },
}

const meta = {
  title: 'Kolonie/Frosthafen',
  component: ColonyOverview,
  args: { colony: colonies[0], waterShortage: true, underAttack: false },
  argTypes: { colony: { table: { disable: true } }, stocks: { table: { disable: true } } },
  render: (args, { parameters }) => ({
    components: { ColonyOverview, ProtectedLayout, ExampleIndicators },
    setup: () => ({
      args,
      stocks: parameters.dense ? dense : undefined,
      indicators: parameters.indicators,
    }),
    template: `
      <ProtectedLayout v-slot="{ colony }">
        <ColonyOverview v-bind="args" :colony="colony" :stocks="stocks">
          <template v-if="indicators" #indicators><ExampleIndicators /></template>
        </ColonyOverview>
      </ProtectedLayout>`,
  }),
} satisfies Meta<typeof ColonyOverview>

export default meta
type Story = StoryObj<typeof meta>
export const Normalbetrieb: Story = { args: { waterShortage: false } }
// Exercise the actual /game entry point for the default shortage scenario.
export const Wasserknappheit: Story = {
  name: 'Eisblau · Wasserknappheit',
  render: () => ({ components: { GameDashboard }, template: '<GameDashboard />' }),
}
export const Angriffsalarm: Story = {
  name: 'Angriffsalarm · Statisches Rot',
  args: { underAttack: true },
}
export const AngriffsalarmPuls: Story = {
  name: 'Angriffsalarm · Pulsierendes Rot',
  args: { underAttack: true, pulse: true },
}
export const Lager: Story = {
  name: '12 Vorräte · Eisblau',
  args: { waterShortage: false },
  parameters: { dense: true },
}
export const LagerPuls: Story = {
  name: '12 Vorräte · Angriff mit Puls',
  args: { waterShortage: false, underAttack: true, pulse: true },
  parameters: { dense: true },
}
export const Kennzahlen: Story = {
  name: '12 Vorräte · Beispielkennzahlen',
  args: { waterShortage: false },
  parameters: { dense: true, indicators: true },
}
