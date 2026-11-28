<template>
  <div class="customization-suite">
    <!-- 3D Viewer with Customization -->
    <div class="relative w-full h-screen bg-gray-900">
      <!-- 3D Canvas -->
      <HouseViewer3D
        ref="houseViewer"
        :house-id="houseId"
        :auto-rotate="false"
        :enable-vr="true"
        @model-loaded="onModelLoaded"
        @room-selected="onRoomSelected"
        class="w-full h-full"
      />

      <!-- Customization Panels -->
      <div class="absolute top-0 left-0 bottom-0 w-80 bg-white/95 backdrop-blur-sm overflow-y-auto shadow-xl">
        <!-- Header -->
        <div class="p-4 border-b border-gray-200">
          <div class="flex items-center justify-between">
            <h2 class="text-xl font-bold text-gray-900">House Customizer</h2>
            <div class="flex items-center space-x-2">
              <button
                @click="saveCustomization"
                class="px-3 py-1 bg-green-600 text-white text-sm rounded hover:bg-green-700"
              >
                💾 Save
              </button>
              <button
                @click="resetCustomization"
                class="px-3 py-1 bg-red-600 text-white text-sm rounded hover:bg-red-700"
              >
                🔄 Reset
              </button>
            </div>
          </div>
          
          <!-- Cost Summary -->
          <div class="mt-3 p-3 bg-blue-50 rounded-lg">
            <div class="flex items-center justify-between">
              <span class="text-sm font-medium text-gray-700">Customization Cost:</span>
              <span class="text-lg font-bold text-blue-600">${{ totalCost.toLocaleString() }}</span>
            </div>
            <div class="text-xs text-gray-500 mt-1">
              {{ changeCount }} changes made
            </div>
          </div>
        </div>

        <!-- Mode Selector -->
        <div class="p-4 border-b border-gray-200">
          <div class="grid grid-cols-2 gap-2">
            <button
              v-for="mode in customizationModes"
              :key="mode.id"
              @click="activeMode = mode.id"
              :class="[
                'p-3 rounded-lg text-sm font-medium transition-all text-center',
                activeMode === mode.id
                  ? 'bg-blue-500 text-white shadow-md'
                  : 'bg-gray-100 text-gray-700 hover:bg-gray-200'
              ]"
            >
              <div class="text-lg mb-1">{{ mode.icon }}</div>
              <div>{{ mode.name }}</div>
            </button>
          </div>
        </div>

        <!-- Materials Panel -->
        <div v-if="activeMode === 'materials'">
          <MaterialSelector
            :house-id="houseId"
            :readonly="false"
            @material-selected="onMaterialSelected"
            @materials-applied="onMaterialsApplied"
            @cost-updated="onMaterialCostUpdated"
            @preview-requested="onMaterialPreviewRequested"
          />
        </div>

        <!-- Furniture Panel -->
        <div v-if="activeMode === 'furniture'">
          <FurnitureEditor
            :house-id="houseId"
            :rooms="availableRooms"
            @furniture-added="onFurnitureAdded"
            @furniture-removed="onFurnitureRemoved"
            @furniture-updated="onFurnitureUpdated"
            @cost-updated="onFurnitureCostUpdated"
          />
        </div>

        <!-- Lighting Panel -->
        <div v-if="activeMode === 'lighting'" class="p-4">
          <LightingEditor
            :house-id="houseId"
            :rooms="availableRooms"
            @lighting-changed="onLightingChanged"
            @cost-updated="onLightingCostUpdated"
          />
        </div>

        <!-- Layout Panel -->
        <div v-if="activeMode === 'layout'" class="p-4">
          <LayoutEditor
            :house-id="houseId"
            :rooms="availableRooms"
            @layout-changed="onLayoutChanged"
            @cost-updated="onLayoutCostUpdated"
          />
        </div>

        <!-- Cost Calculator Panel -->
        <div v-if="activeMode === 'cost'">
          <CostCalculatorComponent
            :customizations="currentCustomizations"
            :auto-update="true"
            @cost-update="updateTotalCost"
            @breakdown-update="updateCostBreakdown"
            ref="costCalculator"
          />
        </div>

        <!-- History Panel -->
        <div v-if="activeMode === 'history'">
          <CustomizationHistory
            :history-items="customizationHistory"
            :current-index="historyIndex"
            @undo="undoChange"
            @redo="redoChange"
            @jump-to="jumpToHistoryState"
            @clear="clearHistory"
            @preview="previewHistoryItem"
          />
        </div>

        <!-- Presets Panel -->
        <div v-if="activeMode === 'presets'">
          <PresetManager
            :current-customization="currentCustomizations"
            :has-changes="hasUnsavedChanges"
            @apply-preset="applyPreset"
            @preview-preset="previewPreset"
            @save-preset="savePreset"
            @delete-preset="deletePreset"
          />
        </div>

        <!-- Comparison Panel -->
        <div v-if="activeMode === 'comparison'">
          <BeforeAfterComparison
            :is-active="activeMode === 'comparison'"
            :has-changes="hasUnsavedChanges"
            :current-cost="totalCost"
            :customization-data="currentCustomizations"
            @capture-snapshot="captureSnapshot"
            @export-comparison="exportComparison"
          />
        </div>
      </div>

      <!-- Quick Actions Toolbar -->
      <div class="absolute top-4 right-4 flex flex-col space-y-2">
        <button
          @click="toggleViewMode"
          :class="[
            'p-3 rounded-lg shadow-lg backdrop-blur-sm transition-all',
            viewMode === 'comparison' 
              ? 'bg-green-500 text-white' 
              : 'bg-white/90 text-gray-700 hover:bg-white'
          ]"
          title="Toggle Before/After View"
        >
          {{ viewMode === 'comparison' ? '👁️' : '🔄' }}
        </button>
        
        <button
          @click="takeScreenshot"
          class="p-3 bg-white/90 text-gray-700 rounded-lg shadow-lg backdrop-blur-sm hover:bg-white transition-all"
          title="Take Screenshot"
        >
          📷
        </button>
        
        <button
          @click="toggleMeasurements"
          :class="[
            'p-3 rounded-lg shadow-lg backdrop-blur-sm transition-all',
            showMeasurements 
              ? 'bg-blue-500 text-white' 
              : 'bg-white/90 text-gray-700 hover:bg-white'
          ]"
          title="Toggle Measurements"
        >
          📏
        </button>
      </div>

      <!-- Selected Object Info -->
      <div
        v-if="selectedObject"
        class="absolute bottom-4 right-4 bg-white/95 backdrop-blur-sm rounded-lg shadow-xl p-4 max-w-xs"
      >
        <h4 class="font-semibold text-gray-900 mb-2">
          {{ selectedObject.name || 'Selected Object' }}
        </h4>
        <div class="space-y-2 text-sm text-gray-600">
          <div>Type: {{ formatObjectType(selectedObject.type) }}</div>
          <div v-if="selectedObject.room">Room: {{ selectedObject.room }}</div>
          <div v-if="selectedObject.material">Material: {{ selectedObject.material }}</div>
        </div>
        
        <!-- Quick Actions for Selected Object -->
        <div class="mt-3 flex space-x-2">
          <button
            v-if="selectedObject.type === 'wall'"
            @click="customizeWall"
            class="px-3 py-1 bg-blue-500 text-white text-xs rounded hover:bg-blue-600"
          >
            🎨 Paint
          </button>
          <button
            v-if="selectedObject.type === 'floor'"
            @click="customizeFloor"
            class="px-3 py-1 bg-green-500 text-white text-xs rounded hover:bg-green-600"
          >
            🏠 Flooring
          </button>
          <button
            v-if="selectedObject.type === 'furniture'"
            @click="customizeFurniture"
            class="px-3 py-1 bg-purple-500 text-white text-xs rounded hover:bg-purple-600"
          >
            ✏️ Edit
          </button>
        </div>
      </div>

      <!-- Loading Overlay -->
      <div
        v-if="loading"
        class="absolute inset-0 bg-black/50 flex items-center justify-center z-50"
      >
        <div class="bg-white rounded-lg p-6 text-center">
          <div class="animate-spin rounded-full h-12 w-12 border-b-2 border-blue-500 mx-auto mb-4"></div>
          <p class="text-gray-700">{{ loadingMessage }}</p>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted, nextTick } from 'vue'
