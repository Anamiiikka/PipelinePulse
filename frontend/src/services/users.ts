import api from './api'
import type { ChangePasswordFormData, RecruiterFormData, User } from '@/types'

export function getRecruiters() {
  return api.get<User[]>('/users')
}

export function addRecruiter(recruiter: RecruiterFormData) {
  return api.post('/users', recruiter)
}

export function changeUserActive(id: number, active: boolean) {
  return api.patch(`/users/${id}/active`, { active })
}

export function resetPassword(id: number, password: string) {
  return api.put(`/users/${id}/password`, { password })
}

export function changePassword(passwords: ChangePasswordFormData) {
  return api.put('/auth/password', passwords)
}
