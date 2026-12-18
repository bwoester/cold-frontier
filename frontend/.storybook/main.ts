import type { StorybookConfig } from '@storybook/vue3-vite'

export default {
  framework: '@storybook/vue3-vite',
  core: { disableProjectJson: true },
  stories: ['../src/**/*.stories.ts'],
  async viteFinal(config) {
    config.publicDir = false
    // Keep the application devtools overlay out of component previews.
    config.plugins = config.plugins?.flat().filter(
      plugin => !(plugin && 'name' in plugin && plugin.name === 'vite-plugin-vue-devtools'),
    )
    // Vue docgen includes absolute component paths in the static bundle.
    config.plugins?.push({
      name: 'relative-story-sources',
      apply: 'build',
      renderChunk(code) {
        return code.replaceAll(process.cwd().replaceAll('\\', '/') + '/', './')
      },
    })
    return config
  },
} satisfies StorybookConfig
