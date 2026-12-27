<template>
  <Toast />
  <ConfirmDialog />
  <RouterView />
</template>

<script setup lang="ts">
import { useRouter } from 'vue-router'
import type { AxiosError } from 'axios'
import { useToast } from 'primevue/usetoast'
import ConfirmDialog from 'primevue/confirmdialog'
import Toast from 'primevue/toast'
import api from '@/services/api'
import { useAuthStore } from '@/stores/auth'

const router = useRouter()
const toast = useToast()
const auth = useAuthStore()

function handleError(error: AxiosError) {
  if (error.response) {
    if (error.response.status === 401 && auth.user) {
      auth.user = null
      router.push('/login?expired=true')
    }
    if (error.response.status === 403) {
      toast.add({ severity: 'error', summary: "You don't have access", life: 3000 })
    }
  }
  throw error
}

api.interceptors.response.use(null, handleError)
</script>
