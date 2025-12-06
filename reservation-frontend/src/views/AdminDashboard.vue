<template>
  <div class="container py-5">
    <div class="d-flex justify-content-between align-items-center mb-4">
      <h2 class="fw-bold">Admin Dashboard</h2>
      <button @click="logout" class="btn btn-outline-danger btn-sm">Logout</button>
    </div>

    <ul class="nav nav-tabs mb-4">
      <li class="nav-item">
        <a class="nav-link" :class="{ active: activeTab === 'users' }" href="#" @click.prevent="activeTab = 'users'">User Management</a>
      </li>
      <li class="nav-item">
        <a class="nav-link" :class="{ active: activeTab === 'reports' }" href="#" @click.prevent="activeTab = 'reports'">Reports</a>
      </li>
    </ul>

    <div v-if="activeTab === 'users'">
      <div class="card shadow-sm">
        <div class="card-header bg-white py-3">
           <h5 class="mb-0">User Management</h5>
        </div>
        <div class="card-body p-0">
          <div class="table-responsive">
            <table class="table table-hover mb-0 align-middle">
              <thead class="bg-light">
                <tr>
                  <th class="ps-4">ID</th>
                  <th>Name</th>
                  <th>Email</th>
                  <th>Phone</th>
                  <th>Loyalty Points</th>
                  <th class="text-end pe-4">Actions</th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="user in users" :key="user.id">
                  <td class="ps-4">#{{ user.id }}</td>
                  <td class="fw-bold">{{ user.name }}</td>
                  <td>{{ user.email }}</td>
                  <td>{{ user.phone }}</td>
                  <td><span class="badge bg-info text-dark">{{ user.loyaltyPoints }}</span></td>
                  <td class="text-end pe-4">
                    <button @click="deleteUser(user.id)" class="btn btn-sm btn-danger">
                      <i class="bi bi-trash"></i> Delete
                    </button>
                  </td>
                </tr>
                <tr v-if="users.length === 0">
                  <td colspan="6" class="text-center py-4 text-muted">No users found.</td>
                </tr>
              </tbody>
            </table>
          </div>
        </div>
      </div>
    </div>

    <div v-if="activeTab === 'reports'">
      <div class="card shadow-sm">
        <div class="card-header bg-white py-3">
           <h5 class="mb-0">Monthly Reservations by Restaurant</h5>
        </div>
        <div class="card-body">
           <div v-if="chartData" style="height: 400px;">
              <Bar :data="chartData" :options="chartOptions" />
           </div>
           <div v-else class="text-center py-5 text-muted">
              Loading report data...
           </div>
        </div>
      </div>
    </div>

  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import api from '../services/api';
import { Bar } from 'vue-chartjs';
import { Chart as ChartJS, Title, Tooltip, Legend, BarElement, CategoryScale, LinearScale } from 'chart.js';

ChartJS.register(Title, Tooltip, Legend, BarElement, CategoryScale, LinearScale);

const router = useRouter();
const activeTab = ref('users');
const users = ref([]);
const chartData = ref(null);
const chartOptions = ref({
  responsive: true,
  maintainAspectRatio: false,
  plugins: {
    legend: { position: 'top' }
  }
});

onMounted(async () => {
  const role = localStorage.getItem('userRole');
  if (role !== 'ADMIN') {
    alert('Access Denied');
    router.push('/login');
    return;
  }
  loadUsers();
  loadReports();
});

const loadUsers = async () => {
  try {
    const res = await api.getCustomers();
    users.value = res.data;
  } catch (e) {
    console.error("Error loading users", e);
  }
};

const loadReports = async () => {
  try {
    const res = await api.getMonthlyReport();
    processChartData(res.data);
  } catch (e) {
    console.error("Error loading reports", e);
  }
};

const processChartData = (data) => {
  // Data format: [{ restaurantName: 'A', month: '2025-01', count: 5 }, ...]
  
  // 1. Get all unique months (Labels)
  const months = [...new Set(data.map(d => d.month))].sort();
  
  // 2. Get all unique restaurants (Datasets)
  const restaurants = [...new Set(data.map(d => d.restaurantName))];
  
  // 3. Build datasets
  const datasets = restaurants.map((rest, index) => {
    const counts = months.map(m => {
      const record = data.find(d => d.restaurantName === rest && d.month === m);
      return record ? record.count : 0;
    });
    
    // Simple color generator
    const colors = ['#0d6efd', '#dc3545', '#ffc107', '#198754', '#6f42c1'];
    
    return {
      label: rest,
      backgroundColor: colors[index % colors.length],
      data: counts
    };
  });

  chartData.value = {
    labels: months,
    datasets: datasets
  };
};

const deleteUser = async (id) => {
  if (!confirm('Are you sure?')) return;
  try {
    await api.deleteCustomer(id);
    users.value = users.value.filter(u => u.id !== id);
  } catch (e) {
    alert('Failed to delete');
  }
};

const logout = () => {
  localStorage.clear();
  router.push('/login');
};
</script>
