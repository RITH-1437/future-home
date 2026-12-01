<script setup lang="ts">
import { ref, onMounted } from 'vue'
import AdminLayout from '@/components/layouts/AdminLayout.vue'
import { useHouseStore } from '@/stores/house'
import type { House } from '@/api/houses'

const houseStore = useHouseStore()
const showAddModal = ref(false)
const editingHouse = ref<House | null>(null)

onMounted(async () => {
  try {
    await houseStore.searchHouses({ page: 0, size: 50 })
  } catch {
    // API might be down
  }
})

const formatPrice = (price: number) => {
  return new Intl.NumberFormat('en-US', { style: 'currency', currency: 'USD', minimumFractionDigits: 0 }).format(price || 0)
}

const openAddModal = () => {
  editingHouse.value = null
  showAddModal.value = true
}

const openEditModal = (house: House) => {
  editingHouse.value = house
  showAddModal.value = true
}

const closeModal = () => {
  showAddModal.value = false
  editingHouse.value = null
}

const deleteHouse = (_id: number) => {
  if (confirm('Are you sure you want to delete this house?')) {
    // TODO: Call API to delete
    alert('House deleted (mock)')
  }
}

const getStatusColor = (status: string) => {
  const colors: Record<string, string> = {
    AVAILABLE: 'bg-emerald-100 text-emerald-800 dark:bg-emerald-900/30 dark:text-emerald-400',
    PENDING: 'bg-amber-100 text-amber-800 dark:bg-amber-900/30 dark:text-amber-400',
    SOLD: 'bg-rose-100 text-rose-800 dark:bg-rose-900/30 dark:text-rose-400',
    DRAFT: 'bg-slate-100 text-slate-800 dark:bg-slate-800/50 dark:text-slate-400'
  }
  return colors[status?.toUpperCase() || ''] || colors.AVAILABLE
}
</script>

