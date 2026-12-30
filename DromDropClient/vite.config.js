import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

// https://vite.dev/config/
export default defineConfig({
  plugins: [vue()],
  server: {
    host: '0.0.0.0', // 允许局域网访问
    port: 5173, // 指定端口号
    proxy: {
      // 代理用户相关的API请求
      '/user': {
        target: 'http://localhost:80',
        changeOrigin: true,
      },
      // 代理商品相关的API请求
      '/goods': {
        target: 'http://localhost:80',
        changeOrigin: true,
      },
      // 代理订单相关的API请求
      '/orders': {
        target: 'http://localhost:80',
        changeOrigin: true,
      },
      // 代理商家申请相关的API请求
      '/application': {
        target: 'http://localhost:80',
        changeOrigin: true,
      },
      // 代理AI聊天相关的API请求
      '/model': {
        target: 'http://localhost:80',
        changeOrigin: true,
      },
      // 代理后台管理相关的API请求
      '/admin': {
        target: 'http://localhost:80',
        changeOrigin: true,
      },
      // 代理收藏相关的API请求
      '/favorite': {
        target: 'http://localhost:80',
        changeOrigin: true,
      },
      // 代理买卖家聊天相关的API请求
      '/im': {
        target: 'http://localhost:80',
        changeOrigin: true,
      },
      // 代理失物招领相关的API请求
      '/lostfound': {
        target: 'http://localhost:80',
        changeOrigin: true,
      },
      // 代理拍卖相关的API请求
      '/auction': {
        target: 'http://localhost:80',
        changeOrigin: true,
      }
    }
  }
})
