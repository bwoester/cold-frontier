import { addons } from 'storybook/manager-api'
import { create } from 'storybook/theming/create'

addons.setConfig({
  layoutCustomisations: {
    showPanel: ({ storyId }, visible) => {
      if (storyId === 'design-system--holo-card-playground') return true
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
