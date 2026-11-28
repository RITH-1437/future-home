<template>
  <div class="customization-panel bg-white dark:bg-gray-800 rounded-lg shadow-lg overflow-hidden">
    <!-- Header -->
    <div class="p-4 border-b border-gray-200 dark:border-gray-700">
      <div class="flex items-center justify-between">
        <h3 class="text-lg font-semibold text-gray-900 dark:text-white">
          {{ panelTitle }}
        </h3>
        <div class="flex items-center space-x-2">
          <button
            @click="resetToOriginal"
            class="text-sm text-gray-500 hover:text-gray-700 dark:text-gray-400 dark:hover:text-gray-200"
          >
            Reset
          </button>
          <button
            @click="togglePanel"
            class="text-gray-400 hover:text-gray-600 dark:hover:text-gray-300"
          >
            <svg class="w-5 h-5 transform transition-transform" :class="{ 'rotate-180': !isExpanded }" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M19 9l-7 7-7-7" />
            </svg>
          </button>
        </div>
      </div>
      
      <!-- Quick Stats -->
      <div v-if="isExpanded" class="mt-3 flex items-center space-x-4 text-sm text-gray-500 dark:text-gray-400">
        <span>{{ selectedCount }} selected</span>
        <span>${{ totalCost.toLocaleString() }} estimated cost</span>
      </div>
    </div>

    <!-- Content -->
    <div v-show="isExpanded" class="max-h-96 overflow-y-auto">
      <!-- Category Tabs -->
      <div class="flex border-b border-gray-200 dark:border-gray-700">
        <button
          v-for="category in categories"
          :key="category.id"
          @click="activeCategory = category.id as 'walls' | 'floors' | 'furniture' | 'lighting'"
          :class="[
            'px-4 py-3 text-sm font-medium border-b-2 transition-colors',
            activeCategory === category.id
              ? 'border-blue-500 text-blue-600 dark:text-blue-400'
              : 'border-transparent text-gray-500 hover:text-gray-700 dark:text-gray-400 dark:hover:text-gray-300'
          ]"
        >
          {{ category.icon }} {{ category.name }}
        </button>
      </div>

      <!-- Materials Grid -->
      <div class="p-4">
        <!-- Room Selector (for walls/floors) -->
        <div v-if="activeCategory === 'walls' || activeCategory === 'floors'" class="mb-4">
          <label class="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-2">
            Select Room
          </label>
          <select
            v-model="selectedRoom"
            class="w-full px-3 py-2 border border-gray-300 dark:border-gray-600 rounded-md bg-white dark:bg-gray-700 text-gray-900 dark:text-white"
          >
            <option value="">All Rooms</option>
            <option v-for="room in availableRooms" :key="room.id" :value="room.id">
              {{ room.name }}
            </option>
          </select>
        </div>

        <!-- Color Picker (for paint) -->
        <div v-if="activeCategory === 'walls' && selectedMaterialType === 'paint'" class="mb-4">
          <label class="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-2">
            Custom Color
          </label>
          <div class="flex items-center space-x-3">
            <input
              v-model="customColor"
              type="color"
              class="w-12 h-8 rounded border border-gray-300 dark:border-gray-600 cursor-pointer"
              @input="applyCustomColor"
            />
            <span class="text-sm text-gray-600 dark:text-gray-400">{{ customColor }}</span>
            <button
              @click="addCustomColorToLibrary"
              class="text-sm text-blue-600 hover:text-blue-700 dark:text-blue-400"
            >
              Add to Library
            </button>
          </div>
        </div>

        <!-- Material Type Filter -->
        <div class="mb-4">
          <div class="flex flex-wrap gap-2">
            <button
              v-for="type in materialTypes"
              :key="type"
              @click="selectedMaterialType = type"
              :class="[
                'px-3 py-1 text-sm rounded-full transition-colors',
                selectedMaterialType === type
                  ? 'bg-blue-100 text-blue-800 dark:bg-blue-900 dark:text-blue-200'
                  : 'bg-gray-100 text-gray-700 hover:bg-gray-200 dark:bg-gray-700 dark:text-gray-300 dark:hover:bg-gray-600'
              ]"
            >
              {{ formatMaterialType(type) }}
            </button>
          </div>
        </div>

        <!-- Materials Grid -->
        <div class="grid grid-cols-2 sm:grid-cols-3 gap-3">
          <div
            v-for="material in filteredMaterials"
            :key="material.id"
            @click="selectMaterial(material)"
            :class="[
              'relative group cursor-pointer rounded-lg overflow-hidden border-2 transition-all hover:shadow-lg',
              selectedMaterials.includes(material.id)
                ? 'border-blue-500 shadow-md'
                : 'border-gray-200 dark:border-gray-600'
            ]"
          >
            <!-- Material Preview -->
            <div class="aspect-square bg-gray-100 dark:bg-gray-700 relative overflow-hidden">
              <img
                :src="material.preview"
                :alt="material.name"
                class="w-full h-full object-cover"
                @error="handleImageError"
              />
              
              <!-- Color Overlay for Paint -->
              <div
                v-if="material.type === 'paint'"
                class="absolute inset-0"
                :style="{ backgroundColor: material.color, opacity: 0.8 }"
              ></div>
              
              <!-- Selection Indicator -->
              <div
                v-if="selectedMaterials.includes(material.id)"
                class="absolute top-2 right-2 w-6 h-6 bg-blue-500 rounded-full flex items-center justify-center"
              >
                <svg class="w-4 h-4 text-white" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M5 13l4 4L19 7" />
                </svg>
              </div>

              <!-- Price Badge -->
              <div class="absolute top-2 left-2 bg-black bg-opacity-75 text-white text-xs px-2 py-1 rounded">
                ${{ material.price }}
              </div>

              <!-- Hover Overlay -->
              <div class="absolute inset-0 bg-black bg-opacity-0 group-hover:bg-opacity-20 transition-all duration-200">
                <div class="absolute inset-0 flex items-center justify-center opacity-0 group-hover:opacity-100 transition-opacity">
                  <button class="bg-white text-gray-900 px-3 py-1 rounded-md text-sm font-medium">
                    Apply
                  </button>
                </div>
              </div>
            </div>

            <!-- Material Info -->
            <div class="p-3">
              <h4 class="font-medium text-gray-900 dark:text-white text-sm">{{ material.name }}</h4>
              <p v-if="material.description" class="text-xs text-gray-500 dark:text-gray-400 mt-1 line-clamp-2">
                {{ material.description }}
              </p>
              
              <!-- Material Properties -->
              <div class="mt-2 flex items-center justify-between">
                <span class="text-xs text-gray-500 dark:text-gray-400 capitalize">{{ material.type }}</span>
                <div class="flex items-center space-x-1">
                  <div
                    v-if="material.properties.metalness > 0"
                    class="w-2 h-2 bg-gray-400 rounded-full"
                    title="Metallic"
                  ></div>
                  <div
                    :class="[
                      'w-2 h-2 rounded-full',
                      material.properties.roughness > 0.7 ? 'bg-red-400' : 
                      material.properties.roughness > 0.3 ? 'bg-yellow-400' : 'bg-green-400'
                    ]"
                    :title="`Roughness: ${material.properties.roughness}`"
                  ></div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- Empty State -->
        <div v-if="filteredMaterials.length === 0" class="text-center py-8 text-gray-500 dark:text-gray-400">
          <div class="text-4xl mb-4">🎨</div>
          <p>No materials found for the selected criteria</p>
          <button
            @click="resetFilters"
            class="mt-2 text-blue-600 hover:text-blue-700 dark:text-blue-400 text-sm"
          >
            Reset Filters
          </button>
        </div>
      </div>
    </div>

    <!-- Action Bar -->
    <div v-if="isExpanded && selectedMaterials.length > 0" class="p-4 border-t border-gray-200 dark:border-gray-700 bg-gray-50 dark:bg-gray-750">
      <div class="flex items-center justify-between">
        <div class="text-sm">
          <span class="font-medium text-gray-900 dark:text-white">{{ selectedMaterials.length }} selected</span>
          <span class="text-gray-500 dark:text-gray-400 ml-2">
            Total: ${{ selectedTotalCost.toLocaleString() }}
          </span>
        </div>
        <div class="flex space-x-2">
          <button
            @click="previewChanges"
            class="px-4 py-2 bg-blue-600 text-white rounded-md hover:bg-blue-700 text-sm font-medium"
          >
            Preview Changes
          </button>
          <button
            @click="applyChanges"
            class="px-4 py-2 bg-green-600 text-white rounded-md hover:bg-green-700 text-sm font-medium"
          >
            Apply Now
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, watch, onMounted } from 'vue'
import { MaterialLibrary, type MaterialOption, type CustomizationState } from '@/utils/MaterialLibrary'

