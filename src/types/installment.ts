export interface Installment {
  id: number
  userId: number
  houseId: number
  customizationId: number
  totalAmount: number
  paidAmount: number
  remainingAmount: number
  monthlyDue: number
  expiryDate: string
  status: 'pending' | 'approved' | 'active' | 'completed' | 'cancelled'
  createdAt: string
}

export interface Payment {
  id: number
  installmentId: number
  amount: number
  paymentDate: string
  method: string
  status: 'success' | 'failed' | 'pending'
}

export interface InstallmentRequest {
  houseId: number
  customizationId?: number
  downPayment: number
  totalAmount: number
}
