<template>
  <p>
    Resume:
    <a :href="link" target="_blank" rel="noopener" class="text-primary">Open resume</a>
  </p>
</template>

<script setup lang="ts">
defineProps<{
  link: string
}>()
</script>
