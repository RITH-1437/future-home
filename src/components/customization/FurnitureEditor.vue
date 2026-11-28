<template>
  <div class="furniture-editor bg-white dark:bg-gray-800 rounded-lg shadow-lg">
    <!-- Header -->
    <div class="p-4 border-b border-gray-200 dark:border-gray-700">
      <div class="flex items-center justify-between">
        <h3 class="text-lg font-semibold text-gray-900 dark:text-white flex items-center">
          🛋️ Furniture & Decor
        </h3>
        <div class="flex items-center space-x-2">
          <button
            @click="toggleMode"
            :class="[
              'px-3 py-1 text-sm rounded-md transition-colors',
              editMode === 'place' 
                ? 'bg-green-100 text-green-800 dark:bg-green-900 dark:text-green-200'
                : 'bg-blue-100 text-blue-800 dark:bg-blue-900 dark:text-blue-200'
            ]"
          >
            {{ editMode === 'place' ? '🎯 Placing' : '✏️ Editing' }}
          </button>
          <button
            @click="clearAll"
            class="text-red-600 hover:text-red-700 dark:text-red-400 text-sm"
          >
            Clear All
          </button>
        </div>
      </div>
    </div>

    <!-- Toolbar -->
    <div class="p-4 bg-gray-50 dark:bg-gray-750 border-b border-gray-200 dark:border-gray-700">
      <!-- Room Selector -->
      <div class="mb-4">
        <label class="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-2">
          Target Room
        </label>
        <select
          v-model="selectedRoom"
          class="w-full px-3 py-2 border border-gray-300 dark:border-gray-600 rounded-md bg-white dark:bg-gray-700"
        >
          <option value="">All Rooms</option>
          <option v-for="room in rooms" :key="room.id" :value="room.id">
            {{ room.name }}
          </option>
        </select>
      </div>

      <!-- Furniture Categories -->
      <div class="grid grid-cols-2 sm:grid-cols-4 gap-2 mb-4">
        <button
          v-for="category in furnitureCategories"
          :key="category.id"
          @click="selectedCategory = category.id"
          :class="[
            'p-3 rounded-lg text-sm font-medium transition-colors text-center',
            selectedCategory === category.id
              ? 'bg-blue-500 text-white'
              : 'bg-white dark:bg-gray-700 text-gray-700 dark:text-gray-300 hover:bg-gray-100 dark:hover:bg-gray-600 border border-gray-200 dark:border-gray-600'
          ]"
        >
          <div class="text-lg mb-1">{{ category.icon }}</div>
          <div>{{ category.name }}</div>
        </button>
      </div>

      <!-- Quick Actions -->
      <div class="flex flex-wrap gap-2">
        <button
          @click="enableSnapping = !enableSnapping"
          :class="[
            'px-3 py-1 text-sm rounded-md transition-colors',
            enableSnapping
              ? 'bg-green-100 text-green-800 dark:bg-green-900 dark:text-green-200'
              : 'bg-gray-100 text-gray-700 dark:bg-gray-700 dark:text-gray-300'
          ]"
        >
          📐 Snap to Grid
        </button>
        <button
          @click="showMeasurements = !showMeasurements"
          :class="[
            'px-3 py-1 text-sm rounded-md transition-colors',
            showMeasurements
              ? 'bg-blue-100 text-blue-800 dark:bg-blue-900 dark:text-blue-200'
              : 'bg-gray-100 text-gray-700 dark:bg-gray-700 dark:text-gray-300'
          ]"
        >
          📏 Measurements
        </button>
        <button
          @click="undo"
          :disabled="!canUndo"
          class="px-3 py-1 text-sm rounded-md bg-gray-100 text-gray-700 dark:bg-gray-700 dark:text-gray-300 disabled:opacity-50"
        >
          ↶ Undo
        </button>
        <button
          @click="redo"
          :disabled="!canRedo"
          class="px-3 py-1 text-sm rounded-md bg-gray-100 text-gray-700 dark:bg-gray-700 dark:text-gray-300 disabled:opacity-50"
        >
          ↷ Redo
        </button>
      </div>
    </div>

    <!-- Furniture Library -->
    <div class="p-4 max-h-64 overflow-y-auto">
      <h4 class="font-medium text-gray-900 dark:text-white mb-3">
        {{ furnitureCategories.find(c => c.id === selectedCategory)?.name || 'Furniture' }} Library
      </h4>
      
      <div class="grid grid-cols-2 sm:grid-cols-3 md:grid-cols-4 gap-3">
        <div
          v-for="item in filteredFurniture"
          :key="item.id"
          @click="selectFurnitureItem(item)"
          :class="[
            'group relative cursor-pointer rounded-lg overflow-hidden border-2 transition-all hover:shadow-md',
            selectedItem?.id === item.id
              ? 'border-blue-500 shadow-sm'
              : 'border-gray-200 dark:border-gray-600 hover:border-gray-300'
          ]"
        >
          <!-- Item Preview -->
          <div class="aspect-square bg-gray-100 dark:bg-gray-700 relative overflow-hidden">
            <img
              :src="item.preview"
              :alt="item.name"
              class="w-full h-full object-cover"
            />
            
            <!-- Price Badge -->
            <div class="absolute top-2 left-2 bg-black bg-opacity-75 text-white text-xs px-2 py-1 rounded">
              ${{ item.basePrice }}
            </div>

            <!-- Quick Add Button -->
            <div class="absolute inset-0 bg-black bg-opacity-0 group-hover:bg-opacity-20 transition-all">
              <div class="absolute inset-0 flex items-center justify-center opacity-0 group-hover:opacity-100">
                <button class="bg-blue-500 text-white px-3 py-1 rounded-md text-sm font-medium hover:bg-blue-600">
                  Add to Room
                </button>
              </div>
            </div>
          </div>

          <!-- Item Info -->
          <div class="p-2">
            <h5 class="font-medium text-gray-900 dark:text-white text-sm">{{ item.name }}</h5>
            <div class="flex items-center justify-between mt-1">
              <span class="text-xs text-gray-500 dark:text-gray-400">{{ item.style }}</span>
              <div class="flex items-center space-x-1">
                <span
                  v-for="color in item.availableColors.slice(0, 3)"
                  :key="color"
                  class="w-3 h-3 rounded-full border border-gray-300"
                  :style="{ backgroundColor: color }"
                ></span>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- Placed Furniture List -->
    <div v-if="placedFurniture.length > 0" class="border-t border-gray-200 dark:border-gray-700">
      <div class="p-4">
        <h4 class="font-medium text-gray-900 dark:text-white mb-3 flex items-center justify-between">
          <span>Placed Items ({{ placedFurniture.length }})</span>
          <span class="text-sm font-normal text-gray-500">
            Total: ${{ totalFurnitureCost.toLocaleString() }}
          </span>
        </h4>
        
        <div class="space-y-2 max-h-40 overflow-y-auto">
          <div
            v-for="item in placedFurniture"
            :key="item.instanceId"
            @click="selectPlacedItem(item)"
            :class="[
              'flex items-center space-x-3 p-3 rounded-lg border cursor-pointer transition-colors',
              selectedPlacedItem?.instanceId === item.instanceId
                ? 'border-blue-500 bg-blue-50 dark:bg-blue-900/20'
                : 'border-gray-200 dark:border-gray-600 hover:bg-gray-50 dark:hover:bg-gray-700'
            ]"
          >
            <img :src="item.preview" :alt="item.name" class="w-12 h-12 rounded object-cover" />
            <div class="flex-1 min-w-0">
              <h6 class="font-medium text-gray-900 dark:text-white text-sm">{{ item.name }}</h6>
              <p class="text-xs text-gray-500 dark:text-gray-400">
                {{ item.room }} • {{ formatPosition(item.position) }}
              </p>
            </div>
            <div class="flex items-center space-x-2">
              <span class="text-sm font-medium text-gray-900 dark:text-white">
                ${{ item.price }}
              </span>
              <button
                @click.stop="removePlacedItem(item)"
                class="text-red-500 hover:text-red-700 dark:text-red-400"
              >
                <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M19 7l-.867 12.142A2 2 0 0116.138 21H7.862a2 2 0 01-1.995-1.858L5 7m5 4v6m4-6v6m1-10V4a1 1 0 00-1-1h-4a1 1 0 00-1 1v3M4 7h16" />
                </svg>
              </button>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- Properties Panel -->
    <div v-if="selectedPlacedItem" class="border-t border-gray-200 dark:border-gray-700 p-4 bg-gray-50 dark:bg-gray-750">
      <h4 class="font-medium text-gray-900 dark:text-white mb-3">Item Properties</h4>
      
      <div class="space-y-4">
        <!-- Position -->
        <div>
          <label class="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-2">Position</label>
          <div class="grid grid-cols-3 gap-2">
            <div>
              <label class="block text-xs text-gray-500 dark:text-gray-400">X</label>
              <input
                v-model.number="selectedPlacedItem.position.x"
                type="number"
                step="0.1"
                class="w-full px-2 py-1 text-sm border border-gray-300 dark:border-gray-600 rounded bg-white dark:bg-gray-700"
                @input="updateItemPosition"
              />
            </div>
            <div>
              <label class="block text-xs text-gray-500 dark:text-gray-400">Y</label>
              <input
                v-model.number="selectedPlacedItem.position.y"
                type="number"
                step="0.1"
                class="w-full px-2 py-1 text-sm border border-gray-300 dark:border-gray-600 rounded bg-white dark:bg-gray-700"
                @input="updateItemPosition"
              />
            </div>
            <div>
              <label class="block text-xs text-gray-500 dark:text-gray-400">Z</label>
              <input
                v-model.number="selectedPlacedItem.position.z"
                type="number"
                step="0.1"
                class="w-full px-2 py-1 text-sm border border-gray-300 dark:border-gray-600 rounded bg-white dark:bg-gray-700"
                @input="updateItemPosition"
              />
            </div>
          </div>
        </div>

        <!-- Rotation -->
        <div>
          <label class="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-2">Rotation</label>
          <input
            v-model.number="selectedPlacedItem.rotation.y"
            type="range"
            min="0"
            max="6.28"
            step="0.1"
            class="w-full"
            @input="updateItemRotation"
          />
          <div class="text-xs text-gray-500 dark:text-gray-400 text-center mt-1">
            {{ Math.round(selectedPlacedItem.rotation.y * 180 / Math.PI) }}°
          </div>
        </div>

        <!-- Scale -->
        <div>
          <label class="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-2">Scale</label>
          <input
            v-model.number="selectedPlacedItem.scale.x"
            type="range"
            min="0.5"
            max="2"
            step="0.1"
            class="w-full"
            @input="updateItemScale"
          />
          <div class="text-xs text-gray-500 dark:text-gray-400 text-center mt-1">
            {{ Math.round(selectedPlacedItem.scale.x * 100) }}%
          </div>
        </div>

        <!-- Color -->
        <div v-if="selectedPlacedItem.availableColors.length > 1">
          <label class="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-2">Color</label>
          <div class="flex flex-wrap gap-2">
            <button
              v-for="color in selectedPlacedItem.availableColors"
              :key="color"
              @click="updateItemColor(color)"
              :class="[
                'w-8 h-8 rounded-full border-2 transition-all',
                selectedPlacedItem.color === color
                  ? 'border-blue-500 scale-110'
                  : 'border-gray-300 dark:border-gray-600'
              ]"
              :style="{ backgroundColor: color }"
            ></button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'

