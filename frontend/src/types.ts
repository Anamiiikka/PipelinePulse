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

export interface JobFormData {
  title: string
  description: string
  location: string
  skillIds: number[]
}

export interface RecruiterFormData {
  name: string
  email: string
  password: string
}
