<template>
  <div class="flex flex-col gap-2">
    <MultiSelect
      v-model="form.skillIds"
      :options="skills"
      optionLabel="name"
      optionValue="id"
      display="chip"
      filter
      placeholder="Select skills"
    />
    <div v-if="form.newSkills && form.newSkills.length > 0" class="flex flex-wrap gap-2">
      <Chip v-for="skill in form.newSkills" :key="skill" :label="skill" removable @remove="removeNewSkill(skill)" />
    </div>
    <div class="flex gap-2">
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
import Button from 'primevue/button'
import Chip from 'primevue/chip'
import InputText from 'primevue/inputtext'
import MultiSelect from 'primevue/multiselect'
import { useMessages } from '@/composables/useMessages'
import { useSkills } from '@/composables/useSkills'
import { createSkill } from '@/services/skills'
import { getMessage } from '@/utils/errors'
import type { SkillsFormData } from '@/types'

const props = defineProps<{
  form: SkillsFormData
  canAdd?: boolean
}>()

const { showError } = useMessages()
const { skills, loadSkills, loadPublicSkills } = useSkills()
const newSkill = ref('')

function addToForm(name: string) {
  const lower = name.toLowerCase()
  const existing = skills.value.find((skill) => skill.name.toLowerCase() === lower)
  const newSkills = props.form.newSkills
  if (existing) {
    if (!props.form.skillIds.includes(existing.id)) {
      props.form.skillIds = [...props.form.skillIds, existing.id]
    }
  } else if (newSkills && !newSkills.some((skill) => skill.toLowerCase() === lower)) {
    newSkills.push(name)
  }
  newSkill.value = ''
}

function removeNewSkill(name: string) {
  if (props.form.newSkills) {
    props.form.newSkills = props.form.newSkills.filter((skill) => skill !== name)
  }
}

async function addSkill() {
  if (!newSkill.value.trim()) {
    return
  }
  if (!props.canAdd) {
    addToForm(newSkill.value.trim())
    return
  }
  try {
    const response = await createSkill(newSkill.value)
    await loadSkills()
    props.form.skillIds.push(response.data.id)
    newSkill.value = ''
  } catch (e) {
    showError(getMessage(e, 'Could not add skill'))
  }
}

onMounted(() => {
  if (props.canAdd) {
    loadSkills()
  } else {
    loadPublicSkills()
  }
})
</script>