// Interfaces
interface FurnitureItem {
  id: string
  name: string
  category: 'seating' | 'tables' | 'storage' | 'decor' | 'lighting' | 'plants'
  style: 'modern' | 'traditional' | 'industrial' | 'scandinavian' | 'vintage'
  basePrice: number
  preview: string
  model?: string
  dimensions: { width: number; height: number; depth: number }
  availableColors: string[]
  description?: string
}

interface PlacedFurnitureItem extends FurnitureItem {
  instanceId: string
  position: { x: number; y: number; z: number }
  rotation: { x: number; y: number; z: number }
  scale: { x: number; y: number; z: number }
  color: string
  room: string
  price: number
}

// Props
interface Props {
  houseId: number
  rooms: Array<{ id: string; name: string }>
}

const props = defineProps<Props>()

// Emits
const emit = defineEmits<{
  furnitureAdded: [item: PlacedFurnitureItem]
  furnitureRemoved: [instanceId: string]
  furnitureUpdated: [item: PlacedFurnitureItem]
  costUpdated: [totalCost: number]
}>()

// Reactive state
const editMode = ref<'place' | 'edit'>('place')
const selectedCategory = ref<string>('seating')
const selectedRoom = ref<string>('')
const selectedItem = ref<FurnitureItem | null>(null)
const selectedPlacedItem = ref<PlacedFurnitureItem | null>(null)
const placedFurniture = ref<PlacedFurnitureItem[]>([])
const enableSnapping = ref(true)
const showMeasurements = ref(false)
const actionHistory = ref<any[]>([])
const historyIndex = ref(-1)

