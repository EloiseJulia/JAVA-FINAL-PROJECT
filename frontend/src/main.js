// 应用入口文件：初始化 Vue 应用，配置插件，挂载到 DOM
import { createApp } from 'vue'
import { createPinia } from 'pinia'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import App from './App.vue'
import router from './router'
import { useAuthStore } from './stores/auth'

const app = createApp(App)
const pinia = createPinia()

// 注册插件：Pinia（状态管理）、Router（路由）、Element Plus（UI组件库）
app.use(pinia)
app.use(router)
app.use(ElementPlus)

// 应用启动时从 localStorage 恢复登录状态
const authStore = useAuthStore()
authStore.initFromStorage()

// 挂载应用到 DOM
app.mount('#app')
