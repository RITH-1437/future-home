<template>
  <div class="layout-editor bg-white dark:bg-gray-800 rounded-lg shadow-lg">
    <!-- Header -->
    <div class="p-4 border-b border-gray-200 dark:border-gray-700">
      <h3 class="text-lg font-semibold text-gray-900 dark:text-white flex items-center">
        📐 Layout Designer
      </h3>
      <p class="text-sm text-gray-500 dark:text-gray-400 mt-1">
        Modify room layouts, walls, and openings
      </p>
    </div>

    <!-- Tools Toolbar -->
    <div class="p-4 border-b border-gray-200 dark:border-gray-700 bg-gray-50 dark:bg-gray-750">
      <div class="grid grid-cols-2 sm:grid-cols-4 gap-2">
        <button
          v-for="tool in layoutTools"
          :key="tool.id"
          @click="activeTool = tool.id as 'walls' | 'windows' | 'doors' | 'rooms'"
          :class="[
            'p-3 rounded-lg text-sm font-medium transition-all text-center',
            activeTool === tool.id
              ? 'bg-blue-500 text-white shadow-md'
              : 'bg-white dark:bg-gray-700 text-gray-700 dark:text-gray-300 hover:bg-gray-100 dark:hover:bg-gray-600 border border-gray-200 dark:border-gray-600'
          ]"
        >
          <div class="text-lg mb-1">{{ tool.icon }}</div>
          <div>{{ tool.name }}</div>
        </button>
      </div>
    </div>

    <!-- Room Selector -->
    <div class="p-4 border-b border-gray-200 dark:border-gray-700">
      <label class="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-2">
        Current Room
      </label>
      <select
        v-model="selectedRoom"
        class="w-full px-3 py-2 border border-gray-300 dark:border-gray-600 rounded-md bg-white dark:bg-gray-700"
        @change="loadRoomLayout"
      >
        <option value="">Select Room</option>
        <option v-for="room in rooms" :key="room.id" :value="room.id">
          {{ room.name }}
        </option>
      </select>
    </div>

    <!-- Wall Editor (when wall tool is active) -->
    <div v-if="activeTool === 'walls'" class="p-4 space-y-4">
      <h4 class="font-medium text-gray-900 dark:text-white">Wall Properties</h4>
      
      <!-- Wall Thickness -->
      <div>
        <label class="block text-sm text-gray-600 dark:text-gray-400 mb-2">
          Wall Thickness: {{ wallSettings.thickness }}m
        </label>
        <input
          v-model.number="wallSettings.thickness"
          type="range"
          min="0.1"
          max="0.5"
          step="0.05"
          class="w-full"
          @input="updateWallSettings"
        />
      </div>

      <!-- Wall Height -->
      <div>
        <label class="block text-sm text-gray-600 dark:text-gray-400 mb-2">
          Wall Height: {{ wallSettings.height }}m
        </label>
        <input
          v-model.number="wallSettings.height"
          type="range"
          min="2.4"
          max="4.0"
          step="0.1"
          class="w-full"
          @input="updateWallSettings"
        />
      </div>

      <!-- Wall Type -->
      <div>
        <label class="block text-sm text-gray-600 dark:text-gray-400 mb-2">Wall Type</label>
        <select
          v-model="wallSettings.type"
          class="w-full px-3 py-2 border border-gray-300 dark:border-gray-600 rounded-md bg-white dark:bg-gray-700"
          @change="updateWallSettings"
        >
          <option value="interior">Interior Wall</option>
          <option value="exterior">Exterior Wall</option>
          <option value="load-bearing">Load Bearing</option>
          <option value="partition">Partition</option>
        </select>
      </div>

      <!-- Existing Walls List -->
      <div v-if="currentRoomLayout.walls.length > 0">
        <h5 class="font-medium text-gray-900 dark:text-white mb-2">Existing Walls</h5>
        <div class="space-y-2 max-h-32 overflow-y-auto">
          <div
            v-for="wall in currentRoomLayout.walls"
            :key="wall.id"
            @click="selectWall(wall)"
            :class="[
              'p-2 border rounded cursor-pointer transition-colors',
              selectedWall?.id === wall.id
                ? 'border-blue-500 bg-blue-50 dark:bg-blue-900/20'
                : 'border-gray-200 dark:border-gray-600 hover:bg-gray-50 dark:hover:bg-gray-700'
            ]"
          >
            <div class="text-sm font-medium text-gray-900 dark:text-white">Wall {{ wall.id }}</div>
            <div class="text-xs text-gray-500 dark:text-gray-400">
              Length: {{ calculateWallLength(wall).toFixed(1) }}m • {{ wall.type }}
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- Window/Door Editor -->
    <div v-if="activeTool === 'windows' || activeTool === 'doors'" class="p-4 space-y-4">
      <h4 class="font-medium text-gray-900 dark:text-white">
        {{ activeTool === 'windows' ? 'Window' : 'Door' }} Properties
      </h4>

      <!-- Opening Dimensions -->
      <div class="grid grid-cols-2 gap-4">
        <div>
          <label class="block text-sm text-gray-600 dark:text-gray-400 mb-2">
            Width: {{ openingSettings.width }}m
          </label>
          <input
            v-model.number="openingSettings.width"
            type="range"
            :min="activeTool === 'windows' ? '0.6' : '0.8'"
            :max="activeTool === 'windows' ? '3.0' : '2.4'"
            step="0.1"
            class="w-full"
          />
        </div>
        <div>
          <label class="block text-sm text-gray-600 dark:text-gray-400 mb-2">
            Height: {{ openingSettings.height }}m
          </label>
          <input
            v-model.number="openingSettings.height"
            type="range"
            :min="activeTool === 'windows' ? '0.8' : '2.0'"
            :max="activeTool === 'windows' ? '2.5' : '2.4'"
            step="0.1"
            class="w-full"
          />
        </div>
      </div>

      <!-- Style Selection -->
      <div>
        <label class="block text-sm text-gray-600 dark:text-gray-400 mb-2">Style</label>
        <select
          v-model="openingSettings.style"
          class="w-full px-3 py-2 border border-gray-300 dark:border-gray-600 rounded-md bg-white dark:bg-gray-700"
        >
          <option v-for="style in getStyleOptions()" :key="style" :value="style">
            {{ formatStyleName(style) }}
          </option>
        </select>
      </div>

      <!-- Material Selection -->
      <div>
        <label class="block text-sm text-gray-600 dark:text-gray-400 mb-2">Material</label>
        <div class="grid grid-cols-3 gap-2">
          <button
            v-for="material in getOpeningMaterials()"
            :key="material.id"
            @click="openingSettings.material = material.id"
            :class="[
              'p-2 border rounded text-center transition-colors',
              openingSettings.material === material.id
                ? 'border-blue-500 bg-blue-50 dark:bg-blue-900/20'
                : 'border-gray-200 dark:border-gray-600 hover:bg-gray-50 dark:hover:bg-gray-700'
            ]"
          >
            <div class="text-xs font-medium text-gray-900 dark:text-white">{{ material.name }}</div>
            <div class="text-xs text-gray-500 dark:text-gray-400">${{ material.price }}</div>
          </button>
        </div>
      </div>

      <!-- Existing Openings -->
      <div v-if="getCurrentOpenings().length > 0">
        <h5 class="font-medium text-gray-900 dark:text-white mb-2">
          Existing {{ activeTool === 'windows' ? 'Windows' : 'Doors' }}
        </h5>
        <div class="space-y-2 max-h-32 overflow-y-auto">
          <div
            v-for="opening in getCurrentOpenings()"
            :key="opening.id"
            class="flex items-center justify-between p-2 border border-gray-200 dark:border-gray-600 rounded"
          >
            <div>
              <div class="text-sm font-medium text-gray-900 dark:text-white">{{ formatStyleName(opening.style) }}</div>
              <div class="text-xs text-gray-500 dark:text-gray-400">
                {{ opening.width }}m × {{ opening.height }}m
              </div>
            </div>
            <button
              @click="removeOpening(opening)"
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

    <!-- Room Dimensions -->
    <div v-if="activeTool === 'rooms'" class="p-4 space-y-4">
      <h4 class="font-medium text-gray-900 dark:text-white">Room Dimensions</h4>
      
      <div class="grid grid-cols-2 gap-4">
        <div>
          <label class="block text-sm text-gray-600 dark:text-gray-400 mb-2">
            Width: {{ roomSettings.width }}m
          </label>
          <input
            v-model.number="roomSettings.width"
            type="range"
            min="2"
            max="10"
            step="0.1"
            class="w-full"
            @input="updateRoomDimensions"
          />
        </div>
        <div>
          <label class="block text-sm text-gray-600 dark:text-gray-400 mb-2">
            Depth: {{ roomSettings.depth }}m
          </label>
          <input
            v-model.number="roomSettings.depth"
            type="range"
            min="2"
            max="10"
            step="0.1"
            class="w-full"
            @input="updateRoomDimensions"
          />
        </div>
      </div>

      <!-- Room Shape -->
      <div>
        <label class="block text-sm text-gray-600 dark:text-gray-400 mb-2">Room Shape</label>
        <div class="grid grid-cols-2 gap-2">
          <button
            v-for="shape in roomShapes"
            :key="shape.id"
            @click="roomSettings.shape = shape.id; updateRoomDimensions()"
            :class="[
              'p-3 border rounded text-center transition-colors',
              roomSettings.shape === shape.id
                ? 'border-blue-500 bg-blue-50 dark:bg-blue-900/20'
                : 'border-gray-200 dark:border-gray-600 hover:bg-gray-50 dark:hover:bg-gray-700'
            ]"
          >
            <div class="text-lg mb-1">{{ shape.icon }}</div>
            <div class="text-xs font-medium text-gray-900 dark:text-white">{{ shape.name }}</div>
          </button>
        </div>
      </div>
    </div>

    <!-- Instructions -->
    <div class="p-4 bg-blue-50 dark:bg-blue-900/20 border-l-4 border-blue-500">
      <h5 class="font-medium text-blue-900 dark:text-blue-100 mb-2">
        {{ getToolInstructions().title }}
      </h5>
      <p class="text-sm text-blue-700 dark:text-blue-200">
        {{ getToolInstructions().description }}
      </p>
    </div>

    <!-- Action Buttons -->
    <div class="p-4 border-t border-gray-200 dark:border-gray-700">
      <div class="flex space-x-3">
        <button
          @click="applyChanges"
          class="flex-1 px-4 py-2 bg-green-600 text-white rounded-lg hover:bg-green-700 font-medium"
        >
          Apply Changes
        </button>
        <button
          @click="previewChanges"
          class="flex-1 px-4 py-2 bg-blue-600 text-white rounded-lg hover:bg-blue-700 font-medium"
        >
          Preview
        </button>
        <button
          @click="resetRoom"
          class="px-4 py-2 bg-gray-500 text-white rounded-lg hover:bg-gray-600"
        >
          Reset
        </button>
      </div>
    </div>

    <!-- Cost Summary -->
    <div class="p-4 border-t border-gray-200 dark:border-gray-700 bg-gray-50 dark:bg-gray-750">
      <div class="flex items-center justify-between">
        <span class="font-medium text-gray-900 dark:text-white">Layout Changes:</span>
        <span class="text-lg font-bold text-orange-600">${{ totalLayoutCost.toLocaleString() }}</span>
      </div>
      <div class="text-xs text-gray-500 dark:text-gray-400 mt-1">
        {{ changeCount }} modifications • Professional installation included
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'

