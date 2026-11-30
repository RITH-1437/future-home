import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '@/stores/auth'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/',
      name: 'home',
      component: () => import('@/views/HomePage.vue')
    },
    {
      path: '/login',
      name: 'login',
      component: () => import('@/views/auth/LoginPage.vue'),
      meta: { guest: true }
    },
    {
      path: '/register',
      name: 'register',
      component: () => import('@/views/auth/RegisterPage.vue'),
      meta: { guest: true }
    },
    {
      path: '/houses',
      name: 'houses',
      component: () => import('@/views/customer/HousesPage.vue')
    },
    {
      path: '/houses/:id',
      name: 'house-detail',
      component: () => import('@/views/customer/HouseDetailPage.vue')
    },
    {
      path: '/houses/:id/3d-tour',
      name: 'house-3d-tour',
      component: () => import('@/views/customer/House3DTour.vue')
    },
    {
      path: '/houses/:id/customize',
      name: 'customize',
      component: () => import('@/views/customer/CustomizePage.vue'),
      meta: { requiresAuth: true }
    },
    {
      path: '/houses/:id/real-time-customize',
      name: 'real-time-customize',
      component: () => import('@/views/customer/RealTimeCustomizerPage.vue'),
      meta: { requiresAuth: true }
    },
    {
      path: '/houses/:id/checkout',
      name: 'checkout',
      component: () => import('@/views/customer/CheckoutPage.vue'),
      meta: { requiresAuth: true }
    },
    {
      path: '/my-installments',
      name: 'my-installments',
      component: () => import('@/views/customer/InstallmentsPage.vue'),
      meta: { requiresAuth: true }
    },
    {
      path: '/contact',
      name: 'contact',
      component: () => import('@/views/customer/ContactPage.vue')
    },
    {
      path: '/admin',
      name: 'admin',
      component: () => import('@/views/admin/DashboardPage.vue'),
      meta: { requiresAuth: true, requiresAdmin: true }
    },
    {
      path: '/admin/houses',
      name: 'admin-houses',
      component: () => import('@/views/admin/HousesManagementPage.vue'),
      meta: { requiresAuth: true, requiresAdmin: true }
    },
    {
      path: '/admin/installments',
      name: 'admin-installments',
      component: () => import('@/views/admin/InstallmentsManagementPage.vue'),
      meta: { requiresAuth: true, requiresAdmin: true }
    },
    {
      path: '/admin/messages',
      name: 'admin-messages',
      component: () => import('@/views/admin/MessagesPage.vue'),
      meta: { requiresAuth: true, requiresAdmin: true }
    },
    {
      path: '/admin/reports',
      name: 'admin-reports',
      component: () => import('@/views/admin/ReportsPage.vue'),
      meta: { requiresAuth: true, requiresAdmin: true }
    }
  ]
})

// Navigation guards
router.beforeEach((to, _from, next) => {
  const authStore = useAuthStore()
  authStore.loadUserFromStorage()

  if (to.meta.requiresAuth && !authStore.isAuthenticated) {
    next({ name: 'login', query: { redirect: to.fullPath } })
  } else if (to.meta.requiresAdmin && !authStore.isAdmin) {
    next({ name: 'home' })
  } else if (to.meta.guest && authStore.isAuthenticated) {
    next({ name: 'home' })
  } else {
    next()
  }
})

export default router
