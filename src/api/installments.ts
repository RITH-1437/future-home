import apiClient from './client'
import type { Installment, Payment, InstallmentRequest } from '@/types/installment'

interface PaymentResult {
  installment: Installment
  payment: Payment
}

interface ApiEnvelope<T> {
  success: boolean
  data?: T
  error?: string
  message?: string
}

type RawInstallment = {
  id: number
  userId: number
  houseId: number
  customizationId?: number | null
  totalAmount: number | string
  paidAmount: number | string
  remainingAmount: number | string
  monthlyDue: number | string
  expiryDate?: string | null
  status: Installment['status']
  createdAt?: string
}

type RawPayment = {
  id: number
  installmentId: number
  amount: number | string
  method: string
  status: Payment['status']
  createdAt?: string
}

function mapInstallment(raw: RawInstallment): Installment {
  return {
    id: raw.id,
    userId: raw.userId,
    houseId: raw.houseId,
    customizationId: raw.customizationId ?? 0,
    totalAmount: Number(raw.totalAmount),
    paidAmount: Number(raw.paidAmount),
    remainingAmount: Number(raw.remainingAmount),
    monthlyDue: Number(raw.monthlyDue),
    expiryDate: raw.expiryDate ?? new Date().toISOString(),
    status: raw.status,
    createdAt: raw.createdAt ?? new Date().toISOString()
  }
}

function mapPayment(raw: RawPayment): Payment {
  return {
    id: raw.id,
    installmentId: raw.installmentId,
    amount: Number(raw.amount),
    paymentDate: raw.createdAt ?? new Date().toISOString(),
    method: raw.method,
    status: raw.status
  }
}

export class InstallmentAPI {
  private unwrap<T>(response: { data: ApiEnvelope<T> }): T {
    const payload = response.data
    if (!payload.success || payload.data === undefined) {
      throw new Error(payload.error || 'Installment request failed')
    }
    return payload.data
  }

  async create(request: InstallmentRequest): Promise<Installment> {
    const response = await apiClient.post<ApiEnvelope<RawInstallment>>('/installments', request)
    return mapInstallment(this.unwrap(response))
  }

  async listMine(): Promise<Installment[]> {
    const response = await apiClient.get<ApiEnvelope<RawInstallment[]>>('/installments/my')
    return this.unwrap(response).map(mapInstallment)
  }

  async pay(installmentId: number, amount: number, method = 'credit_card'): Promise<PaymentResult> {
    const response = await apiClient.post<
      ApiEnvelope<{ installment: RawInstallment; payment: RawPayment }>
    >(`/installments/${installmentId}/payments`, { amount, method })

    const data = this.unwrap(response)
    return {
      installment: mapInstallment(data.installment),
      payment: mapPayment(data.payment)
    }
  }

  async paymentHistory(installmentId: number): Promise<Payment[]> {
    const response = await apiClient.get<ApiEnvelope<RawPayment[]>>(
      `/installments/${installmentId}/payments`
    )
    return this.unwrap(response).map(mapPayment)
  }
}

export const installmentAPI = new InstallmentAPI()
