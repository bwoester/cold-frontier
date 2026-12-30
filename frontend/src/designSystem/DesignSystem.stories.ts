import type { Meta, StoryObj } from '@storybook/vue3-vite'
import { useArgs } from 'storybook/preview-api'
import Playground from './HoloCardPlayground.vue'
import DesignSystem from './DesignSystem.vue'

const meta = {
  title: 'Design System',
  component: DesignSystem,
} satisfies Meta<typeof DesignSystem>

export default meta
export const Overview: StoryObj<typeof meta> = {}

export const HoloCardPlayground: StoryObj<typeof Playground> = {
  name: 'HoloCard Playground',
  args: {
    title: '',
    accent: 'all',
    light: 'Ice',
    custom: '#b591ff',
    strength: 45,
    scanlines: true,
    pulse: false,
    period: 5,
    backdrop: 'Sterne',
    padding: 'Auto',
  },
  argTypes: {
    title: { name: 'Titel', control: 'text' },
    accent: {
      name: 'Eckakzente',
      control: 'select',
      options: ['all', 'none', 'top', 'bottom', 'left', 'right'],
    },
    light: { name: 'Licht', control: 'inline-radio', options: ['Ice', 'Attack', 'Custom'] },
    custom: { name: 'Eigene Farbe', control: 'color', if: { arg: 'light', eq: 'Custom' } },
    strength: { name: 'Stärke (%)', control: { type: 'range', min: 0, max: 100, step: 1 } },
    scanlines: { name: 'Scanlinien', control: 'boolean' },
    pulse: { name: 'Puls', control: 'boolean' },
    period: {
      name: 'Periode (s)',
      control: { type: 'range', min: 2, max: 10, step: 1 },
      if: { arg: 'pulse' },
    },
    backdrop: { name: 'Hintergrund', control: 'inline-radio', options: ['Sterne', 'Neutral'] },
    padding: { name: 'Innenabstand', control: 'select', options: ['Auto', 'tight', 'gap', 'pad'] },
  },
  render: (args) => {
    const [, , resetArgs] = useArgs()
    return {
      components: { Playground },
      setup: () => ({ args, reset: () => resetArgs() }),
      template: '<Playground v-bind="args" @reset="reset" />',
    }
  },
}
