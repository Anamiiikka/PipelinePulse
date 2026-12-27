<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useToast } from 'primevue/usetoast'
import Button from 'primevue/button'
import Card from 'primevue/card'
import Select from 'primevue/select'
import Textarea from 'primevue/textarea'
import { addActivity, getActivities } from '@/services/applications'
import { formatDate } from '@/utils/format'
import type { Activity, ActivityType } from '@/types'

const props = defineProps<{
  applicationId: number
}>()

const toast = useToast()
const types = [
  { value: 'NOTE', label: 'Note' },
  { value: 'CALL', label: 'Call' },
]
const activities = ref<Activity[]>([])
const type = ref<ActivityType>('NOTE')
const text = ref('')
const saving = ref(false)

async function loadActivities() {
  try {
    const response = await getActivities(props.applicationId)
    activities.value = response.data
  } catch {
    toast.add({ severity: 'error', summary: 'Could not load notes', life: 3000 })
  }
}

async function save() {
  saving.value = true
  try {
    await addActivity(props.applicationId, { type: type.value, text: text.value })
    text.value = ''
    await loadActivities()
  } catch (e: any) {
    toast.add({ severity: 'error', summary: e.response?.data?.message || 'Could not save', life: 3000 })
  }
  saving.value = false
}

onMounted(loadActivities)
</script>

<template>
  <Card>
    <template #title>Notes and calls</template>
    <template #content>
      <form class="mb-4 flex flex-col gap-2" @submit.prevent="save">
        <Select v-model="type" :options="types" optionLabel="label" optionValue="value" class="w-32" />
        <Textarea v-model="text" rows="3" maxlength="2000" placeholder="Write a note or what was said on the call" required />
        <Button type="submit" label="Add" size="small" class="self-start" :loading="saving" />
      </form>
      <p v-if="activities.length === 0" class="text-slate-500">Nothing here yet.</p>
      <ul class="flex flex-col gap-3">
        <li v-for="activity in activities" :key="activity.id" class="border-l-2 border-slate-300 pl-3">
          <p class="font-medium">
            <span v-if="activity.type === 'CALL'">Call</span>
            <span v-else>Note</span>
          </p>
          <p class="whitespace-pre-line">{{ activity.text }}</p>
          <p class="text-sm text-slate-500">{{ activity.createdBy }}, {{ formatDate(activity.createdAt) }}</p>
        </li>
      </ul>
    </template>
  </Card>
</template>
