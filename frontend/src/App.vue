<template>
  <div>
    <h1 style="margin-bottom: 12px;">🥟 Dumpling House Reservation (简版)</h1>
    <p class="muted" style="margin-bottom: 16px;">
      先登录/注册获取 token 和 customerId，然后再创建/查看/取消预订。
    </p>

    <div class="flex-row">
      <!-- Auth Card -->
      <div class="card" style="flex: 1; min-width: 320px;">
        <div class="section-title">🔐 登录 / 注册</div>
        <el-radio-group v-model="authMode" size="small" style="margin-bottom: 12px;">
          <el-radio-button label="login">登录</el-radio-button>
          <el-radio-button label="register">注册</el-radio-button>
        </el-radio-group>
        <el-form :model="authForm" label-width="100px">
          <el-form-item label="Email">
            <el-input v-model="authForm.email" placeholder="邮箱" />
          </el-form-item>
          <el-form-item label="Password">
            <el-input v-model="authForm.password" show-password placeholder="密码" />
          </el-form-item>
          <template v-if="authMode === 'register'">
            <el-form-item label="First Name">
              <el-input v-model="authForm.firstName" />
            </el-form-item>
            <el-form-item label="Last Name">
              <el-input v-model="authForm.lastName" />
            </el-form-item>
            <el-form-item label="Phone">
              <el-input v-model="authForm.phoneNumber" />
            </el-form-item>
          </template>
        </el-form>
        <div style="display: flex; gap: 8px;">
          <el-button type="primary" :loading="authLoading" @click="handleAuth">
            {{ authMode === 'login' ? '登录' : '注册' }}
          </el-button>
          <el-button @click="resetAuth">清空</el-button>
        </div>
        <p class="muted" style="margin-top: 8px;" v-if="me.token">
          已登录：{{ me.email }} (customerId={{ me.customerId }}) 
        </p>
      </div>

      <!-- Restaurants -->
      <div class="card" style="flex: 2; min-width: 420px;">
        <div class="section-title">
          🍽️ 餐厅列表
          <el-button size="small" @click="fetchRestaurants" :loading="loading">刷新</el-button>
        </div>
        <el-table :data="restaurants" height="320" v-loading="loading" empty-text="暂无数据">
          <el-table-column prop="id" label="ID" width="70" />
          <el-table-column prop="name" label="名称" />
          <el-table-column prop="address" label="地址" />
          <el-table-column prop="phoneNumber" label="电话" />
          <el-table-column label="操作" width="180">
            <template #default="scope">
              <el-button size="small" @click="viewRestaurant(scope.row)">详情</el-button>
              <el-button type="primary" size="small" @click="openReservationDialog(scope.row)">预订</el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </div>

    <!-- Restaurant detail -->
    <div class="card" v-if="restaurantDetail">
      <div class="section-title">🏠 餐厅详情</div>
      <p>{{ restaurantDetail.name }} ｜ {{ restaurantDetail.address }} ｜ {{ restaurantDetail.phoneNumber }}</p>
      <el-table :data="restaurantDetail.tables || []" size="small" empty-text="无桌位信息">
        <el-table-column prop="id" label="Table ID" width="100" />
        <el-table-column prop="tableNumber" label="编号" width="120" />
        <el-table-column prop="capacity" label="容量" />
      </el-table>
    </div>

    <!-- Customer reservations -->
    <div class="card" v-if="me.customerId">
      <div class="section-title">
        📜 我的预订
        <el-button size="small" @click="loadMyReservations" :loading="myLoading">刷新</el-button>
      </div>
      <el-table :data="myReservations" empty-text="暂无预订" size="small" v-loading="myLoading">
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="restaurantName" label="餐厅" />
        <el-table-column prop="tableId" label="桌位ID" width="90" />
        <el-table-column prop="date" label="日期" width="110" />
        <el-table-column prop="time" label="时间" width="90" />
        <el-table-column prop="numGuests" label="人数" width="80" />
        <el-table-column prop="status" label="状态" width="110" />
        <el-table-column label="操作" width="120">
          <template #default="scope">
            <el-button
              size="small"
              type="danger"
              @click="cancelReservation(scope.row.id)"
              :disabled="scope.row.status !== 'PENDING' && scope.row.status !== 'CONFIRMED'"
            >
              取消
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- Reservation Dialog -->
    <el-dialog v-model="dialogVisible" title="创建预订" width="520px">
      <div class="muted" style="margin-bottom: 8px;">
        餐厅：{{ selectedRestaurant?.name || '' }}
      </div>
      <el-form :model="reservationForm" label-width="110px">
        <el-form-item label="Table ID" required>
          <el-input v-model.number="reservationForm.tableId" placeholder="桌位 ID (可在详情中查看)" />
        </el-form-item>
        <el-form-item label="日期" required>
          <el-date-picker
            v-model="reservationForm.date"
            type="date"
            placeholder="选择日期"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="时间" required>
          <el-time-select
            v-model="reservationForm.time"
            placeholder="选择时间"
            format="HH:mm"
            value-format="HH:mm"
            style="width: 100%"
            :picker-options="{
              start: '10:00',
              step: '00:30',
              end: '22:00'
            }"
          />
        </el-form-item>
        <el-form-item label="人数" required>
          <el-input-number
            v-model="reservationForm.numGuests"
            :min="1"
            :max="20"
            style="width: 100%"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitReservation">
          提交
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import api, { setToken, clearToken } from './api'

