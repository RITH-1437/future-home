<script setup lang="ts">
import { RouterLink } from 'vue-router'
import type { House } from '@/api/houses'

interface Props {
  house: House
}

defineProps<Props>()

const formatPrice = (price: number) => {
  return new Intl.NumberFormat('en-US', { style: 'currency', currency: 'USD', minimumFractionDigits: 0 }).format(price || 0)
}
</script>

<template>
  <RouterLink :to="`/houses/${house.id}`" class="card p-0 overflow-hidden hover:shadow-xl hover:shadow-sky-100/50 dark:hover:shadow-sky-900/20 transition-all duration-300 group cursor-pointer border-transparent hover:border-sky-200 dark:hover:border-sky-800">
    <!-- Image -->
    <div class="relative overflow-hidden h-56 bg-gray-100 dark:bg-gray-800">
      <img 
        :src="house.images?.[0]?.imageUrl || 'https://images.unsplash.com/photo-1600596542815-ffad4c1539a9?ixlib=rb-4.0.3&auto=format&fit=crop&w=800&q=80'" 
        :alt="house.title"
        class="w-full h-full object-cover group-hover:scale-105 transition-transform duration-500 will-change-transform"
      />
      <!-- Badges -->
      <div class="absolute top-3 left-3 flex flex-col gap-2 items-start">
        <div class="bg-gradient-to-r from-sky-500 to-blue-600 text-white px-3 py-1 rounded-full text-xs font-bold uppercase tracking-wider shadow-md">
          {{ house.propertyType }}
        </div>
      </div>
      <div class="absolute top-3 right-3 flex flex-col gap-2 items-end">
        <div 
          :class="[
            'px-3 py-1 rounded-full text-xs font-bold shadow-md uppercase tracking-wider',
            house.status === 'AVAILABLE' ? 'bg-emerald-500 text-white' : 
            house.status === 'SOLD' ? 'bg-rose-500 text-white' : 
            'bg-amber-500 text-white'
          ]"
        >
          {{ house.status?.replace('_', ' ') }}
        </div>
        <div v-if="house.featured" class="bg-amber-400 text-amber-950 px-3 py-1 rounded-full text-xs font-bold shadow-md uppercase tracking-wider">
          Featured ⭐
        </div>
      </div>
    </div>

    <!-- Content -->
    <div class="p-5">
      <!-- Price -->
      <div class="mb-3">
        <div class="text-2xl font-extrabold text-sky-600 dark:text-sky-400 flex items-end gap-1">
          {{ formatPrice(house.basePrice) }}
        </div>
      </div>

      <h3 class="text-xl font-bold mb-2 text-gray-900 dark:text-white group-hover:text-sky-600 dark:group-hover:text-sky-400 transition-colors line-clamp-1">
        {{ house.title }}
      </h3>
      
      <!-- Location -->
      <div class="flex items-start text-sm text-gray-500 dark:text-gray-400 mb-4 h-10">
        <span class="mr-1.5 shrink-0">📍</span>
        <span class="line-clamp-2 leading-relaxed">{{ house.addressLine1 }}, {{ house.city }}, {{ house.state }} {{ house.postalCode }}</span>
      </div>

      <!-- Divider -->
      <div class="h-px w-full bg-gray-100 dark:bg-gray-800 mb-4"></div>

      <!-- Specs grid -->
      <div class="grid grid-cols-3 gap-2 text-sm text-gray-600 dark:text-gray-300 font-medium pb-2">
        <div class="flex items-center gap-1.5" title="Bedrooms">
          <span>🛏️</span>
          <span>{{ house.bedrooms || 0 }} Beds</span>
        </div>
        <div class="flex items-center gap-1.5" title="Bathrooms">
          <span>🛁</span>
          <span>{{ house.bathrooms || 0 }} Baths</span>
        </div>
        <div class="flex items-center gap-1.5" title="Square Feet">
          <span>📐</span>
          <span>{{ house.squareFeet?.toLocaleString() || 0 }} sqft</span>
        </div>
      </div>
    </div>
  </RouterLink>
</template>
