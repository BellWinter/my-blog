<template>
  <div class="section-header">
    <span class="section-header__no">{{ no }}</span>
    <h2 class="section-header__title">{{ t(`section.${titleKey}`) }}</h2>
    <span class="section-header__en">{{ en }}</span>
  </div>
</template>

<script setup lang="ts">
import { useI18n } from 'vue-i18n'

defineProps<{
  no: string
  titleKey: string
  en: string
}>()

const { t } = useI18n()
</script>

<style scoped lang="scss">
@use '@/assets/styles/_blackgold.scss' as *;

.section-header {
  display: flex;
  align-items: baseline;
  gap: 12px;
  margin-bottom: 18px;

  &__no {
    font-family: $font-mono;
    font-size: 13px;
    color: $gold-400;
    letter-spacing: 1px;
    white-space: nowrap;
  }

  &__title {
    font-size: 20px;
    font-weight: 500;
    color: $text-hi;
    font-family: $font-serif;
    margin: 0;
  }

  &__en {
    font-family: $font-mono;
    font-size: 11px;
    color: $gold-600;
    letter-spacing: 2px;
    text-transform: uppercase;
    margin-left: auto;
  }
}
</style>
