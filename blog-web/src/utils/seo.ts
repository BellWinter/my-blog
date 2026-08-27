// ============================================================
// SEO 工具：动态设置 <title>/<meta description>/og 标签
// - setPageMeta({ title, description, url, image })
// - 在 SPA 路由切换时调用，保证每篇文章有独立 SEO 信息
// - 站点名/描述来自 settings store（数据库可维护，默认值兜底）
// ============================================================

import { useSettingsStore } from '@/stores/settings'

interface PageMeta {
  title?: string
  description?: string
  url?: string
  image?: string
  type?: string
}

function upsertMeta(attr: 'name' | 'property', key: string, content: string) {
  let el = document.head.querySelector<HTMLMetaElement>(`meta[${attr}="${key}"]`)
  if (!el) {
    el = document.createElement('meta')
    el.setAttribute(attr, key)
    document.head.appendChild(el)
  }
  el.setAttribute('content', content)
}

function upsertLink(rel: string, href: string) {
  let el = document.head.querySelector<HTMLLinkElement>(`link[rel="${rel}"]`)
  if (!el) {
    el = document.createElement('link')
    el.setAttribute('rel', rel)
    document.head.appendChild(el)
  }
  el.setAttribute('href', href)
}

export function setPageMeta(meta: PageMeta) {
  const store = useSettingsStore()
  const siteName = store.siteName
  const siteDesc = store.siteDesc

  const fullTitle = meta.title ? `${meta.title} · ${siteName}` : siteName
  document.title = fullTitle

  const desc = meta.description || siteDesc
  upsertMeta('name', 'description', desc)
  upsertMeta('name', 'og:description', desc)
  upsertMeta('property', 'og:title', meta.title || siteName)
  upsertMeta('property', 'og:type', meta.type || 'website')
  if (meta.url) {
    upsertMeta('property', 'og:url', meta.url)
    upsertLink('canonical', meta.url)
  }
  if (meta.image) {
    upsertMeta('property', 'og:image', meta.image)
  } else {
    // 默认 og:image：站点 logo（可空，避免 404）
    upsertMeta('property', 'og:image', '')
  }
}

/** 文章页专属：把摘要清理为纯文本 description */
export function excerptToDescription(excerpt: string | null | undefined, fallback = ''): string {
  if (!excerpt) return fallback
  return excerpt.replace(/<[^>]+>/g, '').replace(/\s+/g, ' ').slice(0, 160)
}
