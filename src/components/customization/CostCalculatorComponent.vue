<template>
  <div class="cost-calculator">
    <div class="calculator-header">
      <h3>Cost Calculator</h3>
      <div class="calculator-controls">
        <button 
          class="btn btn-secondary"
          @click="refreshCalculation"
          title="Refresh calculation"
        >
          <i class="fas fa-sync"></i> Refresh
        </button>
        <button 
          class="btn btn-secondary"
          @click="showSettings = true"
          title="Calculator settings"
        >
          <i class="fas fa-cog"></i> Settings
        </button>
        <button 
          class="btn btn-secondary"
          @click="exportBreakdown"
          title="Export cost breakdown"
        >
          <i class="fas fa-download"></i> Export
        </button>
      </div>
    </div>

    <!-- Cost Summary Cards -->
    <div class="cost-summary">
      <div class="summary-cards">
        <div class="summary-card total-cost">
          <div class="card-icon">
            <i class="fas fa-calculator"></i>
          </div>
          <div class="card-content">
            <div class="card-title">Total Cost</div>
            <div class="card-value">{{ formatCurrency(costBreakdown.total) }}</div>
            <div class="card-subtitle" v-if="savings > 0">
              <span class="savings">{{ formatCurrency(savings) }} saved</span>
            </div>
          </div>
        </div>
        
        <div class="summary-card">
          <div class="card-icon materials">
            <i class="fas fa-palette"></i>
          </div>
          <div class="card-content">
            <div class="card-title">Materials</div>
            <div class="card-value">{{ formatCurrency(costBreakdown.materials.reduce((sum, item) => sum + item.totalPrice, 0)) }}</div>
            <div class="card-subtitle">{{ costBreakdown.materials.length }} items</div>
          </div>
        </div>
        
        <div class="summary-card">
          <div class="card-icon furniture">
            <i class="fas fa-couch"></i>
          </div>
          <div class="card-content">
            <div class="card-title">Furniture</div>
            <div class="card-value">{{ formatCurrency(costBreakdown.furniture.reduce((sum, item) => sum + item.totalPrice, 0)) }}</div>
            <div class="card-subtitle">{{ costBreakdown.furniture.length }} items</div>
          </div>
        </div>
        
        <div class="summary-card">
          <div class="card-icon lighting">
            <i class="fas fa-lightbulb"></i>
          </div>
          <div class="card-content">
            <div class="card-title">Lighting</div>
            <div class="card-value">{{ formatCurrency(costBreakdown.lighting.reduce((sum, item) => sum + item.totalPrice, 0)) }}</div>
            <div class="card-subtitle">{{ costBreakdown.lighting.length }} fixtures</div>
          </div>
        </div>
      </div>
    </div>

    <!-- Cost Breakdown Chart -->
    <div class="cost-chart">
      <h4>Cost Breakdown</h4>
      <div class="chart-container">
        <div class="chart-bars">
          <div 
            v-for="category in chartCategories"
            :key="category.name"
            class="chart-bar"
            :style="{ height: category.percentage + '%', backgroundColor: category.color }"
            :title="`${category.name}: ${formatCurrency(category.value)}`"
          >
            <div class="bar-label">{{ category.percentage.toFixed(1) }}%</div>
          </div>
        </div>
        <div class="chart-labels">
          <div 
            v-for="category in chartCategories"
            :key="category.name"
            class="chart-label"
          >
            <span class="label-color" :style="{ backgroundColor: category.color }"></span>
            {{ category.name }}
          </div>
        </div>
      </div>
    </div>

    <!-- Detailed Breakdown -->
    <div class="detailed-breakdown">
      <div class="breakdown-tabs">
        <button 
          v-for="tab in breakdownTabs"
          :key="tab.id"
          class="breakdown-tab"
          :class="{ active: activeTab === tab.id }"
          @click="activeTab = tab.id"
        >
          <i :class="tab.icon"></i>
          {{ tab.name }}
          <span class="tab-cost">{{ formatCurrency(getCategoryCost(tab.id)) }}</span>
        </button>
      </div>

      <div class="breakdown-content">
        <div v-if="activeTab === 'materials'" class="category-items">
          <div 
            v-for="item in costBreakdown.materials"
            :key="item.id"
            class="cost-item"
          >
            <div class="item-info">
              <div class="item-name">{{ item.name }}</div>
              <div class="item-description">{{ item.description }}</div>
              <div class="item-specs" v-if="item.specifications">
                <span 
                  v-for="spec in item.specifications.slice(0, 2)"
                  :key="spec"
                  class="spec-tag"
                >
                  {{ spec }}
                </span>
              </div>
            </div>
            <div class="item-quantity">
              <input 
                v-model.number="item.quantity"
                type="number"
                min="0"
                step="0.1"
                class="quantity-input"
                @change="updateItemQuantity(item.id, item.quantity)"
              />
              <span class="quantity-unit">sq ft</span>
            </div>
            <div class="item-price">
              <div class="unit-price">${{ item.unitPrice.toFixed(2) }}/sq ft</div>
              <div class="total-price">{{ formatCurrency(item.totalPrice) }}</div>
            </div>
            <div class="item-actions">
              <button 
                class="btn btn-sm btn-outline-danger"
                @click="removeItem(item.id)"
                title="Remove item"
              >
                <i class="fas fa-trash"></i>
              </button>
            </div>
          </div>
        </div>

        <div v-else-if="activeTab === 'furniture'" class="category-items">
          <div 
            v-for="item in costBreakdown.furniture"
            :key="item.id"
            class="cost-item"
          >
            <div class="item-info">
              <div class="item-name">{{ item.name }}</div>
              <div class="item-description">{{ item.description }}</div>
              <div class="item-specs" v-if="item.specifications">
                <span 
                  v-for="spec in item.specifications.slice(0, 2)"
                  :key="spec"
                  class="spec-tag"
                >
                  {{ spec }}
                </span>
              </div>
            </div>
            <div class="item-quantity">
              <input 
                v-model.number="item.quantity"
                type="number"
                min="0"
                step="1"
                class="quantity-input"
                @change="updateItemQuantity(item.id, item.quantity)"
              />
              <span class="quantity-unit">pcs</span>
            </div>
            <div class="item-price">
              <div class="unit-price">${{ item.unitPrice.toFixed(2) }}/pc</div>
              <div class="total-price">{{ formatCurrency(item.totalPrice) }}</div>
            </div>
            <div class="item-actions">
              <button 
                class="btn btn-sm btn-outline-danger"
                @click="removeItem(item.id)"
                title="Remove item"
              >
                <i class="fas fa-trash"></i>
              </button>
            </div>
          </div>
        </div>

        <div v-else-if="activeTab === 'lighting'" class="category-items">
          <div 
            v-for="item in costBreakdown.lighting"
            :key="item.id"
            class="cost-item"
          >
            <div class="item-info">
              <div class="item-name">{{ item.name }}</div>
              <div class="item-description">{{ item.description }}</div>
              <div class="item-specs" v-if="item.specifications">
                <span 
                  v-for="spec in item.specifications.slice(0, 2)"
                  :key="spec"
                  class="spec-tag"
                >
                  {{ spec }}
                </span>
              </div>
            </div>
            <div class="item-quantity">
              <input 
                v-model.number="item.quantity"
                type="number"
                min="0"
                step="1"
                class="quantity-input"
                @change="updateItemQuantity(item.id, item.quantity)"
              />
              <span class="quantity-unit">pcs</span>
            </div>
            <div class="item-price">
              <div class="unit-price">${{ item.unitPrice.toFixed(2) }}/pc</div>
              <div class="total-price">{{ formatCurrency(item.totalPrice) }}</div>
            </div>
            <div class="item-actions">
              <button 
                class="btn btn-sm btn-outline-danger"
                @click="removeItem(item.id)"
                title="Remove item"
              >
                <i class="fas fa-trash"></i>
              </button>
            </div>
          </div>
        </div>

        <div v-else-if="activeTab === 'fees'" class="fees-breakdown">
          <div class="fee-item">
            <div class="fee-name">Subtotal</div>
            <div class="fee-value">{{ formatCurrency(costBreakdown.subtotal) }}</div>
          </div>
          <div class="fee-item">
            <div class="fee-name">Tax ({{ calculatorSettings.taxRate }}%)</div>
            <div class="fee-value">{{ formatCurrency(costBreakdown.tax) }}</div>
          </div>
          <div class="fee-item">
            <div class="fee-name">Shipping ({{ calculatorSettings.shippingRate }}%)</div>
            <div class="fee-value">{{ formatCurrency(costBreakdown.shipping) }}</div>
          </div>
          <div class="fee-item">
            <div class="fee-name">Installation ({{ calculatorSettings.installationRate }}%)</div>
            <div class="fee-value">{{ formatCurrency(costBreakdown.installation) }}</div>
          </div>
          <div class="fee-item total">
            <div class="fee-name">Total</div>
            <div class="fee-value">{{ formatCurrency(costBreakdown.total) }}</div>
          </div>
        </div>
      </div>
    </div>

    <!-- Cost Range Estimate -->
    <div class="cost-estimates">
      <h4>Cost Range Estimate</h4>
      <div class="estimate-range">
        <div class="estimate-item low">
          <div class="estimate-label">Conservative</div>
          <div class="estimate-value">{{ formatCurrency(costRange.low) }}</div>
          <div class="estimate-desc">Base materials & standard installation</div>
        </div>
        <div class="estimate-item medium active">
          <div class="estimate-label">Realistic</div>
          <div class="estimate-value">{{ formatCurrency(costRange.medium) }}</div>
          <div class="estimate-desc">Current selections & quality</div>
        </div>
        <div class="estimate-item high">
          <div class="estimate-label">Premium</div>
          <div class="estimate-value">{{ formatCurrency(costRange.high) }}</div>
          <div class="estimate-desc">Upgraded materials & premium finishes</div>
        </div>
      </div>
    </div>

    <!-- Settings Dialog -->
    <div v-if="showSettings" class="modal-overlay" @click="showSettings = false">
      <div class="modal-content" @click.stop>
        <div class="modal-header">
          <h4>Calculator Settings</h4>
          <button class="btn-close" @click="showSettings = false">
            <i class="fas fa-times"></i>
          </button>
        </div>
        
        <div class="modal-body">
          <div class="settings-form">
            <div class="form-group">
              <label>Tax Rate (%)</label>
              <input 
                v-model.number="calculatorSettings.taxRate"
                type="number"
                min="0"
                max="30"
                step="0.1"
                class="form-control"
              />
            </div>
            
            <div class="form-group">
              <label>Shipping Rate (%)</label>
              <input 
                v-model.number="calculatorSettings.shippingRate"
                type="number"
                min="0"
                max="20"
                step="0.1"
                class="form-control"
              />
            </div>
            
            <div class="form-group">
              <label>Installation Rate (%)</label>
              <input 
                v-model.number="calculatorSettings.installationRate"
                type="number"
                min="0"
                max="50"
                step="0.1"
                class="form-control"
              />
            </div>
            
            <div class="form-group">
              <label>Labor Rate ($/hour)</label>
              <input 
                v-model.number="calculatorSettings.laborRate"
                type="number"
                min="20"
                max="200"
                step="5"
                class="form-control"
              />
            </div>
            
            <div class="form-group">
              <label>Region</label>
              <select v-model="calculatorSettings.region" class="form-control">
                <option value="US">United States</option>
                <option value="CA">Canada</option>
                <option value="UK">United Kingdom</option>
                <option value="AU">Australia</option>
              </select>
            </div>
          </div>
        </div>
        
        <div class="modal-footer">
          <button class="btn btn-secondary" @click="resetSettings">
            Reset to Defaults
          </button>
          <button class="btn btn-primary" @click="saveSettings">
            Save Settings
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, watch } from 'vue'
import { CostCalculator, type CostItem, type CostBreakdown, type CostCalculatorSettings } from '@/utils/CostCalculator'

