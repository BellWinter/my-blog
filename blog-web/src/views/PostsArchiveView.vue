<template>
  <div class="archive-blackgold">
    <div class="bg-grid" />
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
      <!-- 页头 -->
      <header class="archive-head">
        <p class="archive-head__eyebrow">{{ t('archive.eyebrow') }}</p>
        <h1 class="archive-head__title">{{ t('archive.title') }}</h1>
        <p class="archive-head__count">{{ t('archive.count', { total }) }}</p>
      </header>

      <!-- 筛选区：搜索 + 分类 + 标签 -->
      <div class="archive-filter">
        <div class="archive-filter__row">
          <div class="archive-filter__search">
            <input
              v-model="keyword"
              type="text"
              :placeholder="t('archive.searchPlaceholder')"
              class="archive-filter__input"
              @keyup.enter="doSearch"
            />
            <button type="button" class="archive-filter__btn" @click="doSearch">{{ t('archive.searchBtn') }}</button>
          </div>

          <select v-model="activeCategory" class="archive-filter__select" @change="selectCategory">
            <option value="">{{ t('archive.allCats') }}</option>
            <option v-for="cat in categories" :key="cat.id" :value="cat.id">{{ cat.name }}</option>
          </select>
        </div>

        <div v-if="tags.length" class="archive-filter__tags">
          <button
            type="button"
            class="archive-filter__tag"
            :class="{ 'is-active': activeTag === '' }"
            @click="selectTag('')"
          >{{ t('posts.all') }}</button>
          <button
            v-for="tag in tags"
            :key="tag.id"
            type="button"
            class="archive-filter__tag"
            :class="{ 'is-active': activeTag === tag.slug }"
            @click="selectTag(tag.slug)"
          ># {{ tag.name }}</button>
        </div>
      </div>

      <!-- 加载态 / 空态 -->
      <div v-if="loading && !groups.length" class="archive-state">{{ t('posts.loading') }}</div>
      <div v-else-if="!groups.length" class="archive-state">{{ t('archive.empty') }}</div>

      <!-- 时间线（按年份分组） -->
      <div v-else class="archive-timeline">
        <section v-for="group in groups" :key="group.year" class="tl-group">
          <div class="tl-group__head">
            <span class="tl-group__year">{{ group.year }}</span>
            <span class="tl-group__line" />
            <span class="tl-group__count">{{ group.items.length }} {{ t('archive.posts') }}</span>
          </div>

          <div class="tl-group__items">
            <article v-for="post in group.items" :key="post.id" class="tl-item">
              <span class="tl-item__dot" />
              <router-link :to="`/posts/${post.slug}`" class="tl-item__card">
                <div class="tl-item__meta">
                  <span class="tl-item__date">{{ formatDate(post.published_at) }}</span>
                  <span v-if="post.category_name" class="tl-item__cat">{{ post.category_name }}</span>
                </div>
                <h3 class="tl-item__title">{{ post.title }}</h3>
                <p v-if="post.excerpt" class="tl-item__excerpt">{{ post.excerpt }}</p>
                <div class="tl-item__foot">
                  <span>{{ t('posts.views', { count: post.views }) }}</span>
                  <span v-if="post.author_name">· {{ post.author_name }}</span>
                  <span class="tl-item__arrow">→</span>
                </div>
              </router-link>
            </article>
          </div>
        </section>

        <!-- 加载更多 / 到底 -->
        <div v-if="hasMore" class="archive-more">
          <button
            type="button"
            class="archive-more__btn"
            :disabled="loadingMore"
            @click="loadMore"
          >{{ loadingMore ? t('posts.loading') : t('archive.loadMore') }}</button>
        </div>
        <p v-else class="archive-end">{{ t('archive.end') }}</p>
      </div>
    </main>

    <footer class="bg-footer">
      <span>{{ footerText }}</span>
    </footer>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useI18n } from 'vue-i18n'
import { getCategories, getPosts, getTags, searchPosts } from '@/api/blog'
import type { CategoryItem, PostListItem, TagItem } from '@/api/blog'
import { LANG_STORAGE_KEY } from '@/i18n'
import { useTheme } from '@/composables/useTheme'
import { useSettingsStore } from '@/stores/settings'
import { setPageMeta } from '@/utils/seo'
import ScrollProgress from '@/components/common/ScrollProgress.vue'
import BackTop from '@/components/common/BackTop.vue'

