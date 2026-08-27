import { createI18n } from 'vue-i18n'
import zhCN from './lang/zh-CN'
import enUS from './lang/en-US'

// 本地存储 key：黑金主页语言偏好
export const LANG_STORAGE_KEY = 'blog_lang'

// 语言包（仅黑金主页；旧页面文案后续如需国际化再扩展）
const messages = {
  'zh-CN': zhCN,
  'en-US': enUS,
}

export type AppLocale = keyof typeof messages

/**
 * 解析初始语言：
 * 1. localStorage 有记录 → 沿用
 * 2. 未设置 → 跟随浏览器语言（zh* → 中文，其余 → 英文）
 */
function resolveInitialLocale(): AppLocale {
  try {
    const saved = localStorage.getItem(LANG_STORAGE_KEY)
    if (saved === 'zh-CN' || saved === 'en-US') return saved
  } catch {
    /* localStorage 不可用时忽略 */
  }
  const nav = typeof navigator !== 'undefined' ? navigator.language : ''
  return nav.toLowerCase().startsWith('zh') ? 'zh-CN' : 'en-US'
}

const i18n = createI18n({
  legacy: false,
  locale: resolveInitialLocale(),
  fallbackLocale: 'zh-CN',
  messages,
})

export default i18n
