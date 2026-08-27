<template><div><div class="admin-page-head"><div><h2>标签管理</h2><p>维护文章检索标签</p></div><el-button type="primary" @click="open()">新建标签</el-button></div><div class="admin-panel"><el-table :data="items" v-loading="loading"><el-table-column prop="name" label="名称"/><el-table-column prop="slug" label="Slug"><template #default="{row}"><span class="mono">{{row.slug}}</span></template></el-table-column><el-table-column prop="post_count" label="文章数" width="100"/><el-table-column label="操作" width="140"><template #default="{row}"><el-button text type="primary" @click="open(row)">编辑</el-button><el-button text type="danger" @click="remove(row)">删除</el-button></template></el-table-column></el-table></div><el-dialog v-model="visible" :title="editing?'编辑标签':'新建标签'" width="min(420px,92vw)"><el-form label-position="top"><el-form-item label="名称"><el-input v-model="form.name"/></el-form-item><el-form-item label="Slug"><el-input v-model="form.slug"/></el-form-item></el-form><template #footer><el-button @click="visible=false">取消</el-button><el-button type="primary" @click="save">保存</el-button></template></el-dialog></div></template>
<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { createTag, deleteTag, getAdminTags, updateTag } from '@/api/admin'

const loading = ref(false)
const items = ref<any[]>([])
const visible = ref(false)
const editing = ref<any>(null)
const form = reactive({ name: '', slug: '' })

async function load() {
  loading.value = true
  try {
    items.value = await getAdminTags()
  } finally {
    loading.value = false
  }
}

function open(row?: any) {
  editing.value = row || null
  Object.assign(form, row ? { name: row.name, slug: row.slug } : { name: '', slug: '' })
  visible.value = true
}

async function save() {
  if (!form.name || !form.slug) {
    ElMessage.warning('名称和 Slug 不能为空')
    return
  }
  if (editing.value) await updateTag(editing.value.id, form)
  else await createTag(form)
  visible.value = false
  ElMessage.success('已保存')
  await load()
}

async function remove(row: any) {
  await ElMessageBox.confirm(`确定删除标签「${row.name}」吗？`, '删除标签', { type: 'warning' })
  await deleteTag(row.id)
  await load()
}

onMounted(load)
</script>
