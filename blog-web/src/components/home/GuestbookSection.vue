<template>
  <section class="home-section">
    <SectionHeader no="[05] // GUESTBOOK" title-key="guestbook" en="Guestbook" />

    <div class="guestbook">
      <!-- 留言列表（倒序：最新在上） -->
      <div v-if="items.length" class="guestbook__list">
        <div v-for="item in items" :key="item.id" class="guest-item">
          <span class="guest-item__who">visitor@{{ item.alias }}</span>
          <span class="guest-item__sep">:</span>
          <span class="guest-item__content">{{ item.content }}</span>
          <span class="guest-item__time">{{ formatTime(item.createdAt) }}</span>
        </div>
      </div>
      <div v-else-if="loading" class="guestbook__empty">{{ t('guestbook.loading') }}</div>
      <div v-else class="guestbook__empty">{{ t('guestbook.empty') }}</div>

      <!-- 词卡选择区 -->
      <div class="guestbook__words">
        <button
          v-for="word in words"
          :key="word.id"
          type="button"
          class="word-chip"
          :class="{ 'is-selected': selected.includes(word.id) }"
          @click="toggleWord(word.id)"
        >{{ pick(word.wordZh, word.wordEn) }}</button>
      </div>

      <!-- 预览 + 发布 -->
      <div class="guestbook__compose">
        <span class="prompt">&gt;</span>
        <span class="preview" :class="{ 'is-empty': !preview }">{{ preview || t('guestbook.hint') }}</span>
        <button class="send-btn" :disabled="!canSubmit" @click="submit">{{ t('guestbook.send') }}</button>
      </div>

      <!-- 限频提示 -->
      <div v-if="status && !status.canPost" class="guestbook__limited">
        ⏳ {{ t('guestbook.limited', { remain: formatRemain(status.remainSeconds) }) }}
      </div>
    </div>
  </section>
</template>

<script setup lang="ts">
import { computed, onMounted, onUnmounted, ref } from 'vue'
import { useI18n } from 'vue-i18n'
import { ElMessage } from 'element-plus'
import SectionHeader from '@/components/common/SectionHeader.vue'
import {
  getGuestbookMessages,
  getGuestbookWords,
  getGuestbookStatus,
  postGuestbookMessage,
  type GuestbookMessageItem,
  type GuestbookWord,
  type GuestbookStatus,
} from '@/api/guestbook'

const { t, locale } = useI18n()

const items = ref<GuestbookMessageItem[]>([])
const words = ref<GuestbookWord[]>([])
const selected = ref<number[]>([])
const status = ref<GuestbookStatus | null>(null)
const loading = ref(false)
const submitting = ref(false)

const preview = computed(() => {
  const chosen = words.value
    .filter((w) => selected.value.includes(w.id))
    .sort((a, b) => selected.value.indexOf(a.id) - selected.value.indexOf(b.id))
  return chosen.map((w) => pick(w.wordZh, w.wordEn)).join(' · ')
})

const canSubmit = computed(() => selected.value.length > 0 && !submitting.value && (status.value?.canPost ?? true))

function pick<T>(zh: T, en: T): T {
  return locale.value === 'en-US' ? en : zh
}

function toggleWord(id: number) {
  const idx = selected.value.indexOf(id)
  if (idx >= 0) {
    selected.value.splice(idx, 1)
  } else {
    if (selected.value.length >= 6) {
      ElMessage.warning(t('guestbook.maxWords'))
      return
    }
    selected.value.push(id)
  }
}

async function loadMessages() {
  try {
    const page = await getGuestbookMessages(1, 20)
    items.value = page.records
  } catch {
    /* 网络异常静默，下次轮询重试 */
  }
}

async function loadWords() {
  try {
    words.value = await getGuestbookWords()
  } catch {
    /* 词库加载失败不阻塞页面 */
  }
}

async function loadStatus() {
  try {
    status.value = await getGuestbookStatus()
  } catch {
    /* 状态获取失败不阻塞 */
  }
}

