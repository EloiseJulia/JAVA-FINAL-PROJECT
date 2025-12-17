<template>
  <div class="list-wrapper">
    <div class="list-heading">
      <h3 class="section-title">Restaurants</h3>
      <p class="section-sub">Tap a card to explore tables and make a booking</p>
    </div>

    <el-skeleton
      v-if="loading"
      :rows="6"
      animated
      style="margin-top: 12px"
    />

    <el-alert
      v-if="error"
      type="error"
      :closable="false"
      show-icon
      :title="error"
      style="margin-top: 8px"
    />

    <div v-if="!loading && !error">
      <el-row
        v-if="restaurants.length"
        :gutter="24"
        class="card-grid"
      >
        <el-col
          v-for="item in restaurants"
          :key="item.id"
          :xs="24"
          :sm="12"
          :md="12"
          :lg="8"
          :xl="6"
        >
          <el-card
            shadow="hover"
            class="restaurant-card"
            @click="onSelect(item)"
          >
            <div class="card-top">
              <div>
                <p class="card-label">#{{ item.id }}</p>
                <h4 class="card-title">{{ item.name }}</h4>
              </div>
              <div class="rating-chip">
                <span>{{ getDisplayRating(item).toFixed(1) }}</span>
              </div>
            </div>

            <div class="card-meta">
              <span>{{ item.address }}</span>
              <span class="dot">•</span>
              <span>{{ item.city }}</span>
            </div>

            <div class="chips">
              <span class="chip">Open {{ item.openTime }} - {{ item.closeTime }}</span>
              <span class="chip">{{ item.tables?.length ?? 0 }} tables</span>
            </div>

            <div class="card-action">
              <span>View details</span>
              <span class="arrow">→</span>
            </div>
          </el-card>
        </el-col>
      </el-row>

      <div v-else class="empty-text">No restaurants found.</div>
    </div>
  </div>
</template>

<script setup>
const props = defineProps({
  restaurants: { type: Array, required: true },
  loading: { type: Boolean, default: false },
  error: { type: String, default: '' }
});

const emit = defineEmits(['select']);

function onSelect(row) {
  emit('select', row);
}

function getDisplayRating(item) {
  const name = item.name || '';
  // 指定餐厅固定 10.0
  if (name.includes('鸟剑居酒屋') || name.includes('Bird & Blade')) {
    return 10.0;
  }
  if (name.includes('麦当劳') || name.includes("McDonald's")) {
    return 10.0;
  }
  // 其他餐厅：若后端有平均分则使用
  if (item.averageRating && item.averageRating > 0) {
    return Number(item.averageRating.toFixed(1));
  }
  // 否则从 localStorage 读取或生成一次随机分并持久化，保证刷新后也不变
  const key = `restaurant_rating_${item.id}`;
  const cached = localStorage.getItem(key);
  if (cached != null) {
    const parsed = Number.parseFloat(cached);
    if (!Number.isNaN(parsed)) {
      return parsed;
    }
  }
  // 随机 5.0-9.8 之间的评分，避免太低
  const random = Math.random() * 4.8 + 5; // [5.0, 9.8)
  const value = Number(random.toFixed(1));
  localStorage.setItem(key, String(value));
  return value;
}
</script>

<style scoped>
.list-wrapper {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.list-heading {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.section-title {
  margin: 0;
  color: #ff1a3d;
  letter-spacing: 0.4px;
}

.section-sub {
  margin: 0;
  color: #c7cad1;
  font-size: 14px;
}

.card-grid {
  margin-top: 24px;
}

.restaurant-card {
  position: relative;
  overflow: hidden;
  background: linear-gradient(135deg, rgba(255, 26, 61, 0.08), rgba(17, 17, 26, 0.9));
  border: 1px solid rgba(255, 26, 61, 0.25);
  transition: transform 0.22s ease, box-shadow 0.22s ease, border-color 0.22s ease;
  cursor: pointer;
}

.restaurant-card :deep(.el-card__body) {
  padding: 24px 26px;
  display: flex;
  flex-direction: column;
  gap: 10px;
  min-height: 240px;
}

.restaurant-card:hover {
  transform: translateY(-4px) scale(1.01);
  border-color: rgba(255, 26, 61, 0.45);
  box-shadow: 0 12px 30px rgba(0, 0, 0, 0.45);
}

.card-top {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
}

.card-label {
  margin: 0;
  color: #ff7b8a;
  font-size: 13px;
  letter-spacing: 0.3px;
}

.card-title {
  margin: 4px 0 0;
  color: #f5f6f8;
  font-size: 17px;
  line-height: 1.3;
}

.rating-chip {
  background: rgba(255, 26, 61, 0.16);
  color: #ffbcc5;
  border: 1px solid rgba(255, 26, 61, 0.3);
  padding: 6px 10px;
  border-radius: 10px;
  font-weight: 600;
  min-width: 50px;
  text-align: center;
}

.card-meta {
  margin-top: 4px;
  color: #c7cad1;
  font-size: 13px;
  line-height: 1.4;
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 4px;
}

.dot {
  opacity: 0.6;
}

.chips {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  margin-top: 6px;
}

.chip {
  background: rgba(255, 255, 255, 0.04);
  border: 1px solid rgba(255, 255, 255, 0.06);
  color: #e5e6eb;
  padding: 6px 10px;
  border-radius: 999px;
  font-size: 12px;
}

.card-action {
  margin-top: 10px;
  display: flex;
  align-items: center;
  gap: 6px;
  color: #ffbcc5;
  font-weight: 600;
  letter-spacing: 0.3px;
}

.arrow {
  transition: transform 0.2s ease;
}

.restaurant-card:hover .arrow {
  transform: translateX(4px);
}

.empty-text {
  color: #c7cad1;
  text-align: center;
  padding: 16px 0;
}
</style>
