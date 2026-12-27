<template>
  <DataTable :value="interviews">
    <template #empty>{{ emptyText }}</template>
    <Column header="Candidate">
      <template #body="{ data }">
        <RouterLink :to="`/pipeline/${data.applicationId}`" class="text-primary">{{ data.candidateName }}</RouterLink>
      </template>
    </Column>
    <Column field="jobTitle" header="Job" />
    <Column field="round" header="Round" />
    <Column field="interviewerName" header="Interviewer" />
    <Column header="Time">
      <template #body="{ data }">{{ formatDate(data.startsAt) }} to {{ formatTime(data.endsAt) }}</template>
    </Column>
    <Column header="Where">
      <template #body="{ data }"><MeetingPlace :mode="data.mode" :place="data.meetingPlace" /></template>
    </Column>
  </DataTable>
</template>

<script setup lang="ts">
import Column from 'primevue/column'
import DataTable from 'primevue/datatable'
import MeetingPlace from './MeetingPlace.vue'
import { formatDate, formatTime } from '@/utils/format'
import type { Interview } from '@/types'

defineProps<{
  interviews: Interview[]
  emptyText: string
}>()
</script>
