<script setup lang="ts">
import { ref } from 'vue'
import Button from 'primevue/button'
import InputText from 'primevue/inputtext'
import Message from 'primevue/message'
import { addRecruiter } from '@/services/users'
import type { RecruiterFormData } from '@/types'

const emit = defineEmits(['saved', 'cancel'])

const form = ref<RecruiterFormData>({ name: '', email: '', password: '' })
const error = ref('')
const saving = ref(false)

async function save() {
  error.value = ''
  saving.value = true
  try {
    await addRecruiter(form.value)
    emit('saved')
  } catch (e: any) {
    error.value = e.response?.data?.message || 'Could not add the recruiter'
  }
  saving.value = false
}
</script>

<template>
  <form class="flex flex-col gap-4" @submit.prevent="save">
    <Message v-if="error" severity="error">{{ error }}</Message>
    <div class="flex flex-col gap-1">
      <label for="name">Name</label>
      <InputText id="name" v-model="form.name" maxlength="100" required />
    </div>
    <div class="flex flex-col gap-1">
      <label for="email">Email</label>
      <InputText id="email" v-model="form.email" type="email" autocomplete="off" required />
    </div>
    <div class="flex flex-col gap-1">
      <label for="password">Temporary password</label>
      <InputText id="password" v-model="form.password" minlength="8" maxlength="72" autocomplete="off" required />
      <small class="text-slate-500">At least 8 characters. Give it to the recruiter in person.</small>
    </div>
    <div class="flex justify-end gap-2">
      <Button type="button" label="Cancel" severity="secondary" @click="emit('cancel')" />
      <Button type="submit" label="Add" :loading="saving" />
    </div>
  </form>
</template>
