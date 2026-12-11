<script setup lang="ts">
import { ref, onMounted } from 'vue'
import AdminLayout from '@/components/layouts/AdminLayout.vue'
import { houseAPI, type House } from '@/api/houses'
import { useHouseStore } from '@/stores/house'

type HousePropertyType = House['propertyType']
type HouseStatus = House['status']

interface HouseFormState {
  title: string
  description: string
  basePrice: string
  squareFeet: string
  propertyType: HousePropertyType
  status: HouseStatus
  bedrooms: string
  bathrooms: string
  addressLine1: string
  city: string
  state: string
  country: string
  postalCode: string
}

const houseStore = useHouseStore()
const showAddModal = ref(false)
const editingHouse = ref<House | null>(null)
const isSubmitting = ref(false)
const deletingHouseId = ref<number | null>(null)
const formError = ref<string | null>(null)
const pageError = ref<string | null>(null)

const createEmptyForm = (): HouseFormState => ({
  title: '',
  description: '',
  basePrice: '',
  squareFeet: '',
  propertyType: 'VILLA',
  status: 'AVAILABLE',
  bedrooms: '3',
  bathrooms: '2',
  addressLine1: '',
  city: '',
  state: '',
  country: 'USA',
  postalCode: ''
})

const form = ref<HouseFormState>(createEmptyForm())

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

const getApiErrorMessage = (err: any, fallback: string): string => {
  const data = err?.response?.data

  if (typeof data === 'string' && data.trim()) {
    return data
  }

  if (data && typeof data === 'object') {
    if (typeof data.error === 'string' && data.error.trim()) {
      return data.error
    }
    if (typeof data.message === 'string' && data.message.trim()) {
      return data.message
    }
    if (data.errors && typeof data.errors === 'object') {
      const firstError = Object.values(data.errors)[0]
      if (typeof firstError === 'string' && firstError.trim()) {
        return firstError
      }
    }
  }

  if (typeof err?.message === 'string' && err.message.trim()) {
    return err.message
  }

  return fallback
}

const populateForm = (house: House) => {
  form.value = {
    title: house.title ?? '',
    description: house.description ?? '',
    basePrice: house.basePrice != null ? String(house.basePrice) : '',
    squareFeet: house.squareFeet != null ? String(house.squareFeet) : '',
    propertyType: house.propertyType ?? 'VILLA',
    status: house.status ?? 'AVAILABLE',
    bedrooms: house.bedrooms != null ? String(house.bedrooms) : '',
    bathrooms: house.bathrooms != null ? String(house.bathrooms) : '',
    addressLine1: house.addressLine1 ?? '',
    city: house.city ?? '',
    state: house.state ?? '',
    country: house.country ?? 'USA',
    postalCode: house.postalCode ?? ''
  }
}

const openAddModal = () => {
  editingHouse.value = null
  form.value = createEmptyForm()
  formError.value = null
  showAddModal.value = true
}

const openEditModal = (house: House) => {
  editingHouse.value = house
  populateForm(house)
  formError.value = null
  showAddModal.value = true
}

const resetAndCloseModal = () => {
  showAddModal.value = false
  editingHouse.value = null
  formError.value = null
  form.value = createEmptyForm()
}

const closeModal = () => {
  if (isSubmitting.value) return
  resetAndCloseModal()
}

const validateForm = (): string | null => {
  if (!form.value.title.trim()) {
    return 'Title is required.'
  }

  const basePrice = Number(form.value.basePrice)
  if (!Number.isFinite(basePrice) || basePrice <= 0) {
    return 'Base price must be greater than zero.'
  }

  const squareFeet = Number(form.value.squareFeet)
  if (!Number.isFinite(squareFeet) || squareFeet < 0) {
    return 'Size must be zero or greater.'
  }

  const bedrooms = Number(form.value.bedrooms)
  if (!Number.isInteger(bedrooms) || bedrooms < 0) {
    return 'Bedrooms must be a whole number of zero or more.'
  }

  const bathrooms = Number(form.value.bathrooms)
  if (!Number.isFinite(bathrooms) || bathrooms < 0) {
    return 'Bathrooms must be zero or more.'
  }

  if (!form.value.addressLine1.trim()) {
    return 'Address is required.'
  }
  if (!form.value.city.trim()) {
    return 'City is required.'
  }
  if (!form.value.state.trim()) {
    return 'State is required.'
  }
  if (!form.value.country.trim()) {
    return 'Country is required.'
  }
  if (!form.value.postalCode.trim()) {
    return 'Postal code is required.'
  }

  return null
}

const buildHousePayload = (): Partial<House> => {
  const payload: Partial<House> = {
    title: form.value.title.trim(),
    description: form.value.description.trim(),
    basePrice: Number(form.value.basePrice),
    squareFeet: Number(form.value.squareFeet),
    propertyType: form.value.propertyType,
    bedrooms: Number(form.value.bedrooms),
    bathrooms: Number(form.value.bathrooms),
    currency: editingHouse.value?.currency || 'USD',
    addressLine1: form.value.addressLine1.trim(),
    city: form.value.city.trim(),
    state: form.value.state.trim(),
    country: form.value.country.trim(),
    postalCode: form.value.postalCode.trim()
  }

  // CreateHouseRequest has no status field; new listings always start as AVAILABLE.
  if (editingHouse.value) {
    payload.status = form.value.status
  }

  return payload
}

