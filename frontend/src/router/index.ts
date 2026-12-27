import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import LoginView from '@/views/LoginView.vue'
import StaffLayout from '@/layouts/StaffLayout.vue'
import JobsView from '@/views/JobsView.vue'
import TeamView from '@/views/TeamView.vue'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    { path: '/login', component: LoginView },
    {
      path: '/',
      component: StaffLayout,
      redirect: '/jobs',
      meta: { staffOnly: true },
      children: [
        { path: 'jobs', component: JobsView },
        { path: 'team', component: TeamView, meta: { adminOnly: true } },
      ],
    },
    { path: '/:pathMatch(.*)*', redirect: '/login' },
  ],
})

router.beforeEach(async (to) => {
  const auth = useAuthStore()
  if (!auth.checked) {
    await auth.loadUser()
  }
  if (to.meta.staffOnly && !auth.isStaff) {
    return '/login'
  }
  if (to.meta.adminOnly && !auth.isAdmin) {
    return '/jobs'
  }
  if (to.path === '/login' && auth.isStaff) {
    return '/jobs'
  }
})

export default router