interface Props {
  customizations?: any
  autoUpdate?: boolean
}

interface Emits {
  (e: 'costUpdate', cost: number): void
  (e: 'breakdownUpdate', breakdown: CostBreakdown): void
}

const props = withDefaults(defineProps<Props>(), {
  autoUpdate: true
})

const emit = defineEmits<Emits>()

// Reactive state
const calculator = ref<CostCalculator>()
const costBreakdown = ref<CostBreakdown>({
  materials: [],
  furniture: [],
  lighting: [],
  labor: [],
  other: [],
  subtotal: 0,
  tax: 0,
  shipping: 0,
  installation: 0,
  total: 0
})

const calculatorSettings = ref<CostCalculatorSettings>({
  taxRate: 8.25,
  shippingRate: 5.0,
  installationRate: 15.0,
  laborRate: 75,
  markup: 20.0,
  currency: 'USD',
  region: 'US'
})

const activeTab = ref('materials')
const showSettings = ref(false)
const savings = ref(0)

// Computed properties
const breakdownTabs = computed(() => [
  { id: 'materials', name: 'Materials', icon: 'fas fa-palette' },
  { id: 'furniture', name: 'Furniture', icon: 'fas fa-couch' },
  { id: 'lighting', name: 'Lighting', icon: 'fas fa-lightbulb' },
  { id: 'fees', name: 'Fees & Taxes', icon: 'fas fa-receipt' }
])

