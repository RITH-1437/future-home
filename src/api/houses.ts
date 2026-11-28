import apiClient from './client'

// House related interfaces
export interface House {
  id: number
  uuid: string
  title: string
  description?: string
  propertyType: 'VILLA' | 'CONDO' | 'TOWNHOUSE' | 'APARTMENT'
  status: 'AVAILABLE' | 'PENDING' | 'SOLD' | 'DRAFT'
  basePrice: number
  currency: string
  bedrooms: number
  bathrooms: number
  squareFeet?: number
  lotSizeAcres?: number
  yearBuilt?: number
  garageSpaces: number
  addressLine1: string
  addressLine2?: string
  city: string
  state: string
  country: string
  postalCode: string
  latitude?: number
  longitude?: number
  slug?: string
  metaTitle?: string
  metaDescription?: string
  featured: boolean
  featuredUntil?: string
  has3dModel: boolean
  modelUrl?: string
  virtualTourUrl?: string
  videoTourUrl?: string
  viewCount: number
  favoriteCount: number
  inquiryCount: number
  createdAt: string
  updatedAt: string
  publishedAt?: string
  images?: HouseImage[]
  features?: string[]
}

export interface HouseImage {
  id: number
  imageUrl: string
  thumbnailUrl?: string
  altText?: string
  caption?: string
  imageType: 'GENERAL' | 'EXTERIOR' | 'INTERIOR' | 'FLOOR_PLAN'
  roomType?: string
  sortOrder: number
  isPrimary: boolean
}

export interface HouseSearchParams {
  page?: number
  size?: number
  search?: string
  propertyType?: string[]
  status?: string
  minPrice?: number
  maxPrice?: number
  bedrooms?: number[]
  bathrooms?: number[]
  city?: string
  state?: string
  features?: string[]
  featured?: boolean
  sortBy?: 'price' | 'created' | 'updated' | 'featured'
  sortOrder?: 'asc' | 'desc'
}

export interface HouseSearchResponse {
  content: House[]
  totalElements: number
  totalPages: number
  size: number
  number: number
  first: boolean
  last: boolean
}

export const houseAPI = {
  async searchHouses(params: HouseSearchParams = {}): Promise<HouseSearchResponse> {
    const response = await apiClient.get('/houses/search', { params })
    const data = response.data
    return {
      content: data.houses || [],
      totalElements: data.totalItems || 0,
      totalPages: data.totalPages || 0,
      size: data.size || 20,
      number: data.currentPage || 0,
      first: (data.currentPage || 0) === 0,
      last: !data.hasNext
    }
  },

  async getHouse(id: number | string): Promise<House> {
    const response = await apiClient.get(`/houses/${id}`)
    const { house, images } = response.data
    return { ...house, images }
  },

  async getHouseBySlug(slug: string): Promise<House> {
    const response = await apiClient.get(`/houses/slug/${slug}`)
    const { house, images } = response.data
    return { ...house, images }
  },

  async getFeaturedHouses(limit: number = 6): Promise<House[]> {
    const response = await apiClient.get('/houses/featured', {
      params: { limit }
    })
    return response.data.houses || []
  },

  async getSimilarHouses(houseId: number | string, limit: number = 4): Promise<House[]> {
    const response = await apiClient.get(`/houses/${houseId}/similar`, {
      params: { limit }
    })
    return response.data.houses || []
  },

  async getHouseImages(houseId: number): Promise<HouseImage[]> {
    const response = await apiClient.get(`/houses/${houseId}/images`)
    return response.data.images || []
  },

  async incrementViewCount(_houseId: number): Promise<void> {
    // Handled automatically by backend getHouse and getHouseBySlug
  },

  async toggleFavorite(_houseId: number): Promise<{ favorited: boolean }> {
    // Mocked as backend doesn't seem to implement /favorite endpoint yet
    return { favorited: true }
  },

  // Admin only endpoints
  async createHouse(houseData: Partial<House>): Promise<House> {
    const response = await apiClient.post('/houses', houseData)
    return response.data.house || response.data
  },

  async updateHouse(id: number, houseData: Partial<House>): Promise<House> {
    const response = await apiClient.put(`/houses/${id}`, houseData)
    return response.data.house || response.data
  },

  async deleteHouse(id: number): Promise<void> {
    await apiClient.delete(`/houses/${id}`)
  },

  async uploadHouseImages(houseId: number, images: File[]): Promise<HouseImage[]> {
    const formData = new FormData()
    images.forEach((image, _index) => {
      formData.append(`images`, image)
    })

    const response = await apiClient.post(`/houses/${houseId}/images`, formData, {
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    })
    return response.data.image ? [response.data.image] : response.data
  }
}