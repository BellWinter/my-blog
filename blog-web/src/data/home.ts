// ============================================================
// 主页(home)模块 静态展示数据（仅供展示，不调用任何接口）
// 后续接入后端时：删除本文件或改为从 src/api/home.ts 请求获取，
// 组件结构保持不变。
//
// 多语言约定：所有用户可见文案字段提供 _zh / _en 双语，
// 组件内根据当前 i18n locale 取用（英文模式取 _en，否则取 _zh）。
// ============================================================

export interface IdentityTag {
  id: number
  labelZh: string
  labelEn: string
}

export interface PassionItem {
  id: number
  icon: string
  nameZh: string
  nameEn: string
}

export interface ConnectDetailRow {
  keyZh: string
  keyEn: string
  value: string
  /** 可选：该行是否可点击（如 GitHub 链接） */
  href?: string
}

export interface ConnectItem {
  id: number
  /** 图标 key：wechat / qq / email / github，组件内映射为 SVG 或图片 */
  icon: string
  nameZh: string
  nameEn: string
  /** 弹窗标题（双语） */
  popTitleZh: string
  popTitleEn: string
  /** 弹窗内容行（双语 key + 值） */
  rows: ConnectDetailRow[]
}

export const homeIdentityTags: IdentityTag[] = [
  { id: 1, labelZh: '长期主义者', labelEn: 'Long-termist' },
  { id: 2, labelZh: '自动化优先', labelEn: 'Automation First' },
  { id: 3, labelZh: '视觉逻辑控', labelEn: 'Visual Logic' },
  { id: 4, labelZh: '代码诚实者', labelEn: 'Code Honest' },
  { id: 5, labelZh: '效率工程', labelEn: 'Efficiency Engineer' },
  { id: 6, labelZh: 'LLM 深度玩家', labelEn: 'LLM Power User' },
]

export const homePassions: PassionItem[] = [
  { id: 1, icon: '♪', nameZh: '音乐', nameEn: 'Music' },
  { id: 2, icon: '⌘', nameZh: '电竞', nameEn: 'Esports' },
  { id: 3, icon: '✈', nameZh: '旅行', nameEn: 'Travel' },
  { id: 4, icon: '◆', nameZh: '运动', nameEn: 'Sports' },
]

export const homeConnects: ConnectItem[] = [
  {
    id: 1,
    icon: 'wechat',
    nameZh: '微信',
    nameEn: 'WeChat',
    popTitleZh: '微信 / WECHAT',
    popTitleEn: 'WECHAT',
    rows: [
      { keyZh: '微信号', keyEn: 'ID', value: 'WinterFcc' },
      { keyZh: '备注', keyEn: 'Note', value: '注明来意' },
    ],
  },
  {
    id: 2,
    icon: 'qq',
    nameZh: 'QQ',
    nameEn: 'QQ',
    popTitleZh: 'QQ',
    popTitleEn: 'QQ',
    rows: [
      { keyZh: 'QQ号', keyEn: 'Number', value: '1213861557' },
      { keyZh: '昵称', keyEn: 'Nickname', value: 'Winter' },
    ],
  },
  {
    id: 3,
    icon: 'email',
    nameZh: '邮箱',
    nameEn: 'Email',
    popTitleZh: '邮箱 / EMAIL',
    popTitleEn: 'EMAIL',
    rows: [
      { keyZh: '地址', keyEn: 'Address', value: '1213861557@qq.com', href: 'mailto:1213861557@qq.com' },
    ],
  },
  {
    id: 4,
    icon: 'github',
    nameZh: 'GitHub',
    nameEn: 'GitHub',
    popTitleZh: 'GITHUB',
    popTitleEn: 'GITHUB',
    rows: [
      { keyZh: '账号', keyEn: 'Account', value: 'BellWinter', href: 'https://github.com/BellWinter' },
      { keyZh: '主页', keyEn: 'Profile', value: 'github.com/BellWinter', href: 'https://github.com/BellWinter' },
    ],
  },
]
