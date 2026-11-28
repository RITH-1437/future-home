<template>
  <div class="preset-manager">
    <div class="preset-header">
      <h3>Customization Presets</h3>
      <div class="preset-actions">
        <button 
          class="btn btn-primary"
          @click="showSaveDialog = true"
          :disabled="!hasChanges"
          title="Save current customization as preset"
        >
          <i class="fas fa-save"></i> Save Preset
        </button>
        <button 
          class="btn btn-secondary"
          @click="showImportDialog = true"
          title="Import preset from file"
        >
          <i class="fas fa-upload"></i> Import
        </button>
      </div>
    </div>

    <!-- Preset Categories -->
    <div class="preset-categories">
      <div class="category-tabs">
        <button 
          v-for="category in categories"
          :key="category"
          class="category-tab"
          :class="{ active: selectedCategory === category }"
          @click="selectedCategory = category"
        >
          {{ category }}
          <span class="preset-count">({{ getCategoryCount(category) }})</span>
        </button>
      </div>
    </div>

    <!-- Presets Grid -->
    <div class="presets-grid">
      <div 
        v-for="preset in filteredPresets" 
        :key="preset.id"
        class="preset-card"
        :class="{ active: selectedPreset?.id === preset.id }"
        @click="selectPreset(preset)"
      >
        <div class="preset-thumbnail">
          <img 
            v-if="preset.thumbnail"
            :src="preset.thumbnail"
            :alt="preset.name"
            @error="onThumbnailError($event)"
          />
          <div v-else class="thumbnail-placeholder">
            <i class="fas fa-home"></i>
          </div>
          
          <div class="preset-overlay">
            <div class="overlay-actions">
              <button 
                class="btn btn-sm btn-light"
                @click.stop="previewPreset(preset)"
                title="Preview preset"
              >
                <i class="fas fa-eye"></i>
              </button>
              <button 
                class="btn btn-sm btn-light"
                @click.stop="editPreset(preset)"
                title="Edit preset"
              >
                <i class="fas fa-edit"></i>
              </button>
            </div>
          </div>
        </div>
        
        <div class="preset-info">
          <div class="preset-name">{{ preset.name }}</div>
          <div class="preset-meta">
            <span class="preset-style">{{ preset.style }}</span>
            <span class="preset-cost">${{ preset.estimatedCost.toLocaleString() }}</span>
          </div>
          <div class="preset-tags">
            <span 
              v-for="tag in preset.tags.slice(0, 3)"
              :key="tag"
              class="tag"
            >
              {{ tag }}
            </span>
            <span v-if="preset.tags.length > 3" class="tag more">
              +{{ preset.tags.length - 3 }}
            </span>
          </div>
        </div>

        <div class="preset-actions">
          <button 
            class="btn btn-sm btn-primary"
            @click.stop="applyPreset(preset)"
            title="Apply this preset"
          >
            <i class="fas fa-magic"></i> Apply
          </button>
          <div class="action-menu">
            <button 
              class="btn btn-sm btn-outline-secondary"
              @click.stop="toggleActionMenu(preset.id)"
              title="More actions"
            >
              <i class="fas fa-ellipsis-v"></i>
            </button>
            <div 
              v-if="activeActionMenu === preset.id"
              class="action-dropdown"
              @click.stop
            >
              <button @click="duplicatePreset(preset)">
                <i class="fas fa-copy"></i> Duplicate
              </button>
              <button @click="exportPreset(preset)">
                <i class="fas fa-download"></i> Export
              </button>
              <button @click="sharePreset(preset)">
                <i class="fas fa-share"></i> Share
              </button>
              <hr>
              <button @click="deletePreset(preset)" class="text-danger">
                <i class="fas fa-trash"></i> Delete
              </button>
            </div>
          </div>
        </div>
      </div>

      <!-- Add New Preset Card -->
      <div class="preset-card new-preset" @click="showSaveDialog = true">
        <div class="new-preset-content">
          <i class="fas fa-plus"></i>
          <span>Create New Preset</span>
        </div>
      </div>
    </div>

    <!-- Save Dialog -->
    <div v-if="showSaveDialog" class="modal-overlay" @click="showSaveDialog = false">
      <div class="modal-content" @click.stop>
        <div class="modal-header">
          <h4>{{ editingPreset ? 'Edit Preset' : 'Save New Preset' }}</h4>
          <button class="btn-close" @click="showSaveDialog = false">
            <i class="fas fa-times"></i>
          </button>
        </div>
        
        <div class="modal-body">
          <div class="form-group">
            <label>Preset Name</label>
            <input 
              v-model="presetForm.name"
              type="text"
              class="form-control"
              placeholder="Enter preset name"
              maxlength="50"
            />
          </div>
          
          <div class="form-group">
            <label>Description</label>
            <textarea 
              v-model="presetForm.description"
              class="form-control"
              placeholder="Describe this customization style"
              rows="3"
              maxlength="200"
            ></textarea>
          </div>
          
          <div class="form-row">
            <div class="form-group half">
              <label>Style Category</label>
              <select v-model="presetForm.style" class="form-control">
                <option value="Modern">Modern</option>
                <option value="Traditional">Traditional</option>
                <option value="Industrial">Industrial</option>
                <option value="Minimalist">Minimalist</option>
                <option value="Rustic">Rustic</option>
                <option value="Contemporary">Contemporary</option>
                <option value="Luxury">Luxury</option>
                <option value="Custom">Custom</option>
              </select>
            </div>
            
            <div class="form-group half">
              <label>Category</label>
              <select v-model="presetForm.category" class="form-control">
                <option value="All Rooms">All Rooms</option>
                <option value="Living Room">Living Room</option>
                <option value="Bedroom">Bedroom</option>
                <option value="Kitchen">Kitchen</option>
                <option value="Bathroom">Bathroom</option>
              </select>
            </div>
          </div>
          
          <div class="form-group">
            <label>Tags (comma-separated)</label>
            <input 
              v-model="presetForm.tagsInput"
              type="text"
              class="form-control"
              placeholder="modern, cozy, bright, etc."
            />
          </div>
          
          <div class="form-group">
            <label class="checkbox-label">
              <input 
                v-model="presetForm.includeLayout"
                type="checkbox"
              />
              Include layout modifications
            </label>
          </div>
          
          <div class="form-group">
            <label class="checkbox-label">
              <input 
                v-model="presetForm.isPublic"
                type="checkbox"
              />
              Make this preset public (others can use it)
            </label>
          </div>
        </div>
        
        <div class="modal-footer">
          <button class="btn btn-secondary" @click="showSaveDialog = false">
            Cancel
          </button>
          <button 
            class="btn btn-primary"
            @click="savePreset"
            :disabled="!presetForm.name.trim()"
          >
            {{ editingPreset ? 'Update' : 'Save' }} Preset
          </button>
        </div>
      </div>
    </div>

    <!-- Import Dialog -->
    <div v-if="showImportDialog" class="modal-overlay" @click="showImportDialog = false">
      <div class="modal-content" @click.stop>
        <div class="modal-header">
          <h4>Import Preset</h4>
          <button class="btn-close" @click="showImportDialog = false">
            <i class="fas fa-times"></i>
          </button>
        </div>
        
        <div class="modal-body">
          <div class="import-options">
            <div class="import-option" @click="triggerFileUpload">
              <i class="fas fa-file-upload"></i>
              <h5>Upload Preset File</h5>
              <p>Import a .json preset file from your computer</p>
            </div>
            
            <div class="import-option" @click="showUrlImport = true">
              <i class="fas fa-link"></i>
              <h5>Import from URL</h5>
              <p>Import a preset from a shared link</p>
            </div>
          </div>
          
          <div v-if="showUrlImport" class="url-import">
            <div class="form-group">
              <label>Preset URL</label>
              <input 
                v-model="importUrl"
                type="url"
                class="form-control"
                placeholder="https://..."
              />
            </div>
            <button class="btn btn-primary" @click="importFromUrl">
              Import from URL
            </button>
          </div>
          
          <input 
            ref="fileInput"
            type="file"
            accept=".json"
            style="display: none"
            @change="handleFileImport"
          />
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import type { CustomizationPreset } from '@/types/3d'

