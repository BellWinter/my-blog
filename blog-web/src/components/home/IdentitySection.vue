<template>
  <section class="home-section">
    <SectionHeader no="[02] // IDENTITY" title-key="identity" en="Profile Tags" />

    <div class="identity-tags">
      <span v-for="tag in tags" :key="tag.id" class="identity-tag">{{ pick(tag.labelZh, tag.labelEn) }}</span>
    </div>
  </section>
</template>

<script setup lang="ts">
import { useI18n } from 'vue-i18n'
import SectionHeader from '@/components/common/SectionHeader.vue'
import { homeIdentityTags } from '@/data/home'

const { locale } = useI18n()

const tags = homeIdentityTags

function pick<T>(zh: T, en: T): T {
  return locale.value === 'en-US' ? en : zh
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

.identity-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.identity-tag {
  font-size: 13px;
  color: $gold-400;
  border: 1px solid $border-gold;
  padding: 6px 16px;
  border-radius: 9999px;
  background: rgba(227, 184, 76, 0.06);
  transition: all 0.3s ease;
  cursor: default;

  &:hover {
    background: rgba(227, 184, 76, 0.14);
    box-shadow: 0 0 14px $glow;
  }
}
</style>
