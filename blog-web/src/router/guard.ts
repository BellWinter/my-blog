import type { Router } from 'vue-router'
import { useUserStore } from '@/stores/user'

/**
 * 全局路由守卫
 * - 公开页面（/login、/admin/login）直接放行
 * - /admin/** 需要管理员 token，否则跳 /admin/login
 * - 其余页面需要访客登录，否则跳 /login
 *
 * 访客会话说明：
 * - 访客 token 存于 sessionStorage（F5 刷新保留、关闭标签页后失效）
 * - JWT 有效期 7 天，刷新后 token 直接恢复，无需重新进入
 */
export function setupRouterGuard(router: Router) {
  router.beforeEach((to) => {
    const userStore = useUserStore()

    // 公开页面
    if (to.meta.public) {
      return true
    }

    // 管理后台
    if (to.meta.requiresAdmin || to.path.startsWith('/admin')) {
      if (!userStore.isAdmin) {
        return { path: '/admin/login', query: { redirect: to.fullPath } }
      }
      return true
    }

    // 访客区域：管理员持久态不能替代本次访客会话。
    const isVisitorSession = userStore.user?.type === 'visitor' || userStore.user?.type === 'anonymous'
    if (to.meta.requiresAuth && (!userStore.isLoggedIn || !isVisitorSession)) {
      return { path: '/login', query: { redirect: to.fullPath } }
    }

    return true
  })

  router.afterEach((to) => {
    // 文章详情页由组件自行设置 SEO title（含文章名），这里不覆盖
    if (to.name === 'PostDetail') return
    const title = to.meta.title as string | undefined
    if (title) {
      document.title = title
    }
  })
}
