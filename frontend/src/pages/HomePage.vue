<template>
  <div class="page">
    <div class="page-inner">
      <div class="hero">
        <div class="hero-copy">
          <p class="eyebrow">Realtime Booking</p>
          <h2 class="hero-title">Pick a spot. Book in seconds.</h2>
          <p class="hero-lede">
            Browse restaurants, check tables, and confirm your booking with a few taps.
          </p>
        </div>
        <div class="hero-pulse"></div>
      </div>

      <RestaurantList
        :restaurants="restaurants"
        :loading="loading"
        :error="error"
        @select="handleSelectRestaurant"
      />
    </div>

    <!-- 中央 3D 翻转详情弹窗 -->
    <Transition name="card-flip">
      <div
        v-if="selectedRestaurant"
        class="detail-overlay"
        @click.self="closeDetail"
      >
        <div class="detail-overlay-inner">
          <el-card class="detail-modal-card" @click.stop>
            <div class="selected-header">
              <p class="selected-label">SELECTED</p>
              <h3 class="detail-title">{{ selectedRestaurant.name }}</h3>
              <p class="detail-meta">
                {{ selectedRestaurant.address }} · {{ selectedRestaurant.city }}
              </p>
              <p class="detail-meta">
                Hours: {{ selectedRestaurant.openTime }} - {{ selectedRestaurant.closeTime }}
              </p>
            </div>

            <div class="selected-cover">
              <img
                class="selected-cover-img"
                :src="getDishImage(selectedRestaurant.name)"
                :alt="selectedRestaurant.name + ' signature dish'"
              />
            </div>

            <div class="selected-body">
              <section class="selected-section">
                <h4 class="table-title">Tables</h4>
                <el-table
                  :data="selectedRestaurant.tables"
                  size="small"
                  class="table-compact"
                  @row-click="onSelectTable"
                >
                  <el-table-column prop="tableNumber" label="Table" />
                  <el-table-column prop="capacity" label="Capacity" />
                </el-table>
              </section>

              <section v-if="selectedTable" class="selected-section">
                <h4 class="table-title">
                  Reserve Table {{ selectedTable.tableNumber }}
                </h4>
                <ReservationForm :table-id="selectedTable.id" @submit="createReservationForTable" />
              </section>
            </div>
          </el-card>
        </div>
      </div>
    </Transition>

    <!-- 首次预订时的快速注册弹窗 -->
    <el-dialog
      v-model="showRegisterDialog"
      width="420px"
      :close-on-click-modal="false"
      :show-close="false"
      class="quick-register-dialog"
    >
      <template #header>
        <div class="qr-header">
          <h3>Create a quick account</h3>
          <p>We’ll create an account so you can manage your reservations.</p>
        </div>
      </template>

      <div class="qr-body">
        <el-form label-position="top">
          <el-form-item label="Email">
            <el-input
              v-model="quickEmail"
              placeholder="you@example.com"
              autofocus
            />
          </el-form-item>
          <p class="qr-hint">
            A default password will be generated. You can change it later.
          </p>
          <el-alert
            v-if="quickError"
            type="error"
            :closable="false"
            show-icon
            :title="quickError"
            style="margin-top: 8px"
          />
        </el-form>
      </div>

      <template #footer>
        <div class="qr-footer">
          <el-button @click="cancelQuickRegister" :disabled="quickLoading">Cancel</el-button>
          <el-button type="primary" :loading="quickLoading" @click="confirmQuickRegister">
            Agree & Continue
          </el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue';
import { ElMessage } from 'element-plus';
import RestaurantList from '../components/RestaurantList.vue';
import ReservationForm from '../components/ReservationForm.vue';
import { createReservation, fetchRestaurantDetails, fetchRestaurants, registerQuick } from '../services/api';

const restaurants = ref([]);
const loading = ref(false);
const error = ref('');
const selectedRestaurant = ref(null);
const selectedTable = ref(null);
const pendingReservation = ref(null);
const showRegisterDialog = ref(false);
const quickEmail = ref('');
const quickLoading = ref(false);
const quickError = ref('');

