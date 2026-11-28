<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import MainLayout from '@/components/layouts/MainLayout.vue'
import { useInstallmentStore } from '@/stores/installment'
import { useAuthStore } from '@/stores/auth'
import type { Installment } from '@/types/installment'

const router = useRouter()
const installmentStore = useInstallmentStore()
const authStore = useAuthStore()

const selectedInstallment = ref<Installment | null>(null)
const paymentAmount = ref(0)
const showPaymentModal = ref(false)

const formatPrice = (price: number) => {
  return new Intl.NumberFormat('en-US', { style: 'currency', currency: 'USD', minimumFractionDigits: 0 }).format(price)
}

const formatDate = (date: string) => {
  return new Date(date).toLocaleDateString('en-US', { year: 'numeric', month: 'long', day: 'numeric' })
}

const getStatusColor = (status: string) => {
  const colors: Record<string, string> = {
    pending: 'bg-yellow-100 text-yellow-800 dark:bg-yellow-900/30 dark:text-yellow-400',
    approved: 'bg-blue-100 text-blue-800 dark:bg-blue-900/30 dark:text-blue-400',
    active: 'bg-green-100 text-green-800 dark:bg-green-900/30 dark:text-green-400',
    completed: 'bg-gray-100 text-gray-800 dark:bg-gray-900/30 dark:text-gray-400',
    cancelled: 'bg-red-100 text-red-800 dark:bg-red-900/30 dark:text-red-400'
  }
  return colors[status] || colors.pending
}

const progressPercentage = (installment: Installment) => {
  return (installment.paidAmount / installment.totalAmount) * 100
}

onMounted(async () => {
  if (authStore.user) {
    await installmentStore.fetchUserInstallments(authStore.user.id)
  }
})

const openPaymentModal = (installment: Installment) => {
  selectedInstallment.value = installment
  paymentAmount.value = installment.monthlyDue
  showPaymentModal.value = true
}

const closePaymentModal = () => {
  showPaymentModal.value = false
  selectedInstallment.value = null
  paymentAmount.value = 0
}

const makePayment = async () => {
  if (!selectedInstallment.value || paymentAmount.value <= 0) return

  const result = await installmentStore.makePayment(selectedInstallment.value.id, paymentAmount.value)
  
  if (result.success) {
    alert('Payment successful!')
    closePaymentModal()
    if (authStore.user) {
      await installmentStore.fetchUserInstallments(authStore.user.id)
    }
  } else {
    alert('Payment failed. Please try again.')
  }
}
</script>

