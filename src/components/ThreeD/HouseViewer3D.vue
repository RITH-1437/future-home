<template>
  <div class="house-viewer-3d relative w-full h-full bg-gray-900 rounded-lg overflow-hidden">
    <!-- 3D Canvas Container -->
    <div ref="canvasContainer" class="w-full h-full relative">
      <canvas ref="canvas" class="w-full h-full"></canvas>
    </div>

    <!-- Loading State -->
    <div
      v-if="loading"
      class="absolute inset-0 flex items-center justify-center bg-gray-900 bg-opacity-80"
    >
      <div class="text-center">
        <div class="animate-spin rounded-full h-12 w-12 border-b-2 border-blue-500 mx-auto mb-4"></div>
        <p class="text-white">Loading 3D Model...</p>
        <p class="text-gray-300 text-sm">{{ loadingProgress }}%</p>
      </div>
    </div>

    <!-- Error State -->
    <div
      v-if="error"
      class="absolute inset-0 flex items-center justify-center bg-gray-900 bg-opacity-80"
    >
      <div class="text-center text-red-400">
        <div class="text-4xl mb-4">⚠️</div>
        <p class="text-lg">Failed to load 3D model</p>
        <p class="text-sm text-gray-400">{{ error }}</p>
        <button
          @click="retryLoad"
          class="mt-4 px-4 py-2 bg-blue-600 text-white rounded hover:bg-blue-700"
        >
          Retry
        </button>
      </div>
    </div>

    <!-- Controls Panel -->
    <div class="absolute top-4 right-4 space-y-2">
      <!-- Fullscreen Button -->
      <button
        @click="toggleFullscreen"
        class="p-2 bg-gray-800 bg-opacity-80 text-white rounded-lg hover:bg-opacity-100 transition-all"
        title="Toggle Fullscreen"
      >
        <svg class="w-5 h-5" fill="currentColor" viewBox="0 0 20 20">
          <path
            fill-rule="evenodd"
            d="M3 4a1 1 0 011-1h4a1 1 0 010 2H6.414l2.293 2.293a1 1 0 01-1.414 1.414L5 6.414V8a1 1 0 01-2 0V4zm9 1a1 1 0 010-2h4a1 1 0 011 1v4a1 1 0 01-2 0V6.414l-2.293 2.293a1 1 0 01-1.414-1.414L13.586 5H12zm-9 7a1 1 0 012 0v1.586l2.293-2.293a1 1 0 011.414 1.414L6.414 15H8a1 1 0 010 2H4a1 1 0 01-1-1v-4zm13-1a1 1 0 011 1v4a1 1 0 01-1 1h-4a1 1 0 010-2h1.586l-2.293-2.293a1 1 0 011.414-1.414L15 13.586V12a1 1 0 011-1z"
            clip-rule="evenodd"
          />
        </svg>
      </button>

      <!-- Reset Camera Button -->
      <button
        @click="resetCamera"
        class="p-2 bg-gray-800 bg-opacity-80 text-white rounded-lg hover:bg-opacity-100 transition-all"
        title="Reset Camera"
      >
        <svg class="w-5 h-5" fill="currentColor" viewBox="0 0 20 20">
          <path
            fill-rule="evenodd"
            d="M4 2a1 1 0 011 1v2.101a7.002 7.002 0 0111.601 2.566 1 1 0 11-1.885.666A5.002 5.002 0 005.999 7H9a1 1 0 010 2H4a1 1 0 01-1-1V3a1 1 0 011-1zm.008 9.057a1 1 0 011.276.61A5.002 5.002 0 0014.001 13H11a1 1 0 110-2h5a1 1 0 011 1v5a1 1 0 11-2 0v-2.101a7.002 7.002 0 01-11.601-2.566 1 1 0 01.61-1.276z"
            clip-rule="evenodd"
          />
        </svg>
      </button>

      <!-- VR Mode Button (if supported) -->
      <button
        v-if="vrSupported"
        @click="toggleVR"
        class="p-2 bg-gray-800 bg-opacity-80 text-white rounded-lg hover:bg-opacity-100 transition-all"
        :class="{ 'bg-green-600': vrActive }"
        title="Toggle VR Mode"
      >
        <svg class="w-5 h-5" fill="currentColor" viewBox="0 0 20 20">
          <path d="M2 6a2 2 0 012-2h5l2 2h5a2 2 0 012 2v6a2 2 0 01-2 2H4a2 2 0 01-2-2V6z" />
        </svg>
      </button>
    </div>

    <!-- Info Panel -->
    <div class="absolute bottom-4 left-4 bg-gray-800 bg-opacity-80 text-white p-3 rounded-lg max-w-xs">
      <h4 class="font-semibold mb-2">3D House Tour</h4>
      <div class="text-sm space-y-1">
        <p><span class="text-gray-300">Controls:</span></p>
        <p>• Left click + drag: Rotate view</p>
        <p>• Right click + drag: Pan view</p>
        <p>• Scroll: Zoom in/out</p>
        <p v-if="vrSupported">• VR: Immersive viewing</p>
      </div>
      <div v-if="currentRoom" class="mt-2 pt-2 border-t border-gray-600">
        <p class="text-blue-400 font-medium">{{ currentRoom.name }}</p>
        <p class="text-xs text-gray-300">{{ currentRoom.description }}</p>
      </div>
    </div>

    <!-- Room Hotspots -->
    <div
      v-for="hotspot in visibleHotspots"
      :key="hotspot.id"
      :style="{
        left: hotspot.screenPosition.x + 'px',
        top: hotspot.screenPosition.y + 'px'
      }"
      class="absolute w-6 h-6 -translate-x-3 -translate-y-3 pointer-events-auto cursor-pointer"
      @click="selectRoom(hotspot.room)"
    >
      <div
        class="w-full h-full bg-blue-500 rounded-full animate-pulse shadow-lg border-2 border-white"
        :class="{ 'bg-green-500': hotspot.room === currentRoom }"
      ></div>
      <div
        class="absolute top-8 left-1/2 -translate-x-1/2 bg-gray-900 text-white px-2 py-1 rounded text-xs whitespace-nowrap opacity-0 group-hover:opacity-100 transition-opacity"
      >
        {{ hotspot.room.name }}
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted, watch, computed, nextTick } from 'vue'
import * as THREE from 'three'
// Import loaders and controls from Three.js examples
import { GLTFLoader } from 'three/examples/jsm/loaders/GLTFLoader.js'
import { OrbitControls } from 'three/examples/jsm/controls/OrbitControls.js'
import { ProceduralHouseGenerator, type HouseConfig } from '@/utils/ProceduralHouseGenerator'

