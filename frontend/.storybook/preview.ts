import { setup, type Preview } from '@storybook/vue3-vite'
import { createMemoryHistory, createRouter } from 'vue-router'
import FloatingVue from 'floating-vue'
import 'floating-vue/dist/style.css'
import '../src/assets/protected.css'

setup(app => {
  // Prototype navigation stays in the canvas, including logout.
  app.use(createRouter({
    history: createMemoryHistory(),
    routes: [{ path: '/:pathMatch(.*)*', component: { render: () => null } }],
  }))
  app.use(FloatingVue)
})

export default {
  parameters: { layout: 'fullscreen' },
} satisfies Preview
