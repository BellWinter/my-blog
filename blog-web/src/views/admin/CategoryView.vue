<template><div><div class="admin-page-head"><div><h2>分类管理</h2><p>维护文章分类与显示顺序</p></div><el-button type="primary" @click="open()">新建分类</el-button></div><div class="admin-panel"><el-table :data="items" v-loading="loading"><el-table-column prop="name" label="名称"/><el-table-column prop="slug" label="Slug"><template #default="{row}"><span class="mono">{{row.slug}}</span></template></el-table-column><el-table-column prop="description" label="描述" min-width="220"/><el-table-column prop="postCount" label="文章数" width="90"/><el-table-column prop="sortOrder" label="排序" width="80"/><el-table-column label="操作" width="140"><template #default="{row}"><el-button text type="primary" @click="open(row)">编辑</el-button><el-button text type="danger" @click="remove(row)">删除</el-button></template></el-table-column></el-table></div><el-dialog v-model="visible" :title="editing?'编辑分类':'新建分类'" width="min(460px,92vw)"><el-form label-position="top"><el-form-item label="名称"><el-input v-model="form.name"/></el-form-item><el-form-item label="Slug"><el-input v-model="form.slug"/></el-form-item><el-form-item label="描述"><el-input v-model="form.description" type="textarea"/></el-form-item><el-form-item label="排序"><el-input-number v-model="form.sortOrder"/></el-form-item></el-form><template #footer><el-button @click="visible=false">取消</el-button><el-button type="primary" @click="save">保存</el-button></template></el-dialog></div></template>
<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { createCategory, deleteCategory, getAdminCategories, updateCategory } from '@/api/admin'

const loading = ref(false)
const items = ref<any[]>([])
const visible = ref(false)
const editing = ref<any>(null)
const form = reactive({ name: '', slug: '', description: '', sortOrder: 0 })

async function load() {
  loading.value = true
  try {
    items.value = await getAdminCategories()
  } finally {
    loading.value = false
  }
}

function open(row?: any) {
  editing.value = row || null
  Object.assign(form, row
    ? { name: row.name, slug: row.slug, description: row.description || '', sortOrder: row.sortOrder || 0 }
    : { name: '', slug: '', description: '', sortOrder: 0 })
  visible.value = true
}

async function save() {
  if (!form.name || !form.slug) {
    ElMessage.warning('名称和 Slug 不能为空')
    return
  }
  if (editing.value) await updateCategory(editing.value.id, form)
  else await createCategory(form)
  visible.value = false
  ElMessage.success('已保存')
  await load()
}

async function remove(row: any) {
  await ElMessageBox.confirm(`确定删除分类「${row.name}」吗？`, '删除分类', { type: 'warning' })
  await deleteCategory(row.id)
  await load()
}

onMounted(load)
</script>
