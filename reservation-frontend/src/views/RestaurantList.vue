<template>
  <div>
    <!-- Hero Section -->
    <div class="bg-primary text-white py-5 mb-5 text-center hero-section">
      <div class="container">
        <h1 class="display-4 fw-bold mb-3">Find Your Perfect Table</h1>
        <p class="lead mb-0 opacity-75">Discover top-rated restaurants and book instantly.</p>
      </div>
    </div>

    <div class="container mb-5">
      <div v-if="loading" class="text-center py-5">
        <div class="spinner-border text-primary" role="status" style="width: 3rem; height: 3rem;">
          <span class="visually-hidden">Loading...</span>
        </div>
        <p class="mt-3 text-muted">Finding the best spots for you...</p>
      </div>

      <div v-else class="row row-cols-1 row-cols-md-3 g-4">
        <div class="col" v-for="restaurant in restaurants" :key="restaurant.id">
          <div class="card h-100 border-0 shadow-sm hover-shadow transition-all">
            <!-- Visual Header (Placeholder for Image) -->
            <div :class="['card-img-top d-flex align-items-center justify-content-center text-white', getBgClass(restaurant.name)]" style="height: 200px;">
              <div class="text-center">
                <div class="display-1 mb-0">{{ getIcon(restaurant.name) }}</div>
              </div>
            </div>
            
            <div class="card-body p-4">
              <div class="d-flex justify-content-between align-items-start mb-2">
                 <h5 class="card-title fw-bold text-dark mb-0">{{ restaurant.name }}</h5>
                 <span class="badge bg-light text-dark border">4.8 <span class="text-warning">★</span></span>
              </div>
              <p class="card-text text-muted small mb-3">
                <i class="bi bi-geo-alt-fill text-danger me-1"></i> {{ restaurant.address }}
              </p>
              <div class="d-flex align-items-center text-secondary small mb-3">
                 <i class="bi bi-clock me-2"></i>
                 <span>{{ formatTime(restaurant.openingTime) }} - {{ formatTime(restaurant.closingTime) }}</span>
              </div>
              <div class="mt-auto">
                <router-link :to="{ name: 'ReservationForm', params: { id: restaurant.id }}" class="btn btn-outline-primary w-100 fw-semibold">
                  Book Now
                </router-link>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue';
import api from '../services/api';

const restaurants = ref([]);
const loading = ref(true);

const getIcon = (name) => {
  if (name.toLowerCase().includes('sushi')) return '🍣';
  if (name.toLowerCase().includes('burger')) return '🍔';
  if (name.toLowerCase().includes('wok') || name.toLowerCase().includes('chinese')) return '🥡';
  return '🍽️';
};

const getBgClass = (name) => {
  if (name.toLowerCase().includes('sushi')) return 'bg-danger'; // Red for Sushi
  if (name.toLowerCase().includes('burger')) return 'bg-warning'; // Orange for Burger
  return 'bg-dark'; // Dark for others
};

const formatTime = (timeStr) => {
  if (!timeStr) return '';
  // timeStr is "10:00:00"
  const [hour, minute] = timeStr.split(':');
  const h = parseInt(hour, 10);
  const ampm = h >= 12 ? 'PM' : 'AM';
  const h12 = h % 12 || 12;
  return `${h12}:${minute} ${ampm}`;
};

onMounted(async () => {
  try {
    const response = await api.getRestaurants();
    restaurants.value = response.data;
  } catch (error) {
    console.error('Failed to load restaurants:', error);
  } finally {
    loading.value = false;
  }
});
</script>

<style scoped>
.hero-section {
  background: linear-gradient(135deg, #0d6efd 0%, #0a58ca 100%);
}
.hover-shadow:hover {
  transform: translateY(-5px);
  box-shadow: 0 1rem 3rem rgba(0,0,0,.175)!important;
}
.transition-all {
  transition: all 0.3s ease;
}
.card-img-top {
    border-radius: calc(0.375rem - 1px) calc(0.375rem - 1px) 0 0;
}
</style>
