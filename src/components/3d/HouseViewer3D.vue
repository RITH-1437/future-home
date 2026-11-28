<template>
  <div
    ref="containerRef"
    class="w-full h-full relative bg-gradient-to-br from-blue-50 to-indigo-100 rounded-lg overflow-hidden"
  >
    <!-- Loading State -->
    <div
      v-if="isLoading"
      class="absolute inset-0 flex items-center justify-center bg-white bg-opacity-90 z-10"
    >
      <div class="text-center">
        <div class="animate-spin rounded-full h-12 w-12 border-b-2 border-blue-600 mx-auto mb-4"></div>
        <p class="text-gray-600">Loading 3D Model...</p>
        <div class="w-64 bg-gray-200 rounded-full h-2 mt-2">
          <div
            class="bg-blue-600 h-2 rounded-full transition-all duration-300"
            :style="{ width: `${loadingProgress}%` }"
          ></div>
        </div>
      </div>
    </div>

    <!-- 3D Canvas -->
    <canvas
      ref="canvasRef"
      class="w-full h-full cursor-grab active:cursor-grabbing"
      @mousedown="onMouseDown"
      @mousemove="onMouseMove"
      @mouseup="onMouseUp"
      @wheel="onWheel"
      @touchstart="onTouchStart"
      @touchmove="onTouchMove"
      @touchend="onTouchEnd"
    ></canvas>

    <!-- Controls -->
    <div class="absolute top-4 right-4 flex flex-col space-y-2 z-20">
      <!-- View Mode Toggle -->
      <div class="bg-white rounded-lg shadow-lg p-2">
        <button
          v-for="mode in viewModes"
          :key="mode.id"
          @click="setViewMode(mode.id)"
          :class="[
            'px-3 py-2 rounded text-sm font-medium transition-all duration-200',
            currentViewMode === mode.id
              ? 'bg-blue-600 text-white shadow-md'
              : 'text-gray-600 hover:bg-gray-100'
          ]"
          :title="mode.label"
        >
          <Icon :name="mode.icon" class="w-4 h-4" />
        </button>
      </div>

      <!-- Zoom Controls -->
      <div class="bg-white rounded-lg shadow-lg p-2 flex flex-col space-y-1">
        <button
          @click="zoomIn"
          class="p-2 text-gray-600 hover:bg-gray-100 rounded transition-colors"
          title="Zoom In"
        >
          <Icon name="plus" class="w-4 h-4" />
        </button>
        <button
          @click="zoomOut"
          class="p-2 text-gray-600 hover:bg-gray-100 rounded transition-colors"
          title="Zoom Out"
        >
          <Icon name="minus" class="w-4 h-4" />
        </button>
        <button
          @click="resetView"
          class="p-2 text-gray-600 hover:bg-gray-100 rounded transition-colors"
          title="Reset View"
        >
          <Icon name="refresh" class="w-4 h-4" />
        </button>
      </div>

      <!-- Screenshot -->
      <div class="bg-white rounded-lg shadow-lg p-2">
        <button
          @click="takeScreenshot"
          class="p-2 text-gray-600 hover:bg-gray-100 rounded transition-colors"
          title="Take Screenshot"
        >
          <Icon name="camera" class="w-4 h-4" />
        </button>
      </div>

      <!-- Fullscreen -->
      <div class="bg-white rounded-lg shadow-lg p-2">
        <button
          @click="toggleFullscreen"
          class="p-2 text-gray-600 hover:bg-gray-100 rounded transition-colors"
          title="Toggle Fullscreen"
        >
          <Icon :name="isFullscreen ? 'minimize' : 'maximize'" class="w-4 h-4" />
        </button>
      </div>
    </div>

    <!-- Room Highlights -->
    <div
      v-if="highlightedRooms.length > 0"
      class="absolute bottom-4 left-4 bg-white rounded-lg shadow-lg p-4 max-w-sm"
    >
      <h3 class="font-semibold text-gray-800 mb-2">Room Information</h3>
      <div
        v-for="room in highlightedRooms"
        :key="room.id"
        class="flex justify-between items-center py-1"
      >
        <span class="text-sm text-gray-600">{{ room.name }}</span>
        <span class="text-sm font-medium text-blue-600">{{ room.size }}</span>
      </div>
    </div>

    <!-- Error State -->
    <div
      v-if="error"
      class="absolute inset-0 flex items-center justify-center bg-red-50"
    >
      <div class="text-center p-6">
        <Icon name="exclamation-triangle" class="w-12 h-12 text-red-500 mx-auto mb-4" />
        <h3 class="text-lg font-semibold text-red-800 mb-2">Failed to Load 3D Model</h3>
        <p class="text-red-600 mb-4">{{ error }}</p>
        <button
          @click="retry"
          class="px-4 py-2 bg-red-600 text-white rounded-lg hover:bg-red-700 transition-colors"
        >
          Try Again
        </button>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted, watch, computed } from 'vue'
