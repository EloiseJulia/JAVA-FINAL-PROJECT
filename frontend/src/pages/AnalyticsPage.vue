<template>
  <div class="analytics-page">
    <div class="analytics-header">
      <h1 class="analytics-title">📊 Restaurant Analytics Dashboard</h1>
      <p class="analytics-subtitle">Real-time insights into reservations, restaurants, and customer trends</p>
    </div>
    
    <div class="metabase-container">
      <div v-if="loading" class="loading-container">
        <el-icon class="is-loading" :size="40"><Loading /></el-icon>
        <p>Loading dashboard...</p>
      </div>
      
      <iframe
        v-if="metabaseUrl && !iframeError"
        :src="metabaseUrl"
        class="metabase-iframe"
        frameborder="0"
        allowtransparency="true"
        @load="handleIframeLoad"
        @error="handleIframeError"
      ></iframe>
      
      <div v-if="iframeError" class="error-container">
        <el-alert
          title="无法加载 Metabase Dashboard"
          type="error"
          :closable="false"
          show-icon
        >
          <template #default>
            <p style="margin-bottom: 16px;">
              <strong>原因：</strong>Metabase 默认不允许在 iframe 中嵌入。请使用以下方式之一：
            </p>
            <div style="margin-top: 16px;">
              <h4 style="color: #ffffff; margin-bottom: 8px;">方案 1：使用公开链接（推荐）</h4>
              <ol style="margin-left: 20px; line-height: 1.8;">
                <li>打开 <a href="http://localhost:3000" target="_blank" style="color: #60a5fa;">Metabase</a> (http://localhost:3000)</li>
                <li>创建或打开一个 Dashboard</li>
                <li>点击右上角 <strong>"..."</strong> → <strong>"Sharing"</strong> → <strong>"Public link"</strong></li>
                <li>复制公开链接（格式：<code style="background: rgba(255,255,255,0.1); padding: 2px 6px; border-radius: 4px;">http://localhost:3000/public/dashboard/xxx</code>）</li>
                <li>编辑 <code style="background: rgba(255,255,255,0.1); padding: 2px 6px; border-radius: 4px;">frontend/src/pages/AnalyticsPage.vue</code>，替换第 73 行的 URL</li>
              </ol>
            </div>
            <div style="margin-top: 24px;">
              <h4 style="color: #ffffff; margin-bottom: 8px;">方案 2：在新窗口打开</h4>
              <el-button type="primary" @click="openMetabaseInNewWindow" style="margin-top: 8px;">
                在新窗口打开 Metabase
              </el-button>
            </div>
          </template>
        </el-alert>
      </div>
      
      <div v-if="!metabaseUrl" class="error-container">
        <el-alert
          title="Metabase Dashboard Not Configured"
          type="warning"
          :closable="false"
          show-icon
        >
          <template #default>
            <p>Please configure the Metabase dashboard URL in the component.</p>
            <p style="margin-top: 8px; font-size: 12px; color: #94a3b8;">
              To get your dashboard URL:
              <br />1. Open Metabase at <strong>http://localhost:3000</strong>
              <br />2. Create or open a dashboard
              <br />3. Click the "..." menu → "Sharing" → "Public link"
              <br />4. Copy the URL and update this component
            </p>
          </template>
        </el-alert>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue';
import { Loading } from '@element-plus/icons-vue';

const loading = ref(true);
const metabaseUrl = ref('');
const iframeError = ref(false);

function handleIframeLoad() {
  loading.value = false;
  iframeError.value = false;
}

function handleIframeError() {
  loading.value = false;
  iframeError.value = true;
}

function openMetabaseInNewWindow() {
  window.open('http://localhost:3000', '_blank');
}

onMounted(() => {
  // ============================================
  // Metabase Dashboard 配置
  // ============================================
  // 
  // 获取公开链接的步骤：
  // 1. 打开 Metabase: http://localhost:3000
  // 2. 打开你的 Dashboard (ID: 2)
  // 3. 点击右上角 "..." → "Sharing" → "Public link"
  // 4. 复制 URL，格式类似: http://localhost:3000/public/dashboard/abc123...
  // 5. 替换下面的 URL
  // ============================================
  
  // 方式1: 使用环境变量（生产环境推荐，优先级最高）
  const envUrl = import.meta.env.VITE_METABASE_URL;
  if (envUrl) {
    metabaseUrl.value = envUrl;
  } else {
    // 方式2: 使用公开链接（开发环境，已配置）
    // 公开链接格式：http://localhost:3000/public/dashboard/[token]
    // 获取方式：Metabase Dashboard → "..." → "Sharing" → "Public link"
    metabaseUrl.value = 'http://localhost:3000/public/dashboard/b8343525-8cc5-4718-8d87-f21674466302';
    
    // 设置超时检测，如果 5 秒后还没加载成功，显示错误提示
    setTimeout(() => {
      if (loading.value) {
        handleIframeError();
      }
    }, 5000);
  }
});
</script>

<style scoped>
.analytics-page {
  min-height: calc(100vh - 100px);
  padding: 24px;
  max-width: 1600px;
  margin: 0 auto;
}

.analytics-header {
  margin-bottom: 32px;
  text-align: center;
}

.analytics-title {
  font-size: 2.5rem;
  font-weight: 700;
  color: #ffffff;
  margin: 0 0 12px 0;
  letter-spacing: -0.5px;
}

.analytics-subtitle {
  font-size: 1.1rem;
  color: #cbd5e1;
  margin: 0;
  font-weight: 400;
}

.metabase-container {
  position: relative;
  width: 100%;
  min-height: 800px;
  background: rgba(15, 23, 42, 0.6);
  border-radius: 12px;
  border: 1px solid rgba(255, 255, 255, 0.1);
  overflow: hidden;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.4);
}

.metabase-iframe {
  width: 100%;
  height: 100%;
  min-height: 800px;
  border: none;
  display: block;
}

.loading-container {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  text-align: center;
  color: #cbd5e1;
}

.loading-container p {
  margin-top: 16px;
  font-size: 14px;
}

.error-container {
  padding: 48px;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .analytics-title {
    font-size: 1.8rem;
  }
  
  .analytics-subtitle {
    font-size: 0.95rem;
  }
  
  .metabase-container {
    min-height: 600px;
  }
  
  .metabase-iframe {
    min-height: 600px;
  }
}
</style>

