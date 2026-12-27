<template>
  <h1 class="mb-4 text-2xl font-semibold text-slate-800">My profile</h1>
  <Message v-if="error && !form" severity="error">{{ error }}</Message>
  <Card v-if="form" class="max-w-md">
    <template #content>
      <form class="flex flex-col gap-4" novalidate @submit.prevent="save">
        <div v-if="profile">
          <p class="font-semibold">{{ profile.name }}</p>
          <p class="text-slate-600">{{ profile.email }}</p>
        </div>
        <ProfileFields :form="form" :errors="errors" />
        <Message v-if="error" severity="error">{{ error }}</Message>
        <Button type="submit" label="Save" :loading="saving" />
      </form>
    </template>
  </Card>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useToast } from 'primevue/usetoast'
import Button from 'primevue/button'
import Card from 'primevue/card'
import Message from 'primevue/message'
import ProfileFields from '@/components/ProfileFields.vue'
import { getProfile, updateProfile } from '@/services/candidates'
import { getFieldErrors, getFormMessage } from '@/utils/errors'
import type { Candidate, FieldErrors, ProfileFormData } from '@/types'

const toast = useToast()
const profile = ref<Candidate | null>(null)
const form = ref<ProfileFormData | null>(null)
const error = ref('')
const errors = ref<FieldErrors>({})
const saving = ref(false)

async function loadProfile() {
  try {
    const response = await getProfile()
    profile.value = response.data
    const skillIds: number[] = []
    for (const skill of response.data.skills) {
      skillIds.push(skill.id)
    }
    form.value = {
      phone: response.data.phone,
      experienceYears: response.data.experienceYears,
      resumeLink: response.data.resumeLink,
      skillIds: skillIds,
      newSkills: [],
    }
  } catch {
    error.value = 'Could not load your profile'
  }
}

async function save() {
  if (!form.value) {
    return
  }
  error.value = ''
  errors.value = {}
  saving.value = true
  try {
    await updateProfile(form.value)
    toast.add({ severity: 'success', summary: 'Profile saved', life: 3000 })
    form.value = null
    await loadProfile()
  } catch (e) {
    errors.value = getFieldErrors(e)
    error.value = getFormMessage(e, 'Could not save your profile')
  }
  saving.value = false
}

onMounted(loadProfile)
</script>
