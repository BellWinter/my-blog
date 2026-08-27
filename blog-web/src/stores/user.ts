import { defineStore } from 'pinia'

/** 登录用户信息（访客与管理员共用结构） */
export interface LoginUser {
  id: number
  username: string
  nickname?: string
  role?: string
  type: 'admin' | 'visitor' | 'anonymous'
  visitCount?: number
  lastLoginAt?: string
}

const LEGACY_TOKEN_KEY = 'blog_token'
const LEGACY_USER_KEY = 'blog_user'
const ADMIN_TOKEN_KEY = 'blog_admin_token'
const ADMIN_USER_KEY = 'blog_admin_user'
const VISITOR_TOKEN_KEY = 'blog_visitor_token'
const VISITOR_USER_KEY = 'blog_visitor_user'

type PersistedSession = {
  token: string
  user: LoginUser | null
}

function parseUser(raw: string | null): LoginUser | null {
  if (!raw) return null

  try {
    return JSON.parse(raw) as LoginUser
  } catch {
    return null
  }
}

function loadSession(): PersistedSession {
  const visitorToken = sessionStorage.getItem(VISITOR_TOKEN_KEY) || ''
  const visitorUser = parseUser(sessionStorage.getItem(VISITOR_USER_KEY))
  if (visitorToken && (visitorUser?.type === 'visitor' || visitorUser?.type === 'anonymous')) {
    return { token: visitorToken, user: visitorUser }
  }

  const adminToken = localStorage.getItem(ADMIN_TOKEN_KEY) || ''
  const adminUser = parseUser(localStorage.getItem(ADMIN_USER_KEY))
  if (adminToken && adminUser?.type === 'admin') {
    return { token: adminToken, user: adminUser }
  }

  // 兼容旧版本：只迁移旧的管理员状态，旧访客状态不再持久化。
  const legacyToken = localStorage.getItem(LEGACY_TOKEN_KEY) || ''
  const legacyUser = parseUser(localStorage.getItem(LEGACY_USER_KEY))
  localStorage.removeItem(LEGACY_TOKEN_KEY)
  localStorage.removeItem(LEGACY_USER_KEY)

  if (legacyToken && legacyUser?.type === 'admin') {
    localStorage.setItem(ADMIN_TOKEN_KEY, legacyToken)
    localStorage.setItem(ADMIN_USER_KEY, JSON.stringify(legacyUser))
    return { token: legacyToken, user: legacyUser }
  }

  return { token: '', user: null }
}

function isVisitor(user: LoginUser | null): boolean {
  return user?.type === 'visitor' || user?.type === 'anonymous'
}

export const useUserStore = defineStore('user', {
  state: () => loadSession(),

  getters: {
    isLoggedIn: (state) => !!state.token && !!state.user,
    isAdmin: (state) => !!state.token && state.user?.type === 'admin',
  },

  actions: {
    /** 登录成功：访客只保存当前会话，管理员保留持久登录。 */
    setLogin(token: string, user: LoginUser) {
      this.token = token
      this.user = user

      if (isVisitor(user)) {
        sessionStorage.setItem(VISITOR_TOKEN_KEY, token)
        sessionStorage.setItem(VISITOR_USER_KEY, JSON.stringify(user))
      } else {
        localStorage.setItem(ADMIN_TOKEN_KEY, token)
        localStorage.setItem(ADMIN_USER_KEY, JSON.stringify(user))
      }

      localStorage.removeItem(LEGACY_TOKEN_KEY)
      localStorage.removeItem(LEGACY_USER_KEY)
    },

    /** 更新用户信息（如 /api/auth/me 刷新） */
    setUser(user: LoginUser) {
      this.user = user
      const storage = isVisitor(user) ? sessionStorage : localStorage
      const userKey = isVisitor(user) ? VISITOR_USER_KEY : ADMIN_USER_KEY
      storage.setItem(userKey, JSON.stringify(user))
    },

    /** 登出：清空当前会话，不影响另一种身份的独立存储。 */
    logout() {
      const currentUser = this.user
      this.token = ''
      this.user = null

      if (isVisitor(currentUser)) {
        sessionStorage.removeItem(VISITOR_TOKEN_KEY)
        sessionStorage.removeItem(VISITOR_USER_KEY)
      } else {
        localStorage.removeItem(ADMIN_TOKEN_KEY)
        localStorage.removeItem(ADMIN_USER_KEY)
      }

      localStorage.removeItem(LEGACY_TOKEN_KEY)
      localStorage.removeItem(LEGACY_USER_KEY)
    },
  },
})
