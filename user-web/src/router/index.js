import { createRouter, createWebHistory } from 'vue-router'
import { getToken } from '@/utils/auth'
import { useAuthStore } from '@/stores/auth'

const routes = [
  {
    path: '/login',
    component: () => import('@/views/login/Index.vue'),
    meta: { public: true }
  },
  {
    path: '/register',
    component: () => import('@/views/login/Register.vue'),
    meta: { public: true }
  },
  {
    path: '/share/timeline/:slug',
    component: () => import('@/views/public/PublicTimeline.vue'),
    meta: { public: true }
  },
  {
    path: '/share/:slug',
    component: () => import('@/views/public/Share.vue'),
    meta: { public: true }
  },
  {
    path: '/',
    component: () => import('@/layout/UserLayout.vue'),
    children: [
      {
        path: '',
        component: () => import('@/views/home/Index.vue'),
        meta: { requiresAuth: true, title: '项目首页' }
      },
      {
        path: 'pricing',
        component: () => import('@/views/pricing/Index.vue'),
        meta: { public: true, title: '定价' }
      },
      {
        path: 'pricing/result',
        component: () => import('@/views/pricing/Result.vue'),
        meta: { public: true, title: '支付结果' }
      },
      {
        path: 'account',
        component: () => import('@/views/account/Index.vue'),
        meta: { requiresAuth: true, title: '账户中心' }
      },
      {
        path: 'team',
        component: () => import('@/views/team/Index.vue'),
        meta: { requiresAuth: true, title: '团队' }
      },
      {
        path: 'invite/:token',
        component: () => import('@/views/team/Accept.vue'),
        meta: { requiresAuth: true, title: '接受邀请' }
      },
      {
        path: 'worlds',
        component: () => import('@/views/world/List.vue'),
        meta: { requiresAuth: true, title: '我的世界观' }
      },
      {
        path: 'worlds/:id',
        component: () => import('@/views/world/Detail.vue'),
        meta: { requiresAuth: true, title: '世界观详情' }
      },
      {
        path: 'worlds/:id/relations',
        component: () => import('@/views/world/Relations.vue'),
        meta: { requiresAuth: true, title: '关系图' }
      },
      {
        path: 'worlds/:id/timeline',
        component: () => import('@/views/world/Timeline.vue'),
        meta: { requiresAuth: true, title: '时间轴' }
      },
      {
        path: 'worlds/:id/codex',
        component: () => import('@/views/world/Codex.vue'),
        meta: { requiresAuth: true, title: '图鉴地图' }
      },
      {
        path: 'worlds/:id/share-card',
        component: () => import('@/views/world/ShareCard.vue'),
        meta: { requiresAuth: true, title: '展示卡' }
      },
      {
        path: 'worlds/:id/ai',
        component: () => import('@/views/world/Ai.vue'),
        meta: { requiresAuth: true, title: 'AI 设定检查' }
      }
    ]
  },
  {
    path: '/403',
    component: () => import('@/views/error/403.vue'),
    meta: { public: true }
  },
  {
    path: '/:pathMatch(.*)*',
    component: () => import('@/views/error/404.vue'),
    meta: { public: true }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach(async (to) => {
  if (to.meta.public) {
    return true
  }
  if (!getToken()) {
    return { path: '/login', query: { redirect: to.fullPath } }
  }
  const auth = useAuthStore()
  if (!auth.user) {
    try {
      await auth.fetchMe()
    } catch {
      auth.logout()
      return { path: '/login', query: { redirect: to.fullPath } }
    }
  }
  return true
})

export default router
