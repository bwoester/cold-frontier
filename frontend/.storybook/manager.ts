import { addons } from 'storybook/manager-api'
import { create } from 'storybook/theming/create'

addons.setConfig({
  layoutCustomisations: {
    showPanel: ({ storyId }, visible) => {
      // Keep the same canvas size for A, B and C while reviewing the alarm controls.
      if (
        storyId === 'design-system--holo-card-playground' ||
        storyId?.startsWith('kolonie-frosthafen--navigation-')
      )
        return true
      if (storyId === 'design-system--overview' || storyId?.startsWith('kolonie-frosthafen--'))
        return false
      return visible
    },
  },
  theme: create({
    base: 'light',
    brandTitle: '← Cold Frontier',
    brandUrl: '../',
    brandTarget: '_self',
  }),
})
