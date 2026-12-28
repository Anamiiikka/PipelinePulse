<template>
  <main class="flex min-h-screen items-center justify-center bg-slate-50 p-4">
    <Card class="w-full max-w-sm">
      <template #content>
        <form class="flex flex-col gap-4" novalidate @submit.prevent="login">
          <h1 class="text-2xl font-semibold text-slate-800">PipelinePulse</h1>
          <div class="flex flex-col gap-1">
            <label for="email">Email</label>
            <InputText id="email" v-model="email" type="email" autocomplete="username" />
            <FieldError :text="errors.email" />
          </div>
          <div class="flex flex-col gap-1">
            <label for="password">Password</label>
            <Password
              v-model="password"
              inputId="password"
              :inputProps="{ autocomplete: 'current-password' }"
              :feedback="false"
              toggleMask
              fluid
            />
            <FieldError :text="errors.password" />
          </div>
          <Message v-if="error" severity="error">{{ error }}</Message>
          <Button type="submit" label="Log in" :loading="loading" />
          <p class="text-sm">
            New here?
            <RouterLink :to="{ path: '/register', query: { redirect: route.query.redirect } }" class="text-primary">
              Create an account
            </RouterLink>
          </p>
          <RouterLink to="/careers" class="text-sm text-primary">See open jobs</RouterLink>
        </form>
      </template>
    </Card>
  </main>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import Button from 'primevue/button'
import Card from 'primevue/card'
import InputText from 'primevue/inputtext'
import Message from 'primevue/message'
import Password from 'primevue/password'
import { useAuthStore } from '@/stores/auth'
import FieldError from '@/components/FieldError.vue'
import { getFieldErrors, getFormMessage } from '@/utils/errors'
import type { FieldErrors } from '@/types'

const route = useRoute()
const router = useRouter()
const auth = useAuthStore()

const email = ref('')
const password = ref('')
const error = ref('')
const errors = ref<FieldErrors>({})
const loading = ref(false)

if (route.query.expired) {
  error.value = 'Session expired. Please log in again.'
}

async function login() {
  error.value = ''
  errors.value = {}
  loading.value = true
  try {
    await auth.login(email.value, password.value)
    if (auth.isCandidate && route.query.redirect) {
      router.push(String(route.query.redirect))
    } else {
      router.push(auth.home)
    }
  } catch (e) {
    errors.value = getFieldErrors(e)
    error.value = getFormMessage(e, 'Something went wrong')
  }
  loading.value = false
}
</script>