const chartCategories = computed(() => {
  const total = costBreakdown.value.total
  if (total === 0) return []
  
  const categories = [
    { 
      name: 'Materials', 
      value: costBreakdown.value.materials.reduce((sum, item) => sum + item.totalPrice, 0),
      color: '#2196f3' 
    },
    { 
      name: 'Furniture', 
      value: costBreakdown.value.furniture.reduce((sum, item) => sum + item.totalPrice, 0),
      color: '#4caf50' 
    },
    { 
      name: 'Lighting', 
      value: costBreakdown.value.lighting.reduce((sum, item) => sum + item.totalPrice, 0),
      color: '#ff9800' 
    },
    { 
      name: 'Fees', 
      value: costBreakdown.value.tax + costBreakdown.value.shipping + costBreakdown.value.installation,
      color: '#9c27b0' 
    }
  ]
  
  return categories.map(cat => ({
    ...cat,
    percentage: (cat.value / total) * 100
  })).filter(cat => cat.value > 0)
})

const costRange = computed(() => {
  if (!calculator.value) {
    return { low: 0, medium: 0, high: 0 }
  }
  return calculator.value.getCostEstimateRange()
})

// Methods
const initializeCalculator = () => {
  calculator.value = new CostCalculator(calculatorSettings.value)
  updateCostBreakdown()
}