import { useWindowSize, useFullscreen } from '@vueuse/core'
import * as THREE from 'three'
import { GLTFLoader } from 'three/examples/jsm/loaders/GLTFLoader.js'
import { OrbitControls } from 'three/examples/jsm/controls/OrbitControls.js'
import { EffectComposer } from 'three/examples/jsm/postprocessing/EffectComposer.js'
import { RenderPass } from 'three/examples/jsm/postprocessing/RenderPass.js'
import { OutlinePass } from 'three/examples/jsm/postprocessing/OutlinePass.js'
import Icon from '@/components/ui/Icon.vue'

interface Props {
  modelUrl?: string
  autoRotate?: boolean
  showWireframe?: boolean
  enableShadows?: boolean
  backgroundColor?: string
  cameraPosition?: [number, number, number]
  customizations?: Record<string, any>
  interactive?: boolean
}

interface Room {
  id: string
  name: string
  size: string
  mesh?: THREE.Mesh
}

interface ViewMode {
  id: string
  label: string
  icon: string
  position: [number, number, number]
  target: [number, number, number]
}

const props = withDefaults(defineProps<Props>(), {
  modelUrl: '/models/default-house.glb',
  autoRotate: false,
  showWireframe: false,
  enableShadows: true,
  backgroundColor: '#f8fafc',
  cameraPosition: () => [10, 10, 10],
  interactive: true
})

const emit = defineEmits<{
  modelLoaded: [model: THREE.Group]
  roomHovered: [room: Room | null]
  roomClicked: [room: Room]
  screenshotTaken: [dataUrl: string]
  error: [error: string]
}>()

// Refs
const containerRef = ref<HTMLDivElement>()
const canvasRef = ref<HTMLCanvasElement>()

// 3D Scene Objects
let scene: THREE.Scene
let camera: THREE.PerspectiveCamera
let renderer: THREE.WebGLRenderer
let controls: OrbitControls
let composer: EffectComposer
let outlinePass: OutlinePass
let animationId: number

// State
const isLoading = ref(true)
const loadingProgress = ref(0)
const error = ref('')
const highlightedRooms = ref<Room[]>([])
const currentViewMode = ref('default')
const isDragging = ref(false)
const isFullscreen = ref(false)

// Window size
const { width, height } = useWindowSize()
const { toggle: toggleFullscreen } = useFullscreen(containerRef)

// View modes
const viewModes: ViewMode[] = [
  {
    id: 'default',
    label: 'Default View',
    icon: 'home',
    position: [10, 10, 10],
    target: [0, 0, 0]
  },
  {
    id: 'front',
    label: 'Front View',
    icon: 'eye',
    position: [0, 5, 15],
    target: [0, 2, 0]
  },
  {
    id: 'side',
    label: 'Side View',
    icon: 'view-columns',
    position: [15, 5, 0],
    target: [0, 2, 0]
  },
  {
    id: 'top',
    label: 'Top View',
    icon: 'view-grid',
    position: [0, 20, 0],
    target: [0, 0, 0]
  },
  {
    id: 'interior',
    label: 'Interior View',
    icon: 'building-office',
    position: [0, 2, 5],
    target: [0, 2, 0]
  }
]

// Computed
const canvasSize = computed(() => ({
  width: containerRef.value?.clientWidth || 800,
  height: containerRef.value?.clientHeight || 600
}))

