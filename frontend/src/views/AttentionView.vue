<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useToast } from 'primevue/usetoast'
import Column from 'primevue/column'
import DataTable from 'primevue/datatable'
import Tag from 'primevue/tag'
import { getAttention } from '@/services/dashboard'
import { stageLabel } from '@/utils/format'
import type { AttentionItem } from '@/types'

const toast = useToast()
const applications = ref<AttentionItem[]>([])
const loading = ref(true)

async function loadAttention() {
  try {
    const response = await getAttention()
    applications.value = response.data
  } catch {
    toast.add({ severity: 'error', summary: 'Could not load the list', life: 3000 })
  }
  loading.value = false
}

onMounted(loadAttention)
</script>

<template>
  <div class="mb-4 flex items-center justify-between">
    <h1 class="text-2xl font-semibold text-slate-800">Needs Attention</h1>
    <RouterLink to="/settings/stage-limits" class="text-primary">Change stage limits</RouterLink>
  </div>
  <DataTable :value="applications" :loading="loading" paginator :rows="10">
    <template #empty>Nothing is waiting too long.</template>
    <Column header="Candidate">
      <template #body="{ data }">
        <RouterLink :to="`/pipeline/${data.applicationId}`" class="text-primary">{{ data.candidateName }}</RouterLink>
      </template>
    </Column>
    <Column field="jobTitle" header="Job" />
    <Column header="Stage">
      <template #body="{ data }"><Tag :value="stageLabel(data.stage)" severity="info" /></template>
    </Column>
    <Column field="maxDays" header="Limit (days)" />
    <Column header="Overdue by">
      <template #body="{ data }">
        <span v-if="data.daysOver === 0">Less than a day</span>
        <span v-else-if="data.daysOver === 1">1 day</span>
        <span v-else>{{ data.daysOver }} days</span>
      </template>
    </Column>
  </DataTable>
</template>
