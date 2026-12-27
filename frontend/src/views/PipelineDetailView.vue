<template>
  <RouterLink to="/pipeline" class="text-primary">Back to pipeline</RouterLink>
  <Message v-if="error" severity="error" class="mt-4">{{ error }}</Message>

  <div v-if="application" class="mt-4">
    <header class="border-b border-slate-300 pb-6">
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
    </header>

    <div class="mt-6 grid gap-10 lg:grid-cols-3">
      <div class="flex min-w-0 flex-col gap-10 lg:col-span-2">
        <section v-if="application.coverNote">
          <h2 class="mb-3 text-lg font-semibold text-slate-800">Cover note</h2>
          <p class="whitespace-pre-line">{{ application.coverNote }}</p>
        </section>
        <InterviewPanel
          :applicationId="application.id"
          :isClosed="isClosed"
          @changed="loadApplication"
          @reject="onReject"
        />
        <ActivityPanel :applicationId="application.id" />
        <UpdatesPanel :updates="updates" />
      </div>

      <aside class="flex min-w-0 flex-col gap-8 lg:border-l lg:border-slate-300 lg:pl-8">
        <section>
          <h2 class="mb-3 text-lg font-semibold text-slate-800">Candidate</h2>
          <p class="break-words">{{ application.candidate.email }}</p>
          <p>{{ application.candidate.phone }}</p>
          <p>{{ application.candidate.experienceYears }} years of experience</p>
          <ResumeLink :link="application.candidate.resumeLink" />
          <p class="mt-2 text-slate-600">
            Skills: {{ application.candidate.skills.map((skill) => skill.name).join(', ') }}
          </p>
        </section>
        <section>
          <h2 class="mb-3 text-lg font-semibold text-slate-800">Job</h2>
          <p class="font-medium">{{ application.job.title }}, {{ application.job.location }}</p>
          <p class="mt-2 whitespace-pre-line">{{ application.job.description }}</p>
          <p class="mt-2 text-slate-600">
            Skills: {{ application.job.skills.map((skill) => skill.name).join(', ') }}
          </p>
        </section>
        <StageHistory :history="history" />
      </aside>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import { useConfirm } from 'primevue/useconfirm'
import { useToast } from 'primevue/usetoast'
import Button from 'primevue/button'
import InputText from 'primevue/inputtext'
import Message from 'primevue/message'
import Select from 'primevue/select'
import ActivityPanel from '@/components/ActivityPanel.vue'
import InterviewPanel from '@/components/InterviewPanel.vue'
import ResumeLink from '@/components/ResumeLink.vue'
import StageHistory from '@/components/StageHistory.vue'
import StageTag from '@/components/StageTag.vue'
import UpdatesPanel from '@/components/UpdatesPanel.vue'
import { changeStage, getApplication, getHistory, moveToNextStage } from '@/services/applications'
import { getApplicationUpdates } from '@/services/updates'
import { getMessage } from '@/utils/errors'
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
  } catch (e) {
    error.value = getMessage(e, 'Could not load the application')
  }
}

async function saveNextStage() {
  saving.value = true
  try {
    await moveToNextStage(Number(route.params.id))
  } catch (e) {
    toast.add({ severity: 'error', summary: getMessage(e, 'Could not move the application'), life: 3000 })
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
  } catch (e) {
    toast.add({ severity: 'error', summary: getMessage(e, 'Could not change the stage'), life: 3000 })
  }
  await loadApplication()
  saving.value = false
}

function askFirst(stage: Stage, reasonText: string) {
  confirm.require({
    header: 'Final decision',
    message: `Move this application to ${stageLabel(stage)}?`,
    acceptLabel: 'Yes',
    rejectLabel: 'Cancel',
    accept() {
      saveStage(stage, reasonText)
    },
  })
}

function onNext() {
  if (application.value && application.value.stage === 'OFFER') {
    askFirst('PLACED', 'Moved to next stage')
  } else {
    saveNextStage()
  }
}

function onReject() {
  askFirst('REJECTED', 'Rejected by recruiter')
}

function onChangeStage() {
  if (!newStage.value) {
    return
  }
  if (newStage.value === 'PLACED' || newStage.value === 'REJECTED') {
    askFirst(newStage.value, reason.value)
  } else {
    saveStage(newStage.value, reason.value)
  }
}

onMounted(loadApplication)
</script>