// Props
interface Props {
  houseId: number
  rooms: Array<{ id: string; name: string }>
}

const props = defineProps<Props>()

// Emits
const emit = defineEmits<{
  layoutChanged: [layout: any]
  costUpdated: [totalCost: number]
}>()

// Interfaces
interface Wall {
  id: string
  start: { x: number; z: number }
  end: { x: number; z: number }
  height: number
  thickness: number
  type: 'interior' | 'exterior' | 'load-bearing' | 'partition'
}

interface Opening {
  id: string
  wallId: string
  position: number // 0-1 along wall
  width: number
  height: number
  style: string
  material: string
  price: number
}

interface RoomLayout {
  walls: Wall[]
  windows: Opening[]
  doors: Opening[]
  dimensions: { width: number; depth: number; shape: string }
}

// Reactive state
const activeTool = ref<'walls' | 'windows' | 'doors' | 'rooms'>('walls')
const selectedRoom = ref<string>('')
const selectedWall = ref<Wall | null>(null)

const wallSettings = ref({
  thickness: 0.2,
  height: 2.8,
  type: 'interior' as Wall['type']
})

const openingSettings = ref({
  width: 1.2,
  height: 2.0,
  style: 'standard',
  material: 'wood'
})

const roomSettings = ref({
  width: 4.0,
  depth: 4.0,
  shape: 'rectangle'
})

