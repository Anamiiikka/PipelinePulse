import api from './api'
import type { Candidate, CandidateFilters, CandidatePage, ProfileFormData } from '@/types'

export function getCandidates(params: CandidateFilters) {
  return api.get<CandidatePage>('/candidates', { params })
}

export function getCandidate(id: number) {
  return api.get<Candidate>(`/candidates/${id}`)
}

export function getProfile() {
  return api.get<Candidate>('/candidate/profile')
}

export function updateProfile(profile: ProfileFormData) {
  return api.put('/candidate/profile', profile)
}
