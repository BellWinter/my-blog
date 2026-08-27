<template>
  <div class="admin-shell" :class="{ 'sidebar-open': mobileOpen }">
    <aside class="admin-sidebar">
      <div class="admin-brand">
        <span class="brand-mark">B</span>
        <div><strong>Bellwinter</strong><small>内容管理</small></div>
      </div>
      <el-menu :default-active="route.path" router class="admin-menu">
        <el-menu-item index="/admin"><el-icon><DataLine /></el-icon><span>仪表盘</span></el-menu-item>
        <el-menu-item index="/admin/posts"><el-icon><Document /></el-icon><span>文章管理</span></el-menu-item>
        <el-menu-item index="/admin/categories"><el-icon><Folder /></el-icon><span>分类管理</span></el-menu-item>
        <el-menu-item index="/admin/tags"><el-icon><PriceTag /></el-icon><span>标签管理</span></el-menu-item>
        <el-menu-item index="/admin/access-logs"><el-icon><Connection /></el-icon><span>访问日志</span></el-menu-item>
        <el-menu-item index="/admin/guestbook"><el-icon><ChatDotRound /></el-icon><span>留言管理</span></el-menu-item>
        <el-menu-item index="/admin/stars"><el-icon><Star /></el-icon><span>星空足迹</span></el-menu-item>
        <el-menu-item index="/admin/settings"><el-icon><Setting /></el-icon><span>站点设置</span></el-menu-item>
      </el-menu>
    </aside>
    <button class="admin-backdrop" aria-label="关闭菜单" @click="mobileOpen = false" />
    <section class="admin-workspace">
      <header class="admin-header">
        <div class="header-left">
          <el-button text circle class="mobile-trigger" aria-label="打开菜单" @click="mobileOpen = true"><el-icon><Menu /></el-icon></el-button>
          <div><h1>{{ title }}</h1><p>{{ today }}</p></div>
        </div>
        <div class="header-actions">
          <el-dropdown trigger="click" @command="setTheme">
            <el-button text circle title="主题"><el-icon><Sunny /></el-icon></el-button>
            <template #dropdown><el-dropdown-menu><el-dropdown-item command="light">浅色</el-dropdown-item><el-dropdown-item command="dark">深色</el-dropdown-item><el-dropdown-item command="system">跟随系统</el-dropdown-item></el-dropdown-menu></template>
          </el-dropdown>
          <el-button text @click="goHome"><el-icon><House /></el-icon><span class="action-text">查看站点</span></el-button>
          <el-button text @click="signOut"><el-icon><SwitchButton /></el-icon><span class="action-text">退出</span></el-button>
        </div>
      </header>
      <main class="admin-content"><router-view /></main>
    </section>
  </div>
</template>

<script setup lang="ts">
import { computed, onBeforeUnmount, onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ChatDotRound, Connection, DataLine, Document, Folder, House, Menu, PriceTag, Setting, Star, Sunny, SwitchButton } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import { logout } from '@/api/auth'

const route = useRoute()
const router = useRouter()
const store = useUserStore()
const mobileOpen = ref(false)
const title = computed(() => String(route.meta.title || '管理后台'))
const today = new Intl.DateTimeFormat('zh-CN', { year: 'numeric', month: 'long', day: 'numeric', weekday: 'long' }).format(new Date())
const media = window.matchMedia('(prefers-color-scheme: dark)')
let theme = localStorage.getItem('admin_theme') || 'system'
function applyTheme() { document.documentElement.classList.toggle('dark', theme === 'dark' || (theme === 'system' && media.matches)) }
function setTheme(value: string) { theme = value; localStorage.setItem('admin_theme', value); applyTheme() }
function systemChanged() { if (theme === 'system') applyTheme() }
async function signOut() { try { await logout() } catch {} store.logout(); router.replace('/admin/login') }
function goHome() { router.push('/') }
watch(() => route.path, () => { mobileOpen.value = false })
onMounted(() => { applyTheme(); media.addEventListener('change', systemChanged) })
onBeforeUnmount(() => media.removeEventListener('change', systemChanged))
</script>

