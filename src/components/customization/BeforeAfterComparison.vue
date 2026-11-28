<template>
  <div class="comparison-view" :class="{ active: isActive }">
    <div class="comparison-header">
      <h3>Before & After Comparison</h3>
      <div class="comparison-controls">
        <button 
          class="btn btn-secondary"
          @click="captureSnapshot"
          :disabled="!hasChanges"
          title="Capture current state"
        >
          <i class="fas fa-camera"></i> Capture
        </button>
        <button 
          class="btn btn-secondary"
          @click="toggleSplitMode"
          :class="{ active: splitMode }"
          title="Toggle split view mode"
        >
          <i class="fas fa-columns"></i> Split View
        </button>
        <button 
          class="btn btn-secondary"
          @click="exportComparison"
          :disabled="!beforeSnapshot || !afterSnapshot"
          title="Export comparison images"
        >
          <i class="fas fa-download"></i> Export
        </button>
        <button 
          class="btn btn-outline-secondary"
          @click="resetComparison"
          title="Reset comparison"
        >
          <i class="fas fa-refresh"></i> Reset
        </button>
      </div>
    </div>

    <!-- Comparison Mode Selector -->
    <div class="comparison-modes">
      <div class="mode-tabs">
        <button 
          v-for="mode in comparisonModes"
          :key="mode.id"
          class="mode-tab"
          :class="{ active: currentMode === mode.id }"
          @click="setComparisonMode(mode.id as 'slider' | 'sidebyside' | 'animated')"
        >
          <i :class="mode.icon"></i>
          {{ mode.name }}
        </button>
      </div>
    </div>

    <!-- Split View Mode -->
    <div v-if="splitMode" class="split-comparison">
      <div class="split-container" ref="splitContainer">
        <div class="split-panel before-panel">
          <div class="panel-header">
            <h4>Before</h4>
            <div class="panel-info">
              <span v-if="beforeSnapshot">{{ formatDate(beforeSnapshot.timestamp) }}</span>
              <span class="cost-info">${{ beforeCost.toLocaleString() }}</span>
            </div>
          </div>
          <div class="panel-content">
            <div v-if="beforeSnapshot" class="snapshot-view">
              <img 
                :src="beforeSnapshot.imageUrl"
                alt="Before snapshot"
                @load="onImageLoad"
              />
              <div class="snapshot-overlay">
                <div class="snapshot-stats">
                  <div class="stat-item">
                    <span>Materials:</span>
                    <span>{{ beforeSnapshot.stats?.materialsCount || 0 }}</span>
                  </div>
                  <div class="stat-item">
                    <span>Furniture:</span>
                    <span>{{ beforeSnapshot.stats?.furnitureCount || 0 }}</span>
                  </div>
                  <div class="stat-item">
                    <span>Lights:</span>
                    <span>{{ beforeSnapshot.stats?.lightsCount || 0 }}</span>
                  </div>
                </div>
              </div>
            </div>
            <div v-else class="empty-snapshot">
              <i class="fas fa-image"></i>
              <p>No before snapshot captured</p>
              <button class="btn btn-primary" @click="captureBeforeSnapshot">
                Capture Before State
              </button>
            </div>
          </div>
        </div>

        <div class="split-divider" @mousedown="startDrag" ref="divider">
          <div class="divider-handle">
            <i class="fas fa-grip-lines-vertical"></i>
          </div>
        </div>

        <div class="split-panel after-panel">
          <div class="panel-header">
            <h4>After</h4>
            <div class="panel-info">
              <span v-if="afterSnapshot">{{ formatDate(afterSnapshot.timestamp) }}</span>
              <span class="cost-info">${{ afterCost.toLocaleString() }}</span>
            </div>
          </div>
          <div class="panel-content">
            <div v-if="afterSnapshot" class="snapshot-view">
              <img 
                :src="afterSnapshot.imageUrl"
                alt="After snapshot"
                @load="onImageLoad"
              />
              <div class="snapshot-overlay">
                <div class="snapshot-stats">
                  <div class="stat-item">
                    <span>Materials:</span>
                    <span>{{ afterSnapshot.stats?.materialsCount || 0 }}</span>
                  </div>
                  <div class="stat-item">
                    <span>Furniture:</span>
                    <span>{{ afterSnapshot.stats?.furnitureCount || 0 }}</span>
                  </div>
                  <div class="stat-item">
                    <span>Lights:</span>
                    <span>{{ afterSnapshot.stats?.lightsCount || 0 }}</span>
                  </div>
                </div>
              </div>
            </div>
            <div v-else class="empty-snapshot">
              <i class="fas fa-image"></i>
              <p>No after snapshot captured</p>
              <button class="btn btn-primary" @click="captureAfterSnapshot">
                Capture After State
              </button>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- Slider Comparison Mode -->
    <div v-else-if="currentMode === 'slider'" class="slider-comparison">
      <div class="slider-container" ref="sliderContainer">
        <div class="comparison-image before-image">
          <img 
            v-if="beforeSnapshot"
            :src="beforeSnapshot.imageUrl"
            alt="Before"
          />
          <div v-else class="placeholder-image">
            <i class="fas fa-image"></i>
            <p>Before Image</p>
          </div>
        </div>
        
        <div class="comparison-image after-image" :style="{ clipPath: sliderClipPath }">
          <img 
            v-if="afterSnapshot"
            :src="afterSnapshot.imageUrl"
            alt="After"
          />
          <div v-else class="placeholder-image">
            <i class="fas fa-image"></i>
            <p>After Image</p>
          </div>
        </div>
        
        <div class="slider-control" :style="{ left: sliderPosition + '%' }" @mousedown="startSliderDrag">
          <div class="slider-handle">
            <i class="fas fa-arrows-alt-h"></i>
          </div>
          <div class="slider-line"></div>
        </div>
      </div>
      
      <div class="slider-labels">
        <span class="label-before">Before</span>
        <span class="label-after">After</span>
      </div>
    </div>

    <!-- Side by Side Mode -->
    <div v-else-if="currentMode === 'sidebyside'" class="sidebyside-comparison">
      <div class="comparison-grid">
        <div class="comparison-item">
          <div class="item-header">
            <h4>Before</h4>
            <span class="cost-badge">${{ beforeCost.toLocaleString() }}</span>
          </div>
          <div class="image-container">
            <img 
              v-if="beforeSnapshot"
              :src="beforeSnapshot.imageUrl"
              alt="Before snapshot"
            />
            <div v-else class="placeholder">
              <i class="fas fa-image"></i>
              <p>Before State</p>
            </div>
          </div>
        </div>
        
        <div class="comparison-item">
          <div class="item-header">
            <h4>After</h4>
            <span class="cost-badge">${{ afterCost.toLocaleString() }}</span>
          </div>
          <div class="image-container">
            <img 
              v-if="afterSnapshot"
              :src="afterSnapshot.imageUrl"
              alt="After snapshot"
            />
            <div v-else class="placeholder">
              <i class="fas fa-image"></i>
              <p>After State</p>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- Animated Transition Mode -->
    <div v-else-if="currentMode === 'animated'" class="animated-comparison">
      <div class="animation-container">
        <div class="animated-image" :class="{ transitioning: isTransitioning }">
          <img 
            v-if="currentAnimationImage"
            :src="currentAnimationImage"
            alt="Transition"
            :key="animationKey"
          />
        </div>
        
        <div class="animation-controls">
          <button 
            class="btn btn-primary"
            @click="playTransition"
            :disabled="!beforeSnapshot || !afterSnapshot"
          >
            <i class="fas fa-play"></i> Play Transition
          </button>
          <div class="transition-progress">
            <div class="progress-bar" :style="{ width: transitionProgress + '%' }"></div>
          </div>
        </div>
      </div>
    </div>

    <!-- Comparison Statistics -->
    <div v-if="beforeSnapshot && afterSnapshot" class="comparison-stats">
      <div class="stats-header">
        <h4>Comparison Analysis</h4>
      </div>
      
      <div class="stats-grid">
        <div class="stat-card">
          <div class="stat-icon">
            <i class="fas fa-dollar-sign"></i>
          </div>
          <div class="stat-content">
            <div class="stat-title">Cost Difference</div>
            <div class="stat-value" :class="costDifference >= 0 ? 'positive' : 'negative'">
              {{ costDifference >= 0 ? '+' : '' }}${{ Math.abs(costDifference).toLocaleString() }}
            </div>
          </div>
        </div>
        
        <div class="stat-card">
          <div class="stat-icon">
            <i class="fas fa-palette"></i>
          </div>
          <div class="stat-content">
            <div class="stat-title">Materials Changed</div>
            <div class="stat-value">{{ materialsChanged }}</div>
          </div>
        </div>
        
        <div class="stat-card">
          <div class="stat-icon">
            <i class="fas fa-couch"></i>
          </div>
          <div class="stat-content">
            <div class="stat-title">Furniture Items</div>
            <div class="stat-value">{{ furnitureChanged }}</div>
          </div>
        </div>
        
        <div class="stat-card">
          <div class="stat-icon">
            <i class="fas fa-lightbulb"></i>
          </div>
          <div class="stat-content">
            <div class="stat-title">Lighting Changes</div>
            <div class="stat-value">{{ lightingChanged }}</div>
          </div>
        </div>
      </div>
    </div>

    <!-- Change Summary -->
    <div v-if="changeSummary.length > 0" class="change-summary">
      <h4>Summary of Changes</h4>
      <div class="changes-list">
        <div 
          v-for="change in changeSummary"
          :key="change.id"
          class="change-item"
          :class="change.type"
        >
          <div class="change-icon">
            <i :class="getChangeIcon(change.type)"></i>
          </div>
          <div class="change-content">
            <div class="change-title">{{ change.title }}</div>
            <div class="change-description">{{ change.description }}</div>
          </div>
          <div class="change-cost" v-if="change.costImpact !== 0">
            {{ change.costImpact > 0 ? '+' : '' }}${{ Math.abs(change.costImpact).toLocaleString() }}
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted } from 'vue'
import type { ComparisonSnapshot, ChangeItem } from '@/types/3d'

