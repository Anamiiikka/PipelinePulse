<script setup lang="ts">
import type { InterviewMode } from '@/types'

defineProps<{
  mode: InterviewMode
  place: string | null
}>()
</script>

<template>
  <span v-if="mode === 'ONLINE'">
    Online<span v-if="place">, <a :href="place" target="_blank" rel="noopener" class="text-primary">Join meeting</a></span>
  </span>
  <span v-else>In person<span v-if="place">, {{ place }}</span></span>
</template>
