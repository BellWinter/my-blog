import axios from 'axios'
import type { AxiosInstance, InternalAxiosRequestConfig, AxiosResponse } from 'axios'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'
import router from '@/router'

/** 后端统一响应体 */
export interface Result<T = any> {
  code: number
  message: string
  data: T
}

/** 分页响应 */
export interface PageResult<T = any> {
  records: T[]
  total: number
  page: number
  size: number
  pages: number
}

const request: AxiosInstance = axios.create({
  baseURL: '/api',
  timeout: 15000,
})

// 请求拦截器：注入 JWT
request.interceptors.request.use((config: InternalAxiosRequestConfig) => {
  const userStore = useUserStore()
  if (userStore.token) {
    config.headers.Authorization = `Bearer ${userStore.token}`
  }
  return config
})

// 响应拦截器：拆包 Result，统一错误处理
request.interceptors.response.use(
  (response: AxiosResponse<Result>) => {
    const res = response.data
    if (res.code === 200) {
      return res.data
    }
    ElMessage.error(res.message || '请求失败')
    return Promise.reject(new Error(res.message || '请求失败'))
  },
  (error) => {
    const status = error.response?.status
    const message = error.response?.data?.message || error.message || '网络异常'

    if (status === 401) {
      const userStore = useUserStore()
      userStore.logout()
      // 根据当前路径跳到对应登录页
      const isAdminPage = router.currentRoute.value.path.startsWith('/admin')
      router.push({ path: isAdminPage ? '/admin/login' : '/login' })
    } else if (status === 403) {
      ElMessage.error('没有权限执行该操作')
    } else if (status === 429) {
      ElMessage.warning('操作太频繁，请稍后再试')
    } else {
      ElMessage.error(message)
    }
    return Promise.reject(error)
  },
)

export default request
