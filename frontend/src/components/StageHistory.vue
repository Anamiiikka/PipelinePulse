<script setup lang="ts">
import Card from 'primevue/card'
import Timeline from 'primevue/timeline'
import { formatDate, stageLabel } from '@/utils/format'
import type { StageChange } from '@/types'

defineProps<{
  history: StageChange[]
}>()
</script>

<template>
  <Card>
    <template #title>Stage history</template>
    <template #content>
      <Timeline :value="history">
        <template #content="{ item }">
          <p class="font-medium">
            <span v-if="item.fromStage">{{ stageLabel(item.fromStage) }} to </span>{{ stageLabel(item.toStage) }}
          </p>
          <p>{{ item.reason }}</p>
          <p class="mb-3 text-sm text-slate-500">{{ item.changedBy }}, {{ formatDate(item.changedAt) }}</p>
        </template>
      </Timeline>
    </template>
  </Card>
</template>
