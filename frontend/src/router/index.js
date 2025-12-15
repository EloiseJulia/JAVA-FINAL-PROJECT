import { createRouter, createWebHistory } from 'vue-router'
import Home from '../views/Home.vue'
import Login from '../views/Login.vue'
import Reservations from '../views/Reservations.vue'
import MainLayout from '../layouts/MainLayout.vue'

const routes = [
  {
    path: '/',
    component: MainLayout,
    meta: { requiresAuth: true },
    children: [
      {
        path: '',
        name: 'Home',
        component: Home
      },
      {
        path: 'reservations',
        name: 'Reservations',
        component: Reservations
      }
    ]
  },
  {
    path: '/login',
    name: 'Login',
    component: Login
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// Navigation guard for auth
router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('accessToken')
  
  // Redirect to login if route requires auth and no token
  if (to.meta.requiresAuth && !token) {
    next('/login')
  }
  // Redirect to home if already logged in and trying to access login page
  else if (to.path === '/login' && token) {
    next('/')
  }
  else {
    next()
  }
})

export default router

