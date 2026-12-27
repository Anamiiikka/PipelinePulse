<template>
  <Toolbar class="rounded-none border-x-0 border-t-0 px-6">
    <template #start>
      <nav class="flex flex-wrap items-center gap-6">
        <span class="font-semibold">PipelinePulse</span>
        <template v-if="auth.isStaff">
          <RouterLink to="/dashboard">Dashboard</RouterLink>
          <RouterLink to="/attention">Needs Attention</RouterLink>
          <RouterLink to="/jobs">Jobs</RouterLink>
          <RouterLink to="/candidates">Candidates</RouterLink>
          <RouterLink to="/pipeline">Pipeline</RouterLink>
          <RouterLink to="/interviews">Interviews</RouterLink>
          <RouterLink v-if="auth.isAdmin" to="/team">Team</RouterLink>
        </template>
        <RouterLink v-else to="/careers">Open jobs</RouterLink>
        <template v-if="auth.isCandidate">
          <RouterLink to="/my/applications">My applications</RouterLink>
          <RouterLink to="/my/updates">
            Updates
            <Badge v-if="updates.unread > 0" :value="updates.unread" severity="danger" />
          </RouterLink>
          <RouterLink to="/my/profile">My profile</RouterLink>
        </template>
      </nav>
    </template>
    <template #end>
      <div v-if="auth.user" class="flex items-center gap-4">
        <span class="text-sm">{{ auth.user.name }}</span>
        <Button label="Log out" size="small" severity="secondary" outlined @click="logout" />
      </div>
      <div v-else class="flex gap-4">
        <RouterLink to="/login" class="text-primary">Log in</RouterLink>
        <RouterLink to="/register" class="text-primary">Sign up</RouterLink>
      </div>
    </template>
  </Toolbar>
</template>

<script setup lang="ts">
import { onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useToast } from 'primevue/usetoast'
import Badge from 'primevue/badge'
import Button from 'primevue/button'
import Toolbar from 'primevue/toolbar'
import { useAuthStore } from '@/stores/auth'
import { useUpdatesStore } from '@/stores/updates'

const router = useRouter()
const toast = useToast()
const auth = useAuthStore()
const updates = useUpdatesStore()

async function logout() {
  try {
    await auth.logout()
    router.push('/login')
  } catch {
    toast.add({ severity: 'error', summary: 'Could not log out. Please try again.', life: 3000 })
  }
}

onMounted(() => {
  if (auth.isCandidate) {
    updates.loadUnread()
  }
})
</script>
