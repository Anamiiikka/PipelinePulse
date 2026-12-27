import api from './api'
import type { Skill } from '@/types'

export function getSkills() {
  return api.get<Skill[]>('/skills')
}

export function createSkill(name: string) {
  return api.post<Skill>('/skills', { name })
}
