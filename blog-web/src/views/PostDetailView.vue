<template>
  <div class="post-blackgold">
    <div class="bg-grid" />
    <!-- P2-1 交互：滚动进度条 + 返回顶部 -->
    <ScrollProgress />
    <BackTop />

    <!-- 顶部导航（黑金同款：品牌 + 返回主页 + 主题/语言） -->
    <header class="bg-nav">
      <span class="bg-nav__brand">W// BELLWINTER</span>
      <nav class="bg-nav__links">
        <router-link to="/" class="bg-nav__back">← {{ t('post.backHome') }}</router-link>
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

    <main class="bg-main">
      <!-- 加载态 -->
      <div v-if="loading" class="post-state">
        <span class="post-state__text">{{ t('post.loading') }}</span>
      </div>

      <!-- 文章不存在 -->
      <div v-else-if="!post" class="post-state">
        <span class="post-state__text">{{ t('post.notFound') }}</span>
        <router-link to="/" class="post-state__back">← {{ t('post.backHome') }}</router-link>
      </div>

      <!-- 文章详情：正文 + 侧边目录 -->
      <div v-else class="post-layout">
        <article class="post-detail">
        <!-- 头部卡片 -->
        <header class="post-header">
          <div class="post-meta">
            <span v-if="post.category_name" class="post-meta__cat">{{ post.category_name }}</span>
            <span class="post-meta__date">{{ formatDate(post.published_at) }}</span>
            <span class="post-meta__dot">·</span>
            <span class="post-meta__views">{{ t('posts.views', { count: post.views }) }}</span>
            <span class="post-meta__dot">·</span>
            <span class="post-meta__read">{{ t('post.readTime', { min: readMinutes }) }}</span>
          </div>
          <h1 class="post-title">{{ post.title }}</h1>
          <p v-if="post.author_name" class="post-author">{{ t('post.author', { name: post.author_name }) }}</p>
        </header>

        <!-- 封面 -->
        <div v-if="post.cover_image" class="post-cover">
          <img :src="post.cover_image" :alt="post.title" loading="lazy" />
        </div>

        <!-- 正文 -->
        <div ref="contentRef" class="post-content" v-html="post.content"></div>

        <!-- 标签（静态展示，不可点击） -->
        <div v-if="tags.length" class="post-tags">
          <span class="post-tags__label">{{ t('post.tags') }}</span>
          <span
            v-for="tag in tags"
            :key="tag.id"
            class="post-tags__item"
          ># {{ tag.name }}</span>
        </div>

        <!-- P2-5 分享：复制链接 / 微博 / QQ空间 / 微信 / 邮件 -->
        <ShareBar :title="post.title" />

        <!-- 上一篇 / 下一篇 -->
        <nav class="post-pager">
          <router-link
            v-if="prevPost"
            :to="`/posts/${prevPost.slug}`"
            class="post-pager__item"
          >
            <span class="post-pager__dir">← {{ t('post.prev') }}</span>
            <span class="post-pager__title">{{ prevPost.title }}</span>
          </router-link>
          <span v-else class="post-pager__item post-pager__item--empty">
            <span class="post-pager__dir">← {{ t('post.prev') }}</span>
            <span class="post-pager__title">{{ t('post.none') }}</span>
          </span>

          <router-link
            v-if="nextPost"
            :to="`/posts/${nextPost.slug}`"
            class="post-pager__item post-pager__item--right"
          >
            <span class="post-pager__dir">{{ t('post.next') }} →</span>
            <span class="post-pager__title">{{ nextPost.title }}</span>
          </router-link>
          <span v-else class="post-pager__item post-pager__item--right post-pager__item--empty">
            <span class="post-pager__dir">{{ t('post.next') }} →</span>
            <span class="post-pager__title">{{ t('post.none') }}</span>
          </span>
        </nav>

        <!-- 返回列表 -->
        <div class="post-back">
          <router-link to="/" class="post-back__link">← {{ t('post.backList') }}</router-link>
        </div>
        </article>

        <!-- 侧边目录 TOC -->
        <aside class="post-toc" :class="{ 'post-toc--open': tocOpen }">
          <button type="button" class="post-toc__toggle" @click="tocOpen = !tocOpen">
            <span>{{ t('post.toc') }}</span>
            <span class="post-toc__arrow">{{ tocOpen ? '−' : '+' }}</span>
          </button>
          <nav v-show="tocOpen" class="post-toc__body">
            <a
              v-for="item in tocItems"
              :key="item.id"
              :href="`#${item.id}`"
              class="post-toc__link"
              :class="[`post-toc__link--l${item.level}`, { 'is-active': item.id === activeTocId }]"
              @click.prevent="scrollToHeading(item.id)"
            >{{ item.text }}</a>
            <div v-if="!tocItems.length" class="post-toc__empty">//</div>
          </nav>
        </aside>
      </div>
    </main>

    <footer class="bg-footer">
      <span>{{ footerText }}</span>
    </footer>
  </div>
