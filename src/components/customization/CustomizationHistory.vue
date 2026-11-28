<template>
  <div class="customization-history">
    <div class="history-header">
      <h3>Customization History</h3>
      <div class="history-controls">
        <button 
          class="btn btn-secondary"
          @click="undoChange"
          :disabled="!canUndo"
          title="Undo last change"
        >
          <i class="fas fa-undo"></i> Undo
        </button>
        <button 
          class="btn btn-secondary"
          @click="redoChange"
          :disabled="!canRedo"
          title="Redo change"
        >
          <i class="fas fa-redo"></i> Redo
        </button>
        <button 
          class="btn btn-outline-danger"
          @click="clearHistory"
          :disabled="historyItems.length === 0"
          title="Clear all history"
        >
          <i class="fas fa-trash"></i> Clear
        </button>
      </div>
    </div>

    <div class="history-timeline">
      <div class="timeline-info">
        <span class="text-muted">
          {{ historyItems.length }} changes made
          <span v-if="currentIndex >= 0">({{ currentIndex + 1 }}/{{ historyItems.length }})</span>
        </span>
      </div>

      <div class="history-list" ref="historyList">
        <div 
          v-for="(item, index) in historyItems" 
          :key="item.id"
          class="history-item"
          :class="{
            'active': index === currentIndex,
            'future': index > currentIndex
          }"
          @click="jumpToState(index)"
        >
          <div class="history-icon">
            <i :class="getHistoryIcon(item.type)"></i>
          </div>
          <div class="history-content">
            <div class="history-title">{{ item.description }}</div>
            <div class="history-meta">
              <span class="history-time">{{ formatTime(item.timestamp) }}</span>
              <span class="history-cost" v-if="item.costDelta !== 0">
                {{ item.costDelta > 0 ? '+' : '' }}${{ item.costDelta.toLocaleString() }}
              </span>
            </div>
          </div>
          <div class="history-actions" v-if="index === currentIndex">
            <button 
              class="btn btn-sm btn-outline-primary"
              @click.stop="previewChange(item)"
              title="Preview this change"
            >
              <i class="fas fa-eye"></i>
            </button>
          </div>
        </div>
      </div>
    </div>

    <div class="history-summary" v-if="historyItems.length > 0">
      <div class="summary-stats">
        <div class="stat-item">
          <span class="stat-label">Total Changes:</span>
          <span class="stat-value">{{ appliedChanges }}</span>
        </div>
        <div class="stat-item">
          <span class="stat-label">Cost Impact:</span>
          <span class="stat-value" :class="totalCostDelta >= 0 ? 'positive' : 'negative'">
            {{ totalCostDelta >= 0 ? '+' : '' }}${{ Math.abs(totalCostDelta).toLocaleString() }}
          </span>
        </div>
        <div class="stat-item">
          <span class="stat-label">Most Changed:</span>
          <span class="stat-value">{{ mostChangedCategory }}</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, watch, onMounted } from 'vue'
import type { CustomizationHistoryItem, CustomizationChangeType } from '@/types/3d'

interface Props {
  historyItems: CustomizationHistoryItem[]
  currentIndex: number
}

interface Emits {
  (e: 'undo'): void
  (e: 'redo'): void
  (e: 'jumpTo', index: number): void
  (e: 'clear'): void
  (e: 'preview', item: CustomizationHistoryItem): void
}

const props = defineProps<Props>()
const emit = defineEmits<Emits>()

const historyList = ref<HTMLElement>()

// Computed properties
const canUndo = computed(() => props.currentIndex >= 0)
const canRedo = computed(() => props.currentIndex < props.historyItems.length - 1)

const appliedChanges = computed(() => props.currentIndex + 1)

const totalCostDelta = computed(() => {
  return props.historyItems
    .slice(0, props.currentIndex + 1)
    .reduce((total, item) => total + item.costDelta, 0)
})

const mostChangedCategory = computed(() => {
  const categoryCounts: Record<string, number> = {}
  
  props.historyItems
    .slice(0, props.currentIndex + 1)
    .forEach(item => {
      const category = getCategoryFromType(item.type)
      categoryCounts[category] = (categoryCounts[category] || 0) + 1
    })
  
  const entries = Object.entries(categoryCounts)
  if (entries.length === 0) return 'None'
  
  return entries.reduce((a, b) => a[1] > b[1] ? a : b)[0]
})

// Methods
const undoChange = () => {
  emit('undo')
}

const redoChange = () => {
  emit('redo')
}

const jumpToState = (index: number) => {
  emit('jumpTo', index)
}

const clearHistory = () => {
  if (confirm('Are you sure you want to clear all customization history?')) {
    emit('clear')
  }
}

const previewChange = (item: CustomizationHistoryItem) => {
  emit('preview', item)
}

const getHistoryIcon = (type: CustomizationChangeType): string => {
  const iconMap: Record<CustomizationChangeType, string> = {
    material: 'fas fa-palette',
    furniture: 'fas fa-couch',
    lighting: 'fas fa-lightbulb',
    layout: 'fas fa-drafting-compass',
    color: 'fas fa-fill-drip',
    texture: 'fas fa-image',
    position: 'fas fa-arrows-alt',
    scale: 'fas fa-expand-arrows-alt',
    rotation: 'fas fa-sync-alt',
    add: 'fas fa-plus',
    remove: 'fas fa-minus',
    modify: 'fas fa-edit'
  }
  
  return iconMap[type] || 'fas fa-cog'
}

