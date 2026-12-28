import { ref } from 'vue'
import type { FieldErrors } from '@/types'
import { getFieldErrors, getFormMessage } from '@/utils/errors'

export function useForm() {
  const error = ref('')
  const errors = ref<FieldErrors>({})
  const saving = ref(false)

  function startSaving() {
    error.value = ''
    errors.value = {}
    saving.value = true
  }

  function showFormErrors(e: unknown, fallback: string) {
    errors.value = getFieldErrors(e)
    error.value = getFormMessage(e, fallback)
  }

  return { error, errors, saving, startSaving, showFormErrors }
}
