<script setup lang="ts">
import { ref } from 'vue'
import { useRouter, RouterLink } from 'vue-router'
import { useAuthStore } from '@/stores/auth'

const router = useRouter()
const authStore = useAuthStore()

const email = ref('')
const password = ref('')
const error = ref('')

const handleLogin = async () => {
  error.value = ''

  if (!email.value || !password.value) {
    error.value = 'Please fill in all fields'
    return
  }

  try {
    await authStore.login({ email: email.value, password: password.value })
    // Redirect based on role
    if (authStore.isAdmin) {
      router.push('/admin')
    } else {
      router.push('/')
    }
  } catch (err: any) {
    error.value = err?.response?.data?.message || authStore.error || 'Login failed. Please check your credentials.'
  }
}
</script>

<template>
  <main class="min-h-screen flex items-center justify-center bg-gradient-to-br from-slate-900 via-blue-950 to-sky-900 px-4 py-8 relative overflow-hidden">
    <!-- Background blobs -->
    <div class="absolute -top-40 -right-40 w-96 h-96 bg-sky-500/10 rounded-full blur-3xl pointer-events-none"></div>
    <div class="absolute -bottom-40 -left-40 w-96 h-96 bg-blue-600/10 rounded-full blur-3xl pointer-events-none"></div>
    <div class="absolute inset-0 opacity-[0.03]" style="background-image: linear-gradient(rgba(148,219,255,1) 1px, transparent 1px), linear-gradient(90deg, rgba(148,219,255,1) 1px, transparent 1px); background-size: 60px 60px; pointer-events:none;"></div>

    <div class="max-w-md w-full relative z-10 animate-fade-in-up">
      <!-- Logo / Header -->
      <div class="text-center mb-8">
        <RouterLink to="/" class="inline-flex items-center gap-2.5 mb-6 rounded-xl">
          <div class="w-12 h-12 bg-gradient-to-br from-sky-500 to-blue-700 rounded-2xl flex items-center justify-center shadow-lg shadow-sky-900/40" aria-hidden="true">
            <span class="text-2xl">🏠</span>
          </div>
          <span class="text-2xl font-extrabold bg-gradient-to-r from-sky-300 to-blue-300 bg-clip-text text-transparent tracking-tight">FUTURE HOME</span>
        </RouterLink>
        <h1 class="text-3xl font-extrabold text-white mb-2 tracking-tight">Welcome Back</h1>
        <p class="text-slate-300">Sign in to your account to continue</p>
      </div>

      <!-- Login Card -->
      <div class="bg-white/10 dark:bg-gray-900/50 backdrop-blur-xl border border-white/15 rounded-3xl p-6 sm:p-8 shadow-2xl shadow-black/40">
        <form @submit.prevent="handleLogin" class="space-y-5">
          <!-- Error -->
          <div v-if="error" role="alert" class="flex items-center gap-3 bg-red-500/15 border border-red-400/40 text-red-200 px-4 py-3 rounded-xl text-sm">
            <span aria-hidden="true">⚠️</span> {{ error }}
          </div>

          <!-- Email -->
          <div>
            <label for="email" class="block text-sm font-semibold text-slate-200 mb-2">Email Address</label>
            <input
              id="email"
              v-model="email"
              type="email"
              autocomplete="email"
              required
              class="w-full px-4 py-3 bg-white/10 border border-white/20 rounded-xl text-white placeholder-slate-400 focus:outline-none focus:ring-2 focus:ring-sky-400 focus:border-sky-400 transition-all duration-200 text-sm backdrop-blur-sm"
              placeholder="you@example.com"
            />
          </div>

          <!-- Password -->
          <div>
            <label for="password" class="block text-sm font-semibold text-slate-200 mb-2">Password</label>
            <input
              id="password"
              v-model="password"
              type="password"
              autocomplete="current-password"
              required
              class="w-full px-4 py-3 bg-white/10 border border-white/20 rounded-xl text-white placeholder-slate-400 focus:outline-none focus:ring-2 focus:ring-sky-400 focus:border-sky-400 transition-all duration-200 text-sm backdrop-blur-sm"
              placeholder="••••••••"
            />
          </div>

          <!-- Remember & Forgot -->
          <div class="flex items-center justify-between text-sm">
            <label class="flex items-center gap-2 cursor-pointer">
              <input type="checkbox" class="rounded accent-sky-500" />
              <span class="text-slate-400">Remember me</span>
            </label>
            <a href="#" class="text-sky-400 hover:text-sky-300 font-medium transition-colors">Forgot password?</a>
          </div>

          <!-- Submit -->
          <button
            type="submit"
            :disabled="authStore.isLoading"
            class="w-full bg-gradient-to-r from-sky-500 to-blue-600 hover:from-sky-400 hover:to-blue-500 disabled:opacity-50 disabled:cursor-not-allowed text-white font-bold py-3.5 rounded-xl shadow-lg shadow-sky-900/30 hover:shadow-xl hover:shadow-sky-800/40 hover:-translate-y-0.5 active:translate-y-0 transition-all duration-200"
          >
            <span v-if="authStore.isLoading" class="flex items-center justify-center gap-2">
              <svg class="animate-spin h-4 w-4" fill="none" viewBox="0 0 24 24"><circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4"/><path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4z"/></svg>
              Signing in...
            </span>
            <span v-else>Sign In →</span>
          </button>

          <!-- Demo Accounts -->
          <div class="bg-sky-500/10 border border-sky-500/20 rounded-xl p-4">
            <p class="text-xs font-semibold text-sky-300 mb-2">🔑 Demo Accounts:</p>
            <p class="text-xs text-slate-400">Customer: <span class="text-slate-300">customer@demo.com / password</span></p>
            <p class="text-xs text-slate-400">Admin: <span class="text-slate-300">admin@demo.com / password</span></p>
          </div>
        </form>

        <!-- Sign Up Link -->
        <div class="mt-6 text-center text-sm">
          <span class="text-slate-400">Don't have an account? </span>
          <RouterLink to="/register" class="text-sky-400 hover:text-sky-300 font-semibold transition-colors">
            Sign up free →
          </RouterLink>
        </div>
      </div>

      <!-- Back home -->
      <div class="text-center mt-6">
        <RouterLink to="/" class="text-slate-300 hover:text-white text-sm transition-colors">← Back to Home</RouterLink>
      </div>
    </div>
  </main>
</template>
