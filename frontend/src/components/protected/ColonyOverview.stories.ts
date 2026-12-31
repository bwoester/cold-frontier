import type { Meta, StoryObj } from '@storybook/vue3-vite'
import { computed } from 'vue'
import { Anvil, Box, Cable, CircuitBoard, Diamond, Flame, Layers, Wrench } from '@lucide/vue'
import GameDashboard from '../../views/protected/GameDashboard.vue'
import ColonyOverview from './ColonyOverview.vue'
import ProtectedLayout from './ProtectedLayout.vue'
import ExampleIndicators from './ExampleIndicators.vue'
import { colonies } from './gameNavigationData'
import { resources } from './colonyResources'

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

// Keep attacks tied to the same targets across colony and route changes.
type Scenario = { frosthafen: boolean; ignis: boolean; pulse: boolean }
const meta = {
  title: 'Kolonie/Frosthafen',
  args: { frosthafen: false, ignis: false, pulse: false },
  argTypes: {
    frosthafen: { name: 'Angriff auf Frosthafen', control: 'boolean' },
    ignis: { name: 'Angriff auf Ignis Prime', control: 'boolean' },
    pulse: { name: 'Puls', control: 'boolean' },
  },
  render: (args, { parameters }) => ({
    components: { ColonyOverview, ProtectedLayout, ExampleIndicators },
    setup: () => ({
      args,
      attacks: computed(() =>
        colonies.filter(
          (name) =>
            (name === 'Frosthafen' && args.frosthafen) || (name === 'Ignis Prime' && args.ignis),
        ),
      ),
      stocks: parameters.dense ? dense : undefined,
      indicators: parameters.indicators,
    }),
    template: `
      <ProtectedLayout v-slot="{ colony }" :attacks="attacks" :pulse="args.pulse">
        <ColonyOverview :colony="colony" :stocks="stocks">
          <template v-if="indicators" #indicators><ExampleIndicators /></template>
        </ColonyOverview>
      </ProtectedLayout>`,
  }),
} satisfies Meta<Scenario>

export default meta
type Story = StoryObj<typeof meta>
export const Normalbetrieb: Story = {
  parameters: { controls: { disable: true } },
  render: () => ({ components: { GameDashboard }, template: '<GameDashboard />' }),
}
export const Angriffsalarm: Story = {
  name: 'Angriffsalarm · Statisches Rot',
  args: { frosthafen: true },
}
export const AngriffsalarmPuls: Story = {
  name: 'Angriffsalarm · Pulsierendes Rot',
  args: { frosthafen: true, pulse: true },
}
export const Imperium: Story = {
  name: 'Imperium · Angriffe auf Kolonien',
  args: { ignis: true },
}
export const Flotten: Story = {
  name: 'Flotten · Ignis Prime unter Angriff',
  args: { ignis: true, pulse: true },
  play: async ({ canvas, userEvent }) => {
    const menu = canvas.queryByRole('button', { name: 'Spielmenü' })
    if (menu) await userEvent.click(menu)
    await userEvent.selectOptions(canvas.getByRole('combobox', { name: 'Kolonie' }), 'Ignis Prime')
    await userEvent.click(canvas.getByRole('link', { name: 'Flotten' }))
  },
}
export const Lager: Story = {
  name: '12 Vorräte · Eisblau',
  parameters: { dense: true },
}
export const LagerPuls: Story = {
  name: '12 Vorräte · Angriff mit Puls',
  args: { frosthafen: true, pulse: true },
  parameters: { dense: true },
}
export const Kennzahlen: Story = {
  name: '12 Vorräte · Beispielkennzahlen',
  parameters: { dense: true, indicators: true },
}
