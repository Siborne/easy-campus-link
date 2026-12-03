import { del, get, patch, post } from '@/utils/request'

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
  content: string
  rewardPoints: number
  status: string
  durationType: string
  expiresAt: string
  publisherId: number
  acceptedUserId?: number
  pointsFrozen?: boolean
  categoryId: number
  viewCount: number
  createdAt: string
}

export interface Application {
  id: number
  taskId: number
  applicantId: number
  applicantNickname?: string
  certificationStatus?: string
  message: string
  status: string
  createdAt: string
}

export interface Category {
  id: number
  parentId?: number
  name: string
  taskType: string
}

export interface Conversation {
  id: number
  userLowId: number
  userHighId: number
  lastMessageAt?: string
  lowUnread: number
  highUnread: number
}

export interface Message {
  id: number
  conversationId: number
  senderId: number
  receiverId: number
  content: string
  createdAt: string
}

export const authApi = {
  login: (account: string, password: string) =>
    post<{ token: string; user: any }>('/app/auth/login', { account, password }),
  register: (account: string, nickname: string, password: string, schoolId = 1) =>
    post<{ token: string; user: any }>('/app/auth/register', { account, nickname, password, schoolId }),
  wechat: (code: string, nickname?: string, schoolId = 1) =>
    post<{ token: string; user: any }>('/app/auth/wechat', { code, nickname, schoolId })
}

export const taskApi = {
  hall: (params: Record<string, unknown>) =>
    get<PageResult<Task>>('/app/tasks', params),
  detail: (id: number) => get<Task>(`/app/tasks/${id}`),
  create: (payload: Record<string, unknown>) => post<Task>('/app/tasks', payload),
  apply: (id: number, message: string) =>
    post<Application>(`/app/tasks/${id}/applications`, { message }),
  applications: (id: number) => get<Application[]>(`/app/tasks/${id}/applications`),
  accept: (taskId: number, applicationId: number) =>
    post<Task>(`/app/tasks/${taskId}/applications/${applicationId}/accept`),
  start: (id: number) => post<Task>(`/app/tasks/${id}/start`),
  submit: (id: number) => post<Task>(`/app/tasks/${id}/submit`),
  confirm: (id: number) => post<Task>(`/app/tasks/${id}/confirm`),
  cancel: (id: number, reason: string) =>
    post<Task>(`/app/tasks/${id}/cancel`, { reason }),
  review: (id: number, score: number, content: string) =>
    post(`/app/tasks/${id}/reviews`, { score, content }),
  update: (id: number, payload: Record<string, unknown>) =>
    patch<Task>(`/app/tasks/${id}`, payload),
  remove: (id: number) => del<void>(`/app/tasks/${id}`),
  mine: (taskType: 'NEED' | 'OFFER', page = 1, size = 20) =>
    get<PageResult<Task>>('/app/tasks/mine/published', { taskType, page, size }),
  helping: (page = 1, size = 20) =>
    get<PageResult<Task>>('/app/tasks/mine/helping', { page, size }),
  myApplications: () => get<Application[]>('/app/tasks/mine/applications'),
  comments: (id: number) => get<any[]>(`/app/tasks/${id}/comments`),
  addComment: (id: number, content: string) =>
    post<any>(`/app/tasks/${id}/comments`, { content }),
  images: (id: number) => get<any[]>(`/app/tasks/${id}/images`)
}

export const metaApi = {
  schools: () => get<any[]>('/app/schools'),
  categories: (schoolId: number, taskType: string) =>
    get<Category[]>('/app/categories', { schoolId, taskType }),
  rankings: (dimension: string, period = 'ALL', schoolId = 1) =>
    get<any[]>(`/app/rankings/${dimension}`, { period, schoolId, limit: 20 }),
  announcements: (schoolId = 1) => get<any[]>('/app/announcements', { schoolId })
}

export const userApi = {
  me: () => get<any>('/app/users/me'),
  update: (payload: Record<string, unknown>) => patch<any>('/app/users/me', payload),
  points: () => get<any>('/app/users/me/points'),
  ledger: () => get<any[]>('/app/users/me/points/ledger'),
  certification: (payload: Record<string, unknown>) =>
    post('/app/users/me/certification', payload),
  myCertification: () => get<any>('/app/users/me/certification')
}

export const messageApi = {
  conversations: () => get<Conversation[]>('/app/messages/conversations'),
  open: (peerId: number) => post<Conversation>('/app/messages/conversations', { peerId }),
  messages: (id: number) => get<Message[]>(`/app/messages/conversations/${id}`),
  send: (receiverId: number, content: string, imageUrls: string[] = []) =>
    post<Message>('/app/messages', { receiverId, content, imageUrls }),
  read: (id: number) => post(`/app/messages/conversations/${id}/read`)
}

export const notificationApi = {
  list: () => get<any[]>('/app/notifications'),
  unread: () => get<number>('/app/notifications/unread-count'),
  read: (id: number) => post(`/app/notifications/${id}/read`)
}