// Furniture categories
const furnitureCategories = [
  { id: 'seating', name: 'Seating', icon: '🪑' },
  { id: 'tables', name: 'Tables', icon: '🪑' },
  { id: 'storage', name: 'Storage', icon: '🗄️' },
  { id: 'decor', name: 'Decor', icon: '🖼️' },
  { id: 'lighting', name: 'Lighting', icon: '💡' },
  { id: 'plants', name: 'Plants', icon: '🪴' }
]

// Furniture library
const furnitureLibrary: FurnitureItem[] = [
  // Seating
  {
    id: 'modern_sofa_1',
    name: 'Modern Sectional Sofa',
    category: 'seating',
    style: 'modern',
    basePrice: 1200,
    preview: 'data:image/svg+xml;base64,PHN2ZyB3aWR0aD0iNjQiIGhlaWdodD0iNjQiIHZpZXdCb3g9IjAgMCA2NCA2NCIgZmlsbD0ibm9uZSIgeG1sbnM9Imh0dHA6Ly93d3cudzMub3JnLzIwMDAvc3ZnIj4KPHJlY3Qgd2lkdGg9IjY0IiBoZWlnaHQ9IjY0IiBmaWxsPSIjNEE5MEUyIi8+Cjx0ZXh0IHg9IjMyIiB5PSIzNiIgdGV4dC1hbmNob3I9Im1pZGRsZSIgZmlsbD0id2hpdGUiIGZvbnQtc2l6ZT0iMTAiPvCfmqE8L3RleHQ+Cjwvc3ZnPgo=',
    dimensions: { width: 2.5, height: 0.8, depth: 1.2 },
    availableColors: ['#4A90E2', '#8B4513', '#2F4F4F', '#708090'],
    description: 'Contemporary L-shaped sectional sofa'
  },
  {
    id: 'accent_chair_1',
    name: 'Accent Armchair',
    category: 'seating',
    style: 'modern',
    basePrice: 450,
    preview: 'data:image/svg+xml;base64,PHN2ZyB3aWR0aD0iNjQiIGhlaWdodD0iNjQiIHZpZXdCb3g9IjAgMCA2NCA2NCIgZmlsbD0ibm9uZSIgeG1sbnM9Imh0dHA6Ly93d3cudzMub3JnLzIwMDAvc3ZnIj4KPHJlY3Qgd2lkdGg9IjY0IiBoZWlnaHQ9IjY0IiBmaWxsPSIjRkY2MzQ3Ii8+Cjx0ZXh0IHg9IjMyIiB5PSIzNiIgdGV4dC1hbmNob3I9Im1pZGRsZSIgZmlsbD0id2hpdGUiIGZvbnQtc2l6ZT0iMTAiPvCfmqE8L3RleHQ+Cjwvc3ZnPgo=',
    dimensions: { width: 0.8, height: 0.9, depth: 0.8 },
    availableColors: ['#FF6347', '#4A90E2', '#32CD32', '#FFD700'],
    description: 'Comfortable accent chair with modern design'
  },
  
  // Tables
  {
    id: 'coffee_table_1',
    name: 'Glass Coffee Table',
    category: 'tables',
    style: 'modern',
    basePrice: 350,
    preview: 'data:image/svg+xml;base64,PHN2ZyB3aWR0aD0iNjQiIGhlaWdodD0iNjQiIHZpZXdCb3g9IjAgMCA2NCA2NCIgZmlsbD0ibm9uZSIgeG1sbnM9Imh0dHA6Ly93d3cudzMub3JnLzIwMDAvc3ZnIj4KPHJlY3Qgd2lkdGg9IjY0IiBoZWlnaHQ9IjY0IiBmaWxsPSIjQzBDMEMwIi8+Cjx0ZXh0IHg9IjMyIiB5PSIzNiIgdGV4dC1hbmNob3I9Im1pZGRsZSIgZmlsbD0iYmxhY2siIGZvbnQtc2l6ZT0iMTAiPuKXvDwvdGV4dD4KPC9zdmc+Cg==',
    dimensions: { width: 1.2, height: 0.4, depth: 0.6 },
    availableColors: ['#C0C0C0', '#708090', '#2F4F4F'],
    description: 'Elegant glass-top coffee table'
  },
  {
    id: 'dining_table_1',
    name: 'Dining Table',
    category: 'tables',
    style: 'modern',
    basePrice: 800,
    preview: 'data:image/svg+xml;base64,PHN2ZyB3aWR0aD0iNjQiIGhlaWdodD0iNjQiIHZpZXdCb3g9IjAgMCA2NCA2NCIgZmlsbD0ibm9uZSIgeG1sbnM9Imh0dHA6Ly93d3cudzMub3JnLzIwMDAvc3ZnIj4KPHJlY3Qgd2lkdGg9IjY0IiBoZWlnaHQ9IjY0IiBmaWxsPSIjOEI0NTEzIi8+Cjx0ZXh0IHg9IjMyIiB5PSIzNiIgdGV4dC1hbmNob3I9Im1pZGRsZSIgZmlsbD0id2hpdGUiIGZvbnQtc2l6ZT0iMTAiPuKXvDwvdGV4dD4KPC9zdmc+Cg==',
    dimensions: { width: 1.8, height: 0.8, depth: 1.0 },
    availableColors: ['#8B4513', '#D2691E', '#A0522D'],
    description: 'Solid wood dining table for 6 people'
  },

  // Storage
  {
    id: 'bookshelf_1',
    name: 'Modern Bookshelf',
    category: 'storage',
    style: 'modern',
    basePrice: 400,
    preview: 'data:image/svg+xml;base64,PHN2ZyB3aWR0aD0iNjQiIGhlaWdodD0iNjQiIHZpZXdCb3g9IjAgMCA2NCA2NCIgZmlsbD0ibm9uZSIgeG1sbnM9Imh0dHA6Ly93d3cudzMub3JnLzIwMDAvc3ZnIj4KPHJlY3Qgd2lkdGg9IjY0IiBoZWlnaHQ9IjY0IiBmaWxsPSIjNjk2OTY5Ii8+Cjx0ZXh0IHg9IjMyIiB5PSIzNiIgdGV4dC1hbmNob3I9Im1pZGRsZSIgZmlsbD0id2hpdGUiIGZvbnQtc2l6ZT0iMTAiPvCfk5o8L3RleHQ+Cjwvc3ZnPgo=',
    dimensions: { width: 1.0, height: 2.0, depth: 0.3 },
    availableColors: ['#696969', '#2F4F4F', '#FFFFFF'],
    description: 'Tall bookshelf with adjustable shelves'
  },

  // Decor
  {
    id: 'artwork_1',
    name: 'Abstract Painting',
    category: 'decor',
    style: 'modern',
    basePrice: 150,
    preview: 'data:image/svg+xml;base64,PHN2ZyB3aWR0aD0iNjQiIGhlaWdodD0iNjQiIHZpZXdCb3g9IjAgMCA2NCA2NCIgZmlsbD0ibm9uZSIgeG1sbnM9Imh0dHA6Ly93d3cudzMub3JnLzIwMDAvc3ZnIj4KPHJlY3Qgd2lkdGg9IjY0IiBoZWlnaHQ9IjY0IiBmaWxsPSIjRkZENzAwIi8+Cjx0ZXh0IHg9IjMyIiB5PSIzNiIgdGV4dC1hbmNob3I9Im1pZGRsZSIgZmlsbD0iYmxhY2siIGZvbnQtc2l6ZT0iMTAiPvCfkbw8L3RleHQ+Cjwvc3ZnPgo=',
    dimensions: { width: 1.0, height: 0.8, depth: 0.1 },
    availableColors: ['#FFD700', '#FF6347', '#4A90E2'],
    description: 'Modern abstract artwork for wall decoration'
  },

  // Lighting
  {
    id: 'floor_lamp_1',
    name: 'Modern Floor Lamp',
    category: 'lighting',
    style: 'modern',
    basePrice: 200,
    preview: 'data:image/svg+xml;base64,PHN2ZyB3aWR0aD0iNjQiIGhlaWdodD0iNjQiIHZpZXdCb3g9IjAgMCA2NCA2NCIgZmlsbD0ibm9uZSIgeG1sbnM9Imh0dHA6Ly93d3cudzMub3JnLzIwMDAvc3ZnIj4KPHJlY3Qgd2lkdGg9IjY0IiBoZWlnaHQ9IjY0IiBmaWxsPSIjRkZGRkZGIi8+Cjx0ZXh0IHg9IjMyIiB5PSIzNiIgdGV4dC1hbmNob3I9Im1pZGRsZSIgZmlsbD0iYmxhY2siIGZvbnQtc2l6ZT0iMTAiPvCfkqE8L3RleHQ+Cjwvc3ZnPgo=',
    dimensions: { width: 0.4, height: 1.6, depth: 0.4 },
    availableColors: ['#FFFFFF', '#000000', '#C0C0C0'],
    description: 'Sleek floor lamp with adjustable brightness'
  },

  // Plants
  {
    id: 'potted_plant_1',
    name: 'Indoor Palm',
    category: 'plants',
    style: 'modern',
    basePrice: 80,
    preview: 'data:image/svg+xml;base64,PHN2ZyB3aWR0aD0iNjQiIGhlaWdodD0iNjQiIHZpZXdCb3g9IjAgMCA2NCA2NCIgZmlsbD0ibm9uZSIgeG1sbnM9Imh0dHA6Ly93d3cudzMub3JnLzIwMDAvc3ZnIj4KPHJlY3Qgd2lkdGg9IjY0IiBoZWlnaHQ9IjY0IiBmaWxsPSIjMzJDRDMyIi8+Cjx0ZXh0IHg9IjMyIiB5PSIzNiIgdGV4dC1hbmNob3I9Im1pZGRsZSIgZmlsbD0id2hpdGUiIGZvbnQtc2l6ZT0iMTAiPvCfqbQ8L3RleHQ+Cjwvc3ZnPgo=',
    dimensions: { width: 0.4, height: 1.2, depth: 0.4 },
    availableColors: ['#32CD32', '#228B22', '#006400'],
    description: 'Beautiful indoor palm plant in decorative pot'
  }
]

