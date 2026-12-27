<script setup lang="ts">
import { ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import Button from 'primevue/button'
import InputText from 'primevue/inputtext'
import Message from 'primevue/message'
import { useAuthStore } from '@/stores/auth'

const route = useRoute()
const router = useRouter()
const auth = useAuthStore()

const email = ref('')
const password = ref('')
const error = ref('')
const loading = ref(false)

if (route.query.expired) {
  error.value = 'Session expired. Please log in again.'
}

async function login() {
  error.value = ''
  loading.value = true
  try {
    await auth.login(email.value, password.value)
    if (auth.isCandidate && route.query.redirect) {
      router.push(String(route.query.redirect))
    } else {
      router.push(auth.home)
    }
  } catch (e: any) {
    error.value = e.response?.data?.message || 'Something went wrong'
  }
  loading.value = false
}
</script>

<template>
  <main class="flex min-h-screen items-center justify-center bg-slate-50 p-4">
    <form class="flex w-full max-w-sm flex-col gap-4 rounded-lg bg-white p-6 shadow" @submit.prevent="login">
      <h1 class="text-2xl font-semibold text-slate-800">PipelinePulse</h1>
      <Message v-if="error" severity="error">{{ error }}</Message>
      <div class="flex flex-col gap-1">
        <label for="email">Email</label>
        <InputText id="email" v-model="email" type="email" autocomplete="username" required />
      </div>
      <div class="flex flex-col gap-1">
        <label for="password">Password</label>
        <InputText id="password" v-model="password" type="password" autocomplete="current-password" required />
      </div>
      <Button type="submit" label="Log in" :loading="loading" />
      <p class="text-sm">
        New here?
        <RouterLink :to="{ path: '/register', query: { redirect: route.query.redirect } }" class="text-primary">
          Create an account
        </RouterLink>
      </p>
      <RouterLink to="/careers" class="text-sm text-primary">See open jobs</RouterLink>
    </form>
  </main>
</template>
