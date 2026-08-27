// ============================================================
// 主题切换 composable（黑金深色为主 + 亮色为辅）
// - localStorage 持久化（'blog_theme'）
// - 未设置时跟随系统 prefers-color-scheme
// - 入口脚本（main.ts）同步在 <html> 上挂 data-theme，避免 FOUC
// ============================================================
import { ref, watchEffect } from 'vue'

export const THEME_STORAGE_KEY = 'blog_theme'

export type ThemeMode = 'dark' | 'light'

/** 解析初始主题：localStorage > 系统偏好 > 默认 dark */
function resolveInitialTheme(): ThemeMode {
  try {
    const saved = localStorage.getItem(THEME_STORAGE_KEY)
    if (saved === 'dark' || saved === 'light') return saved
  } catch {
    /* localStorage 不可用 */
  }
  if (typeof window !== 'undefined' && window.matchMedia) {
    return window.matchMedia('(prefers-color-scheme: light)').matches ? 'light' : 'dark'
  }
  return 'dark'
}

/** 把主题写到 <html data-theme>，全局 CSS 变量自动切换 */
function applyTheme(mode: ThemeMode) {
  document.documentElement.setAttribute('data-theme', mode)
}

const current = ref<ThemeMode>(resolveInitialTheme())

// 立即应用一次（保证首帧正确；main.ts 入口处也有一份防 FOUC）
if (typeof document !== 'undefined') {
  applyTheme(current.value)
}

/** 切换主题并持久化 */
export function setTheme(mode: ThemeMode) {
  current.value = mode
  applyTheme(mode)
  try {
    localStorage.setItem(THEME_STORAGE_KEY, mode)
  } catch {
    /* localStorage 不可用时仅本次生效 */
  }
}

/** 切换（当前为 dark → light，反之亦然） */
export function toggleTheme() {
  setTheme(current.value === 'dark' ? 'light' : 'dark')
}

/** 跟随系统偏好变化（仅当用户未手动设置过时） */
export function watchSystemTheme() {
  if (typeof window === 'undefined' || !window.matchMedia) return
  const mq = window.matchMedia('(prefers-color-scheme: light)')
  const handler = (e: MediaQueryListEvent) => {
    let saved: string | null = null
    try {
      saved = localStorage.getItem(THEME_STORAGE_KEY)
    } catch {
      /* ignore */
    }
    if (!saved) setTheme(e.matches ? 'light' : 'dark')
  }
  mq.addEventListener('change', handler)
}

/** 供 <script setup> 使用的响应式主题 */
export function useTheme() {
  return { theme: current, setTheme, toggleTheme }
}
