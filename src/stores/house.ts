import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { houseAPI, type House, type HouseSearchParams, type HouseSearchResponse } from '@/api/houses'

export interface HouseFilters {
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

export const useHouseStore = defineStore('house', () => {
  // State
  const houses = ref<House[]>([])
  const currentHouse = ref<House | null>(null)
  const featuredHouses = ref<House[]>([])
  const searchResults = ref<HouseSearchResponse | null>(null)
  const isLoading = ref(false)
  const isLoadingDetails = ref(false)
  const error = ref<string | null>(null)
  
  const filters = ref<HouseFilters>({
    search: '',
    propertyType: [],
    minPrice: undefined,
    maxPrice: undefined,
    bedrooms: [],
    bathrooms: [],
    city: '',
    state: '',
    features: [],
    featured: undefined,
    sortBy: 'created',
    sortOrder: 'desc'
  })

  const pagination = ref({
    page: 0,
    size: 12,
    totalElements: 0,
    totalPages: 0
  })

  // Getters
  const hasHouses = computed(() => houses.value.length > 0)
  const hasMorePages = computed(() => pagination.value.page < pagination.value.totalPages - 1)
  const filteredHouseCount = computed(() => searchResults.value?.totalElements || 0)

  // Actions
  const searchHouses = async (params: HouseSearchParams = {}, append = false) => {
    isLoading.value = true
    error.value = null

    try {
      const searchParams = {
        ...filters.value,
        ...params,
        page: params.page || 0,
        size: params.size || pagination.value.size
      }

      const response = await houseAPI.searchHouses(searchParams)
      
      searchResults.value = response
      
      if (append) {
        houses.value = [...houses.value, ...response.content]
      } else {
        houses.value = response.content
      }

      pagination.value = {
        page: response.number,
        size: response.size,
        totalElements: response.totalElements,
        totalPages: response.totalPages
      }

      return response
    } catch (err: any) {
      error.value = err.response?.data?.message || 'Failed to search houses'
      throw err
    } finally {
      isLoading.value = false
    }
  }

  const fetchFeaturedHouses = async (limit = 6) => {
    isLoading.value = true
    error.value = null

    try {
      const response = await houseAPI.getFeaturedHouses(limit)
      featuredHouses.value = response
      return response
    } catch (err: any) {
      error.value = err.response?.data?.message || 'Failed to fetch featured houses'
      throw err
    } finally {
      isLoading.value = false
    }
  }

  const fetchHouseById = async (id: number | string) => {
    isLoadingDetails.value = true
    error.value = null

    try {
      const house = await houseAPI.getHouse(id)
      currentHouse.value = house
      
      // Increment view count
      await houseAPI.incrementViewCount(typeof id === 'string' ? parseInt(id) : id)
      
      return house
    } catch (err: any) {
      error.value = err.response?.data?.message || 'Failed to fetch house details'
      throw err
    } finally {
      isLoadingDetails.value = false
    }
  }

  const fetchHouseBySlug = async (slug: string) => {
    isLoadingDetails.value = true
    error.value = null

    try {
      const house = await houseAPI.getHouseBySlug(slug)
      currentHouse.value = house
      
      // Increment view count
      await houseAPI.incrementViewCount(house.id)
      
      return house
    } catch (err: any) {
      error.value = err.response?.data?.message || 'House not found'
      throw err
    } finally {
      isLoadingDetails.value = false
    }
  }

  const loadMoreHouses = async () => {
    if (!hasMorePages.value || isLoading.value) return

    const nextPage = pagination.value.page + 1
    return await searchHouses({ page: nextPage }, true)
  }

  const toggleFavorite = async (houseId: number) => {
    try {
      const response = await houseAPI.toggleFavorite(houseId)
      
      // Update the house in the current list
      const houseIndex = houses.value.findIndex(h => h.id === houseId)
      if (houseIndex !== -1) {
        // Update favorite count (this would need to be returned from API)
        if (response.favorited) {
          houses.value[houseIndex].favoriteCount += 1
        } else {
          houses.value[houseIndex].favoriteCount -= 1
        }
      }

      // Update current house if it's the same
      if (currentHouse.value?.id === houseId) {
        if (response.favorited) {
          currentHouse.value.favoriteCount += 1
        } else {
          currentHouse.value.favoriteCount -= 1
        }
      }

      return response
    } catch (err: any) {
      error.value = err.response?.data?.message || 'Failed to update favorite'
      throw err
    }
  }

  const updateFilters = (newFilters: Partial<HouseFilters>) => {
    filters.value = { ...filters.value, ...newFilters }
  }

  const resetFilters = () => {
    filters.value = {
      search: '',
      propertyType: [],
      minPrice: undefined,
      maxPrice: undefined,
      bedrooms: [],
      bathrooms: [],
      city: '',
      state: '',
      features: [],
      featured: undefined,
      sortBy: 'created',
      sortOrder: 'desc'
    }
  }

  const clearError = () => {
    error.value = null
  }

  const addHouse = (house: House) => {
    houses.value.unshift(house)
    pagination.value.totalElements += 1
  }

  const updateHouse = (updatedHouse: House) => {
    const index = houses.value.findIndex(h => h.id === updatedHouse.id)
    if (index !== -1) {
      houses.value[index] = updatedHouse
    }
    
    if (currentHouse.value?.id === updatedHouse.id) {
      currentHouse.value = updatedHouse
    }
  }

  const removeHouse = (houseId: number) => {
    houses.value = houses.value.filter(h => h.id !== houseId)
    pagination.value.totalElements -= 1
    
    if (currentHouse.value?.id === houseId) {
      currentHouse.value = null
    }
  }

  // Initialize with featured houses
  const initialize = async () => {
    try {
      await Promise.all([
        fetchFeaturedHouses(),
        searchHouses({ page: 0, size: 12 })
      ])
    } catch (err) {
      console.error('Failed to initialize house store:', err)
    }
  }

  return {
    // State
    houses,
    currentHouse,
    featuredHouses,
    searchResults,
    isLoading,
    isLoadingDetails,
    error,
    filters,
    pagination,

    // Getters
    hasHouses,
    hasMorePages,
    filteredHouseCount,

    // Actions
    searchHouses,
    fetchFeaturedHouses,
    fetchHouseById,
    fetchHouseBySlug,
    loadMoreHouses,
    toggleFavorite,
    updateFilters,
    resetFilters,
    clearError,
    addHouse,
    updateHouse,
    removeHouse,
    initialize
  }
})
