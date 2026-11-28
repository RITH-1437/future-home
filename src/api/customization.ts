import apiClient from './client'
import { 
  Customization, 
  CustomizationPreset, 
  CostBreakdown,
  CustomizationHistoryItem 
} from '../types/3d'

// Response wrapper interface
interface ApiResponse<T> {
  success: boolean
  data?: T
  message?: string
  error?: string
}

// Customization API service
export class CustomizationAPI {
  private handleResponse<T>(response: any): T {
    if (response.data.success || response.success) {
      return response.data.data !== undefined ? response.data.data : response.data
    } else {
      throw new Error(response.data.error || 'API request failed')
    }
  }

  // Get house customization data
  async getHouseCustomization(houseId: number): Promise<Customization | null> {
    try {
      const response = await apiClient.get(
        `/houses/${houseId}/customizations`
      )
      return this.handleResponse(response)
    } catch (error: any) {
      if (error.response?.status === 404) {
        return null
      }
      throw error
    }
  }

  // Save house customization
  async saveCustomization(data: {
    houseId: number
    name?: string
    customizationState: Record<string, any>
    changeHistory: CustomizationHistoryItem[]
    totalCost: number
  }): Promise<Customization> {
    const response = await apiClient.post(
      `/houses/${data.houseId}/customizations`,
      data
    )
    return this.handleResponse(response)
  }

  // Update existing customization
  async updateCustomization(
    customizationId: number,
    updates: Partial<Customization>
  ): Promise<Customization> {
    const response = await apiClient.put(
      `/customizations/${customizationId}`,
      updates
    )
    return this.handleResponse(response)
  }

  // Delete customization
  async deleteCustomization(customizationId: number): Promise<void> {
    const response = await apiClient.delete(
      `/customizations/${customizationId}`
    )
    this.handleResponse(response)
  }

  // Get all presets with optional filters
  async getPresets(filters?: {
    category?: string
    style?: string
    isPublic?: boolean
  }): Promise<CustomizationPreset[]> {
    const params = new URLSearchParams()
    if (filters?.category) params.append('category', filters.category)
    if (filters?.style) params.append('style', filters.style)
    if (filters?.isPublic !== undefined) params.append('public', filters.isPublic.toString())

    const response = await apiClient.get(
      `/presets?${params.toString()}`
    )
    return this.handleResponse(response)
  }

  // Create new preset
  async createPreset(preset: Omit<CustomizationPreset, 'id' | 'authorId' | 'createdAt' | 'updatedAt'>): Promise<CustomizationPreset> {
    const response = await apiClient.post(
      `/presets`,
      preset
    )
    return this.handleResponse(response)
  }

  // Update preset
  async updatePreset(
    presetId: number,
    updates: Partial<CustomizationPreset>
  ): Promise<CustomizationPreset> {
    const response = await apiClient.put(
      `/presets/${presetId}`,
      updates
    )
    return this.handleResponse(response)
  }

  // Delete preset
  async deletePreset(presetId: number): Promise<void> {
    const response = await apiClient.delete(
      `/presets/${presetId}`
    )
    this.handleResponse(response)
  }

  // Calculate cost for customizations
  async calculateCost(
    customizations: Record<string, any>,
    options?: {
      houseId?: number
      region?: string
    }
  ): Promise<CostBreakdown> {
    const response = await apiClient.post(
      `/calculate-cost`,
      {
        customizations,
        houseId: options?.houseId,
        region: options?.region || 'US'
      }
    )
    return this.handleResponse(response)
  }

  // Create shareable link for customization
  async createShareLink(
    customizationId: number,
    expiresIn: number = 30
  ): Promise<{ shareUrl: string; expiresAt: Date }> {
    const response = await apiClient.post(
      `/customizations/${customizationId}/share`,
      { expiresIn }
    )
    const data: any = this.handleResponse(response)
    return {
      shareUrl: data.shareUrl,
      expiresAt: new Date(data.expiresAt)
    }
  }

  // Access shared customization
  async getSharedCustomization(token: string): Promise<Customization | null> {
    try {
      const response = await apiClient.get(
        `/shared/${token}`
      )
      return this.handleResponse(response)
    } catch (error: any) {
      if (error.response?.status === 404) {
        return null
      }
      throw error
    }
  }
}

// Export singleton instance
export const customizationAPI = new CustomizationAPI()