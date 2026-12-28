import { useToast } from 'primevue/usetoast'

export function useMessages() {
  const toast = useToast()

  function showSuccess(text: string) {
    toast.add({ severity: 'success', summary: text, life: 3000 })
  }

  function showError(text: string) {
    toast.add({ severity: 'error', summary: text, life: 3000 })
  }

  return { showSuccess, showError }
}
