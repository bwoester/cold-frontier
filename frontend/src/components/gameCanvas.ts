import type { Decorator } from '@storybook/vue3-vite'
import StarsBackground from './StarsBackground.vue'

// A neutral canvas keeps the same width, spacing and base color as the game.
export const gameCanvas: Decorator = (story, { parameters }) => ({
  components: { StarsBackground },
  setup: () => ({ stars: parameters.starfield !== false }),
  template: `
    <main class="relative isolate grid min-h-screen place-items-center p-4">
      <StarsBackground v-if="stars" />
      <div class="w-full min-w-0 max-w-5xl"><story /></div>
    </main>`,
})
