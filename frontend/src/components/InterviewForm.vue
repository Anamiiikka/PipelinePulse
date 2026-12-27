<script setup lang="ts">
import { onMounted, ref } from 'vue'
import Button from 'primevue/button'
import InputText from 'primevue/inputtext'
import Message from 'primevue/message'
import Select from 'primevue/select'
import { getStaff, scheduleInterview, updateInterview } from '@/services/interviews'
import { toDateInput } from '@/utils/format'
import FieldError from '@/components/FieldError.vue'
import { getErrorMessage, getFieldErrors } from '@/utils/errors'
import type { FieldErrors, Interview, InterviewFormData, InterviewRequest, User } from '@/types'

const props = defineProps<{
  applicationId: number
  interview: Interview | null
}>()
const emit = defineEmits(['saved', 'cancel'])

const lengths = [30, 45, 60, 90]
const modes = [
  { value: 'ONLINE', label: 'Online' },
  { value: 'IN_PERSON', label: 'In person' },
]
const now = toDateInput(new Date())
const staff = ref<User[]>([])
const form = ref<InterviewFormData>({
  round: '',
  startsAt: '',
  minutes: 45,
  mode: 'ONLINE',
  meetingPlace: '',
  interviewerId: null,
})
const error = ref('')
const errors = ref<FieldErrors>({})
const saving = ref(false)

if (props.interview) {
  const start = new Date(props.interview.startsAt)
  const end = new Date(props.interview.endsAt)
  form.value.round = props.interview.round
  form.value.startsAt = toDateInput(start)
  form.value.minutes = (end.getTime() - start.getTime()) / 60000
  form.value.mode = props.interview.mode
  form.value.meetingPlace = props.interview.meetingPlace
  form.value.interviewerId = props.interview.interviewerId
}

async function loadStaff() {
  try {
    const response = await getStaff()
    staff.value = response.data
  } catch {
    error.value = 'Could not load the interviewers'
  }
}

async function save() {
  error.value = ''
  errors.value = {}
  saving.value = true
  const request: InterviewRequest = {
    round: form.value.round,
    startsAt: new Date(form.value.startsAt),
    minutes: form.value.minutes,
    mode: form.value.mode,
    meetingPlace: form.value.meetingPlace,
    interviewerId: form.value.interviewerId,
  }
  try {
    if (props.interview) {
      await updateInterview(props.interview.id, request)
    } else {
      await scheduleInterview(props.applicationId, request)
    }
    emit('saved')
  } catch (e) {
    errors.value = getFieldErrors(e)
    error.value = getErrorMessage(e, 'Could not save the interview')
  }
  saving.value = false
}

onMounted(loadStaff)
</script>

<template>
  <form class="flex flex-col gap-4" novalidate @submit.prevent="save">
    <div class="flex flex-col gap-1">
      <label for="round">Round</label>
      <InputText id="round" v-model="form.round" maxlength="100" placeholder="Technical round" />
      <FieldError :text="errors.round" />
    </div>
    <div class="flex flex-col gap-1">
      <label for="interviewer">Interviewer</label>
      <Select
        v-model="form.interviewerId"
        labelId="interviewer"
        :options="staff"
        optionLabel="name"
        optionValue="id"
        placeholder="Pick a person"
      />
      <FieldError :text="errors.interviewerId" />
    </div>
    <div class="flex flex-col gap-1">
      <label for="starts-at">Start</label>
      <InputText id="starts-at" v-model="form.startsAt" type="datetime-local" :min="now" />
      <FieldError :text="errors.startsAt" />
    </div>
    <div class="flex flex-col gap-1">
      <label for="minutes">Length (minutes)</label>
      <Select v-model="form.minutes" labelId="minutes" :options="lengths" />
      <FieldError :text="errors.minutes" />
    </div>
    <div class="flex flex-col gap-1">
      <label for="mode">Mode</label>
      <Select v-model="form.mode" labelId="mode" :options="modes" optionLabel="label" optionValue="value" />
      <FieldError :text="errors.mode" />
    </div>
    <div class="flex flex-col gap-1">
      <label v-if="form.mode === 'ONLINE'" for="place">Meet or Zoom link (optional)</label>
      <label v-else for="place">Address (optional)</label>
      <InputText id="place" v-model="form.meetingPlace" maxlength="500" />
      <FieldError :text="errors.meetingPlace" />
    </div>
    <Message v-if="error" severity="error">{{ error }}</Message>
    <div class="flex justify-end gap-2">
      <Button type="button" label="Close" severity="secondary" @click="emit('cancel')" />
      <Button type="submit" label="Save" :loading="saving" />
    </div>
  </form>
</template>
