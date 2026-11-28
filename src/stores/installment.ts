import { defineStore } from 'pinia'
import { ref } from 'vue'
import type { Installment, Payment, InstallmentRequest } from '@/types/installment'

export const useInstallmentStore = defineStore('installment', () => {
  const installments = ref<Installment[]>([])
  const currentInstallment = ref<Installment | null>(null)
  const payments = ref<Payment[]>([])
  const isLoading = ref(false)

  const createInstallment = async (request: InstallmentRequest) => {
    isLoading.value = true
    try {
      // TODO: Replace with actual API call
      await new Promise(resolve => setTimeout(resolve, 1000))

      const remainingAmount = request.totalAmount - request.downPayment
      const monthlyDue = remainingAmount * 0.02 // 2% monthly

      const installment: Installment = {
        id: Date.now(),
        userId: 1, // Mock user ID
        houseId: request.houseId,
        customizationId: request.customizationId,
        totalAmount: request.totalAmount,
        paidAmount: request.downPayment,
        remainingAmount,
        monthlyDue,
        expiryDate: new Date(Date.now() + 365 * 24 * 60 * 60 * 1000).toISOString(), // 1 year from now
        status: 'pending',
        createdAt: new Date().toISOString()
      }

      installments.value.push(installment)
      currentInstallment.value = installment

      return { success: true, installment }
    } catch (error) {
      return { success: false, error: 'Failed to create installment' }
    } finally {
      isLoading.value = false
    }
  }

  const fetchUserInstallments = async (userId: number) => {
    isLoading.value = true
    try {
      // TODO: Replace with actual API call
      await new Promise(resolve => setTimeout(resolve, 500))
      // Filter mock data by userId
      return installments.value.filter(i => i.userId === userId)
    } finally {
      isLoading.value = false
    }
  }

  const makePayment = async (installmentId: number, amount: number) => {
    isLoading.value = true
    try {
      // TODO: Replace with actual API call
      await new Promise(resolve => setTimeout(resolve, 1000))

      const payment: Payment = {
        id: Date.now(),
        installmentId,
        amount,
        paymentDate: new Date().toISOString(),
        method: 'credit_card',
        status: 'success'
      }

      payments.value.push(payment)

      // Update installment
      const installment = installments.value.find(i => i.id === installmentId)
      if (installment) {
        installment.paidAmount += amount
        installment.remainingAmount -= amount
        
        if (installment.remainingAmount <= 0) {
          installment.status = 'completed'
        }
      }

      return { success: true, payment }
    } catch (error) {
      return { success: false, error: 'Payment failed' }
    } finally {
      isLoading.value = false
    }
  }

  const getPaymentHistory = (installmentId: number) => {
    return payments.value.filter(p => p.installmentId === installmentId)
  }

  return {
    installments,
    currentInstallment,
    payments,
    isLoading,
    createInstallment,
    fetchUserInstallments,
    makePayment,
    getPaymentHistory
  }
})
