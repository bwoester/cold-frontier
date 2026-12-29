import type { Meta, StoryObj } from '@storybook/vue3-vite'
import HoloCard from './HoloCard.vue'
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
    components: { HoloCard },
    setup: () => ({ args }),
    template: `
      <div class="mx-auto max-w-md">
          <HoloCard v-bind="args">
            <div class="flex justify-between gap-4">
              <span>Wasservorrat</span>
              <strong class="tabular-nums">360</strong>
            </div>
            <details class="mt-4 border-t border-line pt-3">
              <summary class="cursor-pointer text-ice">Versorgung prüfen</summary>
              <p class="mt-3">Zufluss 40/h · Verbrauch 100/h</p>
              <p class="text-warning">Bei gleichbleibendem Verbrauch und Zufluss reicht der Vorrat noch 6 Stunden.</p>
            </details>
          </HoloCard>
      </div>`,
  }),
} satisfies Meta<typeof HoloCard>

export default meta
type Story = StoryObj<typeof meta>
export const Frosthafen: Story = {}
export const Neutral: Story = { parameters: { starfield: false } }
export const OhneEckakzente: Story = { args: { accent: 'none' } }
export const OhneTitel: Story = { args: { title: '' } }
