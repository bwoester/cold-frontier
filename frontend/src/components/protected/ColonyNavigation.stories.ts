import type { Meta, StoryObj } from '@storybook/vue3-vite'
import { expect } from 'storybook/test'
import { gameCanvas } from '../gameCanvas'
import ColonyNavigation from './ColonyNavigation.vue'

const meta = {
  title: 'Navigation/ColonyNavigation',
  id: 'navigation-gamenavigation', // Keep the published Cold Frontier link.
  component: ColonyNavigation,
  decorators: [gameCanvas],
  render: () => ({
    components: { ColonyNavigation },
    template: '<ColonyNavigation class="mx-auto max-w-64" />',
  }),
} satisfies Meta<typeof ColonyNavigation>

export default meta
export const ColdFrontier: StoryObj<typeof meta> = {
  play: async ({ canvas, userEvent }) => {
    const openMenu = async () => {
      const button = canvas.queryByRole('button', { name: 'Spielmenü' })
      if (button && button.getAttribute('aria-expanded') === 'false') await userEvent.click(button)
    }
    await openMenu()
    const colony = canvas.getByRole('combobox', { name: 'Kolonie' })
    await userEvent.selectOptions(colony, 'Ignis Prime')
    await userEvent.click(canvas.getByRole('link', { name: 'Flotten' }))
    await openMenu()
    await expect(canvas.getByRole('link', { name: 'Flotten' })).toHaveAttribute(
      'aria-current',
      'page',
    )
    await expect(colony).toHaveDisplayValue('Ignis Prime')
    await userEvent.selectOptions(colony, 'Frosthafen')
    await userEvent.click(canvas.getByRole('link', { name: 'Übersicht' }))
    await openMenu()
  },
}