const updateCostBreakdown = () => {
  if (!calculator.value) return
  
  costBreakdown.value = calculator.value.getCostBreakdown()
  emit('costUpdate', costBreakdown.value.total)
  emit('breakdownUpdate', costBreakdown.value)
}

const getCategoryCost = (category: string): number => {
  switch (category) {
    case 'materials':
      return costBreakdown.value.materials.reduce((sum, item) => sum + item.totalPrice, 0)
    case 'furniture':
      return costBreakdown.value.furniture.reduce((sum, item) => sum + item.totalPrice, 0)
    case 'lighting':
      return costBreakdown.value.lighting.reduce((sum, item) => sum + item.totalPrice, 0)
    case 'fees':
      return costBreakdown.value.tax + costBreakdown.value.shipping + costBreakdown.value.installation
    default:
      return 0
  }
}

const updateItemQuantity = (itemId: string, quantity: number) => {
  if (calculator.value) {
    calculator.value.updateQuantity(itemId, quantity)
    updateCostBreakdown()
  }
}

const removeItem = (itemId: string) => {
  if (calculator.value) {
    calculator.value.removeItem(itemId)
    updateCostBreakdown()
  }
}

const refreshCalculation = () => {
  updateCostBreakdown()
}

const exportBreakdown = () => {
  const data = {
    breakdown: costBreakdown.value,
    settings: calculatorSettings.value,
    exportDate: new Date().toISOString()
  }
  
  const dataStr = JSON.stringify(data, null, 2)
  const dataUri = 'data:application/json;charset=utf-8,'+ encodeURIComponent(dataStr)
  
  const exportFileDefaultName = `cost-breakdown-${new Date().toISOString().split('T')[0]}.json`
  
  const linkElement = document.createElement('a')
  linkElement.setAttribute('href', dataUri)
  linkElement.setAttribute('download', exportFileDefaultName)
  linkElement.click()
}

