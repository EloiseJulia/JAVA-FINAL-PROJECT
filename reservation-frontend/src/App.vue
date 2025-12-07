<script setup>
import { ref, watchEffect } from 'vue';
import { useRouter, useRoute } from 'vue-router';

const router = useRouter();
const route = useRoute();
const isLoggedIn = ref(false);
const userRole = ref('');

// Reactive check for auth status whenever route changes
watchEffect(() => {
  // Accessing route.path makes this re-run on route change
  const path = route.path; 
  isLoggedIn.value = !!localStorage.getItem('userToken');
  userRole.value = localStorage.getItem('userRole') || '';
});

const logout = () => {
  localStorage.removeItem('userToken');
  localStorage.removeItem('userRole');
  localStorage.removeItem('customerId');
  isLoggedIn.value = false;
  userRole.value = '';
  router.push('/login');
};
</script>

<template>
  <div id="app" class="d-flex flex-column min-vh-100 bg-white">
    <!-- Modern Navbar (Uber Eats Style) -->
    <nav class="navbar navbar-expand-lg navbar-light bg-white sticky-top py-3 border-bottom">
      <div class="container">
        <router-link to="/" class="navbar-brand fw-bold fs-3 text-dark">
          Reserve<span class="text-success">Eats</span>
        </router-link>
        
        <button class="navbar-toggler border-0" type="button" data-bs-toggle="collapse" data-bs-target="#navbarNav">
          <span class="navbar-toggler-icon"></span>
        </button>
        
        <div class="collapse navbar-collapse justify-content-end" id="navbarNav">
          <ul class="navbar-nav align-items-center gap-3">
             <li class="nav-item">
              <router-link to="/" class="btn btn-light rounded-pill px-3 fw-bold border-0">
                <i class="bi bi-geo-alt-fill me-1"></i> Los Angeles
              </router-link>
            </li>
            
            <template v-if="!isLoggedIn">
              <li class="nav-item">
                <router-link to="/login" class="btn btn-dark rounded-pill px-4 fw-bold">
                  Log in
                </router-link>
              </li>
              <li class="nav-item">
                <router-link to="/reserve/1" class="btn btn-success rounded-pill px-3 fw-bold text-white">
                  Sign up
                </router-link>
              </li>
            </template>

            <template v-else>
              <li class="nav-item">
                <router-link v-if="userRole === 'ADMIN'" to="/admin" class="btn btn-outline-dark rounded-pill px-3 fw-bold">
                  Admin Dashboard
                </router-link>
                <router-link v-else to="/profile" class="btn btn-outline-success rounded-pill px-3 fw-bold">
                  My Profile
                </router-link>
              </li>
              <li class="nav-item">
                <button @click="logout" class="btn btn-link text-muted text-decoration-none fw-bold">
                  Logout
                </button>
              </li>
            </template>
          </ul>
        </div>
      </div>
    </nav>

    <!-- Main Content -->
    <div class="flex-grow-1">
      <router-view />
    </div>

    <!-- Footer -->
    <footer class="bg-white text-dark py-5 border-top">
      <div class="container">
        <div class="row g-4">
          <div class="col-md-4">
            <h5 class="fw-bold mb-3">ReserveEats</h5>
            <p class="text-muted small">Best local restaurants delivered to your table.</p>
          </div>
          <div class="col-md-4">
             <h6 class="fw-bold">Get Help</h6>
             <ul class="list-unstyled text-muted small mt-2">
               <li><a href="#" class="text-decoration-none text-muted">Read FAQs</a></li>
               <li><a href="#" class="text-decoration-none text-muted">View all cities</a></li>
             </ul>
          </div>
        </div>
        <div class="border-top mt-4 pt-4 text-muted small">
          &copy; 2025 ReserveEats Inc.
        </div>
      </div>
    </footer>
  </div>
</template>

<style scoped>
.tracking-wide {
  letter-spacing: 1px;
}
</style>