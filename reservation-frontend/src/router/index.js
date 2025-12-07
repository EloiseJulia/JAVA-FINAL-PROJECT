import { createRouter, createWebHistory } from 'vue-router'
import RestaurantList from '../views/RestaurantList.vue'
import ReservationForm from '../views/ReservationForm.vue'
import Login from '../views/Login.vue'
import AdminDashboard from '../views/AdminDashboard.vue'
import CustomerDashboard from '../views/CustomerDashboard.vue'

const routes = [
  {
    path: '/',
    name: 'RestaurantList',
    component: RestaurantList
  },
  {
    path: '/login',
    name: 'Login',
    component: Login
  },
  {
    path: '/admin',
    name: 'AdminDashboard',
    component: AdminDashboard
  },
  {
    path: '/profile',
    name: 'CustomerDashboard',
    component: CustomerDashboard
  },
  {
    path: '/reserve/:id',
    name: 'ReservationForm',
    component: ReservationForm,
    props: true
  }
]

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes
})

export default router
