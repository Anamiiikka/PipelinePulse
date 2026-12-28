import { ref } from 'vue'
import type { Job } from '@/types'
import { getJobs } from '@/services/jobs'
import { useMessages } from './useMessages'

export function useJobs() {
  const { showError } = useMessages()
  const jobs = ref<Job[]>([])
  const loading = ref(true)

  async function loadJobs() {
    loading.value = true
    try {
      const response = await getJobs()
      jobs.value = response.data
    } catch {
      showError('Could not load jobs')
    }
    loading.value = false
  }

  return { jobs, loading, loadJobs }
}
