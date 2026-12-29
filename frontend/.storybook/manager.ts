import { addons } from 'storybook/manager-api'
import { create } from 'storybook/theming/create'

addons.setConfig({
  layoutCustomisations: {
    // Give the scrollable guide the space otherwise occupied by an empty Controls panel.
    showPanel: ({ storyId }, visible) => (storyId === 'design-system--overview' ? false : visible),
  },
  theme: create({
    base: 'light',
    brandTitle: '← Cold Frontier',
    brandUrl: '../',
    brandTarget: '_self',
  }),
})
