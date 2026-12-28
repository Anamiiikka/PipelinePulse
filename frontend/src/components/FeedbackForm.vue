<template>
  <form class="flex flex-col gap-4" novalidate @submit.prevent="save">
    <div class="flex flex-col gap-1">
      <span>Rating</span>
      <Rating v-model="form.rating" />
      <FieldError :text="errors.rating" />
    </div>
    <div class="flex flex-col gap-1">
      <label for="recommendation">Recommendation</label>
      <Select
        v-model="form.recommendation"
        labelId="recommendation"
        :options="recommendations"
        optionLabel="label"
        optionValue="value"
        placeholder="Hire or no hire"
      />
      <FieldError :text="errors.recommendation" />
    </div>
    <div class="flex flex-col gap-1">
      <label for="comments">Comments</label>
      <Textarea id="comments" v-model="form.comments" rows="4" maxlength="2000" />
      <FieldError :text="errors.comments" />
    </div>
    <Message v-if="error" severity="error">{{ error }}</Message>
    <div class="flex justify-end gap-2">
      <Button type="button" label="Close" severity="secondary" @click="emit('cancel')" />
      <Button type="submit" label="Save feedback" :loading="saving" />
    </div>
  </form>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import Button from 'primevue/button'
import Message from 'primevue/message'
import Rating from 'primevue/rating'
import Select from 'primevue/select'
import Textarea from 'primevue/textarea'
import { saveFeedback } from '@/services/interviews'
import FieldError from '@/components/FieldError.vue'
import { useForm } from '@/composables/useForm'
import type { FeedbackFormData, Interview } from '@/types'

const props = defineProps<{
  interview: Interview
}>()
const emit = defineEmits(['saved', 'cancel'])

const recommendations = [
  { value: 'HIRE', label: 'Hire' },
  { value: 'NO_HIRE', label: 'No hire' },
]
const form = ref<FeedbackFormData>({ rating: undefined, recommendation: null, comments: '' })
const { error, errors, saving, startSaving, showFormErrors } = useForm()

async function save() {
  startSaving()
  try {
    await saveFeedback(props.interview.id, form.value)
    emit('saved')
  } catch (e) {
    showFormErrors(e, 'Could not save the feedback')
  }
  saving.value = false
}
</script>
