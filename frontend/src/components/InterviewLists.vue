<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useToast } from 'primevue/usetoast'
import InterviewTable from './InterviewTable.vue'
import { getFeedbackPending, getUpcomingInterviews } from '@/services/interviews'
import type { Interview } from '@/types'

const toast = useToast()
const upcoming = ref<Interview[]>([])
const pending = ref<Interview[]>([])

async function loadInterviews() {
  try {
    const upcomingResponse = await getUpcomingInterviews()
    upcoming.value = upcomingResponse.data
    const pendingResponse = await getFeedbackPending()
    pending.value = pendingResponse.data
  } catch {
    toast.add({ severity: 'error', summary: 'Could not load interviews', life: 3000 })
  }
}

onMounted(loadInterviews)
</script>

<template>
  <h2 class="mb-2 text-lg font-semibold">Upcoming interviews</h2>
  <InterviewTable :interviews="upcoming" emptyText="No upcoming interviews." />
  <h2 class="mt-6 mb-2 text-lg font-semibold">Feedback pending</h2>
  <InterviewTable :interviews="pending" emptyText="No feedback is pending." />
</template>
