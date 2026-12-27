<script setup lang="ts">
import { onMounted } from 'vue'
import { useRouter } from 'vue-router'
import Badge from 'primevue/badge'
import Button from 'primevue/button'
import { useAuthStore } from '@/stores/auth'
import { useUpdatesStore } from '@/stores/updates'

const router = useRouter()
const auth = useAuthStore()
const updates = useUpdatesStore()

async function logout() {
  await auth.logout()
  router.push('/login')
}

onMounted(updates.loadUnread)
</script>

<template>
  <div class="min-h-screen bg-slate-50">
    <header class="flex items-center gap-6 bg-white px-6 py-3 shadow">
      <span class="text-lg font-semibold text-slate-800">PipelinePulse</span>
      <nav class="flex flex-1 gap-4">
        <RouterLink to="/careers">Open jobs</RouterLink>
        <RouterLink to="/my/applications" active-class="font-semibold text-primary">My applications</RouterLink>
        <RouterLink to="/my/updates" active-class="font-semibold text-primary">
          Updates <Badge v-if="updates.unread > 0" :value="updates.unread" severity="danger" />
        </RouterLink>
        <RouterLink to="/my/profile" active-class="font-semibold text-primary">My profile</RouterLink>
      </nav>
      <span class="text-sm text-slate-600">{{ auth.user?.name }}</span>
      <Button label="Log out" size="small" severity="secondary" @click="logout" />
    </header>
    <main class="mx-auto max-w-4xl p-6">
      <RouterView />
    </main>
  </div>
</template>
