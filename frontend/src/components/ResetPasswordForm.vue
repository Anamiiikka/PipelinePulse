<script setup lang="ts">
import { ref } from 'vue'
import Button from 'primevue/button'
import InputText from 'primevue/inputtext'
import Message from 'primevue/message'
import { resetPassword } from '@/services/users'
import FieldError from '@/components/FieldError.vue'
import { getErrorMessage, getFieldErrors } from '@/utils/errors'
import type { FieldErrors } from '@/types'

const props = defineProps<{
  user: { id: number; name: string }
}>()
const emit = defineEmits(['saved', 'cancel'])

const password = ref('')
const error = ref('')
const errors = ref<FieldErrors>({})
const saving = ref(false)

async function save() {
  error.value = ''
  errors.value = {}
  saving.value = true
  try {
    await resetPassword(props.user.id, password.value)
    emit('saved')
  } catch (e) {
    errors.value = getFieldErrors(e)
    error.value = getErrorMessage(e, 'Could not reset the password')
  }
  saving.value = false
}
</script>

<template>
  <form class="flex flex-col gap-4" novalidate @submit.prevent="save">
    <p>{{ user.name }} will be logged out and has to use the new password.</p>
    <div class="flex flex-col gap-1">
      <label for="new-password">New temporary password</label>
      <InputText id="new-password" v-model="password" minlength="8" maxlength="72" autocomplete="off" />
      <FieldError :text="errors.password" />
    </div>
    <Message v-if="error" severity="error">{{ error }}</Message>
    <div class="flex justify-end gap-2">
      <Button type="button" label="Cancel" severity="secondary" @click="emit('cancel')" />
      <Button type="submit" label="Reset password" :loading="saving" />
    </div>
  </form>
</template>