const currentRoomLayout = ref<RoomLayout>({
  walls: [],
  windows: [],
  doors: [],
  dimensions: { width: 4.0, depth: 4.0, shape: 'rectangle' }
})

const layoutChanges = ref<any[]>([])

// Layout tools
const layoutTools = [
  { id: 'walls', name: 'Walls', icon: '🧱' },
  { id: 'windows', name: 'Windows', icon: '🪟' },
  { id: 'doors', name: 'Doors', icon: '🚪' },
  { id: 'rooms', name: 'Rooms', icon: '🏠' }
]

// Room shapes
const roomShapes = [
  { id: 'rectangle', name: 'Rectangle', icon: '▬' },
  { id: 'square', name: 'Square', icon: '■' },
  { id: 'l-shape', name: 'L-Shape', icon: '⅃' },
  { id: 'u-shape', name: 'U-Shape', icon: '⊔' }
]

// Material options
const windowMaterials = [
  { id: 'wood', name: 'Wood', price: 300 },
  { id: 'vinyl', name: 'Vinyl', price: 200 },
  { id: 'aluminum', name: 'Aluminum', price: 250 }
]

const doorMaterials = [
  { id: 'wood', name: 'Wood', price: 400 },
  { id: 'steel', name: 'Steel', price: 350 },
  { id: 'fiberglass', name: 'Fiberglass', price: 450 }
]

