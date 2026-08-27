import request from './request'

/** 留言词（后端词库下发） */
export interface GuestbookWord {
  id: number
  wordZh: string
  wordEn: string
  sortOrder: number
  active: number
}

/** 留言记录 */
export interface GuestbookMessageItem {
  id: number
  alias: string
  content: string
  createdAt: string
}

/** 分页结果（与后端 PageResult 对齐） */
export interface PageResult<T> {
  records: T[]
  total: number
  page: number
  size: number
  pages: number
}

/** 我的发布状态 */
export interface GuestbookStatus {
  canPost: boolean
  remainSeconds: number
}

/** 留言列表（倒序） */
export function getGuestbookMessages(page = 1, size = 20) {
  return request.get<any, PageResult<GuestbookMessageItem>>('/guestbook/messages', { params: { page, size } })
}

/** 词库 */
export function getGuestbookWords() {
  return request.get<any, GuestbookWord[]>('/guestbook/words')
}

/** 发布留言（wordIds 为词库词 id 数组） */
export function postGuestbookMessage(wordIds: number[]) {
  return request.post<any, GuestbookMessageItem>('/guestbook/messages', { wordIds })
}

/** 我的发布状态 */
export function getGuestbookStatus() {
  return request.get<any, GuestbookStatus>('/guestbook/my-status')
}
