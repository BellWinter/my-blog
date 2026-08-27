<template>
  <div>
    <div class="admin-page-head">
      <div><h2>星空足迹管理</h2><p>访客点亮过的星星记录（每 IP 一颗，坐标由 IP 哈希生成）</p></div>
    </div>
    <div class="admin-panel">
      <el-table :data="data.records" v-loading="loading">
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="ip" label="点亮者 IP" min-width="150">
          <template #default="{ row }"><span class="mono">{{ row.ip || '-' }}</span></template>
        </el-table-column>
        <el-table-column label="坐标" min-width="140">
          <template #default="{ row }"><span class="mono">x={{ row.x }} y={{ row.y }}</span></template>
        </el-table-column>
        <el-table-column prop="createdAt" label="点亮时间" min-width="170">
          <template #default="{ row }">{{ formatTime(row.createdAt) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="90" fixed="right">
          <template #default="{ row }">
            <el-button type="danger" link @click="remove(row as StarAdminRecord)">删除</el-button>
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
import { getAdminStars, deleteAdminStar } from '@/api/admin'
import type { StarAdminRecord } from '@/api/admin'
import type { PageResult } from '@/api/request'

const loading = ref(false)
const page = ref(1)
const data = ref<PageResult<StarAdminRecord>>({ records: [], total: 0, page: 1, size: 20, pages: 0 })

function formatTime(v: string) {
  if (!v) return '-'
  return v.replace('T', ' ').slice(0, 19)
}

async function load() {
  loading.value = true
  try {
    data.value = await getAdminStars({ page: page.value, size: 20 })
  } finally {
    loading.value = false
  }
}

async function remove(row: StarAdminRecord) {
  try {
    await ElMessageBox.confirm(`确定删除 IP ${row.ip} 点亮的星星吗？删除后该 IP 可重新点亮。`, '删除确认', { type: 'warning' })
  } catch {
    return
  }
  await deleteAdminStar(row.id)
  ElMessage.success('已删除')
  void load()
}

onMounted(load)
</script>