interface Props {
  isActive: boolean
  hasChanges: boolean
  currentCost: number
  customizationData?: any
}

interface Emits {
  (e: 'captureSnapshot', type: 'before' | 'after'): Promise<ComparisonSnapshot>
  (e: 'exportComparison', snapshots: { before: ComparisonSnapshot, after: ComparisonSnapshot }): void
}

const props = withDefaults(defineProps<Props>(), {
  hasChanges: false,
  currentCost: 0
})

const emit = defineEmits<Emits>()

// Reactive state
const beforeSnapshot = ref<ComparisonSnapshot | null>(null)
const afterSnapshot = ref<ComparisonSnapshot | null>(null)
const splitMode = ref(false)
const currentMode = ref<'slider' | 'sidebyside' | 'animated'>('sidebyside')

const sliderPosition = ref(50)
const sliderClipPath = computed(() => `inset(0 ${100 - sliderPosition.value}% 0 0)`)

const isTransitioning = ref(false)
const transitionProgress = ref(0)
const animationKey = ref(0)

const splitContainer = ref<HTMLElement>()
const sliderContainer = ref<HTMLElement>()
const divider = ref<HTMLElement>()

const isDragging = ref(false)
const isSliderDragging = ref(false)

// Computed properties
const comparisonModes = computed(() => [
  { id: 'sidebyside', name: 'Side by Side', icon: 'fas fa-columns' },
  { id: 'slider', name: 'Slider', icon: 'fas fa-sliders-h' },
  { id: 'animated', name: 'Animated', icon: 'fas fa-play-circle' }
])

