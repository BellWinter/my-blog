<template>
  <section class="hero">
    <HeroParticles />
    <div class="hero__content">
      <p class="hero__eyebrow">{{ t('hero.eyebrow') }}</p>
      <h1 class="hero__title"><span class="hero__title-gold">{{ t('hero.title') }}</span></h1>
      <!-- P2-3 打字机：逐字打出 + 光标闪烁，文案轮换 -->
      <p class="hero__desc" aria-live="polite">
        <span class="hero__type">{{ typedText }}</span><span class="hero__cursor" aria-hidden="true" />
      </p>
      <GoldButton class="hero__cta" @click="scrollToFirst">{{ t('hero.cta') }}</GoldButton>
    </div>
    <div class="hero__scroll">▼ {{ t('hero.scroll') }}</div>
  </section>
</template>

<script setup lang="ts">
import { computed, onBeforeUnmount, onMounted, ref, watch } from 'vue'
import { useI18n } from 'vue-i18n'
import HeroParticles from './HeroParticles.vue'
import GoldButton from '@/components/common/GoldButton.vue'

const { t, tm, locale } = useI18n()

const emit = defineEmits<{
  (e: 'enter'): void
}>()

function scrollToFirst() {
  emit('enter')
}

// ---- P2-3 打字机 ----
const TYPING_MS = 55 // 每个字符间隔
const HOLD_MS = 1800 // 打完整句停留
const DELETE_MS = 28 // 删除间隔（更快）

/** 轮换文案（跟随当前语言）
 * 注意：数组消息必须用 tm() 读取 —— vue-i18n 9.x 的 t() 只接受
 * string/AST/function 格式，对数组消息会返回 key 本身（如 "hero.descs"），
 * 导致打字机逐字符打出 key 名（如 "h"）。tm() 返回原始消息对象（数组）。
 */
const phrases = computed<string[]>(() => {
  const list = tm('hero.descs') as unknown
  if (Array.isArray(list)) return list.filter((p): p is string => typeof p === 'string')
  return [t('hero.desc')]
})

const typedText = ref('')
let phraseIdx = 0
/** 打字机阶段：typing 打字中 → holding 完整句停留 → deleting 删除中 */
let phase: 'typing' | 'holding' | 'deleting' = 'typing'
let timer: ReturnType<typeof setTimeout> | null = null

function clearTimer() {
  if (timer) {
    clearTimeout(timer)
    timer = null
  }
}

/**
 * 打字机状态机（v2 修复）：
 * - 原实现用 current.length < target.length 同时区分"打字"和"删除"，导致
 *   删除 1 字符后立刻回到打字分支 → 在"完整句 ↔ 少一字符"间振荡、永不轮换。
 * - 改为显式 phase 状态：typing 打完 → holding 停留 → deleting 删空 → 下一条。
 */
function tick() {
  const list = phrases.value
  if (!list.length) return
  const target = list[phraseIdx % list.length]
  const cur = typedText.value

  if (phase === 'typing') {
    typedText.value = target.slice(0, cur.length + 1)
    if (typedText.value === target) {
      phase = 'holding'
      timer = setTimeout(tick, HOLD_MS)
    } else {
      timer = setTimeout(tick, TYPING_MS)
    }
  } else if (phase === 'holding') {
    phase = 'deleting'
    typedText.value = target.slice(0, target.length - 1)
    timer = setTimeout(tick, DELETE_MS)
  } else if (cur.length > 0) {
    // deleting：持续删到空
    typedText.value = target.slice(0, cur.length - 1)
    timer = setTimeout(tick, DELETE_MS)
  } else {
    // 已删空 → 换下一条
    phase = 'typing'
    phraseIdx = (phraseIdx + 1) % list.length
    timer = setTimeout(tick, TYPING_MS)
  }
}

// 语言切换时重置到第一条
watch(locale, () => {
  clearTimer()
  typedText.value = ''
  phraseIdx = 0
  phase = 'typing'
  timer = setTimeout(tick, 400)
})

onMounted(() => {
  timer = setTimeout(tick, 500)
})

onBeforeUnmount(clearTimer)
</script>

<style scoped lang="scss">
@use '@/assets/styles/_blackgold.scss' as *;

.hero {
  position: relative;
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  text-align: center;
  overflow: hidden;
  background:
    radial-gradient(1200px 500px at 50% -10%, rgba(201, 162, 39, 0.12), transparent 60%),
    $bg-void;

  // 移动端降级背景：CSS 金色星点（three 未加载时兜底）
  &::after {
    content: '';
    position: absolute;
    inset: 0;
    background-image: radial-gradient(circle, rgba(227, 184, 76, 0.4) 1px, transparent 1px);
    background-size: 60px 60px;
    pointer-events: none;
    opacity: 0.35;
  }

  &__content {
    position: relative;
    z-index: 2;
    padding: 0 20px;
  }

  &__eyebrow {
    font-family: $font-mono;
    font-size: 12px;
    color: $gold-400;
    letter-spacing: 3px;
    margin: 0 0 16px;
  }

  &__title {
    margin: 0;
    font-size: clamp(32px, 6vw, 56px);
    font-weight: 500;
    letter-spacing: 4px;
    font-family: $font-serif;
    color: $text-hi;

    &-gold {
      background: $gold-gradient-text;
      -webkit-background-clip: text;
      background-clip: text;
      color: transparent;
    }
  }

  &__desc {
    margin: 14px 0 0;
    color: $text-mid;
    font-size: 15px;
    letter-spacing: 1px;
    min-height: 24px;
    display: inline-flex;
    align-items: center;
    justify-content: center;
    gap: 2px;
  }

  &__type {
    white-space: pre;
  }

  &__cursor {
    display: inline-block;
    width: 1px;
    height: 14px;
    margin-left: 5px;
    background: rgba(227, 184, 76, 0.55);
    border-radius: 1px;
    box-shadow: 0 0 6px rgba(227, 184, 76, 0.25);
    animation: hero-cursor-blink 1.1s steps(2, start) infinite;
  }

  &__cta {
    margin-top: 28px;
  }

  &__scroll {
    position: absolute;
    bottom: 28px;
    left: 50%;
    transform: translateX(-50%);
    color: $gold-400;
    font-family: $font-mono;
    font-size: 11px;
    letter-spacing: 2px;
    z-index: 2;
    animation: hero-scroll-hint 2s ease-in-out infinite;
  }
}

@keyframes hero-cursor-blink {
  0%,
  100% {
    opacity: 1;
  }
  50% {
    opacity: 0;
  }
}

@keyframes hero-scroll-hint {
  0%,
  100% {
    transform: translate(-50%, 0);
  }
  50% {
    transform: translate(-50%, 6px);
  }
}
</style>
