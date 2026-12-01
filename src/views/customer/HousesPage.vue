<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import MainLayout from '@/components/layouts/MainLayout.vue'
import HouseCard from '@/components/HouseCard.vue'
import { useHouseStore } from '@/stores/house'

const houseStore = useHouseStore()
const showFilters = ref(false)
const pageError = ref<string | null>(null)
const searchKeyword = ref('')
const minPrice = ref<number | undefined>(undefined)
const maxPrice = ref<number | undefined>(undefined)
const minSize = ref<number | undefined>(undefined)
const maxSize = ref<number | undefined>(undefined)
const selectedType = ref('all')

onMounted(async () => {
  try {
    await houseStore.searchHouses({ page: 0, size: 20 })
    pageError.value = null
  } catch (err: any) {
    pageError.value = err?.response?.data?.error || 'Failed to load properties from backend.'
  }
})

const retryLoad = async () => {
  try {
    await houseStore.searchHouses({ page: 0, size: 20 })
    pageError.value = null
  } catch (err: any) {
    pageError.value = err?.response?.data?.error || 'Failed to load properties from backend.'
  }
}

const filteredHouses = computed(() => {
  return (houseStore.houses || []).filter(house => {
    const matchesKeyword = !searchKeyword.value ||
      house.title?.toLowerCase().includes(searchKeyword.value.toLowerCase()) ||
      house.city?.toLowerCase().includes(searchKeyword.value.toLowerCase()) ||
      house.state?.toLowerCase().includes(searchKeyword.value.toLowerCase())

    const rawPrice = (house as any).basePrice || (house as any).price || 0
    const matchesMinPrice = minPrice.value === undefined || rawPrice >= minPrice.value
    const matchesMaxPrice = maxPrice.value === undefined || rawPrice <= maxPrice.value

    const rawSize = house.squareFeet || 0
    const matchesMinSize = minSize.value === undefined || rawSize >= minSize.value
    const matchesMaxSize = maxSize.value === undefined || rawSize <= maxSize.value

    const houseType = house.propertyType || ''
    const matchesType = selectedType.value === 'all' || houseType.toLowerCase() === selectedType.value

    return matchesKeyword && matchesMinPrice && matchesMaxPrice && matchesMinSize && matchesMaxSize && matchesType
  })
})

const resultCount = computed(() => filteredHouses.value.length)

const clearFilters = () => {
  searchKeyword.value = ''
  minPrice.value = undefined
  maxPrice.value = undefined
  minSize.value = undefined
  maxSize.value = undefined
  selectedType.value = 'all'
}
</script>

