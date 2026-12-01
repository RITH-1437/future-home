<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { useRoute, RouterLink } from 'vue-router'
import MainLayout from '@/components/layouts/MainLayout.vue'
import HouseViewer3D from '@/components/ThreeD/HouseViewer3D.vue'
import { houseAPI, type House } from '@/api/houses'
import { useHouseStore } from '@/stores/house'
import { useAuthStore } from '@/stores/auth'

const route = useRoute()
const houseStore = useHouseStore()
const authStore = useAuthStore()
const currentImageIndex = ref(0)
const viewMode = ref<'gallery' | '3d'>('gallery')
const similarHouses = ref<House[]>([])
const showScheduleModal = ref(false)

const house = computed(() => houseStore.currentHouse)
const pageError = ref<string | null>(null)

onMounted(async () => {
  const id = parseInt(route.params.id as string)
  if (isNaN(id)) {
    pageError.value = 'Invalid house ID'
    return
  }

  // Clear previous house so we don't flicker stale content
  houseStore.currentHouse = null
  pageError.value = null

  try {
    await houseStore.fetchHouseById(id)
  } catch (err: any) {
    pageError.value = err?.response?.data?.error || 'Failed to load house details.'
    return
  }

  try {
    similarHouses.value = await houseAPI.getSimilarHouses(id, 3)
  } catch {
    // Similar houses are optional — fail silently
  }
})

const formatPrice = (price: number) => {
  return new Intl.NumberFormat('en-US', { style: 'currency', currency: 'USD', minimumFractionDigits: 0 }).format(price)
}

const finalPrice = computed(() => {
  if (!house.value) return 0
  return house.value.basePrice // Removed discount logic as it's not in backend
})

const nextImage = () => {
  if (house.value && house.value.images && currentImageIndex.value < house.value.images.length - 1) {
    currentImageIndex.value++
  } else {
    currentImageIndex.value = 0
  }
}

const prevImage = () => {
  if (house.value && house.value.images && currentImageIndex.value > 0) {
    currentImageIndex.value--
  } else if (house.value && house.value.images) {
    currentImageIndex.value = house.value.images.length - 1
  }
}

const handleSchedule = () => {
  showScheduleModal.value = false;
  alert('Visit Scheduled! An agent will contact you shortly.');
}

const onRoomSelected = (room: any) => {
  console.log('Room selected:', room)
}

const onModelLoaded = (model: any) => {
  console.log('3D model loaded:', model)
}

const onModelError = (error: string) => {
  console.error('3D model error:', error)
}
</script>

