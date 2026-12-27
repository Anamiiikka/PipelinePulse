<script setup lang="ts">
import { useRouter } from 'vue-router'
import Button from 'primevue/button'
import { useAuthStore } from '@/stores/auth'

const router = useRouter()
const auth = useAuthStore()

async function logout() {
  await auth.logout()
  router.push('/login')
}
</script>

<template>
  <div class="min-h-screen bg-slate-50">
    <header class="flex items-center gap-6 bg-white px-6 py-3 shadow">
      <span class="text-lg font-semibold text-slate-800">PipelinePulse</span>
      <nav class="flex flex-1 gap-4">
        <RouterLink to="/careers">Open jobs</RouterLink>
        <RouterLink to="/my/applications" active-class="font-semibold text-primary">My applications</RouterLink>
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