const beforeCost = computed(() => beforeSnapshot.value?.cost || 0)
const afterCost = computed(() => afterSnapshot.value?.cost || props.currentCost)

const costDifference = computed(() => afterCost.value - beforeCost.value)

const materialsChanged = computed(() => {
  if (!beforeSnapshot.value || !afterSnapshot.value) return 0
  const before = beforeSnapshot.value.stats?.materialsCount || 0
  const after = afterSnapshot.value.stats?.materialsCount || 0
  return Math.abs(after - before)
})

const furnitureChanged = computed(() => {
  if (!beforeSnapshot.value || !afterSnapshot.value) return 0
  const before = beforeSnapshot.value.stats?.furnitureCount || 0
  const after = afterSnapshot.value.stats?.furnitureCount || 0
  return Math.abs(after - before)
})

const lightingChanged = computed(() => {
  if (!beforeSnapshot.value || !afterSnapshot.value) return 0
  const before = beforeSnapshot.value.stats?.lightsCount || 0
  const after = afterSnapshot.value.stats?.lightsCount || 0
  return Math.abs(after - before)
})

const currentAnimationImage = computed(() => {
  if (isTransitioning.value) {
    return transitionProgress.value < 50 ? beforeSnapshot.value?.imageUrl : afterSnapshot.value?.imageUrl
  }
  return beforeSnapshot.value?.imageUrl || afterSnapshot.value?.imageUrl
})