// Room information interface
interface RoomInfo {
  id: string
  name: string
  description: string
  position: THREE.Vector3
  area?: number
  features?: string[]
}

// Props
interface Props {
  modelUrl?: string
  houseId?: number
  autoRotate?: boolean
  enableVR?: boolean
}

const props = withDefaults(defineProps<Props>(), {
  modelUrl: '',
  autoRotate: true,
  enableVR: true
})

// Emits
const emit = defineEmits<{
  roomSelected: [room: RoomInfo]
  modelLoaded: [model: THREE.Group]
  error: [error: string]
}>()

// Room information interface
interface RoomInfo {
  id: string
  name: string
  description: string
  position: THREE.Vector3
  area?: number
  features?: string[]
}

interface Hotspot {
  id: string
  room: RoomInfo
  position: THREE.Vector3
  screenPosition: { x: number; y: number }
  visible: boolean
}

// Reactive state
const canvasContainer = ref<HTMLDivElement>()
const canvas = ref<HTMLCanvasElement>()
const loading = ref(false)
const loadingProgress = ref(0)
const error = ref('')
const vrSupported = ref(false)
const vrActive = ref(false)
const currentRoom = ref<RoomInfo | null>(null)
const visibleHotspots = ref<Hotspot[]>([])

// Three.js objects
let scene: THREE.Scene
let camera: THREE.PerspectiveCamera
let renderer: THREE.WebGLRenderer
let controls: OrbitControls
let model: THREE.Group | null = null
let houseGenerator: ProceduralHouseGenerator | null = null
let animationId: number

