<template>
  <button
    class="gold-btn"
    :class="{ 'gold-btn--ghost': ghost }"
    @click="handleClick"
  >
    <slot />
  </button>
</template>

<script setup lang="ts">
const props = defineProps<{
  ghost?: boolean
}>()

const emit = defineEmits<{
  (e: 'click', event: MouseEvent): void
}>()

function handleClick(event: MouseEvent) {
  emit('click', event)
}
</script>

<style scoped lang="scss">
@use '@/assets/styles/_blackgold.scss' as *;

.gold-btn {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  padding: 10px 32px;
  border: none;
  border-radius: 9999px;
  background: $gold-gradient;
  color: #0c0c12;
  font-size: 14px;
  font-weight: 500;
  font-family: $font-sans;
  cursor: pointer;
  transition: transform 0.3s cubic-bezier(0.16, 1, 0.3, 1), box-shadow 0.3s ease;

  &:hover {
    transform: translateY(-2px) scale(1.03);
    box-shadow: 0 6px 24px $glow;
  }

  &:active {
    transform: translateY(0) scale(0.98);
  }

  &--ghost {
    background: transparent;
    border: 1px solid $border-gold;
    color: $gold-400;
  }

  &--ghost:hover {
    box-shadow: 0 0 18px $glow;
  }
}
</style>
