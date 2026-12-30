import type { Meta, StoryObj } from '@storybook/vue3-vite'
import { Anvil, Box, Cable, CircuitBoard, Diamond, Flame, Layers, Wrench } from '@lucide/vue'
import GameDashboard from '../../views/protected/GameDashboard.vue'
import ColonyOverview from './ColonyOverview.vue'
import ProtectedLayout from './ProtectedLayout.vue'
import ExampleIndicators from './ExampleIndicators.vue'
import EmpireNavigationExample from './EmpireNavigationExample.vue'
import { colonies } from './gameNavigationData'
import { resources } from './colonyResources'
import './ColonyNavigation.stories.css'

// Sample data only. Include a balanced rate and a deficit under both lights.
const dense = {
  ...resources,
  water: { ...resources.water, production: 40 },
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
  args: { colony: colonies[0], underAttack: false, pulse: false },
  argTypes: { colony: { table: { disable: true } }, stocks: { table: { disable: true } } },
  render: (args, { parameters }) => ({
    components: { ColonyOverview, ProtectedLayout, ExampleIndicators },
    setup: () => ({
      args,
      stocks: parameters.dense ? dense : undefined,
      indicators: parameters.indicators,
      navigation: parameters.navigation,
    }),
    template: `
      <ProtectedLayout v-slot="{ colony }" :class="navigation">
        <ColonyOverview v-bind="args" :colony="colony" :stocks="stocks">
          <template v-if="indicators" #indicators><ExampleIndicators /></template>
        </ColonyOverview>
      </ProtectedLayout>`,
  }),
} satisfies Meta<typeof ColonyOverview>

export default meta
type Story = StoryObj<typeof meta>
export const Normalbetrieb: Story = {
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
export const NavigationA: Story = {
  name: 'Navigation A · Ruhige Fläche',
  parameters: { navigation: 'nav-review' },
}
export const NavigationB: Story = {
  name: 'Navigation B · Lichtkante',
  parameters: { navigation: 'nav-review nav-edge' },
}
export const NavigationC: StoryObj<typeof EmpireNavigationExample> = {
  name: 'Navigation C · Imperium',
  args: { underAttack: false, ignis: false, pulse: false },
  argTypes: {
    underAttack: { name: 'Angriff auf Frosthafen', control: 'boolean' },
    ignis: { name: 'Angriff auf Ignis Prime', control: 'boolean' },
    pulse: { name: 'Puls', control: 'boolean' },
  },
  render: (args) => ({
    components: { EmpireNavigationExample },
    setup: () => ({ args }),
    template: '<EmpireNavigationExample v-bind="args" />',
  }),
}
export const Lager: Story = {
  name: '12 Vorräte · Eisblau',
  parameters: { dense: true },
}
export const LagerPuls: Story = {
  name: '12 Vorräte · Angriff mit Puls',
  args: { underAttack: true, pulse: true },
  parameters: { dense: true },
}
export const Kennzahlen: Story = {
  name: '12 Vorräte · Beispielkennzahlen',
  parameters: { dense: true, indicators: true },
}
