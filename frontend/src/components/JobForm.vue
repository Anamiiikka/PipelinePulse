<script setup lang="ts">
import { ref } from 'vue'
import Button from 'primevue/button'
import InputText from 'primevue/inputtext'
import Message from 'primevue/message'
import Textarea from 'primevue/textarea'
import SkillSelect from './SkillSelect.vue'
import { createJob, updateJob } from '@/services/jobs'
import type { Job, JobFormData } from '@/types'

const props = defineProps<{
  job: Job | null
}>()
const emit = defineEmits(['saved', 'cancel'])

const form = ref<JobFormData>({
  title: '',
  description: '',
  location: '',
  skillIds: [],
})

if (props.job) {
  form.value.title = props.job.title
  form.value.description = props.job.description
  form.value.location = props.job.location
  for (const skill of props.job.skills) {
    form.value.skillIds.push(skill.id)
  }
}

const error = ref('')
const saving = ref(false)

async function save() {
  error.value = ''
  saving.value = true
  try {
    if (props.job) {
      await updateJob(props.job.id, form.value)
    } else {
      await createJob(form.value)
    }
    emit('saved')
  } catch (e: any) {
    error.value = e.response?.data?.message || 'Could not save the job'
  }
  saving.value = false
}
</script>

<template>
  <form class="flex flex-col gap-4" @submit.prevent="save">
    <Message v-if="error" severity="error">{{ error }}</Message>
    <div class="flex flex-col gap-1">
      <label for="title">Title</label>
      <InputText id="title" v-model="form.title" maxlength="150" required />
    </div>
    <div class="flex flex-col gap-1">
      <label for="location">Location</label>
      <InputText id="location" v-model="form.location" maxlength="100" required />
    </div>
    <div class="flex flex-col gap-1">
      <label for="description">Description</label>
      <Textarea id="description" v-model="form.description" rows="5" required />
    </div>
    <div class="flex flex-col gap-1">
      <span>Skills</span>
      <SkillSelect v-model="form.skillIds" canAdd />
    </div>
    <div class="flex justify-end gap-2">
      <Button type="button" label="Cancel" severity="secondary" @click="emit('cancel')" />
      <Button type="submit" label="Save" :loading="saving" />
    </div>
  </form>
</template>
