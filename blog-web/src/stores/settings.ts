// ============================================================
// 站点设置 Pinia store
// - 启动时从 GET /blog/settings 拉取，合并默认值 DEFAULTS 兜底
// - 接口失败 / 未加载完成时使用默认值，页面不崩
// - 接入后：site_name / site_description / footer_text / 社交链接
//   等全部变为"数据库可维护"，替换前端硬编码
// ============================================================

import { defineStore } from 'pinia'
import { getSettings } from '@/api/blog'

export interface SiteSettings {
  site_name: string
  site_description: string
  site_url: string
  footer_text: string
  social_github: string
  social_twitter: string
  posts_per_page: string
  /** 扩展字段：站长笔名（settings 表后续可加，无值时回退 site_name） */
  author_name?: string
}

/** 默认值 = 当前硬编码内容（接口失败/未加载时兜底） */
export const DEFAULTS: SiteSettings = {
  site_name: 'Bellwinter.top',
  site_description: 'Winter 的个人数字档案 · 技术随笔 · 星空足迹',
  site_url: 'https://bellwinter.top',
  footer_text: '© 2026 Winter',
  social_github: 'https://github.com/BellWinter',
  social_twitter: '',
  posts_per_page: '10',
  author_name: 'F0xy',
}

export const useSettingsStore = defineStore('settings', {
  state: () => ({
    settings: { ...DEFAULTS } as SiteSettings,
    /** 是否已从后端加载成功（仅用于诊断/调试，不阻塞渲染） */
    loaded: false,
  }),

  getters: {
    siteName: (s) => s.settings.site_name || DEFAULTS.site_name,
    siteDesc: (s) => s.settings.site_description || DEFAULTS.site_description,
    siteUrl: (s) => s.settings.site_url || DEFAULTS.site_url,
    footerText: (s) => s.settings.footer_text || DEFAULTS.footer_text,
    socialGithub: (s) => s.settings.social_github || DEFAULTS.social_github,
    socialTwitter: (s) => s.settings.social_twitter || DEFAULTS.social_twitter,
    postsPerPage: (s) => s.settings.posts_per_page || DEFAULTS.posts_per_page,
    authorName: (s) => s.settings.author_name || DEFAULTS.author_name || s.settings.site_name || DEFAULTS.site_name,
  },

  actions: {
    /** 拉取站点设置；失败静默，保持默认值 */
    async load() {
      try {
        const data = await getSettings()
        if (data && typeof data === 'object') {
          this.settings = { ...DEFAULTS, ...data }
          this.loaded = true
        }
      } catch {
        // 静默失败：网络异常/接口 500 时继续用默认值
      }
    },
  },
})
