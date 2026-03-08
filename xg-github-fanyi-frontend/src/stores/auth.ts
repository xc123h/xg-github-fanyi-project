import { defineStore } from 'pinia'
import { ref } from 'vue'
import { authApi, type UserVO } from '@/api'

export const useAuthStore = defineStore('auth', () => {
  const user = ref<UserVO | null>(null)
  const loading = ref(false)

  const isLoggedIn = () => !!localStorage.getItem('satoken')

  async function fetchMe() {
    if (!isLoggedIn()) return
    loading.value = true
    try {
      const res = await authApi.getMe()
      if (res.code === 200) {
        user.value = res.data
      }
    } catch {
      // ignore
    } finally {
      loading.value = false
    }
  }

  async function logout() {
    try {
      await authApi.logout()
    } catch {
      // ignore
    }
    localStorage.removeItem('satoken')
    user.value = null
  }

  return { user, loading, isLoggedIn, fetchMe, logout }
})
