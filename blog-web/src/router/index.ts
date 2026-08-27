import { createRouter, createWebHistory } from 'vue-router'
import type { RouteRecordRaw } from 'vue-router'

/**
 * 路由表
 * meta.requiresAuth: 需要登录（访客或管理员均可）
 * meta.requiresAdmin: 需要管理员角色
 */
const routes: RouteRecordRaw[] = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/LoginView.vue'),
    meta: { title: '欢迎', public: true },
  },
  {
    path: '/',
    name: 'BlackGoldHome',
    component: () => import('@/views/BlackGoldHome.vue'),
    meta: { title: '首页', requiresAuth: true },
  },
  {
    path: '/posts',
    name: 'PostsArchive',
    component: () => import('@/views/PostsArchiveView.vue'),
    meta: { title: '全部文章', requiresAuth: true },
  },
  {
    path: '/posts/:slug',
    name: 'PostDetail',
    component: () => import('@/views/PostDetailView.vue'),
    meta: { title: '文章详情', requiresAuth: true },
  },
  {
    path: '/admin/login',
    name: 'AdminLogin',
    component: () => import('@/views/admin/AdminLoginView.vue'),
    meta: { title: '管理员登录', public: true },
  },
  {
    path: '/admin',
    component: () => import('@/layouts/AdminLayout.vue'),
    meta: { requiresAdmin: true },
    children: [
      {
        path: '',
        name: 'AdminDashboard',
        component: () => import('@/views/admin/DashboardView.vue'),
        meta: { title: '仪表盘', requiresAdmin: true },
      },
      {
        path: 'posts',
        name: 'AdminPosts',
        component: () => import('@/views/admin/PostListView.vue'),
        meta: { title: '文章管理', requiresAdmin: true },
      },
      {
        path: 'posts/new',
        name: 'AdminPostNew',
        component: () => import('@/views/admin/PostEditView.vue'),
        meta: { title: '新建文章', requiresAdmin: true },
      },
      {
        path: 'posts/:id',
        name: 'AdminPostEdit',
        component: () => import('@/views/admin/PostEditView.vue'),
        meta: { title: '编辑文章', requiresAdmin: true },
      },
      {
        path: 'categories',
        name: 'AdminCategories',
        component: () => import('@/views/admin/CategoryView.vue'),
        meta: { title: '分类管理', requiresAdmin: true },
      },
      {
        path: 'tags',
        name: 'AdminTags',
        component: () => import('@/views/admin/TagView.vue'),
        meta: { title: '标签管理', requiresAdmin: true },
      },
      {
        path: 'access-logs',
        name: 'AdminAccessLogs',
        component: () => import('@/views/admin/AccessLogView.vue'),
        meta: { title: '访问日志', requiresAdmin: true },
      },
      {
        path: 'guestbook',
        name: 'AdminGuestbook',
        component: () => import('@/views/admin/GuestbookAdminView.vue'),
        meta: { title: '留言管理', requiresAdmin: true },
      },
      {
        path: 'stars',
        name: 'AdminStars',
        component: () => import('@/views/admin/StarAdminView.vue'),
        meta: { title: '星空足迹', requiresAdmin: true },
      },
      {
        path: 'settings',
        name: 'AdminSettings',
        component: () => import('@/views/admin/SettingsView.vue'),
        meta: { title: '站点设置', requiresAdmin: true },
      },
    ],
  },
  {
    path: '/:pathMatch(.*)*',
    redirect: '/',
  },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior: () => ({ top: 0 }),
})

export default router
