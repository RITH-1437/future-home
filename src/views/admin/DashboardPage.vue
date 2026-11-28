<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import AdminLayout from '@/components/layouts/AdminLayout.vue'
import type { DashboardStats } from '@/types/dashboard'
import { reportsAPI } from '@/api/reports'
import { houseAPI, type House } from '@/api/houses'

const isLoading = ref(false)
const loadError = ref<string | null>(null)
const reportData = ref<Awaited<ReturnType<typeof reportsAPI.getReportsData>> | null>(null)
const recentActivity = ref<House[]>([])

const stats = computed<DashboardStats>(() => {
  const status = reportData.value?.status
  const totalHouses = reportData.value?.totalHouses || 0
  const soldHouses = status?.sold || 0
  const availableHouses = status?.available || 0
  const totalRevenue = soldHouses * (reportData.value?.prices.averagePrice || 0)
  const monthlyRevenue = Math.round(totalRevenue * 0.12)

  return {
    totalHouses,
    soldHouses,
    availableHouses,
    pendingPayments: 0,
    totalRevenue,
    monthlyRevenue,
    activeInstallments: 0,
    pendingMessages: 0
  }
})

const loadDashboard = async () => {
  isLoading.value = true
  loadError.value = null
  try {
    const [reports, latest] = await Promise.all([
      reportsAPI.getReportsData('all'),
      houseAPI.searchHouses({ page: 0, size: 5, sortBy: 'created', sortOrder: 'desc' })
    ])
    reportData.value = reports
    recentActivity.value = latest.content || []
  } catch (err: any) {
    loadError.value = err?.response?.data?.error || 'Failed to load dashboard data from backend.'
  } finally {
    isLoading.value = false
  }
}

onMounted(() => {
  loadDashboard()
})

const formatPrice = (price: number) => {
  return new Intl.NumberFormat('en-US', { style: 'currency', currency: 'USD', minimumFractionDigits: 0 }).format(price)
}

const formatDate = (date: string) => {
  return new Date(date).toLocaleDateString('en-US', { month: 'short', day: 'numeric' })
}
</script>

