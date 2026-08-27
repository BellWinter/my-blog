<template>
  <!-- 站点数据统计行（融入背景 · 无模块方框 · 从左到右） -->
  <section class="stats-bar" aria-label="site stats">
    <div class="stats-bar__items">
      <!-- 文章总量 -->
      <div class="stats-bar__item">
        <span class="stats-bar__num">{{ stats.postCount }}<sup>篇</sup></span>
        <span class="stats-bar__label">{{ t('stats.posts') }}</span>
        <span class="stats-bar__en">TOTAL POSTS</span>
      </div>
      <!-- 今日访客 -->
      <div class="stats-bar__item">
        <span class="stats-bar__num">{{ stats.todayVisitors }}<sup>人</sup></span>
        <span class="stats-bar__label">{{ t('stats.today') }}</span>
        <span class="stats-bar__en">VISITORS TODAY</span>
      </div>
      <!-- 总访客 -->
      <div class="stats-bar__item">
        <span class="stats-bar__num">{{ stats.totalVisitors }}<sup>人</sup></span>
        <span class="stats-bar__label">{{ t('stats.total') }}</span>
        <span class="stats-bar__en">TOTAL VISITORS</span>
      </div>
    </div>

    <div class="stats-bar__refresh" :class="{ 'is-loading': loading }">
      <span class="pulse" />
      <span>{{ t('stats.refresh') }}</span>
    </div>
  </section>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted } from 'vue'
import { useI18n } from 'vue-i18n'
import { getStats } from '@/api/blog'
import type { SiteStats } from '@/api/blog'

const { t } = useI18n()

/** 每 5 分钟刷新一次（与后端 Redis 缓存 5min 对齐） */
const REFRESH_MS = 5 * 60 * 1000

const stats = ref<SiteStats>({ postCount: 0, todayVisitors: 0, totalVisitors: 0 })
const loading = ref(false)
let timer: number | undefined

async function loadStats() {
  loading.value = true
  try {
    stats.value = await getStats()
  } catch {
    /* 保持上次数据，静默失败，下次轮询重试 */
  } finally {
    loading.value = false
  }
}

function onVisibility() {
  // 页面从后台切回时立即刷新（可选：超过 4 分钟再刷）
  if (document.visibilityState === 'visible') {
    loadStats()
  }
}

onMounted(() => {
  loadStats()
  timer = window.setInterval(loadStats, REFRESH_MS)
  document.addEventListener('visibilitychange', onVisibility)
})

onUnmounted(() => {
  if (timer) window.clearInterval(timer)
  document.removeEventListener('visibilitychange', onVisibility)
})
</script>

<style scoped lang="scss">
@use '@/assets/styles/_blackgold.scss' as *;

.stats-bar {
  display: flex;
  align-items: center;
  gap: 18px;
  /* 融入背景：无面板、无边框、无圆角、无阴影 */
  background: transparent;
  padding: 4px 8px;

  &__items {
    display: flex;
    align-items: center;
    flex: 1;
  }

  &__item {
    flex: 1;
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 2px;
    padding: 2px 12px;
    position: relative;

    & + &::before {
      content: '';
      position: absolute;
      left: 0;
      top: 18%;
      bottom: 18%;
      width: 1px;
      background: linear-gradient(180deg, transparent, $border-gold, transparent);
    }
  }

  &__num {
    font-family: $font-mono;
    font-size: 34px;
    font-weight: 500;
    line-height: 1.1;
    color: $gold-300;
    letter-spacing: 1px;

    sup {
      font-size: 12px;
      color: $gold-600;
      margin-left: 3px;
    }
  }

  &__label {
    font-family: $font-mono;
    font-size: 11px;
    color: $text-mid;
    letter-spacing: 2px;
  }

  &__en {
    font-family: $font-mono;
    font-size: 9px;
    color: $text-low;
    letter-spacing: 1.5px;
    text-transform: uppercase;
  }

  &__refresh {
    display: flex;
    align-items: center;
    gap: 7px;
    font-family: $font-mono;
    font-size: 10px;
    color: $text-low;
    letter-spacing: 1px;
    white-space: nowrap;
    transition: opacity 0.2s;

    &.is-loading {
      opacity: 0.55;
    }

    .pulse {
      width: 6px;
      height: 6px;
      border-radius: 50%;
      background: $gold-400;
      animation: pulse 2.2s ease-in-out infinite;
    }
  }
}

@keyframes pulse {
  0%,
  100% {
    opacity: 1;
    box-shadow: 0 0 0 0 rgba(227, 184, 76, 0.5);
  }
  50% {
    opacity: 0.45;
    box-shadow: 0 0 0 5px rgba(227, 184, 76, 0);
  }
}

@media (max-width: 720px) {
  .stats-bar {
    flex-direction: column;
    align-items: stretch;
    gap: 10px;
    padding: 6px 4px;
  }

  .stats-bar__refresh {
    display: none;
  }

  .stats-bar__item {
    padding: 4px 6px;
  }

  .stats-bar__num {
    font-size: 24px;
  }

  .stats-bar__label {
    font-size: 9px;
    letter-spacing: 1px;
  }

  .stats-bar__en {
    font-size: 8px;
  }
}
</style>