const getCategoryFromType = (type: CustomizationChangeType): string => {
  const categoryMap: Record<string, string> = {
    material: 'Materials',
    furniture: 'Furniture',
    lighting: 'Lighting',
    layout: 'Layout',
    color: 'Colors',
    texture: 'Textures',
    position: 'Positioning',
    scale: 'Sizing',
    rotation: 'Orientation',
    add: 'Additions',
    remove: 'Removals',
    modify: 'Modifications'
  }
  
  return categoryMap[type] || 'Other'
}

const formatTime = (timestamp: number): string => {
  const date = new Date(timestamp)
  const now = new Date()
  const diffMs = now.getTime() - date.getTime()
  const diffMinutes = Math.floor(diffMs / 60000)
  
  if (diffMinutes < 1) return 'Just now'
  if (diffMinutes < 60) return `${diffMinutes}m ago`
  if (diffMinutes < 1440) return `${Math.floor(diffMinutes / 60)}h ago`
  
  return date.toLocaleDateString()
}

// Scroll to current item when index changes
watch(() => props.currentIndex, () => {
  if (historyList.value && props.currentIndex >= 0) {
    const activeItem = historyList.value.querySelector('.history-item.active')
    if (activeItem) {
      activeItem.scrollIntoView({ behavior: 'smooth', block: 'nearest' })
    }
  }
})

onMounted(() => {
  // Scroll to current item on mount
  if (historyList.value && props.currentIndex >= 0) {
    setTimeout(() => {
      const activeItem = historyList.value?.querySelector('.history-item.active')
      if (activeItem) {
        activeItem.scrollIntoView({ behavior: 'smooth', block: 'nearest' })
      }
    }, 100)
  }
})
</script>

<style scoped>
.customization-history {
  background: white;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
}

.history-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding-bottom: 15px;
  border-bottom: 2px solid #f8f9fa;
}

.history-header h3 {
  margin: 0;
  color: #2c3e50;
  font-weight: 600;
}

.history-controls {
  display: flex;
  gap: 8px;
}

.history-controls .btn {
  padding: 8px 12px;
  font-size: 14px;
  border-radius: 6px;
}

.timeline-info {
  margin-bottom: 15px;
  text-align: center;
  font-size: 14px;
}

.history-list {
  max-height: 400px;
  overflow-y: auto;
  border: 1px solid #e9ecef;
  border-radius: 8px;
  padding: 10px;
}

.history-item {
  display: flex;
  align-items: center;
  padding: 12px;
  margin-bottom: 8px;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.2s ease;
  border: 2px solid transparent;
}

.history-item:hover {
  background-color: #f8f9fa;
}

.history-item.active {
  background-color: #e3f2fd;
  border-color: #2196f3;
}

.history-item.future {
  opacity: 0.6;
  background-color: #fafafa;
}

.history-icon {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 12px;
  font-size: 16px;
}

.history-item:not(.future) .history-icon {
  background-color: #e3f2fd;
  color: #1976d2;
}

.history-item.future .history-icon {
  background-color: #f5f5f5;
  color: #9e9e9e;
}

.history-item.active .history-icon {
  background-color: #1976d2;
  color: white;
}

.history-content {
  flex: 1;
}

.history-title {
  font-weight: 500;
  color: #2c3e50;
  margin-bottom: 4px;
}

.history-item.future .history-title {
  color: #9e9e9e;
}

.history-meta {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 12px;
  color: #6c757d;
}

.history-cost {
  padding: 2px 8px;
  border-radius: 12px;
  font-weight: 500;
}

.history-cost:not(.future) {
  background-color: #f0f9ff;
  color: #0369a1;
}

.history-actions {
  display: flex;
  gap: 4px;
}

.history-summary {
  margin-top: 20px;
  padding-top: 15px;
  border-top: 2px solid #f8f9fa;
}

.summary-stats {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(150px, 1fr));
  gap: 15px;
}

.stat-item {
  text-align: center;
}

.stat-label {
  display: block;
  font-size: 12px;
  color: #6c757d;
  margin-bottom: 4px;
}

.stat-value {
  display: block;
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

/* Scrollbar styling */
.history-list::-webkit-scrollbar {
  width: 6px;
}

.history-list::-webkit-scrollbar-track {
  background: #f1f1f1;
  border-radius: 3px;
}

.history-list::-webkit-scrollbar-thumb {
  background: #c1c1c1;
  border-radius: 3px;
}

.history-list::-webkit-scrollbar-thumb:hover {
  background: #a8a8a8;
}

/* Responsive design */
@media (max-width: 768px) {
  .customization-history {
    padding: 15px;
  }
  
  .history-header {
    flex-direction: column;
    gap: 15px;
    align-items: stretch;
  }
  
  .history-controls {
    justify-content: center;
  }
  
  .summary-stats {
    grid-template-columns: 1fr;
    gap: 10px;
  }
  
  .history-item {
    padding: 10px;
  }
  
  .history-icon {
    width: 35px;
    height: 35px;
    font-size: 14px;
  }
}
</style>