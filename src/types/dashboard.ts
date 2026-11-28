export interface DashboardStats {
  totalHouses: number
  soldHouses: number
  availableHouses: number
  pendingPayments: number
  totalRevenue: number
  monthlyRevenue: number
  activeInstallments: number
  pendingMessages: number
}

export interface RevenueData {
  month: string
  revenue: number
}

export interface HouseSalesData {
  houseTitle: string
  soldCount: number
}