// Methods
const initThreeJS = () => {
  if (!canvasRef.value || !containerRef.value) return

  // Scene
  scene = new THREE.Scene()
  scene.background = new THREE.Color(props.backgroundColor)

  // Camera
  camera = new THREE.PerspectiveCamera(
    75,
    canvasSize.value.width / canvasSize.value.height,
    0.1,
    1000
  )
  camera.position.set(...props.cameraPosition)

  // Renderer
  renderer = new THREE.WebGLRenderer({
    canvas: canvasRef.value,
    antialias: true,
    alpha: true
  })
  renderer.setSize(canvasSize.value.width, canvasSize.value.height)
  renderer.setPixelRatio(Math.min(window.devicePixelRatio, 2))
  renderer.shadowMap.enabled = props.enableShadows
  renderer.shadowMap.type = THREE.PCFSoftShadowMap

  // Controls
  if (props.interactive) {
    controls = new OrbitControls(camera, renderer.domElement)
    controls.enableDamping = true
    controls.dampingFactor = 0.05
    controls.autoRotate = props.autoRotate
    controls.autoRotateSpeed = 0.5
    controls.maxPolarAngle = Math.PI / 2 + 0.1
    controls.minDistance = 5
    controls.maxDistance = 50
  }

  // Post-processing
  composer = new EffectComposer(renderer)
  composer.addPass(new RenderPass(scene, camera))

  outlinePass = new OutlinePass(
    new THREE.Vector2(canvasSize.value.width, canvasSize.value.height),
    scene,
    camera
  )
  outlinePass.edgeStrength = 3
  outlinePass.edgeGlow = 0.5
  outlinePass.edgeThickness = 1
  outlinePass.pulsePeriod = 2
  outlinePass.visibleEdgeColor.set('#3b82f6')
  outlinePass.hiddenEdgeColor.set('#1e40af')
  composer.addPass(outlinePass)

  // Lighting
  setupLighting()

  // Load model
  loadModel()

  // Start animation loop
  animate()
}

const setupLighting = () => {
  // Ambient light
  const ambientLight = new THREE.AmbientLight(0xffffff, 0.4)
  scene.add(ambientLight)

  // Directional light
  const directionalLight = new THREE.DirectionalLight(0xffffff, 0.6)
  directionalLight.position.set(10, 10, 5)
  directionalLight.castShadow = props.enableShadows
  directionalLight.shadow.mapSize.width = 2048
  directionalLight.shadow.mapSize.height = 2048
  scene.add(directionalLight)

  // Point lights for interior
  const pointLight1 = new THREE.PointLight(0xffffff, 0.3, 20)
  pointLight1.position.set(5, 5, 5)
  scene.add(pointLight1)

  const pointLight2 = new THREE.PointLight(0xffffff, 0.3, 20)
  pointLight2.position.set(-5, 5, -5)
  scene.add(pointLight2)
}

const loadModel = () => {
  const loader = new GLTFLoader()
  
  loader.load(
    props.modelUrl,
    (gltf) => {
      const model = gltf.scene
      
      // Configure model
      model.traverse((child) => {
        if (child instanceof THREE.Mesh) {
          child.castShadow = props.enableShadows
          child.receiveShadow = props.enableShadows
          
          if (props.showWireframe) {
            child.material.wireframe = true
          }
          
          // Add interactivity
          if (props.interactive) {
            child.userData.clickable = true
          }
        }
      })
      
      // Center the model
      const box = new THREE.Box3().setFromObject(model)
      const center = box.getCenter(new THREE.Vector3())
      model.position.sub(center)
      
      // Scale appropriately
      const size = box.getSize(new THREE.Vector3())
      const maxSize = Math.max(size.x, size.y, size.z)
      if (maxSize > 10) {
        const scale = 10 / maxSize
        model.scale.setScalar(scale)
      }
      
      scene.add(model)
      
      isLoading.value = false
      emit('modelLoaded', model)
      
      // Apply customizations if any
      if (props.customizations) {
        applyCustomizations(model)
      }
    },
    (progress) => {
      loadingProgress.value = (progress.loaded / progress.total) * 100
    },
    (err) => {
      console.error('Error loading 3D model:', err)
      error.value = 'Failed to load 3D model. Please check the model URL.'
      isLoading.value = false
      emit('error', error.value)
    }
  )
}

