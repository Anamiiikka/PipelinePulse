import axios from 'axios'
import type { FieldErrors } from '@/types'

export function getMessage(e: unknown, fallback: string): string {
  if (axios.isAxiosError(e) && e.response && e.response.data && e.response.data.message) {
    return e.response.data.message
  }
  return fallback
}

export function getFieldErrors(e: unknown): FieldErrors {
  if (axios.isAxiosError(e) && e.response && e.response.data && e.response.data.errors) {
    return e.response.data.errors
  }
  return {}
}

export function getFormMessage(e: unknown, fallback: string): string {
  if (axios.isAxiosError(e) && e.response && e.response.data && e.response.data.errors) {
    return 'Please check the fields above'
  }
  return getMessage(e, fallback)
}
