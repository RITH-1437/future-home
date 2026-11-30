<template>
  <div class="house-3d-tour h-screen bg-black text-white overflow-hidden">
    <!-- Loading Screen -->
    <div
      v-if="loading"
      class="absolute inset-0 z-50 flex items-center justify-center bg-gradient-to-br from-gray-900 to-black"
    >
      <div class="text-center">
        <div class="relative w-24 h-24 mx-auto mb-8">
          <div class="absolute inset-0 rounded-full border-4 border-blue-500/30"></div>
          <div class="absolute inset-0 rounded-full border-4 border-transparent border-t-blue-500 animate-spin"></div>
        </div>
        <h2 class="text-2xl font-bold mb-4">Loading 3D House Tour</h2>
        <div class="w-64 bg-gray-700 rounded-full h-2 mx-auto mb-4">
          <div 
            class="bg-gradient-to-r from-blue-500 to-purple-500 h-2 rounded-full transition-all duration-300"
            :style="{ width: `${loadingProgress}%` }"
          ></div>
        </div>
        <p class="text-gray-400">{{ loadingProgress }}% complete</p>
        <p class="text-sm text-gray-500 mt-2">Preparing your immersive experience...</p>
      </div>
    </div>

    <!-- Main 3D Viewer -->
    <div class="relative w-full h-full">
      <HouseViewer3D
        v-if="house"
        :house-id="house.id"
        :model-url="modelUrl"
        :auto-rotate="false"
        :enable-vr="true"
        @room-selected="onRoomSelected"
        @model-loaded="onModelLoaded"
        @error="onModelError"
        class="w-full h-full"
      />
    </div>

    <!-- Navigation Header -->
    <div class="absolute top-0 left-0 right-0 z-40 bg-gradient-to-b from-black/80 to-transparent p-6">
      <div class="flex items-center justify-between">
        <div class="flex items-center space-x-4">
          <button
            @click="goBack"
            class="p-2 bg-white/10 hover:bg-white/20 rounded-lg backdrop-blur-sm transition-all"
          >
            <svg class="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M10 19l-7-7m0 0l7-7m-7 7h18" />
            </svg>
          </button>
          <div v-if="house">
            <h1 class="text-xl font-bold">{{ house.title }}</h1>
            <p class="text-sm text-gray-300">{{ [house.city, house.state].filter(Boolean).join(', ') }}</p>
          </div>
        </div>

        <div class="flex items-center space-x-3">
          <!-- View Mode Toggle -->
          <div class="flex bg-white/10 rounded-lg p-1 backdrop-blur-sm">
            <button
              v-for="mode in viewModes"
              :key="mode.id"
              @click="currentViewMode = mode.id"
              :class="[
                'px-4 py-2 rounded-md text-sm font-medium transition-all',
                currentViewMode === mode.id 
                  ? 'bg-white/20 text-white' 
                  : 'text-gray-300 hover:text-white hover:bg-white/10'
              ]"
            >
              {{ mode.icon }} {{ mode.label }}
            </button>
          </div>

          <!-- VR Button -->
          <button
            v-if="vrSupported"
            @click="toggleVR"
            :class="[
              'px-4 py-2 rounded-lg backdrop-blur-sm transition-all',
              vrActive 
                ? 'bg-green-500/20 text-green-400 border border-green-400' 
                : 'bg-white/10 hover:bg-white/20 text-white'
            ]"
          >
            🥽 {{ vrActive ? 'Exit VR' : 'Enter VR' }}
          </button>

          <!-- Share Button -->
          <button
            @click="shareExperience"
            class="p-2 bg-white/10 hover:bg-white/20 rounded-lg backdrop-blur-sm transition-all"
          >
            <svg class="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M8.684 13.342C8.886 12.938 9 12.482 9 12c0-.482-.114-.938-.316-1.342m0 2.684a3 3 0 110-2.684m0 2.684l6.632 3.316m-6.632-6l6.632-3.316m0 0a3 3 0 105.367-2.684 3 3 0 00-5.367 2.684zm0 9.316a3 3 0 105.367 2.684 3 3 0 00-5.367-2.684z" />
            </svg>
          </button>
        </div>
      </div>
    </div>

    <!-- Room Information Panel -->
    <div 
      v-if="selectedRoom"
      class="absolute bottom-6 left-6 right-6 lg:left-6 lg:right-auto lg:w-96 z-40"
    >
      <div class="bg-white/10 backdrop-blur-lg rounded-xl p-6 border border-white/20">
        <div class="flex items-start justify-between mb-4">
          <div>
            <h3 class="text-xl font-bold">{{ selectedRoom.name }}</h3>
            <p class="text-gray-300 text-sm">{{ selectedRoom.description }}</p>
          </div>
          <button
            @click="selectedRoom = null"
            class="text-gray-400 hover:text-white"
          >
            <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12" />
            </svg>
          </button>
        </div>

        <div v-if="selectedRoom.area" class="mb-4">
          <div class="text-sm text-gray-400">Area</div>
          <div class="text-lg font-semibold">{{ selectedRoom.area }} sqm</div>
        </div>

        <div v-if="selectedRoom.features && selectedRoom.features.length > 0" class="mb-4">
          <div class="text-sm text-gray-400 mb-2">Features</div>
          <div class="flex flex-wrap gap-2">
            <span
              v-for="feature in selectedRoom.features"
              :key="feature"
              class="px-3 py-1 bg-white/10 rounded-full text-xs"
            >
              {{ feature }}
            </span>
          </div>
        </div>

        <div class="flex gap-3">
          <button
            @click="focusOnRoom"
            class="flex-1 bg-blue-500/20 hover:bg-blue-500/30 text-blue-400 px-4 py-2 rounded-lg transition-all"
          >
            🎯 Focus View
          </button>
          <button
            @click="customizeRoom"
            class="flex-1 bg-purple-500/20 hover:bg-purple-500/30 text-purple-400 px-4 py-2 rounded-lg transition-all"
          >
            🎨 Customize
          </button>
        </div>
      </div>
    </div>

    <!-- Mini Controls -->
    <div class="absolute top-1/2 right-6 -translate-y-1/2 z-40 space-y-3">
      <button
        @click="resetView"
        class="block p-3 bg-white/10 hover:bg-white/20 rounded-lg backdrop-blur-sm transition-all"
        title="Reset View"
      >
        <svg class="w-5 h-5" fill="currentColor" viewBox="0 0 20 20">
          <path fill-rule="evenodd" d="M4 2a1 1 0 011 1v2.101a7.002 7.002 0 0111.601 2.566 1 1 0 11-1.885.666A5.002 5.002 0 005.999 7H9a1 1 0 010 2H4a1 1 0 01-1-1V3a1 1 0 011-1zm.008 9.057a1 1 0 011.276.61A5.002 5.002 0 0014.001 13H11a1 1 0 110-2h5a1 1 0 011 1v5a1 1 0 11-2 0v-2.101a7.002 7.002 0 01-11.601-2.566 1 1 0 01.61-1.276z" clip-rule="evenodd" />
        </svg>
      </button>

      <button
        @click="toggleFullscreen"
        class="block p-3 bg-white/10 hover:bg-white/20 rounded-lg backdrop-blur-sm transition-all"
        title="Fullscreen"
      >
        <svg class="w-5 h-5" fill="currentColor" viewBox="0 0 20 20">
          <path fill-rule="evenodd" d="M3 4a1 1 0 011-1h4a1 1 0 010 2H6.414l2.293 2.293a1 1 0 01-1.414 1.414L5 6.414V8a1 1 0 01-2 0V4zm9 1a1 1 0 010-2h4a1 1 0 011 1v4a1 1 0 01-2 0V6.414l-2.293 2.293a1 1 0 01-1.414-1.414L13.586 5H12zm-9 7a1 1 0 012 0v1.586l2.293-2.293a1 1 0 011.414 1.414L6.414 15H8a1 1 0 010 2H4a1 1 0 01-1-1v-4zm13-1a1 1 0 011 1v4a1 1 0 01-1 1h-4a1 1 0 010-2h1.586l-2.293-2.293a1 1 0 011.414-1.414L15 13.586V12a1 1 0 011-1z" clip-rule="evenodd" />
        </svg>
      </button>

      <button
        @click="takeScreenshot"
        class="block p-3 bg-white/10 hover:bg-white/20 rounded-lg backdrop-blur-sm transition-all"
        title="Screenshot"
      >
        <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M3 9a2 2 0 012-2h.93a2 2 0 001.664-.89l.812-1.22A2 2 0 0110.07 4h3.86a2 2 0 011.664.89l.812 1.22A2 2 0 0018.07 7H19a2 2 0 012 2v9a2 2 0 01-2 2H5a2 2 0 01-2-2V9z" />
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 13a3 3 0 11-6 0 3 3 0 016 0z" />
        </svg>
      </button>
    </div>

    <!-- Performance Monitor (Development) -->
    <div 
      v-if="showPerformanceMonitor && performanceMetrics"
      class="absolute top-20 right-6 z-40 bg-black/80 backdrop-blur-sm rounded-lg p-3 text-xs font-mono"
    >
      <div class="text-green-400">FPS: {{ performanceMetrics.fps }}</div>
      <div class="text-blue-400">Triangles: {{ performanceMetrics.triangles?.toLocaleString() }}</div>
      <div class="text-yellow-400">Draw Calls: {{ performanceMetrics.drawCalls }}</div>
      <div class="text-purple-400">Memory: {{ performanceMetrics.memory?.total }}MB</div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useHouseStore } from '@/stores/house'