const submitHouse = async () => {
  if (isSubmitting.value) return

  formError.value = null

  const validationError = validateForm()
  if (validationError) {
    formError.value = validationError
    return
  }

  const fallbackError = editingHouse.value
    ? 'Failed to update the house.'
    : 'Failed to create the house.'

  isSubmitting.value = true

  try {
    const payload = buildHousePayload()

    if (editingHouse.value) {
      const updated = await houseAPI.updateHouse(editingHouse.value.id, payload)
      houseStore.updateHouse({
        ...editingHouse.value,
        ...updated,
        images: updated.images?.length ? updated.images : editingHouse.value.images
      })
    } else {
      const created = await houseAPI.createHouse(payload)
      houseStore.addHouse(created)
    }

    resetAndCloseModal()
  } catch (err: any) {
    formError.value = getApiErrorMessage(err, fallbackError)
  } finally {
    isSubmitting.value = false
  }
}

const deleteHouse = async (house: House) => {
  if (deletingHouseId.value !== null) return
  if (!confirm(`Delete "${house.title}"? This action cannot be undone.`)) return

  pageError.value = null
  deletingHouseId.value = house.id

  try {
    await houseAPI.deleteHouse(house.id)
    houseStore.removeHouse(house.id)
  } catch (err: any) {
    pageError.value = getApiErrorMessage(err, 'Failed to delete the house.')
  } finally {
    deletingHouseId.value = null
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

      <div
        v-if="pageError"
        role="alert"
        class="mb-6 flex items-start justify-between gap-4 rounded-xl border border-rose-200 bg-rose-50 px-4 py-3 text-sm font-medium text-rose-700 dark:border-rose-900/60 dark:bg-rose-900/20 dark:text-rose-300"
      >
        <span>{{ pageError }}</span>
        <button
          type="button"
          aria-label="Dismiss error"
          class="text-rose-500 transition-colors hover:text-rose-700 dark:text-rose-400 dark:hover:text-rose-200"
          @click="pageError = null"
        >
          ✕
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
                    <button
                      @click="openEditModal(house)"
                      :disabled="deletingHouseId !== null"
                      class="text-sky-600 hover:text-sky-700 dark:text-sky-400 dark:hover:text-sky-300 font-semibold transition-colors disabled:cursor-not-allowed disabled:opacity-50"
                    >
                      Edit
                    </button>
                    <button
                      @click="deleteHouse(house)"
                      :disabled="deletingHouseId !== null"
                      class="text-rose-600 hover:text-rose-700 dark:text-rose-400 dark:hover:text-rose-300 font-semibold transition-colors disabled:cursor-not-allowed disabled:opacity-50"
                    >
                      {{ deletingHouseId === house.id ? 'Deleting...' : 'Delete' }}
                    </button>
                  </div>
                </td>
              </tr>
            </tbody>
          </table>
        </div>
      </div>
    </div>

    <!-- Add/Edit Modal -->
    <div v-if="showAddModal" role="dialog" aria-modal="true" aria-labelledby="house-modal-title" class="fixed inset-0 bg-gray-900/60 backdrop-blur-sm flex items-center justify-center z-[100] p-4 overflow-y-auto">
      <div class="card max-w-2xl w-full my-8 bg-white dark:bg-gray-900 shadow-2xl animate-fade-in-up">
        <div class="flex justify-between items-center mb-6">
          <h2 id="house-modal-title" class="text-2xl font-extrabold text-gray-900 dark:text-white">{{ editingHouse ? 'Edit House' : 'Add New House' }}</h2>
          <button
            type="button"
            @click="closeModal"
            :disabled="isSubmitting"
            aria-label="Close modal"
            class="w-11 h-11 rounded-full bg-gray-100 hover:bg-gray-200 dark:bg-gray-800 dark:hover:bg-gray-700 flex items-center justify-center text-gray-600 dark:text-gray-300 transition-colors disabled:cursor-not-allowed disabled:opacity-50"
          >
            ✕
          </button>
        </div>

        <form @submit.prevent="submitHouse" class="space-y-4">
          <div
            v-if="formError"
            role="alert"
            class="rounded-lg border border-rose-200 bg-rose-50 px-4 py-3 text-sm font-medium text-rose-700 dark:border-rose-900/60 dark:bg-rose-900/20 dark:text-rose-300"
          >
            {{ formError }}
          </div>

          <div class="grid grid-cols-1 sm:grid-cols-2 gap-4">
            <div class="sm:col-span-2">
              <label for="house-title" class="block text-sm font-semibold mb-2 text-gray-700 dark:text-gray-300">Title</label>
              <input id="house-title" v-model="form.title" type="text" class="input-field" placeholder="Modern Villa" maxlength="255" required />
            </div>

            <div class="sm:col-span-2">
              <label for="house-description" class="block text-sm font-semibold mb-2 text-gray-700 dark:text-gray-300">Description</label>
              <textarea id="house-description" v-model="form.description" rows="3" class="input-field" placeholder="Describe the property..."></textarea>
            </div>

            <div>
              <label for="house-price" class="block text-sm font-semibold mb-2 text-gray-700 dark:text-gray-300">Base Price ($)</label>
              <input id="house-price" v-model="form.basePrice" type="number" class="input-field" placeholder="450000" min="1" step="1000" required />
            </div>

            <div>
              <label for="house-size" class="block text-sm font-semibold mb-2 text-gray-700 dark:text-gray-300">Size (sqft)</label>
              <input id="house-size" v-model="form.squareFeet" type="number" class="input-field" placeholder="2500" min="0" step="1" required />
            </div>

            <div>
              <label for="house-bedrooms" class="block text-sm font-semibold mb-2 text-gray-700 dark:text-gray-300">Bedrooms</label>
              <input id="house-bedrooms" v-model="form.bedrooms" type="number" class="input-field" placeholder="3" min="0" step="1" required />
            </div>

            <div>
              <label for="house-bathrooms" class="block text-sm font-semibold mb-2 text-gray-700 dark:text-gray-300">Bathrooms</label>
              <input id="house-bathrooms" v-model="form.bathrooms" type="number" class="input-field" placeholder="2" min="0" step="0.5" required />
            </div>

            <div>
              <label for="house-type" class="block text-sm font-semibold mb-2 text-gray-700 dark:text-gray-300">Property Type</label>
              <select id="house-type" v-model="form.propertyType" class="input-field" required>
                <option value="VILLA">Villa</option>
                <option value="CONDO">Condo</option>
                <option value="TOWNHOUSE">Townhouse</option>
                <option value="APARTMENT">Apartment</option>
              </select>
            </div>

            <div>
              <label for="house-status" class="block text-sm font-semibold mb-2 text-gray-700 dark:text-gray-300">Status</label>
              <select
                id="house-status"
                v-model="form.status"
                class="input-field disabled:cursor-not-allowed disabled:opacity-60"
                :disabled="isSubmitting || !editingHouse"
                required
              >
                <option value="AVAILABLE">Available</option>
                <option value="PENDING">Pending</option>
                <option value="SOLD">Sold</option>
                <option value="DRAFT">Draft</option>
              </select>
              <p v-if="!editingHouse" class="mt-1 text-xs text-gray-500 dark:text-gray-400">
                New listings are created as Available. You can change the status after creation.
              </p>
            </div>

            <div class="sm:col-span-2">
              <label for="house-address" class="block text-sm font-semibold mb-2 text-gray-700 dark:text-gray-300">Address</label>
              <input id="house-address" v-model="form.addressLine1" type="text" class="input-field" placeholder="123 Main Street" maxlength="255" required />
            </div>

            <div>
              <label for="house-city" class="block text-sm font-semibold mb-2 text-gray-700 dark:text-gray-300">City</label>
              <input id="house-city" v-model="form.city" type="text" class="input-field" placeholder="City" maxlength="100" required />
            </div>

            <div>
              <label for="house-state" class="block text-sm font-semibold mb-2 text-gray-700 dark:text-gray-300">State</label>
              <input id="house-state" v-model="form.state" type="text" class="input-field" placeholder="State" maxlength="100" required />
            </div>

            <div>
              <label for="house-country" class="block text-sm font-semibold mb-2 text-gray-700 dark:text-gray-300">Country</label>
              <input id="house-country" v-model="form.country" type="text" class="input-field" placeholder="Country" maxlength="100" required />
            </div>

            <div>
              <label for="house-postal-code" class="block text-sm font-semibold mb-2 text-gray-700 dark:text-gray-300">Postal Code</label>
              <input id="house-postal-code" v-model="form.postalCode" type="text" class="input-field" placeholder="Postal code" maxlength="20" required />
            </div>
          </div>

          <div class="flex gap-3 pt-6 mt-4 border-t border-gray-100 dark:border-gray-800">
            <button type="submit" class="btn-primary flex-1 py-3 disabled:cursor-not-allowed disabled:opacity-60" :disabled="isSubmitting">
              <span v-if="isSubmitting" class="inline-flex items-center justify-center gap-2">
                <span class="h-4 w-4 animate-spin rounded-full border-2 border-white/40 border-t-white"></span>
                {{ editingHouse ? 'Updating...' : 'Publishing...' }}
              </span>
              <span v-else>{{ editingHouse ? 'Update Property' : 'Publish Property' }}</span>
            </button>
            <button type="button" @click="closeModal" class="btn-secondary px-6 shrink-0 disabled:cursor-not-allowed disabled:opacity-60" :disabled="isSubmitting">
              Cancel
            </button>
          </div>
        </form>
      </div>
    </div>
  </AdminLayout>
</template>
