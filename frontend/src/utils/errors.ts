import type { FieldErrors } from '@/types'

export function getFieldErrors(e: any): FieldErrors {
  return e.response?.data?.errors || {}
}

export function getErrorMessage(e: any, fallback: string): string {
  if (e.response?.data?.errors) {
    return 'Please check the fields above'
  }
  return e.response?.data?.message || fallback
}
