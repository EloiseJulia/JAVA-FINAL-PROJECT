import { defineConfig } from 'vite';
import vue from '@vitejs/plugin-vue';

export default defineConfig({
  plugins: [vue()],
  base: '/',
  server: {
    port: 5173
  },
  build: {
    outDir: 'dist',
    assetsDir: 'assets',
    sourcemap: false,
    rollupOptions: {
      output: {
        // 使用更安全的分割策略，避免循环依赖
        manualChunks(id) {
          // 将 Vue 核心库单独打包（必须在最前面）
          if (id.includes('node_modules/vue/') || id.includes('node_modules/vue@')) {
            return 'vue-core';
          }
          // 将 Vue Router 单独打包
          if (id.includes('node_modules/vue-router')) {
            return 'vue-router';
          }
          // Element Plus 及其图标库一起打包
          if (id.includes('node_modules/element-plus') || id.includes('node_modules/@element-plus')) {
            return 'element-plus';
          }
          // 其他 node_modules 依赖
          if (id.includes('node_modules')) {
            return 'vendor';
          }
        },
        chunkFileNames: 'assets/js/[name]-[hash].js',
        entryFileNames: 'assets/js/[name]-[hash].js',
        assetFileNames: 'assets/[ext]/[name]-[hash].[ext]'
      }
    },
    chunkSizeWarningLimit: 2000
  }
});


