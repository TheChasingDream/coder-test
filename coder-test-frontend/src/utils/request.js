import axios from 'axios'
import { ElMessage } from 'element-plus'

// 创建axios实例
const request = axios.create({
  baseURL: '/api',
  timeout: 300000,
  withCredentials: true // 携带cookie
})

// 40100 未登录/登录过期：清登录态并跳登录页（动态 import 规避与 router/store 的循环依赖）
function handleUnauthorized() {
  import('../stores/user').then(({ useUserStore }) => {
    const store = useUserStore()
    store.user = null
    store.isLoggedIn = false
  }).catch(() => {})
  import('../router').then(({ default: router }) => {
    if (router.currentRoute.value.path !== '/login') {
      router.push('/login')
    }
  }).catch(() => {})
}

// 请求拦截器
request.interceptors.request.use(
  (config) => {
    return config
  },
  (error) => {
    return Promise.reject(error)
  }
)

// 响应拦截器
request.interceptors.response.use(
  (response) => {
    const { data } = response
    
    // 如果是文件下载等特殊请求，直接返回
    if (response.config.responseType === 'blob') {
      return response
    }
    
    // 根据后端接口文档，正常响应格式为 { code, data, message }
    if (data.code === 0) {
      return data.data
    }
    // 40100：未登录/登录过期。除启动时的 /user/current 静默检查外，统一清态并跳登录
    if (data.code === 40100) {
      const url = response.config.url || ''
      if (!url.includes('/user/current')) {
        ElMessage.warning('登录已过期，请重新登录')
        handleUnauthorized()
      }
      return Promise.reject(new Error(data.message || '未登录'))
    }
    ElMessage.error(data.message || '请求失败')
    return Promise.reject(new Error(data.message || '请求失败'))
  },
  (error) => {
    console.error('请求错误:', error)
    
    if (error.response) {
      const { status, data } = error.response
      
      switch (status) {
        case 401:
          // 除 /user/current 静默检查外，统一清态并跳登录
          if (!error.config.url?.includes('/user/current')) {
            ElMessage.error('未登录或登录已过期')
            handleUnauthorized()
          }
          break
        case 403:
          ElMessage.error('没有权限')
          break
        case 404:
          ElMessage.error('请求的资源不存在')
          break
        case 500:
          ElMessage.error('服务器内部错误')
          break
        default:
          ElMessage.error(data?.message || '请求失败')
      }
    } else if (error.request) {
      ElMessage.error('网络连接失败')
    } else {
      ElMessage.error('请求配置错误')
    }
    
    return Promise.reject(error)
  }
)

export default request
