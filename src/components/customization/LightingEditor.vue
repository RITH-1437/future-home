<template>
  <div class="lighting-editor bg-white dark:bg-gray-800 rounded-lg shadow-lg">
    <!-- Header -->
    <div class="p-4 border-b border-gray-200 dark:border-gray-700">
      <h3 class="text-lg font-semibold text-gray-900 dark:text-white flex items-center">
        💡 Lighting Design
      </h3>
      <p class="text-sm text-gray-500 dark:text-gray-400 mt-1">
        Create the perfect ambiance with smart lighting
      </p>
    </div>

    <!-- Quick Presets -->
    <div class="p-4 border-b border-gray-200 dark:border-gray-700">
      <h4 class="font-medium text-gray-900 dark:text-white mb-3">Lighting Presets</h4>
      <div class="grid grid-cols-2 gap-2">
        <button
          v-for="preset in lightingPresets"
          :key="preset.id"
          @click="applyPreset(preset)"
          class="p-3 bg-gradient-to-r rounded-lg text-white text-sm font-medium hover:shadow-lg transition-all"
          :style="{ background: preset.gradient }"
        >
          <div class="flex items-center space-x-2">
            <span>{{ preset.icon }}</span>
            <span>{{ preset.name }}</span>
          </div>
        </button>
      </div>
    </div>

    <!-- Room Selector -->
    <div class="p-4 border-b border-gray-200 dark:border-gray-700">
      <label class="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-2">
        Select Room
      </label>
      <select
        v-model="selectedRoom"
        class="w-full px-3 py-2 border border-gray-300 dark:border-gray-600 rounded-md bg-white dark:bg-gray-700"
        @change="loadRoomLighting"
      >
        <option value="">All Rooms</option>
        <option v-for="room in rooms" :key="room.id" :value="room.id">
          {{ room.name }}
        </option>
      </select>
    </div>

    <!-- Lighting Controls -->
    <div class="p-4 space-y-6">
      <!-- Ambient Lighting -->
      <div>
        <h4 class="font-medium text-gray-900 dark:text-white mb-3 flex items-center">
          🌅 Ambient Lighting
        </h4>
        
        <!-- Color Temperature -->
        <div class="mb-4">
          <label class="block text-sm text-gray-600 dark:text-gray-400 mb-2">
            Color Temperature: {{ ambientSettings.temperature }}K
          </label>
          <input
            v-model.number="ambientSettings.temperature"
            type="range"
            min="2700"
            max="6500"
            step="100"
            class="w-full h-2 bg-gradient-to-r from-orange-400 via-yellow-300 to-blue-300 rounded-lg appearance-none cursor-pointer"
            @input="updateAmbientLighting"
          />
          <div class="flex justify-between text-xs text-gray-500 dark:text-gray-400 mt-1">
            <span>Warm (2700K)</span>
            <span>Cool (6500K)</span>
          </div>
        </div>

        <!-- Intensity -->
        <div class="mb-4">
          <label class="block text-sm text-gray-600 dark:text-gray-400 mb-2">
            Intensity: {{ Math.round(ambientSettings.intensity * 100) }}%
          </label>
          <input
            v-model.number="ambientSettings.intensity"
            type="range"
            min="0"
            max="1"
            step="0.01"
            class="w-full"
            @input="updateAmbientLighting"
          />
        </div>

        <!-- Time of Day Simulation -->
        <div>
          <label class="block text-sm text-gray-600 dark:text-gray-400 mb-2">
            Time of Day: {{ formatTime(timeOfDay) }}
          </label>
          <input
            v-model.number="timeOfDay"
            type="range"
            min="0"
            max="24"
            step="0.5"
            class="w-full"
            @input="simulateTimeOfDay"
          />
          <div class="flex justify-between text-xs text-gray-500 dark:text-gray-400 mt-1">
            <span>Midnight</span>
            <span>Noon</span>
            <span>Midnight</span>
          </div>
        </div>
      </div>

      <!-- Accent Lighting -->
      <div>
        <h4 class="font-medium text-gray-900 dark:text-white mb-3 flex items-center justify-between">
          ✨ Accent Lights
          <button
            @click="addAccentLight"
            class="px-3 py-1 bg-blue-500 text-white text-sm rounded hover:bg-blue-600"
          >
            + Add Light
          </button>
        </h4>

        <div class="space-y-3">
          <div
            v-for="light in accentLights"
            :key="light.id"
            class="p-3 border border-gray-200 dark:border-gray-600 rounded-lg"
          >
            <div class="flex items-center justify-between mb-3">
              <h5 class="font-medium text-gray-900 dark:text-white">{{ light.name }}</h5>
              <button
                @click="removeAccentLight(light.id)"
                class="text-red-500 hover:text-red-700 dark:text-red-400"
              >
                <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M19 7l-.867 12.142A2 2 0 0116.138 21H7.862a2 2 0 01-1.995-1.858L5 7m5 4v6m4-6v6m1-10V4a1 1 0 00-1-1h-4a1 1 0 00-1 1v3M4 7h16" />
                </svg>
              </button>
            </div>

            <!-- Light Type -->
            <div class="mb-3">
              <label class="block text-xs text-gray-500 dark:text-gray-400 mb-1">Type</label>
              <select
                v-model="light.type"
                class="w-full px-2 py-1 text-sm border border-gray-300 dark:border-gray-600 rounded bg-white dark:bg-gray-700"
                @change="updateAccentLight(light)"
              >
                <option value="spot">Spotlight</option>
                <option value="point">Point Light</option>
                <option value="directional">Directional</option>
              </select>
            </div>

            <!-- Color -->
            <div class="mb-3">
              <label class="block text-xs text-gray-500 dark:text-gray-400 mb-1">Color</label>
              <div class="flex items-center space-x-2">
                <input
                  v-model="light.color"
                  type="color"
                  class="w-8 h-8 rounded border border-gray-300 cursor-pointer"
                  @input="updateAccentLight(light)"
                />
                <span class="text-sm text-gray-600 dark:text-gray-400">{{ light.color }}</span>
              </div>
            </div>

            <!-- Intensity -->
            <div class="mb-3">
              <label class="block text-xs text-gray-500 dark:text-gray-400 mb-1">
                Intensity: {{ Math.round(light.intensity * 100) }}%
              </label>
              <input
                v-model.number="light.intensity"
                type="range"
                min="0"
                max="2"
                step="0.01"
                class="w-full"
                @input="updateAccentLight(light)"
              />
            </div>

            <!-- Position -->
            <div class="grid grid-cols-3 gap-2">
              <div>
                <label class="block text-xs text-gray-500 dark:text-gray-400">X</label>
                <input
                  v-model.number="light.position.x"
                  type="number"
                  step="0.1"
                  class="w-full px-2 py-1 text-xs border border-gray-300 dark:border-gray-600 rounded bg-white dark:bg-gray-700"
                  @input="updateAccentLight(light)"
                />
              </div>
              <div>
                <label class="block text-xs text-gray-500 dark:text-gray-400">Y</label>
                <input
                  v-model.number="light.position.y"
                  type="number"
                  step="0.1"
                  class="w-full px-2 py-1 text-xs border border-gray-300 dark:border-gray-600 rounded bg-white dark:bg-gray-700"
                  @input="updateAccentLight(light)"
                />
              </div>
              <div>
                <label class="block text-xs text-gray-500 dark:text-gray-400">Z</label>
                <input
                  v-model.number="light.position.z"
                  type="number"
                  step="0.1"
                  class="w-full px-2 py-1 text-xs border border-gray-300 dark:border-gray-600 rounded bg-white dark:bg-gray-700"
                  @input="updateAccentLight(light)"
                />
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- Smart Controls -->
      <div>
        <h4 class="font-medium text-gray-900 dark:text-white mb-3">🏠 Smart Controls</h4>
        
        <div class="space-y-3">
          <div class="flex items-center justify-between p-3 bg-gray-50 dark:bg-gray-700 rounded-lg">
            <span class="text-sm font-medium text-gray-900 dark:text-white">Auto Day/Night Cycle</span>
            <button
              @click="autoCycle = !autoCycle"
              :class="[
                'w-12 h-6 rounded-full transition-colors relative',
                autoCycle ? 'bg-blue-500' : 'bg-gray-300'
              ]"
            >
              <div
                :class="[
                  'w-5 h-5 bg-white rounded-full transition-transform absolute top-0.5',
                  autoCycle ? 'translate-x-6' : 'translate-x-0.5'
                ]"
              ></div>
            </button>
          </div>

          <div class="flex items-center justify-between p-3 bg-gray-50 dark:bg-gray-700 rounded-lg">
            <span class="text-sm font-medium text-gray-900 dark:text-white">Motion Detection</span>
            <button
              @click="motionDetection = !motionDetection"
              :class="[
                'w-12 h-6 rounded-full transition-colors relative',
                motionDetection ? 'bg-green-500' : 'bg-gray-300'
              ]"
            >
              <div
                :class="[
                  'w-5 h-5 bg-white rounded-full transition-transform absolute top-0.5',
                  motionDetection ? 'translate-x-6' : 'translate-x-0.5'
                ]"
              ></div>
            </button>
          </div>

          <div class="flex items-center justify-between p-3 bg-gray-50 dark:bg-gray-700 rounded-lg">
            <span class="text-sm font-medium text-gray-900 dark:text-white">Energy Saving Mode</span>
            <button
              @click="energySaving = !energySaving"
              :class="[
                'w-12 h-6 rounded-full transition-colors relative',
                energySaving ? 'bg-yellow-500' : 'bg-gray-300'
              ]"
            >
              <div
                :class="[
                  'w-5 h-5 bg-white rounded-full transition-transform absolute top-0.5',
                  energySaving ? 'translate-x-6' : 'translate-x-0.5'
                ]"
              ></div>
            </button>
          </div>
        </div>
      </div>
    </div>

    <!-- Cost Summary -->
    <div class="p-4 border-t border-gray-200 dark:border-gray-700 bg-gray-50 dark:bg-gray-750">
      <div class="flex items-center justify-between">
        <span class="font-medium text-gray-900 dark:text-white">Lighting Cost:</span>
        <span class="text-lg font-bold text-green-600">${{ totalLightingCost.toLocaleString() }}</span>
      </div>
      <div class="text-xs text-gray-500 dark:text-gray-400 mt-1">
        {{ accentLights.length }} custom lights • Smart features included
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