import HouseViewer3D from '@/components/ThreeD/HouseViewer3D.vue'
import type { RoomInfo, PerformanceMetrics } from '@/types/3d'

// Router and stores
const route = useRoute()
const router = useRouter()
const houseStore = useHouseStore()

// Reactive state
const loading = ref(true)
const loadingProgress = ref(0)
const selectedRoom = ref<RoomInfo | null>(null)
const currentViewMode = ref<'explore' | 'walkthrough' | 'presentation'>('explore')
const vrSupported = ref(false)
const vrActive = ref(false)
const showPerformanceMonitor = ref(process.env.NODE_ENV === 'development')
const performanceMetrics = ref<PerformanceMetrics | null>(null)

// Computed
const house = computed(() => houseStore.currentHouse)
const modelUrl = computed(() => {
  // In a real app, this would come from the backend
  // For now, we'll use a sample URL or fallback to procedural generation
  return house.value?.modelUrl || ''
})

const viewModes: Array<{ id: 'explore' | 'walkthrough' | 'presentation'; label: string; icon: string }> = [
  { id: 'explore', label: 'Explore', icon: '🔍' },
  { id: 'walkthrough', label: 'Walkthrough', icon: '🚶' },
  { id: 'presentation', label: 'Presentation', icon: '📊' }
]

