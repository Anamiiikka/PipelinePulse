<template>
  <DataTable :value="applications" :loading="loading" paginator :rows="10">
    <template #empty>No applications found.</template>
    <Column header="Candidate">
      <template #body="{ data }">
        <RouterLink :to="`/pipeline/${data.id}`" class="text-primary">{{ data.candidateName }}</RouterLink>
      </template>
    </Column>
    <Column field="jobTitle" header="Job" />
    <Column header="Stage">
      <template #body="{ data }"><StageTag :stage="data.stage" /></template>
    </Column>
    <Column header="In this stage since">
      <template #body="{ data }">{{ formatDate(data.stageEnteredAt) }}</template>
    </Column>
    <Column header="Applied on">
      <template #body="{ data }">{{ formatDate(data.createdAt) }}</template>
    </Column>
  </DataTable>
</template>

<script setup lang="ts">
import Column from 'primevue/column'
import DataTable from 'primevue/datatable'
import StageTag from './StageTag.vue'
import { formatDate } from '@/utils/format'
import type { Application } from '@/types'

defineProps<{
  applications: Application[]
  loading?: boolean
}>()
</script>
