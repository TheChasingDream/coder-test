import { createApp } from 'vue'
import { createPinia } from 'pinia'
// 保留完整样式作为兜底；组件/图标已改为按需引入
import 'element-plus/dist/index.css'

import App from './App.vue'
import router from './router'

const app = createApp(App)

app.use(createPinia())
app.use(router)

app.mount('#app')