<template>
  <MainLayout>
    <div class="bg-gray-50 dark:bg-gray-900 min-h-screen">
      <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
        <div class="mb-8">
          <h1 class="text-4xl font-bold mb-2">My Installments</h1>
          <p class="text-xl text-gray-600 dark:text-gray-400">
            Track and manage your payment plans
          </p>
        </div>

        <!-- Loading State -->
        <div v-if="installmentStore.isLoading" class="text-center py-12">
          <div class="inline-block animate-spin rounded-full h-12 w-12 border-b-2 border-primary-600"></div>
          <p class="mt-4 text-gray-600 dark:text-gray-400">Loading installments...</p>
        </div>

        <!-- No Installments -->
        <div v-else-if="installmentStore.installments.length === 0" class="text-center py-12">
          <div class="text-6xl mb-4">💳</div>
          <h3 class="text-2xl font-bold mb-2">No Active Installments</h3>
          <p class="text-gray-600 dark:text-gray-400 mb-6">
            You don't have any installment plans yet. Start by browsing our houses!
          </p>
          <button @click="router.push('/houses')" class="btn-primary">
            Browse Houses
          </button>
        </div>

        <!-- Installments List -->
        <div v-else class="space-y-6">
          <div
            v-for="installment in installmentStore.installments"
            :key="installment.id"
            class="card hover:shadow-lg transition"
          >
            <div class="flex flex-col lg:flex-row lg:items-center lg:justify-between mb-4">
              <div>
                <div class="flex items-center gap-3 mb-2">
                  <h3 class="text-2xl font-bold">Installment #{{ installment.id }}</h3>
                  <span :class="['px-3 py-1 rounded-full text-xs font-semibold uppercase', getStatusColor(installment.status)]">
                    {{ installment.status }}
                  </span>
                </div>
                <p class="text-sm text-gray-600 dark:text-gray-400">
                  Started on {{ formatDate(installment.createdAt) }}
                </p>
              </div>
              <div class="text-right mt-4 lg:mt-0">
                <div class="text-sm text-gray-600 dark:text-gray-400 mb-1">Total Amount</div>
                <div class="text-3xl font-bold text-primary-600">
                  {{ formatPrice(installment.totalAmount) }}
                </div>
              </div>
            </div>

            <!-- Progress Bar -->
            <div class="mb-6">
              <div class="flex justify-between text-sm mb-2">
                <span class="text-gray-600 dark:text-gray-400">Payment Progress</span>
                <span class="font-semibold">{{ progressPercentage(installment).toFixed(1) }}%</span>
              </div>
              <div class="w-full bg-gray-200 dark:bg-gray-700 rounded-full h-3">
                <div
                  class="bg-primary-600 h-3 rounded-full transition-all"
                  :style="{ width: `${progressPercentage(installment)}%` }"
                ></div>
              </div>
            </div>

            <!-- Payment Details Grid -->
            <div class="grid grid-cols-1 md:grid-cols-4 gap-4 mb-6">
              <div class="bg-gray-50 dark:bg-gray-700/50 rounded-lg p-4">
                <div class="text-sm text-gray-600 dark:text-gray-400 mb-1">Paid Amount</div>
                <div class="text-xl font-bold text-green-600">{{ formatPrice(installment.paidAmount) }}</div>
              </div>
              <div class="bg-gray-50 dark:bg-gray-700/50 rounded-lg p-4">
                <div class="text-sm text-gray-600 dark:text-gray-400 mb-1">Remaining</div>
                <div class="text-xl font-bold text-orange-600">{{ formatPrice(installment.remainingAmount) }}</div>
              </div>
              <div class="bg-gray-50 dark:bg-gray-700/50 rounded-lg p-4">
                <div class="text-sm text-gray-600 dark:text-gray-400 mb-1">Monthly Due</div>
                <div class="text-xl font-bold">{{ formatPrice(installment.monthlyDue) }}</div>
              </div>
              <div class="bg-gray-50 dark:bg-gray-700/50 rounded-lg p-4">
                <div class="text-sm text-gray-600 dark:text-gray-400 mb-1">Due Date</div>
                <div class="text-lg font-bold">{{ formatDate(installment.expiryDate) }}</div>
              </div>
            </div>

            <!-- Actions -->
            <div class="flex flex-col sm:flex-row gap-3">
              <button
                v-if="installment.status === 'active' || installment.status === 'approved'"
                @click="openPaymentModal(installment)"
                class="btn-primary flex-1"
              >
                Make Payment
              </button>
              <button class="btn-secondary flex-1">
                View Details
              </button>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- Payment Modal -->
    <div v-if="showPaymentModal" class="fixed inset-0 bg-black/50 flex items-center justify-center z-50 p-4">
      <div class="card max-w-md w-full">
        <div class="flex justify-between items-center mb-6">
          <h2 class="text-2xl font-bold">Make Payment</h2>
          <button @click="closePaymentModal" class="text-2xl hover:text-gray-600">×</button>
        </div>

        <div v-if="selectedInstallment" class="space-y-4">
          <div class="bg-gray-50 dark:bg-gray-700/50 rounded-lg p-4">
            <div class="text-sm text-gray-600 dark:text-gray-400 mb-1">Remaining Balance</div>
            <div class="text-2xl font-bold">{{ formatPrice(selectedInstallment.remainingAmount) }}</div>
          </div>

          <div>
            <label class="block text-sm font-medium mb-2">Payment Amount</label>
            <input
              v-model.number="paymentAmount"
              type="number"
              :min="selectedInstallment.monthlyDue"
              :max="selectedInstallment.remainingAmount"
              class="input-field"
            />
            <p class="text-xs text-gray-500 mt-1">
              Minimum: {{ formatPrice(selectedInstallment.monthlyDue) }}
            </p>
          </div>

          <div>
            <label class="block text-sm font-medium mb-2">Card Number</label>
            <input type="text" placeholder="1234 5678 9012 3456" class="input-field" />
          </div>

          <div class="grid grid-cols-2 gap-4">
            <div>
              <label class="block text-sm font-medium mb-2">Expiry</label>
              <input type="text" placeholder="MM/YY" class="input-field" />
            </div>
            <div>
              <label class="block text-sm font-medium mb-2">CVV</label>
              <input type="text" placeholder="123" class="input-field" />
            </div>
          </div>

          <div class="flex gap-3 pt-4">
            <button @click="makePayment" class="btn-primary flex-1">
              Pay {{ formatPrice(paymentAmount) }}
            </button>
            <button @click="closePaymentModal" class="btn-secondary flex-1">
              Cancel
            </button>
          </div>
        </div>
      </div>
    </div>
  </MainLayout>
</template>
