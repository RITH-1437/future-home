<script setup lang="ts">
import { RouterLink } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { computed, ref } from 'vue'

const authStore = useAuthStore()
const isMobileMenuOpen = ref(false)

const handleLogout = async () => {
  await authStore.logout()
  window.location.href = '/'
}

const toggleMobileMenu = () => {
  isMobileMenuOpen.value = !isMobileMenuOpen.value
}

const displayName = computed(() => authStore.fullName || authStore.user?.email || 'Admin')
const avatarInitial = computed(() => displayName.value.charAt(0).toUpperCase())

const menuItems = [
  { name: 'Dashboard', path: '/admin', icon: '📊' },
  { name: 'Houses', path: '/admin/houses', icon: '🏘️' },
  { name: 'Installments', path: '/admin/installments', icon: '💰' },
  { name: 'Messages', path: '/admin/messages', icon: '✉️' },
  { name: 'Reports', path: '/admin/reports', icon: '📈' }
]
</script>

<template>
  <div class="min-h-screen bg-slate-50 dark:bg-gray-950">
    <a
      href="#admin-main-content"
      class="sr-only focus:not-sr-only focus:fixed focus:top-3 focus:left-3 focus:z-[60] focus:px-4 focus:py-2.5 focus:rounded-xl focus:bg-sky-600 focus:text-white focus:font-semibold focus:shadow-lg"
    >
      Skip to main content
    </a>
    <!-- Top Navigation -->
    <header class="glass sticky top-0 z-50 shadow-sm shadow-gray-200/50 dark:shadow-gray-950/50">
      <div class="px-4 sm:px-6 lg:px-8">
        <div class="flex justify-between h-16">
          <!-- Left: Hamburger + Logo -->
          <div class="flex items-center gap-3">
            <button
              type="button"
              @click="toggleMobileMenu"
              class="md:hidden w-11 h-11 flex items-center justify-center rounded-xl bg-gray-100 dark:bg-gray-800 hover:bg-gray-200 dark:hover:bg-gray-700 transition-all duration-200"
              aria-label="Toggle admin navigation"
              aria-controls="admin-sidebar"
              :aria-expanded="isMobileMenuOpen"
            >
              <svg class="h-5 w-5 text-gray-600 dark:text-gray-400" fill="none" stroke="currentColor" viewBox="0 0 24 24" aria-hidden="true">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M4 6h16M4 12h16M4 18h16"/>
              </svg>
            </button>
            <RouterLink to="/" class="flex items-center gap-2.5 group">
              <div class="w-8 h-8 bg-gradient-to-br from-sky-500 to-blue-700 rounded-xl flex items-center justify-center shadow-md group-hover:shadow-glow transition-all duration-300" aria-hidden="true">
                <span class="text-sm">🏠</span>
              </div>
              <div class="flex flex-col leading-none">
                <span class="text-xs font-extrabold bg-gradient-to-r from-sky-600 to-blue-700 dark:from-sky-400 dark:to-blue-400 bg-clip-text text-transparent tracking-tight">FUTURE HOME</span>
                <span class="text-[10px] text-gray-500 dark:text-gray-400 font-medium tracking-widest uppercase">Admin Panel</span>
              </div>
            </RouterLink>
          </div>

          <!-- Right: User info + Logout -->
          <div class="flex items-center gap-3">
            <RouterLink to="/" class="hidden sm:inline-flex btn-secondary py-2 px-3 text-sm">
              Website Home
            </RouterLink>
            <div class="flex items-center gap-2">
              <div class="w-8 h-8 bg-gradient-to-br from-sky-500 to-blue-600 rounded-full flex items-center justify-center text-white text-xs font-bold shadow-sm" aria-hidden="true">
                {{ avatarInitial }}
              </div>
              <div class="hidden sm:block">
                <p class="text-sm font-semibold text-gray-800 dark:text-gray-200 leading-none">{{ displayName }}</p>
                <p class="text-xs text-gray-500 dark:text-gray-400">Administrator</p>
              </div>
            </div>
            <button type="button" @click="handleLogout" class="btn-secondary py-2 px-3 text-sm min-h-[44px] sm:min-h-0">
              Logout
            </button>
          </div>
        </div>
      </div>
    </header>

    <div class="flex">
      <!-- Sidebar -->
      <aside id="admin-sidebar" :class="[
        'fixed md:sticky top-16 z-40 h-[calc(100vh-4rem)] w-64 bg-white dark:bg-gray-900 border-r border-gray-100 dark:border-gray-800 shadow-xl md:shadow-none transition-all duration-300 flex-shrink-0 overflow-y-auto',
        isMobileMenuOpen ? 'translate-x-0' : '-translate-x-full md:translate-x-0'
      ]">
        <nav aria-label="Admin navigation" class="p-4 space-y-1">
          <p class="text-xs font-bold text-gray-500 dark:text-gray-400 uppercase tracking-widest px-4 mb-3">Navigation</p>
          <RouterLink
            v-for="item in menuItems"
            :key="item.path"
            :to="item.path"
            @click="isMobileMenuOpen = false"
            class="flex items-center gap-3 px-4 py-3 rounded-xl text-gray-600 dark:text-gray-400 hover:bg-sky-50 dark:hover:bg-sky-900/20 hover:text-sky-600 dark:hover:text-sky-400 transition-all duration-200 font-medium text-sm"
            active-class="bg-sky-50 dark:bg-sky-900/30 text-sky-600 dark:text-sky-400 shadow-sm"
            exact-active-class="bg-sky-50 dark:bg-sky-900/30 text-sky-600 dark:text-sky-400"
          >
            <span class="text-xl w-6 text-center" aria-hidden="true">{{ item.icon }}</span>
            <span>{{ item.name }}</span>
          </RouterLink>

          <div class="border-t border-gray-100 dark:border-gray-800 mt-4 pt-4">
            <RouterLink to="/" class="flex items-center gap-3 px-4 py-3 rounded-xl text-gray-600 dark:text-gray-400 hover:bg-gray-50 dark:hover:bg-gray-800 transition-all duration-200 font-medium text-sm">
              <span class="text-xl w-6 text-center" aria-hidden="true">🌐</span>
              <span>View Website</span>
            </RouterLink>
          </div>
        </nav>
      </aside>

      <!-- Main Content -->
      <main id="admin-main-content" tabindex="-1" class="flex-1 p-4 sm:p-6 md:p-8 min-w-0 focus:outline-none">
        <slot />
      </main>
    </div>

    <!-- Mobile overlay -->
    <div
      v-if="isMobileMenuOpen"
      @click="toggleMobileMenu"
      aria-hidden="true"
      class="md:hidden fixed inset-0 bg-black/50 backdrop-blur-sm z-30"
    ></div>
  </div>
</template>
