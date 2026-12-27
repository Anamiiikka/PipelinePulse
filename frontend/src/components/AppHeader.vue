<script setup lang="ts">
import { computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useToast } from 'primevue/usetoast'
import Badge from 'primevue/badge'
import Button from 'primevue/button'
import Menubar from 'primevue/menubar'
import { useAuthStore } from '@/stores/auth'
import { useUpdatesStore } from '@/stores/updates'

const router = useRouter()
const toast = useToast()
const auth = useAuthStore()
const updates = useUpdatesStore()

const staffLinks = [
  { label: 'Dashboard', to: '/dashboard' },
  { label: 'Needs Attention', to: '/attention' },
  { label: 'Jobs', to: '/jobs' },
  { label: 'Candidates', to: '/candidates' },
  { label: 'Pipeline', to: '/pipeline' },
  { label: 'Interviews', to: '/interviews' },
]
const adminLinks = staffLinks.concat({ label: 'Team', to: '/team' })
const candidateLinks = [
  { label: 'Open jobs', to: '/careers' },
  { label: 'My applications', to: '/my/applications' },
  { label: 'Updates', to: '/my/updates' },
  { label: 'My profile', to: '/my/profile' },
]
const publicLinks = [{ label: 'Open jobs', to: '/careers' }]

const links = computed(() => {
  if (auth.isAdmin) {
    return adminLinks
  }
  if (auth.isStaff) {
    return staffLinks
  }
  if (auth.isCandidate) {
    return candidateLinks
  }
  return publicLinks
})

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

<template>
  <nav>
    <Menubar :model="links" class="rounded-none border-x-0 border-t-0 px-6">
      <template #start>
        <span class="mr-4 font-semibold">PipelinePulse</span>
      </template>
      <template #item="{ item, props }">
        <RouterLink :to="item.to" v-bind="props.action" active-class="font-semibold text-primary">
          {{ item.label }}
          <Badge v-if="item.label === 'Updates' && updates.unread > 0" :value="updates.unread" severity="danger" />
        </RouterLink>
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
    </Menubar>
  </nav>
</template>
