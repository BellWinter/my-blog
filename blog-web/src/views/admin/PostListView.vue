<template><div><div class="admin-page-head"><div><h2>文章管理</h2><p>维护草稿、已发布和归档文章</p></div><el-button type="primary" @click="$router.push('/admin/posts/new')">写文章</el-button></div><div class="admin-toolbar"><el-input v-model="keyword" clearable placeholder="搜索标题或 Slug" style="width:260px" @keyup.enter="reload"/><el-select v-model="status" style="width:140px" @change="reload"><el-option label="全部状态" value=""/><el-option label="已发布" value="published"/><el-option label="草稿" value="draft"/><el-option label="已归档" value="archived"/></el-select><el-button @click="reload">查询</el-button></div><div class="admin-panel"><el-table :data="data.records" v-loading="loading"><el-table-column prop="title" label="标题" min-width="240"><template #default="{row}"><el-link type="primary" @click="$router.push(`/admin/posts/${row.id}`)">{{row.title}}</el-link><div class="mono">{{row.slug}}</div></template></el-table-column><el-table-column prop="status" label="状态" width="100"><template #default="{row}"><el-tag :type="tagType(row.status)" effect="plain">{{statusText(row.status)}}</el-tag></template></el-table-column><el-table-column prop="views" label="浏览" width="90"/><el-table-column prop="updatedAt" label="更新时间" min-width="170"/><el-table-column label="操作" width="150"><template #default="{row}"><el-button text type="primary" @click="preview(row)">预览</el-button><el-button text type="danger" @click="remove(row)">删除</el-button></template></el-table-column></el-table></div><div class="admin-pagination"><el-pagination v-model:current-page="page" :total="data.total" :page-size="15" layout="prev, pager, next, total" @current-change="load"/></div></div></template>
<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { deletePost, getAdminPosts } from '@/api/admin'
import type { PageResult } from '@/api/request'

const loading = ref(false)
const page = ref(1)
const status = ref('')
const keyword = ref('')
const data = ref<PageResult<any>>({ records: [], total: 0, page: 1, size: 15, pages: 0 })

async function load() {
  loading.value = true
  try {
    data.value = await getAdminPosts({
      page: page.value,
      size: 15,
      status: status.value || undefined,
      keyword: keyword.value || undefined,
    })
  } finally {
    loading.value = false
  }
}

function reload() {
  page.value = 1
  void load()
}

/** 预览：新标签打开前台详情页（发布文章前台可达；草稿/归档在后台直接看内容） */
function preview(row: any) {
  window.open(`/posts/${row.slug}`, '_blank', 'noopener')
}

async function remove(row: any) {
  await ElMessageBox.confirm(`确定删除「${row.title}」吗？`, '删除文章', { type: 'warning' })
  await deletePost(row.id)
  ElMessage.success('已删除')
  await load()
}

function statusText(value: string) {
  return ({ draft: '草稿', published: '已发布', archived: '已归档' } as Record<string, string>)[value] || value
}

function tagType(value: string) {
  return value === 'published' ? 'success' : value === 'draft' ? 'warning' : 'info'
}

onMounted(load)
</script>
