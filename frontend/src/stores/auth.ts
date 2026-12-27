import { defineStore } from 'pinia'
import api from '@/services/api'
import type { RegisterFormData, User } from '@/types'

export const useAuthStore = defineStore('auth', {
  state() {
    return {
      user: null as User | null,
      checked: false,
    }
  },
  getters: {
    role(): string {
      if (this.user) {
        return this.user.role
      }
      return ''
    },
    isAdmin(): boolean {
      return this.role === 'ADMIN'
    },
    isStaff(): boolean {
      return this.role === 'ADMIN' || this.role === 'RECRUITER'
    },
    isCandidate(): boolean {
      return this.role === 'CANDIDATE'
    },
    home(): string {
      if (this.isStaff) {
        return '/dashboard'
      }
      if (this.isCandidate) {
        return '/my/applications'
      }
      return '/login'
    },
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
    async register(form: RegisterFormData) {
      const response = await api.post<User>('/auth/register', form)
      this.user = response.data
      this.checked = true
    },
    async logout() {
      await api.post('/auth/logout')
      this.user = null
    },
  },
})
