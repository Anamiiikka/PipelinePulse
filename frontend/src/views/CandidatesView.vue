<template>
  <h1 class="mb-4 text-2xl font-semibold text-slate-800">Candidates</h1>

  <form class="mb-4 flex flex-wrap gap-2" @submit.prevent="applyFilters">
    <InputText v-model="search" placeholder="Search by name or email" class="w-64" />
    <Select
      v-model="skillId"
      :options="skills"
      optionLabel="name"
      optionValue="id"
      placeholder="Any skill"
      showClear
      filter
      class="w-56"
      @change="applyFilters"
    />
    <Button type="submit" label="Search" severity="secondary" />
  </form>

  <DataTable
    :value="candidates"
    :loading="loading"
    lazy
    paginator
    :rows="10"
    :first="page * 10"
    :totalRecords="total"
    @page="onPage"
  >
    <template #empty>No candidates found.</template>
    <Column header="Name">
      <template #body="{ data }">
        <RouterLink :to="`/candidates/${data.id}`" class="text-primary">{{ data.name }}</RouterLink>
      </template>
    </Column>
    <Column field="email" header="Email" />
    <Column field="experienceYears" header="Experience (years)" />
    <Column header="Skills">
      <template #body="{ data }">
        <div class="flex flex-wrap gap-1">
          <Tag v-for="skill in data.skills" :key="skill.id" :value="skill.name" severity="secondary" />
        </div>
      </template>
    </Column>
  </DataTable>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useToast } from 'primevue/usetoast'
import Button from 'primevue/button'
import Column from 'primevue/column'
import DataTable from 'primevue/datatable'
import type { DataTablePageEvent } from 'primevue/datatable'
import InputText from 'primevue/inputtext'
import Select from 'primevue/select'
import Tag from 'primevue/tag'
import { getCandidates } from '@/services/candidates'
import { getSkills } from '@/services/skills'
import type { Candidate, Skill } from '@/types'

const toast = useToast()
const candidates = ref<Candidate[]>([])
const total = ref(0)
const page = ref(0)
const search = ref('')
const skillId = ref<number | null>(null)
const skills = ref<Skill[]>([])
const loading = ref(true)

async function loadCandidates() {
  loading.value = true
  try {
    const response = await getCandidates({ search: search.value, skillId: skillId.value, page: page.value })
    candidates.value = response.data.candidates
    total.value = response.data.total
  } catch {
    toast.add({ severity: 'error', summary: 'Could not load candidates', life: 3000 })
  }
  loading.value = false
}

async function loadSkills() {
  try {
    const response = await getSkills()
    skills.value = response.data
  } catch {
    toast.add({ severity: 'error', summary: 'Could not load skills', life: 3000 })
  }
}

function applyFilters() {
  page.value = 0
  loadCandidates()
}

function onPage(event: DataTablePageEvent) {
  page.value = event.page
  loadCandidates()
}

onMounted(() => {
  loadCandidates()
  loadSkills()
})
</script>