<template>
  <MainLayout>
    <div class="bg-gray-50 dark:bg-gray-900 min-h-screen">
      <!-- Loading State -->
      <div v-if="houseStore.isLoadingDetails" class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-12 text-center">
        <div class="inline-block animate-spin rounded-full h-12 w-12 border-b-2 border-primary-600"></div>
        <p class="mt-4 text-gray-600 dark:text-gray-400">Loading house details...</p>
      </div>

      <!-- Error State -->
      <div v-else-if="pageError" class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-12 text-center">
        <div class="text-6xl mb-4">⚠️</div>
        <h2 class="text-3xl font-bold mb-2">Something went wrong</h2>
        <p class="text-gray-600 dark:text-gray-400 mb-6">{{ pageError }}</p>
        <RouterLink to="/houses" class="btn-primary">Browse All Houses</RouterLink>
      </div>

      <!-- House Details -->
      <div v-else-if="house" class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
        <!-- Back Button -->
        <RouterLink to="/houses" class="inline-flex items-center text-primary-600 hover:text-primary-700 mb-6">
          <span class="mr-2">←</span> Back to Houses
        </RouterLink>

        <div class="grid grid-cols-1 lg:grid-cols-2 gap-8 mb-8">
          <!-- Image Gallery / 3D Viewer -->
          <div>
            <!-- View Mode Toggle -->
            <div class="flex mb-4 bg-gray-100 dark:bg-gray-800 rounded-lg p-1">
              <button
                @click="viewMode = 'gallery'"
                :class="[
                  'flex-1 px-4 py-2 rounded-md text-sm font-medium transition-all',
                  viewMode === 'gallery' 
                    ? 'bg-white dark:bg-gray-700 text-gray-900 dark:text-white shadow-sm' 
                    : 'text-gray-500 dark:text-gray-400 hover:text-gray-700 dark:hover:text-gray-200'
                ]"
              >
                📸 Gallery
              </button>
              <button
                @click="viewMode = '3d'"
                :class="[
                  'flex-1 px-4 py-2 rounded-md text-sm font-medium transition-all',
                  viewMode === '3d' 
                    ? 'bg-white dark:bg-gray-700 text-gray-900 dark:text-white shadow-sm' 
                    : 'text-gray-500 dark:text-gray-400 hover:text-gray-700 dark:hover:text-gray-200'
                ]"
              >
                🏠 3D Tour
              </button>
            </div>

            <!-- Gallery View -->
            <div v-if="viewMode === 'gallery'">
              <div class="relative rounded-lg overflow-hidden mb-4">
                <img
                  :src="(house.images && house.images.length > 0) ? house.images[currentImageIndex]?.imageUrl : 'https://via.placeholder.com/800x600'"
                  :alt="house.title"
                  class="w-full h-96 object-cover"
                />
                
                <!-- Navigation Arrows -->
                <button
                  type="button"
                  v-if="house.images && house.images.length > 1"
                  @click="prevImage"
                  aria-label="Previous image"
                  class="absolute left-3 top-1/2 transform -translate-y-1/2 bg-black/60 hover:bg-black/80 text-white w-11 h-11 flex items-center justify-center rounded-full transition-colors"
                >
                  ←
                </button>
                <button
                  type="button"
                  v-if="house.images && house.images.length > 1"
                  @click="nextImage"
                  aria-label="Next image"
                  class="absolute right-3 top-1/2 transform -translate-y-1/2 bg-black/60 hover:bg-black/80 text-white w-11 h-11 flex items-center justify-center rounded-full transition-colors"
                >
                  →
                </button>

                <!-- Badges -->
                <div class="absolute top-4 left-4 flex gap-2">
                  <span class="bg-primary-600 text-white px-3 py-1 rounded-full text-sm font-semibold uppercase">
                    {{ house.propertyType }}
                  </span>
                </div>

                <!-- Status -->
                <div class="absolute top-4 right-4">
                  <span :class="[
                    'px-3 py-1 rounded-full text-sm font-semibold',
                    house.status === 'AVAILABLE' ? 'bg-green-500 text-white' : 'bg-gray-500 text-white'
                  ]">
                    {{ house.status }}
                  </span>
                </div>

                <!-- Image Indicators -->
                <div v-if="house.images && house.images.length > 1" class="absolute bottom-4 left-1/2 transform -translate-x-1/2 flex gap-2">
                  <button
                    type="button"
                    v-for="(_, index) in house.images"
                    :key="index"
                    @click="currentImageIndex = index"
                    :aria-label="`View image ${index + 1} of ${house.images.length}`"
                    :aria-current="currentImageIndex === index ? 'true' : undefined"
                    :class="[
                      'w-3 h-3 rounded-full transition-colors',
                      currentImageIndex === index ? 'bg-white' : 'bg-white/50 hover:bg-white/80'
                    ]"
                  />
                </div>
              </div>

              <!-- Thumbnail Grid -->
              <div v-if="house.images && house.images.length > 1" class="grid grid-cols-4 gap-2">
                <button
                  v-for="(image, index) in house.images"
                  :key="image.id || index"
                  @click="currentImageIndex = index"
                  :class="[
                    'rounded-lg overflow-hidden border-2',
                    currentImageIndex === index ? 'border-primary-600' : 'border-transparent'
                  ]"
                >
                  <img :src="image.imageUrl" :alt="`${house.title} ${index + 1}`" class="w-full h-20 object-cover" />
                </button>
              </div>
            </div>

            <!-- 3D Viewer -->
            <div v-else class="h-96 rounded-lg overflow-hidden">
              <HouseViewer3D
                :house-id="house.id"
                :auto-rotate="true"
                :enable-vr="true"
                @room-selected="onRoomSelected"
                @model-loaded="onModelLoaded"
                @error="onModelError"
                class="w-full h-full"
              />
            </div>
          </div>

          <!-- Details -->
          <div>
            <h1 class="text-4xl font-bold mb-4">{{ house.title }}</h1>
            
            <div class="flex items-center text-gray-600 dark:text-gray-400 mb-4">
              <span class="mr-2">📍</span>
              <span>{{ house.city }}, {{ house.state }} {{ house.postalCode }}</span>
            </div>

            <!-- Price -->
            <div class="mb-6">
              <div class="text-4xl font-bold text-primary-600">
                {{ formatPrice(finalPrice) }}
              </div>
              <p class="text-sm text-gray-500 mt-2">
                Or 50% down payment + 2% monthly installments
              </p>
            </div>

            <!-- Key Info -->
            <div class="grid grid-cols-2 gap-4 mb-6">
              <div class="card">
                <div class="text-sm text-gray-600 dark:text-gray-400">Size</div>
                <div class="text-2xl font-bold">{{ house.squareFeet || 0 }} sqm</div>
              </div>
              <div class="card">
                <div class="text-sm text-gray-600 dark:text-gray-400">Type</div>
                <div class="text-2xl font-bold capitalize">{{ house.propertyType }}</div>
              </div>
            </div>

            <!-- Description -->
            <div class="mb-6">
              <h2 class="text-2xl font-bold mb-3">Description</h2>
              <p class="text-gray-700 dark:text-gray-300">{{ house.description }}</p>
            </div>

            <!-- Features -->
            <div class="mb-6">
              <h2 class="text-2xl font-bold mb-3">Features</h2>
              <div class="flex flex-wrap gap-2">
                <span
                  v-for="feature in house.features"
                  :key="feature"
                  class="bg-primary-100 dark:bg-primary-900 text-primary-800 dark:text-primary-200 px-4 py-2 rounded-full text-sm"
                >
                  {{ feature }}
                </span>
              </div>
            </div>

            <!-- Actions -->
            <div class="space-y-4">
              <!-- Primary Customize Button -->
              <RouterLink
                v-if="authStore.isAuthenticated && house.status === 'AVAILABLE'"
                :to="`/houses/${house.id}/real-time-customize`"
                class="block w-full bg-gradient-to-r from-primary-600 to-primary-700 hover:from-primary-700 hover:to-primary-800 text-white font-bold py-4 px-6 rounded-xl text-center shadow-lg hover:shadow-xl transition-all duration-300 transform hover:-translate-y-1"
              >
                <span class="flex items-center justify-center text-lg">
                  <span class="text-2xl mr-3">🤖</span>
                  AI 3D Real-Time Customizer
                </span>
                <span class="block text-sm font-normal mt-1 opacity-90">Design your home dynamically with our AI</span>
              </RouterLink>
              
              <!-- 3D Tour Button -->
              <RouterLink
                :to="`/houses/${house.id}/3d-tour`"
                class="block w-full bg-gradient-to-r from-purple-600 to-blue-600 hover:from-purple-700 hover:to-blue-700 text-white font-bold py-4 px-6 rounded-xl text-center shadow-lg hover:shadow-xl transition-all duration-300 transform hover:-translate-y-1"
              >
                <span class="flex items-center justify-center text-lg">
                  <span class="text-2xl mr-3">🏠</span>
                  Immersive 3D Virtual Tour
                </span>
                <span class="block text-sm font-normal mt-1 opacity-90">Explore every room in stunning 3D detail</span>
              </RouterLink>
              
              <RouterLink
                v-if="!authStore.isAuthenticated"
                to="/login"
                class="block w-full btn-primary text-center py-4 text-lg"
              >
                Login to Customize & Purchase
              </RouterLink>
              <button
                v-else-if="house.status !== 'AVAILABLE'"
                disabled
                class="w-full btn-secondary opacity-50 cursor-not-allowed py-4 text-lg"
              >
                Not Available
              </button>
              
              <!-- Secondary Actions: Call & Schedule -->
              <div class="grid grid-cols-2 gap-3 mt-4">
                <button @click="showScheduleModal = true" class="btn-primary py-3 flex items-center justify-center gap-2">
                  <span>📅</span> Schedule Visit
                </button>
                <button class="btn-primary bg-emerald-600 hover:bg-emerald-700 text-white flex items-center justify-center gap-2">
                  <span>💬</span> Chat with Agent
                </button>
              </div>

              <!-- Secondary Actions: Contact & Save & Finance -->
              <div class="grid grid-cols-3 gap-3">
                <button class="btn-secondary py-3 flex items-center justify-center gap-2">
                  <span>📞</span> Call
                </button>
                <button @click="houseStore.toggleFavorite(house.id)" class="btn-secondary py-3 flex items-center justify-center gap-2">
                  <span>❤️</span> Save
                </button>
                <button class="btn-secondary py-3 flex items-center justify-center gap-2" title="Mortgage Calculator">
                  <span>💳</span> Finance
                </button>
              </div>
            </div>
          </div>
        </div>

        <!-- Map Section -->
        <div v-if="house.latitude && house.longitude" class="card mb-8">
          <h2 class="text-2xl font-bold mb-4">Location</h2>
          <div class="bg-gray-200 dark:bg-gray-700 rounded-lg h-96 flex items-center justify-center">
            <p class="text-gray-600 dark:text-gray-400">
              🗺️ Map would be displayed here ({{ house.latitude }}, {{ house.longitude }})
              <br />
              <span class="text-sm">Integrate with Google Maps or Leaflet</span>
            </p>
          </div>
        </div>

        <!-- 6. Smart Recommendations: Similar Homes -->
        <div v-if="similarHouses.length > 0" class="mt-16">
          <h2 class="text-3xl font-bold mb-6 border-b pb-2">Similar Homes You May Like</h2>
          <div class="grid grid-cols-1 md:grid-cols-3 gap-6">
            <div v-for="sim in similarHouses" :key="sim.id" class="card p-0 overflow-hidden hover:shadow-xl transition-shadow cursor-pointer">
              <RouterLink :to="`/houses/${sim.id}`">
                <div class="h-48 overflow-hidden">
                  <img :src="(sim.images && sim.images.length > 0) ? sim.images[0].imageUrl : 'https://via.placeholder.com/400x300'" class="w-full h-full object-cover transform hover:scale-110 transition-transform duration-500" />
                </div>
                <div class="p-4">
                  <h3 class="font-bold text-lg truncate">{{ sim.title }}</h3>
                  <p class="text-primary-600 font-bold mb-2">{{ formatPrice(sim.basePrice) }}</p>
                  <p class="text-sm text-gray-500">{{ sim.city }}, {{ sim.state }}</p>
                </div>
              </RouterLink>
            </div>
          </div>
        </div>

        <!-- Schedule Visit Modal -->
        <div v-if="showScheduleModal" class="fixed inset-0 z-50 flex items-center justify-center bg-black/60 p-4">
          <div class="bg-white dark:bg-gray-800 rounded-xl max-w-md w-full p-6 shadow-2xl relative">
            <button @click="showScheduleModal = false" class="absolute top-4 right-4 text-gray-500 hover:text-gray-800 dark:hover:text-white text-2xl">&times;</button>
            <h2 class="text-2xl font-bold mb-4">Schedule a Visit</h2>
            <div class="space-y-4">
              <div>
                <label class="block text-sm font-medium mb-1">Select Date & Time</label>
                <input type="datetime-local" class="input-field" />
              </div>
              <div>
                <label class="block text-sm font-medium mb-1">Visit Type</label>
                <select class="input-field">
                  <option>In-Person Tour</option>
                  <option>Virtual / Video Call</option>
                </select>
              </div>
              <button @click="handleSchedule" class="btn-primary w-full py-3 mt-4">
                Confirm Booking
              </button>
            </div>
          </div>
        </div>
      </div>

      <!-- Not Found -->
      <div v-else class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-12 text-center">
        <div class="text-6xl mb-4">🏠</div>
        <h2 class="text-3xl font-bold mb-2">House Not Found</h2>
        <p class="text-gray-600 dark:text-gray-400 mb-6">
          The house you're looking for doesn't exist or has been removed.
        </p>
        <RouterLink to="/houses" class="btn-primary">
          Browse All Houses
        </RouterLink>
      </div>
    </div>
  </MainLayout>
</template>