<template>
  <MainLayout>
    <!-- Page header -->
    <div class="bg-gradient-to-br from-slate-900 via-blue-950 to-sky-900 text-white py-16 relative overflow-hidden">
      <div class="absolute inset-0 opacity-[0.04]" style="background-image: linear-gradient(rgba(148,219,255,1) 1px, transparent 1px), linear-gradient(90deg, rgba(148,219,255,1) 1px, transparent 1px); background-size: 60px 60px; pointer-events:none;"></div>
      <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 relative z-10">
        <span class="inline-flex items-center gap-2 bg-sky-500/10 border border-sky-500/20 text-sky-300 px-4 py-1.5 rounded-full text-sm font-semibold mb-4 backdrop-blur-sm">
          🏘️ All Properties
        </span>
        <h1 class="text-4xl md:text-5xl font-extrabold tracking-tight mb-3">Browse Houses</h1>
        <p class="text-lg text-slate-300">Find your perfect home from our collection of premium properties</p>
      </div>
    </div>

    <div class="bg-slate-50 dark:bg-gray-950 min-h-screen">
      <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-10">

        <!-- Search & Filter Bar -->
        <div class="card mb-6 shadow-sm">
          <div class="flex flex-col md:flex-row gap-3">
            <div class="flex-1 relative">
              <label for="house-search" class="sr-only">Search properties by title or location</label>
              <span class="absolute left-4 top-1/2 -translate-y-1/2 text-gray-400 text-sm" aria-hidden="true">🔍</span>
              <input
                id="house-search"
                v-model="searchKeyword"
                type="text"
                placeholder="Search by title, location..."
                class="input-field pl-10"
              />
            </div>
            <button
              type="button"
              @click="showFilters = !showFilters"
              class="btn-secondary min-h-[44px]"
              :aria-expanded="showFilters"
              aria-controls="advanced-filters"
            >
              <span>{{ showFilters ? '✕ Hide Filters' : '⚙️ Filters' }}</span>
            </button>
          </div>

          <!-- Advanced Filters -->
          <div id="advanced-filters" v-if="showFilters" class="mt-5 pt-5 border-t border-gray-100 dark:border-gray-800">
            <div class="grid grid-cols-1 md:grid-cols-3 gap-4">
              <div>
                <label for="filter-min-price" class="block text-xs font-semibold text-gray-500 dark:text-gray-400 uppercase tracking-wide mb-2">Min Price</label>
                <input id="filter-min-price" v-model.number="minPrice" type="number" placeholder="$0" class="input-field" />
              </div>
              <div>
                <label for="filter-max-price" class="block text-xs font-semibold text-gray-500 dark:text-gray-400 uppercase tracking-wide mb-2">Max Price</label>
                <input id="filter-max-price" v-model.number="maxPrice" type="number" placeholder="$1,000,000+" class="input-field" />
              </div>
              <div>
                <label for="filter-min-size" class="block text-xs font-semibold text-gray-500 dark:text-gray-400 uppercase tracking-wide mb-2">Min Size (sqm)</label>
                <input id="filter-min-size" v-model.number="minSize" type="number" placeholder="0" class="input-field" />
              </div>
              <div>
                <label for="filter-max-size" class="block text-xs font-semibold text-gray-500 dark:text-gray-400 uppercase tracking-wide mb-2">Max Size (sqm)</label>
                <input id="filter-max-size" v-model.number="maxSize" type="number" placeholder="1000+" class="input-field" />
              </div>
              <div>
                <label for="filter-property-type" class="block text-xs font-semibold text-gray-500 dark:text-gray-400 uppercase tracking-wide mb-2">Property Type</label>
                <select id="filter-property-type" v-model="selectedType" class="input-field">
                  <option value="all">All Types</option>
                  <option value="villa">Villa</option>
                  <option value="condo">Condo</option>
                  <option value="townhouse">Townhouse</option>
                  <option value="apartment">Apartment</option>
                </select>
              </div>
              <div class="flex items-end">
                <button type="button" @click="clearFilters" class="btn-secondary w-full min-h-[44px]">
                  ✕ Clear All Filters
                </button>
              </div>
            </div>
          </div>
        </div>

        <!-- Results Count -->
        <div class="mb-6 flex items-center justify-between">
          <p class="text-sm text-gray-500 dark:text-gray-400">
            Showing <span class="font-bold text-sky-600 dark:text-sky-400 text-base">{{ resultCount }}</span> properties
          </p>
          <button @click="retryLoad" class="btn-secondary py-2 px-3 text-sm">Refresh</button>
        </div>

        <div v-if="pageError" class="mb-6 bg-red-50 dark:bg-red-900/20 border border-red-200 dark:border-red-800 rounded-xl px-4 py-3 flex items-center justify-between gap-4">
          <p class="text-sm text-red-700 dark:text-red-300 font-medium">{{ pageError }}</p>
          <button @click="retryLoad" class="btn-secondary py-1.5 px-3 text-sm">Retry</button>
        </div>

        <!-- Loading State -->
        <div v-if="houseStore.isLoading" class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-8">
          <div v-for="n in 6" :key="n" class="card animate-pulse">
            <div class="h-48 bg-gray-200 dark:bg-gray-800 rounded-xl mb-4"></div>
            <div class="h-5 bg-gray-200 dark:bg-gray-800 rounded w-3/4 mb-3"></div>
            <div class="h-4 bg-gray-200 dark:bg-gray-800 rounded w-full mb-2"></div>
            <div class="h-4 bg-gray-200 dark:bg-gray-800 rounded w-2/3"></div>
          </div>
        </div>

        <!-- Houses Grid -->
        <div v-else-if="resultCount > 0" class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-8">
          <HouseCard v-for="house in filteredHouses" :key="house.id" :house="house" />
        </div>

        <!-- No Results -->
        <div v-else class="text-center py-20">
          <div class="w-24 h-24 bg-sky-100 dark:bg-sky-900/30 rounded-3xl flex items-center justify-center text-5xl mx-auto mb-6">🏠</div>
          <h3 class="text-2xl font-bold text-gray-900 dark:text-white mb-2">
            {{ (houseStore.houses?.length || 0) === 0 ? 'No Properties Available' : 'No Results Found' }}
          </h3>
          <p class="text-gray-500 dark:text-gray-400 mb-6 max-w-md mx-auto">
            {{ (houseStore.houses?.length || 0) === 0
              ? 'Please make sure the backend server is running to load properties.'
              : 'Try adjusting your filters to find more properties.' }}
          </p>
          <button @click="clearFilters" class="btn-primary">Clear All Filters</button>
        </div>
      </div>
    </div>
  </MainLayout>
</template>