// Sample room data (in a real app, this would come from the backend)
const roomData: RoomInfo[] = [
  {
    id: 'living-room',
    name: 'Living Room',
    description: 'Spacious living area with modern amenities',
    position: new THREE.Vector3(0, 0, 0),
    area: 450,
    features: ['Fireplace', 'Large Windows', 'Hardwood Floors']
  },
  {
    id: 'kitchen',
    name: 'Kitchen',
    description: 'Modern kitchen with premium appliances',
    position: new THREE.Vector3(10, 0, 5),
    area: 200,
    features: ['Island', 'Granite Countertops', 'Stainless Steel Appliances']
  },
  {
    id: 'master-bedroom',
    name: 'Master Bedroom',
    description: 'Luxurious master suite with en-suite bathroom',
    position: new THREE.Vector3(-8, 0, -5),
    area: 320,
    features: ['Walk-in Closet', 'En-suite Bathroom', 'Balcony Access']
  },
  {
    id: 'bathroom',
    name: 'Main Bathroom',
    description: 'Full bathroom with modern fixtures',
    position: new THREE.Vector3(5, 0, -8),
    area: 80,
    features: ['Double Vanity', 'Shower/Tub Combo', 'Skylight']
  }
]

// Initialize Three.js scene
const initThreeJS = () => {
  if (!canvas.value || !canvasContainer.value) return

  // Scene setup
  scene = new THREE.Scene()
  scene.background = new THREE.Color(0x87CEEB) // Sky blue

  // Camera setup
  camera = new THREE.PerspectiveCamera(
    75,
    canvasContainer.value.clientWidth / canvasContainer.value.clientHeight,
    0.1,
    1000
  )
  camera.position.set(15, 10, 15)

  // Renderer setup
  renderer = new THREE.WebGLRenderer({
    canvas: canvas.value,
    antialias: true,
    alpha: true
  })
  renderer.setSize(canvasContainer.value.clientWidth, canvasContainer.value.clientHeight)
  renderer.shadowMap.enabled = true
  renderer.shadowMap.type = THREE.PCFSoftShadowMap
  renderer.outputColorSpace = THREE.SRGBColorSpace
  renderer.toneMapping = THREE.ACESFilmicToneMapping
  renderer.toneMappingExposure = 1.2

  // VR support
  if (props.enableVR) {
    renderer.xr.enabled = true
    vrSupported.value = 'xr' in navigator
  }

  // Controls setup
  controls = new OrbitControls(camera, renderer.domElement)
  controls.enableDamping = true
  controls.dampingFactor = 0.05
  controls.autoRotate = props.autoRotate
  controls.autoRotateSpeed = 1.0
  controls.maxPolarAngle = Math.PI / 2 - 0.1 // Prevent going below ground
  controls.minDistance = 5
  controls.maxDistance = 50

  // Lighting setup
  setupLighting()

  // Load default house model or create sample house
  if (props.modelUrl) {
    loadModel(props.modelUrl)
  } else {
    createProceduralHouse()
  }

  // Setup hotspots
  setupHotspots()

  // Start render loop
  animate()
}

// Setup lighting
const setupLighting = () => {
  // Ambient light
  const ambientLight = new THREE.AmbientLight(0x404040, 0.6)
  scene.add(ambientLight)

  // Directional light (sun)
  const directionalLight = new THREE.DirectionalLight(0xffffff, 1)
  directionalLight.position.set(50, 50, 50)
  directionalLight.castShadow = true
  directionalLight.shadow.mapSize.width = 2048
  directionalLight.shadow.mapSize.height = 2048
  directionalLight.shadow.camera.near = 0.5
  directionalLight.shadow.camera.far = 500
  directionalLight.shadow.camera.left = -50
  directionalLight.shadow.camera.right = 50
  directionalLight.shadow.camera.top = 50
  directionalLight.shadow.camera.bottom = -50
  scene.add(directionalLight)

  // Point lights for interior
  const pointLight1 = new THREE.PointLight(0xffffff, 0.8, 30)
  pointLight1.position.set(0, 8, 0)
  scene.add(pointLight1)

  const pointLight2 = new THREE.PointLight(0xffffff, 0.6, 25)
  pointLight2.position.set(10, 8, 5)
  scene.add(pointLight2)
}

