import { createApp } from 'vue'
import './style.css'
import App from './App.vue'
import router from './router'
import Vant from 'vant'
import 'vant/lib/index.css'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import zhCn from 'element-plus/es/locale/lang/zh-cn'
import { resolveImageUrl } from './utils/image'

const app = createApp(App)

// 使用路由、Vant（用户端）和Element Plus（管理后台）
app.use(router)
app.use(Vant)
app.use(ElementPlus, { locale: zhCn })

// 全局图片地址解析：兼容相对路径和历史绝对地址
app.config.globalProperties.$img = resolveImageUrl

app.mount('#app')
