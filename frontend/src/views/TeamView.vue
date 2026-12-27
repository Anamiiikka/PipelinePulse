<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useToast } from 'primevue/usetoast'
import Button from 'primevue/button'
import Column from 'primevue/column'
import DataTable from 'primevue/datatable'
import Dialog from 'primevue/dialog'
import Tag from 'primevue/tag'
import RecruiterForm from '@/components/RecruiterForm.vue'
import ResetPasswordForm from '@/components/ResetPasswordForm.vue'
import { changeUserActive, getRecruiters } from '@/services/users'
import type { User } from '@/types'

const toast = useToast()
const recruiters = ref<User[]>([])
const loading = ref(true)
const showAdd = ref(false)
const showReset = ref(false)
const selectedUser = ref<User | null>(null)

async function loadRecruiters() {
  loading.value = true
  try {
    const response = await getRecruiters()
    recruiters.value = response.data
  } catch {
    toast.add({ severity: 'error', summary: 'Could not load the team', life: 3000 })
  }
  loading.value = false
}

function onAdded() {
  showAdd.value = false
  toast.add({ severity: 'success', summary: 'Recruiter added', life: 3000 })
  loadRecruiters()
}

function openReset(user: User) {
  selectedUser.value = user
  showReset.value = true
}

function onReset() {
  showReset.value = false
  toast.add({ severity: 'success', summary: 'Password reset', life: 3000 })
}

async function changeActive(user: User, active: boolean) {
  try {
    await changeUserActive(user.id, active)
    loadRecruiters()
  } catch {
    toast.add({ severity: 'error', summary: 'Could not change the account', life: 3000 })
  }
}

onMounted(loadRecruiters)
</script>

<template>
  <div class="mb-4 flex items-center justify-between">
    <h1 class="text-2xl font-semibold text-slate-800">Team</h1>
    <Button label="Add recruiter" icon="pi pi-plus" @click="showAdd = true" />
  </div>

  <DataTable :value="recruiters" :loading="loading">
    <template #empty>No recruiters yet.</template>
    <Column field="name" header="Name" />
    <Column field="email" header="Email" />
    <Column header="Status">
      <template #body="{ data }">
        <Tag v-if="data.active" value="Active" severity="success" />
        <Tag v-else value="Deactivated" severity="danger" />
      </template>
    </Column>
    <Column header="Actions">
      <template #body="{ data }">
        <div class="flex gap-2">
          <Button label="Reset password" size="small" severity="secondary" @click="openReset(data)" />
          <Button
            v-if="data.active"
            label="Deactivate"
            size="small"
            severity="secondary"
            @click="changeActive(data, false)"
          />
          <Button v-else label="Reactivate" size="small" severity="secondary" @click="changeActive(data, true)" />
        </div>
      </template>
    </Column>
  </DataTable>

  <Dialog v-model:visible="showAdd" modal header="Add recruiter" class="w-full max-w-md">
    <RecruiterForm @saved="onAdded" @cancel="showAdd = false" />
  </Dialog>

  <Dialog v-model:visible="showReset" modal header="Reset password" class="w-full max-w-md">
    <ResetPasswordForm v-if="selectedUser" :user="selectedUser" @saved="onReset" @cancel="showReset = false" />
  </Dialog>
</template>
