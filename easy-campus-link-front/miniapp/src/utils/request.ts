import { useAuthStore } from '@/stores/auth'

export const BASE_URL = import.meta.env.VITE_API_BASE || '/api/v1'

export interface ApiResponse<T> {
  code: number
  message: string
  data: T
}

export function request<T>(options: UniApp.RequestOptions): Promise<T> {
  const auth = useAuthStore()
  return new Promise((resolve, reject) => {
    uni.request({
      ...options,
      url: BASE_URL + options.url,
      header: {
        'Content-Type': 'application/json',
        ...(auth.token ? { Authorization: `Bearer ${auth.token}` } : {}),
        ...(options.header || {})
      },
      success: (response) => {
        const body = response.data as ApiResponse<T>
        if (response.statusCode >= 200 && response.statusCode < 300 && body.code === 0) {
          resolve(body.data)
          return
        }
        if (response.statusCode === 401) {
          auth.clear()
          uni.reLaunch({ url: '/pages/login/index' })
        }
        uni.showToast({ title: body?.message || '请求失败', icon: 'none' })
        reject(body)
      },
      fail: (error) => {
        uni.showToast({ title: '网络异常', icon: 'none' })
        reject(error)
      }
    })
  })
}

export const get = <T>(url: string, data?: unknown) =>
  request<T>({ url, method: 'GET', data })

export const post = <T>(url: string, data?: unknown) =>
  request<T>({ url, method: 'POST', data })

export const patch = <T>(url: string, data?: unknown) =>
  request<T>({ url, method: 'PATCH', data })

export const del = <T>(url: string, data?: unknown) =>
  request<T>({ url, method: 'DELETE', data })
