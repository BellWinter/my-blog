<template>
  <div>
    <div class="admin-page-head">
      <div>
        <h2>{{ isNew ? '新建文章' : '编辑文章' }}</h2>
        <p>正文以纯文本方式编辑：编辑时自动还原为文字，保存时自动转换为排版；粘贴已有 HTML 则原样保留</p>
      </div>
      <div>
        <el-button @click="$router.push('/admin/posts')">返回</el-button>
        <el-button :loading="saving" @click="save(true)">保存并继续编辑</el-button>
        <el-button type="primary" :loading="saving" @click="save(false)">保存</el-button>
      </div>
    </div>
    <div class="editor-grid" v-loading="loading">
      <section class="editor-main">
        <div class="admin-panel pad">
          <el-alert
            type="info"
            :closable="false"
            show-icon
            title="纯文本语法速查"
            description="空行分段 → 段落；# 一级标题 / ## 二级 / ### 三级；- 无序列表；1. 有序列表；> 引用；``` 代码块（支持行内 `代码`）。"
            style="margin-bottom: 16px"
          />
          <el-form label-position="top">
            <el-form-item label="标题">
              <el-input v-model="form.title" size="large" />
            </el-form-item>
            <el-form-item label="Slug">
              <el-input v-model="form.slug" />
            </el-form-item>
            <el-form-item label="摘要">
              <el-input v-model="form.excerpt" type="textarea" :rows="3" />
            </el-form-item>
            <el-form-item label="正文内容">
              <el-input v-model="form.content" type="textarea" :rows="22" placeholder="直接输入文章内容：空行分段、# 标题、- 列表、> 引用、``` 代码块…" />
            </el-form-item>
          </el-form>
        </div>
      </section>
      <aside class="editor-side">
        <div class="admin-panel pad">
          <el-form label-position="top">
            <el-form-item label="状态">
              <el-select v-model="form.status" style="width: 100%">
                <el-option label="草稿" value="draft" />
                <el-option label="已发布" value="published" />
                <el-option label="已归档" value="archived" />
              </el-select>
            </el-form-item>
            <el-form-item label="分类">
              <el-select v-model="form.categoryId" clearable style="width: 100%">
                <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
              </el-select>
            </el-form-item>
            <el-form-item label="标签">
              <el-select v-model="form.tagIds" multiple style="width: 100%">
                <el-option v-for="t in tags" :key="t.id" :label="t.name" :value="t.id" />
              </el-select>
            </el-form-item>
            <el-form-item label="封面图 URL">
              <el-input v-model="form.coverImage" />
            </el-form-item>
            <el-form-item>
              <el-checkbox v-model="featured">精选文章</el-checkbox>
            </el-form-item>
          </el-form>
        </div>
      </aside>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { createPost, getAdminCategories, getAdminPost, getAdminTags, updatePost, type PostForm } from '@/api/admin'

const route = useRoute()
const router = useRouter()
const loading = ref(false)
const saving = ref(false)
const categories = ref<any[]>([])
const tags = ref<any[]>([])
// 新建页路由是静态路由 posts/new（无 :id 参数），params.id 为 undefined，
// 必须用「路由名 === AdminPostNew」或「path 以 /new 结尾」判断，
// 否则 isNew 永远为 false，会把 undefined 转成 NaN 请求 /admin/posts/NaN 导致「参数类型错误: id」
const isNew = computed(() => route.name === 'AdminPostNew' || route.path.endsWith('/new') || route.params.id === 'new')

const form = reactive<PostForm>({
  title: '',
  slug: '',
  excerpt: '',
  content: '',
  coverImage: '',
  status: 'draft',
  categoryId: null,
  isFeatured: 0,
  tagIds: [],
})

const featured = computed({
  get: () => form.isFeatured === 1,
  set: (v: boolean) => (form.isFeatured = v ? 1 : 0),
})

onMounted(async () => {
  loading.value = true
  try {
    ;[categories.value, tags.value] = await Promise.all([getAdminCategories(), getAdminTags()])
    if (!isNew.value) {
      const idNum = Number(route.params.id)
      // 防御：id 不是合法正整数时按新建处理，绝不请求 /posts/NaN
      if (!Number.isInteger(idNum) || idNum <= 0) {
        return
      }
      const post = await getAdminPost(idNum)
      // 编辑时把数据库里的 HTML 反转换回纯文本，让用户只看到干净的文字
      if (post.content && looksLikeHtml(post.content)) {
        post.content = htmlToText(post.content)
      }
      Object.assign(form, post)
    }
  } finally {
    loading.value = false
  }
})