const changeSummary = computed(() => {
  // Generate summary of changes between before and after
  const changes: ChangeItem[] = []
  
  if (beforeSnapshot.value && afterSnapshot.value) {
    if (costDifference.value !== 0) {
      changes.push({
        id: 'cost',
        type: costDifference.value > 0 ? 'addition' : 'removal',
        title: 'Budget Impact',
        description: `Total cost ${costDifference.value > 0 ? 'increased' : 'decreased'} by $${Math.abs(costDifference.value).toLocaleString()}`,
        costImpact: costDifference.value
      })
    }
    
    if (materialsChanged.value > 0) {
      changes.push({
        id: 'materials',
        type: 'modification',
        title: 'Material Changes',
        description: `${materialsChanged.value} materials were modified`,
        costImpact: 0
      })
    }
    
    if (furnitureChanged.value > 0) {
      changes.push({
        id: 'furniture',
        type: 'modification',
        title: 'Furniture Updates',
        description: `${furnitureChanged.value} furniture items were changed`,
        costImpact: 0
      })
    }
  }
  
  return changes
})

// Methods
const captureSnapshot = async () => {
  if (!beforeSnapshot.value) {
    await captureBeforeSnapshot()
  } else {
    await captureAfterSnapshot()
  }
}

const captureBeforeSnapshot = async () => {
  try {
    const snapshot = await emit('captureSnapshot', 'before')
    beforeSnapshot.value = snapshot
  } catch (error) {
    console.error('Failed to capture before snapshot:', error)
  }
}

const captureAfterSnapshot = async () => {
  try {
    const snapshot = await emit('captureSnapshot', 'after')
    afterSnapshot.value = snapshot
  } catch (error) {
    console.error('Failed to capture after snapshot:', error)
  }
}

const toggleSplitMode = () => {
  splitMode.value = !splitMode.value
}

const setComparisonMode = (mode: 'slider' | 'sidebyside' | 'animated') => {
  currentMode.value = mode
  splitMode.value = false
}

const exportComparison = () => {
  if (beforeSnapshot.value && afterSnapshot.value) {
    emit('exportComparison', {
      before: beforeSnapshot.value,
      after: afterSnapshot.value
    })
  }
}

