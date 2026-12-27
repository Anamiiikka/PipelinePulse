import api from './api'
import type { FeedbackFormData, Interview, InterviewRequest, User } from '@/types'

export function getStaff() {
  return api.get<User[]>('/staff')
}

export function getApplicationInterviews(applicationId: number) {
  return api.get<Interview[]>(`/applications/${applicationId}/interviews`)
}

export function scheduleInterview(applicationId: number, interview: InterviewRequest) {
  return api.post(`/applications/${applicationId}/interviews`, interview)
}

export function updateInterview(id: number, interview: InterviewRequest) {
  return api.put(`/interviews/${id}`, interview)
}

export function cancelInterview(id: number) {
  return api.post(`/interviews/${id}/cancel`)
}

export function saveFeedback(id: number, feedback: FeedbackFormData) {
  return api.put(`/interviews/${id}/feedback`, feedback)
}

export function getUpcomingInterviews() {
  return api.get<Interview[]>('/interviews/upcoming')
}

export function getFeedbackPending() {
  return api.get<Interview[]>('/interviews/feedback-pending')
}