const _props = defineProps<Props>()

// Emits
const emit = defineEmits<{
  lightingChanged: [lighting: any]
  costUpdated: [totalCost: number]
}>()

// Interfaces
interface AccentLight {
  id: string
  name: string
  type: 'spot' | 'point' | 'directional'
  color: string
  intensity: number
  position: { x: number; y: number; z: number }
  price: number
}

interface LightingPreset {
  id: string
  name: string
  icon: string
  gradient: string
  ambient: {
    temperature: number
    intensity: number
  }
  accent: AccentLight[]
}

// Reactive state
const selectedRoom = ref<string>('')
const timeOfDay = ref(12) // 12 = noon
const autoCycle = ref(false)
const motionDetection = ref(false)
const energySaving = ref(false)

const ambientSettings = ref({
  temperature: 4000, // Kelvin
  intensity: 0.7
})

const accentLights = ref<AccentLight[]>([])

// Lighting presets
const lightingPresets: LightingPreset[] = [
  {
    id: 'cozy_evening',
    name: 'Cozy Evening',
    icon: '🌅',
    gradient: 'linear-gradient(135deg, #ff7e5f, #feb47b)',
    ambient: { temperature: 2700, intensity: 0.4 },
    accent: [
      {
        id: 'cozy_1',
        name: 'Warm Corner Light',
        type: 'point',
        color: '#ff7e5f',
        intensity: 0.6,
        position: { x: 2, y: 2, z: 2 },
        price: 150
      }
    ]
  },
  {
    id: 'bright_day',
    name: 'Bright Day',
    icon: '☀️',
    gradient: 'linear-gradient(135deg, #74b9ff, #0984e3)',
    ambient: { temperature: 5500, intensity: 1.0 },
    accent: []
  },
  {
    id: 'party_mode',
    name: 'Party Mode',
    icon: '🎉',
    gradient: 'linear-gradient(135deg, #fd79a8, #fdcb6e)',
    ambient: { temperature: 4000, intensity: 0.8 },
    accent: [
      {
        id: 'party_1',
        name: 'RGB Spot 1',
        type: 'spot',
        color: '#fd79a8',
        intensity: 1.2,
        position: { x: -3, y: 3, z: 0 },
        price: 200
      },
      {
        id: 'party_2',
        name: 'RGB Spot 2',
        type: 'spot',
        color: '#74b9ff',
        intensity: 1.2,
        position: { x: 3, y: 3, z: 0 },
        price: 200
      }
    ]
  },
  {
    id: 'focus_work',
    name: 'Focus Work',
    icon: '💻',
    gradient: 'linear-gradient(135deg, #00cec9, #55efc4)',
    ambient: { temperature: 6000, intensity: 0.9 },
    accent: [
      {
        id: 'work_1',
        name: 'Task Light',
        type: 'directional',
        color: '#ffffff',
        intensity: 1.5,
        position: { x: 0, y: 4, z: 2 },
        price: 180
      }
    ]
  }
]

