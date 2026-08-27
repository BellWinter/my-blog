<template>
  <div class="share-bar">
    <span class="share-bar__label">{{ t('post.share') }}</span>

    <!-- 复制链接（最可靠） -->
    <button type="button" class="share-bar__btn" :title="t('post.shareCopy')" @click="copyLink">
      <svg viewBox="0 0 24 24" width="14" height="14" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
        <path d="M10 13a5 5 0 0 0 7.5.5l3-3a5 5 0 0 0-7-7l-1.7 1.7" />
        <path d="M14 11a5 5 0 0 0-7.5-.5l-3 3a5 5 0 0 0 7 7l1.7-1.7" />
      </svg>
      <span>{{ t('post.shareCopy') }}</span>
    </button>

    <!-- 微博（公开接口，真实弹窗） -->
    <button type="button" class="share-bar__btn" :title="t('post.shareWeibo')" @click="shareWeibo">
      <svg viewBox="0 0 24 24" width="14" height="14" fill="currentColor" aria-hidden="true">
        <path d="M10.2 18.6c-3.6.5-6.9-1.1-7.4-3.6s2.2-5 5.8-5.5 6.9 1.1 7.4 3.6-2.2 5-5.8 5.5zm-3.8-1.3c1.2.2 2.6-.4 3.1-1.3.5-.9-.1-1.8-1.3-2-1.2-.2-2.6.4-3.1 1.3-.5.9 0 1.8 1.3 2zm3.3-4.2c.8.1 1.7-.3 2-1s0-1.2-.8-1.3-.9-.1-1.2.8.1 1.6 0 1.5zM17.8 7.2c-1.9 2-5 2.9-7.6 2.2-.3-.1-.5.1-.4.4.7 2.3-.2 4.9-2.3 6.6-.4.3-.2 1 .4 1 1.5 0 3.3-.5 4.8-1.5 3.1-1.9 5.6-5.3 5.4-8-.1-1-.4-1-1-.5-.1 0-.2 0-.3-.2z" />
      </svg>
      <span>{{ t('post.shareWeibo') }}</span>
    </button>

    <!-- QQ空间（公开接口，真实弹窗） -->
    <button type="button" class="share-bar__btn" :title="t('post.shareQzone')" @click="shareQzone">
      <svg viewBox="0 0 24 24" width="14" height="14" fill="currentColor" aria-hidden="true">
        <path d="M12 2c-3.9 0-7.5 2-9.5 5-.7 1-1 2.2-.8 3.4.2 1.2.9 2.3 2 3l.2 4.9c0 .6.5 1.1 1.1 1.1h2.2c.6 0 1.1-.5 1.1-1.1v-1.9h3.4v1.9c0 .6.5 1.1 1.1 1.1h2.2c.6 0 1.1-.5 1.1-1.1l.2-4.9c1.1-.7 1.8-1.8 2-3 .2-1.2-.1-2.4-.8-3.4-2-3-5.6-5-9.5-5zm-4.7 7.5c0-1 .8-1.8 1.8-1.8s1.8.8 1.8 1.8-.8 1.8-1.8 1.8-1.8-.8-1.8-1.8zm5.9 3.4c-.4 0-.7-.3-.7-.7 0-.1.3-.6 1.1-.6.8 0 1.1.5 1.1.6 0 .4-.3.7-.7.7h-.8zm2.6-3.4c0-1 .8-1.8 1.8-1.8s1.8.8 1.8 1.8-.8 1.8-1.8 1.8-1.8-.8-1.8-1.8z" />
      </svg>
      <span>{{ t('post.shareQzone') }}</span>
    </button>

    <!-- 微信（无网页分享 API，复制文案） -->
    <button type="button" class="share-bar__btn" :title="t('post.shareWechat')" @click="copyWechat">
      <svg viewBox="0 0 24 24" width="14" height="14" fill="currentColor" aria-hidden="true">
        <path d="M9.5 4C5.9 4 3 6.5 3 9.6c0 1.8 1 3.4 2.6 4.4l-.6 1.9 2.2-1.1c.7.2 1.5.3 2.3.3h.5c-.1-.4-.1-.7-.1-1.1 0-2.9 2.7-5.3 6-5.3h.6C16.1 5.8 13.1 4 9.5 4zm-3 3.2c.5 0 .9.4.9.9s-.4.9-.9.9-.9-.4-.9-.9.4-.9.9-.9zm6 0c.5 0 .9.4.9.9s-.4.9-.9.9-.9-.4-.9-.9.4-.9.9-.9zM21 13.4c0-2.6-2.5-4.7-5.5-4.7S10 10.8 10 13.4s2.5 4.7 5.5 4.7c.6 0 1.2-.1 1.7-.2l1.7.9-.5-1.5c1-.7 1.6-1.7 1.6-2.9zm-7.5-1.2c-.4 0-.7-.3-.7-.7s.3-.7.7-.7.7.3.7.7-.3.7-.7.7zm4 0c-.4 0-.7-.3-.7-.7s.3-.7.7-.7.7.3.7.7-.3.7-.7.7z" />
      </svg>
      <span>{{ t('post.shareWechat') }}</span>
    </button>

    <!-- 邮件（原生 mailto） -->
    <button type="button" class="share-bar__btn" :title="t('post.shareMail')" @click="shareMail">
      <svg viewBox="0 0 24 24" width="14" height="14" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
        <rect x="2" y="4" width="20" height="16" rx="2" />
        <path d="m22 7-8.97 5.7a1.94 1.94 0 0 1-2.06 0L2 7" />
      </svg>
      <span>{{ t('post.shareMail') }}</span>
    </button>

    <!-- 复制成功提示 -->
    <transition name="share-toast">
      <span v-if="toast" class="share-bar__toast">{{ toast }}</span>
    </transition>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { useI18n } from 'vue-i18n'

