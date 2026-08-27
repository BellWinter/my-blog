<template>
  <section class="home-section">
    <SectionHeader no="[04] // FOOTPRINTS" title-key="stars" en="Star Map" />

    <div class="footprints">
      <!-- 星空图 -->
      <div class="footprints__map">
        <span
          v-for="(star, i) in stars"
          :key="`${star.x}-${star.y}-${i}`"
          class="star"
          :class="{
            'star--mine': mineLighted && isMyStar(star),
          }"
          :style="{ left: `${star.x}%`, top: `${star.y}%` }"
        >✦</span>

        <!-- 我的星角标 -->
        <span
          v-if="mineLighted && myStar"
          class="mine-tag"
          :style="{ left: `${myStar.x}%`, top: `${myStar.y}%` }"
        >{{ t('stars.myTag') }}</span>

        <!-- 空态 -->
        <div v-if="!loading && !stars.length" class="star-map-empty">
          {{ t('stars.empty') }}
        </div>
      </div>

      <!-- 右侧信息 + 操作 -->
      <div class="footprints__side">
        <div class="coord-row"><span>STARS</span><b>{{ total }} </b></div>
        <div class="coord-row"><span>STATUS</span><b>{{ mineLighted ? 'LINKED' : 'AWAITING' }}</b></div>

        <!-- 点亮按钮（三态） -->
        <button
          v-if="!mineLighted"
          type="button"
          class="btn-light"
          :disabled="lighting"
          @click="doLight"
        >
          <span v-if="lighting" class="spin">◌</span>
          <span v-else class="star-icon">✦</span>
          <span>{{ lighting ? '...' : t('stars.light') }}</span>
        </button>
        <div v-else class="btn-lighted">
          <span class="check">✓</span>
          <span>{{ t('stars.lighted') }}</span>
        </div>

        <!-- 计数 + 刷新说明 -->
        <div class="count-block">
          <span class="count-num">{{ total }}</span>
          <div class="count-meta">
            <span class="count-lbl">{{ t('stars.countLabel') }}</span>
            <span class="count-en">{{ t('stars.countRefresh') }}</span>
          </div>
        </div>
      </div>
    </div>
  </section>
</template>

<script setup lang="ts">
import { onMounted, onUnmounted, ref } from 'vue'
import { useI18n } from 'vue-i18n'
import { ElMessage } from 'element-plus'
import SectionHeader from '@/components/common/SectionHeader.vue'
import {
  getStars,
  getMyStar,
  lightStar,
  type StarPoint,
} from '@/api/stars'

const { t } = useI18n()

/** 所有已点亮星星（来自 API，缓存 1 小时） */
const stars = ref<StarPoint[]>([])
/** 总数 */
const total = ref(0)
/** 加载中 */
const loading = ref(true)
/** 点亮请求中 */
const lighting = ref(false)
/** 我是否已点亮 */
const mineLighted = ref(false)
/** 我的星坐标 */
const myStar = ref<StarPoint | null>(null)

/** 1 小时轮询定时器 */
let pollTimer: ReturnType<typeof setInterval> | null = null

/** 是否是我的星（同坐标） */
function isMyStar(star: StarPoint): boolean {
  return !!myStar.value && star.x === myStar.value.x && star.y === myStar.value.y
}

/** 拉取星星列表（1 小时缓存，星星永久保留） */
async function fetchStars() {
  try {
    const data = await getStars()
    stars.value = data.stars || []
    total.value = data.total ?? stars.value.length
  } catch {
    // 网络失败静默，保留已有数据
  } finally {
    loading.value = false
  }
}

/** 拉取我的星状态 */
async function fetchMyStar() {
  try {
    const data = await getMyStar()
    mineLighted.value = data.lighted
    myStar.value = data.my ?? null
  } catch {
    // 静默失败
  }
}

/** 点亮一颗星 */
async function doLight() {
  if (lighting.value) return
  lighting.value = true
  try {
    const data = await lightStar()
    // 插入新星（前端动画由 CSS 过渡呈现）
    stars.value.push({ x: data.x, y: data.y })
    total.value = data.total
    mineLighted.value = true
    myStar.value = { x: data.x, y: data.y }
    ElMessage.success(t('stars.done'))
  } catch (e: any) {
    const msg = e?.response?.data?.message
    if (msg && msg.includes('已点亮')) {
      ElMessage.info(t('stars.already'))
      mineLighted.value = true
      await fetchMyStar()
      await fetchStars()
    } else if (e?.response?.status === 409) {
      ElMessage.info(t('stars.already'))
      mineLighted.value = true
      await fetchMyStar()
      await fetchStars()
    } else {
      ElMessage.error(msg || t('stars.already'))
    }
  } finally {
    lighting.value = false
  }
}

onMounted(async () => {
  await Promise.all([fetchStars(), fetchMyStar()])
  // 1 小时轮询刷新（星星列表缓存同步）
  pollTimer = setInterval(() => {
    fetchStars()
    fetchMyStar()
  }, 3600 * 1000)
})

onUnmounted(() => {
  if (pollTimer) clearInterval(pollTimer)
})
</script>

