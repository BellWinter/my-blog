<template>
  <div>
    <div class="admin-page-head">
      <div>
        <h2>访客访问日志</h2>
        <p>匿名访客按 IP 汇总展示，明细仍保留在服务器日志表中</p>
      </div>
    </div>

    <!-- P2-4 访问量趋势折线图（纯 SVG 自绘，轻量零依赖） -->
    <div class="admin-panel" style="margin-bottom: 16px">
      <div class="trend-head">
        <h3 class="trend-title">访问量趋势</h3>
        <div class="trend-tabs">
          <button
            type="button"
            class="trend-tab"
            :class="{ 'is-active': trendDays === 7 }"
            @click="switchTrend(7)"
          >近 7 天</button>
          <button
            type="button"
            class="trend-tab"
            :class="{ 'is-active': trendDays === 30 }"
            @click="switchTrend(30)"
          >近 30 天</button>
        </div>
      </div>

      <div v-loading="trendLoading" class="trend-chart">
        <svg v-if="trendData.length" viewBox="0 0 720 220" class="trend-svg" role="img" aria-label="访问量折线图">
          <!-- 横向网格线 + Y 轴标签（4 档） -->
          <g v-for="i in 4" :key="i">
            <line
              :x1="44" :x2="700"
              :y1="10 + (i - 1) * 50" :y2="10 + (i - 1) * 50"
              class="trend-grid"
            />
            <text :x="38" :y="14 + (i - 1) * 50" class="trend-axis" text-anchor="end">{{ yLabel(i) }}</text>
          </g>

          <!-- 面积渐变（金色低透明度） -->
          <defs>
            <linearGradient id="trend-fill" x1="0" y1="0" x2="0" y2="1">
              <stop offset="0%" stop-color="rgba(227,184,76,0.25)" />
              <stop offset="100%" stop-color="rgba(227,184,76,0)" />
            </linearGradient>
          </defs>

          <!-- 面积 -->
          <polygon
            :points="areaPoints"
            fill="url(#trend-fill)"
            stroke="none"
          />

          <!-- 折线 -->
          <polyline
            :points="linePoints"
            class="trend-line"
            fill="none"
          />

          <!-- 数据点 + 悬停提示 -->
          <g v-for="(pt, idx) in trendPoints" :key="idx">
            <circle
              :cx="pt.x" :cy="pt.y" r="3"
              class="trend-dot"
            />
            <title>{{ pt.date }}: {{ pt.count }} 次访问</title>
          </g>
        </svg>
        <div v-else class="trend-empty">// NO DATA</div>
      </div>
    </div>

    <div class="admin-toolbar">
      <el-input v-model="ip" clearable placeholder="IP 地址" style="width:220px" @keyup.enter="reload" />
      <el-button @click="reload">查询</el-button>
    </div>
    <div class="admin-panel">
      <el-table :data="data.records" v-loading="loading">
        <el-table-column prop="ip" label="访问 IP" min-width="150">
          <template #default="{row}"><span class="mono">{{row.ip || '-'}}</span></template>
        </el-table-column>
        <el-table-column prop="visitCount" label="访问次数" width="110" />
        <el-table-column prop="firstVisitTime" label="首次访问" min-width="180" />
        <el-table-column prop="lastVisitTime" label="最近访问" min-width="180" />
        <el-table-column label="浏览器 / 设备" min-width="220">
          <template #default="{row}">{{row.browser || '-'}} / {{row.device || '-'}}</template>
        </el-table-column>
        <el-table-column prop="userAgent" label="最近 User-Agent" min-width="320">
          <template #default="{row}"><div class="truncate-agent" :title="row.userAgent">{{row.userAgent || '-'}}</div></template>
        </el-table-column>
      </el-table>
    </div>
    <div class="admin-pagination">
      <el-pagination v-model:current-page="page" :page-size="20" :total="data.total" layout="prev, pager, next, total" @current-change="load" />
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { getAccessLogs, getAccessTrend, type AccessLogRecord, type VisitTrendPoint } from '@/api/admin'
import type { PageResult } from '@/api/request'

const loading = ref(false)
const page = ref(1)
const ip = ref('')
const data = ref<PageResult<AccessLogRecord>>({ records: [], total: 0, page: 1, size: 20, pages: 0 })

// ---- P2-4 趋势图 ----
const trendDays = ref(7)
const trendLoading = ref(false)
const trendData = ref<VisitTrendPoint[]>([])

const W = 700
const H = 210
const PAD = 44

/** 折线坐标点 */
const trendPoints = computed(() => {
  const list = trendData.value
  if (!list.length) return []
  const max = Math.max(1, ...list.map((p) => p.count))
  const n = list.length
  return list.map((p, i) => ({
    ...p,
    x: n === 1 ? PAD + W / 2 : PAD + (i / (n - 1)) * (W - PAD),
    y: 10 + 200 - (p.count / max) * 200,
  }))
})

const linePoints = computed(() => trendPoints.value.map((p) => `${p.x},${p.y}`).join(' '))
const areaPoints = computed(() => {
  const pts = trendPoints.value
  if (!pts.length) return ''
  const first = pts[0]
  const last = pts[pts.length - 1]
  return `${first.x},${10 + 200} ${pts.map((p) => `${p.x},${p.y}`).join(' ')} ${last.x},${10 + 200}`
})

function yLabel(step: number) {
  const max = Math.max(1, ...trendData.value.map((p) => p.count))
  return String(Math.round((max * (4 - step + 1)) / 4))
}

async function loadTrend(days = trendDays.value) {
  trendLoading.value = true
  try {
    trendData.value = await getAccessTrend(days)
  } catch {
    trendData.value = []
  } finally {
    trendLoading.value = false
  }
}

function switchTrend(days: number) {
  trendDays.value = days
  loadTrend(days)
}

async function load() {
  loading.value = true
  try {
    data.value = await getAccessLogs({
      page: page.value,
      size: 20,
      ip: ip.value || undefined,
    })
  } finally {
    loading.value = false
  }
}

function reload() {
  page.value = 1
  void load()
}

onMounted(() => {
  load()
  loadTrend()
})
</script>

<style scoped>
.trend-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 12px;
}

.trend-title {
  margin: 0;
  font-size: 14px;
  font-weight: 500;
  color: var(--el-text-color-primary);
}

.trend-tabs {
  display: flex;
  gap: 6px;
}

.trend-tab {
  background: none;
  border: 1px solid var(--el-border-color);
  border-radius: 6px;
  padding: 4px 12px;
  font-size: 12px;
  color: var(--el-text-color-secondary);
  cursor: pointer;
  transition: color 0.2s, border-color 0.2s, background 0.2s;
}

.trend-tab:hover {
  color: var(--el-color-primary);
  border-color: var(--el-color-primary);
}

.trend-tab.is-active {
  color: #e3b84c;
  border-color: #e3b84c;
  background: rgba(227, 184, 76, 0.08);
}

.trend-chart {
  min-height: 220px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.trend-svg {
  width: 100%;
  max-width: 720px;
  height: auto;
}

.trend-grid {
  stroke: rgba(128, 128, 128, 0.18);
  stroke-width: 1;
}

.trend-axis {
  font-size: 11px;
  fill: rgba(128, 128, 128, 0.7);
  font-family: monospace;
}

.trend-line {
  stroke: #e3b84c;
  stroke-width: 2;
  stroke-linejoin: round;
  stroke-linecap: round;
}

.trend-dot {
  fill: #e3b84c;
}

.trend-empty {
  font-family: monospace;
  font-size: 13px;
  color: rgba(128, 128, 128, 0.6);
}
</style>
