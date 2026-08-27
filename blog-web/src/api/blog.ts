import request from './request'
import type { PageResult } from './request'

/**
 * 文章列表项（后端 MyBatis 返回 Map，字段名为 SQL 列别名 snake_case）
 * 与 PostMapper.xml 的 PostListColumns 一一对应
 */
export interface PostListItem {
  id: number
  slug: string
  title: string
  excerpt: string | null
  cover_image: string | null
  views: number
  is_featured: boolean
  published_at: string
  category_name: string | null
  category_slug: string | null
  author_name: string | null
}

/** 文章详情（含正文和分类/作者 id） */
export interface PostDetail extends PostListItem {
  content: string
  category_id: number | null
  author_id: number | null
}

/** 分类（后端返回 Map，字段含 postCount） */
export interface CategoryItem {
  id: number
  slug: string
  name: string
  description: string | null
  parentId: number | null
  sortOrder: number
  postCount: number
}

/** 标签（后端返回 Map，字段含 post_count） */
export interface TagItem {
  id: number
  slug: string
  name: string
  post_count: number
}

/** 文章分页列表（categoryId 为数字 id，后端用 Integer 接收） */
export function getPosts(params: { page?: number; size?: number; categoryId?: number; tagSlug?: string }) {
  return request.get<any, PageResult<PostListItem>>('/blog/posts', { params })
}

/** 文章详情（按 slug） */
export function getPostBySlug(slug: string) {
  return request.get<any, PostDetail>(`/blog/posts/${slug}`)
}

/** 文章的标签 */
export function getPostTags(slug: string) {
  return request.get<any, TagItem[]>(`/blog/posts/${slug}/tags`)
}

/** 分类列表 */
export function getCategories() {
  return request.get<any, CategoryItem[]>('/blog/categories')
}

/** 标签列表 */
export function getTags() {
  return request.get<any, TagItem[]>('/blog/tags')
}

/** 搜索文章 */
export function searchPosts(keyword: string, page = 1) {
  return request.get<any, PageResult<PostListItem>>('/blog/search', { params: { keyword, page } })
}

/** 站点设置（后端返回 Record<key,value>，key 含 site_name / site_description 等 snake_case） */
export function getSettings() {
  return request.get<any, Record<string, string>>('/blog/settings')
}

/** 站点统计（文章总量/今日访客/总访客，Redis 缓存 5min，主页统计条用） */
export interface SiteStats {
  postCount: number
  todayVisitors: number
  totalVisitors: number
}

export function getStats() {
  return request.get<any, SiteStats>('/blog/stats')
}