interface Props {
  currentCustomization?: any
  hasChanges?: boolean
}

interface Emits {
  (e: 'applyPreset', preset: CustomizationPreset): void
  (e: 'previewPreset', preset: CustomizationPreset): void
  (e: 'savePreset', preset: CustomizationPreset): void
  (e: 'deletePreset', presetId: string): void
}

const props = withDefaults(defineProps<Props>(), {
  hasChanges: false
})

const emit = defineEmits<Emits>()

// Reactive state
const presets = ref<CustomizationPreset[]>([])
const selectedCategory = ref<string>('All Rooms')
const selectedPreset = ref<CustomizationPreset | null>(null)
const activeActionMenu = ref<string | null>(null)

const showSaveDialog = ref(false)
const showImportDialog = ref(false)
const showUrlImport = ref(false)
const importUrl = ref('')

const editingPreset = ref<CustomizationPreset | null>(null)
const fileInput = ref<HTMLInputElement>()

const presetForm = ref({
  name: '',
  description: '',
  style: 'Modern',
  category: 'All Rooms',
  tagsInput: '',
  includeLayout: true,
  isPublic: false
})

// Computed properties
const categories = computed(() => {
  const cats = ['All Rooms', ...new Set(presets.value.map(p => p.category))]
  return cats.filter(Boolean)
})

