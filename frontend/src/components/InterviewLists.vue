<template>
  <h2 class="mb-2 text-lg font-semibold">Upcoming interviews</h2>
  <InterviewTable :interviews="upcoming" emptyText="No upcoming interviews." />
  <template v-if="showPending">
    <h2 class="mt-6 mb-2 text-lg font-semibold">Feedback pending</h2>
    <InterviewTable :interviews="pending" emptyText="No feedback is pending." />
  </template>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import InterviewTable from './InterviewTable.vue'
import { useMessages } from '@/composables/useMessages'
import { getFeedbackPending, getUpcomingInterviews } from '@/services/interviews'
import type { Interview } from '@/types'

const props = defineProps<{
  showPending?: boolean
}>()

const { showError } = useMessages()
const upcoming = ref<Interview[]>([])
const pending = ref<Interview[]>([])

async function loadInterviews() {
  try {
    const upcomingResponse = await getUpcomingInterviews()
    upcoming.value = upcomingResponse.data
    if (props.showPending) {
      const pendingResponse = await getFeedbackPending()
      pending.value = pendingResponse.data
    }
  } catch {
    showError('Could not load interviews')
  }
}

onMounted(loadInterviews)
</script>
