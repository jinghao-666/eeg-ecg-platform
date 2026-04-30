import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import path from 'path'

// https://vitejs.dev/config/
export default defineConfig({
  plugins: [vue()],
  // 配置路径别名（方便代码中引用）
  resolve: {
    alias: {
      '@': path.resolve(__dirname, 'src')
    }
  },
  // 开发环境配置
  server: {
    port: 5173, // 端口号
    open: true, // 启动后自动打开浏览器
    cors: true, // 允许跨域（对接后端时需要）
    proxy: {
      '/api': {
        target: 'http://localhost:8080', // 后端服务器地址
        changeOrigin: true, // 是否改变源
        // 移除路径重写，因为后端已经有/api上下文路径
        
      }
    }
  }
})