// Props
interface Props {
  houseId: number
  initialState?: Partial<CustomizationState>
  readonly?: boolean
}

const props = withDefaults(defineProps<Props>(), {
  readonly: false
})

// Emits
const emit = defineEmits<{
  materialSelected: [category: string, roomId: string | null, material: MaterialOption]
  materialsApplied: [changes: Partial<CustomizationState>]
  costUpdated: [totalCost: number]
  previewRequested: [materials: MaterialOption[]]
}>()

// Reactive state
const isExpanded = ref(true)
const activeCategory = ref<'walls' | 'floors' | 'furniture' | 'lighting'>('walls')
const selectedRoom = ref<string>('')
const selectedMaterialType = ref<string>('paint')
const customColor = ref('#ffffff')
const selectedMaterials = ref<string[]>([])

// Material library
const materialLibrary = new MaterialLibrary()

// Categories configuration
const categories = [
  { id: 'walls', name: 'Walls', icon: '🎨' },
  { id: 'floors', name: 'Floors', icon: '🏠' },
  { id: 'furniture', name: 'Furniture', icon: '🛋️' },
  { id: 'lighting', name: 'Lighting', icon: '💡' }
]

// Sample rooms (in real app, this would come from the house data)
const availableRooms = [
  { id: 'living-room', name: 'Living Room' },
  { id: 'kitchen', name: 'Kitchen' },
  { id: 'master-bedroom', name: 'Master Bedroom' },
  { id: 'bathroom', name: 'Bathroom' },
  { id: 'dining-room', name: 'Dining Room' },
  { id: 'guest-bedroom', name: 'Guest Bedroom' }
]

