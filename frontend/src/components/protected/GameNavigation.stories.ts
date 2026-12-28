import type { Meta, StoryObj } from '@storybook/vue3-vite'
import { expect } from 'storybook/test'
import StarsBackground from '../StarsBackground.vue'
import GameNavigation from './GameNavigation.vue'
import GameNavigationV5 from './GameNavigationV5.vue'
import ColonyNavigation from './ColonyNavigation.vue'
import NavigationStudy from './NavigationStudy.vue'

const meta = {
  title: 'Navigation/GameNavigation',
  component: NavigationStudy,
  decorators: [
    () => ({
      components: { StarsBackground },
      template: `
        <main class="relative isolate grid min-h-screen justify-items-center content-start p-3">
          <StarsBackground />
          <story />
        </main>`,
    }),
  ],
  argTypes: {
    columns: { control: 'inline-radio', options: [1, 2] },
  },
} satisfies Meta<typeof NavigationStudy>

export default meta
type Story = StoryObj<typeof meta>

export const Prototyp: StoryObj<typeof GameNavigation> = {
  render: () => ({ components: { GameNavigation }, template: '<GameNavigation />' }),
  parameters: { controls: { disable: true } },
}

export const ImSpiel: StoryObj<typeof GameNavigationV5> = {
  render: () => ({ components: { GameNavigationV5 }, template: '<GameNavigationV5 />' }),
  parameters: { controls: { disable: true } },
}

const checkNavigation: Story['play'] = async ({ canvas, userEvent }) => {
  const colony = canvas.getByRole('combobox', { name: /Active colony/i })
  await userEvent.selectOptions(colony, canvas.getByRole('option', { name: /Ignis Prime/ }))
  await expect(colony).toHaveDisplayValue(/Ignis Prime/)
  await userEvent.selectOptions(colony, canvas.getByRole('option', { name: /Borealis VI/ }))
  const buildings = canvas.getByRole('link', { name: 'Buildings' })
  await userEvent.click(buildings)
  await expect(buildings).toHaveAttribute('aria-current', 'page')
}

export const Liste: Story = { args: { columns: 1 }, play: checkNavigation }
export const Kompakt: Story = { args: { columns: 2 }, play: checkNavigation }

const study = {
  parameters: { controls: { exclude: ['columns'] } },
  argTypes: {
    variant: { control: 'radio', options: ['IceWars Modern', 'Cold Frontier'] },
    alternating: { name: 'Gruppen abwechselnd ausrichten', control: 'boolean' },
  },
  render: (args) => ({
    components: { ColonyNavigation },
    setup: () => ({ args }),
    template: '<ColonyNavigation v-bind="args" />',
  }),
  play: async ({ canvas, userEvent }) => {
    const fleet = canvas.getByRole('link', { name: 'Flotten' })
    await userEvent.click(fleet)
    await expect(fleet).toHaveAttribute('aria-current', 'page')
    await userEvent.click(canvas.getByRole('link', { name: 'Übersicht' }))
  },
} satisfies StoryObj<typeof ColonyNavigation>

export const IceWarsModern: StoryObj<typeof ColonyNavigation> = {
  ...study,
  name: 'IceWars Modern',
  args: { variant: 'IceWars Modern', alternating: true },
}
export const ColdFrontier: StoryObj<typeof ColonyNavigation> = {
  ...study,
  args: { variant: 'Cold Frontier', alternating: false },
}
