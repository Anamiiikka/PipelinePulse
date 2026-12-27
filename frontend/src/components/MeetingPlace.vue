<template>
  <span v-if="mode === 'ONLINE'">Online</span>
  <span v-else>In person<span v-if="place">, {{ place }}</span></span>
</template>

<script setup lang="ts">
import type { InterviewMode } from '@/types'

defineProps<{
  mode: InterviewMode
  place: string | null
}>()
</script>