const applyCustomizations = (model: THREE.Group) => {
  // Apply customizations based on props
  Object.entries(props.customizations || {}).forEach(([key, value]) => {
    const mesh = model.getObjectByName(key) as THREE.Mesh
    if (mesh && mesh.material) {
      // Apply material changes, colors, etc.
      if (value.color) {
        (mesh.material as THREE.MeshStandardMaterial).color.set(value.color)
      }
      if (value.visible !== undefined) {
        mesh.visible = value.visible
      }
    }
  })
}

const animate = () => {
  animationId = requestAnimationFrame(animate)
  
  if (controls) {
    controls.update()
  }
  
  composer.render()
}

const handleResize = () => {
  if (!camera || !renderer || !composer) return
  
  const width = canvasSize.value.width
  const height = canvasSize.value.height
  
  camera.aspect = width / height
  camera.updateProjectionMatrix()
  
  renderer.setSize(width, height)
  composer.setSize(width, height)
}

const setViewMode = (mode: string) => {
  currentViewMode.value = mode
  const viewMode = viewModes.find(vm => vm.id === mode)
  
  if (viewMode && controls) {
    // Animate camera to new position
    const targetPosition = new THREE.Vector3(...viewMode.position)
    const targetLookAt = new THREE.Vector3(...viewMode.target)
    
    // You could use GSAP for smoother animations here
    camera.position.copy(targetPosition)
    controls.target.copy(targetLookAt)
    controls.update()
  }
}

const zoomIn = () => {
  if (controls) {
    const direction = new THREE.Vector3()
    camera.getWorldDirection(direction)
    camera.position.add(direction.multiplyScalar(1))
    controls.update()
  }
}

const zoomOut = () => {
  if (controls) {
    const direction = new THREE.Vector3()
    camera.getWorldDirection(direction)
    camera.position.add(direction.multiplyScalar(-1))
    controls.update()
  }
}

const resetView = () => {
  if (controls) {
    camera.position.set(...props.cameraPosition)
    controls.target.set(0, 0, 0)
    controls.update()
    currentViewMode.value = 'default'
  }
}

const takeScreenshot = () => {
  if (renderer) {
    renderer.render(scene, camera)
    const dataUrl = renderer.domElement.toDataURL('image/png')
    emit('screenshotTaken', dataUrl)
    
    // Download the screenshot
    const link = document.createElement('a')
    link.download = `future-home-${Date.now()}.png`
    link.href = dataUrl
    link.click()
  }
}

const retry = () => {
  error.value = ''
  isLoading.value = true
  loadingProgress.value = 0
  loadModel()
}

// Mouse/Touch event handlers
const onMouseDown = () => {
  isDragging.value = true
}

const onMouseMove = () => {
  // Handle hover effects, room highlighting, etc.
}

const onMouseUp = () => {
  isDragging.value = false
}

const onWheel = (event: WheelEvent) => {
  if (!props.interactive) {
    event.preventDefault()
  }
}

const onTouchStart = () => {
  isDragging.value = true
}

const onTouchMove = () => {
  // Handle touch interactions
}

const onTouchEnd = () => {
  isDragging.value = false
}

// Lifecycle
onMounted(() => {
  initThreeJS()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  if (animationId) {
    cancelAnimationFrame(animationId)
  }
  
  if (controls) {
    controls.dispose()
  }
  
  if (renderer) {
    renderer.dispose()
  }
  
  window.removeEventListener('resize', handleResize)
})

// Watchers
watch(() => canvasSize.value, handleResize)
watch(() => props.modelUrl, () => {
  if (scene) {
    // Clear previous model
    const previousModel = scene.getObjectByName('house-model')
    if (previousModel) {
      scene.remove(previousModel)
    }
    loadModel()
  }
})

watch(() => props.customizations, (newCustomizations) => {
  if (scene && newCustomizations) {
    const model = scene.getObjectByName('house-model') as THREE.Group
    if (model) {
      applyCustomizations(model)
    }
  }
}, { deep: true })
</script>

<style scoped>
.cursor-grab {
  cursor: grab;
}

.cursor-grabbing {
  cursor: grabbing;
}

/* Loading animation */
@keyframes spin {
  to {
    transform: rotate(360deg);
  }
}

.animate-spin {
  animation: spin 1s linear infinite;
}
</style>