// Computed properties
const panelTitle = computed(() => {
  const category = categories.find(c => c.id === activeCategory.value)
  return `Customize ${category?.name || 'Materials'}`
})

const materialTypes = computed(() => {
  const materials = materialLibrary.getMaterialsByCategory(activeCategory.value as any)
  return [...new Set(materials.map(m => m.type))]
})

const filteredMaterials = computed(() => {
  let materials = materialLibrary.getMaterialsByCategory(activeCategory.value as any)
  
  if (selectedMaterialType.value) {
    materials = materials.filter(m => m.type === selectedMaterialType.value)
  }
  
  return materials
})

const selectedCount = computed(() => selectedMaterials.value.length)

const totalCost = computed(() => {
  return selectedMaterials.value.reduce((total, id) => {
    const material = materialLibrary.getMaterialById(id)
    return total + (material?.price || 0)
  }, 0)
})

const selectedTotalCost = computed(() => totalCost.value)

// Methods
const togglePanel = () => {
  isExpanded.value = !isExpanded.value
}

const selectMaterial = (material: MaterialOption) => {
  if (props.readonly) return
  
  const index = selectedMaterials.value.indexOf(material.id)
  if (index > -1) {
    selectedMaterials.value.splice(index, 1)
  } else {
    selectedMaterials.value.push(material.id)
  }
  
  emit('materialSelected', activeCategory.value, selectedRoom.value || null, material)
  emit('costUpdated', totalCost.value)
}

const applyCustomColor = () => {
  if (activeCategory.value === 'walls' && selectedMaterialType.value === 'paint') {
    // Create custom paint material
    const customMaterial: MaterialOption = {
      id: `custom_paint_${Date.now()}`,
      name: 'Custom Paint',
      category: 'wall',
      type: 'paint',
      color: customColor.value,
      properties: { roughness: 0.9, metalness: 0.0 },
      price: 20,
      preview: generateColorPreview(customColor.value),
      description: 'Custom color paint'
    }
    
    materialLibrary.addCustomMaterial(customMaterial)
    selectMaterial(customMaterial)
  }
}

