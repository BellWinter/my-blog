<template>
  <div class="black-gold-home">
    <div class="bg-grid" />
    <!-- P2-1 交互：鼠标光晕跟随（金色） -->
    <MouseGlow />
    <!-- P2-1 滚动进度条（页面顶部细条） -->
    <ScrollProgress />
    <!-- P2-1 返回顶部按钮 -->
    <BackTop />

    <header class="bg-nav">
      <span class="bg-nav__brand">W// BELLWINTER</span>
      <nav class="bg-nav__links">
        <a
          v-for="item in navItems"
          :key="item.target"
          :href="`#${item.target}`"
          @click.prevent="scrollTo(item.target)"
        >{{ t(`nav.${item.key}`) }}</a>
      </nav>
      <div class="bg-nav__lang">
        <button
          type="button"
          class="bg-nav__lang-btn"
          :class="{ 'is-active': locale === 'zh-CN' }"
          @click="switchLocale('zh-CN')"
        >简</button>
        <span class="bg-nav__lang-sep">/</span>
        <button
          type="button"
          class="bg-nav__lang-btn"
          :class="{ 'is-active': locale === 'en-US' }"
          @click="switchLocale('en-US')"
        >EN</button>
        <button
          type="button"
          class="bg-nav__theme"
          :title="theme === 'dark' ? t('theme.switchToLight') : t('theme.switchToDark')"
          @click="toggleTheme"
        >
          <svg v-if="theme === 'dark'" viewBox="0 0 24 24" width="15" height="15" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
            <circle cx="12" cy="12" r="4" />
            <path d="M12 2v2m0 16v2M4.9 4.9l1.4 1.4m11.4 11.4 1.4 1.4M2 12h2m16 0h2M4.9 19.1l1.4-1.4M17.7 6.3l1.4-1.4" />
          </svg>
          <svg v-else viewBox="0 0 24 24" width="15" height="15" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
            <path d="M21 12.8A9 9 0 1 1 11.2 3a7 7 0 0 0 9.8 9.8Z" />
          </svg>
        </button>
      </div>
    </header>

    <!-- ★ 站点数据统计横条：主页最上方（Hero 之上） -->
    <div class="bg-stats"><StatsBar /></div>

    <HeroSection @enter="scrollTo('identity')" />

    <main class="bg-main">
      <div id="posts" ref="postsRef" class="bg-anchor"><PostsSection /></div>
      <div id="identity" ref="identityRef" class="bg-anchor"><IdentitySection /></div>
      <div id="passion" ref="passionRef" class="bg-anchor"><PassionSection /></div>
      <div id="stars" ref="starsRef" class="bg-anchor"><StarMapSection /></div>
      <div id="guestbook" ref="guestbookRef" class="bg-anchor"><GuestbookSection /></div>
      <div id="connect" ref="connectRef" class="bg-anchor"><ConnectSection /></div>
    </main>

    <footer class="bg-footer">
      <span>{{ footerText }}</span>
    </footer>
  </div>
</template>

<script setup lang="ts">
import { computed, ref } from 'vue'
import { useI18n } from 'vue-i18n'
import { useTheme } from '@/composables/useTheme'
import HeroSection from '@/components/home/HeroSection.vue'
import StatsBar from '@/components/home/StatsBar.vue'
import PostsSection from '@/components/home/PostsSection.vue'
import IdentitySection from '@/components/home/IdentitySection.vue'
import PassionSection from '@/components/home/PassionSection.vue'
import StarMapSection from '@/components/home/StarMapSection.vue'
import GuestbookSection from '@/components/home/GuestbookSection.vue'
import ConnectSection from '@/components/home/ConnectSection.vue'
import { LANG_STORAGE_KEY } from '@/i18n'
import { setPageMeta } from '@/utils/seo'
import { useSettingsStore } from '@/stores/settings'
import MouseGlow from '@/components/common/MouseGlow.vue'
import ScrollProgress from '@/components/common/ScrollProgress.vue'
import BackTop from '@/components/common/BackTop.vue'

const { t, locale } = useI18n()
const { theme, toggleTheme } = useTheme()
const settingsStore = useSettingsStore()
const footerText = computed(() => settingsStore.footerText)

// 首页 SEO
setPageMeta({
  title: 'Winter 的世界',
  description: '个人数字档案 · 技术随笔 · 星空足迹',
  url: typeof window !== 'undefined' ? window.location.origin : undefined,
})

