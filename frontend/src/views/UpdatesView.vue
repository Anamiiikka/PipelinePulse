<script setup lang="ts">
import { onMounted, ref } from 'vue'
import Card from 'primevue/card'
import Message from 'primevue/message'
import Tag from 'primevue/tag'
import { getMyUpdates, markUpdatesSeen } from '@/services/updates'
import { useUpdatesStore } from '@/stores/updates'
import { formatDate } from '@/utils/format'
import type { CandidateUpdate } from '@/types'

const store = useUpdatesStore()
const updates = ref<CandidateUpdate[]>([])
const loading = ref(true)
const error = ref('')

async function loadUpdates() {
  try {
    const response = await getMyUpdates()
    updates.value = response.data
    await markUpdatesSeen()
    await store.loadUnread()
  } catch {
    error.value = 'Could not load your updates'
  }
  loading.value = false
}

onMounted(loadUpdates)
</script>

<template>
  <h1 class="mb-4 text-2xl font-semibold text-slate-800">Updates</h1>
  <Message v-if="error" severity="error">{{ error }}</Message>
  <p v-else-if="loading">Loading...</p>
  <p v-else-if="updates.length === 0">You have no updates yet.</p>
  <ul class="flex flex-col gap-3">
    <li v-for="update in updates" :key="update.id">
      <Card>
        <template #content>
          <Tag v-if="!update.seenAt" value="New" severity="success" class="mb-1" />
          <p>{{ update.message }}</p>
          <p class="text-sm text-slate-500">{{ formatDate(update.createdAt) }}</p>
        </template>
      </Card>
    </li>
  </ul>
</template>