</template>

<script setup lang="ts">
import { computed, ref, watch, onMounted, onBeforeUnmount, nextTick } from 'vue'
import { useRoute } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { getPostBySlug, getPostTags, getPosts } from '@/api/blog'
import type { PostDetail, TagItem, PostListItem } from '@/api/blog'
import { LANG_STORAGE_KEY } from '@/i18n'
import { useTheme } from '@/composables/useTheme'
import { highlightAllCodeBlocks } from '@/utils/highlight'
import { setPageMeta, excerptToDescription } from '@/utils/seo'
import { useSettingsStore } from '@/stores/settings'
import ScrollProgress from '@/components/common/ScrollProgress.vue'
import BackTop from '@/components/common/BackTop.vue'
import ShareBar from '@/components/common/ShareBar.vue'

const { t, locale } = useI18n()
const { theme, toggleTheme } = useTheme()
const route = useRoute()
const settingsStore = useSettingsStore()
const footerText = computed(() => settingsStore.footerText)

const post = ref<PostDetail | null>(null)
const tags = ref<TagItem[]>([])
const loading = ref(true)
const prevPost = ref<PostListItem | null>(null)
const nextPost = ref<PostListItem | null>(null)

// ---- TOC 目录 ----
const contentRef = ref<HTMLElement | null>(null)
const tocOpen = ref(true)
const activeTocId = ref('')
const tocItems = ref<{ id: string; text: string; level: number }[]>([])
let scrollListener: (() => void) | null = null

/** 正文纯文本 → 估算阅读分钟数（中文按 ~400 字/分） */
const readMinutes = ref(0)

/** 从渲染后的正文 DOM 提取 h2/h3 生成目录，并给标题补 id（不破坏原 DOM 内容） */
function buildToc() {
  const root = contentRef.value
  if (!root) {
    tocItems.value = []
    readMinutes.value = 0
    return
  }
  const headings = Array.from(root.querySelectorAll<HTMLElement>('h2, h3'))
  const items: { id: string; text: string; level: number }[] = []
  headings.forEach((h, i) => {
    // 生成稳定 id：slug-序号（不依赖原 DOM 是否有 id）
    const id = `heading-${i + 1}`
    h.id = id
    items.push({ id, text: h.textContent?.trim() || `#${i + 1}`, level: Number(h.tagName[1]) })
  })
  tocItems.value = items

  // 阅读时长：正文纯文本去标签后按字数估算
  const text = root.textContent || ''
  const zhChars = (text.match(/[\u4e00-\u9fa5]/g) || []).length
  const enWords = (text.match(/[a-zA-Z0-9]+/g) || []).length
  readMinutes.value = Math.max(1, Math.ceil(zhChars / 400 + enWords / 200))
}

/** 滚动到指定标题（smooth），并同步 URL hash（不触发滚动事件回流） */
function scrollToHeading(id: string) {
  const el = document.getElementById(id)
  if (!el) return
  el.scrollIntoView({ behavior: 'smooth', block: 'start' })
  try {
    history.replaceState(null, '', `#${id}`)
  } catch {
    /* ignore */
  }
}

