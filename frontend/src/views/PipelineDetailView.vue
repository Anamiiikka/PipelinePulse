<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import { useConfirm } from 'primevue/useconfirm'
import { useToast } from 'primevue/usetoast'
import Button from 'primevue/button'
import Card from 'primevue/card'
import InputText from 'primevue/inputtext'
import Message from 'primevue/message'
import Select from 'primevue/select'
import Tag from 'primevue/tag'
import ActivityPanel from '@/components/ActivityPanel.vue'
import InterviewPanel from '@/components/InterviewPanel.vue'
import StageHistory from '@/components/StageHistory.vue'
import StageTag from '@/components/StageTag.vue'
import UpdatesPanel from '@/components/UpdatesPanel.vue'
import { changeStage, getApplication, getHistory, moveToNextStage } from '@/services/applications'
import { getApplicationUpdates } from '@/services/updates'
import { formatDate, stageLabel, stages } from '@/utils/format'
import type { ApplicationDetail, CandidateUpdate, Stage, StageChange } from '@/types'

const route = useRoute()
const confirm = useConfirm()
const toast = useToast()
const application = ref<ApplicationDetail | null>(null)
const history = ref<StageChange[]>([])
const updates = ref<CandidateUpdate[]>([])
const newStage = ref<Stage | null>(null)
const reason = ref('')
const error = ref('')
const saving = ref(false)

const isClosed = computed(() => {
  if (!application.value) {
    return false
  }
  return application.value.stage === 'PLACED' || application.value.stage === 'REJECTED'
})

async function loadApplication() {
  try {
    const response = await getApplication(Number(route.params.id))
    application.value = response.data
    const historyResponse = await getHistory(Number(route.params.id))
    history.value = historyResponse.data
    const updatesResponse = await getApplicationUpdates(Number(route.params.id))
    updates.value = updatesResponse.data
  } catch (e: any) {
    error.value = e.response?.data?.message || 'Could not load the application'
  }
}

async function saveNextStage() {
  saving.value = true
  try {
    await moveToNextStage(Number(route.params.id))
  } catch (e: any) {
    toast.add({ severity: 'error', summary: e.response?.data?.message || 'Could not move the application', life: 3000 })
  }
  await loadApplication()
  saving.value = false
}

async function saveStage(stage: Stage, reasonText: string) {
  saving.value = true
  try {
    await changeStage(Number(route.params.id), stage, reasonText)
    newStage.value = null
    reason.value = ''
  } catch (e: any) {
    toast.add({ severity: 'error', summary: e.response?.data?.message || 'Could not change the stage', life: 3000 })
  }
  await loadApplication()
  saving.value = false
}

function askFirst(stage: Stage, action: () => void) {
  confirm.require({
    header: 'Final decision',
    message: `Move this application to ${stageLabel(stage)}?`,
    acceptLabel: 'Yes',
    rejectLabel: 'Cancel',
    accept: action,
  })
}

function onNext() {
  if (application.value && application.value.stage === 'OFFER') {
    askFirst('PLACED', saveNextStage)
  } else {
    saveNextStage()
  }
}

function onReject() {
  askFirst('REJECTED', () => saveStage('REJECTED', 'Rejected by recruiter'))
}

function onChangeStage() {
  if (!newStage.value) {
    return
  }
  if (newStage.value === 'PLACED' || newStage.value === 'REJECTED') {
    askFirst(newStage.value, () => saveStage(newStage.value as Stage, reason.value))
  } else {
    saveStage(newStage.value, reason.value)
  }
}

onMounted(loadApplication)
</script>

<template>
  <RouterLink to="/pipeline" class="text-primary">Back to pipeline</RouterLink>
  <Message v-if="error" severity="error" class="mt-4">{{ error }}</Message>

  <div v-if="application" class="mt-4 flex flex-col gap-4">
    <Card>
      <template #content>
        <div class="flex flex-wrap items-center gap-3">
          <h1 class="text-2xl font-semibold text-slate-800">{{ application.candidate.name }}</h1>
          <StageTag :stage="application.stage" />
          <div v-if="!isClosed" class="ml-auto flex gap-2">
            <Button label="Move to next stage" :disabled="saving" @click="onNext" />
            <Button label="Reject" severity="danger" outlined :disabled="saving" @click="onReject" />
          </div>
        </div>
        <p class="mt-1 text-slate-600">
          Applied on {{ formatDate(application.createdAt) }}, in this stage since
          {{ formatDate(application.stageEnteredAt) }}
        </p>
        <form class="mt-4 flex flex-wrap gap-2" @submit.prevent="onChangeStage">
          <Select
            v-model="newStage"
            :options="stages"
            optionLabel="label"
            optionValue="value"
            placeholder="Pick any stage"
            class="w-48"
          />
          <InputText v-model="reason" placeholder="Reason (optional)" maxlength="255" class="w-64" />
          <Button type="submit" label="Change stage" severity="secondary" :disabled="!newStage || saving" />
        </form>
      </template>
    </Card>

    <div class="grid gap-4 md:grid-cols-2">
      <Card>
        <template #title>Candidate</template>
        <template #content>
          <p>Email: {{ application.candidate.email }}</p>
          <p>Phone: {{ application.candidate.phone }}</p>
          <p>Experience: {{ application.candidate.experienceYears }} years</p>
          <p>
            Resume:
            <a :href="application.candidate.resumeLink" target="_blank" rel="noopener" class="text-primary">Open resume</a>
          </p>
          <div class="mt-2 flex flex-wrap gap-1">
            <Tag v-for="skill in application.candidate.skills" :key="skill.id" :value="skill.name" severity="secondary" />
          </div>
          <template v-if="application.coverNote">
            <h3 class="mt-4 font-semibold">Cover note</h3>
            <p class="whitespace-pre-line">{{ application.coverNote }}</p>
          </template>
        </template>
      </Card>
      <Card>
        <template #title>Job</template>
        <template #content>
          <p class="font-medium">{{ application.job.title }}</p>
          <p class="text-slate-600">{{ application.job.location }}</p>
          <p class="mt-2 whitespace-pre-line">{{ application.job.description }}</p>
          <div class="mt-2 flex flex-wrap gap-1">
            <Tag v-for="skill in application.job.skills" :key="skill.id" :value="skill.name" severity="secondary" />
          </div>
        </template>
      </Card>
      <InterviewPanel
        :applicationId="application.id"
        :isClosed="isClosed"
        @changed="loadApplication"
        @reject="onReject"
      />
      <StageHistory :history="history" />
      <ActivityPanel :applicationId="application.id" />
      <UpdatesPanel :updates="updates" />
    </div>
  </div>
</template>
