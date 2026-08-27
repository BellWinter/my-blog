<template>
  <section class="home-section">
    <SectionHeader no="[06] // CONNECT" title-key="connect" en="Channels" />

    <div class="connect-grid">
      <div
        v-for="item in items"
        :key="item.id"
        class="connect-card"
        :class="{ 'is-active': activeId === item.id }"
        @click="togglePop(item.id)"
      >
        <span class="connect-card__icon">
          <span v-html="svgIcon(item.icon)" class="connect-card__svg-wrap"></span>
        </span>
        <span class="connect-card__name">{{ pick(item.nameZh, item.nameEn) }}</span>

        <!-- 联系方式弹窗 -->
        <div v-if="activeId === item.id" class="connect-pop" @click.stop>
          <div class="connect-pop__head">
            <span class="connect-pop__title">{{ pick(item.popTitleZh, item.popTitleEn) }}</span>
            <button class="connect-pop__close" type="button" aria-label="close" @click.stop="closePop">
              <svg viewBox="0 0 12 12" width="10" height="10" fill="none" stroke="currentColor" stroke-width="1.5">
                <path d="M1 1l10 10M11 1L1 11" />
              </svg>
            </button>
          </div>
          <div class="connect-pop__body">
            <a
              v-for="(row, i) in item.rows"
              :key="i"
              class="connect-pop__row"
              :class="{ 'is-link': !!row.href }"
              :href="row.href"
              :target="row.href?.startsWith('http') ? '_blank' : undefined"
              :rel="row.href?.startsWith('http') ? 'noopener noreferrer' : undefined"
            >
              <span class="k">{{ pick(row.keyZh, row.keyEn) }}</span>
              <span class="v">{{ row.value }}</span>
            </a>
          </div>
        </div>
      </div>
    </div>
  </section>
</template>

<script setup lang="ts">
import { computed, ref } from 'vue'
import { useI18n } from 'vue-i18n'
import SectionHeader from '@/components/common/SectionHeader.vue'
import { homeConnects } from '@/data/home'
import { useSettingsStore } from '@/stores/settings'
import wechatIcon from '@/assets/icons/wechat.svg?raw'
import emailIcon from '@/assets/icons/email.svg?raw'
import githubIcon from '@/assets/icons/github.svg?raw'
import qqIcon from '@/assets/icons/qq.svg?raw'

const iconRaw: Record<string, string> = {
  wechat: wechatIcon,
  email: emailIcon,
  github: githubIcon,
  qq: qqIcon,
}

function svgIcon(key: string): string {
  const raw = iconRaw[key] || ''
  // 给 SVG 注入金色 class + fill="currentColor"（Simple Icons 的 path 无 fill，
  // 默认黑色；fill=currentColor 让填充跟随 CSS color → 金色）
  return raw
    .replace('<svg ', '<svg class="connect-card__svg" fill="currentColor" ')
    .replace(/<title>.*?<\/title>/, '')
}

const { locale } = useI18n()
const settingsStore = useSettingsStore()

function pick<T>(zh: T, en: T): T {
  return locale.value === 'en-US' ? en : zh
}

