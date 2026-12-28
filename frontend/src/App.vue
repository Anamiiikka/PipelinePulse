<template>
  <Toast />
  <ConfirmDialog />
  <RouterView />
</template>

<script setup lang="ts">
import { useRouter } from 'vue-router'
import type { AxiosError } from 'axios'
import ConfirmDialog from 'primevue/confirmdialog'
import Toast from 'primevue/toast'
import { useMessages } from '@/composables/useMessages'
import api from '@/services/api'
import { useAuthStore } from '@/stores/auth'

const router = useRouter()
const { showError } = useMessages()
const auth = useAuthStore()

function handleError(error: AxiosError) {
  if (error.response) {
    if (error.response.status === 401 && auth.user) {
      auth.user = null
      router.push('/login?expired=true')
    }
    if (error.response.status === 403) {
      showError("You don't have access")
    }
  }
  throw error
}

api.interceptors.response.use(null, handleError)
</script>
