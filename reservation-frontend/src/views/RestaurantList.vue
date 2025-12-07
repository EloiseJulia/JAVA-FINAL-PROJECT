<template>
  <div>
    <!-- Search / Filter Section (Uber Eats Style) -->
    <div class="container mt-4 mb-4">
      <div class="d-flex gap-2 overflow-auto pb-2 hide-scrollbar">
         <button class="btn btn-dark rounded-pill fw-bold px-3 d-flex align-items-center gap-2">
           <i class="bi bi-sliders"></i>
         </button>
         
         <button 
            v-for="f in filters" 
            :key="f"
            @click="toggleFilter(f)"
            class="btn rounded-pill fw-bold px-3 text-nowrap transition-all"
            :class="activeFilters.includes(f) ? 'btn-dark' : 'btn-light bg-gray'"
         >
            {{ f }}
         </button>
      </div>
    </div>

    <!-- Main Content -->
    <div class="container mb-5">
      <h3 class="fw-bold mb-4">Popular in Los Angeles</h3>
      
      <div v-if="loading" class="text-center py-5">
        <div class="spinner-border text-success" role="status" style="width: 3rem; height: 3rem;">
          <span class="visually-hidden">Loading...</span>
        </div>
      </div>

      <div v-else class="row row-cols-1 row-cols-md-3 row-cols-lg-4 g-4">
        <div class="col" v-for="restaurant in restaurants" :key="restaurant.id">
          
          <!-- Clickable Card Wrapper -->
          <router-link :to="{ name: 'ReservationForm', params: { id: restaurant.id }}" class="text-decoration-none text-dark">
            <div class="card h-100 bg-transparent border-0">
              
              <!-- Image Container with Favorite Icon -->
              <div class="restaurant-img-container position-relative bg-light rounded-4 overflow-hidden">
                 <img :src="getImage(restaurant.name)" class="restaurant-img w-100 h-100 object-fit-cover" alt="Restaurant Image" loading="lazy">
                 <button class="btn btn-light rounded-circle position-absolute top-0 end-0 m-2 p-2 shadow-sm border-0" style="width: 32px; height: 32px; display: flex; align-items: center; justify-content: center;">
                   <i class="bi bi-heart"></i>
                 </button>
                 <!-- Delivery Time Badge -->
                 <div class="position-absolute bottom-0 end-0 m-2 px-2 py-1 bg-white rounded-pill shadow-sm small fw-bold">
                   {{ restaurant.mockTime }} min
                 </div>
              </div>
              
              <!-- Card Body -->
              <div class="card-body px-0 pt-2 pb-0">
                <div class="d-flex justify-content-between align-items-center mb-1">
                   <h6 class="card-title fw-bold mb-0 text-truncate" style="font-size: 1.1rem;">{{ restaurant.name }}</h6>
                   <div class="bg-light rounded-circle px-2 py-1 small fw-bold d-flex align-items-center gap-1">
                     <span>{{ restaurant.mockRating }}</span>
                     <span class="text-warning">★</span>
                   </div>
                </div>
                
                <div class="text-muted small mb-1 text-truncate">
                  {{ restaurant.mockPrice }} • {{ getCuisine(restaurant.name) }} • {{ restaurant.address }}
                </div>
                
                <div class="d-flex align-items-center gap-2 small">
                   <span class="text-success fw-bold"><i class="bi bi-tag-fill"></i> Delivery: ${{ restaurant.mockDeliveryFee }}</span>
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
import { ref, onMounted, computed } from 'vue';
import api from '../services/api';

const rawRestaurants = ref([]);
const restaurants = computed(() => {
  let result = rawRestaurants.value;
  
  if (activeFilters.value.includes('Over 4.5 ★')) {
    result = result.filter(r => r.mockRating >= 4.5);
  }
  
  if (activeFilters.value.includes('Under 30 min')) {
    result = result.filter(r => r.mockTime <= 30);
  }

  if (activeFilters.value.includes('Price: $')) {
     // Mock logic: Burger/Fast food is cheap
     result = result.filter(r => r.mockPrice === '$');
  }

  return result;
});

const loading = ref(true);
const activeFilters = ref([]);

const filters = ['Pickup', 'Over 4.5 ★', 'Under 30 min', 'Price: $'];

const toggleFilter = (f) => {
  if (activeFilters.value.includes(f)) {
    activeFilters.value = activeFilters.value.filter(item => item !== f);
  } else {
    activeFilters.value.push(f);
  }
};

// Mock Data Helpers
const getImage = (name) => {
  const n = name.toLowerCase();
  if (n.includes('sushi') || n.includes('japanese') || n.includes('nobu')) 
    return 'https://images.unsplash.com/photo-1579871494447-9811cf80d66c?q=80&w=800&auto=format&fit=crop';
  if (n.includes('burger') || n.includes('in-n-out')) 
    return 'https://images.unsplash.com/photo-1568901346375-23c9450c58cd?q=80&w=800&auto=format&fit=crop';
  if (n.includes('pizza') || n.includes('italian') || n.includes('bestia')) 
    return 'https://images.unsplash.com/photo-1513104890138-7c749659a591?q=80&w=800&auto=format&fit=crop';
  if (n.includes('wok') || n.includes('asian') || n.includes('dragon')) 
    return 'https://images.unsplash.com/photo-1512058564366-18510be2db19?q=80&w=800&auto=format&fit=crop';
  if (n.includes('taco') || n.includes('mexican'))
    return 'https://images.unsplash.com/photo-1565299585323-38d6b0865b47?q=80&w=800&auto=format&fit=crop';
  if (n.includes('waffles') || n.includes('chicken'))
    return 'https://images.unsplash.com/photo-1626082927389-6cd097cdc6ec?q=80&w=800&auto=format&fit=crop';

  return 'https://images.unsplash.com/photo-1517248135467-4c7edcad34c4?q=80&w=800&auto=format&fit=crop';
};

const getCuisine = (name) => {
  const n = name.toLowerCase();
  if (n.includes('sushi') || n.includes('nobu')) return 'Japanese';
  if (n.includes('burger') || n.includes('in-n-out')) return 'American';
  if (n.includes('wok')) return 'Asian';
  if (n.includes('pizza') || n.includes('bestia')) return 'Italian';
  if (n.includes('taco')) return 'Mexican';
  if (n.includes('waffles')) return 'Soul Food';
  return 'International';
};

onMounted(async () => {
  try {
    const response = await api.getRestaurants();
    // Enrich with consistent mock data based on ID/Name hash or random
    rawRestaurants.value = response.data.map(r => {
      const isCheap = r.name.toLowerCase().includes('burger') || r.name.toLowerCase().includes('taco');
      return {
        ...r,
        mockRating: (4.0 + Math.random()).toFixed(1), // 4.0 - 5.0
        mockTime: 15 + Math.floor(Math.random() * 30), // 15 - 45 min
        mockPrice: isCheap ? '$' : '$$$',
        mockDeliveryFee: (1.99 + Math.random() * 3).toFixed(2)
      };
    });
  } catch (error) {
    console.error('Failed to load restaurants:', error);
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