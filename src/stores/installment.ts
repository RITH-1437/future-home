import { defineStore } from 'pinia'
import { ref } from 'vue'
import type { Installment, Payment, InstallmentRequest } from '@/types/installment'
import { installmentService } from '@/services/installmentService'

export const useInstallmentStore = defineStore('installment', () => {
  const installments = ref<Installment[]>([])
  const currentInstallment = ref<Installment | null>(null)
  const payments = ref<Payment[]>([])
  const isLoading = ref(false)

  const createInstallment = async (request: InstallmentRequest) => {
    isLoading.value = true
    try {
      const installment = await installmentService.createInstallment(request)
      installments.value.unshift(installment)
      currentInstallment.value = installment
      return { success: true, installment }
    } catch (error: any) {
      return {
        success: false,
        error: error?.response?.data?.error || error?.message || 'Failed to create installment'
      }
    } finally {
      isLoading.value = false
    }
  }

  const fetchUserInstallments = async (_userId: number) => {
    isLoading.value = true
    try {
      const result = await installmentService.getUserInstallments()
      installments.value = result
      return result
    } catch (error) {
      installments.value = []
      return []
    } finally {
      isLoading.value = false
    }
  }

  const makePayment = async (installmentId: number, amount: number, method = 'credit_card') => {
    isLoading.value = true
    try {
      const result = await installmentService.makePayment(installmentId, amount, method)

      const index = installments.value.findIndex(i => i.id === installmentId)
      if (index !== -1) {
        installments.value[index] = result.installment
      }
      if (currentInstallment.value?.id === installmentId) {
        currentInstallment.value = result.installment
      }

      payments.value.push(result.payment)
      return { success: true, payment: result.payment }
    } catch (error: any) {
      return {
        success: false,
        error: error?.response?.data?.error || error?.message || 'Payment failed'
      }
    } finally {
      isLoading.value = false
    }
  }

  const fetchPaymentHistory = async (installmentId: number) => {
    const history = await installmentService.getPaymentHistory(installmentId)
    payments.value = [
      ...payments.value.filter(p => p.installmentId !== installmentId),
      ...history
    ]
    return history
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
    fetchPaymentHistory,
    getPaymentHistory
  }
})
