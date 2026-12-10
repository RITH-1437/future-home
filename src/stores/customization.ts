import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import type { Customization, SelectedFeature, CustomizationSummary } from '@/types/customization'
import type { Feature } from '@/types/house'
import { customizationService } from '@/services/customizationService'

export const useCustomizationStore = defineStore('customization', () => {
  const currentCustomization = ref<Customization | null>(null)
  const selectedFeatures = ref<SelectedFeature[]>([])
  const basePrice = ref(0)

  // Mock features data
  const availableFeatures: Feature[] = [
    { id: 1, name: 'Extra Bedroom', price: 25000, category: 'room', description: 'Add an additional bedroom' },
    { id: 2, name: 'Extra Bathroom', price: 15000, category: 'bathroom', description: 'Add an additional bathroom' },
    { id: 3, name: 'Balcony', price: 8000, category: 'outdoor', description: 'Private balcony with city view' },
    { id: 4, name: 'Garage', price: 20000, category: 'outdoor', description: 'Two-car garage' },
    { id: 5, name: 'Air Conditioning', price: 5000, category: 'smart', description: 'Central AC system' },
    { id: 6, name: 'Solar Panels', price: 18000, category: 'smart', description: 'Eco-friendly solar energy' },
    { id: 7, name: 'Security System', price: 3500, category: 'smart', description: 'Full home security with cameras' },
    { id: 8, name: 'Premium Kitchen', price: 12000, category: 'interior', description: 'Luxury kitchen upgrade' },
    { id: 9, name: 'Hardwood Flooring', price: 9000, category: 'interior', description: 'Premium hardwood floors' },
    { id: 10, name: 'Smart Home System', price: 7500, category: 'smart', description: 'IoT-enabled home automation' }
  ]

  const totalPrice = computed(() => {
    const featuresPrice = selectedFeatures.value.reduce((sum, sf) => {
      return sum + (sf.feature.price * sf.quantity)
    }, 0)
    return basePrice.value + featuresPrice
  })

  const customizationSummary = computed<CustomizationSummary>(() => {
    const featuresPrice = selectedFeatures.value.reduce((sum, sf) => {
      return sum + (sf.feature.price * sf.quantity)
    }, 0)
    return {
      basePrice: basePrice.value,
      featuresPrice,
      totalPrice: totalPrice.value,
      features: selectedFeatures.value
    }
  })

  const initCustomization = (_houseId: number, price: number) => {
    basePrice.value = price
    selectedFeatures.value = []
  }

  const addFeature = (feature: Feature, quantity: number = 1) => {
    const existing = selectedFeatures.value.find(sf => sf.feature.id === feature.id)
    if (existing) {
      existing.quantity += quantity
    } else {
      selectedFeatures.value.push({ feature, quantity })
    }
  }

  const removeFeature = (featureId: number) => {
    selectedFeatures.value = selectedFeatures.value.filter(sf => sf.feature.id !== featureId)
  }

  const updateFeatureQuantity = (featureId: number, quantity: number) => {
    const feature = selectedFeatures.value.find(sf => sf.feature.id === featureId)
    if (feature) {
      if (quantity <= 0) {
        removeFeature(featureId)
      } else {
        feature.quantity = quantity
      }
    }
  }

  const clearCustomization = () => {
    selectedFeatures.value = []
    basePrice.value = 0
    currentCustomization.value = null
  }

  const saveCustomization = async (userId: number, houseId: number) => {
    const customizationState = {
      basePrice: basePrice.value,
      features: selectedFeatures.value.map(({ feature, quantity }) => ({
        id: feature.id,
        name: feature.name,
        price: feature.price,
        quantity
      }))
    }

    const saved = await customizationService.saveCustomization({
      houseId,
      name: `Customization ${new Date().toLocaleString()}`,
      customizationState,
      changeHistory: [],
      totalCost: totalPrice.value
    })

    const customization: Customization = {
      id: saved.id,
      userId,
      houseId,
      selectedFeatures: selectedFeatures.value.map(sf => ({ ...sf })),
      totalPrice: saved.totalCost ?? totalPrice.value,
      createdAt: saved.createdAt ? new Date(saved.createdAt).toISOString() : new Date().toISOString()
    }

    currentCustomization.value = customization
    return customization
  }

  return {
    currentCustomization,
    selectedFeatures,
    basePrice,
    availableFeatures,
    totalPrice,
    customizationSummary,
    initCustomization,
    addFeature,
    removeFeature,
    updateFeatureQuantity,
    clearCustomization,
    saveCustomization
  }
})
