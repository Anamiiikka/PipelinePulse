import api from './api'
import type { CandidateUpdate, UnreadCount } from '@/types'

export function getMyUpdates() {
  return api.get<CandidateUpdate[]>('/candidate/updates')
}

export function getUnreadCount() {
  return api.get<UnreadCount>('/candidate/updates/unread-count')
}

export function markUpdatesSeen() {
  return api.post('/candidate/updates/seen')
}

export function getApplicationUpdates(applicationId: number) {
  return api.get<CandidateUpdate[]>(`/applications/${applicationId}/updates`)
}