const resetComparison = () => {
  if (confirm('Reset comparison? This will clear all captured snapshots.')) {
    beforeSnapshot.value = null
    afterSnapshot.value = null
    sliderPosition.value = 50
    transitionProgress.value = 0
    isTransitioning.value = false
  }
}

const formatDate = (timestamp: number): string => {
  return new Date(timestamp).toLocaleString()
}

const getChangeIcon = (type: string): string => {
  const iconMap: Record<string, string> = {
    addition: 'fas fa-plus-circle',
    removal: 'fas fa-minus-circle',
    modification: 'fas fa-edit'
  }
  return iconMap[type] || 'fas fa-cog'
}

const onImageLoad = () => {
  // Handle image loading
}

// Drag functionality for split view
const startDrag = (event: MouseEvent) => {
  isDragging.value = true
  event.preventDefault()
}

const handleMouseMove = (event: MouseEvent) => {
  if (isDragging.value && splitContainer.value) {
    const rect = splitContainer.value.getBoundingClientRect()
    const x = event.clientX - rect.left
    const percentage = (x / rect.width) * 100
    const beforePanel = splitContainer.value.querySelector('.before-panel') as HTMLElement
    const afterPanel = splitContainer.value.querySelector('.after-panel') as HTMLElement
    
    if (beforePanel && afterPanel) {
      beforePanel.style.width = `${Math.max(20, Math.min(80, percentage))}%`
      afterPanel.style.width = `${Math.max(20, Math.min(80, 100 - percentage))}%`
    }
  }
  
  if (isSliderDragging.value && sliderContainer.value) {
    const rect = sliderContainer.value.getBoundingClientRect()
    const x = event.clientX - rect.left
    sliderPosition.value = Math.max(0, Math.min(100, (x / rect.width) * 100))
  }
}

const handleMouseUp = () => {
  isDragging.value = false
  isSliderDragging.value = false
}

// Slider functionality
const startSliderDrag = (event: MouseEvent) => {
  isSliderDragging.value = true
  event.preventDefault()
}

// Animation functionality
const playTransition = () => {
  if (!beforeSnapshot.value || !afterSnapshot.value) return
  
  isTransitioning.value = true
  transitionProgress.value = 0
  
  const duration = 2000 // 2 seconds
  const startTime = Date.now()
  
  const animate = () => {
    const elapsed = Date.now() - startTime
    const progress = Math.min(elapsed / duration, 1) * 100
    
    transitionProgress.value = progress
    
    if (progress < 100) {
      requestAnimationFrame(animate)
    } else {
      isTransitioning.value = false
      animationKey.value++
    }
  }
  
  requestAnimationFrame(animate)
}

// Event listeners
onMounted(() => {
  document.addEventListener('mousemove', handleMouseMove)
  document.addEventListener('mouseup', handleMouseUp)
})

onUnmounted(() => {
  document.removeEventListener('mousemove', handleMouseMove)
  document.removeEventListener('mouseup', handleMouseUp)
})
</script>

<style scoped>
.comparison-view {
  background: white;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
}

.comparison-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding-bottom: 15px;
  border-bottom: 2px solid #f8f9fa;
}

.comparison-header h3 {
  margin: 0;
  color: #2c3e50;
  font-weight: 600;
}

.comparison-controls {
  display: flex;
  gap: 8px;
}

.comparison-controls .btn {
  padding: 8px 12px;
  font-size: 14px;
  border-radius: 6px;
}

.comparison-controls .btn.active {
  background-color: #2196f3;
  border-color: #2196f3;
  color: white;
}

.comparison-modes {
  margin-bottom: 20px;
}

.mode-tabs {
  display: flex;
  gap: 5px;
  border-bottom: 2px solid #f8f9fa;
  padding-bottom: 10px;
}

.mode-tab {
  padding: 10px 20px;
  border: none;
  background: none;
  color: #6c757d;
  cursor: pointer;
  border-radius: 6px 6px 0 0;
  transition: all 0.2s ease;
  display: flex;
  align-items: center;
  gap: 8px;
}