// Methods
const goBack = () => {
  router.push(`/houses/${house.value?.id || ''}`)
}

const onRoomSelected = (room: RoomInfo) => {
  selectedRoom.value = room
}

const onModelLoaded = (model: any) => {
  loading.value = false
  console.log('3D model loaded successfully', model)
}

const onModelError = (error: string) => {
  loading.value = false
  console.error('Failed to load 3D model:', error)
  // Show fallback or error message
}

const focusOnRoom = () => {
  if (selectedRoom.value) {
    // This would trigger the 3D viewer to focus on the selected room
    console.log('Focusing on room:', selectedRoom.value.name)
  }
}

const customizeRoom = () => {
  if (selectedRoom.value && house.value) {
    router.push(`/houses/${house.value.id}/customize?room=${selectedRoom.value.id}`)
  }
}

const resetView = () => {
  // Reset the 3D camera to default position
  console.log('Resetting 3D view')
}

const toggleFullscreen = () => {
  if (document.fullscreenElement) {
    document.exitFullscreen()
  } else {
    document.documentElement.requestFullscreen()
  }
}

const toggleVR = () => {
  vrActive.value = !vrActive.value
  // This would trigger VR mode in the 3D viewer
  console.log('Toggle VR mode:', vrActive.value)
}

const shareExperience = async () => {
  if (navigator.share && house.value) {
    try {
      await navigator.share({
        title: `3D Tour: ${house.value.title}`,
        text: `Explore this amazing house in 3D: ${house.value.title}`,
        url: window.location.href
      })
    } catch (error) {
      console.log('Error sharing:', error)
    }
  } else {
    // Fallback: copy to clipboard
    navigator.clipboard.writeText(window.location.href)
    // Show toast notification
  }
}

const takeScreenshot = () => {
  // This would capture the current 3D view as an image
  console.log('Taking screenshot of 3D view')
}

// Lifecycle
onMounted(async () => {
  const id = parseInt(route.params.id as string)
  
  // Load house data
  loading.value = true
  await houseStore.fetchHouseById(id)
  
  // Check VR support
  vrSupported.value = 'xr' in navigator

  // Simulate loading progress
  const progressInterval = setInterval(() => {
    loadingProgress.value += Math.random() * 20
    if (loadingProgress.value >= 100) {
      loadingProgress.value = 100
      clearInterval(progressInterval)
    }
  }, 200)
})

// Keyboard shortcuts
onMounted(() => {
  const handleKeyPress = (event: KeyboardEvent) => {
    switch (event.key) {
      case 'Escape':
        if (selectedRoom.value) {
          selectedRoom.value = null
        } else {
          goBack()
        }
        break
      case 'f':
      case 'F':
        if (event.ctrlKey || event.metaKey) {
          event.preventDefault()
          toggleFullscreen()
        }
        break
      case 'r':
      case 'R':
        if (event.ctrlKey || event.metaKey) {
          event.preventDefault()
          resetView()
        }
        break
      case 's':
      case 'S':
        if (event.ctrlKey || event.metaKey) {
          event.preventDefault()
          takeScreenshot()
        }
        break
    }
  }

  window.addEventListener('keydown', handleKeyPress)
  return () => window.removeEventListener('keydown', handleKeyPress)
})
</script>

<style scoped>
.house-3d-tour {
  /* Ensure full height and hide scrollbars */
  height: 100vh;
  overflow: hidden;
}

/* Smooth animations */
.house-3d-tour * {
  transition-property: opacity, transform, background-color, border-color;
  transition-duration: 0.2s;
  transition-timing-function: ease-in-out;
}

/* Custom scrollbar for webkit browsers */
::-webkit-scrollbar {
  width: 4px;
  height: 4px;
}

::-webkit-scrollbar-track {
  background: rgba(255, 255, 255, 0.1);
  border-radius: 2px;
}

::-webkit-scrollbar-thumb {
  background: rgba(255, 255, 255, 0.3);
  border-radius: 2px;
}

::-webkit-scrollbar-thumb:hover {
  background: rgba(255, 255, 255, 0.5);
}
</style>