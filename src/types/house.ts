export interface House {
  id: number
  title: string
  description: string
  basePrice: number
  size: number
  type: 'new' | 'used'
  location: string
  lat?: number
  lng?: number
  status: 'available' | 'sold' | 'reserved'
  discount: number
  images: HouseImage[]
  features: string[]
  createdAt: string
}

export interface HouseImage {
  id: number
  houseId: number
  imageUrl: string
}

export interface HouseFilter {
  keyword?: string
  minPrice?: number
  maxPrice?: number
  minSize?: number
  maxSize?: number
  type?: 'new' | 'used' | 'all'
  location?: string
}

export interface Feature {
  id: number
  name: string
  price: number
  category: 'room' | 'bathroom' | 'outdoor' | 'smart' | 'interior'
  description?: string
}