const filteredPresets = computed(() => {
  if (selectedCategory.value === 'All Rooms') {
    return presets.value
  }
  return presets.value.filter(p => p.category === selectedCategory.value)
})

// Methods
const getCategoryCount = (category: string): number => {
  if (category === 'All Rooms') return presets.value.length
  return presets.value.filter(p => p.category === category).length
}

const selectPreset = (preset: CustomizationPreset) => {
  selectedPreset.value = selectedPreset.value?.id === preset.id ? null : preset
}

const previewPreset = (preset: CustomizationPreset) => {
  emit('previewPreset', preset)
}

const applyPreset = (preset: CustomizationPreset) => {
  if (props.hasChanges) {
    if (!confirm('You have unsaved changes. Applying this preset will replace them. Continue?')) {
      return
    }
  }
  
  emit('applyPreset', preset)
  selectedPreset.value = preset
}

const editPreset = (preset: CustomizationPreset) => {
  editingPreset.value = preset
  presetForm.value = {
    name: preset.name,
    description: preset.description || '',
    style: preset.style,
    category: preset.category,
    tagsInput: preset.tags.join(', '),
    includeLayout: true,
    isPublic: preset.isPublic || false
  }
  showSaveDialog.value = true
}

const savePreset = () => {
  const tags = presetForm.value.tagsInput
    .split(',')
    .map(tag => tag.trim())
    .filter(tag => tag.length > 0)

  const preset: CustomizationPreset = {
    id: editingPreset.value?.id || generateId(),
    name: presetForm.value.name.trim(),
    description: presetForm.value.description.trim(),
    style: presetForm.value.style,
    category: presetForm.value.category,
    tags,
    customizations: props.currentCustomization || {},
    thumbnail: editingPreset.value?.thumbnail || '',
    estimatedCost: calculateEstimatedCost(),
    isPublic: presetForm.value.isPublic,
    createdAt: editingPreset.value?.createdAt || Date.now(),
    updatedAt: Date.now(),
    author: 'Current User'
  }

  if (editingPreset.value) {
    const index = presets.value.findIndex(p => p.id === editingPreset.value!.id)
    if (index >= 0) {
      presets.value[index] = preset
    }
  } else {
    presets.value.unshift(preset)
  }

  emit('savePreset', preset)
  savePresetsToStorage()
  
  showSaveDialog.value = false
  editingPreset.value = null
  resetForm()
}

const duplicatePreset = (preset: CustomizationPreset) => {
  const duplicate: CustomizationPreset = {
    ...preset,
    id: generateId(),
    name: `${preset.name} (Copy)`,
    createdAt: Date.now(),
    updatedAt: Date.now()
  }
  
  presets.value.unshift(duplicate)
  savePresetsToStorage()
  activeActionMenu.value = null
}

