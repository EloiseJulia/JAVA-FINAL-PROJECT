<template>
  <div class="container py-5">
    <!-- User Profile Header -->
    <div class="row mb-5">
      <div class="col-md-12">
        <div class="card border-0 shadow-sm rounded-4 bg-dark text-white overflow-hidden">
          <div class="card-body p-5 position-relative">
            <div class="position-relative z-1">
              <h1 class="display-5 fw-bold mb-2">Hello, {{ customer.firstName }}!</h1>
              <p class="fs-5 opacity-75 mb-4">{{ customer.email }}</p>
              <div class="d-inline-flex align-items-center bg-white bg-opacity-10 px-4 py-2 rounded-pill border border-white border-opacity-25">
                <span class="fs-4 me-2">💎</span>
                <div>
                  <span class="d-block text-uppercase small fw-bold tracking-wide opacity-75">Loyalty Points</span>
                  <span class="fs-4 fw-bold">{{ customer.loyaltyPoints }} pts</span>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- Reservations List -->
    <h3 class="fw-bold mb-4">My Reservations</h3>
    
    <div v-if="loading" class="text-center py-5">
      <div class="spinner-border text-success" role="status">
        <span class="visually-hidden">Loading...</span>
      </div>
    </div>

    <div v-else-if="reservations.length === 0" class="text-center py-5 bg-light rounded-4">
      <p class="lead text-muted">You haven't made any reservations yet.</p>
      <router-link to="/" class="btn btn-primary btn-lg rounded-pill px-4">Find a Restaurant</router-link>
    </div>

    <div v-else class="row g-4">
      <div v-for="res in reservations" :key="res.id" class="col-md-6 col-lg-4">
        <div class="card h-100 border-0 shadow-sm rounded-4 transition-hover">
          <div class="card-body p-4">
            <div class="d-flex justify-content-between align-items-start mb-3">
              <span :class="statusBadgeClass(res.status)" class="badge rounded-pill px-3 py-2">
                {{ res.status }}
              </span>
              <small class="text-muted">#{{ res.id }}</small>
            </div>
            
            <h5 class="card-title fw-bold mb-1">{{ res.restaurantName }}</h5>
            <p class="text-muted small mb-3">
              <i class="bi bi-calendar-event me-1"></i> {{ formatDate(res.reservationTime) }}
            </p>

            <div class="d-flex justify-content-between align-items-center mb-3 p-3 bg-light rounded-3">
              <div class="d-flex align-items-center">
                <i class="bi bi-people fs-5 me-2 text-secondary"></i>
                <span class="fw-bold">{{ res.partySize }} Guests</span>
              </div>
              <div v-if="res.tableNumber">
                <small class="text-muted d-block">Table</small>
                <span class="fw-bold">{{ res.tableNumber }}</span>
              </div>
            </div>

            <!-- Actions -->
            <div class="d-grid gap-2">
              <!-- Cancel Action -->
              <button 
                v-if="res.status === 'PENDING'" 
                @click="cancelReservation(res.id)" 
                class="btn btn-outline-danger rounded-pill btn-sm"
                :disabled="actionLoading === res.id"
              >
                {{ actionLoading === res.id ? 'Cancelling...' : 'Cancel Reservation' }}
              </button>

              <!-- Review Action -->
              <button 
                v-if="res.status === 'COMPLETED' && !res.reviewed" 
                @click="openReviewModal(res)" 
                class="btn btn-outline-primary rounded-pill btn-sm"
                data-bs-toggle="modal" 
                data-bs-target="#reviewModal"
              >
                Write a Review
              </button>
              
              <div v-if="res.status === 'COMPLETED' && res.reviewed" class="text-center text-success small fw-bold">
                <i class="bi bi-check-circle-fill me-1"></i> Reviewed
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- Review Modal -->
    <div class="modal fade" id="reviewModal" tabindex="-1" aria-hidden="true" ref="reviewModalElement">
      <div class="modal-dialog modal-dialog-centered">
        <div class="modal-content border-0 rounded-4 shadow">
          <div class="modal-header border-0 pb-0">
            <h5 class="modal-title fw-bold">Rate your experience</h5>
            <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
          </div>
          <div class="modal-body pt-2">
            <p class="text-muted mb-4">How was your meal at <strong>{{ selectedReservation?.restaurantName }}</strong>?</p>
            
            <form @submit.prevent="submitReview">
              <div class="mb-3 text-center">
                <div class="rating-stars d-flex justify-content-center gap-2">
                  <template v-for="star in 5" :key="star">
                    <i 
                      @click="reviewForm.rating = star"
                      class="bi fs-2 cursor-pointer transition-colors"
                      :class="star <= reviewForm.rating ? 'bi-star-fill text-warning' : 'bi-star text-secondary opacity-25'"
                      style="cursor: pointer;"
                    ></i>
                  </template>
                </div>
                <p class="text-muted small mt-2">{{ ratingLabel }}</p>
              </div>

              <div class="mb-4">
                <textarea 
                  v-model="reviewForm.comment" 
                  class="form-control bg-light border-0" 
                  rows="3" 
                  placeholder="Share details of your own experience..."
                  required
                ></textarea>
              </div>

              <div class="d-grid">
                <button type="submit" class="btn btn-primary rounded-pill py-2 fw-bold">Submit Review</button>
              </div>
            </form>
          </div>
        </div>
      </div>
    </div>

  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue';
