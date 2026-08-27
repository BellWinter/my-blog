<template>
  <main class="admin-login">
    <section class="login-box">
      <div class="login-brand"><span>B</span><div><strong>Bellwinter</strong><small>管理员控制台</small></div></div>
      <h1>管理员登录</h1><p>使用管理账号进入内容后台</p>
      <el-form :model="form" @submit.prevent="submit">
        <el-form-item><el-input v-model="form.username" size="large" placeholder="用户名" autocomplete="username" /></el-form-item>
        <el-form-item><el-input v-model="form.password" size="large" type="password" show-password placeholder="密码" autocomplete="current-password" @keyup.enter="submit" /></el-form-item>
        <el-button type="primary" size="large" native-type="submit" :loading="loading" class="login-submit">登录</el-button>
      </el-form>
      <router-link to="/login" class="back-link">返回访客登录</router-link>
    </section>
  </main>
</template>
<script setup lang="ts">
import { reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { adminLogin } from '@/api/auth'
import { useUserStore } from '@/stores/user'
const route=useRoute(), router=useRouter(), store=useUserStore(), loading=ref(false)
const form=reactive({username:'',password:''})
async function submit(){ if(!form.username||!form.password){ElMessage.warning('请输入用户名和密码');return} loading.value=true; try{const data=await adminLogin(form.username,form.password);store.setLogin(data.token,data.user);router.replace(String(route.query.redirect||'/admin'))}finally{loading.value=false} }
</script>
<style scoped>
.admin-login{min-height:100vh;display:grid;place-items:center;padding:24px;background:#f2f4f7;color:#17212b}.login-box{width:min(400px,100%);background:#fff;border:1px solid #e3e7ec;border-radius:8px;padding:34px;box-shadow:0 18px 50px rgba(20,28,40,.1)}.login-brand{display:flex;gap:10px;align-items:center;margin-bottom:34px}.login-brand>span{display:grid;place-items:center;width:34px;height:34px;border-radius:7px;background:#2563eb;color:#fff;font-weight:800}.login-brand strong,.login-brand small{display:block;letter-spacing:0}.login-brand small{color:#7b8794;font-size:11px}h1{font-size:24px;letter-spacing:0;margin-bottom:5px}p{color:#718096;font-size:14px;margin-bottom:24px}.login-submit{width:100%}.back-link{display:block;text-align:center;margin-top:22px;color:#64748b;font-size:13px}
</style>
