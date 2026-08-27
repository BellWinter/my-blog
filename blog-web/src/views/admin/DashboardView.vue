<template><div><div class="admin-page-head"><div><h2>数据概览</h2><p>站点内容与访客累计数据</p></div><el-button type="primary" @click="$router.push('/admin/posts/new')">新建文章</el-button></div><div class="metric-grid" v-loading="loading"><div v-for="item in metrics" :key="item.label" class="metric-card"><span>{{item.label}}</span><strong>{{item.value}}</strong></div></div></div></template>
<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { getStats, type AdminStats } from '@/api/admin'

const loading = ref(false)
const stats = ref<AdminStats>({ postCount: 0, categoryCount: 0, tagCount: 0, visitorCount: 0, totalViews: 0 })
const metrics = computed(() => [
  { label: '文章', value: stats.value.postCount },
  { label: '分类', value: stats.value.categoryCount },
  { label: '标签', value: stats.value.tagCount },
  { label: '访客', value: stats.value.visitorCount },
  { label: '总浏览量', value: stats.value.totalViews },
])

onMounted(async () => {
  loading.value = true
  try {
    stats.value = await getStats()
  } finally {
    loading.value = false
  }
})
</script>
