import type { Meta, StoryObj } from '@storybook/vue3-vite'
import HoloCard from './HoloCard.vue'
import StarsBackground from '../../StarsBackground.vue'

const meta = {
  title: 'Kolonie/HoloCard',
  component: HoloCard,
  args: { title: 'Frosthafen', accent: 'all' },
  argTypes: {
    accent: { control: 'select', options: ['all', 'none', 'top', 'bottom', 'left', 'right'] },
  },
  render: args => ({
    components: { HoloCard, StarsBackground },
    setup: () => ({ args }),
    template: `
      <main class="relative isolate grid min-h-screen place-items-center p-4">
        <StarsBackground />
        <div class="w-full max-w-md">
          <HoloCard v-bind="args">
            <div class="flex justify-between gap-4">
              <span>Wasservorrat</span>
              <strong class="tabular-nums">360</strong>
            </div>
            <details class="mt-4 border-t border-cyan-300/20 pt-3">
              <summary class="cursor-pointer text-cyan-200">Versorgung prüfen</summary>
              <p class="mt-3">Zufluss 40/h · Verbrauch 100/h</p>
              <p class="text-amber-300">Bei gleichbleibendem Verbrauch und Zufluss reicht der Vorrat noch 6 Stunden.</p>
            </details>
          </HoloCard>
        </div>
      </main>`,
  }),
} satisfies Meta<typeof HoloCard>

export default meta
type Story = StoryObj<typeof meta>
export const Frosthafen: Story = {}
export const OhneEckakzente: Story = { args: { accent: 'none' } }
export const OhneTitel: Story = { args: { title: '' } }
