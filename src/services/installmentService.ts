import { installmentAPI } from '../api/installments'
import type { Installment, Payment, InstallmentRequest } from '../types/installment'

interface PaymentResult {
  installment: Installment
  payment: Payment
}

export class InstallmentService {
  async createInstallment(request: InstallmentRequest): Promise<Installment> {
    return installmentAPI.create(request)
  }

  async getUserInstallments(): Promise<Installment[]> {
    return installmentAPI.listMine()
  }

  async makePayment(installmentId: number, amount: number, method = 'credit_card'): Promise<PaymentResult> {
    return installmentAPI.pay(installmentId, amount, method)
  }

  async getPaymentHistory(installmentId: number): Promise<Payment[]> {
    return installmentAPI.paymentHistory(installmentId)
  }
}

export const installmentService = new InstallmentService()
