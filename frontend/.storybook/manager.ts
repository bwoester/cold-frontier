import { addons } from 'storybook/manager-api'
import { create } from 'storybook/theming/create'

addons.setConfig({
  layoutCustomisations: {
    showPanel: ({ storyId }, visible) => {
      if (storyId === 'design-system--holo-card-playground') return true
      // The comparisons use their own in-canvas controls.
      if (
        storyId === 'design-system--overview' ||
        storyId?.startsWith('kolonie-displayvergleich--') ||
        storyId?.startsWith('kolonie-ressourcenvergleich--') ||
        storyId === 'kolonie-frosthafen--wasserknappheit' ||
        storyId?.startsWith('kolonie-frosthafen--angriffsalarm')
      )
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
