// App entry: initialize Vue app, configure plugins, mount to DOM
import { createApp } from 'vue'
import { createPinia } from 'pinia'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import App from './App.vue'
import router from './router'
import { useAuthStore } from './stores/auth'

const app = createApp(App)
const pinia = createPinia()

// Register plugins: Pinia (state), Router (routing), Element Plus (UI)
app.use(pinia)
app.use(router)
app.use(ElementPlus)

// Restore login state from localStorage on app start
const authStore = useAuthStore()
authStore.initFromStorage()

// Mount app to DOM
app.mount('#app')