const props = defineProps<{
  title: string
  url?: string
}>()

const { t } = useI18n()
const toast = ref('')

const shareUrl = () => props.url || (typeof window !== 'undefined' ? window.location.href : '')

function showToast(msg: string) {
  toast.value = msg
  setTimeout(() => (toast.value = ''), 2000)
}

async function copyText(text: string) {
  try {
    await navigator.clipboard.writeText(text)
    return true
  } catch {
    // 降级：textarea 复制
    try {
      const ta = document.createElement('textarea')
      ta.value = text
      ta.style.position = 'fixed'
      ta.style.opacity = '0'
      document.body.appendChild(ta)
      ta.select()
      document.execCommand('copy')
      document.body.removeChild(ta)
      return true
    } catch {
      return false
    }
  }
}

async function copyLink() {
  if (await copyText(shareUrl())) showToast(t('post.shareCopied'))
}

async function copyWechat() {
  const text = `${props.title}\n${shareUrl()}`
  if (await copyText(text)) showToast(t('post.shareCopied'))
}

function shareWeibo() {
  // 微博公开分享接口：service.weibo.com/share/share.php
  const params = new URLSearchParams({
    url: shareUrl(),
    title: props.title,
  })
  window.open(`https://service.weibo.com/share/share.php?${params.toString()}`, '_blank', 'noopener,width=640,height=520')
}

function shareQzone() {
  // QQ空间公开分享接口：sns.qzone.qq.com
  const params = new URLSearchParams({
    url: shareUrl(),
    title: props.title,
  })
  window.open(`https://sns.qzone.qq.com/cgi-bin/qzshare/cgi_qzshare_onekey?${params.toString()}`, '_blank', 'noopener,width=640,height=520')
}

function shareMail() {
  const subject = encodeURIComponent(props.title)
  const body = encodeURIComponent(`${props.title}\n${shareUrl()}`)
  window.location.href = `mailto:?subject=${subject}&body=${body}`
}
</script>

<style scoped lang="scss">
@use '@/assets/styles/_blackgold.scss' as *;

.share-bar {
  position: relative;
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 8px;
  margin-top: 24px;
  background: $bg-panel;
  border: 1px solid $border-gold-soft;
  border-radius: $radius-bg;
  padding: 14px 20px;

  &__label {
    font-size: 13px;
    color: $text-low;
    font-family: $font-mono;
    margin-right: 4px;
  }

  &__btn {
    display: inline-flex;
    align-items: center;
    gap: 5px;
    background: none;
    border: 1px solid $border-gold-soft;
    border-radius: 9999px;
    padding: 5px 12px;
    font-size: 12px;
    color: $text-mid;
    cursor: pointer;
    transition: color 0.2s, border-color 0.2s, background 0.2s, transform 0.2s;

    svg {
      color: $gold-500;
      transition: color 0.2s;
    }

    &:hover {
      color: $gold-300;
      border-color: $border-gold;
      background: rgba(227, 184, 76, 0.08);
      transform: translateY(-1px);

      svg {
        color: $gold-300;
      }
    }
  }

  &__toast {
    position: absolute;
    top: -34px;
    left: 50%;
    transform: translateX(-50%);
    background: $bg-deep;
    border: 1px solid $border-gold;
    color: $gold-300;
    font-size: 12px;
    font-family: $font-mono;
    padding: 6px 14px;
    border-radius: 6px;
    white-space: nowrap;
    z-index: 10;
  }
}

.share-toast-enter-active,
.share-toast-leave-active {
  transition: opacity 0.2s ease, transform 0.2s ease;
}

.share-toast-enter-from,
.share-toast-leave-to {
  opacity: 0;
  transform: translateX(-50%) translateY(6px);
}
</style>