// Computed properties
const filteredFurniture = computed(() => {
  return furnitureLibrary.filter(item => item.category === selectedCategory.value)
})

const totalFurnitureCost = computed(() => {
  return placedFurniture.value.reduce((total, item) => total + item.price, 0)
})

const canUndo = computed(() => historyIndex.value > -1)
const canRedo = computed(() => historyIndex.value < actionHistory.value.length - 1)

// Methods
const toggleMode = () => {
  editMode.value = editMode.value === 'place' ? 'edit' : 'place'
  selectedPlacedItem.value = null
}

const selectFurnitureItem = (item: FurnitureItem) => {
  selectedItem.value = item
  if (editMode.value === 'place') {
    addFurnitureToRoom(item)
  }
}

const addFurnitureToRoom = (item: FurnitureItem) => {
  const instanceId = `${item.id}_${Date.now()}_${Math.random().toString(36).substr(2, 9)}`
  
  const placedItem: PlacedFurnitureItem = {
    ...item,
    instanceId,
    position: { x: 0, y: 0, z: 0 },
    rotation: { x: 0, y: 0, z: 0 },
    scale: { x: 1, y: 1, z: 1 },
    color: item.availableColors[0],
    room: selectedRoom.value || 'living-room',
    price: item.basePrice
  }

  placedFurniture.value.push(placedItem)
  saveAction('add', placedItem)
  emit('furnitureAdded', placedItem)
  emit('costUpdated', totalFurnitureCost.value)
}