.mode-tab:hover {
  background: #f8f9fa;
  color: #2c3e50;
}

.mode-tab.active {
  background: #2196f3;
  color: white;
}

.split-comparison {
  height: 600px;
  border: 2px solid #e9ecef;
  border-radius: 8px;
  overflow: hidden;
}

.split-container {
  height: 100%;
  display: flex;
}

.split-panel {
  position: relative;
  overflow: hidden;
}

.split-panel.before-panel {
  width: 50%;
  border-right: 1px solid #dee2e6;
}

.split-panel.after-panel {
  width: 50%;
}

.panel-header {
  padding: 15px;
  background: #f8f9fa;
  border-bottom: 1px solid #dee2e6;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.panel-header h4 {
  margin: 0;
  color: #2c3e50;
}

.panel-info {
  display: flex;
  align-items: center;
  gap: 15px;
  font-size: 14px;
  color: #6c757d;
}

.cost-info {
  color: #28a745;
  font-weight: 500;
}

.panel-content {
  height: calc(100% - 80px);
  position: relative;
}

.snapshot-view {
  height: 100%;
  position: relative;
}

.snapshot-view img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.snapshot-overlay {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  background: linear-gradient(transparent, rgba(0, 0, 0, 0.8));
  color: white;
  padding: 20px;
  opacity: 0;
  transition: opacity 0.2s ease;
}

.snapshot-view:hover .snapshot-overlay {
  opacity: 1;
}

.snapshot-stats {
  display: flex;
  gap: 20px;
}

.stat-item {
  display: flex;
  flex-direction: column;
  gap: 2px;
  font-size: 14px;
}

.empty-snapshot {
  height: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #6c757d;
}

.empty-snapshot i {
  font-size: 48px;
  margin-bottom: 15px;
}

.split-divider {
  width: 4px;
  background: #2196f3;
  cursor: col-resize;
  position: relative;
  z-index: 10;
}

.divider-handle {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  width: 20px;
  height: 40px;
  background: #2196f3;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-size: 12px;
}

.slider-comparison {
  height: 500px;
  border: 2px solid #e9ecef;
  border-radius: 8px;
  overflow: hidden;
  margin-bottom: 20px;
}

.slider-container {
  height: 100%;
  position: relative;
}

.comparison-image {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
}

.comparison-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.placeholder-image {
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  background: #f8f9fa;
  color: #6c757d;
}

.placeholder-image i {
  font-size: 48px;
  margin-bottom: 10px;
}

.slider-control {
  position: absolute;
  top: 0;
  bottom: 0;
  width: 4px;
  background: #2196f3;
  cursor: ew-resize;
  z-index: 10;
}

.slider-handle {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  width: 30px;
  height: 30px;
  background: #2196f3;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  box-shadow: 0 2px 8px rgba(33, 150, 243, 0.3);
}

.slider-line {
  width: 100%;
  height: 100%;
  background: #2196f3;
}

.slider-labels {
  display: flex;
  justify-content: space-between;
  padding: 10px 20px;
  font-weight: 500;
  color: #2c3e50;
}

.sidebyside-comparison {
  margin-bottom: 20px;
}

.comparison-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 20px;
  height: 400px;
}

.comparison-item {
  border: 2px solid #e9ecef;
  border-radius: 8px;
  overflow: hidden;
}

.item-header {
  padding: 15px;
  background: #f8f9fa;
  border-bottom: 1px solid #dee2e6;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.item-header h4 {
  margin: 0;
  color: #2c3e50;
}

.cost-badge {
  background: #28a745;
  color: white;
  padding: 4px 12px;
  border-radius: 12px;
  font-size: 14px;
  font-weight: 500;
}

.image-container {
  height: calc(100% - 60px);
  position: relative;
}