async function loadRestaurants() {
  loading.value = true;
  error.value = '';
  try {
    restaurants.value = await fetchRestaurants();
  } catch (e) {
    error.value = 'Failed to load restaurants. Please check if the backend service is running.';
  } finally {
    loading.value = false;
  }
}

async function handleSelectRestaurant(row) {
  try {
    selectedTable.value = null;
    selectedRestaurant.value = await fetchRestaurantDetails(row.id);
    // 打开详情弹窗时禁止背景滚动，避免滚动到菜单背景
    document.body.style.overflow = 'hidden';
  } catch {
    ElMessage.error('Failed to load restaurant details');
  }
}

function onSelectTable(row) {
  selectedTable.value = row;
}

function closeDetail() {
  selectedRestaurant.value = null;
  selectedTable.value = null;
  // 恢复背景滚动
  document.body.style.overflow = '';
}

async function createReservationForTable(payload) {
  let customerId = Number(localStorage.getItem('customerId'));
  if (!customerId) {
    // 第一次使用：弹出快速注册弹窗
    pendingReservation.value = payload;
    quickEmail.value = '';
    quickError.value = '';
    showRegisterDialog.value = true;
    return;
  }

  await doCreateReservation(customerId, payload);
}

async function doCreateReservation(customerId, payload) {
  try {
    await createReservation({
      customerId,
      tableId: payload.tableId,
      reservationTime: payload.reservationTime,
      numGuests: payload.numGuests
    });
    ElMessage.success('Reservation created successfully');
  } catch (e) {
    const msg = e?.response?.data?.message || 'Failed to create reservation';
    ElMessage.error(msg);
  }
}

async function confirmQuickRegister() {
  if (!quickEmail.value || !quickEmail.value.includes('@')) {
    quickError.value = 'Please enter a valid email address.';
    return;
  }
  quickLoading.value = true;
  quickError.value = '';
  try {
    const res = await registerQuick(quickEmail.value.trim());
    localStorage.setItem('jwt', res.token);
    localStorage.setItem('customerId', res.customerId);
    showRegisterDialog.value = false;
    ElMessage.success('Account created. You are now logged in.');

    if (pendingReservation.value) {
      const payload = pendingReservation.value;
      pendingReservation.value = null;
      await doCreateReservation(res.customerId, payload);
    }
  } catch (e) {
    quickError.value = 'Failed to create quick account. Please try again.';
  } finally {
    quickLoading.value = false;
  }
}

function cancelQuickRegister() {
  showRegisterDialog.value = false;
  pendingReservation.value = null;
  quickError.value = '';
}

function getDishImage(name) {
  if (!name) return 'https://images.pexels.com/photos/958545/pexels-photo-958545.jpeg';
  if (name.includes('Golden Fork')) {
    return 'https://images.pexels.com/photos/70497/pexels-photo-70497.jpeg'; // fine dining steak
  }
  if (name.includes('Bella Italia')) {
    return 'https://images.pexels.com/photos/1437267/pexels-photo-1437267.jpeg'; // pasta
  }
  if (name.includes('Wesley Burger') || name.includes('卫斯理汉堡')) {
    return 'https://images.pexels.com/photos/1639557/pexels-photo-1639557.jpeg'; // burger
  }
  if (name.includes('Bird & Blade') || name.includes('鸟剑居酒屋')) {
    return 'https://images.pexels.com/photos/3298180/pexels-photo-3298180.jpeg'; // izakaya skewers
  }
  if (name.includes("McDonald's") || name.includes('麦当劳')) {
    return 'https://images.pexels.com/photos/1639556/pexels-photo-1639556.jpeg'; // fast food
  }
  if (name.includes('Blue Frog') || name.includes('蓝蛙')) {
    return 'https://images.pexels.com/photos/704569/pexels-photo-704569.jpeg'; // burgers & drinks
  }
  if (name.includes('Mud Boots') || name.includes('泥靴')) {
    return 'https://images.pexels.com/photos/349610/pexels-photo-349610.jpeg'; // bistro
  }
  return 'https://images.pexels.com/photos/958545/pexels-photo-958545.jpeg';
}

