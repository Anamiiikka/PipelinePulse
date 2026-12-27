<template>
  <h1 class="mb-4 text-2xl font-semibold text-slate-800">Pipeline</h1>
  <div class="mb-4 flex flex-wrap gap-2">
    <Select
      v-model="jobId"
      :options="jobs"
      optionLabel="title"
      optionValue="id"
      placeholder="All jobs"
      showClear
      class="w-64"
      @change="loadApplications"
    />
    <Select
      v-model="stage"
      :options="stages"
      optionLabel="label"
      optionValue="value"
      placeholder="All stages"
      showClear
      class="w-48"
      @change="loadApplications"
    />
  </div>
  <ApplicationsTable :applications="applications" :loading="loading" />
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useToast } from 'primevue/usetoast'
import Select from 'primevue/select'
import ApplicationsTable from '@/components/ApplicationsTable.vue'
import { getApplications } from '@/services/applications'
import { getJobs } from '@/services/jobs'
import { stages } from '@/utils/format'
import type { Application, Job, Stage } from '@/types'

const toast = useToast()
const applications = ref<Application[]>([])
const jobs = ref<Job[]>([])
const jobId = ref<number | null>(null)
const stage = ref<Stage | null>(null)
const loading = ref(true)

async function loadApplications() {
  loading.value = true
  try {
    const response = await getApplications({ jobId: jobId.value, stage: stage.value })
    applications.value = response.data
  } catch {
    toast.add({ severity: 'error', summary: 'Could not load applications', life: 3000 })
  }
  loading.value = false
}

async function loadJobs() {
  try {
    const response = await getJobs()
    jobs.value = response.data
  } catch {
    toast.add({ severity: 'error', summary: 'Could not load jobs', life: 3000 })
  }
}

onMounted(() => {
  loadApplications()
  loadJobs()
})
</script>