.image-container img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  background: #f8f9fa;
  color: #6c757d;
}

.placeholder i {
  font-size: 48px;
  margin-bottom: 10px;
}

.animated-comparison {
  text-align: center;
  margin-bottom: 20px;
}

.animation-container {
  height: 400px;
  border: 2px solid #e9ecef;
  border-radius: 8px;
  overflow: hidden;
  margin-bottom: 15px;
}

.animated-image {
  height: 100%;
  transition: opacity 0.3s ease;
}

.animated-image.transitioning {
  animation: crossfade 2s ease-in-out;
}

.animated-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.animation-controls {
  display: flex;
  align-items: center;
  gap: 15px;
  justify-content: center;
}

.transition-progress {
  width: 200px;
  height: 4px;
  background: #e9ecef;
  border-radius: 2px;
  overflow: hidden;
}

.progress-bar {
  height: 100%;
  background: #2196f3;
  transition: width 0.1s ease;
}

.comparison-stats {
  margin-bottom: 20px;
}

.stats-header h4 {
  margin: 0 0 15px 0;
  color: #2c3e50;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 15px;
}

.stat-card {
  display: flex;
  align-items: center;
  gap: 15px;
  padding: 15px;
  background: #f8f9fa;
  border-radius: 8px;
  border: 2px solid transparent;
  transition: all 0.2s ease;
}

.stat-card:hover {
  border-color: #2196f3;
  background: white;
}

.stat-icon {
  width: 50px;
  height: 50px;
  border-radius: 50%;
  background: #e3f2fd;
  color: #1976d2;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
}

.stat-content {
  flex: 1;
}

.stat-title {
  font-size: 14px;
  color: #6c757d;
  margin-bottom: 4px;
}

.stat-value {
  font-size: 18px;
  font-weight: 600;
  color: #2c3e50;
}

.stat-value.positive {
  color: #28a745;
}

.stat-value.negative {
  color: #dc3545;
}

.change-summary {
  margin-top: 20px;
}

.change-summary h4 {
  margin: 0 0 15px 0;
  color: #2c3e50;
}

.changes-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.change-item {
  display: flex;
  align-items: center;
  gap: 15px;
  padding: 15px;
  background: #f8f9fa;
  border-radius: 8px;
  border-left: 4px solid #6c757d;
}

.change-item.addition {
  border-left-color: #28a745;
}

.change-item.removal {
  border-left-color: #dc3545;
}

.change-item.modification {
  border-left-color: #ffc107;
}

.change-icon {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background: white;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 16px;
}

.change-item.addition .change-icon {
  color: #28a745;
}

.change-item.removal .change-icon {
  color: #dc3545;
}

.change-item.modification .change-icon {
  color: #ffc107;
}

.change-content {
  flex: 1;
}

.change-title {
  font-weight: 500;
  color: #2c3e50;
  margin-bottom: 4px;
}

.change-description {
  font-size: 14px;
  color: #6c757d;
}

.change-cost {
  font-weight: 500;
  color: #2c3e50;
}

@keyframes crossfade {
  0% { opacity: 1; }
  50% { opacity: 0.5; }
  100% { opacity: 1; }
}

/* Responsive design */
@media (max-width: 768px) {
  .comparison-view {
    padding: 15px;
  }
  
  .comparison-header {
    flex-direction: column;
    gap: 15px;
    align-items: stretch;
  }
  
  .comparison-controls {
    justify-content: center;
  }
  
  .mode-tabs {
    flex-direction: column;
    gap: 5px;
  }
  
  .comparison-grid {
    grid-template-columns: 1fr;
    height: auto;
  }
  
  .comparison-item {
    height: 250px;
  }
  
  .stats-grid {
    grid-template-columns: 1fr;
    gap: 10px;
  }
  
  .split-comparison {
    height: 400px;
  }
  
  .slider-comparison {
    height: 300px;
  }
}
</style>