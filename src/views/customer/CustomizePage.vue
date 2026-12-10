<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { useRoute, useRouter, RouterLink } from 'vue-router'
import MainLayout from '@/components/layouts/MainLayout.vue'
import { useHouseStore } from '@/stores/house'
import { useCustomizationStore } from '@/stores/customization'
import { useAuthStore } from '@/stores/auth'
import type { Feature } from '@/types/house'

const route = useRoute()
const router = useRouter()
const houseStore = useHouseStore()
const customizationStore = useCustomizationStore()
const authStore = useAuthStore()

const house = computed(() => houseStore.currentHouse)
const selectedCategory = ref<string>('all')

const customFeatureName = ref('')
const customFeaturePrice = ref(0)
const customFeatureQuantity = ref(1)
const showCustomFeatureForm = ref(false)

const categories = [
  { id: 'all', name: 'All Features', icon: '🏠' },
  { id: 'room', name: 'Rooms', icon: '🛏️' },
  { id: 'bathroom', name: 'Bathrooms', icon: '🚿' },
  { id: 'outdoor', name: 'Outdoor', icon: '🌳' },
  { id: 'smart', name: 'Smart Features', icon: '🤖' },
  { id: 'interior', name: 'Interior', icon: '🎨' }
]

const filteredFeatures = computed(() => {
  if (selectedCategory.value === 'all') {
    return customizationStore.availableFeatures
  }
  return customizationStore.availableFeatures.filter(f => f.category === selectedCategory.value)
})

const formatPrice = (price: number) => {
  return new Intl.NumberFormat('en-US', { style: 'currency', currency: 'USD', minimumFractionDigits: 0 }).format(price)
}

onMounted(async () => {
  const id = parseInt(route.params.id as string)
  await houseStore.fetchHouseById(id)
  
  if (house.value) {
    customizationStore.initCustomization(house.value.id, house.value.basePrice)
  }
})

const addFeature = (feature: Feature) => {
  customizationStore.addFeature(feature)
}

const removeFeature = (featureId: number) => {
  customizationStore.removeFeature(featureId)
}

const updateQuantity = (featureId: number, quantity: number) => {
  customizationStore.updateFeatureQuantity(featureId, quantity)
}

const updateQuickFeature = (featureId: number, quantity: number) => {
  if (quantity < 0) quantity = 0
  if (quantity > 10) quantity = 10
  
  const feature = customizationStore.availableFeatures.find(f => f.id === featureId)
  if (!feature) return
  
  if (quantity === 0) {
    customizationStore.removeFeature(featureId)
  } else if (isFeatureSelected(featureId)) {
    customizationStore.updateFeatureQuantity(featureId, quantity)
  } else {
    customizationStore.addFeature(feature, quantity)
  }
}

const isFeatureSelected = (featureId: number) => {
  return customizationStore.selectedFeatures.some(sf => sf.feature.id === featureId)
}

const getFeatureQuantity = (featureId: number) => {
  const selected = customizationStore.selectedFeatures.find(sf => sf.feature.id === featureId)
  return selected?.quantity || 0
}

const proceedToCheckout = async () => {
  if (authStore.user && house.value) {
    try {
      await customizationStore.saveCustomization(authStore.user.id, house.value.id)
      router.push(`/houses/${house.value.id}/checkout`)
    } catch {
      alert('Unable to save your customization. Please sign in and try again.')
    }
  }
}

const addCustomFeature = () => {
  if (!customFeatureName.value || customFeaturePrice.value <= 0) {
    alert('Please enter a valid feature name and price')
    return
  }

  const customFeature: Feature = {
    id: Date.now(), // Generate unique ID
    name: customFeatureName.value,
    price: customFeaturePrice.value,
    category: 'interior',
    description: 'Custom feature added by user'
  }

  customizationStore.addFeature(customFeature, customFeatureQuantity.value)
  
  // Reset form
  customFeatureName.value = ''
  customFeaturePrice.value = 0
  customFeatureQuantity.value = 1
  showCustomFeatureForm.value = false
}
</script>

