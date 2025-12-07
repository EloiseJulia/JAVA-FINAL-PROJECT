<template>
  <div class="container py-5">
    <div class="row justify-content-center">
      <div class="col-lg-8">
        
        <!-- Header -->
        <div class="text-center mb-5">
           <h2 class="fw-bold">Complete Your Reservation</h2>
           <p class="text-muted">You are booking a table at <strong class="text-dark">{{ restaurant.name }}</strong></p>
        </div>

        <div class="card border-0 shadow-sm-uber overflow-hidden rounded-3 bg-white">
          <div class="card-body p-0">
            <div class="row g-0">
              
              <!-- Left Side: Summary / Image (Optional, kept simple for now) -->
              <div class="col-md-12">
                <div class="p-5">
                  
                  <!-- Step 1: Guest Details -->
                  <div v-if="!token" class="step-section mb-5">
                    <div class="d-flex align-items-center mb-4">
                      <div class="bg-primary text-white rounded-circle d-flex align-items-center justify-content-center me-3" style="width: 40px; height: 40px;">1</div>
                      <h4 class="mb-0">Your Details</h4>
                    </div>
                    
                    <form @submit.prevent="handleQuickAuth" class="bg-light p-4 rounded-3 border">
                      <div class="row g-3">
                        <div class="col-md-6">
                          <label class="form-label small text-uppercase fw-bold text-muted">Full Name</label>
                          <input v-model="authForm.name" type="text" class="form-control form-control-lg" required placeholder="e.g. John Doe">
                        </div>
                        <div class="col-md-6">
                          <label class="form-label small text-uppercase fw-bold text-muted">Email Address</label>
                          <input v-model="authForm.email" type="email" class="form-control form-control-lg" required placeholder="name@example.com">
                        </div>
                        <div class="col-12">
                          <label class="form-label small text-uppercase fw-bold text-muted">Create Password</label>
                          <input v-model="authForm.password" type="password" class="form-control form-control-lg" required placeholder="••••••••">
                          <div class="form-text">We'll create a secure account for you automatically.</div>
                        </div>
                        <div class="col-12 mt-4">
                          <button type="submit" class="btn btn-primary btn-lg w-100">Continue to Booking</button>
                        </div>
                      </div>
                    </form>
                  </div>

                  <!-- Step 2: Booking Details -->
                  <div v-else class="step-section animate-fade-in">
                    
                    <!-- User Logged In Badge -->
                    <div class="d-flex justify-content-between align-items-center mb-5 bg-light p-3 rounded-3 border">
                       <div class="d-flex align-items-center">
                          <div class="bg-success text-white rounded-circle d-flex align-items-center justify-content-center me-3" style="width: 32px; height: 32px;"><i class="bi bi-check"></i></div>
                          <div>
                            <small class="text-muted d-block">Logged in as</small>
                            <span class="fw-bold text-dark">{{ authForm.email }}</span>
                          </div>
                       </div>
                       <button @click="logout" class="btn btn-outline-secondary btn-sm">Change User</button>
                    </div>

                    <div class="d-flex align-items-center mb-4">
                      <div class="bg-primary text-white rounded-circle d-flex align-items-center justify-content-center me-3" style="width: 40px; height: 40px;">2</div>
                      <h4 class="mb-0">Reservation Details</h4>
                    </div>

                    <form @submit.prevent="submitReservation">
                      <div class="row g-4">
                        <div class="col-md-6">
                          <label class="form-label small text-uppercase fw-bold text-muted">Date</label>
                          <input v-model="form.date" type="date" class="form-control form-control-lg" required :min="minDate">
                        </div>
                        <div class="col-md-6">
                          <label class="form-label small text-uppercase fw-bold text-muted">Time</label>
                          <input v-model="form.time" type="time" class="form-control form-control-lg" required 
                                 :min="restaurant.openingTime" :max="restaurant.closingTime">
                        </div>
                        <div class="col-md-12">
                          <label class="form-label small text-uppercase fw-bold text-muted">Party Size</label>
                          <div class="d-flex align-items-center">
                             <input v-model="form.partySize" type="range" class="form-range flex-grow-1 me-3" min="1" max="12" id="partyRange">
                             <span class="badge bg-primary fs-5" style="min-width: 40px;">{{ form.partySize }}</span>
                          </div>
                        </div>
                        
                        <div class="col-12">
                           <button type="button" @click="checkAvailability" class="btn btn-outline-dark w-100 py-2 mb-3" :class="{'btn-success text-white': availabilityChecked && availableTables.length > 0}">
                              <i class="bi bi-search me-2"></i> Check Availability
                           </button>
                        </div>

                        <div class="col-12" v-if="availabilityChecked">
                           <label class="form-label small text-uppercase fw-bold text-muted">Select a Table</label>
                           <select v-model="form.tableId" class="form-select form-select-lg" required>
                              <option disabled value="">-- Available Tables --</option>
                              <option v-for="table in restaurant.tables" :key="table.id" :value="table.id">
                                {{ table.name }} (Seats {{ table.capacity }})
                              </option>
                           </select>
                           <div class="form-text text-danger" v-if="restaurant.tables.length === 0">
                              Sorry, fully booked for this time. Try a different slot.
                           </div>
                        </div>

                        <div class="col-12 mt-4">
                          <button type="submit" class="btn btn-primary btn-lg w-100 py-3 fw-bold shadow-sm" :disabled="!form.tableId">
                            Confirm Reservation
                          </button>
                        </div>
                      </div>
                    </form>
                  </div>

                </div>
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
import { useRoute, useRouter } from 'vue-router';
import api from '../services/api';

