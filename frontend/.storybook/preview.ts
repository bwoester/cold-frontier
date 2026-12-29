import { setup, type Preview } from '@storybook/vue3-vite'
import { createMemoryHistory, createRouter } from 'vue-router'
import { gamePages } from '../src/components/protected/gameNavigationData'
import '../src/assets/theme.css'

setup((app) => {
  // Story interactions stay inside the canvas, including logout.
  app.use(
    createRouter({
      history: createMemoryHistory(),
      routes: [
        { path: '/', redirect: '/game' },
        ...gamePages.map((page) => ({ ...page, component: { render: () => null } })),
        { path: '/logout', redirect: '/game' },
      ],
    }),
  )
})

export default {
  parameters: { layout: 'fullscreen' },
} satisfies Preview