const addCustomColorToLibrary = () => {
  applyCustomColor()
}

const generateColorPreview = (color: string): string => {
  return `data:image/svg+xml;base64,${btoa(`
    <svg width="64" height="64" viewBox="0 0 64 64" fill="none" xmlns="http://www.w3.org/2000/svg">
      <rect width="64" height="64" fill="${color}"/>
    </svg>
  `)}`
}

const formatMaterialType = (type: string): string => {
  return type.charAt(0).toUpperCase() + type.slice(1)
}

const handleImageError = (event: Event) => {
  const target = event.target as HTMLImageElement
  target.src = 'data:image/svg+xml;base64,PHN2ZyB3aWR0aD0iNjQiIGhlaWdodD0iNjQiIHZpZXdCb3g9IjAgMCA2NCA2NCIgZmlsbD0ibm9uZSIgeG1sbnM9Imh0dHA6Ly93d3cudzMub3JnLzIwMDAvc3ZnIj4KPHJlY3Qgd2lkdGg9IjY0IiBoZWlnaHQ9IjY0IiBmaWxsPSIjRjNGNEY2Ii8+CjxwYXRoIGQ9Ik0yMS4zMzMzIDIxLjMzMzNIMjguNDQ0NEw0Mi42NjY3IDQyLjY2NjdIMzUuNTU1NkwyMS4zMzMzIDIxLjMzMzNaIiBmaWxsPSIjOUI5QjlCIi8+CjxwYXRoIGQ9Ik0zNS41NTU2IDIxLjMzMzNINDIuNjY2N0wyOC40NDQ0IDQyLjY2NjdIMjEuMzMzM0wzNS41NTU2IDIxLjMzMzNaIiBmaWxsPSIjRDFEMUQxIi8+Cjwvc3ZnPgo='
}

const resetFilters = () => {
  selectedMaterialType.value = materialTypes.value[0] || ''
  selectedRoom.value = ''
}

const resetToOriginal = () => {
  selectedMaterials.value = []
  emit('costUpdated', 0)
}

const previewChanges = () => {
  const materials = selectedMaterials.value.map(id => materialLibrary.getMaterialById(id)!).filter(Boolean)
  emit('previewRequested', materials)
}

const applyChanges = () => {
  const changes: Partial<CustomizationState> = {}
  
  selectedMaterials.value.forEach(materialId => {
    const material = materialLibrary.getMaterialById(materialId)
    if (material) {
      switch (activeCategory.value) {
        case 'walls':
          if (!changes.walls) changes.walls = {}
          const wallRoomId = selectedRoom.value || 'all'
          changes.walls[wallRoomId] = material
          break
        case 'floors':
          if (!changes.floors) changes.floors = {}
          const floorRoomId = selectedRoom.value || 'all'
          changes.floors[floorRoomId] = material
          break
        case 'furniture':
          if (!changes.furniture) changes.furniture = {}
          changes.furniture[materialId] = material
          break
      }
    }
  })
  
  changes.totalCost = totalCost.value
  emit('materialsApplied', changes)
  
  // Reset selection after applying
  selectedMaterials.value = []
}

// Watch for category changes
watch(activeCategory, (_newCategory) => {
  selectedMaterials.value = []
  selectedMaterialType.value = materialTypes.value[0] || ''
})

// Initialize
onMounted(() => {
  if (props.initialState) {
    // Load initial state if provided
    console.log('Loading initial customization state:', props.initialState)
  }
})
</script>

<style scoped>
.line-clamp-2 {
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

/* Custom scrollbar */
.max-h-96::-webkit-scrollbar {
  width: 4px;
}

.max-h-96::-webkit-scrollbar-track {
  background: rgba(0, 0, 0, 0.1);
}

.max-h-96::-webkit-scrollbar-thumb {
  background: rgba(0, 0, 0, 0.3);
  border-radius: 2px;
}

.max-h-96::-webkit-scrollbar-thumb:hover {
  background: rgba(0, 0, 0, 0.5);
}
</style>