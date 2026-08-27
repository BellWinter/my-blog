import request from './request'

/** 星星点（坐标百分比） */
export interface StarPoint {
  x: number
  y: number
  createdAt?: string
}

/** 星星列表响应 */
export interface StarListResult {
  total: number
  stars: StarPoint[]
}

/** 点亮响应 */
export interface LightStarResult {
  x: number
  y: number
  total: number
}

/** 我的星状态 */
export interface MyStarResult {
  lighted: boolean
  my?: StarPoint
}

/** 星星列表（Redis 缓存 1 小时） */
export function getStars() {
  return request.get<any, StarListResult>('/stars')
}

/** 点亮一颗星（每 IP 一次） */
export function lightStar() {
  return request.post<any, LightStarResult>('/stars/light')
}

/** 我的星（是否已点亮 + 坐标） */
export function getMyStar() {
  return request.get<any, MyStarResult>('/stars/my')
}
