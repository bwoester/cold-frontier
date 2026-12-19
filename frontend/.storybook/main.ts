import { resolve } from 'node:path'
import type { StorybookConfig } from '@storybook/vue3-vite'

export default {
  framework: '@storybook/vue3-vite',
  core: { disableProjectJson: true },
  // Vite's public directory is copied separately from the preview build in Storybook 11.
  staticDirs: (dirs = []) =>
    dirs.filter(dir => typeof dir === 'string' || dir.from !== resolve('public')),
  // Keep CLI discovery locally without publishing the optional agent manifest.
  features: (features, { configType }) => ({
    ...features,
    componentsManifest: configType !== 'PRODUCTION',
  }),
  stories: ['../src/**/*.stories.ts'],
  async viteFinal(config) {
    config.publicDir = false
    // Keep the application devtools overlay out of component previews.
    config.plugins = config.plugins?.flat().filter(
      plugin => !(plugin && 'name' in plugin && plugin.name === 'vite-plugin-vue-devtools'),
    )
    return config
  },
} satisfies StorybookConfig