import { useRoute } from 'vue-router'
import HouseViewer3D from '@/components/ThreeD/HouseViewer3D.vue'
import MaterialSelector from '@/components/customization/MaterialSelector.vue'
import FurnitureEditor from '@/components/customization/FurnitureEditor.vue'
import LightingEditor from '@/components/customization/LightingEditor.vue'
import LayoutEditor from '@/components/customization/LayoutEditor.vue'
import CustomizationHistory from '@/components/customization/CustomizationHistory.vue'
import PresetManager from '@/components/customization/PresetManager.vue'
import BeforeAfterComparison from '@/components/customization/BeforeAfterComparison.vue'
import CostCalculatorComponent from '@/components/customization/CostCalculatorComponent.vue'
import { RealTimeCustomizer } from '@/utils/RealTimeCustomizer'
import type { CustomizationState, MaterialOption } from '@/utils/MaterialLibrary'

// Route
const route = useRoute()

// Reactive state
const houseViewer = ref<InstanceType<typeof HouseViewer3D> | null>(null)
const activeMode = ref<'materials' | 'furniture' | 'lighting' | 'layout' | 'cost' | 'history' | 'presets' | 'comparison'>('materials')
const viewMode = ref<'normal' | 'comparison'>('normal')
const selectedObject = ref<any>(null)
const loading = ref(false)
const loadingMessage = ref('')
const showMeasurements = ref(false)
const showHistory = ref(false)
const showPresets = ref(false)
const totalCost = ref(0)
const customizationHistory = ref<any[]>([])
const customizationState = ref<CustomizationState>({
  walls: {},
  floors: {},
  ceilings: {},
  furniture: {},
  lighting: {},
  layout: {},
  totalCost: 0
})

