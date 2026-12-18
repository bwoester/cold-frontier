import type { Meta, StoryObj } from '@storybook/vue3-vite'
import StarsBackground from './StarsBackground.vue'

export default {
  title: 'Atmosphäre/Sternenhimmel',
  component: StarsBackground,
  decorators: [() => ({ template: '<div class="relative isolate min-h-screen"><story /></div>' })],
} satisfies Meta<typeof StarsBackground>

export const Sternenfeld: StoryObj<typeof StarsBackground> = {}
