import api from './api'
import type {
  Activity,
  ActivityFormData,
  Application,
  ApplicationDetail,
  ApplicationFilters,
  MyApplication,
  Stage,
  StageChange,
} from '@/types'

export function getApplications(params: ApplicationFilters) {
  return api.get<Application[]>('/applications', { params })
}

export function getCandidateApplications(candidateId: number) {
  return api.get<Application[]>(`/candidates/${candidateId}/applications`)
}

export function getApplication(id: number) {
  return api.get<ApplicationDetail>(`/applications/${id}`)
}

export function moveToNextStage(id: number) {
  return api.post(`/applications/${id}/next`)
}

export function changeStage(id: number, stage: Stage, reason: string) {
  return api.patch(`/applications/${id}/stage`, { stage, reason })
}

export function getHistory(id: number) {
  return api.get<StageChange[]>(`/applications/${id}/history`)
}

export function getActivities(id: number) {
  return api.get<Activity[]>(`/applications/${id}/activities`)
}

export function addActivity(id: number, activity: ActivityFormData) {
  return api.post(`/applications/${id}/activities`, activity)
}

export function getMyApplications() {
  return api.get<MyApplication[]>('/candidate/applications')
}

export function apply(jobId: number, coverNote: string) {
  return api.post('/candidate/applications', { jobId, coverNote })
}
