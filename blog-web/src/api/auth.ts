import request from './request'
import type { LoginUser } from '@/stores/user'

/** 登录响应 */
export interface LoginResponse {
  token: string
  tokenType: string
  expiresIn: number
  user: LoginUser & { isNewUser?: boolean }
}

/** 兼容旧用户名访客登录，不再由当前登录页使用。 */
export function visitorLogin(username: string) {
  return request.post<any, LoginResponse>('/auth/visitor/login', { username })
}

/** 匿名进入博客：每次成功创建会话计一次访问。 */
export function anonymousEnter() {
  return request.post<any, LoginResponse>('/auth/visitor/enter')
}

/** 管理员登录（用户名 + 密码） */
export function adminLogin(username: string, password: string) {
  return request.post<any, LoginResponse>('/auth/admin/login', { username, password })
}

/** 登出 */
export function logout() {
  return request.post<any, void>('/auth/logout')
}

/** 当前登录人信息 */
export function getMe() {
  return request.get<any, LoginUser>('/auth/me')
}