// Computed properties
const totalLightingCost = computed(() => {
  const baseCost = 500 // Base smart lighting system
  const accentCost = accentLights.value.reduce((sum, light) => sum + light.price, 0)
  const smartFeatures = (autoCycle.value ? 200 : 0) + 
                       (motionDetection.value ? 150 : 0) + 
                       (energySaving.value ? 100 : 0)
  
  return baseCost + accentCost + smartFeatures
})

// Methods
const formatTime = (hours: number): string => {
  const h = Math.floor(hours)
  const m = Math.floor((hours - h) * 60)
  const period = h >= 12 ? 'PM' : 'AM'
  const displayH = h > 12 ? h - 12 : h === 0 ? 12 : h
  return `${displayH}:${m.toString().padStart(2, '0')} ${period}`
}

const updateAmbientLighting = () => {
  emit('lightingChanged', {
    type: 'ambient',
    settings: ambientSettings.value,
    room: selectedRoom.value
  })
  
  emit('costUpdated', totalLightingCost.value)
}

const simulateTimeOfDay = () => {
  // Adjust ambient lighting based on time of day
  const hour = timeOfDay.value
  
  if (hour >= 6 && hour < 8) {
    // Dawn
    ambientSettings.value.temperature = 3000
    ambientSettings.value.intensity = 0.3
  } else if (hour >= 8 && hour < 18) {
    // Day
    ambientSettings.value.temperature = 5500
    ambientSettings.value.intensity = 1.0
  } else if (hour >= 18 && hour < 20) {
    // Dusk
    ambientSettings.value.temperature = 3500
    ambientSettings.value.intensity = 0.6
  } else {
    // Night
    ambientSettings.value.temperature = 2700
    ambientSettings.value.intensity = 0.2
  }
  
  updateAmbientLighting()
}