const exportPreset = (preset: CustomizationPreset) => {
  const dataStr = JSON.stringify(preset, null, 2)
  const dataUri = 'data:application/json;charset=utf-8,'+ encodeURIComponent(dataStr)
  
  const exportFileDefaultName = `${preset.name.replace(/[^a-z0-9]/gi, '_')}.json`
  
  const linkElement = document.createElement('a')
  linkElement.setAttribute('href', dataUri)
  linkElement.setAttribute('download', exportFileDefaultName)
  linkElement.click()
  
  activeActionMenu.value = null
}

const sharePreset = (preset: CustomizationPreset) => {
  // Generate a shareable URL
  const shareData = {
    title: `Check out this ${preset.style} home customization: ${preset.name}`,
    text: preset.description,
    url: `${window.location.origin}/presets/${preset.id}`
  }
  
  if (navigator.share) {
    navigator.share(shareData)
  } else {
    navigator.clipboard.writeText(shareData.url)
    alert('Preset link copied to clipboard!')
  }
  
  activeActionMenu.value = null
}

const deletePreset = (preset: CustomizationPreset) => {
  if (confirm(`Are you sure you want to delete "${preset.name}"?`)) {
    presets.value = presets.value.filter(p => p.id !== preset.id)
    if (selectedPreset.value?.id === preset.id) {
      selectedPreset.value = null
    }
    emit('deletePreset', preset.id)
    savePresetsToStorage()
  }
  activeActionMenu.value = null
}

const toggleActionMenu = (presetId: string) => {
  activeActionMenu.value = activeActionMenu.value === presetId ? null : presetId
}

const triggerFileUpload = () => {
  fileInput.value?.click()
}

const handleFileImport = (event: Event) => {
  const file = (event.target as HTMLInputElement).files?.[0]
  if (!file) return
  
  const reader = new FileReader()
  reader.onload = (e) => {
    try {
      const preset = JSON.parse(e.target?.result as string) as CustomizationPreset
      preset.id = generateId() // Ensure unique ID
      preset.createdAt = Date.now()
      preset.updatedAt = Date.now()
      
      presets.value.unshift(preset)
      savePresetsToStorage()
      
      showImportDialog.value = false
      showUrlImport.value = false
    } catch (error) {
      alert('Invalid preset file format')
    }
  }
  reader.readAsText(file)
}

const importFromUrl = async () => {
  try {
    const response = await fetch(importUrl.value)
    const preset = await response.json() as CustomizationPreset
    
    preset.id = generateId()
    preset.createdAt = Date.now()
    preset.updatedAt = Date.now()
    
    presets.value.unshift(preset)
    savePresetsToStorage()
    
    showImportDialog.value = false
    showUrlImport.value = false
    importUrl.value = ''
  } catch (error) {
    alert('Failed to import preset from URL')
  }
}

const generateId = (): string => {
  return Date.now().toString(36) + Math.random().toString(36).substr(2)
}

const calculateEstimatedCost = (): number => {
  // Calculate based on current customization
  // This is a placeholder - implement actual cost calculation
  return Math.floor(Math.random() * 50000) + 10000
}

const onThumbnailError = (event: Event) => {
  const img = event.target as HTMLImageElement
  img.style.display = 'none'
}

const resetForm = () => {
  presetForm.value = {
    name: '',
    description: '',
    style: 'Modern',
    category: 'All Rooms',
    tagsInput: '',
    includeLayout: true,
    isPublic: false
  }
}

const savePresetsToStorage = () => {
  localStorage.setItem('customization-presets', JSON.stringify(presets.value))
}

const loadPresetsFromStorage = () => {
  try {
    const stored = localStorage.getItem('customization-presets')
    if (stored) {
      presets.value = JSON.parse(stored)
    } else {
      // Load default presets
      loadDefaultPresets()
    }
  } catch (error) {
    console.error('Error loading presets:', error)
    loadDefaultPresets()
  }
}

