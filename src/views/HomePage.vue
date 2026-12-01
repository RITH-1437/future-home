<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { RouterLink } from 'vue-router'
import MainLayout from '@/components/layouts/MainLayout.vue'
import HouseCard from '@/components/HouseCard.vue'
import { useHouseStore } from '@/stores/house'
import { useAuthStore } from '@/stores/auth'

const houseStore = useHouseStore()
const authStore = useAuthStore()
const featuredHouses = ref((houseStore.houses || []).slice(0, 3))
const homeError = ref<string | null>(null)

const loadFeatured = async () => {
  try {
    await houseStore.searchHouses({ page: 0, size: 6 })
    featuredHouses.value = (houseStore.houses || []).slice(0, 3)
    homeError.value = null
  } catch (err: any) {
    homeError.value = err?.response?.data?.error || 'Unable to load featured properties.'
  }
}

onMounted(async () => {
  await loadFeatured()
})

const features = [
  { icon: '🎨', title: 'Smart Customization', description: 'Customize every detail of your dream home with our interactive 3D tools' },
  { icon: '💳', title: 'Flexible Installments', description: '50% upfront, pay the rest at just 2% monthly — no stress' },
  { icon: '🗺️', title: 'Interactive Maps', description: 'Explore properties with live map integration and neighborhood insights' },
  { icon: '🔒', title: 'Secure Transactions', description: 'Bank-grade encrypted payment processing you can trust' }
]

const stats = [
  { value: '500+', label: 'Premium Properties' },
  { value: '1,200+', label: 'Happy Families' },
  { value: '12+', label: 'Cities Covered' },
  { value: '98%', label: 'Satisfaction Rate' },
]
</script>