async function submit() {
  if (!canSubmit.value) return
  submitting.value = true
  try {
    await postGuestbookMessage([...selected.value])
    ElMessage.success(t('guestbook.posted'))
    selected.value = []
    await Promise.all([loadMessages(), loadStatus()])
  } catch {
    // 429 限频错误由拦截器提示，这里兜底刷新状态
    await loadStatus()
  } finally {
    submitting.value = false
  }
}

function formatTime(iso: string) {
  const d = new Date(iso)
  const now = new Date()
  const sameDay = d.toDateString() === now.toDateString()
  const pad = (n: number) => String(n).padStart(2, '0')
  const hm = `${pad(d.getHours())}:${pad(d.getMinutes())}:${pad(d.getSeconds())}`
  if (sameDay) return hm
  return `${pad(d.getMonth() + 1)}-${pad(d.getDate())} ${hm}`
}

function formatRemain(seconds: number) {
  if (seconds <= 0) return ''
  const hours = Math.floor(seconds / 3600)
  const mins = Math.floor((seconds % 3600) / 60)
  return hours > 0 ? `${hours} ${t('guestbook.hours')} ${mins} ${t('guestbook.minutes')}` : `${mins} ${t('guestbook.minutes')}`
}

let timer: ReturnType<typeof setInterval> | null = null

onMounted(() => {
  loading.value = true
  Promise.all([loadMessages(), loadWords(), loadStatus()]).finally(() => {
    loading.value = false
  })
  // 每 2 分钟刷新一次留言列表（降低服务器压力）
  timer = setInterval(() => {
    loadMessages()
  }, 2 * 60 * 1000)
})

onUnmounted(() => {
  if (timer) clearInterval(timer)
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

.guestbook__list {
  display: flex;
  flex-direction: column;
  gap: 10px;
  max-height: 300px;
  overflow-y: auto;
}

.guest-item {
  display: flex;
  align-items: baseline;
  gap: 6px;
  background: $bg-deep;
  border: 1px solid $border-gold-soft;
  border-radius: $radius-md;
  padding: 12px 16px;
  font-size: 13px;
  color: $text-mid;

  &__who {
    font-family: $font-mono;
    font-size: 12px;
    color: $gold-400;
    white-space: nowrap;
  }

  &__sep {
    color: $text-low;
  }

  &__content {
    flex: 1;
  }

  &__time {
    font-family: $font-mono;
    font-size: 11px;
    color: $text-low;
    white-space: nowrap;
  }
}

.guestbook__empty {
  padding: 24px 0;
  text-align: center;
  font-size: 13px;
  color: $text-low;
  font-family: $font-mono;
}

.guestbook__words {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-top: 16px;
}

.word-chip {
  background: $bg-deep;
  border: 1px solid $border-gold-soft;
  border-radius: 9999px;
  padding: 6px 14px;
  font-size: 13px;
  color: $text-mid;
  cursor: pointer;
  transition: all 0.25s ease;

  &:hover {
    border-color: $border-gold;
    color: $gold-300;
  }

  &.is-selected {
    background: rgba(227, 184, 76, 0.14);
    border-color: $gold-500;
    color: $gold-300;
    box-shadow: 0 0 12px $glow;
  }
}

.guestbook__compose {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-top: 14px;

  .prompt {
    font-family: $font-mono;
    color: $gold-400;
    font-size: 14px;
  }

  .preview {
    flex: 1;
    background: $bg-deep;
    border: 1px solid $border-gold-soft;
    border-radius: $radius-md;
    padding: 10px 14px;
    color: $text-hi;
    font-size: 13px;
    min-height: 20px;

    &.is-empty {
      color: $text-low;
    }
  }

  .send-btn {
    background: $gold-gradient;
    border: none;
    border-radius: $radius-md;
    padding: 10px 20px;
    color: #0c0c12;
    font-size: 13px;
    font-weight: 500;
    cursor: pointer;
    transition: box-shadow 0.3s ease, opacity 0.3s ease;

    &:hover:not(:disabled) {
      box-shadow: 0 4px 18px $glow;
    }

    &:disabled {
      opacity: 0.4;
      cursor: not-allowed;
    }
  }
}

.guestbook__limited {
  margin-top: 12px;
  font-size: 12px;
  color: $gold-400;
  font-family: $font-mono;
}
</style>
