<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useToast } from 'primevue/usetoast'
import Button from 'primevue/button'
import Column from 'primevue/column'
import DataTable from 'primevue/datatable'
import Dialog from 'primevue/dialog'
import Tag from 'primevue/tag'
import JobForm from '@/components/JobForm.vue'
import { changeJobStatus, getJobs } from '@/services/jobs'
import type { Job, JobStatus } from '@/types'

const toast = useToast()
const jobs = ref<Job[]>([])
const loading = ref(true)
const showForm = ref(false)
const selectedJob = ref<Job | null>(null)
const formTitle = ref('')

async function loadJobs() {
  loading.value = true
  try {
    const response = await getJobs()
    jobs.value = response.data
  } catch {
    toast.add({ severity: 'error', summary: 'Could not load jobs', life: 3000 })
  }
  loading.value = false
}

function openForm(job: Job | null) {
  selectedJob.value = job
  if (job) {
    formTitle.value = 'Edit job'
  } else {
    formTitle.value = 'New job'
  }
  showForm.value = true
}

function onSaved() {
  showForm.value = false
  loadJobs()
}

async function changeStatus(job: Job, status: JobStatus) {
  try {
    await changeJobStatus(job.id, status)
    loadJobs()
  } catch {
    toast.add({ severity: 'error', summary: 'Could not change the status', life: 3000 })
  }
}

onMounted(loadJobs)
</script>

<template>
  <div class="mb-4 flex items-center justify-between">
    <h1 class="text-2xl font-semibold text-slate-800">Jobs</h1>
    <Button label="New job" icon="pi pi-plus" @click="openForm(null)" />
  </div>

  <DataTable :value="jobs" :loading="loading">
    <template #empty>No jobs yet.</template>
    <Column field="title" header="Title" />
    <Column field="location" header="Location" />
    <Column header="Skills">
      <template #body="{ data }">
        <div class="flex flex-wrap gap-1">
          <Tag v-for="skill in data.skills" :key="skill.id" :value="skill.name" severity="secondary" />
        </div>
      </template>
    </Column>
    <Column header="Status">
      <template #body="{ data }">
        <Tag v-if="data.status === 'OPEN'" value="OPEN" severity="success" />
        <Tag v-else value="CLOSED" severity="danger" />
      </template>
    </Column>
    <Column header="Actions">
      <template #body="{ data }">
        <div class="flex gap-2">
          <Button label="Edit" size="small" severity="secondary" @click="openForm(data)" />
          <Button
            v-if="data.status === 'OPEN'"
            label="Close"
            size="small"
            severity="secondary"
            @click="changeStatus(data, 'CLOSED')"
          />
          <Button v-else label="Reopen" size="small" severity="secondary" @click="changeStatus(data, 'OPEN')" />
        </div>
      </template>
    </Column>
  </DataTable>

  <Dialog
    v-model:visible="showForm"
    modal
    :header="formTitle"
    class="w-full max-w-lg"
  >
    <JobForm :job="selectedJob" @saved="onSaved" @cancel="showForm = false" />
  </Dialog>
</template>
