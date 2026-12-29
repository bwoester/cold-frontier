import type { Meta, StoryObj } from '@storybook/vue3-vite'
import GameDashboard from '../../views/protected/GameDashboard.vue'

const meta = {
  title: 'Layout/GameLayout',
  component: GameDashboard,
} satisfies Meta<typeof GameDashboard>

export default meta
export const ColdFrontier: StoryObj<typeof meta> = {}