const { t, locale } = useI18n()
const { theme, toggleTheme } = useTheme()
const settingsStore = useSettingsStore()
const footerText = computed(() => settingsStore.footerText)

const PAGE_SIZE = 10

const items = ref<PostListItem[]>([])
const categories = ref<CategoryItem[]>([])
const tags = ref<TagItem[]>([])
const keyword = ref('')
const activeCategory = ref<number | ''>('')
const activeTag = ref('')
const pageNum = ref(1)
const total = ref(0)
const hasMore = ref(false)
const loading = ref(false)
const loadingMore = ref(false)

/** 按年份分组（published_at 前 4 位），组内保持后端顺序（新→旧） */
const groups = computed(() => {
  const map = new Map<string, PostListItem[]>()
  for (const p of items.value) {
    const year = (p.published_at || '').slice(0, 4) || '—'
    if (!map.has(year)) map.set(year, [])
    map.get(year)!.push(p)
  }
  return Array.from(map.entries()).map(([year, list]) => ({ year, items: list }))
})

async function load(reset = false) {
  const page = reset ? 1 : pageNum.value
  loading.value = reset
  loadingMore.value = !reset
  try {
    let pageData
    if (keyword.value.trim()) {
      // 关键词搜索优先（后端搜索接口不支持分类/标签组合）
      pageData = await searchPosts(keyword.value.trim(), page)
    } else {
      const params: { page: number; size: number; categoryId?: number; tagSlug?: string } = { page, size: PAGE_SIZE }
      if (activeCategory.value) params.categoryId = activeCategory.value
      if (activeTag.value) params.tagSlug = activeTag.value
      pageData = await getPosts(params)
    }
    items.value = reset ? pageData.records : [...items.value, ...pageData.records]
    total.value = pageData.total
    pageNum.value = pageData.page
    hasMore.value = pageData.pages > pageData.page
  } catch {
    if (reset) items.value = []
    hasMore.value = false
  } finally {
    loading.value = false
    loadingMore.value = false
  }
}

function doSearch() {
  // 搜索优先：搜索时清空分类/标签筛选
  activeCategory.value = ''
  activeTag.value = ''
  load(true)
}

function selectCategory() {
  // 选分类时清空搜索词与标签，避免条件互相叠加
  keyword.value = ''
  activeTag.value = ''
  load(true)
}

function selectTag(slug: string) {
  activeTag.value = slug
  // 点标签（含「全部」）即清空搜索词与分类，一键复位
  keyword.value = ''
  activeCategory.value = ''
  load(true)
}