// Computed properties
const totalLayoutCost = computed(() => {
  const wallCost = layoutChanges.value
    .filter(change => change.type === 'wall')
    .reduce((sum, change) => sum + (change.cost || 500), 0)
  
  const windowCost = currentRoomLayout.value.windows
    .reduce((sum, window) => sum + window.price, 0)
  
  const doorCost = currentRoomLayout.value.doors
    .reduce((sum, door) => sum + door.price, 0)
  
  return wallCost + windowCost + doorCost
})

const changeCount = computed(() => layoutChanges.value.length)

// Methods
const loadRoomLayout = () => {
  if (!selectedRoom.value) return
  
  // Load existing room layout (would come from backend in real app)
  // For now, create a default layout
  currentRoomLayout.value = {
    walls: [
      {
        id: 'wall_1',
        start: { x: -2, z: -2 },
        end: { x: 2, z: -2 },
        height: 2.8,
        thickness: 0.2,
        type: 'exterior'
      },
      {
        id: 'wall_2',
        start: { x: 2, z: -2 },
        end: { x: 2, z: 2 },
        height: 2.8,
        thickness: 0.2,
        type: 'exterior'
      },
      {
        id: 'wall_3',
        start: { x: 2, z: 2 },
        end: { x: -2, z: 2 },
        height: 2.8,
        thickness: 0.2,
        type: 'exterior'
      },
      {
        id: 'wall_4',
        start: { x: -2, z: 2 },
        end: { x: -2, z: -2 },
        height: 2.8,
        thickness: 0.2,
        type: 'exterior'
      }
    ],
    windows: [
      {
        id: 'window_1',
        wallId: 'wall_1',
        position: 0.5,
        width: 1.5,
        height: 1.2,
        style: 'standard',
        material: 'wood',
        price: 300
      }
    ],
    doors: [
      {
        id: 'door_1',
        wallId: 'wall_2',
        position: 0.5,
        width: 0.9,
        height: 2.1,
        style: 'standard',
        material: 'wood',
        price: 400
      }
    ],
    dimensions: { width: 4.0, depth: 4.0, shape: 'rectangle' }
  }
  
  emit('layoutChanged', {
    type: 'room_loaded',
    room: selectedRoom.value,
    layout: currentRoomLayout.value
  })
}

const calculateWallLength = (wall: Wall): number => {
  const dx = wall.end.x - wall.start.x
  const dz = wall.end.z - wall.start.z
  return Math.sqrt(dx * dx + dz * dz)
}

const selectWall = (wall: Wall) => {
  selectedWall.value = wall
  wallSettings.value = {
    thickness: wall.thickness,
    height: wall.height,
    type: wall.type
  }
}

const updateWallSettings = () => {
  if (selectedWall.value) {
    selectedWall.value.thickness = wallSettings.value.thickness
    selectedWall.value.height = wallSettings.value.height
    selectedWall.value.type = wallSettings.value.type
    
    recordChange({
      type: 'wall',
      action: 'modified',
      target: selectedWall.value.id,
      cost: 200
    })
  }
}

const updateRoomDimensions = () => {
  currentRoomLayout.value.dimensions = {
    width: roomSettings.value.width,
    depth: roomSettings.value.depth,
    shape: roomSettings.value.shape
  }
  
  // Regenerate walls based on new dimensions
  regenerateRoomWalls()
  
  recordChange({
    type: 'room',
    action: 'resized',
    target: selectedRoom.value,
    cost: 800
  })
}

