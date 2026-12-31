import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

// 浏览器直接访问或刷新页面（Accept 包含 text/html）时不走代理，交给前端 Vue Router
const apiProxy = () => ({
  target: 'http://localhost:80',
  changeOrigin: true,
  bypass(req) {
    if (req.method === 'GET' && req.headers.accept && req.headers.accept.includes('text/html')) {
      return '/index.html'
    }
  }
})

// https://vite.dev/config/
export default defineConfig({
  plugins: [vue()],
  server: {
    host: '0.0.0.0', // 允许局域网访问
    port: 5173, // 指定端口号
    proxy: {
      // 代理用户相关的API请求
      '/user': apiProxy(),
      // 代理商品相关的API请求
      '/goods': apiProxy(),
      // 代理订单相关的API请求
      '/orders': apiProxy(),
      // 代理商家申请相关的API请求
      '/application': apiProxy(),
      // 代理AI聊天相关的API请求
      '/model': apiProxy(),
      // 代理后台管理相关的API请求
      '/admin': apiProxy(),
      // 代理收藏相关的API请求
      '/favorite': apiProxy(),
      // 代理买卖家聊天相关的API请求
      '/im': apiProxy(),
      // 代理失物招领相关的API请求
      '/lostfound': apiProxy(),
      // 代理拍卖相关的API请求
      '/auction': apiProxy(),
      // 代理商家详情相关的API请求
      '/merchant': apiProxy(),
      // 代理订单评价相关的API请求
      '/review': apiProxy(),
      // 代理图片上传资源
      '/upload': apiProxy()
    }
  }
})