import { useRouter } from 'vue-router';
import api from '../services/api';

const router = useRouter();
const loading = ref(true);
const customer = ref({});
const reservations = ref([]);
const actionLoading = ref(null);

const selectedReservation = ref(null);
const reviewForm = ref({ rating: 5, comment: '' });
const reviewModalElement = ref(null);

const ratingLabel = computed(() => {
  const labels = ['Terrible', 'Bad', 'Average', 'Good', 'Excellent'];
  return labels[reviewForm.value.rating - 1] || 'Select a rating';
});

const statusBadgeClass = (status) => {
  const map = {
    'PENDING': 'bg-warning text-dark',
    'CONFIRMED': 'bg-primary',
    'COMPLETED': 'bg-success',
    'CANCELLED': 'bg-danger',
    'NO_SHOW': 'bg-secondary'
  };
  return map[status] || 'bg-light text-dark';
};

const formatDate = (dateString) => {
  if (!dateString) return '';
  return new Date(dateString).toLocaleString([], { 
    year: 'numeric', month: 'short', day: 'numeric', 
    hour: '2-digit', minute: '2-digit' 
  });
};

const fetchData = async () => {
  const customerId = localStorage.getItem('customerId');
  if (!customerId) {
    router.push('/login');
    return;
  }

  try {
    loading.value = true;
    const [custProfileRes, reservRes] = await Promise.all([
      api.getCustomer(customerId),
      api.getCustomerReservations(customerId)
    ]);
    
    customer.value = custProfileRes.data;
    reservations.value = reservRes.data;
    
  } catch (e) {
    console.error(e);
  } finally {
    loading.value = false;
  }
};

const cancelReservation = async (id) => {
  if (!confirm('Are you sure you want to cancel?')) return;
  
  actionLoading.value = id;
  try {
    await api.cancelReservation(id);
    // Refresh list
    const customerId = localStorage.getItem('customerId');
    const res = await api.getCustomerReservations(customerId);
    reservations.value = res.data;
  } catch (e) {
    alert('Failed to cancel reservation.');
  } finally {
    actionLoading.value = null;
  }
};

const openReviewModal = (res) => {
  selectedReservation.value = res;
  reviewForm.value = { rating: 5, comment: '' };
};

const submitReview = async () => {
  if (!selectedReservation.value) return;
  
  try {
    await api.createReview(selectedReservation.value.id, reviewForm.value);
    
    // Close modal (Bootstrap way)
    const modalInstance = window.bootstrap.Modal.getOrCreateInstance(reviewModalElement.value);
    if (modalInstance) modalInstance.hide();
    
    // Mark locally as reviewed (or refresh)
    selectedReservation.value.reviewed = true; 
    
    alert('Thank you for your review!');
  } catch (e) {
    alert('Failed to submit review. You may have already reviewed this reservation.');
  }
};

onMounted(() => {
  fetchData();
});
</script>

<style scoped>
.transition-hover {
  transition: transform 0.2s;
}
.transition-hover:hover {
  transform: translateY(-5px);
}
.cursor-pointer {
  cursor: pointer;
}
</style>