<style lang="scss">
.admin-shell { --admin-bg:#f4f6f8; --admin-panel:#fff; --admin-text:#17212b; --admin-muted:#718096; --admin-line:#e5e9ef; min-height:100vh; display:grid; grid-template-columns:240px 1fr; color:var(--admin-text); background:var(--admin-bg); }
.dark .admin-shell { --admin-bg:#111418; --admin-panel:#191d23; --admin-text:#edf1f5; --admin-muted:#929baa; --admin-line:#2d333b; }
.admin-sidebar { position:fixed; inset:0 auto 0 0; z-index:30; width:240px; background:var(--admin-panel); border-right:1px solid var(--admin-line); }
.admin-brand { height:72px; padding:0 22px; display:flex; align-items:center; gap:12px; border-bottom:1px solid var(--admin-line); }
.brand-mark { width:32px; height:32px; display:grid; place-items:center; color:#fff; background:#2563eb; border-radius:7px; font-weight:800; }
.admin-brand strong,.admin-brand small { display:block; letter-spacing:0; }.admin-brand small { color:var(--admin-muted); font-size:11px; margin-top:1px; }
.admin-menu { border-right:0!important; background:transparent!important; padding:14px 10px; }.admin-menu .el-menu-item { border-radius:6px; margin:3px 0; }.admin-menu .el-menu-item.is-active { background:#eaf1ff; color:#1d4ed8; }.dark .admin-menu .el-menu-item.is-active { background:#202c42; color:#8ab4ff; }
.admin-workspace { grid-column:2; min-width:0; }.admin-header { height:72px; position:sticky; top:0; z-index:20; display:flex; align-items:center; justify-content:space-between; padding:0 28px; background:color-mix(in srgb,var(--admin-panel) 92%,transparent); backdrop-filter:blur(12px); border-bottom:1px solid var(--admin-line); }
.header-left { display:flex; align-items:center; gap:8px; }.header-left h1 { font-size:18px; line-height:1.3; letter-spacing:0; }.header-left p { color:var(--admin-muted); font-size:12px; }.header-actions { display:flex; align-items:center; gap:2px; }.mobile-trigger { display:none!important; }
.admin-content { padding:26px 28px 48px; max-width:1440px; width:100%; margin:0 auto; }.admin-backdrop { display:none; }
.admin-page-head { display:flex; justify-content:space-between; align-items:center; gap:16px; margin-bottom:18px; }.admin-page-head h2 { font-size:18px; letter-spacing:0; }.admin-page-head p { font-size:13px; color:var(--admin-muted); }
.admin-toolbar { display:flex; flex-wrap:wrap; gap:10px; align-items:center; margin-bottom:16px; }.admin-panel { background:var(--admin-panel); border:1px solid var(--admin-line); border-radius:8px; overflow:hidden; }.admin-panel.pad { padding:22px; }.admin-pagination { display:flex; justify-content:flex-end; padding:16px 0; }
.metric-grid { display:grid; grid-template-columns:repeat(5,minmax(0,1fr)); gap:14px; }.metric-card { padding:18px; background:var(--admin-panel); border:1px solid var(--admin-line); border-radius:8px; }.metric-card span { color:var(--admin-muted); font-size:13px; }.metric-card strong { display:block; margin-top:8px; font-size:26px; letter-spacing:0; }.editor-grid { display:grid; grid-template-columns:minmax(0,1fr) 280px; gap:18px; }.editor-main,.editor-side { display:flex; flex-direction:column; gap:16px; }
.el-table { --el-table-bg-color:var(--admin-panel); --el-table-tr-bg-color:var(--admin-panel); --el-table-header-bg-color:var(--admin-bg); --el-table-border-color:var(--admin-line); --el-table-text-color:var(--admin-text); --el-table-header-text-color:var(--admin-muted); }.mono { font-family:var(--font-mono); font-size:12px; }.truncate-agent { max-width:360px; overflow:hidden; text-overflow:ellipsis; white-space:nowrap; }
@media(max-width:1000px){.metric-grid{grid-template-columns:repeat(2,1fr)}.editor-grid{grid-template-columns:1fr}}
@media(max-width:760px){.admin-shell{display:block}.admin-sidebar{transform:translateX(-100%);transition:transform .25s}.sidebar-open .admin-sidebar{transform:none}.admin-backdrop{position:fixed;inset:0;z-index:25;border:0;background:rgba(0,0,0,.38)}.sidebar-open .admin-backdrop{display:block}.admin-workspace{min-width:0}.admin-header{padding:0 12px}.mobile-trigger{display:inline-flex!important}.header-left p,.action-text{display:none}.admin-content{padding:18px 12px 36px}.metric-grid{grid-template-columns:1fr 1fr}.admin-page-head{align-items:flex-start}.admin-toolbar .el-input{width:100%!important}}
</style>
