<template>
  <h1 class="mb-4 text-2xl font-semibold text-slate-800">Open jobs</h1>
  <Message v-if="error" severity="error">{{ error }}</Message>
  <p v-else-if="loading">Loading...</p>
  <p v-else-if="jobs.length === 0">There are no open jobs right now.</p>
  <div class="flex flex-col gap-4">
    <RouterLink v-for="job in jobs" :key="job.id" :to="`/careers/${job.id}`">
      <Card>
        <template #content>
          <h2 class="text-lg font-semibold">{{ job.title }}</h2>
          <p class="text-slate-600">{{ job.location }}</p>
          <div class="mt-2 flex flex-wrap gap-1">
            <Tag v-for="skill in job.skills" :key="skill.id" :value="skill.name" severity="secondary" />
          </div>
        </template>
      </Card>
    </RouterLink>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import Card from 'primevue/card'
import Message from 'primevue/message'
import Tag from 'primevue/tag'
import { getOpenJobs } from '@/services/jobs'
import type { Job } from '@/types'

const jobs = ref<Job[]>([])
const loading = ref(true)
const error = ref('')

async function loadJobs() {
  try {
    const response = await getOpenJobs()
    jobs.value = response.data
  } catch {
    error.value = 'Could not load the jobs'
  }
  loading.value = false
}

onMounted(loadJobs)
</script>
