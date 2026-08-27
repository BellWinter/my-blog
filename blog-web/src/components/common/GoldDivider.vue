<template>
  <div class="gold-divider" />
</template>

<style scoped lang="scss">
@use '@/assets/styles/_blackgold.scss' as *;

.gold-divider {
  height: 1px;
  width: 100%;
  background: linear-gradient(90deg, transparent, $gold-500, transparent);
  margin: 12px 0;
}
</style>
