import { defineStore } from 'pinia'
import { ref } from 'vue'

interface UserSummary {
  id: number
  nickname: string
  avatarUrl?: string
  certificationStatus: string
  schoolId?: number
  role: string
}

export const useAuthStore = defineStore('auth', () => {
  const token = ref('')
  const user = ref<UserSummary | null>(null)

  const restore = () => {
    token.value = uni.getStorageSync('campus_token') || ''
    user.value = uni.getStorageSync('campus_user') || null
  }

  const setSession = (newToken: string, newUser: UserSummary) => {
    token.value = newToken
    user.value = newUser
    uni.setStorageSync('campus_token', newToken)
    uni.setStorageSync('campus_user', newUser)
  }

  const clear = () => {
    token.value = ''
    user.value = null
    uni.removeStorageSync('campus_token')
    uni.removeStorageSync('campus_user')
  }

  return { token, user, restore, setSession, clear }
})
