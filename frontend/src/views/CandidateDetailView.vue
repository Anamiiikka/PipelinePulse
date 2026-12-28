<template>
  <RouterLink to="/candidates" class="text-primary">Back to candidates</RouterLink>
  <Message v-if="error" severity="error" class="mt-4">{{ error }}</Message>

  <Card v-if="candidate" class="mt-4">
    <template #content>
      <div class="mb-4 flex items-center gap-3">
        <h1 class="text-2xl font-semibold text-slate-800">{{ candidate.name }}</h1>
        <Tag v-if="!candidate.active" value="Deactivated" severity="danger" />
        <div v-if="auth.isAdmin" class="ml-auto flex gap-2">
          <Button label="Reset password" size="small" severity="secondary" @click="showReset = true" />
          <Button
            v-if="candidate.active"
            label="Deactivate"
            size="small"
            severity="secondary"
            @click="changeActive(false)"
          />
          <Button v-else label="Reactivate" size="small" severity="secondary" @click="changeActive(true)" />
        </div>
      </div>
      <p>Email: {{ candidate.email }}</p>
      <p>Phone: {{ candidate.phone }}</p>
      <p>Experience: {{ candidate.experienceYears }} years</p>
      <ResumeLink :link="candidate.resumeLink" />
      <div class="mt-2 flex flex-wrap gap-1">
        <Tag v-for="skill in candidate.skills" :key="skill.id" :value="skill.name" severity="secondary" />
      </div>
    </template>
  </Card>

  <div v-if="candidate" class="mt-4">
    <h2 class="mb-2 text-lg font-semibold">Applications</h2>
    <ApplicationsTable :applications="applications" />
  </div>

  <Dialog v-model:visible="showReset" modal header="Reset password" class="w-full max-w-md">
    <ResetPasswordForm
      v-if="candidate"
      :userId="candidate.userId"
      :userName="candidate.name"
      @saved="onReset"
      @cancel="showReset = false"
    />
  </Dialog>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import Button from 'primevue/button'
import Card from 'primevue/card'
import Dialog from 'primevue/dialog'
import Message from 'primevue/message'
import Tag from 'primevue/tag'
import { useMessages } from '@/composables/useMessages'
import ApplicationsTable from '@/components/ApplicationsTable.vue'
import ResetPasswordForm from '@/components/ResetPasswordForm.vue'
import ResumeLink from '@/components/ResumeLink.vue'
import { getCandidateApplications } from '@/services/applications'
import { getCandidate } from '@/services/candidates'
import { changeUserActive } from '@/services/users'
import { useAuthStore } from '@/stores/auth'
import { getMessage } from '@/utils/errors'
import type { Application, Candidate } from '@/types'

const route = useRoute()
const candidateId = Number(route.params.id)
const { showSuccess, showError } = useMessages()
const auth = useAuthStore()
const candidate = ref<Candidate | null>(null)
const applications = ref<Application[]>([])
const error = ref('')
const showReset = ref(false)

async function loadCandidate() {
  try {
    const response = await getCandidate(candidateId)
    candidate.value = response.data
    const applicationsResponse = await getCandidateApplications(candidateId)
    applications.value = applicationsResponse.data
  } catch (e) {
    error.value = getMessage(e, 'Could not load the candidate')
  }
}

async function changeActive(active: boolean) {
  if (!candidate.value) {
    return
  }
  try {
    await changeUserActive(candidate.value.userId, active)
    loadCandidate()
  } catch {
    showError('Could not change the account')
  }
}

function onReset() {
  showReset.value = false
  showSuccess('Password reset')
}

onMounted(loadCandidate)
</script>
