import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '../stores/user'

const routes = [
  {
    path: '/',
    redirect: '/home'
  },
  {
    path: '/home',
    name: 'Home',
    component: () => import('../views/Home.vue')
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/Login.vue')
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('../views/Register.vue')
  },
  {
    path: '/challenge',
    name: 'Challenge',
    component: () => import('../views/Challenge.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/history',
    name: 'History',
    component: () => import('../views/History.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/result/:id',
    name: 'Result',
    component: () => import('../views/Result.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/admin',
    name: 'Admin',
    component: () => import('../views/Admin.vue'),
    meta: { requiresAuth: true, requiresAdmin: true }
  },
  {
    // 兜底：未匹配路由重定向首页
    path: '/:pathMatch(.*)*',
    name: 'NotFound',
    redirect: '/home'
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior: () => ({ top: 0 })
})

// 路由守卫
router.beforeEach(async (to, from, next) => {
  const userStore = useUserStore()
  
  
  if (to.meta.requiresAuth) {
    // 如果需要认证但用户未登录，尝试获取用户信息
    if (!userStore.isLoggedIn) {
      await userStore.getCurrentUser()
      
      // 再次检查登录状态
      if (!userStore.isLoggedIn) {
        next('/login')
        return
      }
    }

    // 检查管理员权限
    if (to.meta.requiresAdmin) {
      if (!userStore.user || userStore.user.userRole !== 'admin') {
        next('/')
        return
      }
    }
  }
  
  next()
})

export default router
