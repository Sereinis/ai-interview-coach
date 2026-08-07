import { createRouter, createWebHistory } from 'vue-router'
import { hasAccessToken } from '../utils/tokenStorage'
const DashboardView = () => import('../views/DashboardView.vue')
const LoginView = () => import('../views/LoginView.vue')
const ProfileView = () => import('../views/ProfileView.vue')
const RegisterView = () => import('../views/RegisterView.vue')
const VueBasicsView = () => import('../views/learning/VueBasicsView.vue')
const FrontendArchitectureView = () => import('../views/learning/FrontendArchitectureView.vue')
const KnowledgeView = () => import('../views/KnowledgeView.vue')
const RagView = () => import('../views/RagView.vue')
const InterviewView = () => import('../views/InterviewView.vue')

const router = createRouter({
  history: createWebHistory(),
  routes: [
    {
      path: '/',
      name: 'dashboard',
      component: DashboardView,
      meta: { requiresAuth: true },
    },
    {
      path: '/login',
      name: 'login',
      component: LoginView,
      meta: { guestOnly: true },
    },
    {
      path: '/register',
      name: 'register',
      component: RegisterView,
      meta: { guestOnly: true },
    },
    {
      path: '/profile',
      name: 'profile',
      component: ProfileView,
      meta: { requiresAuth: true },
    },
    {
      path: '/knowledge',
      name: 'knowledge',
      component: KnowledgeView,
      meta: { requiresAuth: true },
    },
    {
      path: '/rag',
      name: 'rag',
      component: RagView,
      meta: { requiresAuth: true },
    },
    {
      path: '/interview',
      name: 'interview',
      component: InterviewView,
      meta: { requiresAuth: true },
    },
    {
      path: '/learning/vue-basics',
      name: 'vue-basics',
      component: VueBasicsView,
      meta: { learning: true },
    },
    {
      path: '/learning/frontend-architecture',
      name: 'frontend-architecture',
      component: FrontendArchitectureView,
      meta: { learning: true },
    },
    {
      path: '/:pathMatch(.*)*',
      redirect: '/',
    },
  ],
})

router.beforeEach((to) => {
  const authenticated = hasAccessToken()

  if (to.meta.requiresAuth && !authenticated) {
    return { name: 'login', query: { redirect: to.fullPath } }
  }

  if (to.meta.guestOnly && authenticated) {
    return { name: 'dashboard' }
  }

  return true
})

export default router
