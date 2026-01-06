import { createApp } from 'vue'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
// 引入Element Plus图标
import * as ElementPlusIconsVue from '@element-plus/icons-vue'
// 引入路由
import router from '@/router'
// 引入Pinia
import { createPinia } from 'pinia'
// 引入Axios（挂载到全局）
import axios from '@/api'
// 引入全局样式
import '@/assets/css/global.css'
// 根组件
import App from './App.vue'

const app = createApp(App)

// 注册Element Plus图标
for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
  app.component(key, component)
}

// 全局挂载
app.use(ElementPlus)
app.use(createPinia())
app.use(router)
app.config.globalProperties.$axios = axios

app.mount('#app')