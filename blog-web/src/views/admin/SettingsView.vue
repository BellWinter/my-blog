<template>
  <div>
    <div class="admin-page-head">
      <div>
        <h2>站点设置</h2>
        <p>站点名称 / 描述 / 页脚 / 社交链接，保存后前台刷新立即生效</p>
      </div>
      <el-button type="primary" :loading="saving" @click="save">保存设置</el-button>
    </div>

    <div class="admin-panel pad">
      <el-form label-position="top" v-loading="loading">
        <el-form-item label="站点名称">
          <el-input v-model="form.site_name" placeholder="浏览器标题 / og:site_name" />
        </el-form-item>
        <el-form-item label="站点描述">
          <el-input v-model="form.site_description" type="textarea" :rows="2" placeholder="meta description" />
        </el-form-item>
        <el-form-item label="站点 URL">
          <el-input v-model="form.site_url" placeholder="https://example.com" />
        </el-form-item>
        <el-form-item label="页脚文本">
          <el-input v-model="form.footer_text" placeholder="首页 / 文章页页脚" />
        </el-form-item>
        <el-form-item label="GitHub 链接">
          <el-input v-model="form.social_github" placeholder="https://github.com/yourname" />
        </el-form-item>
        <el-form-item label="Twitter / X 链接（预留）">
          <el-input v-model="form.social_twitter" placeholder="https://x.com/yourname" />
        </el-form-item>
        <el-form-item label="每页文章数">
          <el-input v-model="form.posts_per_page" placeholder="10" />
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { getAdminSettings, updateAdminSettings } from '@/api/admin'

const loading = ref(false)
const saving = ref(false)
const form = reactive({
  site_name: '',
  site_description: '',
  site_url: '',
  footer_text: '',
  social_github: '',
  social_twitter: '',
  posts_per_page: '',
})

async function load() {
  loading.value = true
  try {
    const data = await getAdminSettings()
    Object.assign(form, {
      site_name: data.site_name || '',
      site_description: data.site_description || '',
      site_url: data.site_url || '',
      footer_text: data.footer_text || '',
      social_github: data.social_github || '',
      social_twitter: data.social_twitter || '',
      posts_per_page: data.posts_per_page || '',
    })
  } finally {
    loading.value = false
  }
}

async function save() {
  if (!form.site_name.trim()) {
    ElMessage.warning('站点名称不能为空')
    return
  }
  saving.value = true
  try {
    await updateAdminSettings({ ...form })
    ElMessage.success('已保存，前台刷新即可生效')
  } finally {
    saving.value = false
  }
}

onMounted(load)
</script>
