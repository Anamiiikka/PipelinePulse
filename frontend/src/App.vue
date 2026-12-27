<script setup lang="ts">
import { useRouter } from 'vue-router'
import { useToast } from 'primevue/usetoast'
import ConfirmDialog from 'primevue/confirmdialog'
import Toast from 'primevue/toast'
import api from '@/services/api'
import { useAuthStore } from '@/stores/auth'

const router = useRouter()
const toast = useToast()
const auth = useAuthStore()

api.interceptors.response.use(null, (error) => {
  const status = error.response?.status
  if (status === 401 && auth.user) {
    auth.user = null
    router.push('/login?expired=true')
  }
  if (status === 403) {
    toast.add({ severity: 'error', summary: "You don't have access", life: 3000 })
  }
  return Promise.reject(error)
})
</script>

<template>
  <Toast />
  <ConfirmDialog />
  <RouterView />
</template>
