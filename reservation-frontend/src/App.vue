<script setup>
</script>

<template>
  <div id="app" class="d-flex flex-column min-vh-100">
    <!-- Modern Navbar -->
    <nav class="navbar navbar-expand-lg navbar-dark bg-dark shadow-sm py-3">
      <div class="container">
        <router-link to="/" class="navbar-brand fw-bold text-uppercase tracking-wide">
          <i class="bi bi-calendar-check me-2"></i> ReserveIt
        </router-link>
        <button class="navbar-toggler" type="button" data-bs-toggle="collapse" data-bs-target="#navbarNav">
          <span class="navbar-toggler-icon"></span>
        </button>
        <div class="collapse navbar-collapse justify-content-end" id="navbarNav">
          <ul class="navbar-nav">
            <li class="nav-item">
              <router-link to="/" class="nav-link active">Home</router-link>
            </li>
            <li class="nav-item">
              <router-link to="/login" class="nav-link">Admin Login</router-link>
            </li>
          </ul>
        </div>
      </div>
    </nav>

    <!-- Main Content -->
    <div class="flex-grow-1">
      <router-view />
    </div>

    <!-- Footer -->
    <footer class="bg-light text-center py-4 mt-5 border-top">
      <div class="container text-muted small">
        &copy; 2025 ReserveIt Inc. All rights reserved.
      </div>
    </footer>
  </div>
</template>

<style scoped>
.tracking-wide {
  letter-spacing: 1px;
}
</style>