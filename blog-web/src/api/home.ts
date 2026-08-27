// ============================================================
// 主页(home)模块 后端接口契约（仅类型定义与 API 占位层）
// 重要：本文件只定义请求函数，组件层不主动调用（空态演示）。
// 后续每个模块完善时，按需在此文件补充实现并接入。
// ============================================================

/**
 * 极客画像标签
 * 对应后端：GET /api/home/identity
 */
export interface IdentityTag {
  id: number
  label: string
  category: string
  weight: number
}

/**
 * 热爱分类
 * 对应后端：GET /api/home/passion
 */
export interface PassionItem {
  id: number
  name: string
  icon: string
  description: string
}

/**
 * 足迹打卡
 * 对应后端：GET /api/home/footprints  POST /api/home/footprints
 */
export interface FootprintItem {
  id: number
  latitude: number
  longitude: number
  location: string
  note: string
  createdAt: string
}

/**
 * 时空留言
 * 对应后端：GET /api/home/guestbook  POST /api/home/guestbook
 */
export interface GuestbookItem {
  id: number
  nickname: string
  content: string
  createdAt: string
}

/**
 * 连接矩阵
 * 对应后端：GET /api/home/connect
 */
export interface ConnectItem {
  id: number
  name: string
  type: string
  value: string
  qrcode?: string
}

/**
 * 主页统计
 * 对应后端：GET /api/home/stats
 */
export interface HomeStats {
  uptimeDays: number
  visitors: number
  posts: number
  stars: number
}
