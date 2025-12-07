<template>
  <div>
    <!-- Search / Filter Section (Uber Eats Style) -->
    <div class="container mt-4 mb-4">
      <div class="d-flex gap-2 overflow-auto pb-2 hide-scrollbar">
         <button class="btn btn-dark rounded-pill fw-bold px-3 d-flex align-items-center gap-2">
           <i class="bi bi-filter"></i> Filters
         </button>
         <button class="btn btn-light rounded-pill fw-bold px-3 text-nowrap bg-gray">Pickup</button>
         <button class="btn btn-light rounded-pill fw-bold px-3 text-nowrap bg-gray">Over 4.5 <span class="text-warning">★</span></button>
         <button class="btn btn-light rounded-pill fw-bold px-3 text-nowrap bg-gray">Under 30 min</button>
         <button class="btn btn-light rounded-pill fw-bold px-3 text-nowrap bg-gray">Price: $</button>
      </div>
    </div>

    <!-- Main Content -->
    <div class="container mb-5">
      <h3 class="fw-bold mb-4">Popular near you</h3>
      
      <div v-if="loading" class="text-center py-5">
        <div class="spinner-border text-success" role="status" style="width: 3rem; height: 3rem;">
          <span class="visually-hidden">Loading...</span>
        </div>
      </div>

      <div v-else class="row row-cols-1 row-cols-md-3 row-cols-lg-4 g-4">
        <div class="col" v-for="restaurant in restaurants" :key="restaurant.id">
          
          <!-- Clickable Card Wrapper -->
          <router-link :to="{ name: 'ReservationForm', params: { id: restaurant.id }}" class="text-decoration-none text-dark">
            <div class="card h-100 bg-transparent">
              
              <!-- Image Container with Favorite Icon -->
              <div class="restaurant-img-container position-relative bg-light">
                 <img :src="getImage(restaurant.name)" class="restaurant-img" alt="Restaurant Image" loading="lazy">
                 <button class="btn btn-light rounded-circle position-absolute top-0 end-0 m-2 p-2 shadow-sm border-0" style="width: 32px; height: 32px; display: flex; align-items: center; justify-content: center;">
                   <i class="bi bi-heart"></i>
                 </button>
                 <!-- Delivery Time Badge -->
                 <div class="position-absolute bottom-0 end-0 m-2 px-2 py-1 bg-white rounded-pill shadow-sm small fw-bold">
                   20-30 min
                 </div>
              </div>
              
              <!-- Card Body -->
              <div class="card-body px-0 pt-2 pb-0">
                <div class="d-flex justify-content-between align-items-center mb-1">
                   <h6 class="card-title fw-bold mb-0 text-truncate" style="font-size: 1.1rem;">{{ restaurant.name }}</h6>
                   <div class="bg-light rounded-circle px-2 py-1 small fw-bold d-flex align-items-center gap-1">
                     <span>4.8</span>
                   </div>
                </div>
                
                <div class="text-muted small mb-1 text-truncate">
                  $ • {{ getCuisine(restaurant.name) }} • {{ restaurant.address }}
                </div>
                
                <div class="d-flex align-items-center gap-2 small">
                   <span class="text-success fw-bold"><i class="bi bi-tag-fill"></i> Offers available</span>
                </div>
              </div>
            </div>
          </router-link>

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

// Mock Data Helpers to make UI look rich
const getImage = (name) => {
  const n = name.toLowerCase();
  // Using reliable placeholder images or generic food images
  if (n.includes('sushi') || n.includes('japanese')) 
    return 'https://images.unsplash.com/photo-1579871494447-9811cf80d66c?q=80&w=800&auto=format&fit=crop';
  
  if (n.includes('burger') || n.includes('american')) 
    return 'https://images.unsplash.com/photo-1568901346375-23c9450c58cd?q=80&w=800&auto=format&fit=crop';
  
  if (n.includes('pizza') || n.includes('italian')) 
    return 'https://images.unsplash.com/photo-1513104890138-7c749659a591?q=80&w=800&auto=format&fit=crop';
    
  if (n.includes('wok') || n.includes('asian') || n.includes('dragon')) 
    return 'https://images.unsplash.com/photo-1512058564366-18510be2db19?q=80&w=800&auto=format&fit=crop';

  // Fallback
  return 'https://images.unsplash.com/photo-1517248135467-4c7edcad34c4?q=80&w=800&auto=format&fit=crop';
};

const getCuisine = (name) => {
  const n = name.toLowerCase();
  if (n.includes('sushi')) return 'Japanese';
  if (n.includes('burger')) return 'American';
  if (n.includes('wok')) return 'Asian';
  if (n.includes('pizza')) return 'Italian';
  return 'International';
};

onMounted(async () => {
  try {
    const response = await api.getRestaurants();
    restaurants.value = response.data;
  } catch (error) {
    console.error('Failed to load restaurants:', error);
    // Fallback if API is offline or empty (for demo purposes)
    if (restaurants.value.length === 0) {
        // Optionally inject mock data if needed, but let's rely on backend for now.
    }
  } finally {
    loading.value = false;
  }
});
</script>

<style scoped>
.bg-gray {
  background-color: #f3f3f3;
  border: none;
}
.bg-gray:hover {
  background-color: #e0e0e0;
}
.hide-scrollbar::-webkit-scrollbar {
  display: none;
}
.hide-scrollbar {
  -ms-overflow-style: none;
  scrollbar-width: none;
}
</style>