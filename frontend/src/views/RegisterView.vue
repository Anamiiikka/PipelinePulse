<template>
  <main class="flex min-h-screen items-center justify-center bg-slate-50 p-4">
    <Card class="w-full max-w-md">
      <template #content>
        <form class="flex flex-col gap-4" novalidate @submit.prevent="register">
          <h1 class="text-2xl font-semibold text-slate-800">Create your account</h1>
          <div class="flex flex-col gap-1">
            <label for="name">Name</label>
            <InputText id="name" v-model="form.name" maxlength="100" autocomplete="name" />
            <FieldError :text="errors.name" />
          </div>
          <div class="flex flex-col gap-1">
            <label for="email">Email</label>
            <InputText id="email" v-model="form.email" type="email" autocomplete="username" />
            <FieldError :text="errors.email" />
          </div>
          <div class="flex flex-col gap-1">
            <label for="password">Password</label>
            <InputText
              id="password"
              v-model="form.password"
              type="password"
              minlength="8"
              maxlength="72"
              autocomplete="new-password"
            />
            <FieldError :text="errors.password" />
          </div>
          <ProfileFields :form="form" :errors="errors" />
          <Message v-if="error" severity="error">{{ error }}</Message>
          <Button type="submit" label="Sign up" :loading="loading" />
          <p class="text-sm">
            Already have an account?
            <RouterLink :to="{ path: '/login', query: { redirect: route.query.redirect } }" class="text-primary">Log in</RouterLink>
          </p>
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
import ProfileFields from '@/components/ProfileFields.vue'
import { useAuthStore } from '@/stores/auth'
import FieldError from '@/components/FieldError.vue'
import { getFieldErrors, getFormMessage } from '@/utils/errors'
import type { FieldErrors, RegisterFormData } from '@/types'

const route = useRoute()
const router = useRouter()
const auth = useAuthStore()

const form = ref<RegisterFormData>({
  name: '',
  email: '',
  password: '',
  phone: '',
  experienceYears: 0,
  resumeLink: '',
  skillIds: [],
  newSkills: [],
})
const error = ref('')
const errors = ref<FieldErrors>({})
const loading = ref(false)

async function register() {
  error.value = ''
  errors.value = {}
  loading.value = true
  try {
    await auth.register(form.value)
    if (route.query.redirect) {
      router.push(String(route.query.redirect))
    } else {
      router.push('/careers')
    }
  } catch (e) {
    errors.value = getFieldErrors(e)
    error.value = getFormMessage(e, 'Something went wrong')
  }
  loading.value = false
}
</script>