function loadMore() {
  pageNum.value += 1
  load()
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

onMounted(() => {
  setPageMeta({
    title: '全部文章 · Winter',
    description: 'Winter 的博客文章归档 · 技术随笔 · 按时间回溯',
  })
  load(true)
  Promise.all([getCategories(), getTags()])
    .then(([cats, allTags]) => {
      categories.value = cats
      // 只显示有文章的标签（post_count > 0）
      tags.value = allTags.filter((tag) => tag.post_count > 0)
    })
    .catch(() => {
      categories.value = []
      tags.value = []
    })
})
</script>

<style scoped lang="scss">
@use '@/assets/styles/_blackgold.scss' as *;

.archive-blackgold {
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
  max-width: 860px;
  margin: 0 auto;
  padding: 110px 20px 60px;
}

/* ---- 页头 ---- */
.archive-head {
  margin-bottom: 28px;

  &__eyebrow {
    font-family: $font-mono;
    font-size: 12px;
    letter-spacing: 2px;
    color: $gold-600;
    margin: 0 0 10px;
  }

  &__title {
    font-family: $font-serif;
    font-size: 36px;
    font-weight: 500;
    margin: 0 0 10px;
    background: $gold-gradient-text;
    -webkit-background-clip: text;
    background-clip: text;
    -webkit-text-fill-color: transparent;
  }

  &__count {
    font-family: $font-mono;
    font-size: 13px;
    color: $text-low;
    margin: 0;
    letter-spacing: 1px;
  }
}

/* ---- 筛选区 ---- */
.archive-filter {
  background: $bg-panel;
  border: 1px solid $border-gold-soft;
  border-radius: $radius-bg;
  padding: 16px;
  margin-bottom: 28px;

  &__row {
    display: flex;
    gap: 12px;
  }

  &__search {
    flex: 1;
    display: flex;
    gap: 8px;
  }

  &__input {
    flex: 1;
    min-width: 0;
    background: $bg-deep;
    border: 1px solid $border-gold-soft;
    border-radius: 8px;
    padding: 8px 12px;
    font-size: 13px;
    color: $text-hi;
    font-family: $font-mono;
    outline: none;
    transition: border-color 0.2s, box-shadow 0.2s;

    &::placeholder {
      color: $text-low;
    }

    &:focus {
      border-color: $border-gold;
      box-shadow: 0 0 0 3px rgba(227, 184, 76, 0.12);
    }
  }

  &__btn {
    background: rgba(227, 184, 76, 0.12);
    border: 1px solid $border-gold-soft;
    border-radius: 8px;
    padding: 8px 18px;
    font-family: $font-mono;
    font-size: 13px;
    letter-spacing: 1px;
    color: $gold-300;
    cursor: pointer;
    white-space: nowrap;
    transition: color 0.2s, border-color 0.2s, background 0.2s;

    &:hover {
      color: $gold-300;
      border-color: $border-gold;
      background: rgba(227, 184, 76, 0.2);
    }
  }

  &__select {
    background: $bg-deep;
    border: 1px solid $border-gold-soft;
    border-radius: 8px;
    padding: 8px 12px;
    font-size: 13px;
    color: $text-hi;
    font-family: $font-mono;
    outline: none;
    cursor: pointer;
    transition: border-color 0.2s;

    &:focus {
      border-color: $border-gold;
    }

    option {
      background: $bg-deep;
      color: $text-hi;
    }
  }

  &__tags {
    display: flex;
    flex-wrap: wrap;
    gap: 8px;
    margin-top: 12px;
    padding-top: 12px;
    border-top: 1px dashed $border-gold-soft;
  }

  &__tag {
    background: none;
    border: 1px solid $border-gold-soft;
    border-radius: 9999px;
    padding: 4px 14px;
    font-family: $font-mono;
    font-size: 12px;
    letter-spacing: 0.5px;
    color: $text-mid;
    cursor: pointer;
    transition: color 0.2s, border-color 0.2s, background 0.2s;

    &:hover {
      color: $gold-300;
      border-color: $border-gold;
      background: rgba(227, 184, 76, 0.08);
    }

    &.is-active {
      color: $gold-300;
      border-color: $gold-500;
      background: rgba(227, 184, 76, 0.12);
    }
  }
}

.archive-state {
  padding: 80px 0;
  text-align: center;
  font-family: $font-mono;
  font-size: 13px;
  letter-spacing: 1px;
  color: $text-low;
}

/* ---- 时间线 ---- */
.tl-group {
  margin-bottom: 36px;

  &__head {
    display: flex;
    align-items: baseline;
    gap: 16px;
    margin-bottom: 20px;
  }

  &__year {
    font-family: $font-serif;
    font-size: 34px;
    font-weight: 500;
    line-height: 1;
    background: $gold-gradient-text;
    -webkit-background-clip: text;
    background-clip: text;
    -webkit-text-fill-color: transparent;
  }

  &__line {
    flex: 1;
    height: 1px;
    background: linear-gradient(90deg, $border-gold, transparent);
    align-self: center;
  }

  &__count {
    font-family: $font-mono;
    font-size: 12px;
    color: $text-low;
    letter-spacing: 1px;
    white-space: nowrap;
  }

  &__items {
    position: relative;
    padding-left: 44px;

    /* 贯穿竖线 */
    &::before {
      content: '';
      position: absolute;
      left: 11px;
      top: 6px;
      bottom: 6px;
      width: 2px;
      border-radius: 2px;
      background: linear-gradient(180deg, $gold-500, rgba(227, 184, 76, 0.15));
    }
  }
}

.tl-item {
  position: relative;
  margin-bottom: 16px;

  /* 时间节点圆点（金圈 + 中空内芯） */
  &__dot {
    position: absolute;
    left: -37px;
    top: 20px;
    width: 12px;
    height: 12px;
    border-radius: 50%;
    background: $bg-void;
    border: 2px solid $gold-500;
    box-shadow: 0 0 0 4px rgba(227, 184, 76, 0.08);
    transition: box-shadow 0.25s ease, transform 0.25s ease;
  }

  &__card {
    display: block;
    background: $bg-panel;
    border: 1px solid $border-gold-soft;
    border-radius: $radius-md;
    padding: 16px 18px;
    text-decoration: none;
    overflow: hidden;
    position: relative;
    transition: border-color 0.25s ease, transform 0.25s ease, background 0.25s ease, box-shadow 0.25s ease;

    /* 顶部金色辉光细线 */
    &::before {
      content: '';
      position: absolute;
      top: 0;
      left: 0;
      right: 0;
      height: 2px;
      background: $gold-gradient;
      opacity: 0.3;
      transition: opacity 0.25s ease;
    }

    &:hover {
      border-color: $border-gold;
      background: rgba(20, 20, 28, 0.85);
      transform: translateY(-2px);
      box-shadow: 0 8px 24px rgba(0, 0, 0, 0.3);

      &::before {
        opacity: 1;
      }

      .tl-item__arrow {
        transform: translateX(4px);
        color: $gold-300;
      }
    }
  }

  &__meta {
    display: flex;
    align-items: center;
    gap: 10px;
    margin-bottom: 8px;
  }

  &__date {
    font-family: $font-mono;
    font-size: 11px;
    color: $text-low;
    letter-spacing: 1px;
  }

  &__cat {
    background: rgba(227, 184, 76, 0.12);
    border: 1px solid $border-gold-soft;
    border-radius: 4px;
    padding: 1px 8px;
    font-size: 11px;
    color: $gold-300;
    white-space: nowrap;
  }

  &__title {
    font-size: 16px;
    font-weight: 500;
    color: $text-hi;
    margin: 0 0 6px;
    line-height: 1.5;
  }

  &__excerpt {
    font-size: 12.5px;
    color: $text-mid;
    line-height: 1.6;
    margin: 0 0 10px;
    display: -webkit-box;
    -webkit-line-clamp: 2;
    -webkit-box-orient: vertical;
    overflow: hidden;
  }

  &__foot {
    display: flex;
    align-items: center;
    gap: 6px;
    font-size: 11px;
    color: $text-low;
  }

  &__arrow {
    font-size: 13px;
    color: $gold-500;
    margin-left: auto;
    transition: transform 0.25s ease, color 0.25s ease;
  }
}

/* ---- 加载更多 / 结尾 ---- */
.archive-more {
  text-align: center;
  padding: 8px 0 4px;

  &__btn {
    background: none;
    border: 1px solid $border-gold;
    border-radius: 9999px;
    padding: 10px 32px;
    font-family: $font-mono;
    font-size: 13px;
    letter-spacing: 1px;
    color: $gold-300;
    cursor: pointer;
    transition: color 0.25s ease, background 0.25s ease, box-shadow 0.25s ease, transform 0.25s ease;

    &:hover:not(:disabled) {
      background: rgba(227, 184, 76, 0.12);
      box-shadow: 0 0 20px rgba(227, 184, 76, 0.15);
      transform: translateY(-1px);
    }

    &:disabled {
      opacity: 0.5;
      cursor: default;
    }
  }
}

.archive-end {
  text-align: center;
  font-family: $font-mono;
  font-size: 12px;
  letter-spacing: 2px;
  color: $gold-600;
  margin: 12px 0 0;
}

/* ---- 页脚 ---- */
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
  .bg-nav {
    padding: 0 16px;
  }

  .archive-head__title {
    font-size: 28px;
  }

  .archive-filter__row {
    flex-direction: column;
  }

  .tl-group__year {
    font-size: 26px;
  }

  .tl-group__items {
    padding-left: 36px;
  }

  .tl-item__dot {
    left: -29px;
  }
}
</style>