const route = useRoute();
const router = useRouter();
const restaurantId = route.params.id;

const restaurant = ref({ tables: [], openingTime: '09:00', closingTime: '22:00' });
const token = ref(localStorage.getItem('userToken'));
const customerId = ref(localStorage.getItem('customerId'));

const authForm = ref({ name: '', email: '', password: '' });

const form = ref({
  date: '',
  time: '',
  partySize: 2,
  tableId: ''
});

const availableTables = ref([]);
const availabilityChecked = ref(false);
const minDate = new Date().toISOString().split('T')[0];

onMounted(async () => {
  try {
    const res = await api.getRestaurant(restaurantId);
    restaurant.value = res.data;
    
    // Fix time format from HH:mm:ss to HH:mm for HTML input
    if(restaurant.value.openingTime && restaurant.value.openingTime.length > 5) {
        restaurant.value.openingTime = restaurant.value.openingTime.substring(0, 5);
    }
    if(restaurant.value.closingTime && restaurant.value.closingTime.length > 5) {
        restaurant.value.closingTime = restaurant.value.closingTime.substring(0, 5);
    }

    // Set default date to today
    form.value.date = minDate;
    // Set default time to opening time to avoid empty state
    form.value.time = restaurant.value.openingTime;

  } catch (e) {
    alert('Error loading restaurant data');
  }
});

const logout = () => {
  localStorage.removeItem('userToken');
  localStorage.removeItem('customerId');
  token.value = null;
  customerId.value = null;
  authForm.value = { name: '', email: '', password: '' };
  availabilityChecked.value = false;
};

const handleQuickAuth = async () => {
  try {
    // Try login first
    try {
      const res = await api.login({ email: authForm.value.email, password: authForm.value.password });
      saveAuth(res.data.token, res.data.customerId, authForm.value.email); 
    } catch (loginErr) {
      // Try register
      const regRes = await api.register({
        name: authForm.value.name,
        email: authForm.value.email,
        password: authForm.value.password,
        phone: "555-0000"
      });
      saveAuth(regRes.data.token, regRes.data.customerId, authForm.value.email);
    }
  } catch (e) {
    alert("Authentication failed. Please try a different email.");
  }
};

const saveAuth = (tk, cid, email) => {
  token.value = tk;
  customerId.value = cid;
  authForm.value.email = email;
  localStorage.setItem('userToken', tk);
  localStorage.setItem('customerId', cid);
};

// Helper to format date to Local ISO string (YYYY-MM-DDTHH:mm:ss) without UTC conversion
const toLocalISOString = (date) => {
    const pad = (num) => String(num).padStart(2, '0');
    const year = date.getFullYear();
    const month = pad(date.getMonth() + 1);
    const day = pad(date.getDate());
    const hours = pad(date.getHours());
    const minutes = pad(date.getMinutes());
    const seconds = pad(date.getSeconds());
    return `${year}-${month}-${day}T${hours}:${minutes}:${seconds}`;
};

const checkAvailability = async () => {
  if (!form.value.date || !form.value.time) {
      alert("Please select Date and Time first.");
      return;
  }
  
  // Create date object from input
  const startDate = new Date(`${form.value.date}T${form.value.time}:00`);
  const start = toLocalISOString(startDate);
  
  // Add 1 hour for end time
  let endDate = new Date(startDate.getTime() + 60 * 60 * 1000);
  
  // Fix cross-day issue: If adding 1 hour goes to next day, cap at 23:59:59
  if (endDate.getDate() !== startDate.getDate()) {
      endDate = new Date(startDate);
      endDate.setHours(23, 59, 59, 0);
  }

  const end = toLocalISOString(endDate);

  availabilityChecked.value = true;
  try {
    const res = await api.checkAvailability(restaurantId, {
      startTime: start,
      endTime: end,
      partySize: form.value.partySize
    });
    
    // Backend returns only available tables
    restaurant.value.tables = res.data;

    if (restaurant.value.tables.length > 0) {
       form.value.tableId = restaurant.value.tables[0].id;
    } else {
       form.value.tableId = '';
    }

  } catch (e) {
    console.error(e);
    alert("Error checking availability: " + (e.response?.data?.message || e.message));
  }
};

const submitReservation = async () => {
  const startDate = new Date(`${form.value.date}T${form.value.time}:00`);
  const start = toLocalISOString(startDate);
  
  let endDate = new Date(startDate.getTime() + 60 * 60 * 1000);
  if (endDate.getDate() !== startDate.getDate()) {
      endDate = new Date(startDate);
      endDate.setHours(23, 59, 59, 0);
  }
  const end = toLocalISOString(endDate);

  try {
    await api.createReservation({
      tableId: form.value.tableId,
      customerId: customerId.value,
      startTime: start,
      endTime: end,
      partySize: form.value.partySize
    });
    alert("🎉 Reservation Confirmed! We look forward to seeing you.");
    router.push('/');
  } catch (e) {
    alert("Booking failed: " + (e.response?.data?.message || e.message));
  }
};
</script>

<style scoped>
.animate-fade-in {
  animation: fadeIn 0.5s ease-in-out;
}
@keyframes fadeIn {
  from { opacity: 0; transform: translateY(10px); }
  to { opacity: 1; transform: translateY(0); }
}
</style>