<template>
  <MainLayout>
    <div class="bg-gradient-to-b from-white to-gray-50 dark:bg-gray-900 min-h-screen">
      <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-12">
        <!-- Header -->
        <RouterLink :to="`/houses/${route.params.id}`" class="inline-flex items-center text-primary-600 hover:text-primary-700 mb-8 font-semibold transition-all duration-200 hover:gap-3 gap-2">
          <span class="text-xl">←</span> Back to House Details
        </RouterLink>

        <div class="mb-12 text-center">
          <div class="inline-block mb-4">
            <span class="bg-primary-100 text-primary-600 px-6 py-2 rounded-full text-sm font-semibold shadow-sm">
              🎨 Smart Customization
            </span>
          </div>
          <h1 class="text-5xl md:text-6xl font-extrabold mb-4 bg-gradient-to-r from-primary-600 to-blue-600 bg-clip-text text-transparent">
            Customize Your Dream Home
          </h1>
          <p class="text-xl md:text-2xl text-gray-600 dark:text-gray-400 max-w-3xl mx-auto">
            Add features, choose rooms, and personalize every detail to make it perfect for you
          </p>
        </div>

        <!-- How it Works -->
        <div class="bg-white dark:from-primary-900/30 dark:to-blue-900/30 rounded-2xl p-8 md:p-10 mb-12 shadow-lg border border-gray-100">
          <div class="flex items-center gap-3 mb-6">
            <span class="text-3xl">📋</span>
            <h3 class="font-bold text-2xl text-gray-900 dark:text-white">How Customization Works</h3>
          </div>
          <div class="grid grid-cols-1 md:grid-cols-3 gap-8">
            <div class="bg-gradient-to-br from-primary-50 to-blue-50 rounded-xl p-6 border border-primary-100">
              <div class="flex items-start gap-4">
                <span class="text-4xl">1️⃣</span>
                <div>
                  <h4 class="font-bold text-lg mb-2 text-gray-900">Quick Customize</h4>
                  <p class="text-sm text-gray-600">Enter the number of rooms, bathrooms, and garages you need</p>
                </div>
              </div>
            </div>
            <div class="bg-gradient-to-br from-green-50 to-emerald-50 rounded-xl p-6 border border-green-100">
              <div class="flex items-start gap-4">
                <span class="text-4xl">2️⃣</span>
                <div>
                  <h4 class="font-bold text-lg mb-2 text-gray-900">Browse Features</h4>
                  <p class="text-sm text-gray-600">Select from our curated catalog of premium features</p>
                </div>
              </div>
            </div>
            <div class="bg-gradient-to-br from-purple-50 to-pink-50 rounded-xl p-6 border border-purple-100">
              <div class="flex items-start gap-4">
                <span class="text-4xl">3️⃣</span>
                <div>
                  <h4 class="font-bold text-lg mb-2 text-gray-900">Add Custom Features</h4>
                  <p class="text-sm text-gray-600">Create your own features with custom pricing</p>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- Quick Customize Section -->
        <div class="bg-white dark:bg-gray-800 rounded-2xl p-8 md:p-10 mb-8 shadow-lg border border-gray-100">
          <div class="flex items-center gap-3 mb-6">
            <span class="text-3xl">🎯</span>
            <h2 class="text-3xl font-bold text-gray-900 dark:text-white">Quick Customize</h2>
          </div>
          <p class="text-gray-600 dark:text-gray-400 mb-8 text-lg">
            Select the number of rooms, bathrooms, and outdoor spaces you need
          </p>
          
          <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6">
            <!-- Extra Bedrooms -->
            <div class="bg-gradient-to-br from-blue-50 to-indigo-50 dark:bg-gray-700/50 rounded-xl p-6 border-2 border-blue-100 hover:border-blue-300 transition-all duration-200 hover:shadow-lg">
              <label class="block font-bold text-lg mb-4 text-gray-900 dark:text-white flex items-center gap-2">
                🛏️ Extra Bedrooms
              </label>
              <div class="flex items-center gap-3 mb-3">
                <button
                  @click="updateQuickFeature(1, Math.max(0, getFeatureQuantity(1) - 1))"
                  class="w-12 h-12 rounded-xl bg-white dark:bg-gray-600 hover:bg-blue-100 dark:hover:bg-gray-500 font-bold text-xl shadow-sm hover:shadow-md transition-all"
                >
                  −
                </button>
                <input
                  type="number"
                  min="0"
                  max="10"
                  :value="getFeatureQuantity(1)"
                  @input="updateQuickFeature(1, parseInt(($event.target as HTMLInputElement).value) || 0)"
                  class="w-24 text-center text-2xl font-bold border-2 border-blue-200 dark:border-gray-600 rounded-xl py-3 bg-white dark:bg-gray-800 focus:ring-2 focus:ring-blue-300 transition-all"
                />
                <button
                  @click="updateQuickFeature(1, getFeatureQuantity(1) + 1)"
                  class="w-12 h-12 rounded-xl bg-white dark:bg-gray-600 hover:bg-blue-100 dark:hover:bg-gray-500 font-bold text-xl shadow-sm hover:shadow-md transition-all"
                >
                  +
                </button>
              </div>
              <p class="text-sm font-semibold text-gray-700 dark:text-gray-300">{{ formatPrice(25000) }} each</p>
            </div>

            <!-- Extra Bathrooms -->
            <div class="bg-gradient-to-br from-cyan-50 to-teal-50 dark:bg-gray-700/50 rounded-xl p-6 border-2 border-cyan-100 hover:border-cyan-300 transition-all duration-200 hover:shadow-lg">
              <label class="block font-bold text-lg mb-4 text-gray-900 dark:text-white flex items-center gap-2">
                🚿 Extra Bathrooms
              </label>
              <div class="flex items-center gap-3 mb-3">
                <button
                  @click="updateQuickFeature(2, Math.max(0, getFeatureQuantity(2) - 1))"
                  class="w-12 h-12 rounded-xl bg-white dark:bg-gray-600 hover:bg-cyan-100 dark:hover:bg-gray-500 font-bold text-xl shadow-sm hover:shadow-md transition-all"
                >
                  −
                </button>
                <input
                  type="number"
                  min="0"
                  max="10"
                  :value="getFeatureQuantity(2)"
                  @input="updateQuickFeature(2, parseInt(($event.target as HTMLInputElement).value) || 0)"
                  class="w-24 text-center text-2xl font-bold border-2 border-cyan-200 dark:border-gray-600 rounded-xl py-3 bg-white dark:bg-gray-800 focus:ring-2 focus:ring-cyan-300 transition-all"
                />
                <button
                  @click="updateQuickFeature(2, getFeatureQuantity(2) + 1)"
                  class="w-12 h-12 rounded-xl bg-white dark:bg-gray-600 hover:bg-cyan-100 dark:hover:bg-gray-500 font-bold text-xl shadow-sm hover:shadow-md transition-all"
                >
                  +
                </button>
              </div>
              <p class="text-sm font-semibold text-gray-700 dark:text-gray-300">{{ formatPrice(15000) }} each</p>
            </div>

            <!-- Balconies -->
            <div class="bg-gradient-to-br from-green-50 to-emerald-50 dark:bg-gray-700/50 rounded-xl p-6 border-2 border-green-100 hover:border-green-300 transition-all duration-200 hover:shadow-lg">
              <label class="block font-bold text-lg mb-4 text-gray-900 dark:text-white flex items-center gap-2">
                🌳 Balconies
              </label>
              <div class="flex items-center gap-3 mb-3">
                <button
                  @click="updateQuickFeature(3, Math.max(0, getFeatureQuantity(3) - 1))"
                  class="w-12 h-12 rounded-xl bg-white dark:bg-gray-600 hover:bg-green-100 dark:hover:bg-gray-500 font-bold text-xl shadow-sm hover:shadow-md transition-all"
                >
                  −
                </button>
                <input
                  type="number"
                  min="0"
                  max="5"
                  :value="getFeatureQuantity(3)"
                  @input="updateQuickFeature(3, parseInt(($event.target as HTMLInputElement).value) || 0)"
                  class="w-24 text-center text-2xl font-bold border-2 border-green-200 dark:border-gray-600 rounded-xl py-3 bg-white dark:bg-gray-800 focus:ring-2 focus:ring-green-300 transition-all"
                />
                <button
                  @click="updateQuickFeature(3, getFeatureQuantity(3) + 1)"
                  class="w-12 h-12 rounded-xl bg-white dark:bg-gray-600 hover:bg-green-100 dark:hover:bg-gray-500 font-bold text-xl shadow-sm hover:shadow-md transition-all"
                >
                  +
                </button>
              </div>
              <p class="text-sm font-semibold text-gray-700 dark:text-gray-300">{{ formatPrice(8000) }} each</p>
            </div>

            <!-- Garages -->
            <div class="bg-gradient-to-br from-purple-50 to-pink-50 dark:bg-gray-700/50 rounded-xl p-6 border-2 border-purple-100 hover:border-purple-300 transition-all duration-200 hover:shadow-lg">
              <label class="block font-bold text-lg mb-4 text-gray-900 dark:text-white flex items-center gap-2">
                🚗 Garages
              </label>
              <div class="flex items-center gap-3 mb-3">
                <button
                  @click="updateQuickFeature(4, Math.max(0, getFeatureQuantity(4) - 1))"
                  class="w-12 h-12 rounded-xl bg-white dark:bg-gray-600 hover:bg-purple-100 dark:hover:bg-gray-500 font-bold text-xl shadow-sm hover:shadow-md transition-all"
                >
                  −
                </button>
                <input
                  type="number"
                  min="0"
                  max="5"
                  :value="getFeatureQuantity(4)"
                  @input="updateQuickFeature(4, parseInt(($event.target as HTMLInputElement).value) || 0)"
                  class="w-24 text-center text-2xl font-bold border-2 border-purple-200 dark:border-gray-600 rounded-xl py-3 bg-white dark:bg-gray-800 focus:ring-2 focus:ring-purple-300 transition-all"
                />
                <button
                  @click="updateQuickFeature(4, getFeatureQuantity(4) + 1)"
                  class="w-12 h-12 rounded-xl bg-white dark:bg-gray-600 hover:bg-purple-100 dark:hover:bg-gray-500 font-bold text-xl shadow-sm hover:shadow-md transition-all"
                >
                  +
                </button>
              </div>
              <p class="text-sm font-semibold text-gray-700 dark:text-gray-300">{{ formatPrice(20000) }} each</p>
            </div>
          </div>
        </div>

        <!-- Custom Feature Builder -->
        <div class="bg-white dark:bg-gray-800 rounded-2xl p-8 md:p-10 mb-8 shadow-lg border border-gray-100">
          <div class="flex flex-col md:flex-row md:items-center justify-between mb-6 gap-4">
            <div>
              <div class="flex items-center gap-3 mb-2">
                <span class="text-3xl">🛠️</span>
                <h2 class="text-3xl font-bold text-gray-900 dark:text-white">Custom Feature Builder</h2>
              </div>
              <p class="text-gray-600 dark:text-gray-400 text-lg">
                Can't find what you need? Create your own custom features
              </p>
            </div>
            <button
              @click="showCustomFeatureForm = !showCustomFeatureForm"
              class="bg-gradient-to-r from-primary-600 to-blue-600 hover:from-primary-700 hover:to-blue-700 text-white font-bold px-8 py-4 rounded-xl shadow-lg hover:shadow-xl transition-all duration-300 transform hover:-translate-y-1 whitespace-nowrap"
            >
              {{ showCustomFeatureForm ? '✕ Cancel' : '+ Add Custom Feature' }}
            </button>
          </div>

          <!-- Custom Feature Form -->
          <div v-if="showCustomFeatureForm" class="border-t-2 border-gray-100 pt-8 mt-6">
            <div class="grid grid-cols-1 md:grid-cols-2 gap-6">
              <div>
                <label class="block text-sm font-bold mb-3 text-gray-900 dark:text-white">Feature Name</label>
                <input
                  v-model="customFeatureName"
                  type="text"
                  placeholder="e.g., Home Theater, Wine Cellar, etc."
                  class="w-full px-5 py-4 rounded-xl border-2 border-gray-200 focus:border-primary-500 focus:ring-2 focus:ring-primary-200 transition-all text-lg"
                />
              </div>
              <div>
                <label class="block text-sm font-bold mb-3 text-gray-900 dark:text-white">Estimated Price ($)</label>
                <input
                  v-model.number="customFeaturePrice"
                  type="number"
                  min="0"
                  placeholder="10000"
                  class="w-full px-5 py-4 rounded-xl border-2 border-gray-200 focus:border-primary-500 focus:ring-2 focus:ring-primary-200 transition-all text-lg"
                />
              </div>
              <div>
                <label class="block text-sm font-medium mb-2">Quantity</label>
                <div class="flex items-center gap-3">
                  <button
                    @click="customFeatureQuantity = Math.max(1, customFeatureQuantity - 1)"
                    class="w-10 h-10 rounded-lg border-2 border-gray-300 dark:border-gray-600 hover:bg-gray-100 dark:hover:bg-gray-700 font-bold"
                  >
                    −
                  </button>
                  <input
                    v-model.number="customFeatureQuantity"
                    type="number"
                    min="1"
                    max="10"
                    class="w-20 text-center text-lg font-bold border-2 border-gray-300 dark:border-gray-600 rounded-lg py-2"
                  />
                  <button
                    @click="customFeatureQuantity = Math.min(10, customFeatureQuantity + 1)"
                    class="w-10 h-10 rounded-lg border-2 border-gray-300 dark:border-gray-600 hover:bg-gray-100 dark:hover:bg-gray-700 font-bold"
                  >
                    +
                  </button>
                </div>
              </div>
              <div class="flex items-end">
                <button
                  @click="addCustomFeature"
                  class="btn-primary w-full"
                >
                  Add to Customization
                </button>
              </div>
            </div>
            
            <div class="mt-4 p-4 bg-blue-50 dark:bg-blue-900/30 rounded-lg text-sm text-blue-800 dark:text-blue-300">
              <p class="font-semibold mb-1">💡 Examples of custom features:</p>
              <p>Home Theater, Wine Cellar, Sauna, Gym Equipment, Custom Lighting, Smart Security, Pool House, etc.</p>
            </div>
          </div>
        </div>

        <div class="grid grid-cols-1 lg:grid-cols-3 gap-8">
          <!-- Features Selection -->
          <div class="lg:col-span-2">
            <h2 class="text-2xl font-bold mb-4">✨ Additional Features</h2>
            
            <!-- Category Filter -->
            <div class="flex flex-wrap gap-2 mb-6">
              <button
                v-for="category in categories"
                :key="category.id"
                @click="selectedCategory = category.id"
                :class="[
                  'px-4 py-2 rounded-lg font-medium transition',
                  selectedCategory === category.id
                    ? 'bg-primary-600 text-white'
                    : 'bg-white dark:bg-gray-800 hover:bg-gray-100 dark:hover:bg-gray-700'
                ]"
              >
                <span class="mr-2">{{ category.icon }}</span>
                {{ category.name }}
              </button>
            </div>

            <!-- Features Grid -->
            <div class="grid grid-cols-1 md:grid-cols-2 gap-4">
              <div
                v-for="feature in filteredFeatures"
                :key="feature.id"
                class="card hover:shadow-lg transition"
              >
                <div class="flex justify-between items-start mb-3">
                  <div>
                    <h3 class="font-bold text-lg">{{ feature.name }}</h3>
                    <p v-if="feature.description" class="text-sm text-gray-600 dark:text-gray-400">
                      {{ feature.description }}
                    </p>
                  </div>
                  <span class="text-primary-600 font-bold text-lg">
                    {{ formatPrice(feature.price) }}
                  </span>
                </div>

                <!-- Add/Remove Controls -->
                <div v-if="!isFeatureSelected(feature.id)" class="flex justify-between items-center">
                  <span class="text-xs text-gray-500 uppercase">{{ feature.category }}</span>
                  <button @click="addFeature(feature)" class="btn-primary text-sm">
                    Add Feature
                  </button>
                </div>
                <div v-else class="flex items-center justify-between bg-primary-50 dark:bg-primary-900/30 -mx-6 -mb-6 mt-3 px-6 py-3 rounded-b-lg">
                  <div class="flex items-center space-x-3">
                    <button
                      @click="updateQuantity(feature.id, getFeatureQuantity(feature.id) - 1)"
                      class="w-8 h-8 rounded-full bg-white dark:bg-gray-700 hover:bg-gray-100 dark:hover:bg-gray-600 font-bold transition"
                    >
                      −
                    </button>
                    <input
                      type="number"
                      min="1"
                      max="10"
                      :value="getFeatureQuantity(feature.id)"
                      @input="updateQuantity(feature.id, parseInt(($event.target as HTMLInputElement).value) || 1)"
                      class="w-16 text-center font-bold border-2 border-primary-300 dark:border-primary-700 rounded-lg py-1 bg-white dark:bg-gray-800"
                    />
                    <button
                      @click="updateQuantity(feature.id, getFeatureQuantity(feature.id) + 1)"
                      class="w-8 h-8 rounded-full bg-white dark:bg-gray-700 hover:bg-gray-100 dark:hover:bg-gray-600 font-bold transition"
                    >
                      +
                    </button>
                  </div>
                  <button
                    @click="removeFeature(feature.id)"
                    class="text-red-600 hover:text-red-700 text-sm font-medium"
                  >
                    Remove
                  </button>
                </div>
              </div>
            </div>
          </div>

          <!-- Summary Sidebar -->
          <div class="lg:col-span-1">
            <div class="card sticky top-24">
              <h2 class="text-2xl font-bold mb-4">Customization Summary</h2>

              <!-- Base Price -->
              <div class="mb-4">
                <div class="flex justify-between text-sm mb-2">
                  <span class="text-gray-600 dark:text-gray-400">Base Price</span>
                  <span class="font-semibold">{{ formatPrice(customizationStore.basePrice) }}</span>
                </div>
              </div>

              <!-- Selected Features -->
              <div class="mb-4 border-t pt-4">
                <h3 class="font-semibold mb-3">Selected Features ({{ customizationStore.selectedFeatures.length }})</h3>
                <div v-if="customizationStore.selectedFeatures.length === 0" class="text-center py-6 text-gray-500">
                  <div class="text-4xl mb-2">🏠</div>
                  <p class="text-sm">No features selected yet</p>
                  <p class="text-xs mt-1">Start customizing your home above!</p>
                </div>
                <div v-else class="space-y-3 max-h-96 overflow-y-auto">
                  <div
                    v-for="sf in customizationStore.selectedFeatures"
                    :key="sf.feature.id"
                    class="flex justify-between items-start text-sm bg-gray-50 dark:bg-gray-700/50 p-3 rounded-lg"
                  >
                    <div class="flex-1">
                      <div class="font-medium">{{ sf.feature.name }}</div>
                      <div class="text-xs text-gray-500">
                        {{ formatPrice(sf.feature.price) }} × {{ sf.quantity }}
                      </div>
                    </div>
                    <div class="font-bold text-primary-600">
                      {{ formatPrice(sf.feature.price * sf.quantity) }}
                    </div>
                  </div>
                </div>
              </div>

              <!-- Total -->
              <div class="border-t pt-4 mb-6">
                <div class="flex justify-between text-sm mb-2">
                  <span class="text-gray-600 dark:text-gray-400">Features Total</span>
                  <span class="font-semibold">{{ formatPrice(customizationStore.customizationSummary.featuresPrice) }}</span>
                </div>
                <div class="flex justify-between text-xl font-bold text-primary-600">
                  <span>Total Price</span>
                  <span>{{ formatPrice(customizationStore.totalPrice) }}</span>
                </div>
              </div>

              <!-- Actions -->
              <div class="space-y-3">
                <button
                  @click="proceedToCheckout"
                  :disabled="customizationStore.selectedFeatures.length === 0"
                  class="btn-primary w-full"
                  :class="{ 'opacity-50 cursor-not-allowed': customizationStore.selectedFeatures.length === 0 }"
                >
                  Proceed to Checkout
                </button>
                <button
                  @click="customizationStore.clearCustomization"
                  :disabled="customizationStore.selectedFeatures.length === 0"
                  class="btn-secondary w-full"
                >
                  Clear All
                </button>
              </div>

              <!-- Info -->
              <div class="mt-4 p-4 bg-blue-50 dark:bg-blue-900/30 rounded-lg text-sm text-blue-800 dark:text-blue-300">
                <p class="font-semibold mb-2">💡 Customization Tips:</p>
                <ul class="space-y-1 text-xs">
                  <li>• Use Quick Customize for common items (rooms, bathrooms)</li>
                  <li>• Browse categories for smart features and upgrades</li>
                  <li>• Add custom features if you need something unique</li>
                  <li>• You can edit quantities using +/- or type directly</li>
                  <li>• ⚠️ Changes cannot be made after installment begins</li>
                </ul>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </MainLayout>
</template>
