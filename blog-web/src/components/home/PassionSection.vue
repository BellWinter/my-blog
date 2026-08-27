<template>
  <section class="home-section">
    <SectionHeader no="[03] // PASSION" title-key="passion" en="Lifestyle" />

    <div class="passion-grid">
      <div v-for="item in items" :key="item.id" class="passion-card">
        <span class="passion-card__icon">{{ item.icon }}</span>
        <span class="passion-card__name">{{ pick(item.nameZh, item.nameEn) }}</span>
      </div>
    </div>
  </section>
</template>

<script setup lang="ts">
import { useI18n } from 'vue-i18n'
import SectionHeader from '@/components/common/SectionHeader.vue'
import { homePassions } from '@/data/home'

const { locale } = useI18n()

const items = homePassions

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

.passion-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 14px;
}

.passion-card {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 10px;
  background: $bg-deep;
  border: 1px solid $border-gold-soft;
  border-radius: $radius-md;
  padding: 22px 12px;
  transition: all 0.3s ease;
  cursor: default;

  &:hover {
    transform: translateY(-3px);
    border-color: $border-gold;
    box-shadow: 0 8px 28px $glow;
  }

  &__icon {
    font-size: 26px;
    color: $gold-400;
  }

  &__name {
    font-size: 14px;
    color: $text-hi;
  }
}

@media (max-width: 768px) {
  .passion-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}
</style>
