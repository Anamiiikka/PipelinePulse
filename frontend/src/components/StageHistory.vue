<script setup lang="ts">
import { formatDate, stageLabel } from '@/utils/format'
import type { StageChange } from '@/types'

defineProps<{
  history: StageChange[]
}>()
</script>

<template>
  <div class="rounded-lg bg-white p-6 shadow">
    <h2 class="mb-3 text-lg font-semibold">Stage history</h2>
    <ul class="flex flex-col gap-3">
      <li v-for="item in history" :key="item.id" class="border-l-2 border-slate-300 pl-3">
        <p class="font-medium">
          <span v-if="item.fromStage">{{ stageLabel(item.fromStage) }} to </span>{{ stageLabel(item.toStage) }}
        </p>
        <p>{{ item.reason }}</p>
        <p class="text-sm text-slate-500">{{ item.changedBy }}, {{ formatDate(item.changedAt) }}</p>
      </li>
    </ul>
  </div>
</template>