const navItems = [
  { key: 'posts', target: 'posts' },
  { key: 'identity', target: 'identity' },
  { key: 'passion', target: 'passion' },
  { key: 'stars', target: 'stars' },
  { key: 'guestbook', target: 'guestbook' },
  { key: 'connect', target: 'connect' },
]

function switchLocale(lang: 'zh-CN' | 'en-US') {
  locale.value = lang
  try {
    localStorage.setItem(LANG_STORAGE_KEY, lang)
  } catch {
    /* localStorage 不可用时仅本次生效 */
  }
}

const postsRef = ref<HTMLElement | null>(null)
const identityRef = ref<HTMLElement | null>(null)
const passionRef = ref<HTMLElement | null>(null)
const starsRef = ref<HTMLElement | null>(null)
const guestbookRef = ref<HTMLElement | null>(null)
const connectRef = ref<HTMLElement | null>(null)

const sectionRefs: Record<string, typeof postsRef> = {
  posts: postsRef,
  identity: identityRef,
  passion: passionRef,
  stars: starsRef,
  guestbook: guestbookRef,
  connect: connectRef,
}

function scrollTo(key: string) {
  sectionRefs[key]?.value?.scrollIntoView({ behavior: 'smooth', block: 'start' })
}
</script>

<style scoped lang="scss">
@use '@/assets/styles/_blackgold.scss' as *;

.black-gold-home {
  position: relative;
  min-height: 100vh;
  background: $bg-void;
  color: $text-hi;
  overflow-x: hidden;
}

.bg-grid {
  position: fixed;
  inset: 0;
  z-index: 0;
  pointer-events: none;
  background-image:
    linear-gradient(var(--grid-line) 1px, transparent 1px),
    linear-gradient(90deg, var(--grid-line) 1px, transparent 1px);
  background-size: 42px 42px;
}

.bg-nav {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  z-index: 100;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 28px;
  height: 60px;
  background: var(--nav-bg);
  backdrop-filter: blur(10px);
  border-bottom: 1px solid $border-gold-soft;

  &__brand {
    font-family: $font-mono;
    font-size: 14px;
    color: $gold-400;
    letter-spacing: 2px;
  }

  &__links {
    display: flex;
    gap: 20px;

    a {
      font-size: 14px;
      color: $text-mid;
      transition: color 0.2s;

      &:hover {
        color: $gold-300;
      }
    }
  }

  &__lang {
    display: flex;
    align-items: center;
    gap: 8px;
  }

  &__lang-sep {
    font-family: $font-mono;
    font-size: 12px;
    color: $gold-600;
  }

  &__theme {
    display: inline-flex;
    align-items: center;
    justify-content: center;
    background: none;
    border: 1px solid $border-gold-soft;
    border-radius: 6px;
    width: 26px;
    height: 26px;
    margin-left: 6px;
    cursor: pointer;
    color: $gold-500;
    transition: color 0.2s, border-color 0.2s, background 0.2s;

    &:hover {
      color: $gold-300;
      border-color: $border-gold;
      background: rgba(227, 184, 76, 0.1);
    }
  }

  &__lang-btn {
    background: none;
    border: none;
    padding: 4px 2px;
    cursor: pointer;
    font-family: $font-mono;
    font-size: 12px;
    letter-spacing: 1px;
    color: $gold-600;
    transition: color 0.2s;

    &:hover {
      color: $gold-400;
    }

    &.is-active {
      color: $gold-300;
      border-bottom: 1px solid $gold-500;
    }
  }
}

.bg-main {
  position: relative;
  z-index: 1;
  max-width: 1080px;
  margin: 0 auto;
  padding: 0 20px 60px;
}

.bg-anchor {
  scroll-margin-top: 76px;
  margin-bottom: 24px;
}

/* 顶部统计横条容器：与 bg-main 同宽，Hero 之上
   padding-top: 76px = 导航栏高度(60px) + 16px 间距，避免被 fixed 导航遮挡 */
.bg-stats {
  position: relative;
  z-index: 1;
  max-width: 1080px;
  margin: 0 auto;
  padding: 76px 20px 0;
}

.bg-footer {
  position: relative;
  z-index: 1;
  display: flex;
  justify-content: space-between;
  padding: 20px 28px;
  border-top: 1px solid $border-gold-soft;
  font-family: $font-mono;
  font-size: 11px;
  color: $gold-600;
  letter-spacing: 1px;
}

@media (max-width: 768px) {
  .bg-nav__links {
    gap: 10px;
    a {
      font-size: 12px;
    }
  }
}
</style>