const selectPlacedItem = (item: PlacedFurnitureItem) => {
  selectedPlacedItem.value = item
  editMode.value = 'edit'
}

const removePlacedItem = (item: PlacedFurnitureItem) => {
  const index = placedFurniture.value.findIndex(f => f.instanceId === item.instanceId)
  if (index > -1) {
    placedFurniture.value.splice(index, 1)
    saveAction('remove', item)
    emit('furnitureRemoved', item.instanceId)
    emit('costUpdated', totalFurnitureCost.value)
  }
  
  if (selectedPlacedItem.value?.instanceId === item.instanceId) {
    selectedPlacedItem.value = null
  }
}

const updateItemPosition = () => {
  if (selectedPlacedItem.value) {
    saveAction('update', selectedPlacedItem.value)
    emit('furnitureUpdated', selectedPlacedItem.value)
  }
}

const updateItemRotation = () => {
  if (selectedPlacedItem.value) {
    // Sync scale values
    selectedPlacedItem.value.scale.y = selectedPlacedItem.value.scale.x
    selectedPlacedItem.value.scale.z = selectedPlacedItem.value.scale.x
    
    saveAction('update', selectedPlacedItem.value)
    emit('furnitureUpdated', selectedPlacedItem.value)
  }
}

const updateItemScale = () => {
  if (selectedPlacedItem.value) {
    // Sync scale values for uniform scaling
    selectedPlacedItem.value.scale.y = selectedPlacedItem.value.scale.x
    selectedPlacedItem.value.scale.z = selectedPlacedItem.value.scale.x
    
    saveAction('update', selectedPlacedItem.value)
    emit('furnitureUpdated', selectedPlacedItem.value)
  }
}