const saveSettings = () => {
  if (calculator.value) {
    calculator.value.updateSettings(calculatorSettings.value)
    updateCostBreakdown()
  }
  showSettings.value = false
  
  // Save to localStorage
  localStorage.setItem('cost-calculator-settings', JSON.stringify(calculatorSettings.value))
}

const resetSettings = () => {
  calculatorSettings.value = {
    taxRate: 8.25,
    shippingRate: 5.0,
    installationRate: 15.0,
    laborRate: 75,
    markup: 20.0,
    currency: 'USD',
    region: 'US'
  }
}

const loadSettings = () => {
  try {
    const stored = localStorage.getItem('cost-calculator-settings')
    if (stored) {
      calculatorSettings.value = JSON.parse(stored)
    }
  } catch (error) {
    console.error('Error loading calculator settings:', error)
  }
}

const formatCurrency = (amount: number): string => {
  return calculator.value ? calculator.value.formatCurrency(amount) : `$${amount.toFixed(2)}`
}

// Add customization items to calculator
const processCustomizations = (customizations: any) => {
  if (!calculator.value || !customizations) return
  
  // Process material changes
  if (customizations.materials) {
    Object.entries(customizations.materials).forEach(([materialId, data]: [string, any]) => {
      const area = data.area || 100 // Default area
      const roomType = data.roomType || 'living'
      try {
        const costItem = calculator.value!.calculateMaterialCost(materialId, area, roomType)
        calculator.value!.addItem(costItem)
      } catch (error) {
        console.warn(`Could not calculate cost for material ${materialId}:`, error)
      }
    })
  }
  
  // Process furniture changes
  if (customizations.furniture) {
    customizations.furniture.forEach((furniture: any) => {
      try {
        const costItem = calculator.value!.calculateFurnitureCost(
          furniture.type || 'chair',
          furniture.style || 'modern',
          furniture.material || 'wood'
        )
        calculator.value!.addItem(costItem)
      } catch (error) {
        console.warn(`Could not calculate cost for furniture:`, error)
      }
    })
  }
  
  // Process lighting changes
  if (customizations.lighting) {
    customizations.lighting.forEach((light: any) => {
      try {
        const costItem = calculator.value!.calculateLightingCost(
          light.type || 'ceiling-light',
          light.quantity || 1,
          light.smart || false
        )
        calculator.value!.addItem(costItem)
      } catch (error) {
        console.warn(`Could not calculate cost for lighting:`, error)
      }
    })
  }
  
  updateCostBreakdown()
}

// Watch for customization changes
watch(() => props.customizations, (newCustomizations) => {
  if (props.autoUpdate && calculator.value) {
    calculator.value.clear()
    processCustomizations(newCustomizations)
  }
}, { deep: true })

// Lifecycle
onMounted(() => {
  loadSettings()
  initializeCalculator()
  
  if (props.customizations) {
    processCustomizations(props.customizations)
  }
})

// Expose methods for parent component
defineExpose({
  addItem: (item: Omit<CostItem, 'totalPrice'>) => {
    if (calculator.value) {
      calculator.value.addItem(item)
      updateCostBreakdown()
    }
  },
  removeItem,
  updateItemQuantity,
  getCostBreakdown: () => costBreakdown.value,
  getTotalCost: () => costBreakdown.value.total,
  clear: () => {
    if (calculator.value) {
      calculator.value.clear()
      updateCostBreakdown()
    }
  },
  exportItems: () => calculator.value?.exportItems() || [],
  importItems: (items: CostItem[]) => {
    if (calculator.value) {
      calculator.value.importItems(items)
      updateCostBreakdown()
    }
  }
})
</script>

