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
import { useToast } from 'primevue/usetoast'
import Button from 'primevue/button'
import Card from 'primevue/card'
import InputNumber from 'primevue/inputnumber'
import { getStageLimits, updateStageLimit } from '@/services/dashboard'
import { stageLabel } from '@/utils/format'
import { getMessage } from '@/utils/errors'
import type { StageLimit } from '@/types'

const toast = useToast()
const limits = ref<StageLimit[]>([])

async function loadLimits() {
  try {
    const response = await getStageLimits()
    limits.value = response.data
  } catch {
    toast.add({ severity: 'error', summary: 'Could not load the limits', life: 3000 })
  }
}

async function save(limit: StageLimit) {
  try {
    await updateStageLimit(limit.stage, limit.maxDays)
    toast.add({ severity: 'success', summary: 'Limit saved', life: 3000 })
  } catch (e) {
    toast.add({ severity: 'error', summary: getMessage(e, 'Could not save the limit'), life: 3000 })
  }
}

onMounted(loadLimits)
</script>
