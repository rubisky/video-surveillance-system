import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/stores/user'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/login',
      name: 'Login',
      component: () => import('@/views/Login/index.vue'),
      meta: { title: '登录' }
    },
    {
      path: '/',
      name: 'Layout',
      component: () => import('@/layout/index.vue'),
      redirect: '/dashboard',
      children: [
        {
          path: '/dashboard',
          name: 'Dashboard',
          component: () => import('@/views/Dashboard/index.vue'),
          meta: { title: '控制台', icon: 'dashboard' }
        },
        {
          path: '/monitor',
          name: 'Monitor',
          component: () => import('@/views/Monitor/index.vue'),
          meta: { title: '实时监控', icon: 'video-camera' }
        },
        {
          path: '/analysis',
          name: 'Analysis',
          component: () => import('@/views/Analysis/index.vue'),
          meta: { title: '智能分析', icon: 'cpu' }
        },
        {
          path: '/search',
          name: 'Search',
          component: () => import('@/views/Search/index.vue'),
          meta: { title: '智能检索', icon: 'search' }
        },
        {
          path: '/control',
          name: 'Control',
          component: () => import('@/views/Control/index.vue'),
          meta: { title: '布控管理', icon: 'bell' }
        },
        {
          path: '/device',
          name: 'Device',
          component: () => import('@/views/Device/index.vue'),
          meta: { title: '设备管理', icon: 'monitor' }
        },
        {
          path: '/ai-task',
          name: 'AiTask',
          component: () => import('@/views/AiTask/index.vue'),
          meta: { title: 'AI任务', icon: 'operation' }
        },
        {
          path: '/system',
          name: 'System',
          component: () => import('@/views/System/index.vue'),
          meta: { title: '系统管理', icon: 'setting' }
        }
      ]
    },
    {
      path: '/:pathMatch(.*)*',
      name: 'NotFound',
      component: () => import('@/views/Error/404.vue'),
      meta: { title: '404' }
    }
  ]
})

// 路由守卫
router.beforeEach(async (to, from, next) => {
  const userStore = useUserStore()
  
  // 设置页面标题
  if (to.meta.title) {
    document.title = `${to.meta.title} - 视频侦查系统大模型`
  }
  
  // 检查是否需要登录
  if (to.path !== '/login' && !userStore.token) {
    next('/login')
    return
  }
  
  // 检查是否已经登录但访问登录页
  if (to.path === '/login' && userStore.token) {
    next('/')
    return
  }
  
  next()
})

export default router