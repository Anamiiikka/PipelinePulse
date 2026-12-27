import { defineStore } from 'pinia'
import api from '@/services/api'
import type { User } from '@/types'

export const useAuthStore = defineStore('auth', {
  state: () => ({
    user: null as User | null,
    checked: false,
  }),
  getters: {
    isAdmin: (state) => state.user?.role === 'ADMIN',
    isStaff: (state) => state.user?.role === 'ADMIN' || state.user?.role === 'RECRUITER',
  },
  actions: {
    async loadUser() {
      try {
        const response = await api.get<User>('/auth/me')
        this.user = response.data
      } catch {
        this.user = null
      }
      this.checked = true
    },
    async login(email: string, password: string) {
      const response = await api.post<User>('/auth/login', { email, password })
      this.user = response.data
      this.checked = true
    },
    async logout() {
      await api.post('/auth/logout')
      this.user = null
    },
  },
})
