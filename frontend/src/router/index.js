import { createRouter, createWebHistory } from 'vue-router'
import Home from '../views/Home.vue'
import Login from '../views/Login.vue'
import Reservations from '../views/Reservations.vue'
import AdminReservations from '../views/AdminReservations.vue'
import AdminCustomers from '../views/AdminCustomers.vue'
import MainLayout from '../layouts/MainLayout.vue'
import { useAuthStore } from '../stores/auth'

// 定义所有路由：首页、登录、预订、管理员页面等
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
      },
      {
        path: 'admin/reservations',
        name: 'AdminReservations',
        component: AdminReservations,
        meta: { requiresAdminOrManager: true }
      },
      {
        path: 'admin/customers',
        name: 'AdminCustomers',
        component: AdminCustomers,
        meta: { requiresAdmin: true }
      }
    ]
  },
  {
    path: '/login',
    name: 'Login',
    component: Login
  }
]

// 创建路由实例
const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫：在每次路由跳转前检查登录状态和权限
router.beforeEach((to, from, next) => {
  const authStore = useAuthStore()
  authStore.initFromStorage() // Ensure store is initialized
  
  const token = localStorage.getItem('accessToken')
  
  // Redirect to login if route requires auth and no token
  if (to.meta.requiresAuth && !token) {
    next('/login')
  }
  // Check admin permission
  else if (to.meta.requiresAdmin && !authStore.isAdmin) {
    next('/')
  }
  // Check admin or manager permission
  else if (to.meta.requiresAdminOrManager && !authStore.isAdminOrManager) {
    next('/')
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