// Additional state for new components
const historyIndex = ref(-1)
const hasUnsavedChanges = ref(false)
const currentCustomizations = ref<any>({})
const costCalculator = ref<InstanceType<typeof CostCalculatorComponent> | null>(null)

// Real-time customizer instance
let realTimeCustomizer: RealTimeCustomizer | null = null

// House ID from route
const houseId = computed(() => parseInt(route.params.id as string))

// Customization modes
const customizationModes = [
  { id: 'materials', name: 'Materials', icon: '🎨' },
  { id: 'furniture', name: 'Furniture', icon: '🛋️' },
  { id: 'lighting', name: 'Lighting', icon: '💡' },
  { id: 'layout', name: 'Layout', icon: '📐' },
  { id: 'cost', name: 'Cost', icon: '💰' },
  { id: 'history', name: 'History', icon: '⏰' },
  { id: 'presets', name: 'Presets', icon: '📋' },
  { id: 'comparison', name: 'Compare', icon: '🔀' }
]

// Available rooms (would come from house data in real app)
const availableRooms = [
  { id: 'living-room', name: 'Living Room' },
  { id: 'kitchen', name: 'Kitchen' },
  { id: 'master-bedroom', name: 'Master Bedroom' },
  { id: 'bathroom', name: 'Bathroom' },
  { id: 'dining-room', name: 'Dining Room' },
  { id: 'guest-bedroom', name: 'Guest Bedroom' }
]

// Computed properties
const changeCount = computed(() => customizationHistory.value.length)

// Methods
const onModelLoaded = async (model: any) => {
  loading.value = true
  loadingMessage.value = 'Initializing customization system...'
  
  try {
    await nextTick()
    
    // Initialize real-time customizer
    if (houseViewer.value) {
      // Access Three.js objects from the viewer
      const viewer = houseViewer.value as any
      if (viewer.scene && viewer.camera && viewer.renderer) {
        realTimeCustomizer = new RealTimeCustomizer(
          viewer.scene,
          model,
          viewer.camera,
          viewer.renderer
        )
        
        setupCustomizerEventListeners()
      }
    }
  } catch (error) {
    console.error('Failed to initialize customizer:', error)
  } finally {
    loading.value = false
  }
}

const setupCustomizerEventListeners = () => {
  if (!realTimeCustomizer) return
  
  const canvas = (houseViewer.value as any)?.renderer?.domElement
  if (!canvas) return

  // Listen for object selection
  canvas.addEventListener('objectSelected', (event: CustomEvent) => {
    selectedObject.value = event.detail
  })

  // Listen for customization changes
  canvas.addEventListener('customizationChanged', (event: CustomEvent) => {
    customizationHistory.value.push(event.detail.change)
  })

  // Listen for cost updates
  canvas.addEventListener('costUpdated', (event: CustomEvent) => {
    totalCost.value = event.detail.totalCost
  })
}

const onRoomSelected = (room: any) => {
  console.log('Room selected for customization:', room)
  selectedObject.value = {
    name: room.name,
    type: 'room',
    room: room.id
  }
}

const onMaterialSelected = (category: string, roomId: string | null, material: MaterialOption) => {
  if (!realTimeCustomizer) return
  
  const targetId = category === 'walls' ? 'wall' : category === 'floors' ? 'floor' : category
  realTimeCustomizer.applyMaterial(targetId, material.id, roomId || undefined)
}

const onMaterialsApplied = (changes: Partial<CustomizationState>) => {
  customizationState.value = { ...customizationState.value, ...changes }
}

const onMaterialCostUpdated = (_cost: number) => {
  // Material cost is handled by the real-time customizer
}

const onMaterialPreviewRequested = (materials: MaterialOption[]) => {
  // Implement material preview logic
  console.log('Preview requested for materials:', materials)
}