<template>
  <AdminLayout>
    <div>
      <div class="flex flex-col sm:flex-row justify-between items-start sm:items-center mb-8 gap-4">
        <div>
          <h1 class="text-3xl font-extrabold tracking-tight mb-2 text-gray-900 dark:text-white">House Management</h1>
          <p class="text-gray-500 dark:text-gray-400 text-sm">Manage your property listings and inventory</p>
        </div>
        <button @click="openAddModal" class="btn-primary shadow-sm hover:shadow-sky-500/20">
          ➕ Add New House
        </button>
      </div>

      <!-- Stats Row -->
      <div class="grid grid-cols-1 md:grid-cols-3 gap-6 mb-8">
        <div class="card bg-white/50 dark:bg-gray-900/50 backdrop-blur-sm border-gray-200 dark:border-gray-800">
          <p class="text-sm font-semibold text-gray-500 dark:text-gray-400 mb-2 uppercase tracking-wider">Total Properties</p>
          <p class="text-4xl font-extrabold text-sky-600 dark:text-sky-400">{{ houseStore.houses?.length || 0 }}</p>
        </div>
        <div class="card bg-white/50 dark:bg-gray-900/50 backdrop-blur-sm border-emerald-200 dark:border-emerald-900/50">
          <p class="text-sm font-semibold text-emerald-600 dark:text-emerald-500 mb-2 uppercase tracking-wider">Available</p>
          <p class="text-4xl font-extrabold text-emerald-600 dark:text-emerald-400">
            {{ (houseStore.houses || []).filter(h => h.status === 'AVAILABLE').length }}
          </p>
        </div>
        <div class="card bg-white/50 dark:bg-gray-900/50 backdrop-blur-sm border-rose-200 dark:border-rose-900/50">
          <p class="text-sm font-semibold text-rose-600 dark:text-rose-500 mb-2 uppercase tracking-wider">Sold</p>
          <p class="text-4xl font-extrabold text-rose-600 dark:text-rose-400">
            {{ (houseStore.houses || []).filter(h => h.status === 'SOLD').length }}
          </p>
        </div>
      </div>

      <!-- Houses Table -->
      <div class="card p-0 overflow-hidden border-gray-200 dark:border-gray-800 shadow-sm">
        <div class="overflow-x-auto">
          <table class="w-full text-sm">
            <thead class="bg-gray-50 dark:bg-gray-800/50 border-b border-gray-200 dark:border-gray-800">
              <tr>
                <th class="px-6 py-4 text-left font-semibold text-gray-500 dark:text-gray-400 uppercase tracking-wider">Property</th>
                <th class="px-6 py-4 text-left font-semibold text-gray-500 dark:text-gray-400 uppercase tracking-wider">Location</th>
                <th class="px-6 py-4 text-left font-semibold text-gray-500 dark:text-gray-400 uppercase tracking-wider">Price / Info</th>
                <th class="px-6 py-4 text-left font-semibold text-gray-500 dark:text-gray-400 uppercase tracking-wider">Status</th>
                <th class="px-6 py-4 text-right font-semibold text-gray-500 dark:text-gray-400 uppercase tracking-wider">Actions</th>
              </tr>
            </thead>
            <tbody class="divide-y divide-gray-100 dark:divide-gray-800 bg-white dark:bg-gray-900/30">
              <tr v-if="(houseStore.houses?.length || 0) === 0">
                <td colspan="5" class="px-6 py-12 text-center text-gray-500 dark:text-gray-400">
                  <div class="text-3xl mb-2">🏘️</div>
                  No properties found. Please ensure backend is running.
                </td>
              </tr>
              <tr v-for="house in houseStore.houses || []" :key="house.id" class="hover:bg-gray-50 dark:hover:bg-gray-800/50 transition-colors">
                <td class="px-6 py-4">
                  <div class="flex items-center gap-4">
                    <div class="w-16 h-16 rounded-xl overflow-hidden shrink-0 bg-gray-100 dark:bg-gray-800 hidden sm:block">
                      <img
                        :src="house.images?.[0]?.imageUrl || 'https://via.placeholder.com/150'"
                        :alt="house.title"
                        class="w-full h-full object-cover"
                      />
                    </div>
                    <div>
                      <div class="font-bold text-gray-900 dark:text-white max-w-[200px] truncate" :title="house.title">{{ house.title }}</div>
                      <div class="text-xs font-semibold text-sky-600 dark:text-sky-400 mt-1">{{ house.propertyType }}</div>
                    </div>
                  </div>
                </td>
                <td class="px-6 py-4">
                  <div class="text-gray-700 dark:text-gray-300 font-medium">{{ house.city }}</div>
                  <div class="text-xs text-gray-500 dark:text-gray-500">{{ house.state }} {{ house.postalCode }}</div>
                </td>
                <td class="px-6 py-4">
                  <div class="font-bold text-gray-900 dark:text-white">{{ formatPrice(house.basePrice) }}</div>
                  <div class="text-xs text-gray-500 mt-1 flex items-center gap-2">
                    <span>🛏️ {{ house.bedrooms }}</span>
                    <span>📐 {{ house.squareFeet?.toLocaleString() }} sqft</span>
                  </div>
                </td>
                <td class="px-6 py-4">
                  <span :class="['px-3 py-1 rounded-full text-[10px] font-bold tracking-wider uppercase', getStatusColor(house.status)]">
                    {{ house.status?.replace('_', ' ') }}
                  </span>
                </td>
                <td class="px-6 py-4 text-right">
                  <div class="flex items-center justify-end gap-3">
                    <button @click="openEditModal(house)" class="text-sky-600 hover:text-sky-700 dark:text-sky-400 dark:hover:text-sky-300 font-semibold transition-colors">
                      Edit
                    </button>
                    <button @click="deleteHouse(house.id)" class="text-rose-600 hover:text-rose-700 dark:text-rose-400 dark:hover:text-rose-300 font-semibold transition-colors">
                      Delete
                    </button>
                  </div>
                </td>
              </tr>
            </tbody>
          </table>
        </div>
      </div>
    </div>

    <!-- Add/Edit Modal (Placeholder for UI) -->
    <div v-if="showAddModal" role="dialog" aria-modal="true" aria-labelledby="house-modal-title" class="fixed inset-0 bg-gray-900/60 backdrop-blur-sm flex items-center justify-center z-[100] p-4 overflow-y-auto">
      <div class="card max-w-2xl w-full my-8 bg-white dark:bg-gray-900 shadow-2xl animate-fade-in-up">
        <div class="flex justify-between items-center mb-6">
          <h2 id="house-modal-title" class="text-2xl font-extrabold text-gray-900 dark:text-white">{{ editingHouse ? 'Edit House' : 'Add New House' }}</h2>
          <button type="button" @click="closeModal" aria-label="Close modal" class="w-11 h-11 rounded-full bg-gray-100 hover:bg-gray-200 dark:bg-gray-800 dark:hover:bg-gray-700 flex items-center justify-center text-gray-600 dark:text-gray-300 transition-colors">✕</button>
        </div>

        <form @submit.prevent="closeModal" class="space-y-4">
          <div class="grid grid-cols-1 sm:grid-cols-2 gap-4">
            <div class="sm:col-span-2">
              <label for="house-title" class="block text-sm font-semibold mb-2 text-gray-700 dark:text-gray-300">Title</label>
              <input id="house-title" type="text" class="input-field" placeholder="Modern Villa" required />
            </div>

            <div class="sm:col-span-2">
              <label for="house-description" class="block text-sm font-semibold mb-2 text-gray-700 dark:text-gray-300">Description</label>
              <textarea id="house-description" rows="3" class="input-field" placeholder="Describe the property..." required></textarea>
            </div>

            <div>
              <label for="house-price" class="block text-sm font-semibold mb-2 text-gray-700 dark:text-gray-300">Base Price ($)</label>
              <input id="house-price" type="number" class="input-field" placeholder="450000" required />
            </div>

            <div>
              <label for="house-size" class="block text-sm font-semibold mb-2 text-gray-700 dark:text-gray-300">Size (sqft)</label>
              <input id="house-size" type="number" class="input-field" placeholder="2500" required />
            </div>

            <div>
              <label for="house-type" class="block text-sm font-semibold mb-2 text-gray-700 dark:text-gray-300">Property Type</label>
              <select id="house-type" class="input-field" required>
                <option value="VILLA">Villa</option>
                <option value="CONDO">Condo</option>
                <option value="TOWNHOUSE">Townhouse</option>
                <option value="APARTMENT">Apartment</option>
              </select>
            </div>

            <div>
              <label for="house-status" class="block text-sm font-semibold mb-2 text-gray-700 dark:text-gray-300">Status</label>
              <select id="house-status" class="input-field" required>
                <option value="AVAILABLE">Available</option>
                <option value="PENDING">Pending</option>
                <option value="SOLD">Sold</option>
                <option value="DRAFT">Draft</option>
              </select>
            </div>

            <div>
              <label for="house-city" class="block text-sm font-semibold mb-2 text-gray-700 dark:text-gray-300">City</label>
              <input id="house-city" type="text" class="input-field" placeholder="City" required />
            </div>

            <div>
              <label for="house-state" class="block text-sm font-semibold mb-2 text-gray-700 dark:text-gray-300">State</label>
              <input id="house-state" type="text" class="input-field" placeholder="State" required />
            </div>
          </div>

          <div class="flex gap-3 pt-6 mt-4 border-t border-gray-100 dark:border-gray-800">
            <button type="submit" class="btn-primary flex-1 py-3">
              {{ editingHouse ? 'Update Property' : 'Publish Property' }}
            </button>
            <button type="button" @click="closeModal" class="btn-secondary px-6 shrink-0">
              Cancel
            </button>
          </div>
        </form>
      </div>
    </div>
  </AdminLayout>
</template>
