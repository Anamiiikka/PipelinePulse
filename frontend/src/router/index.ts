import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import LoginView from '@/views/LoginView.vue'
import RegisterView from '@/views/RegisterView.vue'
import StaffLayout from '@/layouts/StaffLayout.vue'
import CandidateLayout from '@/layouts/CandidateLayout.vue'
import PublicLayout from '@/layouts/PublicLayout.vue'
import CareersView from '@/views/CareersView.vue'
import CareerJobView from '@/views/CareerJobView.vue'
import DashboardView from '@/views/DashboardView.vue'
import AttentionView from '@/views/AttentionView.vue'
import StageLimitsView from '@/views/StageLimitsView.vue'
import JobsView from '@/views/JobsView.vue'
import CandidatesView from '@/views/CandidatesView.vue'
import CandidateDetailView from '@/views/CandidateDetailView.vue'
import PipelineView from '@/views/PipelineView.vue'
import PipelineDetailView from '@/views/PipelineDetailView.vue'
import InterviewsView from '@/views/InterviewsView.vue'
import TeamView from '@/views/TeamView.vue'
import MyApplicationsView from '@/views/MyApplicationsView.vue'
import UpdatesView from '@/views/UpdatesView.vue'
import ProfileView from '@/views/ProfileView.vue'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    { path: '/login', component: LoginView },
    { path: '/register', component: RegisterView },
    {
      path: '/careers',
      component: PublicLayout,
      children: [
        { path: '', component: CareersView },
        { path: ':jobId', component: CareerJobView },
      ],
    },
    {
      path: '/my',
      component: CandidateLayout,
      redirect: '/my/applications',
      meta: { candidateOnly: true },
      children: [
        { path: 'applications', component: MyApplicationsView },
        { path: 'updates', component: UpdatesView },
        { path: 'profile', component: ProfileView },
      ],
    },
    {
      path: '/',
      component: StaffLayout,
      redirect: '/dashboard',
      meta: { staffOnly: true },
      children: [
        { path: 'dashboard', component: DashboardView },
        { path: 'attention', component: AttentionView },
        { path: 'settings/stage-limits', component: StageLimitsView },
        { path: 'jobs', component: JobsView },
        { path: 'candidates', component: CandidatesView },
        { path: 'candidates/:id', component: CandidateDetailView },
        { path: 'pipeline', component: PipelineView },
        { path: 'pipeline/:id', component: PipelineDetailView },
        { path: 'interviews', component: InterviewsView },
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
