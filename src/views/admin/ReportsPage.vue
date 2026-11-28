<script setup lang="ts">
import { computed, onMounted, onBeforeUnmount, ref, watch } from 'vue'
import AdminLayout from '@/components/layouts/AdminLayout.vue'
import { reportsAPI, type ReportsData, type DateRange } from '@/api/reports'

const isLoading = ref(false)
const error = ref<string | null>(null)
const data = ref<ReportsData | null>(null)
const storedRange = (localStorage.getItem('admin_reports_range') as DateRange | null)
const selectedRange = ref<DateRange>(storedRange && ['7d', '30d', '90d', 'all'].includes(storedRange) ? storedRange : 'all')
const autoRefreshEnabled = ref(localStorage.getItem('admin_reports_auto_refresh') === 'true')
const lastUpdatedAt = ref<string>('')
let autoRefreshTimer: number | null = null

const rangeOptions: Array<{ label: string; value: DateRange }> = [
  { label: 'Last 7 days', value: '7d' },
  { label: 'Last 30 days', value: '30d' },
  { label: 'Last 90 days', value: '90d' },
  { label: 'All time', value: 'all' }
]

const formatCurrency = (value: number) =>
  new Intl.NumberFormat('en-US', {
    style: 'currency',
    currency: 'USD',
    minimumFractionDigits: 0
  }).format(value)

const propertyTypeRows = computed(() => {
  const types = data.value?.propertyTypes || {}
  return Object.entries(types)
    .map(([name, count]) => ({
      name,
      count: Number(count) || 0
    }))
    .sort((a, b) => b.count - a.count)
})

const statusRows = computed(() => {
  if (!data.value) return []
  return [
    { label: 'Available', key: 'available', value: data.value.status.available, color: '#22c55e' },
    { label: 'Pending', key: 'pending', value: data.value.status.pending, color: '#f59e0b' },
    { label: 'Sold', key: 'sold', value: data.value.status.sold, color: '#3b82f6' },
    { label: 'Draft', key: 'draft', value: data.value.status.draft, color: '#94a3b8' }
  ]
})

const totalStatus = computed(() => statusRows.value.reduce((sum, row) => sum + row.value, 0))

const donutStyle = computed(() => {
  if (!totalStatus.value) {
    return {
      background: 'conic-gradient(#e2e8f0 0deg 360deg)'
    }
  }

  let start = 0
  const segments = statusRows.value.map((row) => {
    const angle = (row.value / totalStatus.value) * 360
    const end = start + angle
    const segment = `${row.color} ${start.toFixed(2)}deg ${end.toFixed(2)}deg`
    start = end
    return segment
  })

  return {
    background: `conic-gradient(${segments.join(', ')})`
  }
})

const maxPropertyCount = computed(() => {
  const values = propertyTypeRows.value.map((row) => row.count)
  return values.length ? Math.max(...values) : 0
})

const loadReports = async () => {
  isLoading.value = true
  error.value = null
  try {
    data.value = await reportsAPI.getReportsData(selectedRange.value)
    lastUpdatedAt.value = new Date().toLocaleString('en-US', {
      month: 'short',
      day: 'numeric',
      year: 'numeric',
      hour: '2-digit',
      minute: '2-digit',
      second: '2-digit'
    })
  } catch (err: any) {
    error.value = err?.response?.data?.error || 'Failed to load reports data'
  } finally {
    isLoading.value = false
  }
}

const startAutoRefresh = () => {
  if (autoRefreshTimer) window.clearInterval(autoRefreshTimer)
  autoRefreshTimer = window.setInterval(() => {
    loadReports()
  }, 30000)
}

const stopAutoRefresh = () => {
  if (!autoRefreshTimer) return
  window.clearInterval(autoRefreshTimer)
  autoRefreshTimer = null
}

const exportCsv = () => {
  if (!data.value) return

  const rows: Array<[string, string]> = [
    ['Generated At', generatedAt.value],
    ['Last Updated', lastUpdatedAt.value],
    ['Range', selectedRange.value],
    ['Total Houses', String(data.value.totalHouses)],
    ['Average Price', String(data.value.prices.averagePrice)],
    ['Min Price', String(data.value.prices.minPrice)],
    ['Max Price', String(data.value.prices.maxPrice)],
    ['Status Available', String(data.value.status.available)],
    ['Status Pending', String(data.value.status.pending)],
    ['Status Sold', String(data.value.status.sold)],
    ['Status Draft', String(data.value.status.draft)]
  ]

  propertyTypeRows.value.forEach((row) => {
    rows.push([`Property Type ${row.name.toUpperCase()}`, String(row.count)])
  })

  const csv = rows.map(([k, v]) => `"${k}","${String(v).replace(/"/g, '""')}"`).join('\n')
  const blob = new Blob([csv], { type: 'text/csv;charset=utf-8;' })
  const url = URL.createObjectURL(blob)
  const link = document.createElement('a')
  link.href = url
  link.download = `future-home-reports-${selectedRange.value}.csv`
  link.click()
  URL.revokeObjectURL(url)
}

watch(selectedRange, () => {
  localStorage.setItem('admin_reports_range', selectedRange.value)
  loadReports()
})

watch(autoRefreshEnabled, (enabled) => {
  localStorage.setItem('admin_reports_auto_refresh', String(enabled))
  if (enabled) startAutoRefresh()
  else stopAutoRefresh()
})

