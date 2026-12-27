<script setup lang="ts">
import { ref } from 'vue'
import Button from 'primevue/button'
import InputText from 'primevue/inputtext'
import Message from 'primevue/message'
import Textarea from 'primevue/textarea'
import SkillSelect from './SkillSelect.vue'
import { createJob, updateJob } from '@/services/jobs'
import FieldError from '@/components/FieldError.vue'
import { getErrorMessage, getFieldErrors } from '@/utils/errors'
import type { FieldErrors, Job, JobFormData } from '@/types'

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
const errors = ref<FieldErrors>({})
const saving = ref(false)

async function save() {
  error.value = ''
  errors.value = {}
  saving.value = true
  try {
    if (props.job) {
      await updateJob(props.job.id, form.value)
    } else {
      await createJob(form.value)
    }
    emit('saved')
  } catch (e) {
    errors.value = getFieldErrors(e)
    error.value = getErrorMessage(e, 'Could not save the job')
  }
  saving.value = false
}
</script>

<template>
  <form class="flex flex-col gap-4" novalidate @submit.prevent="save">
    <div class="flex flex-col gap-1">
      <label for="title">Title</label>
      <InputText id="title" v-model="form.title" maxlength="150" />
      <FieldError :text="errors.title" />
    </div>
    <div class="flex flex-col gap-1">
      <label for="location">Location</label>
      <InputText id="location" v-model="form.location" maxlength="100" />
      <FieldError :text="errors.location" />
    </div>
    <div class="flex flex-col gap-1">
      <label for="description">Description</label>
      <Textarea id="description" v-model="form.description" rows="5" />
      <FieldError :text="errors.description" />
    </div>
    <div class="flex flex-col gap-1">
      <span>Skills</span>
      <SkillSelect v-model="form.skillIds" canAdd />
      <FieldError :text="errors.skillIds" />
    </div>
    <Message v-if="error" severity="error">{{ error }}</Message>
    <div class="flex justify-end gap-2">
      <Button type="button" label="Cancel" severity="secondary" @click="emit('cancel')" />
      <Button type="submit" label="Save" :loading="saving" />
    </div>
  </form>
</template>
