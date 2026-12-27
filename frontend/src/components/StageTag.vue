<script setup lang="ts">
import Tag from 'primevue/tag'
import { stageLabel } from '@/utils/format'
import type { Stage } from '@/types'

defineProps<{
  stage: Stage
}>()
</script>

<template>
  <Tag v-if="stage === 'PLACED'" :value="stageLabel(stage)" severity="success" />
  <Tag v-else-if="stage === 'REJECTED'" :value="stageLabel(stage)" severity="danger" />
  <Tag v-else :value="stageLabel(stage)" severity="secondary" />
</template>