const loadDefaultPresets = () => {
  presets.value = [
    {
      id: 'modern-minimal',
      name: 'Modern Minimal',
      description: 'Clean lines and minimal furniture with neutral colors',
      style: 'Modern',
      category: 'All Rooms',
      tags: ['minimal', 'clean', 'neutral', 'contemporary'],
      customizations: {},
      thumbnail: '',
      estimatedCost: 25000,
      isPublic: true,
      createdAt: Date.now() - 86400000,
      updatedAt: Date.now() - 86400000,
      author: 'Future Home'
    },
    {
      id: 'cozy-rustic',
      name: 'Cozy Rustic',
      description: 'Warm wood tones with comfortable, lived-in feel',
      style: 'Rustic',
      category: 'Living Room',
      tags: ['warm', 'wood', 'cozy', 'comfortable'],
      customizations: {},
      thumbnail: '',
      estimatedCost: 35000,
      isPublic: true,
      createdAt: Date.now() - 172800000,
      updatedAt: Date.now() - 172800000,
      author: 'Future Home'
    },
    {
      id: 'luxury-glam',
      name: 'Luxury Glam',
      description: 'High-end materials with gold accents and rich textures',
      style: 'Luxury',
      category: 'All Rooms',
      tags: ['luxury', 'gold', 'elegant', 'premium'],
      customizations: {},
      thumbnail: '',
      estimatedCost: 75000,
      isPublic: true,
      createdAt: Date.now() - 259200000,
      updatedAt: Date.now() - 259200000,
      author: 'Future Home'
    }
  ]
}

// Close action menu when clicking outside
onMounted(() => {
  document.addEventListener('click', () => {
    activeActionMenu.value = null
  })
  
  loadPresetsFromStorage()
})
</script>

<style scoped>
.preset-manager {
  background: white;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
}

.preset-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding-bottom: 15px;
  border-bottom: 2px solid #f8f9fa;
}

.preset-header h3 {
  margin: 0;
  color: #2c3e50;
  font-weight: 600;
}

.preset-actions {
  display: flex;
  gap: 10px;
}

.preset-categories {
  margin-bottom: 20px;
}

.category-tabs {
  display: flex;
  gap: 5px;
  overflow-x: auto;
  padding-bottom: 5px;
}

.category-tab {
  padding: 8px 16px;
  border: 2px solid #e9ecef;
  border-radius: 20px;
  background: white;
  color: #6c757d;
  cursor: pointer;
  transition: all 0.2s ease;
  white-space: nowrap;
  font-size: 14px;
}

.category-tab:hover {
  border-color: #2196f3;
  color: #2196f3;
}

.category-tab.active {
  background: #2196f3;
  border-color: #2196f3;
  color: white;
}

.preset-count {
  margin-left: 5px;
  font-size: 12px;
  opacity: 0.8;
}

.presets-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 20px;
}

.preset-card {
  border: 2px solid #e9ecef;
  border-radius: 12px;
  background: white;
  overflow: hidden;
  cursor: pointer;
  transition: all 0.2s ease;
  position: relative;
}

.preset-card:hover {
  border-color: #2196f3;
  transform: translateY(-2px);
  box-shadow: 0 4px 20px rgba(33, 150, 243, 0.1);
}

.preset-card.active {
  border-color: #2196f3;
  box-shadow: 0 4px 20px rgba(33, 150, 243, 0.2);
}

.preset-thumbnail {
  height: 160px;
  position: relative;
  background: #f8f9fa;
  overflow: hidden;
}

.preset-thumbnail img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.thumbnail-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 48px;
  color: #dee2e6;
}

.preset-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.7);
  display: flex;
  align-items: center;
  justify-content: center;
  opacity: 0;
  transition: opacity 0.2s ease;
}

.preset-card:hover .preset-overlay {
  opacity: 1;
}

.overlay-actions {
  display: flex;
  gap: 10px;
}

.preset-info {
  padding: 15px;
}

.preset-name {
  font-size: 16px;
  font-weight: 600;
  color: #2c3e50;
  margin-bottom: 5px;
}

.preset-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
  font-size: 14px;
}

