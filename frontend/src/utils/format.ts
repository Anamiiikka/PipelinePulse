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

export function formatTime(value: string): string {
  return new Date(value).toLocaleTimeString([], { timeStyle: 'short' })
}

export function toDateInput(value: string | Date): string {
  const date = new Date(value)
  const localTime = date.getTime() - date.getTimezoneOffset() * 60000
  return new Date(localTime).toISOString().slice(0, 16)
}
