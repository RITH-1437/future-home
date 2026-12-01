<script setup lang="ts">
import { RouterLink } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { useThemeStore } from '@/stores/theme'
import { ref, computed } from 'vue'

const authStore = useAuthStore()
const themeStore = useThemeStore()
const isMobileMenuOpen = ref(false)

const handleLogout = async () => {
  await authStore.logout()
  window.location.href = '/'
}

const toggleMobileMenu = () => {
  isMobileMenuOpen.value = !isMobileMenuOpen.value
}

const displayName = computed(() => authStore.fullName || authStore.user?.email || '')
</script>

<template>
  <nav aria-label="Primary navigation" class="glass sticky top-0 z-50 shadow-sm shadow-gray-200/50 dark:shadow-gray-950/50">
    <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
      <div class="flex justify-between h-16">
        <!-- Logo -->
        <div class="flex items-center">
          <RouterLink to="/" class="flex items-center gap-2.5 group">
            <div class="w-9 h-9 bg-gradient-to-br from-sky-500 to-blue-700 rounded-xl flex items-center justify-center shadow-md group-hover:shadow-glow transition-all duration-300" aria-hidden="true">
              <span class="text-lg">🏠</span>
            </div>
            <span class="text-lg font-extrabold bg-gradient-to-r from-sky-600 to-blue-700 dark:from-sky-400 dark:to-blue-400 bg-clip-text text-transparent tracking-tight">
              FUTURE HOME
            </span>
          </RouterLink>
        </div>

        <!-- Desktop Navigation -->
        <div class="hidden md:flex items-center gap-1">
          <RouterLink
            to="/"
            class="px-4 py-2 rounded-xl text-sm font-medium text-gray-600 dark:text-gray-400 hover:text-sky-600 dark:hover:text-sky-400 hover:bg-sky-50 dark:hover:bg-sky-900/20 transition-all duration-200"
            active-class="text-sky-600 dark:text-sky-400 bg-sky-50 dark:bg-sky-900/20"
          >
            Home
          </RouterLink>
          <RouterLink
            to="/houses"
            class="px-4 py-2 rounded-xl text-sm font-medium text-gray-600 dark:text-gray-400 hover:text-sky-600 dark:hover:text-sky-400 hover:bg-sky-50 dark:hover:bg-sky-900/20 transition-all duration-200"
            active-class="text-sky-600 dark:text-sky-400 bg-sky-50 dark:bg-sky-900/20"
          >
            Browse Houses
          </RouterLink>
          <RouterLink
            to="/contact"
            class="px-4 py-2 rounded-xl text-sm font-medium text-gray-600 dark:text-gray-400 hover:text-sky-600 dark:hover:text-sky-400 hover:bg-sky-50 dark:hover:bg-sky-900/20 transition-all duration-200"
            active-class="text-sky-600 dark:text-sky-400 bg-sky-50 dark:bg-sky-900/20"
          >
            Contact
          </RouterLink>

          <!-- Divider -->
          <div class="w-px h-5 bg-gray-200 dark:bg-gray-700 mx-2"></div>

          <!-- Authenticated Menu -->
          <template v-if="authStore.isAuthenticated">
            <RouterLink
              v-if="authStore.isCustomer"
              to="/my-installments"
              class="px-4 py-2 rounded-xl text-sm font-medium text-gray-600 dark:text-gray-400 hover:text-sky-600 dark:hover:text-sky-400 hover:bg-sky-50 dark:hover:bg-sky-900/20 transition-all duration-200"
            >
              My Installments
            </RouterLink>
            <RouterLink
              v-if="authStore.isAdmin"
              to="/admin"
              class="px-4 py-2 rounded-xl text-sm font-medium text-gray-600 dark:text-gray-400 hover:text-sky-600 dark:hover:text-sky-400 hover:bg-sky-50 dark:hover:bg-sky-900/20 transition-all duration-200"
            >
              Admin
            </RouterLink>

            <!-- User avatar/name -->
            <div class="flex items-center gap-2 ml-2">
              <div class="w-8 h-8 bg-gradient-to-br from-sky-500 to-blue-600 rounded-full flex items-center justify-center text-white text-xs font-bold shadow-sm">
                {{ displayName.charAt(0).toUpperCase() }}
              </div>
              <span class="text-sm font-medium text-gray-700 dark:text-gray-300 max-w-[100px] truncate">{{ displayName }}</span>
            </div>
            <button type="button" @click="handleLogout" class="btn-secondary py-2 px-3 text-sm ml-1">
              Logout
            </button>
          </template>

          <template v-else>
            <RouterLink to="/login" class="px-4 py-2 rounded-xl text-sm font-medium text-gray-600 dark:text-gray-400 hover:text-sky-600 dark:hover:text-sky-400 hover:bg-sky-50 dark:hover:bg-sky-900/20 transition-all duration-200">
              Login
            </RouterLink>
            <RouterLink to="/register" class="btn-primary py-2 px-4 text-sm">
              Sign Up
            </RouterLink>
          </template>

          <!-- Theme Toggle -->
          <button
            type="button"
            @click="themeStore.toggleTheme"
            class="ml-2 w-10 h-10 flex items-center justify-center rounded-xl bg-gray-100 dark:bg-gray-800 hover:bg-gray-200 dark:hover:bg-gray-700 transition-all duration-200 text-lg"
            :title="themeStore.isDark ? 'Switch to Light Mode' : 'Switch to Dark Mode'"
            :aria-label="themeStore.isDark ? 'Switch to Light Mode' : 'Switch to Dark Mode'"
            :aria-pressed="themeStore.isDark"
          >
            <span v-if="themeStore.isDark" aria-hidden="true">☀️</span>
            <span v-else aria-hidden="true">🌙</span>
          </button>
        </div>

        <!-- Mobile menu button -->
        <div class="md:hidden flex items-center gap-2">
          <button
            type="button"
            @click="themeStore.toggleTheme"
            class="w-11 h-11 flex items-center justify-center rounded-xl bg-gray-100 dark:bg-gray-800 hover:bg-gray-200 dark:hover:bg-gray-700 transition-all duration-200"
            :aria-label="themeStore.isDark ? 'Switch to Light Mode' : 'Switch to Dark Mode'"
            :aria-pressed="themeStore.isDark"
          >
            <span aria-hidden="true">{{ themeStore.isDark ? '☀️' : '🌙' }}</span>
          </button>
          <button
            type="button"
            @click="toggleMobileMenu"
            class="w-11 h-11 flex items-center justify-center rounded-xl bg-gray-100 dark:bg-gray-800 hover:bg-gray-200 dark:hover:bg-gray-700 transition-all duration-200"
            aria-label="Toggle navigation menu"
            aria-controls="mobile-navigation"
            :aria-expanded="isMobileMenuOpen"
          >
            <svg class="h-5 w-5 text-gray-600 dark:text-gray-400" fill="none" stroke="currentColor" viewBox="0 0 24 24" aria-hidden="true">
              <path v-if="!isMobileMenuOpen" stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M4 6h16M4 12h16M4 18h16"/>
              <path v-else stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12"/>
            </svg>
          </button>
        </div>
      </div>

      <!-- Mobile Menu -->
      <div id="mobile-navigation" v-if="isMobileMenuOpen" class="md:hidden pb-4 border-t border-gray-100 dark:border-gray-800 mt-0 pt-4">
        <div class="flex flex-col gap-1">
          <RouterLink to="/" @click="toggleMobileMenu" class="px-4 py-2.5 rounded-xl text-sm font-medium text-gray-700 dark:text-gray-300 hover:bg-sky-50 dark:hover:bg-sky-900/20 hover:text-sky-600 transition-all"
           active-class="bg-sky-50 dark:bg-sky-900/20 text-sky-600 dark:text-sky-400">Home</RouterLink>
          <RouterLink to="/houses" @click="toggleMobileMenu" class="px-4 py-2.5 rounded-xl text-sm font-medium text-gray-700 dark:text-gray-300 hover:bg-sky-50 dark:hover:bg-sky-900/20 hover:text-sky-600 transition-all"
           active-class="bg-sky-50 dark:bg-sky-900/20 text-sky-600 dark:text-sky-400">Browse Houses</RouterLink>
          <RouterLink to="/contact" @click="toggleMobileMenu" class="px-4 py-2.5 rounded-xl text-sm font-medium text-gray-700 dark:text-gray-300 hover:bg-sky-50 dark:hover:bg-sky-900/20 hover:text-sky-600 transition-all"
           active-class="bg-sky-50 dark:bg-sky-900/20 text-sky-600 dark:text-sky-400">Contact</RouterLink>

          <div class="border-t border-gray-100 dark:border-gray-800 my-2 pt-2 flex flex-col gap-1">
            <template v-if="authStore.isAuthenticated">
              <RouterLink v-if="authStore.isCustomer" to="/my-installments" @click="toggleMobileMenu" class="px-4 py-2.5 rounded-xl text-sm font-medium text-gray-700 dark:text-gray-300 hover:bg-sky-50 dark:hover:bg-sky-900/20 hover:text-sky-600 transition-all"
           active-class="bg-sky-50 dark:bg-sky-900/20 text-sky-600 dark:text-sky-400">My Installments</RouterLink>
              <RouterLink v-if="authStore.isAdmin" to="/admin" @click="toggleMobileMenu" class="px-4 py-2.5 rounded-xl text-sm font-medium text-gray-700 dark:text-gray-300 hover:bg-sky-50 dark:hover:bg-sky-900/20 hover:text-sky-600 transition-all"
           active-class="bg-sky-50 dark:bg-sky-900/20 text-sky-600 dark:text-sky-400">Admin Dashboard</RouterLink>
              <div class="px-4 py-2 text-sm text-gray-500 dark:text-gray-400">Signed in as <span class="font-semibold text-gray-700 dark:text-gray-200">{{ displayName }}</span></div>
              <button @click="handleLogout" class="mx-4 btn-secondary text-sm py-2">Logout</button>
            </template>
            <template v-else>
              <RouterLink to="/login" @click="toggleMobileMenu" class="px-4 py-2.5 rounded-xl text-sm font-medium text-gray-700 dark:text-gray-300 hover:bg-sky-50 dark:hover:bg-sky-900/20 hover:text-sky-600 transition-all"
           active-class="bg-sky-50 dark:bg-sky-900/20 text-sky-600 dark:text-sky-400">Login</RouterLink>
              <RouterLink to="/register" @click="toggleMobileMenu" class="mx-4 btn-primary text-sm py-2 text-center">Sign Up</RouterLink>
            </template>
          </div>
        </div>
      </div>
    </div>
  </nav>
</template>
