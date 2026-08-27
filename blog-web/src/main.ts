import { createApp } from 'vue'
import { createPinia } from 'pinia'
import { useSettingsStore } from '@/stores/settings'
import ElementPlus from 'element-plus'
import zhCn from 'element-plus/es/locale/lang/zh-cn'
import 'element-plus/dist/index.css'
import 'element-plus/theme-chalk/dark/css-vars.css'

import App from './App.vue'
import router from './router'
import { setupRouterGuard } from './router/guard'
import i18n from './i18n'
import { THEME_STORAGE_KEY, watchSystemTheme } from './composables/useTheme'
import type { ThemeMode } from './composables/useTheme'

import '@/assets/styles/global.scss'

// 主题防 FOUC：在 Vue 挂载前同步 <html data-theme>
// （global.scss 的 :root/[data-theme] 变量随之生效）
;(function applyThemeBeforeMount() {
  try {
    const saved = localStorage.getItem(THEME_STORAGE_KEY)
    const mode: ThemeMode =
      saved === 'dark' || saved === 'light'
        ? saved
        : window.matchMedia('(prefers-color-scheme: light)').matches
          ? 'light'
          : 'dark'
    document.documentElement.setAttribute('data-theme', mode)
  } catch {
    document.documentElement.setAttribute('data-theme', 'dark')
  }
})()

setupRouterGuard(router)

const app = createApp(App)

const pinia = createPinia()
app.use(pinia)
// 启动即加载站点设置（site_name/描述/社交链接等，失败走默认值兜底）
useSettingsStore(pinia).load()

app.use(router)
app.use(i18n)
app.use(ElementPlus, { locale: zhCn })

// 跟随系统偏好（仅未手动设置时）
watchSystemTheme()

app.mount('#app')
