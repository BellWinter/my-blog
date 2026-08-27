<template>
  <div class="mouse-glow" ref="glowRef" aria-hidden="true" :style="{ zIndex }" />
</template>

<script setup lang="ts">
import { onBeforeUnmount, onMounted, ref } from 'vue'

/**
 * P2-1 鼠标光晕跟随（Brittany Chiang 同款）
 * - 金色径向光晕跟随鼠标，平滑插值（rAF，60fps）
 * - 深色主题可见度高，亮色主题降低透明度
 * - 移动端/触屏不启用（无 mouse 事件）
 * - zIndex 可调：默认 2；需浮在卡片等上层元素之上时传更大值（登录页用 60）
 */
const props = withDefaults(defineProps<{ zIndex?: number }>(), { zIndex: 2 })
const glowRef = ref<HTMLElement | null>(null)

let raf = 0
let targetX = 0
let targetY = 0
let currentX = 0
let currentY = 0
let visible = false

function onPointerMove(e: PointerEvent) {
  if (e.pointerType !== 'mouse') return
  targetX = e.clientX
  targetY = e.clientY
  if (!visible) {
    visible = true
    currentX = targetX
    currentY = targetY
    apply(currentX, currentY, 0)
  }
}

function apply(x: number, y: number, opacity: number) {
  const el = glowRef.value
  if (!el) return
  el.style.transform = `translate(${x}px, ${y}px) translate(-50%, -50%)`
  el.style.opacity = String(opacity)
}

function loop() {
  // 平滑插值：每帧向目标移动 ~18%，光晕有拖尾感
  currentX += (targetX - currentX) * 0.18
  currentY += (targetY - currentY) * 0.18
  apply(currentX, currentY, 1)
  raf = requestAnimationFrame(loop)
}

function onPointerLeave() {
  visible = false
  apply(currentX, currentY, 0)
}

function onPointerDown() {
  // 点击瞬间光晕增强
  apply(currentX, currentY, 1)
}

onMounted(() => {
  // 只在支持 PointerEvent 且为非触屏的设备启用
  if (!window.matchMedia('(hover: hover) and (pointer: fine)').matches) return
  window.addEventListener('pointermove', onPointerMove, { passive: true })
  window.addEventListener('pointerleave', onPointerLeave, { passive: true })
  window.addEventListener('pointerdown', onPointerDown, { passive: true })
  raf = requestAnimationFrame(loop)
})

onBeforeUnmount(() => {
  cancelAnimationFrame(raf)
  window.removeEventListener('pointermove', onPointerMove)
  window.removeEventListener('pointerleave', onPointerLeave)
  window.removeEventListener('pointerdown', onPointerDown)
})
</script>

<style scoped lang="scss">
@use '@/assets/styles/_blackgold.scss' as *;

.mouse-glow {
  position: fixed;
  top: 0;
  left: 0;
  width: 480px;
  height: 480px;
  border-radius: 50%;
  pointer-events: none;
  opacity: 0;
  transition: opacity 0.3s ease;
  background: radial-gradient(
    circle,
    rgba(227, 184, 76, 0.14) 0%,
    rgba(227, 184, 76, 0.05) 38%,
    transparent 68%
  );
  will-change: transform;
}
</style>
