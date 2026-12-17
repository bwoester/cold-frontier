import type { StorybookConfig } from '@storybook/vue3-vite'

export default {
  framework: '@storybook/vue3-vite',
  stories: ['../src/**/*.stories.ts'],
  async viteFinal(config) {
    // Keep the application devtools overlay out of component previews.
    config.plugins = config.plugins?.flat().filter(
      plugin => !(plugin && 'name' in plugin && plugin.name === 'vite-plugin-vue-devtools'),
    )
    return config
  },
} satisfies StorybookConfig
