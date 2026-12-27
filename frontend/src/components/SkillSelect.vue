<template>
  <div class="flex flex-col gap-2">
    <MultiSelect
      v-model="selected"
      :options="skills"
      optionLabel="name"
      optionValue="id"
      display="chip"
      filter
      placeholder="Select skills"
    />
    <div v-if="canAdd" class="flex gap-2">
      <InputText
        v-model="newSkill"
        class="flex-1"
        placeholder="Skill not in the list? Type it here"
        maxlength="100"
        @keydown.enter.prevent="addSkill"
      />
      <Button type="button" label="Add" severity="secondary" @click="addSkill" />
    </div>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useToast } from 'primevue/usetoast'
import Button from 'primevue/button'
import InputText from 'primevue/inputtext'
import MultiSelect from 'primevue/multiselect'
import { createSkill, getPublicSkills, getSkills } from '@/services/skills'
import { getMessage } from '@/utils/errors'
import type { Skill } from '@/types'

const props = defineProps<{
  canAdd?: boolean
}>()
const selected = defineModel<number[]>({ default: () => [] })

const toast = useToast()
const skills = ref<Skill[]>([])
const newSkill = ref('')

async function loadSkills() {
  try {
    let response
    if (props.canAdd) {
      response = await getSkills()
    } else {
      response = await getPublicSkills()
    }
    skills.value = response.data
  } catch {
    toast.add({ severity: 'error', summary: 'Could not load skills', life: 3000 })
  }
}

async function addSkill() {
  if (!newSkill.value.trim()) {
    return
  }
  try {
    const response = await createSkill(newSkill.value)
    await loadSkills()
    selected.value = selected.value.concat(response.data.id)
    newSkill.value = ''
  } catch (e) {
    toast.add({ severity: 'error', summary: getMessage(e, 'Could not add skill'), life: 3000 })
  }
}

onMounted(loadSkills)
</script>
