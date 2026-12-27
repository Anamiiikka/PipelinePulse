<script setup lang="ts">
import { useAuthStore } from '@/stores/auth'

const auth = useAuthStore()
</script>

<template>
  <div class="min-h-screen bg-slate-50">
    <header class="flex items-center gap-6 bg-white px-6 py-3 shadow">
      <span class="text-lg font-semibold text-slate-800">PipelinePulse</span>
      <nav class="flex flex-1 gap-4">
        <RouterLink to="/careers" active-class="font-semibold text-primary">Open jobs</RouterLink>
      </nav>
      <RouterLink v-if="auth.isCandidate" to="/my/applications" class="text-primary">My applications</RouterLink>
      <RouterLink v-else-if="auth.isStaff" to="/dashboard" class="text-primary">Back to staff pages</RouterLink>
      <template v-else>
        <RouterLink to="/login" class="text-primary">Log in</RouterLink>
        <RouterLink to="/register" class="text-primary">Sign up</RouterLink>
      </template>
    </header>
    <main class="mx-auto max-w-4xl p-6">
      <RouterView />
    </main>
  </div>
</template>
