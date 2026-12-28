<template>
  <form class="flex flex-col gap-4" novalidate @submit.prevent="save">
    <p>{{ userName }} will be logged out and has to use the new password.</p>
    <div class="flex flex-col gap-1">
      <label for="new-password">Create password</label>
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

<script setup lang="ts">
import { ref } from 'vue'
import Button from 'primevue/button'
import InputText from 'primevue/inputtext'
import Message from 'primevue/message'
import { resetPassword } from '@/services/users'
import FieldError from '@/components/FieldError.vue'
import { useForm } from '@/composables/useForm'

const props = defineProps<{
  userId: number
  userName: string
}>()
const emit = defineEmits(['saved', 'cancel'])

const password = ref('')
const { error, errors, saving, startSaving, showFormErrors } = useForm()

async function save() {
  startSaving()
  try {
    await resetPassword(props.userId, password.value)
    emit('saved')
  } catch (e) {
    showFormErrors(e, 'Could not reset the password')
  }
  saving.value = false
}
</script>