onMounted(loadRestaurants);
</script>

<style scoped>
.page {
  display: flex;
  flex-direction: column;
  align-items: stretch;
  padding-top: 8px;
}

.page-inner {
  max-width: 1200px;
  width: 100%;
  margin: 0 auto;
  padding: 24px 24px 40px;
  display: flex;
  flex-direction: column;
  gap: 40px;
}

.page-bottom-spacer {
  height: 48px;
}

.hero {
  position: relative;
  padding: 24px 24px 26px;
  border: 1px solid rgba(15, 23, 42, 0.9);
  border-radius: 12px;
  background: radial-gradient(circle at top left, rgba(248, 250, 252, 0.06), transparent 60%),
    #020617;
  overflow: hidden;
  box-shadow: 0 12px 30px rgba(0, 0, 0, 0.35);
}

.hero-copy {
  max-width: 720px;
  margin: 0 auto;
  text-align: center;
}

.hero-pulse {
  position: absolute;
  right: -60px;
  top: -40px;
  width: 200px;
  height: 200px;
  background: radial-gradient(circle, rgba(248, 113, 113, 0.3), transparent 60%);
  animation: pulse 3s ease-in-out infinite;
  pointer-events: none;
}

.eyebrow {
  margin: 0;
  color: #ff7b8a;
  letter-spacing: 0.4px;
  text-transform: uppercase;
  font-weight: 600;
  font-size: 12px;
}

.hero-title {
  margin: 12px 0 10px;
  font-size: 40px;
  line-height: 1.2;
  color: #f9fafb;
}

.hero-lede {
  margin: 6px 0 0;
  color: #c7cad1;
}

.detail-head {
  display: flex;
  align-items: flex-start;
  gap: 12px;
}

.detail-title {
  margin: 6px 0 2px;
  color: #f5f6f8;
}

.detail-meta {
  margin: 0;
  color: #c7cad1;
}

.table-title {
  margin-top: 14px;
  margin-bottom: 8px;
  color: #ffbcc5;
}

.table-compact {
  --el-table-row-hover-bg-color: rgba(255, 26, 61, 0.08);
  --el-table-border-color: rgba(255, 255, 255, 0.06);
}

.table-compact :deep(.el-table__cell) {
  padding-top: 10px;
  padding-bottom: 10px;
}

.form-wrap {
  margin-top: 14px;
  padding-top: 10px;
  border-top: 1px solid rgba(255, 255, 255, 0.05);
}

.placeholder-card {
  min-height: 200px;
  background: rgba(255, 255, 255, 0.02);
  color: #c7cad1;
  border: 1px dashed rgba(255, 255, 255, 0.08);
  display: flex;
  align-items: center;
  justify-content: center;
}

.placeholder-text {
  margin: 0;
}

.fade-slide-enter-active,
.fade-slide-leave-active {
  transition: all 0.2s ease;
}

.fade-slide-enter-from,
.fade-slide-leave-to {
  opacity: 0;
  transform: translateY(8px);
}

.selected-header {
  padding: 12px 20px 6px;
  border-bottom: 1px solid rgba(148, 163, 184, 0.3);
}

.selected-label {
  margin: 0 0 4px;
  font-size: 12px;
  letter-spacing: 0.16em;
  text-transform: uppercase;
  color: #f97373;
}

.selected-body {
  padding: 10px 20px 4px;
  display: flex;
  flex-direction: column;
  gap: 18px;
}

.selected-section {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.selected-cover {
  width: 100%;
  height: 140px; /* 减小高度，只露出主要内容 */
  overflow: hidden;
}

.selected-cover-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
   object-position: center;
  display: block;
}

.quick-register-dialog :deep(.el-dialog__body) {
  padding-top: 8px;
}

.qr-header h3 {
  margin: 0 0 6px;
  font-size: 20px;
  font-weight: 700;
  color: #ffffff;
}

.qr-header p {
  margin: 0;
  font-size: 13px;
  color: #cbd5e1;
}

