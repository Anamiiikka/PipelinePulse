import api from './api'
import type { Job, JobFormData, JobStatus } from '@/types'

export function getJobs() {
  return api.get<Job[]>('/jobs')
}

export function createJob(job: JobFormData) {
  return api.post('/jobs', job)
}

export function updateJob(id: number, job: JobFormData) {
  return api.put(`/jobs/${id}`, job)
}

export function changeJobStatus(id: number, status: JobStatus) {
  return api.patch(`/jobs/${id}/status`, { status })
}

export function getOpenJobs() {
  return api.get<Job[]>('/public/jobs')
}

export function getOpenJob(id: number) {
  return api.get<Job>(`/public/jobs/${id}`)
}
