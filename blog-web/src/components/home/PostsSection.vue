<template>
  <section class="home-section">
    <SectionHeader no="[01] // BLOG" title-key="posts" en="Latest Posts" />

    <!-- 标签筛选行（仅显示有文章的标签） -->
    <div v-if="tags.length" class="posts__tags">
      <button
        type="button"
        class="posts__tag"
        :class="{ 'is-active': activeTag === '' }"
        @click="selectTag('')"
      >{{ t('posts.all') }}</button>
      <button
        v-for="tag in tags"
        :key="tag.id"
        type="button"
        class="posts__tag"
        :class="{ 'is-active': activeTag === tag.slug }"
        @click="selectTag(tag.slug)"
      ># {{ tag.name }}</button>
    </div>

    <div class="posts">
      <!-- 加载态 -->
      <div v-if="loading && !items.length" class="posts__empty">{{ t('posts.loading') }}</div>

      <!-- 空态（区分「无文章」与「筛选无结果」） -->
      <div v-else-if="!items.length" class="posts__empty">
        <template v-if="activeTag">{{ t('posts.empty') }} · #{{ activeTag }}</template>
        <template v-else>{{ t('posts.empty') }}</template>
      </div>

      <!-- 文章 Bento Grid（大卡 2x2 + 中卡 2x1 + 小卡 1x1 错落） -->
      <div v-else class="posts__grid">
        <router-link
          v-for="(post, idx) in items"
          :key="post.id"
          :to="`/posts/${post.slug}`"
          class="bento"
          :class="`bento--${bentoType(idx)}`"
        >
          <span class="bento__idx">{{ String(idx + 1).padStart(2, '0') }}</span>
          <div class="bento__body">
            <div class="bento__meta">
              <span v-if="post.category_name" class="bento__cat">{{ post.category_name }}</span>
              <span class="bento__date">{{ formatDate(post.published_at) }}</span>
            </div>
            <h3 class="bento__title">{{ post.title }}</h3>
            <p v-if="post.excerpt" class="bento__excerpt">{{ post.excerpt }}</p>
            <div class="bento__foot">
              <span>{{ t('posts.views', { count: post.views }) }}</span>
              <span v-if="post.author_name">· {{ post.author_name }}</span>
              <span class="bento__arrow">→</span>
            </div>
          </div>
        </router-link>
      </div>

      <!-- 浏览全部入口（金色描边，指向 /posts 时间线归档页） -->
      <div class="posts__more">
        <router-link to="/posts" class="posts__more-link">
          <span>{{ t('posts.browseAll', { count: total }) }}</span>
          <span class="posts__more-arrow">→</span>
        </router-link>
      </div>
    </div>
  </section>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useI18n } from 'vue-i18n'
import SectionHeader from '@/components/common/SectionHeader.vue'
import { getPosts, getTags } from '@/api/blog'
import type { PostListItem, TagItem } from '@/api/blog'

const { t } = useI18n()

const items = ref<PostListItem[]>([])
const loading = ref(false)
const tags = ref<TagItem[]>([])
const activeTag = ref('')
const total = ref(0)

