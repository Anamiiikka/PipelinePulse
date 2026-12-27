export type Role = 'ADMIN' | 'RECRUITER' | 'CANDIDATE'
export type JobStatus = 'OPEN' | 'CLOSED'

export interface User {
  id: number
  name: string
  email: string
  role: Role
  active: boolean
}

export interface Skill {
  id: number
  name: string
}

export interface Job {
  id: number
  title: string
  description: string
  location: string
  status: JobStatus
  createdAt: string
  skills: Skill[]
}

export interface Candidate {
  id: number
  userId: number
  name: string
  email: string
  active: boolean
  phone: string
  experienceYears: number
  resumeLink: string
  skills: Skill[]
}

export interface CandidatePage {
  candidates: Candidate[]
  total: number
}

export interface CandidateFilters {
  search: string
  skillId: number | null
  page: number
}

export interface JobFormData {
  title: string
  description: string
  location: string
  skillIds: number[]
}

export interface ProfileFormData {
  phone: string
  experienceYears: number
  resumeLink: string
  skillIds: number[]
}

export interface RegisterFormData extends ProfileFormData {
  name: string
  email: string
  password: string
}

export interface RecruiterFormData {
  name: string
  email: string
  password: string
}
