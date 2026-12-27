import api from './api'
import type { AttentionItem, Stage, StageCount, StageLimit } from '@/types'

export function getStageCounts() {
  return api.get<StageCount[]>('/dashboard')
}

export function getAttention() {
  return api.get<AttentionItem[]>('/attention')
}

export function getStageLimits() {
  return api.get<StageLimit[]>('/stage-limits')
}

export function updateStageLimit(stage: Stage, maxDays: number) {
  return api.put(`/stage-limits/${stage}`, { maxDays })
}
