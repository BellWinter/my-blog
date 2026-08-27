import request from './request'
import type { PageResult } from './request'

/** 仪表盘统计 */
export interface AdminStats {
  postCount: number
  categoryCount: number
  tagCount: number
  visitorCount: number
  totalViews: number
}

/** 后台文章表单 */
export interface PostForm {
  id?: number
  slug: string
  title: string
  excerpt?: string
  content: string
  coverImage?: string
  status: 'draft' | 'published' | 'archived'
  categoryId?: number | null
  isFeatured?: number
  tagIds?: number[]
}

// ==================== 统计 ====================

export function getStats() {
  return request.get<any, AdminStats>('/admin/stats')
}

// ==================== 文章管理 ====================

export function getAdminPosts(params: { page?: number; size?: number; status?: string; keyword?: string }) {
  return request.get<any, PageResult<any>>('/admin/posts', { params })
}

export function getAdminPost(id: number) {
  return request.get<any, any>(`/admin/posts/${id}`)
}

export function createPost(data: PostForm) {
  return request.post<any, any>('/admin/posts', data)
}

export function updatePost(id: number, data: PostForm) {
  return request.put<any, any>(`/admin/posts/${id}`, data)
}

export function deletePost(id: number) {
  return request.delete<any, void>(`/admin/posts/${id}`)
}

// ==================== 分类管理 ====================

export function getAdminCategories() {
  return request.get<any, any[]>('/admin/categories')
}

export function createCategory(data: { slug: string; name: string; description?: string; sortOrder?: number }) {
  return request.post<any, any>('/admin/categories', data)
}

export function updateCategory(id: number, data: { slug: string; name: string; description?: string; sortOrder?: number }) {
  return request.put<any, any>(`/admin/categories/${id}`, data)
}

export function deleteCategory(id: number) {
  return request.delete<any, void>(`/admin/categories/${id}`)
}

// ==================== 标签管理 ====================

export function getAdminTags() {
  return request.get<any, any[]>('/admin/tags')
}

export function createTag(data: { slug: string; name: string }) {
  return request.post<any, any>('/admin/tags', data)
}

export function updateTag(id: number, data: { slug: string; name: string }) {
  return request.put<any, any>(`/admin/tags/${id}`, data)
}

export function deleteTag(id: number) {
  return request.delete<any, void>(`/admin/tags/${id}`)
}

// ==================== 访问日志 ====================

export interface AccessLogRecord {
  ip: string
  visitCount: number
  firstVisitTime: string
  lastVisitTime: string
  browser: string
  device: string
  userAgent: string
}

export function getAccessLogs(params: { page?: number; size?: number; ip?: string }) {
  return request.get<any, PageResult<AccessLogRecord>>('/admin/access-logs', { params })
}

/** 访问量趋势点（后台折线图用） */
export interface VisitTrendPoint {
  date: string
  count: number
}

export function getAccessTrend(days = 7) {
  return request.get<any, VisitTrendPoint[]>('/admin/access-trend', { params: { days } })
}

// ==================== 时空留言管理 ====================

/** 留言记录（管理端，含发布者 IP） */
export interface GuestbookAdminRecord {
  id: number
  alias: string
  content: string
  ip: string
  createdAt: string
}

export function getAdminGuestbookMessages(params: { page?: number; size?: number }) {
  return request.get<any, PageResult<GuestbookAdminRecord>>('/admin/guestbook/messages', { params })
}

export function deleteAdminGuestbookMessage(id: number) {
  return request.delete<any, void>(`/admin/guestbook/messages/${id}`)
}

// ==================== 星空足迹管理 ====================

/** 星星记录（管理端，含点亮者 IP） */
export interface StarAdminRecord {
  id: number
  ip: string
  x: number
  y: number
  createdAt: string
}

export function getAdminStars(params: { page?: number; size?: number }) {
  return request.get<any, PageResult<StarAdminRecord>>('/admin/stars', { params })
}

export function deleteAdminStar(id: number) {
  return request.delete<any, void>(`/admin/stars/${id}`)
}

// ==================== 站点设置 ====================

/** 后台读取全部站点设置（直读数据库，不受公开接口缓存影响） */
export function getAdminSettings() {
  return request.get<any, Record<string, string>>('/admin/settings')
}

/** 保存站点设置（保存后自动清缓存，前台刷新立即生效） */
export function updateAdminSettings(data: Record<string, string>) {
  return request.put<any, void>('/admin/settings', data)
}
