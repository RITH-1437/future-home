<script setup lang="ts">
import { ref } from 'vue'
import { useRouter, RouterLink } from 'vue-router'
import { useAuthStore } from '@/stores/auth'

const router = useRouter()
const authStore = useAuthStore()

const firstName = ref('')
const lastName = ref('')
const email = ref('')
const password = ref('')
const confirmPassword = ref('')
const phone = ref('')
const error = ref('')

const handleRegister = async () => {
  error.value = ''

  if (!firstName.value || !lastName.value || !email.value || !password.value) {
    error.value = 'Please fill in all required fields'
    return
  }

  if (password.value !== confirmPassword.value) {
    error.value = 'Passwords do not match'
    return
  }

  if (password.value.length < 8) {
    error.value = 'Password must be at least 8 characters'
    return
  }

  try {
    await authStore.register({
      firstName: firstName.value,
      lastName: lastName.value,
      email: email.value,
      password: password.value,
      phone: phone.value || undefined
    })
    router.push('/')
  } catch (err: any) {
    error.value = err?.response?.data?.message || authStore.error || 'Registration failed. Please try again.'
  }
}
</script>

<template>
  <main class="min-h-screen flex items-center justify-center bg-gradient-to-br from-slate-900 via-blue-950 to-sky-900 px-4 py-12 relative overflow-hidden">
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
        <h1 class="text-3xl font-extrabold text-white mb-2 tracking-tight">Create Account</h1>
        <p class="text-slate-300">Join thousands of happy homeowners</p>
      </div>

      <!-- Register Card -->
      <div class="bg-white/10 dark:bg-gray-900/50 backdrop-blur-xl border border-white/15 rounded-3xl p-6 sm:p-8 shadow-2xl shadow-black/40">
        <form @submit.prevent="handleRegister" class="space-y-4">
          <!-- Error -->
          <div v-if="error" role="alert" class="flex items-center gap-3 bg-red-500/15 border border-red-400/40 text-red-200 px-4 py-3 rounded-xl text-sm">
            <span aria-hidden="true">⚠️</span> {{ error }}
          </div>

          <!-- Name Row -->
          <div class="grid grid-cols-1 sm:grid-cols-2 gap-3">
            <div>
              <label for="firstName" class="block text-sm font-semibold text-slate-200 mb-2">First Name <span class="text-red-400">*</span></label>
              <input
                id="firstName"
                v-model="firstName"
                type="text"
                autocomplete="given-name"
                required
                class="w-full px-4 py-3 bg-white/10 border border-white/20 rounded-xl text-white placeholder-slate-400 focus:outline-none focus:ring-2 focus:ring-sky-400 focus:border-sky-400 transition-all duration-200 text-sm backdrop-blur-sm"
                placeholder="John"
              />
            </div>
            <div>
              <label for="lastName" class="block text-sm font-semibold text-slate-200 mb-2">Last Name <span class="text-red-400">*</span></label>
              <input
                id="lastName"
                v-model="lastName"
                type="text"
                autocomplete="family-name"
                required
                class="w-full px-4 py-3 bg-white/10 border border-white/20 rounded-xl text-white placeholder-slate-400 focus:outline-none focus:ring-2 focus:ring-sky-400 focus:border-sky-400 transition-all duration-200 text-sm backdrop-blur-sm"
                placeholder="Doe"
              />
            </div>
          </div>

          <!-- Email -->
          <div>
            <label for="email" class="block text-sm font-semibold text-slate-300 mb-2">Email Address <span class="text-red-400">*</span></label>
            <input
              id="email"
              v-model="email"
              type="email"
              required
              class="w-full px-4 py-3 bg-white/10 border border-white/20 rounded-xl text-white placeholder-slate-400 focus:outline-none focus:ring-2 focus:ring-sky-500/50 focus:border-sky-400 transition-all duration-200 text-sm backdrop-blur-sm"
              placeholder="you@example.com"
            />
          </div>

          <!-- Phone -->
          <div>
            <label for="phone" class="block text-sm font-semibold text-slate-300 mb-2">Phone Number <span class="text-slate-500 font-normal">(Optional)</span></label>
            <input
              id="phone"
              v-model="phone"
              type="tel"
              class="w-full px-4 py-3 bg-white/10 border border-white/20 rounded-xl text-white placeholder-slate-400 focus:outline-none focus:ring-2 focus:ring-sky-500/50 focus:border-sky-400 transition-all duration-200 text-sm backdrop-blur-sm"
              placeholder="123-456-7890"
            />
          </div>

          <!-- Password -->
          <div>
            <label for="password" class="block text-sm font-semibold text-slate-300 mb-2">Password <span class="text-red-400">*</span></label>
            <input
              id="password"
              v-model="password"
              type="password"
              required
              class="w-full px-4 py-3 bg-white/10 border border-white/20 rounded-xl text-white placeholder-slate-400 focus:outline-none focus:ring-2 focus:ring-sky-500/50 focus:border-sky-400 transition-all duration-200 text-sm backdrop-blur-sm"
              placeholder="Min. 8 characters"
            />
          </div>

          <!-- Confirm Password -->
          <div>
            <label for="confirmPassword" class="block text-sm font-semibold text-slate-300 mb-2">Confirm Password <span class="text-red-400">*</span></label>
            <input
              id="confirmPassword"
              v-model="confirmPassword"
              type="password"
              required
              class="w-full px-4 py-3 bg-white/10 border border-white/20 rounded-xl text-white placeholder-slate-400 focus:outline-none focus:ring-2 focus:ring-sky-500/50 focus:border-sky-400 transition-all duration-200 text-sm backdrop-blur-sm"
              placeholder="Repeat your password"
            />
          </div>

          <!-- Terms -->
          <label class="flex items-start gap-3 cursor-pointer text-sm text-slate-400">
            <input type="checkbox" required class="mt-0.5 rounded accent-sky-500 shrink-0" />
            <span>I agree to the <a href="#" class="text-sky-400 hover:text-sky-300">Terms of Service</a> and <a href="#" class="text-sky-400 hover:text-sky-300">Privacy Policy</a></span>
          </label>

          <!-- Submit -->
          <button
            type="submit"
            :disabled="authStore.isLoading"
            class="w-full bg-gradient-to-r from-sky-500 to-blue-600 hover:from-sky-400 hover:to-blue-500 disabled:opacity-50 disabled:cursor-not-allowed text-white font-bold py-3.5 rounded-xl shadow-lg shadow-sky-900/30 hover:shadow-xl hover:-translate-y-0.5 active:translate-y-0 transition-all duration-200"
          >
            <span v-if="authStore.isLoading" class="flex items-center justify-center gap-2">
              <svg class="animate-spin h-4 w-4" fill="none" viewBox="0 0 24 24"><circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4"/><path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4z"/></svg>
              Creating Account...
            </span>
            <span v-else>Create Account →</span>
          </button>
        </form>

        <!-- Login Link -->
        <div class="mt-6 text-center text-sm">
          <span class="text-slate-400">Already have an account? </span>
          <RouterLink to="/login" class="text-sky-400 hover:text-sky-300 font-semibold transition-colors">
            Sign in →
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