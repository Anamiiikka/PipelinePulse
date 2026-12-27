<script setup lang="ts">
import { ref } from 'vue'
import Button from 'primevue/button'
import InputText from 'primevue/inputtext'
import Message from 'primevue/message'
import { addRecruiter } from '@/services/users'
import FieldError from '@/components/FieldError.vue'
import { getErrorMessage, getFieldErrors } from '@/utils/errors'
import type { FieldErrors, RecruiterFormData } from '@/types'

const emit = defineEmits(['saved', 'cancel'])

const form = ref<RecruiterFormData>({ name: '', email: '', password: '' })
const error = ref('')
const errors = ref<FieldErrors>({})
const saving = ref(false)

async function save() {
  error.value = ''
  errors.value = {}
  saving.value = true
  try {
    await addRecruiter(form.value)
    emit('saved')
  } catch (e) {
    errors.value = getFieldErrors(e)
    error.value = getErrorMessage(e, 'Could not add the recruiter')
  }
  saving.value = false
}
</script>

<template>
  <form class="flex flex-col gap-4" novalidate @submit.prevent="save">
    <div class="flex flex-col gap-1">
      <label for="name">Name</label>
      <InputText id="name" v-model="form.name" maxlength="100" />
      <FieldError :text="errors.name" />
    </div>
    <div class="flex flex-col gap-1">
      <label for="email">Email</label>
      <InputText id="email" v-model="form.email" type="email" autocomplete="off" />
      <FieldError :text="errors.email" />
    </div>
    <div class="flex flex-col gap-1">
      <label for="password">Temporary password</label>
      <InputText id="password" v-model="form.password" minlength="8" maxlength="72" autocomplete="off" />
      <FieldError :text="errors.password" />
      <small class="text-slate-500">At least 8 characters. Give it to the recruiter in person.</small>
    </div>
    <Message v-if="error" severity="error">{{ error }}</Message>
    <div class="flex justify-end gap-2">
      <Button type="button" label="Cancel" severity="secondary" @click="emit('cancel')" />
      <Button type="submit" label="Add" :loading="saving" />
    </div>
  </form>
</template>