const updateItemColor = (color: string) => {
  if (selectedPlacedItem.value) {
    selectedPlacedItem.value.color = color
    saveAction('update', selectedPlacedItem.value)
    emit('furnitureUpdated', selectedPlacedItem.value)
  }
}

const formatPosition = (position: { x: number; y: number; z: number }): string => {
  return `(${position.x.toFixed(1)}, ${position.y.toFixed(1)}, ${position.z.toFixed(1)})`
}

const clearAll = () => {
  if (confirm('Are you sure you want to remove all furniture?')) {
    placedFurniture.value.forEach(item => {
      emit('furnitureRemoved', item.instanceId)
    })
    placedFurniture.value = []
    selectedPlacedItem.value = null
    saveAction('clear', null)
    emit('costUpdated', 0)
  }
}

const saveAction = (type: string, data: any) => {
  actionHistory.value = actionHistory.value.slice(0, historyIndex.value + 1)
  actionHistory.value.push({ type, data, timestamp: Date.now() })
  historyIndex.value = actionHistory.value.length - 1
}

const undo = () => {
  if (canUndo.value) {
    historyIndex.value--
    // Implement undo logic based on action type
  }
}

const redo = () => {
  if (canRedo.value) {
    historyIndex.value++
    // Implement redo logic based on action type
  }
}

// Initialize
onMounted(() => {
  // Load any existing furniture from props or localStorage
  console.log('Furniture editor initialized for house:', props.houseId)
})
</script>