<template>
  <MainLayout>
    <!-- ── Hero Section ────────────────────────────────────────── -->
    <section class="relative min-h-[80vh] sm:min-h-[88vh] flex items-center overflow-hidden bg-gradient-to-br from-slate-900 via-blue-950 to-sky-900">
      <!-- Background elements -->
      <div class="absolute inset-0 overflow-hidden pointer-events-none">
        <div class="absolute -top-40 -right-40 w-[600px] h-[600px] bg-sky-500/10 rounded-full blur-3xl"></div>
        <div class="absolute -bottom-40 -left-40 w-[600px] h-[600px] bg-blue-600/10 rounded-full blur-3xl"></div>
        <div class="absolute top-1/2 left-1/2 -translate-x-1/2 -translate-y-1/2 w-[800px] h-[800px] bg-gradient-radial from-sky-900/20 to-transparent rounded-full"></div>
        <!-- Grid lines -->
        <div class="absolute inset-0 opacity-[0.04]" style="background-image: linear-gradient(rgba(148,219,255,1) 1px, transparent 1px), linear-gradient(90deg, rgba(148,219,255,1) 1px, transparent 1px); background-size: 60px 60px;"></div>
      </div>

      <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-24 relative z-10 w-full">
        <div class="max-w-4xl mx-auto text-center">
          <!-- Tag -->
          <div class="inline-flex items-center gap-2 bg-sky-500/10 border border-sky-500/20 text-sky-300 px-5 py-2 rounded-full text-sm font-semibold mb-8 animate-fade-in-up backdrop-blur-sm">
            <span class="w-2 h-2 bg-sky-400 rounded-full animate-pulse-slow"></span>
            #1 Smart Real Estate Platform
          </div>

          <!-- Headline -->
          <h1 class="text-4xl sm:text-5xl md:text-7xl font-extrabold mb-6 leading-tight tracking-tight text-white animate-fade-in-up" style="animation-delay: 0.1s;">
            Find Your
            <span class="bg-gradient-to-r from-sky-300 via-blue-300 to-indigo-300 bg-clip-text text-transparent"> Dream Home</span>
            <br>with Smart Customization
          </h1>

          <p class="text-base sm:text-lg md:text-xl mb-10 text-slate-300 leading-relaxed max-w-2xl mx-auto animate-fade-in-up" style="animation-delay: 0.2s;">
            Browse premium properties, customize every detail in 3D, and own your perfect home with flexible installment plans.
          </p>

          <!-- CTAs -->
          <div class="flex flex-col sm:flex-row gap-4 justify-center animate-fade-in-up" style="animation-delay: 0.3s;">
            <RouterLink to="/houses" class="bg-gradient-to-r from-sky-500 to-blue-600 hover:from-sky-400 hover:to-blue-500 text-white font-bold px-6 py-3.5 sm:px-10 sm:py-4 text-base rounded-2xl shadow-xl shadow-sky-900/40 hover:shadow-2xl hover:shadow-sky-700/40 transition-all duration-300 hover:-translate-y-1">
              🏘️ Browse Houses
            </RouterLink>
            <RouterLink
              v-if="authStore.isAdmin"
              to="/admin"
              class="bg-emerald-500/20 backdrop-blur-md text-emerald-100 hover:bg-emerald-500/30 font-bold px-6 py-3.5 sm:px-10 sm:py-4 text-base rounded-2xl border border-emerald-300/30 transition-all duration-300 hover:-translate-y-1"
            >
              📊 Open Admin Dashboard
            </RouterLink>
            <RouterLink to="/contact" class="bg-white/10 backdrop-blur-md text-white hover:bg-white/20 font-bold px-6 py-3.5 sm:px-10 sm:py-4 text-base rounded-2xl border border-white/20 transition-all duration-300 hover:-translate-y-1">
              💬 Contact Us
            </RouterLink>
          </div>

          <!-- Stats Row -->
          <div class="grid grid-cols-2 sm:grid-cols-4 gap-4 sm:gap-6 mt-14 sm:mt-20 animate-fade-in-up" style="animation-delay: 0.4s;">
            <div v-for="stat in stats" :key="stat.label" class="rounded-xl bg-white/5 px-3 py-4 text-center backdrop-blur-sm">
              <div class="text-2xl sm:text-3xl font-extrabold text-white mb-1">{{ stat.value }}</div>
              <div class="text-xs text-slate-400 font-medium">{{ stat.label }}</div>
            </div>
          </div>
        </div>
      </div>

      <!-- Floating decor -->
      <div class="absolute top-20 right-12 text-6xl opacity-10 animate-float pointer-events-none select-none" style="animation-delay: 0s;">🏠</div>
      <div class="absolute bottom-20 left-12 text-5xl opacity-10 animate-float pointer-events-none select-none" style="animation-delay: 1.5s;">🔑</div>
    </section>

    <!-- ── Features Section ────────────────────────────────────── -->
    <section class="py-16 sm:py-24 bg-white dark:bg-gray-950">
      <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
        <div class="text-center mb-16">
          <span class="section-tag">⭐ Why Choose Us</span>
          <h2 class="text-3xl sm:text-4xl md:text-5xl font-extrabold text-gray-900 dark:text-white tracking-tight">
            Why Choose
            <span class="bg-gradient-to-r from-sky-500 to-blue-600 bg-clip-text text-transparent"> Future Home?</span>
          </h2>
          <p class="mt-4 text-lg text-gray-500 dark:text-gray-400 max-w-2xl mx-auto">
            Experience the future of real estate with our innovative platform
          </p>
        </div>

        <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6">
          <div
            v-for="feature in features"
            :key="feature.title"
            class="group relative bg-white dark:bg-gray-900 rounded-2xl p-8 border border-gray-100 dark:border-gray-800 shadow-sm hover:shadow-xl hover:shadow-sky-100/50 dark:hover:shadow-sky-900/20 transition-all duration-300 hover:-translate-y-2 overflow-hidden"
          >
            <div class="absolute inset-0 bg-gradient-to-br from-sky-50 to-blue-50 dark:from-sky-950/40 dark:to-blue-950/40 opacity-0 group-hover:opacity-100 transition-opacity duration-300 rounded-2xl"></div>
            <div class="relative z-10">
              <div class="w-16 h-16 bg-gradient-to-br from-sky-100 to-blue-100 dark:from-sky-900/60 dark:to-blue-900/60 rounded-2xl flex items-center justify-center text-3xl mb-5 group-hover:scale-110 group-hover:rotate-3 transition-all duration-300 shadow-sm">
                {{ feature.icon }}
              </div>
              <h3 class="text-lg font-bold mb-2 text-gray-900 dark:text-white group-hover:text-sky-600 dark:group-hover:text-sky-400 transition-colors">{{ feature.title }}</h3>
              <p class="text-sm text-gray-500 dark:text-gray-400 leading-relaxed">{{ feature.description }}</p>
            </div>
          </div>
        </div>
      </div>
    </section>

    <!-- ── Featured Houses ────────────────────────────────────── -->
    <section class="py-16 sm:py-24 bg-slate-50 dark:bg-gray-950/50">
      <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
        <div class="flex flex-col md:flex-row justify-between items-start md:items-center mb-12 gap-6">
          <div>
            <span class="section-tag">🏘️ Premium Selection</span>
            <h2 class="text-3xl sm:text-4xl md:text-5xl font-extrabold text-gray-900 dark:text-white tracking-tight">
              Featured <span class="text-sky-600 dark:text-sky-400">Properties</span>
            </h2>
            <p class="mt-2 text-gray-500 dark:text-gray-400">Handpicked homes ready for your customization</p>
          </div>
          <RouterLink
            to="/houses"
            class="btn-primary shrink-0"
          >
            View All Houses →
          </RouterLink>
        </div>

        <!-- Loading -->
        <div v-if="houseStore.isLoading" class="grid grid-cols-1 md:grid-cols-3 gap-8">
          <div v-for="n in 3" :key="n" class="card animate-pulse">
            <div class="h-48 bg-gray-200 dark:bg-gray-800 rounded-xl mb-4"></div>
            <div class="h-5 bg-gray-200 dark:bg-gray-800 rounded w-3/4 mb-3"></div>
            <div class="h-4 bg-gray-200 dark:bg-gray-800 rounded w-full mb-2"></div>
            <div class="h-4 bg-gray-200 dark:bg-gray-800 rounded w-2/3"></div>
          </div>
        </div>

        <div v-else-if="featuredHouses.length > 0" class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-8">
          <HouseCard v-for="house in featuredHouses" :key="house.id" :house="house" />
        </div>

        <!-- Backend offline notice -->
        <div v-else class="text-center py-20">
          <div class="w-24 h-24 bg-sky-100 dark:bg-sky-900/30 rounded-3xl flex items-center justify-center text-5xl mx-auto mb-6">🏠</div>
          <h3 class="text-2xl font-bold text-gray-900 dark:text-white mb-2">Properties Coming Soon</h3>
          <p class="text-gray-500 dark:text-gray-400 mb-6 max-w-md mx-auto">{{ homeError || 'Our backend server needs to be running to display live listings. Start it up or contact us for a demo!' }}</p>
          <div class="flex items-center justify-center gap-3">
            <button @click="loadFeatured" class="btn-primary">Retry Loading</button>
            <RouterLink to="/contact" class="btn-secondary">Contact Us</RouterLink>
          </div>
        </div>
      </div>
    </section>

    <!-- ── CTA Section ────────────────────────────────────── -->
    <section class="relative py-20 sm:py-28 bg-gradient-to-br from-slate-900 via-blue-950 to-sky-900 text-white overflow-hidden">
      <div class="absolute inset-0 overflow-hidden pointer-events-none">
        <div class="absolute -top-20 -right-20 w-96 h-96 bg-sky-500/10 rounded-full blur-3xl"></div>
        <div class="absolute -bottom-20 -left-20 w-96 h-96 bg-blue-600/10 rounded-full blur-3xl"></div>
        <div class="absolute inset-0 opacity-[0.04]" style="background-image: linear-gradient(rgba(148,219,255,1) 1px, transparent 1px), linear-gradient(90deg, rgba(148,219,255,1) 1px, transparent 1px); background-size: 60px 60px;"></div>
      </div>

      <div class="max-w-4xl mx-auto px-4 sm:px-6 lg:px-8 text-center relative z-10">
        <span class="inline-flex items-center gap-2 bg-sky-500/10 border border-sky-500/20 text-sky-300 px-5 py-2 rounded-full text-sm font-semibold mb-8 backdrop-blur-sm">
          🚀 Start Your Journey
        </span>
        <h2 class="text-3xl sm:text-4xl md:text-6xl font-extrabold mb-6 leading-tight tracking-tight">
          Ready to Find Your<br>
          <span class="bg-gradient-to-r from-sky-300 to-blue-300 bg-clip-text text-transparent">Dream Home?</span>
        </h2>
        <p class="text-lg text-slate-300 mb-10 max-w-2xl mx-auto">
          Start your journey today with smart customization and flexible payment options
        </p>
        <div class="flex flex-col sm:flex-row gap-4 justify-center">
          <RouterLink to="/register" class="bg-gradient-to-r from-sky-500 to-blue-600 hover:from-sky-400 hover:to-blue-500 text-white font-bold px-6 py-3.5 sm:px-10 sm:py-4 rounded-2xl shadow-xl shadow-sky-900/40 hover:shadow-2xl hover:-translate-y-1 transition-all duration-300">
            🎉 Get Started Free
          </RouterLink>
          <RouterLink to="/houses" class="bg-white/10 backdrop-blur-md text-white font-bold px-6 py-3.5 sm:px-10 sm:py-4 rounded-2xl border border-white/20 hover:bg-white/20 hover:-translate-y-1 transition-all duration-300">
            Browse Houses
          </RouterLink>
        </div>
      </div>

      <div class="absolute top-12 right-12 text-5xl opacity-10 animate-float pointer-events-none select-none" style="animation-delay: 0s;">🏡</div>
      <div class="absolute bottom-12 left-12 text-6xl opacity-10 animate-float pointer-events-none select-none" style="animation-delay: 2s;">✨</div>
    </section>
  </MainLayout>
</template>
