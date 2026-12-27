import type { Stage } from '@/types'

interface StageOption {
  value: Stage
  label: string
}

export const stages: StageOption[] = [
  { value: 'SOURCED', label: 'Sourced' },
  { value: 'SCREENED', label: 'Screened' },
  { value: 'SUBMITTED', label: 'Submitted' },
  { value: 'INTERVIEW', label: 'Interview' },
  { value: 'OFFER', label: 'Offer' },
  { value: 'PLACED', label: 'Placed' },
  { value: 'REJECTED', label: 'Rejected' },
]

export function stageLabel(value: Stage): string {
  for (const stage of stages) {
    if (stage.value === value) {
      return stage.label
    }
  }
  return ''
}

export function formatDate(value: string): string {
  return new Date(value).toLocaleString([], { dateStyle: 'medium', timeStyle: 'short' })
}
