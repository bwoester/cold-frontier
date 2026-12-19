import type { Meta, StoryObj } from '@storybook/vue3-vite'
import { expect, fireEvent } from 'storybook/test'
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
  name: 'Hourly rate and cumulative extraction',
  play: async ({ canvas, userEvent }) => {
    await fireEvent.input(canvas.getByRole('slider'), { target: { value: '150' } })
    await userEvent.click(canvas.getByRole('button', { name: 'Total rate' }))
    await expect(canvas.getByText(/B has extracted more ice overall/)).toBeVisible()
  },
}
