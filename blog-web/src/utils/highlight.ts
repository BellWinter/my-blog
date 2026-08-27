// ============================================================
// 代码高亮（highlight.js 按需注册）
// - 只注册常用语言，控制 bundle 体积
// - highlightCodeBlock(el)：对 <pre><code> 做高亮，幂等（已高亮跳过）
// ============================================================
import hljs from 'highlight.js/lib/core'
import java from 'highlight.js/lib/languages/java'
import sql from 'highlight.js/lib/languages/sql'
import xml from 'highlight.js/lib/languages/xml'
import bash from 'highlight.js/lib/languages/bash'
import javascript from 'highlight.js/lib/languages/javascript'
import typescript from 'highlight.js/lib/languages/typescript'
import json from 'highlight.js/lib/languages/json'
import yaml from 'highlight.js/lib/languages/yaml'
import markdown from 'highlight.js/lib/languages/markdown'
import plaintext from 'highlight.js/lib/languages/plaintext'

import 'highlight.js/styles/github-dark.css'

const languages = { java, sql, xml, bash, javascript, typescript, json, yaml, markdown, plaintext }
Object.entries(languages).forEach(([name, lang]) => {
  try {
    hljs.registerLanguage(name, lang)
  } catch {
    /* 注册失败忽略 */
  }
})

/** 高亮单个 <pre> 块（幂等：已高亮或空跳过） */
export function highlightCodeBlock(pre: HTMLElement) {
  if (pre.dataset.highlighted === 'yes') return
  const code = pre.querySelector('code')
  if (!code) return
  try {
    hljs.highlightElement(code as HTMLElement)
    pre.dataset.highlighted = 'yes'
  } catch {
    /* 高亮失败不阻断页面 */
  }
}

/** 高亮容器内所有 <pre><code> */
export function highlightAllCodeBlocks(root: HTMLElement) {
  root.querySelectorAll<HTMLElement>('pre').forEach(highlightCodeBlock)
}

export default hljs
