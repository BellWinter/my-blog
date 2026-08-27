<template>
  <div class="empty-placeholder">
    <div class="empty-placeholder__box">
      <span class="empty-placeholder__badge">PENDING</span>
      <p class="empty-placeholder__title">{{ title }}</p>
      <p class="empty-placeholder__desc">{{ description }}</p>
      <p class="empty-placeholder__hint">模块待完善 · 数据结构与接口契约已预留</p>
    </div>
  </div>
</template>

<script setup lang="ts">
defineProps<{
  title: string
  description: string
}>()
</script>

<style scoped lang="scss">
@use '@/assets/styles/_blackgold.scss' as *;

.empty-placeholder {
  &__box {
    border: 1px dashed $border-gold;
    border-radius: 12px;
    padding: 48px 24px;
    text-align: center;
    background: rgba(201, 162, 39, 0.03);
  }

  &__badge {
    display: inline-block;
    font-family: $font-mono;
    font-size: 11px;
    letter-spacing: 2px;
    color: $gold-500;
    border: 1px solid $border-gold;
    padding: 2px 10px;
    border-radius: 9999px;
    margin-bottom: 14px;
  }

  &__title {
    font-size: 16px;
    color: $text-hi;
    font-family: $font-serif;
    margin: 0 0 8px;
  }

  &__desc {
    font-size: 13px;
    color: $text-mid;
    margin: 0 0 6px;
  }

  &__hint {
    font-size: 11px;
    color: $text-low;
    margin: 0;
    font-family: $font-mono;
  }
}
</style>
