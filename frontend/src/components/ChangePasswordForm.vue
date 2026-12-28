<template>
  <form class="flex flex-col gap-4" novalidate @submit.prevent="save">
    <div class="flex flex-col gap-1">
      <label for="current-password">Current password</label>
      <InputText
        id="current-password"
        v-model="form.currentPassword"
        type="password"
        autocomplete="current-password"
      />
      <FieldError :text="errors.currentPassword" />
    </div>
    <div class="flex flex-col gap-1">
      <label for="new-password">New password</label>
      <InputText
        id="new-password"
        v-model="form.newPassword"
        type="password"
        minlength="8"
        maxlength="72"
        autocomplete="new-password"
      />
      <FieldError :text="errors.newPassword" />
    </div>
    <Message v-if="error" severity="error">{{ error }}</Message>
    <div class="flex justify-end gap-2">
      <Button type="button" label="Cancel" severity="secondary" @click="emit('cancel')" />
      <Button type="submit" label="Change password" :loading="saving" />
    </div>
  </form>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import Button from 'primevue/button'
import InputText from 'primevue/inputtext'
import Message from 'primevue/message'
import { changePassword } from '@/services/users'
import FieldError from '@/components/FieldError.vue'
import { getFieldErrors, getFormMessage } from '@/utils/errors'
import type { ChangePasswordFormData, FieldErrors } from '@/types'

const emit = defineEmits(['saved', 'cancel'])

const form = ref<ChangePasswordFormData>({ currentPassword: '', newPassword: '' })
const error = ref('')
const errors = ref<FieldErrors>({})
const saving = ref(false)

async function save() {
  error.value = ''
  errors.value = {}
  saving.value = true
  try {
    await changePassword(form.value)
    emit('saved')
  } catch (e) {
    errors.value = getFieldErrors(e)
    error.value = getFormMessage(e, 'Could not change the password')
  }
  saving.value = false
}
</script>