/** 滚动监听：高亮当前可见小节 */
function bindScrollSpy() {
  if (scrollListener) return
  scrollListener = () => {
    if (!tocItems.value.length) return
    const offset = 90
    let current = ''
    for (const item of tocItems.value) {
      const el = document.getElementById(item.id)
      if (el && el.getBoundingClientRect().top <= offset) current = item.id
    }
    if (!current && tocItems.value.length) current = tocItems.value[0].id
    activeTocId.value = current
  }
  window.addEventListener('scroll', scrollListener, { passive: true })
  scrollListener()
}

function switchLocale(lang: 'zh-CN' | 'en-US') {
  locale.value = lang
  try {
    localStorage.setItem(LANG_STORAGE_KEY, lang)
  } catch {
    /* localStorage 不可用时仅本次生效 */
  }
}

function formatDate(iso: string) {
  if (!iso) return ''
  const d = new Date(iso)
  if (Number.isNaN(d.getTime())) return iso
  const pad = (n: number) => String(n).padStart(2, '0')
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}`
}

async function loadPost(slug: string) {
  loading.value = true
  try {
    const [detail, postTags, page] = await Promise.all([
      getPostBySlug(slug),
      getPostTags(slug),
      getPosts({ page: 1, size: 50 }).catch(() => null),
    ])
    post.value = detail
    tags.value = postTags
    // SEO：独立 title + description + og（基于文章标题/摘要）
    setPageMeta({
      title: detail.title,
      description: excerptToDescription(detail.excerpt, `阅读「${detail.title}」`),
      url: typeof window !== 'undefined' ? window.location.href : undefined,
      type: 'article',
    })
    // 上一篇/下一篇：基于同列表顺序（新→旧，id 相邻）
    if (page?.records?.length) {
      const idx = page.records.findIndex((p) => p.slug === slug)
      if (idx > 0) prevPost.value = page.records[idx - 1]
      else prevPost.value = null
      if (idx >= 0 && idx < page.records.length - 1) nextPost.value = page.records[idx + 1]
      else nextPost.value = null
    }
  } catch {
    post.value = null
    tags.value = []
    prevPost.value = null
    nextPost.value = null
    tocItems.value = []
  } finally {
    loading.value = false
    // loading 置 false 后 v-else 分支才渲染 → 必须等下一帧再构建 TOC
    await nextTick()
    buildToc()
    bindScrollSpy()
    if (contentRef.value) highlightAllCodeBlocks(contentRef.value)
  }
}

watch(
  () => route.params.slug,
  (slug) => {
    if (slug && typeof slug === 'string') loadPost(slug)
  },
)

onMounted(() => {
  const slug = route.params.slug as string
  if (slug) loadPost(slug)
})

onBeforeUnmount(() => {
  if (scrollListener) {
    window.removeEventListener('scroll', scrollListener)
    scrollListener = null
  }
})
</script>

<style scoped lang="scss">
@use '@/assets/styles/_blackgold.scss' as *;

.post-blackgold {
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
  }

  &__back {
    font-size: 13px;
    color: $text-mid;
    text-decoration: none;
    font-family: $font-mono;
    letter-spacing: 1px;
    transition: color 0.2s;

    &:hover {
      color: $gold-300;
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
}

.bg-main {
  position: relative;
  z-index: 1;
  max-width: 1120px;
  margin: 0 auto;
  padding: 96px 20px 60px;
}

/* 文章 + 侧边目录双栏布局 */
.post-layout {
  display: flex;
  gap: 28px;
  align-items: flex-start;
}

.post-detail {
  flex: 1;
  min-width: 0;
  max-width: 820px;
}

/* ---- TOC 目录 ---- */
.post-toc {
  position: sticky;
  top: 84px;
  flex-shrink: 0;
  width: 200px;
  max-height: calc(100vh - 110px);
  overflow: hidden;
  border: 1px solid $border-gold-soft;
  border-radius: $radius-md;
  background: $bg-panel;
  transition: background 0.25s ease, border-color 0.25s ease;

  &__toggle {
    display: flex;
    align-items: center;
    justify-content: space-between;
    width: 100%;
    padding: 10px 14px;
    background: none;
    border: none;
    cursor: pointer;
    font-family: $font-mono;
    font-size: 12px;
    letter-spacing: 1px;
    color: $gold-400;
    border-bottom: 1px solid $border-gold-soft;
    transition: color 0.2s;

    &:hover {
      color: $gold-300;
    }
  }

  &__arrow {
    font-size: 14px;
    color: $gold-600;
  }

  &__body {
    padding: 8px 6px;
    overflow-y: auto;
    max-height: calc(100vh - 170px);
    display: flex;
    flex-direction: column;
    gap: 2px;
  }

  &__link {
    display: block;
    padding: 5px 8px;
    border-radius: 4px;
    font-size: 12px;
    line-height: 1.5;
    color: $text-mid;
    text-decoration: none;
    border-left: 2px solid transparent;
    transition: color 0.15s, background 0.15s, border-color 0.15s;

    &:hover {
      color: $gold-300;
      background: rgba(227, 184, 76, 0.08);
    }

    &.is-active {
      color: $gold-300;
      border-left-color: $gold-500;
      background: rgba(227, 184, 76, 0.1);
    }

    &--l3 {
      padding-left: 18px;
      font-size: 11px;
      color: $text-low;
    }
  }

  &__empty {
    padding: 12px;
    text-align: center;
    font-family: $font-mono;
    font-size: 12px;
    color: $text-low;
  }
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

.post-state {
  padding: 120px 0;
  text-align: center;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 16px;

  &__text {
    font-family: $font-mono;
    font-size: 14px;
    color: $text-low;
    letter-spacing: 1px;
  }

  &__back {
    font-family: $font-mono;
    font-size: 13px;
    color: $gold-400;
    text-decoration: none;

    &:hover {
      color: $gold-300;
    }
  }
}

.post-detail {
  animation: postFadeIn 0.4s ease;
}

@keyframes postFadeIn {
  from {
    opacity: 0;
    transform: translateY(8px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.post-header {
  background: $bg-panel;
  border: 1px solid $border-gold-soft;
  border-left: 3px solid $gold-500;
  border-radius: $radius-bg;
  padding: 28px 32px;
  margin-bottom: 24px;
}

.post-meta {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 13px;
  color: $text-low;
  margin-bottom: 14px;

  &__cat {
    background: rgba(227, 184, 76, 0.12);
    border: 1px solid $border-gold-soft;
    border-radius: 4px;
    padding: 2px 10px;
    font-size: 12px;
    color: $gold-300;
    user-select: none;
  }

  &__date {
    font-family: $font-mono;
    font-size: 12px;
  }

  &__dot {
    color: $gold-600;
  }

  &__views {
    font-family: $font-mono;
    font-size: 12px;
  }
}

.post-title {
  font-size: 32px;
  font-weight: 500;
  line-height: 1.3;
  margin: 0 0 10px;
  font-family: $font-serif;
  color: $text-hi;
}

.post-author {
  font-size: 13px;
  color: $text-mid;
  margin: 0;
  font-family: $font-mono;
}

.post-cover {
  border-radius: $radius-bg;
  overflow: hidden;
  margin-bottom: 24px;
  border: 1px solid $border-gold-soft;

  img {
    display: block;
    width: 100%;
  }
}

.post-content {
  background: $bg-panel;
  border: 1px solid $border-gold-soft;
  border-radius: $radius-bg;
  padding: 32px;
  font-size: 16px;
  line-height: 1.85;
  color: $text-mid;

  :deep(h2) {
    font-size: 24px;
    margin: 32px 0 16px;
    font-weight: 500;
    color: $text-hi;
    font-family: $font-serif;
    padding-left: 12px;
    border-left: 3px solid $gold-500;
  }

  :deep(h3) {
    font-size: 20px;
    margin: 24px 0 12px;
    font-weight: 500;
    color: $text-hi;
    font-family: $font-serif;
  }

  :deep(p) {
    margin-bottom: 16px;
  }

  :deep(a) {
    color: $gold-300;
    text-decoration: underline;
    text-underline-offset: 3px;

    &:hover {
      color: $gold-400;
    }
  }

  :deep(ul),
  :deep(ol) {
    margin: 0 0 16px;
    padding-left: 24px;
  }

  :deep(li) {
    margin-bottom: 6px;
  }

  :deep(code) {
    background: $bg-deep;
    border: 1px solid $border-gold-soft;
    padding: 2px 6px;
    border-radius: 4px;
    font-family: $font-mono;
    font-size: 14px;
    color: $gold-300;
  }

  :deep(pre) {
    background: $bg-deep;
    border: 1px solid $border-gold-soft;
    color: $text-hi;
    padding: 20px;
    border-radius: $radius-md;
    overflow-x: auto;
    margin: 16px 0;

    code {
      background: none;
      border: none;
      padding: 0;
      color: $text-hi;
    }
  }

  :deep(blockquote) {
    border-left: 3px solid $gold-500;
    padding: 12px 20px;
    margin: 16px 0;
    background: rgba(227, 184, 76, 0.06);
    border-radius: 0 $radius-md $radius-md 0;
    color: $text-mid;
  }

  :deep(img) {
    border-radius: $radius-md;
    margin: 16px 0;
    max-width: 100%;
    border: 1px solid $border-gold-soft;
  }

  :deep(table) {
    width: 100%;
    border-collapse: collapse;
    margin: 16px 0;

    th,
    td {
      border: 1px solid $border-gold-soft;
      padding: 8px 12px;
      font-size: 14px;
    }

    th {
      background: $bg-deep;
      color: $text-hi;
    }
  }

  :deep(hr) {
    border: none;
    border-top: 1px solid $border-gold-soft;
    margin: 24px 0;
  }
}

.post-tags {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 8px;
  margin-top: 24px;
  background: $bg-panel;
  border: 1px solid $border-gold-soft;
  border-radius: $radius-bg;
  padding: 16px 20px;

  &__label {
    font-size: 13px;
    color: $text-low;
    font-family: $font-mono;
    margin-right: 4px;
  }

  &__item {
    font-size: 12px;
    color: $gold-300;
    border: 1px solid $border-gold-soft;
    border-radius: 9999px;
    padding: 3px 12px;
    user-select: none;
    cursor: default;
  }
}

.post-pager {
  display: flex;
  gap: 12px;
  margin-top: 24px;

  &__item {
    flex: 1;
    display: flex;
    flex-direction: column;
    gap: 4px;
    background: $bg-panel;
    border: 1px solid $border-gold-soft;
    border-radius: $radius-md;
    padding: 14px 16px;
    text-decoration: none;
    transition: border-color 0.25s ease, transform 0.25s ease;

    &:hover:not(&--empty) {
      border-color: $border-gold;
      transform: translateY(-2px);
    }

    &--right {
      align-items: flex-end;
    }

    &--empty {
      opacity: 0.45;
      cursor: default;
    }
  }

  &__dir {
    font-family: $font-mono;
    font-size: 11px;
    color: $gold-500;
    letter-spacing: 1px;
  }

  &__title {
    font-size: 13px;
    color: $text-mid;
    line-height: 1.4;
  }
}

.post-back {
  margin-top: 24px;
  text-align: center;

  &__link {
    font-family: $font-mono;
    font-size: 13px;
    color: $gold-400;
    text-decoration: none;
    letter-spacing: 1px;

    &:hover {
      color: $gold-300;
    }
  }
}

@media (max-width: 768px) {
  .bg-nav {
    padding: 0 16px;
  }

  .post-title {
    font-size: 24px;
  }

  .post-header,
  .post-content {
    padding: 20px;
  }

  .post-pager {
    flex-direction: column;
  }

  /* 窄屏：TOC 改为非 sticky 的折叠卡片，放在文章顶部 */
  .post-layout {
    flex-direction: column;
  }

  .post-detail {
    max-width: 100%;
  }

  .post-toc {
    position: static;
    width: 100%;
    max-height: none;
    order: -1;
    margin-bottom: 16px;

    &__body {
      max-height: 220px;
    }
  }
}
</style>