async function loadPosts(tagSlug = '') {
  loading.value = true
  try {
    const params: { page: number; size: number; tagSlug?: string } = { page: 1, size: 6 }
    if (tagSlug) params.tagSlug = tagSlug
    const page = await getPosts(params)
    items.value = page.records
    total.value = page.total
  } catch {
    items.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

async function loadTags() {
  try {
    const all = await getTags()
    // 只显示有文章的标签（post_count > 0）
    tags.value = all.filter((tag) => tag.post_count > 0)
  } catch {
    tags.value = []
  }
}

function selectTag(slug: string) {
  if (activeTag.value === slug) return
  activeTag.value = slug
  loadPosts(slug)
}

function formatDate(iso: string) {
  if (!iso) return ''
  const d = new Date(iso)
  if (Number.isNaN(d.getTime())) return iso
  const pad = (n: number) => String(n).padStart(2, '0')
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}`
}

/**
 * Bento 网格卡片类型（每 4 张一轮，形成错落感）：
 * - 0: large   2x2 大卡（第一篇，视觉焦点）
 * - 1: wide    2x1 横卡
 * - 2: small   1x1 小卡
 * - 3: small   1x1 小卡
 * 第二行与第一行形成上下对称的 4 格补齐
 */
function bentoType(idx: number): string {
  const m = idx % 4
  if (m === 0) return 'large'
  if (m === 1) return 'wide'
  return 'small'
}

onMounted(() => {
  loadPosts()
  loadTags()
})
</script>

<style scoped lang="scss">
@use '@/assets/styles/_blackgold.scss' as *;

.home-section {
  background: $bg-panel;
  border: 1px solid $border-gold-soft;
  border-radius: $radius-bg;
  padding: 24px;
}

.posts__tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-bottom: 16px;
}

.posts__tag {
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

.posts__empty {
  padding: 24px 0;
  text-align: center;
  font-size: 13px;
  color: $text-low;
  font-family: $font-mono;
}

/* 浏览全部入口：金色描边胶囊按钮，悬停辉光 */
.posts__more {
  margin-top: 20px;
  text-align: center;

  &-link {
    display: inline-flex;
    align-items: center;
    gap: 10px;
    padding: 10px 28px;
    border: 1px solid $border-gold;
    border-radius: 9999px;
    font-family: $font-mono;
    font-size: 13px;
    letter-spacing: 1px;
    color: $gold-300;
    text-decoration: none;
    transition: color 0.25s ease, background 0.25s ease, box-shadow 0.25s ease, transform 0.25s ease;

    &:hover {
      background: rgba(227, 184, 76, 0.12);
      box-shadow: 0 0 20px rgba(227, 184, 76, 0.15);
      transform: translateY(-1px);
    }
  }

  &-arrow {
    font-size: 14px;
    transition: transform 0.25s ease;
  }

  &-link:hover &-arrow {
    transform: translateX(4px);
  }
}

.posts__grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  grid-auto-rows: 132px;
  gap: 12px;
}

/* Bento 卡片：默认小卡 1x1 */
.bento {
  position: relative;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  gap: 10px;
  background: $bg-deep;
  border: 1px solid $border-gold-soft;
  border-radius: $radius-md;
  padding: 14px 16px;
  text-decoration: none;
  overflow: hidden;
  transition: border-color 0.25s ease, transform 0.25s ease, background 0.25s ease, box-shadow 0.25s ease;

  &::before {
    content: '';
    position: absolute;
    top: 0;
    left: 0;
    right: 0;
    height: 2px;
    background: $gold-gradient;
    opacity: 0.35;
    transition: opacity 0.25s ease;
  }

  &:hover {
    border-color: $border-gold;
    background: rgba(20, 20, 28, 0.85);
    transform: translateY(-3px);
    box-shadow: 0 8px 28px rgba(0, 0, 0, 0.35);

    &::before {
      opacity: 1;
    }

    .bento__arrow {
      transform: translateX(4px);
      color: $gold-300;
    }
  }

  /* 大卡 2x2（第一篇，视觉焦点） */
  &--large {
    grid-column: span 2;
    grid-row: span 2;
    background:
      radial-gradient(280px 160px at 85% 0%, rgba(227, 184, 76, 0.1), transparent 70%),
      $bg-deep;

    .bento__title {
      font-size: 22px;
      line-height: 1.4;
    }
  }

  /* 横卡 2x1 */
  &--wide {
    grid-column: span 2;
  }

  &__idx {
    font-family: $font-mono;
    font-size: 11px;
    color: $gold-600;
    letter-spacing: 1px;
  }

  &__body {
    display: flex;
    flex-direction: column;
    gap: 6px;
    min-width: 0;
  }

  &__meta {
    display: flex;
    align-items: center;
    gap: 10px;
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

  &__date {
    font-family: $font-mono;
    font-size: 11px;
    color: $text-low;
  }

  &__title {
    font-size: 14px;
    font-weight: 500;
    color: $text-hi;
    margin: 0;
    line-height: 1.5;
  }

  &__excerpt {
    font-size: 12px;
    color: $text-mid;
    line-height: 1.6;
    margin: 0;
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

@media (max-width: 768px) {
  .posts__grid {
    grid-template-columns: repeat(2, 1fr);
    grid-auto-rows: 120px;
  }

  .bento--large {
    grid-column: span 2;
  }

  .bento--wide {
    grid-column: span 2;
  }
}
</style>