// 社交链接动态化：GitHub 链接来自 settings（数据库可维护），
// 其余（微信/QQ/邮箱）维持 home.ts 静态数据兜底
const items = computed(() =>
  homeConnects.map((item) => {
    if (item.icon !== 'github') return item

    const githubUrl = settingsStore.socialGithub
    // settings 为空时回退 home.ts 原值（不覆盖用户手写的静态配置）
    if (!githubUrl) return item

    return {
      ...item,
      rows: item.rows.map((row) => {
        if (row.keyZh === '账号' || row.keyEn === 'Account') {
          return { ...row, value: githubUrl.replace(/^https?:\/\/(www\.)?github\.com\//, '').replace(/\/$/, '') || row.value, href: githubUrl }
        }
        if (row.keyZh === '主页' || row.keyEn === 'Profile') {
          return { ...row, value: githubUrl.replace(/^https?:\/\//, ''), href: githubUrl }
        }
        return row
      }),
    }
  }),
)

const activeId = ref<number | null>(null)

function togglePop(id: number) {
  activeId.value = activeId.value === id ? null : id
}
function closePop() {
  activeId.value = null
}
</script>

<style scoped lang="scss">
@use '@/assets/styles/_blackgold.scss' as *;

.home-section {
  background: $bg-panel;
  border: 1px solid $border-gold-soft;
  border-radius: $radius-bg;
  padding: 24px;
}

.connect-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 14px;
}

.connect-card {
  position: relative;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 10px;
  background: $bg-deep;
  border: 1px solid $border-gold-soft;
  border-radius: $radius-md;
  padding: 22px 12px 18px;
  transition: all 0.3s ease;
  cursor: pointer;
  user-select: none;

  &:hover {
    transform: translateY(-3px);
    border-color: $border-gold;
    box-shadow: 0 10px 30px $glow;
  }

  &.is-active {
    border-color: $gold-400;
    box-shadow: 0 0 0 1px $gold-400, 0 10px 30px $glow;
  }

  &__icon {
    display: flex;
    align-items: center;
    justify-content: center;
    height: 30px;
  }

  &__svg-wrap {
    display: flex;
    line-height: 0;
  }

  // v-html 注入的 SVG 不带 scoped 属性，必须用 :deep() 才能命中
  :deep(.connect-card__svg) {
    width: 26px;
    height: 26px;
    color: $gold-400;
    transition: color 0.3s ease;
  }

  &:hover :deep(.connect-card__svg) {
    color: $gold-300;
  }

  &__name {
    font-size: 13px;
    color: $text-mid;
    letter-spacing: 1px;
    transition: color 0.3s ease;
  }
}

/* ===== 弹窗：从下往上出现，定位在各自卡片下方 ===== */
.connect-pop {
  position: absolute;
  top: calc(100% + 10px);
  left: 50%;
  transform: translateX(-50%);
  width: 220px;
  background: $bg-panel;
  border: 1px solid $border-gold;
  border-radius: 12px;
  padding: 16px 16px 14px;
  z-index: 50;
  box-shadow: 0 24px 60px rgba(0, 0, 0, 0.6);
  animation: pop-in 0.28s cubic-bezier(0.16, 1, 0.3, 1);

  &::before {
    content: '';
    position: absolute;
    top: -6px;
    left: 50%;
    transform: translateX(-50%) rotate(45deg);
    width: 12px;
    height: 12px;
    background: $bg-panel;
    border-left: 1px solid $border-gold;
    border-top: 1px solid $border-gold;
  }

  &__head {
    display: flex;
    align-items: center;
    justify-content: space-between;
    margin-bottom: 12px;
  }

  &__title {
    font-size: 13px;
    color: $gold-300;
    font-family: $font-mono;
    letter-spacing: 1px;
  }

  &__close {
    width: 22px;
    height: 22px;
    display: flex;
    align-items: center;
    justify-content: center;
    background: rgba(201, 162, 39, 0.12);
    border: 1px solid $border-gold-soft;
    border-radius: 6px;
    color: $gold-400;
    cursor: pointer;
    transition: all 0.2s;

    &:hover {
      background: rgba(201, 162, 39, 0.25);
      color: $gold-300;
      border-color: $border-gold;
    }
  }

  &__body {
    display: flex;
    flex-direction: column;
    gap: 8px;
  }

  &__row {
    display: flex;
    align-items: center;
    gap: 8px;
    font-family: $font-mono;
    font-size: 12px;
    color: $text-mid;
    text-decoration: none;

    .k {
      color: $text-low;
      min-width: 34px;
    }

    .v {
      color: $gold-300;
      word-break: break-all;
    }

    &.is-link {
      cursor: pointer;
      transition: color 0.2s;

      &:hover .v {
        color: $gold-400;
        text-decoration: underline;
      }
    }
  }
}

@keyframes pop-in {
  from {
    opacity: 0;
    transform: translateX(-50%) translateY(10px);
  }
  to {
    opacity: 1;
    transform: translateX(-50%) translateY(0);
  }
}

@media (max-width: 768px) {
  .connect-grid {
    grid-template-columns: repeat(2, 1fr);
    gap: 10px;
  }

  .connect-pop {
    width: 200px;
    left: 50%;
  }
}
</style>