const regenerateRoomWalls = () => {
  const { width, depth } = roomSettings.value
  const halfWidth = width / 2
  const halfDepth = depth / 2
  
  currentRoomLayout.value.walls = [
    {
      id: 'wall_1',
      start: { x: -halfWidth, z: -halfDepth },
      end: { x: halfWidth, z: -halfDepth },
      height: wallSettings.value.height,
      thickness: wallSettings.value.thickness,
      type: 'exterior'
    },
    {
      id: 'wall_2',
      start: { x: halfWidth, z: -halfDepth },
      end: { x: halfWidth, z: halfDepth },
      height: wallSettings.value.height,
      thickness: wallSettings.value.thickness,
      type: 'exterior'
    },
    {
      id: 'wall_3',
      start: { x: halfWidth, z: halfDepth },
      end: { x: -halfWidth, z: halfDepth },
      height: wallSettings.value.height,
      thickness: wallSettings.value.thickness,
      type: 'exterior'
    },
    {
      id: 'wall_4',
      start: { x: -halfWidth, z: halfDepth },
      end: { x: -halfWidth, z: -halfDepth },
      height: wallSettings.value.height,
      thickness: wallSettings.value.thickness,
      type: 'exterior'
    }
  ]
}

const getStyleOptions = () => {
  if (activeTool.value === 'windows') {
    return ['standard', 'bay', 'french', 'sliding', 'casement']
  } else {
    return ['standard', 'sliding', 'french', 'pocket', 'bifold']
  }
}

const formatStyleName = (style: string): string => {
  return style.split('-').map(word => 
    word.charAt(0).toUpperCase() + word.slice(1)
  ).join(' ')
}

const getOpeningMaterials = () => {
  return activeTool.value === 'windows' ? windowMaterials : doorMaterials
}

const getCurrentOpenings = () => {
  return activeTool.value === 'windows' 
    ? currentRoomLayout.value.windows 
    : currentRoomLayout.value.doors
}

const removeOpening = (opening: Opening) => {
  if (activeTool.value === 'windows') {
    const index = currentRoomLayout.value.windows.findIndex(w => w.id === opening.id)
    if (index > -1) {
      currentRoomLayout.value.windows.splice(index, 1)
    }
  } else {
    const index = currentRoomLayout.value.doors.findIndex(d => d.id === opening.id)
    if (index > -1) {
      currentRoomLayout.value.doors.splice(index, 1)
    }
  }
  
  recordChange({
    type: activeTool.value.slice(0, -1), // Remove 's' from 'windows'/'doors'
    action: 'removed',
    target: opening.id,
    cost: -opening.price
  })
}

const recordChange = (change: any) => {
  layoutChanges.value.push({
    ...change,
    timestamp: Date.now()
  })
  
  emit('costUpdated', totalLayoutCost.value)
}

const getToolInstructions = () => {
  const instructions = {
    walls: {
      title: 'Wall Editor',
      description: 'Click on existing walls to modify their properties, or use the 3D viewer to add new walls by clicking and dragging.'
    },
    windows: {
      title: 'Window Placement',
      description: 'Click on walls in the 3D viewer to place windows. Adjust size and style using the controls above.'
    },
    doors: {
      title: 'Door Placement',
      description: 'Click on walls in the 3D viewer to place doors. Configure dimensions and materials using the panel controls.'
    },
    rooms: {
      title: 'Room Dimensions',
      description: 'Adjust room size and shape. Changes will automatically update wall positions and openings.'
    }
  }
  
  return instructions[activeTool.value]
}

const applyChanges = () => {
  emit('layoutChanged', {
    type: 'apply_all',
    room: selectedRoom.value,
    layout: currentRoomLayout.value,
    changes: layoutChanges.value
  })
  
  // Clear changes after applying
  layoutChanges.value = []
}

const previewChanges = () => {
  emit('layoutChanged', {
    type: 'preview',
    room: selectedRoom.value,
    layout: currentRoomLayout.value
  })
}

const resetRoom = () => {
  if (confirm('Reset all layout changes for this room?')) {
    layoutChanges.value = []
    loadRoomLayout() // Reload original layout
    emit('costUpdated', 0)
  }
}

// Initialize
onMounted(() => {
  // Load first room if available
  if (props.rooms.length > 0) {
    selectedRoom.value = props.rooms[0].id
    loadRoomLayout()
  }
})
</script>