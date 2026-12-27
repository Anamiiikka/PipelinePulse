<template>
  <section>
    <h2 class="mb-3 text-lg font-semibold text-slate-800">Candidate updates</h2>
    <p v-if="updates.length === 0" class="text-slate-500">Nothing sent to the candidate yet.</p>
    <ul>
      <li v-for="update in updates" :key="update.id" class="border-t border-slate-200 py-3">
        <p>{{ update.message }}</p>
        <p class="text-sm text-slate-500">
          {{ formatDate(update.createdAt) }},
          <span v-if="update.seenAt">seen {{ formatDate(update.seenAt) }}</span>
          <span v-else>not seen yet</span>
        </p>
      </li>
    </ul>
  </section>
</template>

<script setup lang="ts">
import { formatDate } from '@/utils/format'
import type { CandidateUpdate } from '@/types'

defineProps<{
  updates: CandidateUpdate[]
}>()
</script>
