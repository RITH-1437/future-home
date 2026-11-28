<script setup lang="ts">
import { ref } from 'vue'
import AdminLayout from '@/components/layouts/AdminLayout.vue'

const installments = ref([
  {
    id: 1,
    customer: 'John Doe',
    house: 'Modern Villa with Pool',
    totalAmount: 450000,
    paidAmount: 225000,
    remainingAmount: 225000,
    status: 'active',
    startDate: '2026-01-15'
  },
  {
    id: 2,
    customer: 'Jane Smith',
    house: 'Luxury Penthouse',
    totalAmount: 850000,
    paidAmount: 425000,
    remainingAmount: 425000,
    status: 'pending',
    startDate: '2026-02-01'
  },
  {
    id: 3,
    customer: 'Bob Johnson',
    house: 'Cozy Family Home',
    totalAmount: 288000,
    paidAmount: 144000,
    remainingAmount: 144000,
    status: 'active',
    startDate: '2026-01-20'
  }
])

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

const progressPercentage = (paidAmount: number, totalAmount: number) => {
  return (paidAmount / totalAmount) * 100
}

const approveInstallment = (id: number) => {
  const installment = installments.value.find(i => i.id === id)
  if (installment) {
    installment.status = 'active'
    alert('Installment approved!')
  }
}

const rejectInstallment = (id: number) => {
  if (confirm('Are you sure you want to reject this installment?')) {
    const installment = installments.value.find(i => i.id === id)
    if (installment) {
      installment.status = 'cancelled'
      alert('Installment rejected')
    }
  }
}
</script>

<template>
  <AdminLayout>
    <div>
      <div class="mb-8">
        <h1 class="text-3xl font-bold mb-2">Installment Management</h1>
        <p class="text-gray-600 dark:text-gray-400">Monitor and manage payment plans</p>
      </div>

      <!-- Stats -->
      <div class="grid grid-cols-1 md:grid-cols-4 gap-4 mb-8">
        <div class="card">
          <p class="text-sm text-gray-600 dark:text-gray-400 mb-1">Total Installments</p>
          <p class="text-2xl font-bold">{{ installments.length }}</p>
        </div>
        <div class="card">
          <p class="text-sm text-gray-600 dark:text-gray-400 mb-1">Active</p>
          <p class="text-2xl font-bold text-green-600">
            {{ installments.filter(i => i.status === 'active').length }}
          </p>
        </div>
        <div class="card">
          <p class="text-sm text-gray-600 dark:text-gray-400 mb-1">Pending</p>
          <p class="text-2xl font-bold text-yellow-600">
            {{ installments.filter(i => i.status === 'pending').length }}
          </p>
        </div>
        <div class="card">
          <p class="text-sm text-gray-600 dark:text-gray-400 mb-1">Total Collected</p>
          <p class="text-2xl font-bold text-primary-600">
            {{ formatPrice(installments.reduce((sum, i) => sum + i.paidAmount, 0)) }}
          </p>
        </div>
      </div>

      <!-- Installments List -->
      <div class="space-y-4">
        <div v-for="installment in installments" :key="installment.id" class="card">
          <div class="flex flex-col lg:flex-row lg:items-center lg:justify-between mb-4">
            <div>
              <div class="flex items-center gap-3 mb-2">
                <h3 class="text-xl font-bold">{{ installment.house }}</h3>
                <span :class="['px-3 py-1 rounded-full text-xs font-semibold uppercase', getStatusColor(installment.status)]">
                  {{ installment.status }}
                </span>
              </div>
              <p class="text-sm text-gray-600 dark:text-gray-400">
                Customer: <span class="font-semibold">{{ installment.customer }}</span>
              </p>
              <p class="text-xs text-gray-500 mt-1">
                Started: {{ formatDate(installment.startDate) }}
              </p>
            </div>
            <div class="text-right mt-4 lg:mt-0">
              <div class="text-sm text-gray-600 dark:text-gray-400 mb-1">Total Amount</div>
              <div class="text-2xl font-bold text-primary-600">
                {{ formatPrice(installment.totalAmount) }}
              </div>
            </div>
          </div>

          <!-- Progress -->
          <div class="mb-4">
            <div class="flex justify-between text-sm mb-2">
              <span class="text-gray-600 dark:text-gray-400">Payment Progress</span>
              <span class="font-semibold">{{ progressPercentage(installment.paidAmount, installment.totalAmount).toFixed(1) }}%</span>
            </div>
            <div class="w-full bg-gray-200 dark:bg-gray-700 rounded-full h-3">
              <div
                class="bg-primary-600 h-3 rounded-full transition-all"
                :style="{ width: `${progressPercentage(installment.paidAmount, installment.totalAmount)}%` }"
              ></div>
            </div>
          </div>

          <!-- Details -->
          <div class="grid grid-cols-1 md:grid-cols-3 gap-4 mb-4">
            <div class="bg-gray-50 dark:bg-gray-700/50 rounded-lg p-3">
              <div class="text-xs text-gray-600 dark:text-gray-400 mb-1">Paid Amount</div>
              <div class="text-lg font-bold text-green-600">{{ formatPrice(installment.paidAmount) }}</div>
            </div>
            <div class="bg-gray-50 dark:bg-gray-700/50 rounded-lg p-3">
              <div class="text-xs text-gray-600 dark:text-gray-400 mb-1">Remaining</div>
              <div class="text-lg font-bold text-orange-600">{{ formatPrice(installment.remainingAmount) }}</div>
            </div>
            <div class="bg-gray-50 dark:bg-gray-700/50 rounded-lg p-3">
              <div class="text-xs text-gray-600 dark:text-gray-400 mb-1">Monthly Due (2%)</div>
              <div class="text-lg font-bold">{{ formatPrice(installment.remainingAmount * 0.02) }}</div>
            </div>
          </div>

          <!-- Actions -->
          <div class="flex gap-3">
            <button v-if="installment.status === 'pending'" @click="approveInstallment(installment.id)" class="btn-primary flex-1">
              ✓ Approve
            </button>
            <button v-if="installment.status === 'pending'" @click="rejectInstallment(installment.id)" class="bg-red-600 hover:bg-red-700 text-white font-semibold py-2 px-4 rounded-lg transition-colors flex-1">
              ✗ Reject
            </button>
            <button class="btn-secondary flex-1">
              View Payment History
            </button>
          </div>
        </div>
      </div>
    </div>
  </AdminLayout>
</template>
