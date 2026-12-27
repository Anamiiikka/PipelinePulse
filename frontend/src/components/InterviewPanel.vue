<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useConfirm } from 'primevue/useconfirm'
import { useToast } from 'primevue/usetoast'
import Button from 'primevue/button'
import Card from 'primevue/card'
import Dialog from 'primevue/dialog'
import Tag from 'primevue/tag'
import FeedbackForm from './FeedbackForm.vue'
import InterviewForm from './InterviewForm.vue'
import MeetingPlace from './MeetingPlace.vue'
import { cancelInterview, getApplicationInterviews } from '@/services/interviews'
import { formatDate, formatTime } from '@/utils/format'
import type { Interview } from '@/types'

const props = defineProps<{
  applicationId: number
  isClosed: boolean
}>()
const emit = defineEmits(['changed', 'reject'])

const confirm = useConfirm()
const toast = useToast()
const interviews = ref<Interview[]>([])
const selected = ref<Interview | null>(null)
const showForm = ref(false)
const showFeedback = ref(false)

async function loadInterviews() {
  try {
    const response = await getApplicationInterviews(props.applicationId)
    interviews.value = response.data
  } catch {
    toast.add({ severity: 'error', summary: 'Could not load interviews', life: 3000 })
  }
}

function openForm(interview: Interview | null) {
  selected.value = interview
  showForm.value = true
}

function openFeedback(interview: Interview) {
  selected.value = interview
  showFeedback.value = true
}

function onSaved() {
  showForm.value = false
  showFeedback.value = false
  loadInterviews()
  emit('changed')
}

async function cancel(interview: Interview) {
  try {
    await cancelInterview(interview.id)
  } catch (e: any) {
    toast.add({ severity: 'error', summary: e.response?.data?.message || 'Could not cancel', life: 3000 })
  }
  loadInterviews()
  emit('changed')
}

function askCancel(interview: Interview) {
  confirm.require({
    header: 'Cancel interview',
    message: 'Cancel this interview? The candidate will be told.',
    acceptLabel: 'Yes',
    rejectLabel: 'No',
    accept: () => cancel(interview),
  })
}

onMounted(loadInterviews)
</script>

<template>
  <Card>
    <template #content>
      <div class="mb-3 flex items-center justify-between">
        <h2 class="text-lg font-semibold">Interviews</h2>
        <Button v-if="!isClosed" label="Schedule interview" size="small" @click="openForm(null)" />
      </div>
      <p v-if="interviews.length === 0" class="text-slate-500">No interviews yet.</p>
      <ul class="flex flex-col gap-4">
        <li v-for="interview in interviews" :key="interview.id" class="border-l-2 border-slate-300 pl-3">
          <p class="font-medium">
            {{ interview.round }} with {{ interview.interviewerName }}
            <Tag v-if="interview.status === 'SCHEDULED'" value="Scheduled" severity="info" />
            <Tag v-else-if="interview.status === 'COMPLETED'" value="Completed" severity="success" />
            <Tag v-else value="Cancelled" severity="danger" />
          </p>
          <p>{{ formatDate(interview.startsAt) }} to {{ formatTime(interview.endsAt) }}</p>
          <p><MeetingPlace :mode="interview.mode" :place="interview.meetingPlace" /></p>

          <div v-if="interview.status === 'SCHEDULED'" class="mt-2 flex gap-2">
            <Button v-if="!isClosed" label="Change" size="small" severity="secondary" @click="openForm(interview)" />
            <Button label="Add feedback" size="small" severity="secondary" @click="openFeedback(interview)" />
            <Button label="Cancel interview" size="small" severity="danger" outlined @click="askCancel(interview)" />
          </div>

          <div v-if="interview.status === 'COMPLETED'">
            <p>
              Rating {{ interview.rating }} of 5,
              <span v-if="interview.recommendation === 'HIRE'">hire</span>
              <span v-else>no hire</span>
            </p>
            <p class="whitespace-pre-line">{{ interview.comments }}</p>
            <Button
              v-if="interview.recommendation === 'NO_HIRE' && !isClosed"
              label="Reject this application?"
              size="small"
              severity="danger"
              class="mt-2"
              @click="emit('reject')"
            />
          </div>
        </li>
      </ul>

      <Dialog v-model:visible="showForm" modal header="Interview" class="w-full max-w-md">
        <InterviewForm
          :applicationId="applicationId"
          :interview="selected"
          @saved="onSaved"
          @cancel="showForm = false"
        />
      </Dialog>
      <Dialog v-model:visible="showFeedback" modal header="Interview feedback" class="w-full max-w-md">
        <FeedbackForm v-if="selected" :interview="selected" @saved="onSaved" @cancel="showFeedback = false" />
      </Dialog>
    </template>
  </Card>
</template>