const onFurnitureAdded = (item: any) => {
  if (!realTimeCustomizer) return
  realTimeCustomizer.addFurniture(item)
}

const onFurnitureRemoved = (instanceId: string) => {
  if (!realTimeCustomizer) return
  realTimeCustomizer.removeFurniture(instanceId)
}

const onFurnitureUpdated = (item: any) => {
  if (!realTimeCustomizer) return
  realTimeCustomizer.updateFurniture(item.instanceId, item)
}

const onFurnitureCostUpdated = (_cost: number) => {
  // Furniture cost is handled by the real-time customizer
}

const onLightingChanged = (lighting: any) => {
  console.log('Lighting changed:', lighting)
}

const onLightingCostUpdated = (_cost: number) => {
  // Update lighting cost
}

const onLayoutChanged = (layout: any) => {
  console.log('Layout changed:', layout)
}

const onLayoutCostUpdated = (_cost: number) => {
  // Update layout cost
}

const toggleViewMode = () => {
  viewMode.value = viewMode.value === 'normal' ? 'comparison' : 'normal'
  // Implement before/after comparison logic
}

const takeScreenshot = () => {
  if (houseViewer.value) {
    // Implement screenshot functionality
    const canvas = (houseViewer.value as any)?.renderer?.domElement
    if (canvas) {
      const link = document.createElement('a')
      link.download = `house-customization-${Date.now()}.png`
      link.href = canvas.toDataURL()
      link.click()
    }
  }
}

const toggleMeasurements = () => {
  showMeasurements.value = !showMeasurements.value
}

const formatObjectType = (type: string): string => {
  return type.charAt(0).toUpperCase() + type.slice(1)
}

const customizeWall = () => {
  activeMode.value = 'materials'
  // Focus on wall materials
}

const customizeFloor = () => {
  activeMode.value = 'materials'
  // Focus on floor materials
}

const customizeFurniture = () => {
  activeMode.value = 'furniture'
}

const saveCustomization = async () => {
  if (!realTimeCustomizer) return
  
  loading.value = true
  loadingMessage.value = 'Saving customization...'
  
  try {
    const config = realTimeCustomizer.exportConfiguration()
    // Save to backend or localStorage
    localStorage.setItem(`house-${houseId.value}-customization`, config)
    
    // Show success message
    console.log('Customization saved successfully')
  } catch (error) {
    console.error('Failed to save customization:', error)
  } finally {
    loading.value = false
  }
}

const resetCustomization = () => {
  if (!realTimeCustomizer) return
  
  if (confirm('Are you sure you want to reset all customizations?')) {
    realTimeCustomizer.resetToOriginal()
    customizationHistory.value = []
    customizationState.value = {
      walls: {},
      floors: {},
      ceilings: {},
      furniture: {},
      lighting: {},
      layout: {},
      totalCost: 0
    }
    totalCost.value = 0
    selectedObject.value = null
  }
}

const jumpToChange = (changeId: string) => {
  // Jump to specific point in history
  console.log('Jump to change:', changeId)
}

const undoChange = (changeId?: string) => {
  if (historyIndex.value > 0) {
    historyIndex.value--
    // Apply previous state
  }
}

const redoChange = (changeId?: string) => {
  if (historyIndex.value < customizationHistory.value.length - 1) {
    historyIndex.value++
    // Apply next state
  }
}

const loadPreset = (preset: any) => {
  if (!realTimeCustomizer) return
  
  loading.value = true
  loadingMessage.value = 'Loading preset...'
  
  try {
    realTimeCustomizer.loadCustomizationState(preset.state)
    customizationState.value = preset.state
    showPresets.value = false
  } catch (error) {
    console.error('Failed to load preset:', error)
  } finally {
    loading.value = false
  }
}

const savePreset = (preset: any) => {
  // Save preset logic
  const presetData = {
    ...preset,
    state: customizationState.value,
    createdAt: new Date().toISOString()
  }
  
  // Save preset to backend or localStorage
  const presets = JSON.parse(localStorage.getItem('customization-presets') || '[]')
  presets.push(presetData)
  localStorage.setItem('customization-presets', JSON.stringify(presets))
}

// New methods for enhanced components
const updateTotalCost = (cost: number) => {
  totalCost.value = cost
  hasUnsavedChanges.value = true
}

const updateCostBreakdown = (breakdown: any) => {
  // Update cost breakdown in state
  customizationState.value.totalCost = breakdown.total
}

const jumpToHistoryState = (index: number) => {
  historyIndex.value = index
  // Implementation for jumping to history state
}

