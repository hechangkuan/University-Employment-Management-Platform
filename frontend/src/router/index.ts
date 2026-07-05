import { createRouter, createWebHistory, RouteRecordRaw } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import DefaultLayout from '@/layouts/DefaultLayout.vue'
import StudentLayout from '@/layouts/StudentLayout.vue'
import EnterpriseLayout from '@/layouts/EnterpriseLayout.vue'
import AdminLayout from '@/layouts/AdminLayout.vue'

declare module 'vue-router' {
  interface RouteMeta {
    requiresAuth?: boolean
    roles?: number[]
    title?: string
  }
}

const routes: RouteRecordRaw[] = [
  // Public routes
  {
    path: '/',
    component: DefaultLayout,
    children: [
      {
        path: '',
        redirect: '/positions'
      },
      {
        path: 'login',
        name: 'Login',
        component: () => import('@/views/auth/LoginView.vue'),
        meta: { title: 'Login' }
      },
      {
        path: 'register',
        name: 'Register',
        component: () => import('@/views/auth/RegisterView.vue'),
        meta: { title: 'Register' }
      },
      {
        path: 'forgot-password',
        name: 'ForgotPassword',
        component: () => import('@/views/auth/ForgotPasswordView.vue'),
        meta: { title: 'Forgot Password' }
      },
      {
        path: 'positions',
        name: 'Positions',
        component: () => import('@/views/public/PositionSearchView.vue'),
        meta: { title: 'Position Search' }
      },
      {
        path: 'positions/:id',
        name: 'PositionDetail',
        component: () => import('@/views/public/PositionDetailView.vue'),
        meta: { title: 'Position Detail' }
      },
      {
        path: 'enterprises/:id',
        name: 'EnterprisePublic',
        component: () => import('@/views/enterprise/EnterprisePublic.vue'),
        meta: { title: 'Enterprise Profile' }
      },
      {
        path: 'job-fairs',
        name: 'JobFairs',
        component: () => import('@/views/jobfair/JobFairList.vue'),
        meta: { title: 'Job Fairs' }
      },
      {
        path: 'announcements',
        name: 'Announcements',
        component: () => import('@/views/announcement/AnnouncementList.vue'),
        meta: { title: 'Announcements' }
      }
    ]
  },

  // Student routes
  {
    path: '/student',
    component: StudentLayout,
    meta: { requiresAuth: true, roles: [1] },
    children: [
      {
        path: 'dashboard',
        name: 'StudentDashboard',
        component: () => import('@/views/student/DashboardView.vue'),
        meta: { title: 'Dashboard' }
      },
      {
        path: 'resumes',
        name: 'StudentResumes',
        component: () => import('@/views/student/resume/ResumeListView.vue'),
        meta: { title: 'My Resumes' }
      },
      {
        path: 'resumes/create',
        name: 'StudentResumeCreate',
        component: () => import('@/views/student/resume/ResumeEditView.vue'),
        meta: { title: 'Create Resume' }
      },
      {
        path: 'resumes/:id/edit',
        name: 'StudentResumeEdit',
        component: () => import('@/views/student/resume/ResumeEditView.vue'),
        meta: { title: 'Edit Resume' }
      },
      {
        path: 'applications',
        name: 'StudentApplications',
        component: () => import('@/views/student/position/ApplicationListView.vue'),
        meta: { title: 'My Applications' }
      },
      {
        path: 'interviews',
        name: 'StudentInterviews',
        component: () => import('@/views/student/interview/InterviewListView.vue'),
        meta: { title: 'My Interviews' }
      },
      {
        path: 'offers',
        name: 'StudentOffers',
        component: () => import('@/views/student/offer/OfferView.vue'),
        meta: { title: 'My Offers' }
      },
      {
        path: 'bookmarks',
        name: 'StudentBookmarks',
        component: () => import('@/views/student/position/BookmarkView.vue'),
        meta: { title: 'Bookmarks' }
      },
      {
        path: 'assessments',
        name: 'StudentAssessments',
        component: () => import('@/views/student/AssessmentView.vue'),
        meta: { title: 'Career Assessments' }
      },
      {
        path: 'assessment/:id',
        name: 'TakeAssessment',
        component: () => import('@/views/student/AssessmentView.vue'),
        meta: { title: 'Take Assessment' }
      }
    ]
  },

  // Enterprise routes
  {
    path: '/enterprise',
    component: EnterpriseLayout,
    meta: { requiresAuth: true, roles: [2] },
    children: [
      {
        path: 'dashboard',
        name: 'EnterpriseDashboard',
        component: () => import('@/views/enterprise/DashboardView.vue'),
        meta: { title: 'Dashboard' }
      },
      {
        path: 'profile',
        name: 'EnterpriseProfile',
        component: () => import('@/views/enterprise/EnterpriseProfileView.vue'),
        meta: { title: 'Company Profile' }
      },
      {
        path: 'positions',
        name: 'EnterprisePositions',
        component: () => import('@/views/enterprise/position/PositionManageView.vue'),
        meta: { title: 'Position Management' }
      },
      {
        path: 'positions/create',
        name: 'EnterprisePositionCreate',
        component: () => import('@/views/enterprise/position/PositionCreateView.vue'),
        meta: { title: 'Create Position' }
      },
      {
        path: 'positions/:id/edit',
        name: 'EnterprisePositionEdit',
        component: () => import('@/views/enterprise/position/PositionCreateView.vue'),
        meta: { title: 'Edit Position' }
      },
      {
        path: 'applications',
        name: 'EnterpriseApplications',
        component: () => import('@/views/enterprise/application/ApplicationManageView.vue'),
        meta: { title: 'Received Applications' }
      },
      {
        path: 'interviews',
        name: 'EnterpriseInterviews',
        component: () => import('@/views/enterprise/interview/InterviewManageView.vue'),
        meta: { title: 'Interview Management' }
      },
      {
        path: 'offers',
        name: 'EnterpriseOffers',
        component: () => import('@/views/enterprise/offer/OfferManageView.vue'),
        meta: { title: 'Offer Management' }
      },
      {
        path: 'recruit-plans',
        name: 'EnterpriseRecruitPlans',
        component: () => import('@/views/enterprise/RecruitPlanList.vue'),
        meta: { title: 'Recruitment Plans' }
      },
      {
        path: 'offer-templates',
        name: 'EnterpriseOfferTemplates',
        component: () => import('@/views/enterprise/OfferTemplates.vue'),
        meta: { title: 'Offer Templates' }
      },
      {
        path: 'cooperations',
        name: 'EnterpriseCooperations',
        component: () => import('@/views/enterprise/CooperationView.vue'),
        meta: { title: 'Cooperations' }
      },
      {
        path: 'job-fairs',
        name: 'EnterpriseJobFairs',
        component: () => import('@/views/enterprise/JobFairList.vue'),
        meta: { title: 'Job Fairs' }
      }
    ]
  },

  // Admin routes
  {
    path: '/admin',
    component: AdminLayout,
    meta: { requiresAuth: true, roles: [3, 9] },
    children: [
      {
        path: 'dashboard',
        name: 'AdminDashboard',
        component: () => import('@/views/admin/DashboardView.vue'),
        meta: { title: 'Dashboard' }
      },
      {
        path: 'audit/enterprises',
        name: 'AdminEnterpriseAudit',
        component: () => import('@/views/admin/audit/EnterpriseAuditView.vue'),
        meta: { title: 'Enterprise Audit' }
      },
      {
        path: 'audit/positions',
        name: 'AdminPositionAudit',
        component: () => import('@/views/admin/audit/PositionAuditView.vue'),
        meta: { title: 'Position Audit' }
      },
      {
        path: 'job-fairs',
        name: 'AdminJobFairs',
        component: () => import('@/views/admin/jobfair/JobFairManageView.vue'),
        meta: { title: 'Job Fair Management' }
      },
      {
        path: 'job-fairs/create',
        name: 'AdminJobFairCreate',
        component: () => import('@/views/admin/jobfair/CreateJobFairView.vue'),
        meta: { title: 'Create Job Fair' }
      },
      {
        path: 'announcements',
        name: 'AdminAnnouncements',
        component: () => import('@/views/admin/announcement/AnnouncementManageView.vue'),
        meta: { title: 'Announcement Management' }
      },
      {
        path: 'analytics',
        name: 'AdminAnalytics',
        component: () => import('@/views/admin/analytics/AnalyticsView.vue'),
        meta: { title: 'Data Analytics' }
      },
      {
        path: 'cooperations',
        name: 'AdminCooperations',
        component: () => import('@/views/admin/CooperationManageView.vue'),
        meta: { title: 'Cooperation Management' }
      },
      {
        path: 'students',
        name: 'AdminStudents',
        component: () => import('@/views/admin/StudentManagement.vue'),
      }
    ]
  },

  // Catch-all
  {
    path: '/:pathMatch(.*)*',
    name: 'NotFound',
    component: () => import('@/views/NotFound.vue'),
    meta: { title: 'Not Found' }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior() {
    return { top: 0 }
  }
})

// Navigation guard
router.beforeEach((to, _from, next) => {
  document.title = to.meta.title ? `${to.meta.title} - Campus Recruitment` : 'Campus Recruitment Platform'

  const authStore = useAuthStore()
  const requiresAuth = to.meta.requiresAuth
  const allowedRoles = to.meta.roles

  if (requiresAuth) {
    if (!authStore.isLoggedIn) {
      return next({ path: '/login', query: { redirect: to.fullPath } })
    }

    if (allowedRoles && allowedRoles.length > 0) {
      const userRole = authStore.userInfo?.roleType
      if (!userRole || !allowedRoles.includes(userRole)) {
        if (authStore.isStudent) {
          return next('/student/dashboard')
        } else if (authStore.isEnterprise) {
          return next('/enterprise/dashboard')
        } else if (authStore.isAdmin) {
          return next('/admin/dashboard')
        }
        return next('/login')
      }
    }
  }

  if (to.path === '/' && authStore.isLoggedIn) {
    if (authStore.isStudent) {
      return next('/student/dashboard')
    } else if (authStore.isEnterprise) {
      return next('/enterprise/dashboard')
    } else if (authStore.isAdmin) {
      return next('/admin/dashboard')
    }
  }

  next()
})

export default router
