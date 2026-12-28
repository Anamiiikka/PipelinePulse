<template>
  <h1 class="mb-2 text-2xl font-semibold text-slate-800">Stage limits</h1>
  <p class="mb-4 text-slate-600">
    Applications that stay in a stage longer than this many days show up in Needs Attention.
  </p>
  <Card class="max-w-md">
    <template #content>
      <div class="flex flex-col gap-3">
        <form v-for="limit in limits" :key="limit.stage" class="flex items-center gap-3" @submit.prevent="save(limit)">
          <label :for="limit.stage" class="flex-1">{{ stageLabel(limit.stage) }}</label>
          <InputNumber v-model="limit.maxDays" :inputId="limit.stage" :min="1" :max="365" inputClass="w-20" />
          <Button type="submit" label="Save" size="small" severity="secondary" />
        </form>
      </div>
    </template>
  </Card>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import Button from 'primevue/button'
import Card from 'primevue/card'
import InputNumber from 'primevue/inputnumber'
import { useMessages } from '@/composables/useMessages'
import { getStageLimits, updateStageLimit } from '@/services/dashboard'
import { stageLabel } from '@/utils/format'
import { getMessage } from '@/utils/errors'
import type { StageLimit } from '@/types'

const { showSuccess, showError } = useMessages()
const limits = ref<StageLimit[]>([])

async function loadLimits() {
  try {
    const response = await getStageLimits()
    limits.value = response.data
  } catch {
    showError('Could not load the limits')
  }
}

async function save(limit: StageLimit) {
  try {
    await updateStageLimit(limit.stage, limit.maxDays)
    showSuccess('Limit saved')
  } catch (e) {
    showError(getMessage(e, 'Could not save the limit'))
  }
}

onMounted(loadLimits)
</script>
