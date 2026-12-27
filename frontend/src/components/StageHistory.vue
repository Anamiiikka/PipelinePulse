<template>
  <section>
    <h2 class="mb-3 text-lg font-semibold text-slate-800">Stage history</h2>
    <Timeline :value="history">
      <template #content="{ item }">
        <p class="font-medium">
          <span v-if="item.fromStage">{{ stageLabel(item.fromStage) }} to </span>{{ stageLabel(item.toStage) }}
        </p>
        <p>{{ item.reason }}</p>
        <p class="mb-3 text-sm text-slate-500">{{ item.changedBy }}, {{ formatDate(item.changedAt) }}</p>
      </template>
    </Timeline>
  </section>
</template>

<script setup lang="ts">
import Timeline from 'primevue/timeline'
import { formatDate, stageLabel } from '@/utils/format'
import type { StageChange } from '@/types'

defineProps<{
  history: StageChange[]
}>()
</script>
