export type Role = 'ADMIN' | 'RECRUITER' | 'CANDIDATE'
export type Stage = 'SOURCED' | 'SCREENED' | 'SUBMITTED' | 'INTERVIEW' | 'OFFER' | 'PLACED' | 'REJECTED'
export type JobStatus = 'OPEN' | 'CLOSED'
export type ActivityType = 'NOTE' | 'CALL'
export type InterviewMode = 'ONLINE' | 'IN_PERSON'
export type InterviewStatus = 'SCHEDULED' | 'COMPLETED' | 'CANCELLED'
export type Recommendation = 'HIRE' | 'NO_HIRE'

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

export interface Application {
  id: number
  candidateName: string
  jobTitle: string
  stage: Stage
  stageEnteredAt: string
  createdAt: string
}

export interface ApplicationDetail {
  id: number
  stage: Stage
  stageEnteredAt: string
  coverNote: string | null
  createdAt: string
  candidate: Candidate
  job: Job
}

export interface StageChange {
  id: number
  fromStage: Stage | null
  toStage: Stage
  reason: string | null
  changedAt: string
  changedBy: string
}

export interface Activity {
  id: number
  type: ActivityType
  text: string
  createdBy: string
  createdAt: string
}

export interface Interview {
  id: number
  applicationId: number
  candidateName: string
  jobTitle: string
  round: string
  startsAt: string
  endsAt: string
  mode: InterviewMode
  meetingPlace: string | null
  interviewerId: number
  interviewerName: string
  status: InterviewStatus
  rating: number | null
  recommendation: Recommendation | null
  comments: string | null
}

export interface MyInterview {
  round: string
  startsAt: string
  endsAt: string
  mode: InterviewMode
  meetingPlace: string | null
}

export interface MyApplication {
  id: number
  jobId: number
  jobTitle: string
  location: string
  status: string
  createdAt: string
  nextInterview: MyInterview | null
}

export interface CandidateUpdate {
  id: number
  type: string
  message: string
  seenAt: string | null
  createdAt: string
}

export interface UnreadCount {
  count: number
}

export interface StageCount {
  stage: Stage
  count: number
}

export interface StageLimit {
  stage: Stage
  maxDays: number
}

export interface AttentionItem {
  applicationId: number
  candidateName: string
  jobTitle: string
  stage: Stage
  maxDays: number
  dueAt: string
  daysOver: number
}

export interface ApplicationFilters {
  jobId: number | null
  stage: Stage | null
}

export interface CandidateFilters {
  search: string
  skillId: number | null
  page: number
}

export interface SkillsFormData {
  skillIds: number[]
  newSkills?: string[]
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
  newSkills: string[]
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

export interface ChangePasswordFormData {
  currentPassword: string
  newPassword: string
}

export interface ActivityFormData {
  type: ActivityType
  text: string
}

export interface InterviewFormData {
  round: string
  startsAt: string
  minutes: number
  mode: InterviewMode
  meetingPlace: string | null
  interviewerId: number | null
}

export interface InterviewRequest {
  round: string
  startsAt: Date
  minutes: number
  mode: InterviewMode
  meetingPlace: string | null
  interviewerId: number | null
}

export interface FeedbackFormData {
  rating: number | undefined
  recommendation: Recommendation | null
  comments: string
}

export interface FieldErrors {
  [field: string]: string
}