const clearHistory = () => {
  customizationHistory.value = []
  historyIndex.value = -1
}

const previewHistoryItem = (item: any) => {
  if (realTimeCustomizer) {
    realTimeCustomizer.loadCustomizationState(item.state)
  }
}

const applyPreset = (preset: any) => {
  if (realTimeCustomizer) {
    // Apply preset customizations
    hasUnsavedChanges.value = true
    
    // Add to history
    customizationHistory.value.push({
      id: Date.now().toString(),
      description: `Applied preset: ${preset.name}`,
      timestamp: Date.now(),
      type: 'modify',
      state: preset.customizations,
      costDelta: preset.estimatedCost - totalCost.value
    })
    historyIndex.value = customizationHistory.value.length - 1
  }
}

const previewPreset = (preset: any) => {
  if (realTimeCustomizer) {
    // Preview preset without applying
    console.log('Previewing preset:', preset.name)
  }
}

const deletePreset = (presetId: string) => {
  // Handle preset deletion
  console.log('Deleting preset:', presetId)
}

const captureSnapshot = async (type: 'before' | 'after') => {
  if (!houseViewer.value) return null
  
  try {
    // For now, create a placeholder screenshot
    // In a real implementation, this would capture from the 3D canvas
    const canvas = document.createElement('canvas')
    canvas.width = 400
    canvas.height = 300
    const ctx = canvas.getContext('2d')
    if (ctx) {
      ctx.fillStyle = '#f0f0f0'
      ctx.fillRect(0, 0, canvas.width, canvas.height)
      ctx.fillStyle = '#333'
      ctx.font = '16px Arial'
      ctx.textAlign = 'center'
      ctx.fillText(`${type} snapshot`, canvas.width / 2, canvas.height / 2)
    }
    const screenshot = canvas.toDataURL()
    
    return {
      id: Date.now().toString(),
      type,
      imageUrl: screenshot,
      timestamp: Date.now(),
      cost: totalCost.value,
      stats: {
        materialsCount: Object.keys(customizationState.value.walls).length,
        furnitureCount: Object.keys(customizationState.value.furniture).length,
        lightsCount: Object.keys(customizationState.value.lighting).length
      }
    }
  } catch (error) {
    console.error('Failed to capture snapshot:', error)
    return null
  }
}

const exportComparison = (snapshots: { before: any; after: any }) => {
  // Export comparison as PDF or image
  const data = {
    before: snapshots.before,
    after: snapshots.after,
    exportDate: new Date().toISOString(),
    houseId: houseId.value
  }
  
  const dataStr = JSON.stringify(data, null, 2)
  const dataUri = 'data:application/json;charset=utf-8,'+ encodeURIComponent(dataStr)
  
  const exportFileDefaultName = `comparison-${houseId.value}-${Date.now()}.json`
  
  const linkElement = document.createElement('a')
  linkElement.setAttribute('href', dataUri)
  linkElement.setAttribute('download', exportFileDefaultName)
  linkElement.click()
}

// Keyboard shortcuts
const handleKeyPress = (event: KeyboardEvent) => {
  if (event.ctrlKey || event.metaKey) {
    switch (event.key) {
      case 's':
        event.preventDefault()
        saveCustomization()
        break
      case 'z':
        event.preventDefault()
        if (event.shiftKey) {
          // Redo
        } else {
          // Undo
        }
        break
      case 'h':
        event.preventDefault()
        showHistory.value = !showHistory.value
        break
      case 'p':
        event.preventDefault()
        showPresets.value = !showPresets.value
        break
    }
  }
}

// Lifecycle
onMounted(() => {
  document.addEventListener('keydown', handleKeyPress)
  
  // Load saved customization if exists
  const savedConfig = localStorage.getItem(`house-${houseId.value}-customization`)
  if (savedConfig && realTimeCustomizer) {
    realTimeCustomizer.importConfiguration(savedConfig)
  }
})

onUnmounted(() => {
  document.removeEventListener('keydown', handleKeyPress)
  
  if (realTimeCustomizer) {
    realTimeCustomizer.dispose()
  }
})
</script>

<style scoped>
/* Custom scrollbar for panels */
.overflow-y-auto::-webkit-scrollbar {
  width: 4px;
}

.overflow-y-auto::-webkit-scrollbar-track {
  background: rgba(0, 0, 0, 0.1);
}

.overflow-y-auto::-webkit-scrollbar-thumb {
  background: rgba(0, 0, 0, 0.3);
  border-radius: 2px;
}

.overflow-y-auto::-webkit-scrollbar-thumb:hover {
  background: rgba(0, 0, 0, 0.5);
}
</style>