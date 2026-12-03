import { createRouter, createWebHashHistory } from 'vue-router'
import LoginView from '@/views/LoginView.vue'
import LayoutView from '@/layouts/LayoutView.vue'

const router = createRouter({
  history: createWebHashHistory(),
  routes: [
    { path: '/login', component: LoginView },
    {
      path: '/',
      component: LayoutView,
      redirect: '/dashboard',
      children: [
        { path: 'dashboard', component: () => import('@/views/DashboardView.vue') },
        { path: 'users', component: () => import('@/views/UsersView.vue') },
        { path: 'tasks', component: () => import('@/views/TasksView.vue') },
        { path: 'certifications', component: () => import('@/views/CertificationsView.vue') },
        { path: 'reports', component: () => import('@/views/ReportsView.vue') },
        { path: 'announcements', component: () => import('@/views/AnnouncementsView.vue') },
        { path: 'schools', component: () => import('@/views/SchoolsView.vue') },
        { path: 'categories', component: () => import('@/views/CategoriesView.vue') },
        { path: 'rankings', component: () => import('@/views/RankingsView.vue') },
        { path: 'configs', component: () => import('@/views/ConfigsView.vue') },
        { path: 'audit-logs', component: () => import('@/views/AuditLogsView.vue') }
      ]
    }
  ]
})

router.beforeEach((to) => {
  if (to.path !== '/login' && !localStorage.getItem('campus_admin_token')) {
    return '/login'
  }
  return true
})

export default router