<style scoped lang="scss">
@use '@/assets/styles/_blackgold.scss' as *;

.home-section {
  background: $bg-panel;
  border: 1px solid $border-gold-soft;
  border-radius: $radius-bg;
  padding: 24px;
}

.footprints {
  display: flex;
  gap: 16px;

  &__map {
    flex: 1;
    position: relative;
    height: 220px;
    background: $bg-deep;
    border: 1px solid $border-gold-soft;
    border-radius: $radius-md;
    overflow: hidden;

    &::before {
      content: '';
      position: absolute;
      inset: 0;
      background-image: radial-gradient(circle, rgba(227, 184, 76, 0.35) 1px, transparent 1px);
      background-size: 16px 16px;
      opacity: 0.4;
    }

    .star {
      position: absolute;
      font-size: 14px;
      color: $gold-400;
      text-shadow: 0 0 6px rgba(227, 184, 76, 0.5);
      transform: translate(-50%, -50%);
      transition: transform 0.3s ease;
      cursor: default;
      animation: star-in 0.5s ease both;
      z-index: 1;

      &--mine {
        font-size: 24px;
        color: $gold-300;
        text-shadow:
          0 0 16px rgba(245, 215, 142, 0.9),
          0 0 40px rgba(227, 184, 76, 0.5);
        animation: twinkle 2s ease-in-out infinite;
        z-index: 3;
      }

      &:hover {
        transform: translate(-50%, -50%) scale(1.4);
      }
    }
  }

  &__side {
    width: 210px;
    display: flex;
    flex-direction: column;
    justify-content: center;
    gap: 12px;

    .coord-row {
      display: flex;
      justify-content: space-between;
      font-family: $font-mono;
      font-size: 12px;
      color: $text-mid;
      border-bottom: 1px dashed $border-gold-soft;
      padding-bottom: 6px;

      b {
        color: $gold-400;
        font-weight: 400;
      }
    }
  }
}

/* 我的星角标 */
.mine-tag {
  position: absolute;
  transform: translate(-50%, 18px);
  z-index: 4;
  font-family: $font-mono;
  font-size: 9px;
  letter-spacing: 2px;
  color: $gold-300;
  background: rgba(201, 162, 39, 0.15);
  border: 1px solid rgba(201, 162, 39, 0.4);
  border-radius: 999px;
  padding: 2px 10px;
  white-space: nowrap;
  pointer-events: none;
  animation: twinkle 2s ease-in-out infinite;
}

/* 空态 */
.star-map-empty {
  position: absolute;
  inset: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  font-family: $font-mono;
  font-size: 11px;
  letter-spacing: 1px;
  color: $text-low;
}

/* 点亮按钮 */
.btn-light {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  background: linear-gradient(135deg, #c9a227 0%, #e3b84c 50%, #f5d78e 100%);
  color: #14141c;
  border: none;
  border-radius: 10px;
  padding: 12px 20px;
  font-size: 14px;
  font-weight: 600;
  letter-spacing: 1px;
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.16, 1, 0.3, 1);
  box-shadow: 0 8px 24px rgba(201, 162, 39, 0.25);

  &:hover:not(:disabled) {
    transform: translateY(-2px);
    box-shadow: 0 12px 32px rgba(201, 162, 39, 0.4);
  }

  &:disabled {
    opacity: 0.7;
    cursor: not-allowed;
  }

  .star-icon {
    font-size: 16px;
  }

  .spin {
    display: inline-block;
    font-size: 16px;
    animation: spin 0.8s linear infinite;
  }
}

/* 已点亮态 */
.btn-lighted {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  background: rgba(201, 162, 39, 0.12);
  color: $gold-300;
  border: 1px solid rgba(201, 162, 39, 0.4);
  border-radius: 10px;
  padding: 12px 20px;
  font-size: 14px;
  letter-spacing: 1px;
  cursor: default;
  opacity: 0.9;

  .check {
    color: #5ec07c;
    font-size: 15px;
  }
}

/* 计数 */
.count-block {
  display: flex;
  align-items: baseline;
  gap: 10px;
  padding-top: 4px;

  .count-num {
    font-family: $font-mono;
    font-size: 34px;
    color: $gold-400;
    line-height: 1;
  }

  .count-meta {
    display: flex;
    flex-direction: column;

    .count-lbl {
      font-size: 12px;
      color: $text-mid;
    }

    .count-en {
      font-family: $font-mono;
      font-size: 10px;
      color: $text-low;
      letter-spacing: 1px;
    }
  }
}

/* 动画 */
@keyframes star-in {
  from { opacity: 0; transform: translate(-50%, -50%) scale(0); }
  to { opacity: 1; transform: translate(-50%, -50%) scale(1); }
}

@keyframes twinkle {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.75; }
}

@keyframes spin {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}

@media (max-width: 768px) {
  .footprints {
    flex-direction: column;

    &__map {
      height: 200px;
    }

    &__side {
      width: 100%;
    }

    .btn-light,
    .btn-lighted {
      width: 100%;
    }
  }
}
</style>
