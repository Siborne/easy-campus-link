import { http } from './http'

export interface PageResult<T> {
  records: T[]
  total: number
  page: number
  size: number
}

export interface Task {
  id: number
  taskType: 'NEED' | 'OFFER'
  title: string
  status: string
  rewardPoints: number
  publisherId: number
  createdAt: string
}

export interface AdminUser {
  id: number
  account: string
  nickname: string
  certificationStatus: string
  status: string
  ratingAvg: number
  completedCount: number
  createdAt: string
}

export interface Certification {
  id: number
  userId: number
  schoolId: number
  studentNo: string
  realName: string
  className: string
  evidenceUrl?: string
  status: string
  createdAt: string
}

export interface Report {
  id: number
  reporterId: number
  targetType: string
  targetId: number
  reason: string
  status: string
  createdAt: string
}

export interface Announcement {
  id: number
  schoolId?: number
  title: string
  content: string
  status: string
  publishedAt?: string
}

export interface School {
  id: number
  name: string
  city?: string
  address?: string
  logoUrl?: string
  status: string
  maxTaskDays: number
  autoCertification: boolean
}

export interface Category {
  id: number
  schoolId?: number
  parentId?: number
  name: string
  taskType: string
  sortNo: number
  enabled: boolean
}

export interface SystemConfig {
  configKey: string
  configValue: string
  description?: string
  updatedAt?: string
}

export interface RankingRow {
  userId: number
  nickname: string
  avatarUrl?: string
  score: number
  reviewCount?: number
}

export interface AuditLog {
  id: number
  actorId?: number
  action: string
  targetType?: string
  targetId?: number
  createdAt: string
}

export interface DashboardMetrics {
  trend: { day: string; total: number }[]
  statusDistribution: { status: string; total: number }[]
  typeDistribution: { taskType: string; total: number }[]
  completionRate: number
}

export const adminApi = {
  captcha: (key: string) =>
    http.get<never, { key: string; image: string }>('/admin/auth/captcha', { params: { key } }),
  login: (payload: { account: string; password: string; captchaKey: string; captchaCode: string }) =>
    http.post<never, { token: string; user: unknown }>('/admin/auth/login', payload),
  dashboard: () => http.get<never, Record<string, number>>('/admin/dashboard'),
  dashboardMetrics: (schoolId?: number) =>
    http.get<never, DashboardMetrics>('/admin/dashboard/metrics', { params: { schoolId } }),
  users: (params: Record<string, unknown>) =>
    http.get<never, PageResult<AdminUser>>('/admin/users', { params }),
  disableUser: (id: number) => http.post(`/admin/users/${id}/disable`),
  tasks: (params: Record<string, unknown>) =>
    http.get<never, PageResult<Task>>('/admin/tasks', { params }),
  closeTask: (id: number) => http.post(`/admin/tasks/${id}/close`),
  certifications: (params: Record<string, unknown>) =>
    http.get<never, PageResult<Certification>>('/admin/certifications', { params }),
  reviewCertification: (id: number, approved: boolean, note: string) =>
    http.post(`/admin/certifications/${id}/review`, { approved, note }),
  reports: (status?: string) =>
    http.get<never, Report[]>('/admin/reports', { params: { status } }),
  handleReport: (id: number, result: string) =>
    http.post(`/admin/reports/${id}/handle`, { result }),
  announcements: (schoolId?: number) =>
    http.get<never, Announcement[]>('/admin/announcements', { params: { schoolId } }),
  createAnnouncement: (payload: { title: string; content: string; schoolId?: number }) =>
    http.post<never, Announcement>('/admin/announcements', payload),
  enableUser: (id: number) => http.post(`/admin/users/${id}/enable`),
  userPoints: (id: number) => http.get<never, any>(`/admin/users/${id}/points`),
  userLedger: (id: number) => http.get<never, any[]>(`/admin/users/${id}/points/ledger`),
  adjustPoints: (id: number, amount: number, note: string) =>
    http.post(`/admin/users/${id}/points/adjust`, { amount, note }),
  userRoles: (id: number) => http.get<never, string[]>(`/admin/users/${id}/roles`),
  assignRole: (id: number, roleCode: string) =>
    http.post(`/admin/users/${id}/roles`, { roleCode }),
  schools: () => http.get<never, School[]>('/admin/schools'),
  createSchool: (payload: Partial<School>) => http.post<never, School>('/admin/schools', payload),
  updateSchool: (id: number, payload: Partial<School>) =>
    http.patch<never, School>(`/admin/schools/${id}`, payload),
  categories: (params?: Record<string, unknown>) =>
    http.get<never, Category[]>('/admin/categories', { params }),
  createCategory: (payload: Partial<Category>) => http.post<never, Category>('/admin/categories', payload),
  updateCategory: (id: number, payload: Partial<Category>) =>
    http.patch<never, Category>(`/admin/categories/${id}`, payload),
  deleteCategory: (id: number) => http.delete(`/admin/categories/${id}`),
  configs: () => http.get<never, SystemConfig[]>('/admin/configs'),
  updateConfig: (key: string, value: string, description?: string) =>
    http.put<never, SystemConfig>(`/admin/configs/${key}`, { value, description }),
  rankings: (dimension: string, period = 'ALL', schoolId?: number) =>
    http.get<never, RankingRow[]>(`/admin/rankings/${dimension}`, {
      params: { period, schoolId, limit: 50 }
    }),
  auditLogs: (params: Record<string, unknown>) =>
    http.get<never, PageResult<AuditLog>>('/admin/audit-logs', { params }),
  comments: (taskId: number) => http.get<never, any[]>('/admin/comments', { params: { taskId } }),
  deleteComment: (id: number) => http.delete(`/admin/comments/${id}`)
}
