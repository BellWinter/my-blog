<template>
  <div class="scroll-progress" ref="barRef" aria-hidden="true" />
</template>

<script setup lang="ts">
import { onBeforeUnmount, onMounted, ref } from 'vue'

/**
 * P2-1 滚动进度条：页面顶部细条，金色渐变，随滚动宽度 = 阅读进度
 * - rAF 节流，仅当滚动范围存在时显示
 */
const barRef = ref<HTMLElement | null>(null)
let raf = 0

function update() {
  const el = barRef.value
  if (!el) return
  const doc = document.documentElement
  const max = doc.scrollHeight - window.innerHeight
  const ratio = max > 0 ? Math.min(1, Math.max(0, window.scrollY / max)) : 0
  el.style.transform = `scaleX(${ratio})`
  raf = 0
}

function onScroll() {
  if (raf) return
  raf = requestAnimationFrame(update)
}

onMounted(() => {
  window.addEventListener('scroll', onScroll, { passive: true })
  window.addEventListener('resize', onScroll, { passive: true })
  update()
})

onBeforeUnmount(() => {
  if (raf) cancelAnimationFrame(raf)
  window.removeEventListener('scroll', onScroll)
  window.removeEventListener('resize', onScroll)
})
</script>

<style scoped lang="scss">
@use '@/assets/styles/_blackgold.scss' as *;

.scroll-progress {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  height: 3px;
  z-index: 200;
  transform-origin: 0 50%;
  transform: scaleX(0);
  background: $gold-gradient;
  box-shadow: 0 0 12px $glow;
  pointer-events: none;
}
</style>