<template>
  <AdminLayout>
    <div>
      <div class="mb-8">
        <div class="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4">
          <div>
            <h1 class="text-3xl font-bold mb-2">Dashboard</h1>
            <p class="text-gray-600 dark:text-gray-400">Welcome back! Here's your overview</p>
          </div>
          <RouterLink to="/" class="btn-secondary text-center py-2 px-4">
            Go to Website Home
          </RouterLink>
        </div>
      </div>

      <div v-if="loadError" class="mb-6 bg-red-50 dark:bg-red-900/20 border border-red-200 dark:border-red-800 rounded-xl px-4 py-3 flex items-center justify-between gap-4">
        <p class="text-sm text-red-700 dark:text-red-300 font-medium">{{ loadError }}</p>
        <button @click="loadDashboard" class="btn-secondary py-1.5 px-3 text-sm">Retry</button>
      </div>

      <!-- Stats Grid -->
      <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6 mb-8">
        <div class="card hover:shadow-lg transition">
          <div class="flex items-center justify-between">
            <div>
              <p class="text-sm text-gray-600 dark:text-gray-400 mb-1">Total Houses</p>
              <p class="text-3xl font-bold">{{ isLoading ? '...' : stats.totalHouses }}</p>
            </div>
            <div class="text-4xl">🏘</div>
          </div>
        </div>

        <div class="card hover:shadow-lg transition">
          <div class="flex items-center justify-between">
            <div>
              <p class="text-sm text-gray-600 dark:text-gray-400 mb-1">Sold Houses</p>
              <p class="text-3xl font-bold text-green-600">{{ isLoading ? '...' : stats.soldHouses }}</p>
            </div>
            <div class="text-4xl">✅</div>
          </div>
        </div>

        <div class="card hover:shadow-lg transition">
          <div class="flex items-center justify-between">
            <div>
              <p class="text-sm text-gray-600 dark:text-gray-400 mb-1">Available</p>
              <p class="text-3xl font-bold text-blue-600">{{ isLoading ? '...' : stats.availableHouses }}</p>
            </div>
            <div class="text-4xl">🏠</div>
          </div>
        </div>

        <div class="card hover:shadow-lg transition">
          <div class="flex items-center justify-between">
            <div>
              <p class="text-sm text-gray-600 dark:text-gray-400 mb-1">Pending Houses</p>
              <p class="text-3xl font-bold text-orange-600">{{ isLoading ? '...' : (reportData?.status.pending || 0) }}</p>
            </div>
            <div class="text-4xl">⏳</div>
          </div>
        </div>
      </div>

      <!-- Revenue Cards -->
      <div class="grid grid-cols-1 md:grid-cols-2 gap-6 mb-8">
        <div class="card bg-gradient-to-br from-primary-500 to-primary-700 text-white">
          <p class="text-sm mb-1 opacity-90">Estimated Total Revenue</p>
          <p class="text-4xl font-bold mb-2">{{ isLoading ? '...' : formatPrice(stats.totalRevenue) }}</p>
          <p class="text-sm opacity-75">Based on sold houses × average price</p>
        </div>

        <div class="card bg-gradient-to-br from-green-500 to-green-700 text-white">
          <p class="text-sm mb-1 opacity-90">Estimated Monthly Revenue</p>
          <p class="text-4xl font-bold mb-2">{{ isLoading ? '...' : formatPrice(stats.monthlyRevenue) }}</p>
          <p class="text-sm opacity-75">Projection (12% of total estimate)</p>
        </div>
      </div>

      <!-- Recent Activity -->
      <div class="grid grid-cols-1 lg:grid-cols-2 gap-6">
        <!-- Recent Sales -->
        <div class="card">
          <div class="flex justify-between items-center mb-6">
            <h2 class="text-xl font-bold">Latest Listings</h2>
            <RouterLink to="/admin/houses" class="text-primary-600 hover:text-primary-700 text-sm font-medium">
              View All →
            </RouterLink>
          </div>

          <div v-if="isLoading" class="space-y-4">
            <div v-for="n in 3" :key="n" class="animate-pulse p-4 bg-gray-50 dark:bg-gray-700/50 rounded-lg h-20"></div>
          </div>

          <div v-else-if="recentActivity.length" class="space-y-4">
            <div
              v-for="house in recentActivity"
              :key="house.id"
              class="flex items-center justify-between p-4 bg-gray-50 dark:bg-gray-700/50 rounded-lg"
            >
              <div class="flex-1">
                <p class="font-semibold mb-1">{{ house.title }}</p>
                <p class="text-sm text-gray-600 dark:text-gray-400">{{ house.city }}, {{ house.state }}</p>
              </div>
              <div class="text-right">
                <p class="font-bold text-primary-600">{{ formatPrice(house.basePrice) }}</p>
                <p class="text-xs text-gray-500">{{ formatDate(house.createdAt) }}</p>
              </div>
            </div>
          </div>

          <p v-else class="text-sm text-gray-500 dark:text-gray-400">No recent listings available.</p>
        </div>

        <!-- Quick Actions -->
        <div class="card">
          <h2 class="text-xl font-bold mb-6">Quick Actions</h2>
          
          <div class="grid grid-cols-2 gap-4">
            <RouterLink to="/admin/houses" class="btn-primary text-center py-4">
              <div class="text-3xl mb-2">➕</div>
              <div class="text-sm">Add House</div>
            </RouterLink>
            
            <RouterLink to="/admin/installments" class="btn-secondary text-center py-4">
              <div class="text-3xl mb-2">📋</div>
              <div class="text-sm">Manage Installments</div>
            </RouterLink>
            
            <RouterLink to="/admin/messages" class="btn-secondary text-center py-4">
              <div class="text-3xl mb-2">✉️</div>
              <div class="text-sm">
                Messages
                <span v-if="stats.pendingMessages > 0" class="ml-1 bg-red-500 text-white text-xs px-2 py-0.5 rounded-full">
                  {{ stats.pendingMessages }}
                </span>
              </div>
            </RouterLink>
            
            <RouterLink to="/admin/reports" class="btn-secondary text-center py-4">
              <div class="text-3xl mb-2">📊</div>
              <div class="text-sm">View Reports</div>
            </RouterLink>
          </div>
        </div>
      </div>

      <!-- Alerts -->
      <div class="mt-8 space-y-4">
        <div class="bg-yellow-50 dark:bg-yellow-900/30 border-l-4 border-yellow-400 p-4 rounded">
          <div class="flex items-start">
            <span class="text-2xl mr-3">⚠️</span>
            <div>
              <h3 class="font-semibold text-yellow-800 dark:text-yellow-400 mb-1">Pending Listings</h3>
              <p class="text-sm text-yellow-700 dark:text-yellow-500">
                {{ reportData?.status.pending || 0 }} properties are pending approval
              </p>
            </div>
          </div>
        </div>

        <div class="bg-blue-50 dark:bg-blue-900/30 border-l-4 border-blue-400 p-4 rounded">
          <div class="flex items-start">
            <span class="text-2xl mr-3">📊</span>
            <div>
              <h3 class="font-semibold text-blue-800 dark:text-blue-400 mb-1">Live Analytics</h3>
              <p class="text-sm text-blue-700 dark:text-blue-500">
                Check advanced charts, CSV export, and auto-refresh in Reports.
              </p>
            </div>
          </div>
        </div>
      </div>
    </div>
  </AdminLayout>
</template>
