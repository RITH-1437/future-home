import { customizationAPI } from '../api/customization'
import { 
  Customization, 
  CustomizationPreset, 
  CostBreakdown,
  CustomizationHistoryItem 
} from '../types/3d'

// Frontend service layer that uses the API client
export class CustomizationService {
  
  // Customization management
  async getUserCustomization(houseId: number): Promise<Customization | null> {
    return customizationAPI.getHouseCustomization(houseId)
  }

  async saveCustomization(data: {
    houseId: number
    name?: string
    customizationState: Record<string, any>
    changeHistory: CustomizationHistoryItem[]
    totalCost: number
  }): Promise<Customization> {
    return customizationAPI.saveCustomization(data)
  }

  async updateCustomization(
    customizationId: number,
    updates: Partial<Customization>
  ): Promise<Customization> {
    return customizationAPI.updateCustomization(customizationId, updates)
  }

  async deleteCustomization(customizationId: number): Promise<void> {
    return customizationAPI.deleteCustomization(customizationId)
  }

  // Preset management
  async getPresets(filters?: {
    category?: string
    style?: string
    isPublic?: boolean
  }): Promise<CustomizationPreset[]> {
    return customizationAPI.getPresets(filters)
  }

  async createPreset(preset: Omit<CustomizationPreset, 'id' | 'authorId' | 'createdAt' | 'updatedAt'>): Promise<CustomizationPreset> {
    return customizationAPI.createPreset(preset)
  }

  async updatePreset(
    presetId: number,
    updates: Partial<CustomizationPreset>
  ): Promise<CustomizationPreset> {
    return customizationAPI.updatePreset(presetId, updates)
  }

  async deletePreset(presetId: number): Promise<void> {
    return customizationAPI.deletePreset(presetId)
  }

  // Cost calculation
  async calculateCost(
    customizations: Record<string, any>,
    options?: {
      houseId?: number
      region?: string
    }
  ): Promise<CostBreakdown> {
    return customizationAPI.calculateCost(customizations, options)
  }

  // Sharing functionality
  async createShareLink(
    customizationId: number,
    expiresIn: number = 30
  ): Promise<{ shareUrl: string; expiresAt: Date }> {
    return customizationAPI.createShareLink(customizationId, expiresIn)
  }

  async getSharedCustomization(token: string): Promise<Customization | null> {
    return customizationAPI.getSharedCustomization(token)
  }
}

// Export singleton instance
export const customizationService = new CustomizationService()