/** 转义 HTML 特殊字符，避免纯文本中的 < > & 破坏结构 */
function escapeHtml(s: string): string {
  return s
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
}

/** 行内 `code` 转为 <code>（输入已转义，安全） */
function inlineCode(s: string): string {
  return s.replace(/`([^`]+)`/g, (_, c: string) => `<code>${c}</code>`)
}

/**
 * 检测内容是否已是 HTML——旧文章/粘贴 HTML 原样保留
 * 判据：行首（trim 后）出现块级闭合标签，如 <h1>、<p>、<div> 开头的行。
 * 纯文本里提到 <template>、</svg>、<div> 等字面量不误判，正常转义转换
 */
function looksLikeHtml(text: string): boolean {
  return /^\s*<\/?(h[1-6]|p|div|ul|ol|li|blockquote|pre|table|section|article|img|br)\b/i.test(text)
}

/**
 * HTML → 纯文本 反转换（textToHtml 的逆操作）
 * 编辑已有文章时把数据库里的 HTML 还原成纯文本，让用户只看到干净的文字
 * 使用 DOMParser 解析，标签结构天然正确：
 * - <h1>~</h1> → # 标题（1-6 级对应 1-6 个 #）
 * - <ul><li> → - 列表；<ol><li> → 1. 列表（带序号）
 * - <blockquote> → > 引用
 * - <pre><code> → ``` 代码块；行内 <code> → `code`
 * - <p>/<br/> → 换行分段；img/链接等保留 alt/text；实体自动还原
 */
function htmlToText(html: string): string {
  const doc = new DOMParser().parseFromString(html, 'text/html')
  const out: string[] = []

  const walk = (node: Node): string => {
    const parts: string[] = []
    node.childNodes.forEach((child) => {
      if (child.nodeType === Node.TEXT_NODE) {
        parts.push(child.textContent ?? '')
        return
      }
      if (child.nodeType !== Node.ELEMENT_NODE) return
      const el = child as HTMLElement
      const tag = el.tagName.toLowerCase()
      if (tag === 'pre') {
        // 代码块整体保留原样，内容不解析
        const code = el.textContent ?? ''
        parts.push(`\n\`\`\`\n${code.replace(/^\n|\n$/g, '')}\n\`\`\`\n`)
        return
      }
      if (tag === 'code') {
        parts.push(`\`${el.textContent ?? ''}\``)
        return
      }
      const inner = walk(el)
      if (tag === 'h1' || tag === 'h2' || tag === 'h3' || tag === 'h4' || tag === 'h5' || tag === 'h6') {
        parts.push(`\n${'#'.repeat(Number(tag[1]))} ${inner.trim()}\n`)
      } else if (tag === 'ul' || tag === 'ol') {
        // 列表项递归：按 ul/ol 决定前缀
        const items: string[] = []
        el.querySelectorAll(':scope > li').forEach((li, idx) => {
          const liText = walk(li).trim()
          items.push(tag === 'ol' ? `${idx + 1}. ${liText}` : `- ${liText}`)
        })
        parts.push(`\n${items.join('\n')}\n`)
      } else if (tag === 'blockquote') {
        parts.push(`\n> ${inner.trim().replace(/\n/g, '\n> ')}\n`)
      } else if (tag === 'br') {
        parts.push('\n')
      } else if (tag === 'p' || tag === 'div' || tag === 'section' || tag === 'article' || tag === 'li') {
        parts.push(`\n${inner.trim()}\n`)
      } else if (tag === 'img') {
        parts.push((el.getAttribute('alt') ?? '').trim())
      } else {
        // a/strong/em 等行内元素：保留内部文字
        parts.push(inner)
      }
    })
    return parts.join('')
  }

  const text = walk(doc.body).replace(/\n{3,}/g, '\n\n').trim()
  return text
}