// Load 3D model
const loadModel = async (url: string) => {
  loading.value = true
  loadingProgress.value = 0
  error.value = ''

  try {
    const loader = new GLTFLoader()
    
    const gltf = await new Promise<any>((resolve, reject) => {
      loader.load(
        url,
        resolve,
        (progress) => {
          loadingProgress.value = Math.round((progress.loaded / progress.total) * 100)
        },
        reject
      )
    })

    model = gltf.scene
    model.traverse((child) => {
      if (child instanceof THREE.Mesh) {
        child.castShadow = true
        child.receiveShadow = true
      }
    })

    if (model) {
      // Scale and position the model
      const box = new THREE.Box3().setFromObject(model)
      const size = box.getSize(new THREE.Vector3())
      const maxDim = Math.max(size.x, size.y, size.z)
      const scale = 20 / maxDim
      model.scale.setScalar(scale)

      // Center the model
      const center = box.getCenter(new THREE.Vector3())
      model.position.sub(center.multiplyScalar(scale))

      scene.add(model)
      emit('modelLoaded', model)
    }

  } catch (err) {
    console.error('Failed to load 3D model:', err)
    error.value = err instanceof Error ? err.message : 'Unknown error'
    emit('error', error.value)
    // Fallback to procedural house
    createProceduralHouse()
  } finally {
    loading.value = false
  }
}

// Create a procedural house using the generator
const createProceduralHouse = () => {
  loading.value = true
  
  try {
    // Initialize the procedural house generator
    houseGenerator = new ProceduralHouseGenerator(scene)
    
    // Configure the house based on houseId or use defaults
    const houseConfig: HouseConfig = {
      width: 16,
      depth: 12,
      height: 6,
      floors: 1,
      roofType: 'gabled',
      style: 'modern'
    }
    
    // Generate the procedural house
    model = houseGenerator.generateHouse(houseConfig)
    scene.add(model)
    
    loading.value = false
    emit('modelLoaded', model)
    
  } catch (error) {
    console.error('Failed to create procedural house:', error)
    loading.value = false
    
    // Final fallback to simple house
    createSampleHouse()
  }
}

// Create a sample house when no model is available (fallback)
const createSampleHouse = () => {
  loading.value = true
  
  // House group
  const house = new THREE.Group()

  // Ground
  const groundGeometry = new THREE.PlaneGeometry(30, 30)
  const groundMaterial = new THREE.MeshLambertMaterial({ color: 0x90EE90 })
  const ground = new THREE.Mesh(groundGeometry, groundMaterial)
  ground.rotation.x = -Math.PI / 2
  ground.receiveShadow = true
  scene.add(ground)

  // Main house structure
  const houseGeometry = new THREE.BoxGeometry(16, 6, 12)
  const houseMaterial = new THREE.MeshLambertMaterial({ color: 0xD2B48C })
  const houseMain = new THREE.Mesh(houseGeometry, houseMaterial)
  houseMain.position.set(0, 3, 0)
  houseMain.castShadow = true
  houseMain.receiveShadow = true
  house.add(houseMain)

  // Roof
  const roofGeometry = new THREE.ConeGeometry(12, 4, 4)
  const roofMaterial = new THREE.MeshLambertMaterial({ color: 0x8B4513 })
  const roof = new THREE.Mesh(roofGeometry, roofMaterial)
  roof.position.set(0, 8, 0)
  roof.rotation.y = Math.PI / 4
  roof.castShadow = true
  house.add(roof)

  // Windows
  const windowGeometry = new THREE.PlaneGeometry(2, 2)
  const windowMaterial = new THREE.MeshLambertMaterial({ 
    color: 0x87CEEB, 
    transparent: true, 
    opacity: 0.7 
  })

  // Front windows
  const window1 = new THREE.Mesh(windowGeometry, windowMaterial)
  window1.position.set(-4, 4, 6.1)
  house.add(window1)

  const window2 = new THREE.Mesh(windowGeometry, windowMaterial)
  window2.position.set(4, 4, 6.1)
  house.add(window2)

  // Side windows
  const window3 = new THREE.Mesh(windowGeometry, windowMaterial)
  window3.position.set(8.1, 4, 2)
  window3.rotation.y = Math.PI / 2
  house.add(window3)

  const window4 = new THREE.Mesh(windowGeometry, windowMaterial)
  window4.position.set(-8.1, 4, -2)
  window4.rotation.y = Math.PI / 2
  house.add(window4)

  // Door
  const doorGeometry = new THREE.PlaneGeometry(1.5, 3)
  const doorMaterial = new THREE.MeshLambertMaterial({ color: 0x8B4513 })
  const door = new THREE.Mesh(doorGeometry, doorMaterial)
  door.position.set(0, 1.5, 6.1)
  house.add(door)

  // Interior rooms (simplified)
  createRoomDividers(house)

  model = house
  scene.add(house)
  loading.value = false
  emit('modelLoaded', house)
}

