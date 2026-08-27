<template>
  <div>
    <div class="admin-page-head">
      <div><h2>时空留言管理</h2><p>访客通过词库组合发布的留言，可查看发布者 IP 并删除</p></div>
    </div>
    <div class="admin-panel">
      <el-table :data="data.records" v-loading="loading">
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="alias" label="署名" width="110">
          <template #default="{ row }"><span class="mono">{{ row.alias }}</span></template>
        </el-table-column>
        <el-table-column prop="content" label="留言内容" min-width="240" />
        <el-table-column prop="ip" label="发布者 IP" min-width="140">
          <template #default="{ row }"><span class="mono">{{ row.ip || '-' }}</span></template>
        </el-table-column>
        <el-table-column prop="createdAt" label="发布时间" min-width="170">
          <template #default="{ row }">{{ formatTime(row.createdAt) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="90" fixed="right">
          <template #default="{ row }">
            <el-button type="danger" link @click="remove(row as GuestbookAdminRecord)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>
    <div class="admin-pagination">
      <el-pagination v-model:current-page="page" :page-size="20" :total="data.total"
        layout="prev, pager, next, total" @current-change="load" />
    </div>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getAdminGuestbookMessages, deleteAdminGuestbookMessage } from '@/api/admin'
import type { GuestbookAdminRecord } from '@/api/admin'
import type { PageResult } from '@/api/request'

const loading = ref(false)
const page = ref(1)
const data = ref<PageResult<GuestbookAdminRecord>>({ records: [], total: 0, page: 1, size: 20, pages: 0 })

function formatTime(v: string) {
  if (!v) return '-'
  return v.replace('T', ' ').slice(0, 19)
}

async function load() {
  loading.value = true
  try {
    data.value = await getAdminGuestbookMessages({ page: page.value, size: 20 })
  } finally {
    loading.value = false
  }
}

async function remove(row: GuestbookAdminRecord) {
  try {
    await ElMessageBox.confirm(`确定删除「${row.alias}」的留言吗？`, '删除确认', { type: 'warning' })
  } catch {
    return
  }
  await deleteAdminGuestbookMessage(row.id)
  ElMessage.success('已删除')
  void load()
}
onMounted(load)
</script>