onMounted(async () => {
  await loadReports()
})

onBeforeUnmount(() => {
  stopAutoRefresh()
})

const generatedAt = computed(() =>
  new Date().toLocaleString('en-US', {
    month: 'short',
    day: 'numeric',
    year: 'numeric',
    hour: '2-digit',
    minute: '2-digit'
  })
)
</script>

<template>
  <AdminLayout>
    <div>
      <div class="mb-8 flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4">
        <div>
          <h1 class="text-3xl font-bold mb-2">Reports</h1>
          <p class="text-gray-600 dark:text-gray-400">Business analytics and operational insights</p>
        </div>
        <div class="text-sm text-gray-500 dark:text-gray-400 text-right">
          <div>Generated: {{ generatedAt }}</div>
          <div v-if="lastUpdatedAt">Updated: {{ lastUpdatedAt }}</div>
        </div>
      </div>

      <div class="card mb-8">
        <div class="grid grid-cols-1 md:grid-cols-3 gap-4 items-end">
          <div>
            <label class="block text-sm font-medium mb-2">Date Range</label>
            <select v-model="selectedRange" class="input-field w-full">
              <option v-for="opt in rangeOptions" :key="opt.value" :value="opt.value">
                {{ opt.label }}
              </option>
            </select>
          </div>

          <div class="flex items-center gap-3 md:justify-center">
            <input id="auto-refresh" v-model="autoRefreshEnabled" type="checkbox" class="w-4 h-4">
            <label for="auto-refresh" class="text-sm">Auto-refresh every 30 seconds</label>
          </div>

          <div class="md:justify-self-end">
            <button @click="exportCsv" class="btn-primary w-full md:w-auto" :disabled="!data">
              Export CSV
            </button>
          </div>
        </div>
      </div>

      <div v-if="isLoading" class="card">
        <p class="text-gray-600 dark:text-gray-400">Loading reports...</p>
      </div>

      <div v-else-if="error" class="card border border-red-200 dark:border-red-900 bg-red-50 dark:bg-red-900/20">
        <p class="text-red-700 dark:text-red-300 font-medium">{{ error }}</p>
      </div>

      <div v-else-if="data" class="space-y-8">
        <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6">
          <div class="card">
            <p class="text-sm text-gray-600 dark:text-gray-400 mb-1">Total Houses</p>
            <p class="text-3xl font-bold">{{ data.totalHouses }}</p>
          </div>
          <div class="card">
            <p class="text-sm text-gray-600 dark:text-gray-400 mb-1">Average Price</p>
            <p class="text-3xl font-bold">{{ formatCurrency(data.prices.averagePrice) }}</p>
          </div>
          <div class="card">
            <p class="text-sm text-gray-600 dark:text-gray-400 mb-1">Min Price</p>
            <p class="text-3xl font-bold">{{ formatCurrency(data.prices.minPrice) }}</p>
          </div>
          <div class="card">
            <p class="text-sm text-gray-600 dark:text-gray-400 mb-1">Max Price</p>
            <p class="text-3xl font-bold">{{ formatCurrency(data.prices.maxPrice) }}</p>
          </div>
        </div>

        <div class="grid grid-cols-1 lg:grid-cols-2 gap-6">
          <div class="card">
            <h3 class="text-lg font-bold mb-4">Status Breakdown</h3>
            <div class="flex flex-col sm:flex-row sm:items-center gap-6">
              <div class="relative w-40 h-40 rounded-full shrink-0" :style="donutStyle">
                <div class="absolute inset-6 rounded-full bg-white dark:bg-gray-900 flex items-center justify-center">
                  <div class="text-center">
                    <p class="text-2xl font-bold">{{ totalStatus }}</p>
                    <p class="text-xs text-gray-500 dark:text-gray-400">Total</p>
                  </div>
                </div>
              </div>
              <div class="space-y-3 text-sm flex-1">
                <div v-for="row in statusRows" :key="row.key" class="flex items-center justify-between gap-4">
                  <div class="flex items-center gap-2">
                    <span class="inline-block w-3 h-3 rounded-full" :style="{ backgroundColor: row.color }"></span>
                    <span>{{ row.label }}</span>
                  </div>
                  <span class="font-semibold">{{ row.value }}</span>
                </div>
              </div>
            </div>
          </div>

          <div class="card">
            <h3 class="text-lg font-bold mb-4">Property Type Distribution</h3>
            <div v-if="propertyTypeRows.length" class="space-y-4 text-sm">
              <div v-for="row in propertyTypeRows" :key="row.name">
                <div class="flex items-center justify-between mb-1">
                  <span class="uppercase">{{ row.name }}</span>
                  <span class="font-semibold">{{ row.count }}</span>
                </div>
                <div class="h-2 rounded-full bg-gray-100 dark:bg-gray-800 overflow-hidden">
                  <div
                    class="h-full rounded-full bg-gradient-to-r from-sky-500 to-blue-600"
                    :style="{ width: `${maxPropertyCount ? (row.count / maxPropertyCount) * 100 : 0}%` }"
                  ></div>
                </div>
              </div>
            </div>
            <p v-else class="text-gray-500 dark:text-gray-400">No property type data found.</p>
          </div>
        </div>
      </div>
    </div>
  </AdminLayout>
</template>
