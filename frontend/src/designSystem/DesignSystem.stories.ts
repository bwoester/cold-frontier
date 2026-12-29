import type { Meta, StoryObj } from '@storybook/vue3-vite'
import DesignSystem from './DesignSystem.vue'

const meta = {
  title: 'Design System',
  component: DesignSystem,
} satisfies Meta<typeof DesignSystem>

export default meta
export const Overview: StoryObj<typeof meta> = {}