.qr-body {
  margin-top: 4px;
}

.qr-hint {
  margin: 4px 0 0;
  font-size: 12px;
  color: #9ca3af;
}

.qr-footer {
  display: flex;
  justify-content: flex-end;
  gap: 8px;
}

/* ---- Dark mode dialog restyle ---- */
/* el-dialog 本身带有 quick-register-dialog 这个类 */
:deep(.el-dialog.quick-register-dialog) {
  background-color: #111827 !important; /* dark gray / charcoal */
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 12px;
  font-family: 'Nunito', system-ui, -apple-system, 'Segoe UI', sans-serif;
}

:deep(.el-dialog.quick-register-dialog .el-dialog__header) {
  background: transparent;
  border-bottom: 1px solid rgba(255, 255, 255, 0.06);
  padding: 16px 20px 12px;
}

:deep(.el-dialog.quick-register-dialog .el-dialog__body) {
  background: transparent;
  padding: 14px 20px 6px;
}

:deep(.el-dialog.quick-register-dialog .el-dialog__footer) {
  background: transparent;
  border-top: 1px solid rgba(255, 255, 255, 0.06);
  padding: 12px 20px 16px;
}

:deep(.el-dialog.quick-register-dialog .el-input__wrapper) {
  background: #0f172a !important; /* darker than card */
  border-color: #1f2937 !important;
  box-shadow: inset 0 0 0 1px #1f2937;
}

:deep(.el-dialog.quick-register-dialog .el-input__inner) {
  color: #ffffff !important;
}

:deep(.el-dialog.quick-register-dialog .el-button.el-button--default) {
  color: #ffffff;
  border-color: transparent;
  background: transparent;
}

:deep(.el-dialog.quick-register-dialog .el-button.el-button--default:hover) {
  background: rgba(255, 255, 255, 0.08);
  color: #ffffff;
}

.detail-overlay {
  position: fixed;
  inset: 0;
  background: rgba(15, 23, 42, 0.8);
  backdrop-filter: blur(12px);
  -webkit-backdrop-filter: blur(12px);
  display: flex;
  justify-content: center;
  align-items: flex-start;
  padding: 32px 0;
  overflow-y: auto; /* 允许在弹窗层内垂直滚动 */
  z-index: 80;
}

.detail-overlay-inner {
  width: 100%;
  max-width: 880px;
  padding: 0 24px;
  perspective: 1200px;
}

.detail-modal-card {
  background-color: #111827 !important;
  border-radius: 16px !important;
  border: 1px solid rgba(148, 163, 184, 0.4) !important;
  max-height: calc(100vh - 96px); /* 留出上下间距 */
  overflow-y: auto;               /* 内容超出时在卡片内部滚动 */
}

.card-flip-enter-active,
.card-flip-leave-active {
  transition: opacity 0.25s ease;
}

.card-flip-enter-active .detail-modal-card,
.card-flip-leave-active .detail-modal-card {
  transition: transform 0.35s ease, opacity 0.25s ease;
  transform-origin: center;
}

.card-flip-enter-from {
  opacity: 0;
}

.card-flip-enter-from .detail-modal-card {
  transform: rotateY(90deg) scale(0.9);
  opacity: 0;
}

.card-flip-enter-to {
  opacity: 1;
}

.card-flip-enter-to .detail-modal-card {
  transform: rotateY(0deg) scale(1);
  opacity: 1;
}

.card-flip-leave-from {
  opacity: 1;
}

.card-flip-leave-from .detail-modal-card {
  transform: rotateY(0deg) scale(1);
  opacity: 1;
}

.card-flip-leave-to {
  opacity: 0;
}

.card-flip-leave-to .detail-modal-card {
  transform: rotateY(90deg) scale(0.9);
  opacity: 0;
}

@keyframes pulse {
  0% {
    transform: scale(0.9);
    opacity: 0.7;
  }
  50% {
    transform: scale(1.05);
    opacity: 1;
  }
  100% {
    transform: scale(0.9);
    opacity: 0.7;
  }
}
</style>
