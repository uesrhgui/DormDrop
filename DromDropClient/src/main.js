import { createApp } from 'vue'
import './style.css'
import App from './App.vue'
import router from './router'
import Vant from 'vant'
import 'vant/lib/index.css'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import zhCn from 'element-plus/es/locale/lang/zh-cn'

const app = createApp(App)

// 使用路由、Vant（用户端）和Element Plus（管理后台）
app.use(router)
app.use(Vant)
app.use(ElementPlus, { locale: zhCn })

app.mount('#app')
