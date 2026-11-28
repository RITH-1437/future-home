import apiClient from './client'

export interface ReportsData {
  prices: {
    minPrice: number
    maxPrice: number
    averagePrice: number
  }
  status: {
    available: number
    pending: number
    sold: number
    draft: number
  }
  propertyTypes: Record<string, number>
  totalHouses: number
  dateRange: DateRange
}

export type DateRange = '7d' | '30d' | '90d' | 'all'

const dateRangeToDays: Record<DateRange, number | null> = {
  '7d': 7,
  '30d': 30,
  '90d': 90,
  all: null
}

const toNumber = (value: unknown): number => {
  const n = Number(value)
  return Number.isFinite(n) ? n : 0
}

export const reportsAPI = {
  async getReportsData(dateRange: DateRange = 'all'): Promise<ReportsData> {
    const days = dateRangeToDays[dateRange]
    const searchParams = {
      page: 0,
      size: 1,
      sort: 'createdAt',
      direction: 'desc'
    }

    const recentParams = days === null
      ? searchParams
      : { ...searchParams, createdWithinDays: days }

    const [pricesRes, statusRes, propertyTypesRes, housesRes] = await Promise.all([
      apiClient.get('/houses/statistics/prices'),
      apiClient.get('/houses/statistics/status'),
      apiClient.get('/houses/statistics/property-types'),
      apiClient.get('/houses/search', { params: recentParams })
    ])

    const prices = pricesRes.data || {}
    const status = statusRes.data || {}

    return {
      prices: {
        minPrice: toNumber(prices.minPrice),
        maxPrice: toNumber(prices.maxPrice),
        averagePrice: toNumber(prices.averagePrice)
      },
      status: {
        available: toNumber(status.available),
        pending: toNumber(status.pending),
        sold: toNumber(status.sold),
        draft: toNumber(status.draft)
      },
      propertyTypes: propertyTypesRes.data || {},
      totalHouses: toNumber(housesRes.data?.totalItems),
      dateRange
    }
  }
}
