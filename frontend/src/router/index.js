import { createRouter, createWebHistory } from 'vue-router';
import HomePage from '../pages/HomePage.vue';
import LoginPage from '../pages/LoginPage.vue';
import MyReservationsPage from '../pages/MyReservationsPage.vue';
import AnalyticsPage from '../pages/AnalyticsPage.vue';

const routes = [
  { path: '/', redirect: '/restaurants' },
  { path: '/login', component: LoginPage },
  { path: '/restaurants', component: HomePage },
  { path: '/my-reservations', component: MyReservationsPage },
  { path: '/analytics', component: AnalyticsPage }
];

const router = createRouter({
  history: createWebHistory(),
  routes
});

export default router;


