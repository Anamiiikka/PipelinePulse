import { ref } from 'vue'
import type { Skill } from '@/types'
import { getPublicSkills, getSkills } from '@/services/skills'
import { useMessages } from './useMessages'

export function useSkills() {
  const { showError } = useMessages()
  const skills = ref<Skill[]>([])

  async function loadSkills() {
    try {
      const response = await getSkills()
      skills.value = response.data
    } catch {
      showError('Could not load skills')
    }
  }

  async function loadPublicSkills() {
    try {
      const response = await getPublicSkills()
      skills.value = response.data
    } catch {
      showError('Could not load skills')
    }
  }

  return { skills, loadSkills, loadPublicSkills }
}
