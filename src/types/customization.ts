import type { Feature } from './house'

export interface Customization {
  id?: number
  userId: number
  houseId: number
  selectedFeatures: SelectedFeature[]
  totalPrice: number
  createdAt?: string
}

export interface SelectedFeature {
  feature: Feature
  quantity: number
}

export interface CustomizationSummary {
  basePrice: number
  featuresPrice: number
  totalPrice: number
  features: SelectedFeature[]
}
