import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import LoginView from '@/views/LoginView.vue'
import RegisterView from '@/views/RegisterView.vue'
import StaffLayout from '@/layouts/StaffLayout.vue'
import CandidateLayout from '@/layouts/CandidateLayout.vue'
import JobsView from '@/views/JobsView.vue'
import CandidatesView from '@/views/CandidatesView.vue'
import CandidateDetailView from '@/views/CandidateDetailView.vue'
import TeamView from '@/views/TeamView.vue'
import ProfileView from '@/views/ProfileView.vue'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    { path: '/login', component: LoginView },
    { path: '/register', component: RegisterView },
    {
      path: '/my',
      component: CandidateLayout,
      redirect: '/my/profile',
      meta: { candidateOnly: true },
      children: [{ path: 'profile', component: ProfileView }],
    },
    {
      path: '/',
      component: StaffLayout,
      redirect: '/jobs',
      meta: { staffOnly: true },
      children: [
        { path: 'jobs', component: JobsView },
        { path: 'candidates', component: CandidatesView },
        { path: 'candidates/:id', component: CandidateDetailView },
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
    return auth.home
  }
  if (to.meta.candidateOnly && !auth.isCandidate) {
    return auth.home
  }
  if (to.meta.adminOnly && !auth.isAdmin) {
    return auth.home
  }
  if ((to.path === '/login' || to.path === '/register') && auth.user) {
    return auth.home
  }
})

export default router
