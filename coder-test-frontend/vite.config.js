import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import AutoImport from 'unplugin-auto-import/vite'
import Components from 'unplugin-vue-components/vite'
import { ElementPlusResolver } from 'unplugin-vue-components/resolvers'
import { imagetools } from 'vite-imagetools'

// https://vitejs.dev/config/
export default defineConfig({
  plugins: [
    vue(),
    imagetools(),
    // 按需引入 Element Plus API，并自动带上对应样式
    AutoImport({
      resolvers: [ElementPlusResolver({ importStyle: 'css' })],
      dts: false
    }),
    // 按需引入 Element Plus 组件/指令，并自动带上对应样式
    Components({
      resolvers: [ElementPlusResolver({ importStyle: 'css' })],
      dts: false
    })
  ],
  server: {
    port: 3001,
    proxy: {
      '/api': {
        target: 'http://localhost:8123',
        changeOrigin: true
      }
    }
  },
  build: {
    chunkSizeWarningLimit: 1600,
    rollupOptions: {
      output: {
        manualChunks(id) {
          // 仅把稳定的 Vue 运行时单独成块（利于长期缓存）；其余交给 Vite 按路由默认拆分
          if (id.includes('node_modules') && (id.includes('vue-router') || id.includes('pinia') || id.includes('/vue/') || id.includes('@vue/'))) {
            return 'vue-vendor'
          }
        }
      }
    }
  }
})
