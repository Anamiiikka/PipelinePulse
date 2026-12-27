<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import { useToast } from 'primevue/usetoast'
import Button from 'primevue/button'
import Card from 'primevue/card'
import Dialog from 'primevue/dialog'
import Message from 'primevue/message'
import Tag from 'primevue/tag'
import ApplicationsTable from '@/components/ApplicationsTable.vue'
import ResetPasswordForm from '@/components/ResetPasswordForm.vue'
import { getCandidateApplications } from '@/services/applications'
import { getCandidate } from '@/services/candidates'
import { changeUserActive } from '@/services/users'
import { useAuthStore } from '@/stores/auth'
import type { Application, Candidate } from '@/types'

const route = useRoute()
const toast = useToast()
const auth = useAuthStore()
const candidate = ref<Candidate | null>(null)
const applications = ref<Application[]>([])
const error = ref('')
const showReset = ref(false)

async function loadCandidate() {
  try {
    const response = await getCandidate(Number(route.params.id))
    candidate.value = response.data
    const applicationsResponse = await getCandidateApplications(Number(route.params.id))
    applications.value = applicationsResponse.data
  } catch (e: any) {
    error.value = e.response?.data?.message || 'Could not load the candidate'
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
    toast.add({ severity: 'error', summary: 'Could not change the account', life: 3000 })
  }
}

function onReset() {
  showReset.value = false
  toast.add({ severity: 'success', summary: 'Password reset', life: 3000 })
}

onMounted(loadCandidate)
</script>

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
      <p>
        Resume:
        <a :href="candidate.resumeLink" target="_blank" rel="noopener" class="text-primary">Open resume</a>
      </p>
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
      :user="{ id: candidate.userId, name: candidate.name }"
      @saved="onReset"
      @cancel="showReset = false"
    />
  </Dialog>
</template>
