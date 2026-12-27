<template>
  <RouterLink to="/careers" class="text-primary">Back to open jobs</RouterLink>
  <Message v-if="error" severity="error" class="mt-4">{{ error }}</Message>

  <Card v-if="job" class="mt-4">
    <template #content>
      <div class="flex flex-col gap-4">
        <div>
          <h1 class="text-2xl font-semibold text-slate-800">{{ job.title }}</h1>
          <p class="text-slate-600">{{ job.location }}</p>
        </div>
        <p class="whitespace-pre-line">{{ job.description }}</p>
        <div class="flex flex-wrap gap-1">
          <Tag v-for="skill in job.skills" :key="skill.id" :value="skill.name" severity="secondary" />
        </div>

        <Message v-if="applied" severity="success">
          You have applied to this job. <RouterLink to="/my/applications" class="underline">See my applications</RouterLink>
        </Message>
        <form v-else-if="auth.isCandidate" class="flex flex-col gap-2" @submit.prevent="sendApplication">
          <label for="cover-note">Cover note (optional)</label>
          <Textarea id="cover-note" v-model="coverNote" rows="4" maxlength="1000" />
          <Button type="submit" label="Apply" class="self-start" :loading="saving" />
        </form>
        <div v-else-if="!auth.user" class="flex gap-4">
          <RouterLink :to="{ path: '/login', query: { redirect: route.path } }" class="text-primary">
            Log in to apply
          </RouterLink>
          <RouterLink :to="{ path: '/register', query: { redirect: route.path } }" class="text-primary">
            Sign up to apply
          </RouterLink>
        </div>
      </div>
    </template>
  </Card>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import Button from 'primevue/button'
import Card from 'primevue/card'
import Message from 'primevue/message'
import Tag from 'primevue/tag'
import Textarea from 'primevue/textarea'
import { apply, getMyApplications } from '@/services/applications'
import { getOpenJob } from '@/services/jobs'
import { useAuthStore } from '@/stores/auth'
import { useUpdatesStore } from '@/stores/updates'
import { getMessage } from '@/utils/errors'
import type { Job } from '@/types'

const route = useRoute()
const auth = useAuthStore()
const updates = useUpdatesStore()
const job = ref<Job | null>(null)
const coverNote = ref('')
const applied = ref(false)
const error = ref('')
const saving = ref(false)

async function loadJob() {
  try {
    const response = await getOpenJob(Number(route.params.jobId))
    job.value = response.data
    if (auth.isCandidate) {
      await checkApplied()
    }
  } catch (e) {
    error.value = getMessage(e, 'Could not load the job')
  }
}

async function checkApplied() {
  const response = await getMyApplications()
  for (const application of response.data) {
    if (application.jobId === Number(route.params.jobId)) {
      applied.value = true
    }
  }
}

async function sendApplication() {
  error.value = ''
  saving.value = true
  try {
    await apply(Number(route.params.jobId), coverNote.value)
    applied.value = true
    updates.loadUnread()
  } catch (e) {
    error.value = getMessage(e, 'Could not send your application')
  }
  saving.value = false
}

onMounted(loadJob)
</script>
