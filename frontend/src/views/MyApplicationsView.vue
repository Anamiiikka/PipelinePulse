<template>
  <h1 class="mb-4 text-2xl font-semibold text-slate-800">My applications</h1>
  <DataTable :value="applications" :loading="loading">
    <template #empty>You haven't applied to any jobs yet.</template>
    <Column field="jobTitle" header="Job" />
    <Column field="location" header="Location" />
    <Column header="Status">
      <template #body="{ data }">
        <Tag v-if="data.status === 'Hired'" :value="data.status" severity="success" />
        <Tag v-else-if="data.status === 'Not selected'" :value="data.status" severity="danger" />
        <Tag v-else :value="data.status" severity="info" />
      </template>
    </Column>
    <Column header="Next interview">
      <template #body="{ data }">
        <div v-if="data.nextInterview">
          <p>{{ data.nextInterview.round }}</p>
          <p>{{ formatDate(data.nextInterview.startsAt) }} to {{ formatTime(data.nextInterview.endsAt) }}</p>
          <p><MeetingPlace :mode="data.nextInterview.mode" :place="data.nextInterview.meetingPlace" /></p>
        </div>
      </template>
    </Column>
    <Column header="Applied on">
      <template #body="{ data }">{{ formatDate(data.createdAt) }}</template>
    </Column>
  </DataTable>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useToast } from 'primevue/usetoast'
import Column from 'primevue/column'
import DataTable from 'primevue/datatable'
import Tag from 'primevue/tag'
import MeetingPlace from '@/components/MeetingPlace.vue'
import { getMyApplications } from '@/services/applications'
import { formatDate, formatTime } from '@/utils/format'
import type { MyApplication } from '@/types'

const toast = useToast()
const applications = ref<MyApplication[]>([])
const loading = ref(true)

async function loadApplications() {
  try {
    const response = await getMyApplications()
    applications.value = response.data
  } catch {
    toast.add({ severity: 'error', summary: 'Could not load your applications', life: 3000 })
  }
  loading.value = false
}

onMounted(loadApplications)
</script>
