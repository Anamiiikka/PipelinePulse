import api from './api'
import type { Skill } from '@/types'

export function getSkills() {
  return api.get<Skill[]>('/skills')
}

export function getPublicSkills() {
  return api.get<Skill[]>('/public/skills')
}

export function createSkill(name: string) {
  return api.post<Skill>('/skills', { name })
}
