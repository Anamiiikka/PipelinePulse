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
import Button from 'primevue/button'
import Card from 'primevue/card'
import Message from 'primevue/message'
import { useMessages } from '@/composables/useMessages'
import ProfileFields from '@/components/ProfileFields.vue'
import { getProfile, updateProfile } from '@/services/candidates'
import { useForm } from '@/composables/useForm'
import type { Candidate, ProfileFormData } from '@/types'

const { showSuccess } = useMessages()
const profile = ref<Candidate | null>(null)
const form = ref<ProfileFormData | null>(null)
const { error, errors, saving, startSaving, showFormErrors } = useForm()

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
  startSaving()
  try {
    await updateProfile(form.value)
    showSuccess('Profile saved')
    form.value = null
    await loadProfile()
  } catch (e) {
    showFormErrors(e, 'Could not save your profile')
  }
  saving.value = false
}

onMounted(loadProfile)
</script>