// Create room dividers for the sample house
const createRoomDividers = (house: THREE.Group) => {
  const wallMaterial = new THREE.MeshLambertMaterial({ 
    color: 0xF5F5DC, 
    transparent: true, 
    opacity: 0.8 
  })

  // Vertical wall (separating living room and kitchen)
  const wall1Geometry = new THREE.PlaneGeometry(0.2, 6)
  const wall1 = new THREE.Mesh(wall1Geometry, wallMaterial)
  wall1.position.set(6, 3, 2)
  wall1.rotation.y = Math.PI / 2
  house.add(wall1)

  // Horizontal wall (separating bedrooms)
  const wall2Geometry = new THREE.PlaneGeometry(16, 0.2)
  const wall2 = new THREE.Mesh(wall2Geometry, wallMaterial)
  wall2.position.set(0, 3, -2)
  house.add(wall2)
}

// Setup interactive hotspots
const setupHotspots = () => {
  visibleHotspots.value = roomData.map(room => ({
    id: room.id,
    room,
    position: room.position.clone(),
    screenPosition: { x: 0, y: 0 },
    visible: true
  }))
}

// Update hotspot screen positions
const updateHotspots = () => {
  if (!camera || !renderer) return

  visibleHotspots.value.forEach(hotspot => {
    // Convert 3D position to screen coordinates
    const vector = hotspot.position.clone()
    vector.project(camera)

    const x = (vector.x * 0.5 + 0.5) * renderer.domElement.clientWidth
    const y = (vector.y * -0.5 + 0.5) * renderer.domElement.clientHeight

    hotspot.screenPosition = { x, y }
    hotspot.visible = vector.z < 1 // Only show if in front of camera
  })
}

// Animation loop
const animate = () => {
  animationId = requestAnimationFrame(animate)
  
  if (controls) {
    controls.update()
  }
  
  updateHotspots()
  
  if (renderer && scene && camera) {
    renderer.render(scene, camera)
  }
}

// Handle window resize
const handleResize = () => {
  if (!camera || !renderer || !canvasContainer.value) return

  camera.aspect = canvasContainer.value.clientWidth / canvasContainer.value.clientHeight
  camera.updateProjectionMatrix()
  renderer.setSize(canvasContainer.value.clientWidth, canvasContainer.value.clientHeight)
}

// Control methods
const resetCamera = () => {
  if (!controls) return
  
  camera.position.set(15, 10, 15)
  controls.target.set(0, 0, 0)
  controls.update()
}

const toggleFullscreen = () => {
  if (!canvasContainer.value) return

  if (document.fullscreenElement) {
    document.exitFullscreen()
  } else {
    canvasContainer.value.requestFullscreen()
  }
}

const toggleVR = () => {
  if (!vrSupported.value || !renderer) return

  if (vrActive.value) {
    renderer.xr.getSession()?.end()
  } else {
    // Add VR button (this would typically be handled by VRButton.createButton)
    navigator.xr?.requestSession('immersive-vr').then((session) => {
      renderer.xr.setSession(session)
      vrActive.value = true
      
      session.addEventListener('end', () => {
        vrActive.value = false
      })
    })
  }
}

const retryLoad = () => {
  error.value = ''
  if (props.modelUrl) {
    loadModel(props.modelUrl)
  } else {
    createProceduralHouse()
  }
}

const selectRoom = (room: RoomInfo) => {
  currentRoom.value = room
  emit('roomSelected', room)
  
  // Animate camera to room
  if (controls) {
    controls.target.copy(room.position)
    controls.update()
  }
}

// Lifecycle
onMounted(async () => {
  await nextTick()
  initThreeJS()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  if (animationId) {
    cancelAnimationFrame(animationId)
  }
  if (houseGenerator) {
    houseGenerator.dispose()
  }
  if (renderer) {
    renderer.dispose()
  }
})

// Watch for model URL changes
watch(() => props.modelUrl, (newUrl) => {
  if (newUrl && scene) {
    loadModel(newUrl)
  }
})

// Computed properties
const isFullscreen = computed(() => {
  return document.fullscreenElement === canvasContainer.value
})
</script>

<style scoped>
.house-viewer-3d {
  min-height: 400px;
}

.group:hover .group-hover\:opacity-100 {
  opacity: 1;
}
</style>