<script setup lang="ts">
import Message from 'primevue/message'

defineProps<{
  text?: string
}>()
</script>

<template>
  <Message v-if="text" severity="error" size="small" variant="simple">{{ text }}</Message>
</template>
