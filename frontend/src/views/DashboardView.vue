<template>
  <h1 class="mb-4 text-2xl font-semibold text-slate-800">Dashboard</h1>
  <h2 class="mb-2 text-lg font-semibold">Applications in each stage</h2>
  <div class="grid grid-cols-2 gap-4 md:grid-cols-4">
    <Card v-for="item in counts" :key="item.stage">
      <template #content>
        <p class="text-slate-600">{{ stageLabel(item.stage) }}</p>
        <p class="text-3xl font-semibold text-slate-800">{{ item.count }}</p>
      </template>
    </Card>
  </div>
  <div class="mt-6">
    <InterviewLists />
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useToast } from 'primevue/usetoast'
import Card from 'primevue/card'
import InterviewLists from '@/components/InterviewLists.vue'
import { getStageCounts } from '@/services/dashboard'
import { stageLabel } from '@/utils/format'
import type { StageCount } from '@/types'

const toast = useToast()
const counts = ref<StageCount[]>([])

async function loadCounts() {
  try {
    const response = await getStageCounts()
    counts.value = response.data
  } catch {
    toast.add({ severity: 'error', summary: 'Could not load the dashboard', life: 3000 })
  }
}

onMounted(loadCounts)
</script>