const restaurants = ref([])
const restaurantDetail = ref(null)
const loading = ref(false)

const authMode = ref('login')
const authLoading = ref(false)
const authForm = ref({
  email: '',
  password: '',
  firstName: '',
  lastName: '',
  phoneNumber: ''
})

const me = ref({
  token: '',
  customerId: null,
  userId: null,
  email: ''
})

const dialogVisible = ref(false)
const submitting = ref(false)
const selectedRestaurant = ref(null)
const myReservations = ref([])
const myLoading = ref(false)

const reservationForm = ref({
  tableId: null,
  date: '',
  time: '',
  numGuests: 2
})

const resetAuth = () => {
  authForm.value = { email: '', password: '', firstName: '', lastName: '', phoneNumber: '' }
}

const handleAuth = async () => {
  if (!authForm.value.email || !authForm.value.password) {
    ElMessage.warning('请填写邮箱和密码')
    return
  }
  authLoading.value = true
  try {
    if (authMode.value === 'register') {
      await api.post('/auth/register', {
        email: authForm.value.email,
        password: authForm.value.password,
        firstName: authForm.value.firstName || 'User',
        lastName: authForm.value.lastName || 'Demo',
        phoneNumber: authForm.value.phoneNumber || '+1234567890'
      })
      ElMessage.success('注册成功，请登录')
      authMode.value = 'login'
    } else {
      const { data } = await api.post('/auth/login', {
        email: authForm.value.email,
        password: authForm.value.password
      })
      me.value = {
        token: data.accessToken,
        customerId: data.customerId,
        userId: data.userId,
        email: data.email
      }
      setToken(data.accessToken)
      ElMessage.success('登录成功')
      loadMyReservations()
    }
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '认证失败')
  } finally {
    authLoading.value = false
  }
}

const fetchRestaurants = async () => {
  loading.value = true
  try {
    const { data } = await api.get('/restaurants')
    restaurants.value = data
  } catch (error) {
    ElMessage.error('获取餐厅失败：' + (error.response?.data?.message || error.message))
  } finally {
    loading.value = false
  }
}

const viewRestaurant = async (restaurant) => {
  try {
    const { data } = await api.get(`/restaurants/${restaurant.id}`)
    restaurantDetail.value = data
  } catch (error) {
    ElMessage.error('获取详情失败：' + (error.response?.data?.message || error.message))
  }
}

const openReservationDialog = (restaurant) => {
  if (!me.value.token) {
    ElMessage.warning('请先登录获取 token')
    return
  }
  selectedRestaurant.value = restaurant
  reservationForm.value = {
    tableId: null,
    date: '',
    time: '',
    numGuests: 2
  }
  dialogVisible.value = true
}

const submitReservation = async () => {
  if (!reservationForm.value.tableId || !reservationForm.value.date || !reservationForm.value.time) {
    ElMessage.warning('请完善表单')
    return
  }
  submitting.value = true
  try {
    await api.post('/reservations', {
      customerId: me.value.customerId,
      tableId: reservationForm.value.tableId,
      date: reservationForm.value.date,
      time: reservationForm.value.time,
      numGuests: reservationForm.value.numGuests
    })
    ElMessage.success('预订成功')
    dialogVisible.value = false
    loadMyReservations()
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '预订失败')
  } finally {
    submitting.value = false
  }
}

const loadMyReservations = async () => {
  if (!me.value.customerId) return
  myLoading.value = true
  try {
    const { data } = await api.get(`/customers/${me.value.customerId}/reservations`)
    myReservations.value = data
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '加载预订失败')
  } finally {
    myLoading.value = false
  }
}

const cancelReservation = async (id) => {
  try {
    await api.post(`/reservations/${id}/cancel`)
    ElMessage.success('已取消')
    loadMyReservations()
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '取消失败')
  }
}

onMounted(() => {
  fetchRestaurants()
})
</script>