const applyPreset = (preset: LightingPreset) => {
  // Apply ambient settings
  ambientSettings.value = { ...preset.ambient }
  
  // Clear existing accent lights and apply preset lights
  accentLights.value = preset.accent.map(light => ({
    ...light,
    id: `${light.id}_${Date.now()}` // Ensure unique IDs
  }))
  
  emit('lightingChanged', {
    type: 'preset',
    preset: preset.id,
    room: selectedRoom.value
  })
  
  emit('costUpdated', totalLightingCost.value)
}

const addAccentLight = () => {
  const newLight: AccentLight = {
    id: `light_${Date.now()}`,
    name: `Accent Light ${accentLights.value.length + 1}`,
    type: 'point',
    color: '#ffffff',
    intensity: 1.0,
    position: { x: 0, y: 2, z: 0 },
    price: 150
  }
  
  accentLights.value.push(newLight)
  updateAccentLight(newLight)
}

const removeAccentLight = (lightId: string) => {
  const index = accentLights.value.findIndex(light => light.id === lightId)
  if (index > -1) {
    accentLights.value.splice(index, 1)
    
    emit('lightingChanged', {
      type: 'accent_removed',
      lightId,
      room: selectedRoom.value
    })
    
    emit('costUpdated', totalLightingCost.value)
  }
}

const updateAccentLight = (light: AccentLight) => {
  emit('lightingChanged', {
    type: 'accent_updated',
    light,
    room: selectedRoom.value
  })
  
  emit('costUpdated', totalLightingCost.value)
}

const loadRoomLighting = () => {
  // Load room-specific lighting settings
  console.log('Loading lighting for room:', selectedRoom.value)
  
  // In a real app, this would load saved room lighting configurations
  // For now, we'll just emit the change
  emit('lightingChanged', {
    type: 'room_changed',
    room: selectedRoom.value
  })
}

// Initialize
onMounted(() => {
  // Set initial lighting
  updateAmbientLighting()
  
  // Add a default accent light
  addAccentLight()
})
</script>