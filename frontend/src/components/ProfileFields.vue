<template>
  <div class="flex flex-col gap-1">
    <label for="phone">Phone</label>
    <InputText id="phone" v-model="form.phone" type="tel" maxlength="20" />
    <FieldError :text="errors.phone" />
  </div>
  <div class="flex flex-col gap-1">
    <label for="experience">Years of experience</label>
    <InputNumber v-model="form.experienceYears" inputId="experience" :min="0" :max="60" />
    <FieldError :text="errors.experienceYears" />
  </div>
  <div class="flex flex-col gap-1">
    <label for="resume">Resume link</label>
    <InputText id="resume" v-model="form.resumeLink" type="url" maxlength="500" placeholder="https://" />
    <FieldError :text="errors.resumeLink" />
  </div>
  <div class="flex flex-col gap-1">
    <span>Skills</span>
    <SkillSelect :form="form" />
    <FieldError :text="errors.skillIds" />
    <FieldError :text="errors.newSkills" />
  </div>
</template>

<script setup lang="ts">
import InputNumber from 'primevue/inputnumber'
import InputText from 'primevue/inputtext'
import FieldError from './FieldError.vue'
import SkillSelect from './SkillSelect.vue'
import type { FieldErrors, ProfileFormData } from '@/types'

defineProps<{
  form: ProfileFormData
  errors: FieldErrors
}>()
</script>