/**
 * 纯文本 → HTML 转换（方案 A）
 * - 空行分段 → <p>（段落内普通换行 → <br/>）
 * - # / ## / ### → h1 / h2 / h3
 * - - 或 * 开头 → <ul>；1. 开头 → <ol>
 * - > 开头 → <blockquote>
 * - ``` 包裹 → <pre><code>
 */
function textToHtml(text: string): string {
  const lines = text.replace(/\r\n/g, '\n').split('\n')
  const blocks: string[] = []
  let paragraph: string[] = []
  let listType: 'ul' | 'ol' | null = null
  let listItems: string[] = []
  let inCode = false
  let codeLines: string[] = []

  const flushParagraph = () => {
    if (paragraph.length) {
      blocks.push(`<p>${inlineCode(paragraph.map(escapeHtml).join('<br/>'))}</p>`)
      paragraph = []
    }
  }
  const flushList = () => {
    if (listType && listItems.length) {
      blocks.push(`<${listType}>${listItems.map((i) => `<li>${i}</li>`).join('')}</${listType}>`)
    }
    listType = null
    listItems = []
  }

  for (const raw of lines) {
    const line = raw.trimEnd()
    const trimmed = line.trim()

    // 代码块开关
    if (trimmed.startsWith('```')) {
      if (inCode) {
        blocks.push(`<pre><code>${escapeHtml(codeLines.join('\n'))}</code></pre>`)
        codeLines = []
        inCode = false
      } else {
        flushParagraph()
        flushList()
        inCode = true
      }
      continue
    }
    if (inCode) {
      codeLines.push(line)
      continue
    }

    // 标题
    const heading = trimmed.match(/^(#{1,6})\s+(.*)$/)
    if (heading) {
      flushParagraph()
      flushList()
      const level = heading[1].length
      blocks.push(`<h${level}>${inlineCode(escapeHtml(heading[2]))}</h${level}>`)
      continue
    }

    // 引用
    const quote = trimmed.match(/^>\s?(.*)$/)
    if (quote) {
      flushParagraph()
      flushList()
      blocks.push(`<blockquote>${inlineCode(escapeHtml(quote[1]))}</blockquote>`)
      continue
    }

    // 无序 / 有序列表
    const ulItem = trimmed.match(/^[-*]\s+(.*)$/)
    const olItem = trimmed.match(/^\d+\.\s+(.*)$/)
    if (ulItem || olItem) {
      flushParagraph()
      const type: 'ul' | 'ol' = ulItem ? 'ul' : 'ol'
      if (listType !== type) {
        flushList()
        listType = type
      }
      listItems.push(inlineCode(escapeHtml((ulItem ? ulItem[1] : olItem![1]).trim())))
      continue
    }

    // 空行 → 分段
    if (!trimmed) {
      flushParagraph()
      flushList()
      continue
    }

    flushList()
    paragraph.push(trimmed)
  }

  if (inCode) blocks.push(`<pre><code>${escapeHtml(codeLines.join('\n'))}</code></pre>`)
  flushParagraph()
  flushList()
  return blocks.join('\n')
}

async function save(continueEditing = false) {
  if (!form.title.trim() || !form.slug.trim() || !form.content.trim()) {
    ElMessage.warning('标题、Slug 和正文不能为空')
    return
  }
  const payload: PostForm = {
    ...form,
    content: looksLikeHtml(form.content) ? form.content.trim() : textToHtml(form.content),
  }
  saving.value = true
  try {
    if (isNew.value) {
      const result = await createPost(payload)
      ElMessage.success('文章已创建')
      if (continueEditing) {
        // 新建后留在编辑页（URL 同步为新文章 id，后续保存走更新分支）
        router.replace(`/admin/posts/${result.id}`)
      } else {
        router.replace('/admin/posts')
      }
    } else {
      const idNum = Number(route.params.id)
      if (!Number.isInteger(idNum) || idNum <= 0) {
        ElMessage.error('文章 ID 无效，请返回列表重试')
        return
      }
      await updatePost(idNum, payload)
      ElMessage.success('文章已保存')
      // 「保存并继续编辑」= 留在当前页；普通保存 = 回列表
      if (!continueEditing) {
        router.replace('/admin/posts')
      }
    }
  } finally {
    saving.value = false
  }
}
</script>
