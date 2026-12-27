<script setup lang="ts">
import InputNumber from 'primevue/inputnumber'
import InputText from 'primevue/inputtext'
import SkillSelect from './SkillSelect.vue'

const form = defineModel({ type: Object, required: true })
</script>

<template>
  <div class="flex flex-col gap-1">
    <label for="phone">Phone</label>
    <InputText id="phone" v-model="form.phone" type="tel" maxlength="20" required />
  </div>
  <div class="flex flex-col gap-1">
    <label for="experience">Years of experience</label>
    <InputNumber v-model="form.experienceYears" inputId="experience" :min="0" :max="60" required />
  </div>
  <div class="flex flex-col gap-1">
    <label for="resume">Resume link</label>
    <InputText id="resume" v-model="form.resumeLink" type="url" maxlength="500" placeholder="https://" required />
  </div>
  <div class="flex flex-col gap-1">
    <span>Skills</span>
    <SkillSelect v-model="form.skillIds" />
  </div>
</template>
