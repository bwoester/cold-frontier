import { addons } from 'storybook/manager-api'
import { create } from 'storybook/theming/create'

addons.setConfig({
  layoutCustomisations: {
    // Leave room for the guide and both dashboard cards in the lighting comparison.
    showPanel: ({ storyId }, visible) =>
      storyId === 'design-system--overview' ||
      storyId === 'kolonie-frosthafen--wasserknappheit' ||
      storyId?.startsWith('kolonie-frosthafen--angriffsalarm')
        ? false
        : visible,
  },
  theme: create({
    base: 'light',
    brandTitle: '← Cold Frontier',
    brandUrl: '../',
    brandTarget: '_self',
  }),
})