<style scoped>
.cost-calculator {
  background: white;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
}

.calculator-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding-bottom: 15px;
  border-bottom: 2px solid #f8f9fa;
}

.calculator-header h3 {
  margin: 0;
  color: #2c3e50;
  font-weight: 600;
}

.calculator-controls {
  display: flex;
  gap: 8px;
}

.cost-summary {
  margin-bottom: 25px;
}

.summary-cards {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 15px;
}

.summary-card {
  display: flex;
  align-items: center;
  gap: 15px;
  padding: 20px;
  background: #f8f9fa;
  border-radius: 12px;
  border: 2px solid transparent;
  transition: all 0.2s ease;
}

.summary-card:hover {
  border-color: #e3f2fd;
  background: white;
  box-shadow: 0 4px 12px rgba(33, 150, 243, 0.1);
}

.summary-card.total-cost {
  background: linear-gradient(135deg, #2196f3, #1976d2);
  color: white;
}

.card-icon {
  width: 50px;
  height: 50px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
}

.summary-card:not(.total-cost) .card-icon {
  background: white;
  color: #2196f3;
}

.summary-card.total-cost .card-icon {
  background: rgba(255, 255, 255, 0.2);
  color: white;
}

.card-icon.materials {
  color: #2196f3;
}

.card-icon.furniture {
  color: #4caf50;
}

.card-icon.lighting {
  color: #ff9800;
}

.card-content {
  flex: 1;
}

.card-title {
  font-size: 14px;
  margin-bottom: 5px;
}

.summary-card:not(.total-cost) .card-title {
  color: #6c757d;
}

.card-value {
  font-size: 24px;
  font-weight: 700;
  margin-bottom: 2px;
}

.card-subtitle {
  font-size: 12px;
}

.summary-card:not(.total-cost) .card-subtitle {
  color: #6c757d;
}

.savings {
  color: #28a745;
  font-weight: 500;
}

.cost-chart {
  margin-bottom: 25px;
}

.cost-chart h4 {
  margin: 0 0 15px 0;
  color: #2c3e50;
}

.chart-container {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.chart-bars {
  display: flex;
  align-items: end;
  height: 150px;
  gap: 10px;
  padding: 10px;
  background: #f8f9fa;
  border-radius: 8px;
}

.chart-bar {
  flex: 1;
  min-height: 20px;
  border-radius: 4px 4px 0 0;
  position: relative;
  display: flex;
  align-items: start;
  justify-content: center;
  padding-top: 5px;
  transition: all 0.3s ease;
}

.chart-bar:hover {
  opacity: 0.8;
  transform: scale(1.05);
}

.bar-label {
  color: white;
  font-size: 12px;
  font-weight: 500;
  text-shadow: 0 1px 2px rgba(0, 0, 0, 0.5);
}

.chart-labels {
  display: flex;
  justify-content: space-around;
  gap: 10px;
}

.chart-label {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  color: #2c3e50;
}

.label-color {
  width: 12px;
  height: 12px;
  border-radius: 2px;
}

.detailed-breakdown {
  margin-bottom: 25px;
}

.breakdown-tabs {
  display: flex;
  gap: 5px;
  border-bottom: 2px solid #f8f9fa;
  margin-bottom: 20px;
}

.breakdown-tab {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 12px 20px;
  border: none;
  background: none;
  color: #6c757d;
  cursor: pointer;
  border-radius: 8px 8px 0 0;
  transition: all 0.2s ease;
}

.breakdown-tab:hover {
  background: #f8f9fa;
  color: #2c3e50;
}

.breakdown-tab.active {
  background: #2196f3;
  color: white;
}

.tab-cost {
  margin-left: auto;
  font-size: 14px;
  font-weight: 500;
}

.breakdown-content {
  min-height: 200px;
}

.category-items {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.cost-item {
  display: flex;
  align-items: center;
  gap: 15px;
  padding: 15px;
  background: #f8f9fa;
  border-radius: 8px;
  border: 2px solid transparent;
  transition: all 0.2s ease;
}

.cost-item:hover {
  border-color: #e3f2fd;
  background: white;
}

.item-info {
  flex: 1;
}

.item-name {
  font-weight: 500;
  color: #2c3e50;
  margin-bottom: 4px;
}

.item-description {
  font-size: 14px;
  color: #6c757d;
  margin-bottom: 8px;
}

.item-specs {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.spec-tag {
  padding: 2px 8px;
  background: white;
  border-radius: 12px;
  font-size: 12px;
  color: #6c757d;
  border: 1px solid #dee2e6;
}

.item-quantity {
  display: flex;
  align-items: center;
  gap: 5px;
}

.quantity-input {
  width: 70px;
  padding: 5px 8px;
  border: 2px solid #dee2e6;
  border-radius: 4px;
  text-align: center;
}

.quantity-input:focus {
  outline: none;
  border-color: #2196f3;
}

.quantity-unit {
  font-size: 12px;
  color: #6c757d;
}

.item-price {
  text-align: right;
  min-width: 100px;
}

.unit-price {
  font-size: 12px;
  color: #6c757d;
  margin-bottom: 2px;
}

.total-price {
  font-size: 16px;
  font-weight: 600;
  color: #2c3e50;
}

.item-actions {
  display: flex;
  gap: 5px;
}

.fees-breakdown {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.fee-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px 0;
  border-bottom: 1px solid #f0f0f0;
}

.fee-item.total {
  border-top: 2px solid #dee2e6;
  border-bottom: none;
  font-weight: 600;
  font-size: 18px;
  color: #2c3e50;
}

.fee-name {
  color: #6c757d;
}

.fee-value {
  font-weight: 500;
  color: #2c3e50;
}

.cost-estimates {
  margin-bottom: 25px;
}

.cost-estimates h4 {
  margin: 0 0 15px 0;
  color: #2c3e50;
}

.estimate-range {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 15px;
}

.estimate-item {
  padding: 20px;
  background: #f8f9fa;
  border-radius: 12px;
  text-align: center;
  border: 2px solid transparent;
  transition: all 0.2s ease;
}

.estimate-item:hover {
  border-color: #e3f2fd;
  background: white;
}

.estimate-item.active {
  background: #e3f2fd;
  border-color: #2196f3;
}

.estimate-label {
  font-size: 14px;
  color: #6c757d;
  margin-bottom: 5px;
}

.estimate-value {
  font-size: 20px;
  font-weight: 700;
  color: #2c3e50;
  margin-bottom: 5px;
}

.estimate-desc {
  font-size: 12px;
  color: #6c757d;
}

/* Modal styles */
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

.settings-form {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.form-group {
  display: flex;
  flex-direction: column;
  gap: 5px;
}

.form-group label {
  font-weight: 500;
  color: #2c3e50;
}

.form-control {
  padding: 10px 12px;
  border: 2px solid #e9ecef;
  border-radius: 6px;
  transition: border-color 0.2s ease;
}

.form-control:focus {
  outline: none;
  border-color: #2196f3;
}

/* Responsive design */
@media (max-width: 768px) {
  .cost-calculator {
    padding: 15px;
  }
  
  .calculator-header {
    flex-direction: column;
    gap: 15px;
    align-items: stretch;
  }
  
  .calculator-controls {
    justify-content: center;
  }
  
  .summary-cards {
    grid-template-columns: 1fr;
    gap: 10px;
  }
  
  .breakdown-tabs {
    flex-direction: column;
    gap: 5px;
  }
  
  .breakdown-tab {
    justify-content: space-between;
  }
  
  .cost-item {
    flex-direction: column;
    align-items: stretch;
    gap: 10px;
  }
  
  .item-quantity {
    justify-content: center;
  }
  
  .item-price {
    text-align: center;
  }
  
  .estimate-range {
    grid-template-columns: 1fr;
    gap: 10px;
  }
}
</style>