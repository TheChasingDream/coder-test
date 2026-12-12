import { createApp } from 'vue'
import { createPinia } from 'pinia'
// Element Plus 样式按需：组件样式由 resolver 注入，这里补基础变量与编程式组件样式
import 'element-plus/theme-chalk/base.css'
import 'element-plus/es/components/message/style/css'
import 'element-plus/es/components/message-box/style/css'
import 'element-plus/es/components/loading/style/css'

import App from './App.vue'
import router from './router'

const app = createApp(App)

app.use(createPinia())
app.use(router)

app.mount('#app')
