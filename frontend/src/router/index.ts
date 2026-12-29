import { createRouter, createWebHistory } from 'vue-router'

import { gamePages } from '../components/protected/gameNavigationData'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/',
      name: 'home',
      component: () => import('../views/public/HomePage.vue'),
    },
    {
      path: '/login',
      name: 'login',
      component: () => import('../views/public/LoginPage.vue'),
    },
    {
      path: '/register',
      name: 'register',
      component: () => import('../views/public/RegisterPage.vue'),
    },
    ...gamePages.map((page) => ({
      ...page,
      component: () => import('../views/protected/GameDashboard.vue'),
    })),
    // The prototype has no authenticated session yet.
    { path: '/logout', redirect: '/' },
  ],
  scrollBehavior(to) {
    if (to.hash) {
      return {
        el: to.hash,
        behavior: 'smooth',
      }
    }
    return { top: 0 }
  },
})

export default router
