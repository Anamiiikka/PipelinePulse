<script setup lang="ts">
import { formatDate } from '@/utils/format'
import type { CandidateUpdate } from '@/types'

defineProps<{
  updates: CandidateUpdate[]
}>()
</script>

<template>
  <div class="rounded-lg bg-white p-6 shadow">
    <h2 class="mb-3 text-lg font-semibold">Candidate updates</h2>
    <p v-if="updates.length === 0" class="text-slate-500">Nothing sent to the candidate yet.</p>
    <ul class="flex flex-col gap-3">
      <li v-for="update in updates" :key="update.id" class="border-l-2 border-slate-300 pl-3">
        <p>{{ update.message }}</p>
        <p class="text-sm text-slate-500">
          {{ formatDate(update.createdAt) }},
          <span v-if="update.seenAt">seen {{ formatDate(update.seenAt) }}</span>
          <span v-else>not seen yet</span>
        </p>
      </li>
    </ul>
  </div>
</template>
