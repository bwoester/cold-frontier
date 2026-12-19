import type { Meta, StoryObj } from '@storybook/vue3-vite'
import { expect } from 'storybook/test'
import IceExpansion from './IceExpansion.vue'

const meta = {
  title: 'Documentation/Economy/Ice expansion',
  component: IceExpansion,
  parameters: { layout: 'padded' },
} satisfies Meta<typeof IceExpansion>

export default meta
type Story = StoryObj<typeof meta>

export const Stepwise: Story = {}
export const TemporaryReversal: Story = {
  play: async ({ canvas, userEvent }) => {
    await userEvent.selectOptions(canvas.getByRole('combobox'), 'Second mine on day 50')
    await expect(canvas.getByText(/together they trail A/)).toBeVisible()
  },
}