.preset-style {
  color: #6c757d;
}

.preset-cost {
  color: #28a745;
  font-weight: 500;
}

.preset-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 5px;
}

.tag {
  padding: 2px 8px;
  background: #f8f9fa;
  border-radius: 12px;
  font-size: 12px;
  color: #6c757d;
}

.tag.more {
  background: #e9ecef;
  font-weight: 500;
}

.preset-actions {
  padding: 15px;
  border-top: 1px solid #f8f9fa;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.action-menu {
  position: relative;
}

.action-dropdown {
  position: absolute;
  top: 100%;
  right: 0;
  background: white;
  border: 1px solid #dee2e6;
  border-radius: 8px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
  z-index: 1000;
  min-width: 140px;
}

.action-dropdown button {
  display: flex;
  align-items: center;
  gap: 8px;
  width: 100%;
  padding: 10px 15px;
  border: none;
  background: none;
  text-align: left;
  cursor: pointer;
  font-size: 14px;
  color: #2c3e50;
}

.action-dropdown button:hover {
  background: #f8f9fa;
}

.action-dropdown hr {
  margin: 5px 0;
  border: none;
  border-top: 1px solid #dee2e6;
}

.new-preset {
  border-style: dashed;
  border-color: #6c757d;
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 250px;
}

.new-preset-content {
  text-align: center;
  color: #6c757d;
}

.new-preset-content i {
  font-size: 48px;
  margin-bottom: 10px;
  display: block;
}

.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 2000;
}

.modal-content {
  background: white;
  border-radius: 12px;
  max-width: 500px;
  width: 90%;
  max-height: 80vh;
  overflow-y: auto;
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px;
  border-bottom: 1px solid #dee2e6;
}

.modal-header h4 {
  margin: 0;
  color: #2c3e50;
}

.btn-close {
  border: none;
  background: none;
  font-size: 18px;
  color: #6c757d;
  cursor: pointer;
}

.modal-body {
  padding: 20px;
}

.modal-footer {
  padding: 20px;
  border-top: 1px solid #dee2e6;
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}

.form-group {
  margin-bottom: 15px;
}

.form-group label {
  display: block;
  margin-bottom: 5px;
  font-weight: 500;
  color: #2c3e50;
}

.form-control {
  width: 100%;
  padding: 10px 12px;
  border: 2px solid #e9ecef;
  border-radius: 6px;
  font-size: 14px;
  transition: border-color 0.2s ease;
}

.form-control:focus {
  outline: none;
  border-color: #2196f3;
}

.form-row {
  display: flex;
  gap: 15px;
}

.form-group.half {
  flex: 1;
}

.checkbox-label {
  display: flex !important;
  align-items: center;
  gap: 8px;
  cursor: pointer;
}

.checkbox-label input {
  margin: 0;
}

.import-options {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 15px;
  margin-bottom: 20px;
}

.import-option {
  padding: 20px;
  border: 2px dashed #dee2e6;
  border-radius: 8px;
  text-align: center;
  cursor: pointer;
  transition: all 0.2s ease;
}

.import-option:hover {
  border-color: #2196f3;
  background: #f8f9fa;
}

.import-option i {
  font-size: 32px;
  color: #6c757d;
  margin-bottom: 10px;
  display: block;
}

.import-option h5 {
  margin: 0 0 5px 0;
  color: #2c3e50;
}

.import-option p {
  margin: 0;
  font-size: 14px;
  color: #6c757d;
}

.url-import {
  padding-top: 20px;
  border-top: 1px solid #dee2e6;
}

/* Responsive design */
@media (max-width: 768px) {
  .preset-manager {
    padding: 15px;
  }
  
  .preset-header {
    flex-direction: column;
    gap: 15px;
    align-items: stretch;
  }
  
  .presets-grid {
    grid-template-columns: 1fr;
    gap: 15px;
  }
  
  .modal-content {
    width: 95%;
    max-height: 90vh;
  }
  
  .form-row {
    flex-direction: column;
    gap: 10px;
  }
  
  .import-options {
    grid-template-columns: 1fr;
    gap: 10px;
  }
}
</style>