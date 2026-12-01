<script setup lang="ts">
import { ref, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import MainLayout from '@/components/layouts/MainLayout.vue'
import { useCustomizationStore } from '@/stores/customization'
import { useInstallmentStore } from '@/stores/installment'

const route = useRoute()
const router = useRouter()
const customizationStore = useCustomizationStore()
const installmentStore = useInstallmentStore()

const paymentOption = ref<'full' | 'installment'>('installment')
const agreedToTerms = ref(false)
const isProcessing = ref(false)

const formatPrice = (price: number) => {
  return new Intl.NumberFormat('en-US', { style: 'currency', currency: 'USD', minimumFractionDigits: 0 }).format(price)
}

const totalPrice = computed(() => customizationStore.totalPrice)
const downPayment = computed(() => totalPrice.value * 0.5)
const remainingAmount = computed(() => totalPrice.value - downPayment.value)
const monthlyPayment = computed(() => remainingAmount.value * 0.02)

const handleCheckout = async () => {
  if (!agreedToTerms.value) {
    alert('Please agree to the terms and conditions')
    return
  }

  isProcessing.value = true

  try {
    if (paymentOption.value === 'installment') {
      // Create installment
      const result = await installmentStore.createInstallment({
        houseId: parseInt(route.params.id as string),
        customizationId: customizationStore.currentCustomization?.id || Date.now(),
        downPayment: downPayment.value,
        totalAmount: totalPrice.value
      })

      if (result.success) {
        customizationStore.clearCustomization()
        router.push('/my-installments')
      } else {
        alert('Failed to create installment. Please try again.')
      }
    } else {
      // Full payment
      await new Promise(resolve => setTimeout(resolve, 2000))
      customizationStore.clearCustomization()
      alert('Payment successful! Thank you for your purchase.')
      router.push('/')
    }
  } finally {
    isProcessing.value = false
  }
}
</script>

<template>
  <MainLayout>
    <div class="bg-gray-50 dark:bg-gray-900 min-h-screen">
      <div class="max-w-5xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
        <div class="mb-8">
          <h1 class="text-4xl font-bold mb-2">Checkout</h1>
          <p class="text-xl text-gray-600 dark:text-gray-400">
            Review your order and complete payment
          </p>
        </div>

        <div class="grid grid-cols-1 lg:grid-cols-3 gap-8">
          <!-- Payment Options & Form -->
          <div class="lg:col-span-2 space-y-6">
            <!-- Payment Method -->
            <div class="card">
              <h2 class="text-2xl font-bold mb-4">Payment Method</h2>
              
              <div class="space-y-4">
                <!-- Installment Option -->
                <label class="block relative">
                  <input
                    type="radio"
                    v-model="paymentOption"
                    value="installment"
                    class="peer sr-only"
                  />
                  <div class="card cursor-pointer border-2 peer-checked:border-primary-600 peer-checked:bg-primary-50 dark:peer-checked:bg-primary-900/20 peer-focus-visible:ring-2 peer-focus-visible:ring-sky-500 peer-focus-visible:ring-offset-2">
                    <div class="flex items-start justify-between">
                      <div>
                        <h3 class="font-bold text-lg mb-1">💳 Installment Plan (Recommended)</h3>
                        <p class="text-sm text-gray-600 dark:text-gray-400 mb-2">
                          Pay 50% now, rest at 2% monthly
                        </p>
                        <div class="text-sm space-y-1">
                          <div><span class="font-semibold">Down Payment:</span> {{ formatPrice(downPayment) }}</div>
                          <div><span class="font-semibold">Monthly:</span> {{ formatPrice(monthlyPayment) }}</div>
                          <div><span class="font-semibold">Remaining:</span> {{ formatPrice(remainingAmount) }}</div>
                        </div>
                      </div>
                      <div class="text-2xl" aria-hidden="true">
                        <span v-if="paymentOption === 'installment'" class="text-primary-600">✓</span>
                      </div>
                    </div>
                  </div>
                </label>

                <!-- Full Payment Option -->
                <label class="block relative">
                  <input
                    type="radio"
                    v-model="paymentOption"
                    value="full"
                    class="peer sr-only"
                  />
                  <div class="card cursor-pointer border-2 peer-checked:border-primary-600 peer-checked:bg-primary-50 dark:peer-checked:bg-primary-900/20 peer-focus-visible:ring-2 peer-focus-visible:ring-sky-500 peer-focus-visible:ring-offset-2">
                    <div class="flex items-start justify-between">
                      <div>
                        <h3 class="font-bold text-lg mb-1">💰 Full Payment</h3>
                        <p class="text-sm text-gray-600 dark:text-gray-400 mb-2">
                          Pay the full amount now
                        </p>
                        <div class="text-sm">
                          <span class="font-semibold">Total:</span> {{ formatPrice(totalPrice) }}
                        </div>
                      </div>
                      <div class="text-2xl" aria-hidden="true">
                        <span v-if="paymentOption === 'full'" class="text-primary-600">✓</span>
                      </div>
                    </div>
                  </div>
                </label>
              </div>
            </div>

            <!-- Payment Details -->
            <div class="card">
              <h2 class="text-2xl font-bold mb-4">Payment Details</h2>
              
              <div class="space-y-4">
                <div>
                  <label for="checkout-card-number" class="block text-sm font-medium mb-2">Card Number</label>
                  <input id="checkout-card-number" type="text" inputmode="numeric" autocomplete="cc-number" placeholder="1234 5678 9012 3456" class="input-field" />
                </div>
                
                <div class="grid grid-cols-1 sm:grid-cols-2 gap-4">
                  <div>
                    <label for="checkout-expiry" class="block text-sm font-medium mb-2">Expiry Date</label>
                    <input id="checkout-expiry" type="text" autocomplete="cc-exp" placeholder="MM/YY" class="input-field" />
                  </div>
                  <div>
                    <label for="checkout-cvv" class="block text-sm font-medium mb-2">CVV</label>
                    <input id="checkout-cvv" type="text" inputmode="numeric" autocomplete="cc-csc" placeholder="123" class="input-field" />
                  </div>
                </div>

                <div>
                  <label for="checkout-cardholder" class="block text-sm font-medium mb-2">Cardholder Name</label>
                  <input id="checkout-cardholder" type="text" autocomplete="cc-name" placeholder="John Doe" class="input-field" />
                </div>
              </div>
            </div>

            <!-- Terms & Conditions -->
            <div class="card">
              <label class="flex items-start space-x-3 cursor-pointer">
                <input type="checkbox" v-model="agreedToTerms" class="mt-1" />
                <div class="text-sm">
                  <p class="font-medium mb-1">I agree to the terms and conditions</p>
                  <p class="text-gray-600 dark:text-gray-400">
                    By checking this box, you agree to our Terms of Service and Privacy Policy. 
                    For installment plans, you understand that customizations cannot be changed after payment.
                  </p>
                </div>
              </label>
            </div>
          </div>

          <!-- Order Summary -->
          <div class="lg:col-span-1">
            <div class="card sticky top-24">
              <h2 class="text-xl font-bold mb-4">Order Summary</h2>

              <!-- Base Price -->
              <div class="space-y-2 mb-4">
                <div class="flex justify-between text-sm">
                  <span class="text-gray-600 dark:text-gray-400">Base Price</span>
                  <span>{{ formatPrice(customizationStore.basePrice) }}</span>
                </div>
                <div class="flex justify-between text-sm">
                  <span class="text-gray-600 dark:text-gray-400">
                    Features ({{ customizationStore.selectedFeatures.length }})
                  </span>
                  <span>{{ formatPrice(customizationStore.customizationSummary.featuresPrice) }}</span>
                </div>
              </div>

              <!-- Features List -->
              <div class="max-h-48 overflow-y-auto mb-4 pb-4 border-b">
                <div
                  v-for="sf in customizationStore.selectedFeatures"
                  :key="sf.feature.id"
                  class="flex justify-between text-xs text-gray-600 dark:text-gray-400 mb-2"
                >
                  <span>{{ sf.feature.name }} x{{ sf.quantity }}</span>
                  <span>{{ formatPrice(sf.feature.price * sf.quantity) }}</span>
                </div>
              </div>

              <!-- Total -->
              <div class="border-t pt-4 mb-6">
                <div class="flex justify-between text-2xl font-bold text-primary-600 mb-4">
                  <span>Total</span>
                  <span>{{ formatPrice(totalPrice) }}</span>
                </div>

                <div v-if="paymentOption === 'installment'" class="bg-primary-50 dark:bg-primary-900/30 rounded-lg p-3 text-sm">
                  <div class="flex justify-between mb-1">
                    <span>Pay Today</span>
                    <span class="font-bold">{{ formatPrice(downPayment) }}</span>
                  </div>
                  <div class="flex justify-between text-gray-600 dark:text-gray-400">
                    <span>Monthly Payment</span>
                    <span>{{ formatPrice(monthlyPayment) }}</span>
                  </div>
                </div>
              </div>

              <!-- Checkout Button -->
              <button
                @click="handleCheckout"
                :disabled="!agreedToTerms || isProcessing"
                class="btn-primary w-full"
                :class="{ 'opacity-50 cursor-not-allowed': !agreedToTerms || isProcessing }"
              >
                <span v-if="isProcessing">Processing...</span>
                <span v-else-if="paymentOption === 'installment'">
                  Pay {{ formatPrice(downPayment) }} Now
                </span>
                <span v-else>Pay {{ formatPrice(totalPrice) }}</span>
              </button>

              <!-- Security Info -->
              <div class="mt-4 text-xs text-center text-gray-500">
                🔒 Secure payment powered by SSL encryption
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </MainLayout>
</template>
