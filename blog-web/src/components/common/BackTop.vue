<template>
  <transition name="backtop">
    <button
      v-if="visible"
      type="button"
      class="back-top"
      :title="t('backTop.title')"
      aria-label="Back to top"
      @click="scrollToTop"
    >
      <svg viewBox="0 0 24 24" width="16" height="16" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
        <path d="M12 19V5m-7 7 7-7 7 7" />
      </svg>
    </button>
  </transition>
</template>

<script setup lang="ts">
import { onBeforeUnmount, onMounted, ref } from 'vue'
import { useI18n } from 'vue-i18n'

/**
 * P2-1 返回顶部按钮：右下角悬浮，滚动超过阈值出现，点击平滑回顶
 */
const { t } = useI18n()
const visible = ref(false)
const THRESHOLD = 480

function onScroll() {
  visible.value = window.scrollY > THRESHOLD
}

function scrollToTop() {
  window.scrollTo({ top: 0, behavior: 'smooth' })
}

onMounted(() => {
  window.addEventListener('scroll', onScroll, { passive: true })
  onScroll()
})

onBeforeUnmount(() => {
  window.removeEventListener('scroll', onScroll)
})
</script>

<style scoped lang="scss">
@use '@/assets/styles/_blackgold.scss' as *;

.back-top {
  position: fixed;
  right: 28px;
  bottom: 32px;
  z-index: 150;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 42px;
  height: 42px;
  border-radius: 12px;
  border: 1px solid $border-gold;
  background: var(--nav-bg);
  backdrop-filter: blur(10px);
  color: $gold-400;
  cursor: pointer;
  transition: color 0.2s, border-color 0.2s, background 0.2s, transform 0.25s cubic-bezier(0.16, 1, 0.3, 1);

  &:hover {
    color: $gold-300;
    border-color: $border-gold;
    background: rgba(227, 184, 76, 0.12);
    transform: translateY(-3px);
  }
}

.backtop-enter-active,
.backtop-leave-active {
  transition: opacity 0.25s ease, transform 0.25s ease;
}

.backtop-enter-from,
.backtop-leave-to {
  opacity: 0;
  transform: translateY(10px);
}
</style>
