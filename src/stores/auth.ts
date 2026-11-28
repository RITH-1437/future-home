import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { authAPI, type LoginRequest, type RegisterRequest, type AuthResponse } from '@/api/auth'

export interface User {
  id: number
  email: string
  firstName: string
  lastName: string
  role: 'CUSTOMER' | 'ADMIN' | 'SUPER_ADMIN'
  status: 'ACTIVE' | 'INACTIVE' | 'SUSPENDED'
  emailVerified: boolean
  avatarUrl?: string
  createdAt: string
}

export const useAuthStore = defineStore('auth', () => {
  // State
  const user = ref<User | null>(null)
  const token = ref<string | null>(localStorage.getItem('auth_token'))
  const currentRefreshToken = ref<string | null>(localStorage.getItem('refresh_token'))
  const isLoading = ref(false)
  const error = ref<string | null>(null)

  // Getters
  const isAuthenticated = computed(() => !!token.value && !!user.value)
  const isCustomer = computed(() => user.value?.role === 'CUSTOMER')
  const isAdmin = computed(() => user.value?.role === 'ADMIN' || user.value?.role === 'SUPER_ADMIN')
  const fullName = computed(() => 
    user.value ? `${user.value.firstName} ${user.value.lastName}` : ''
  )

  // Actions
  const login = async (credentials: LoginRequest) => {
    isLoading.value = true
    error.value = null

    try {
      const response: AuthResponse = await authAPI.login(credentials)
      
      // Store tokens
      token.value = response.token
      currentRefreshToken.value = response.refreshToken
      localStorage.setItem('auth_token', response.token)
      localStorage.setItem('refresh_token', response.refreshToken)
      
      // Store user data
      user.value = response.user as User
      localStorage.setItem('user_data', JSON.stringify(response.user))
      
      return response
    } catch (err: any) {
      error.value = err.response?.data?.message || 'Login failed'
      throw err
    } finally {
      isLoading.value = false
    }
  }

  const register = async (userData: RegisterRequest) => {
    isLoading.value = true
    error.value = null

    try {
      const response: AuthResponse = await authAPI.register(userData)
      
      // Update tokens
      token.value = response.token
      currentRefreshToken.value = response.refreshToken
      localStorage.setItem('auth_token', response.token)
      localStorage.setItem('refresh_token', response.refreshToken)
      
      // Update user data
      user.value = response.user as User
      localStorage.setItem('user_data', JSON.stringify(response.user))
      
      return response
    } catch (err: any) {
      error.value = err.response?.data?.message || 'Registration failed'
      throw err
    } finally {
      isLoading.value = false
    }
  }

  const refreshAuthToken = async () => {
    if (!currentRefreshToken.value) {
      throw new Error('No refresh token available')
    }

    try {
      const response: AuthResponse = await authAPI.refreshToken(currentRefreshToken.value)
      
      // Update tokens
      token.value = response.token
      currentRefreshToken.value = response.refreshToken
      localStorage.setItem('auth_token', response.token)
      localStorage.setItem('refresh_token', response.refreshToken)
      
      // Update user data
      user.value = response.user as User
      localStorage.setItem('user_data', JSON.stringify(response.user))
      
      return response
    } catch (err) {
      // If refresh fails, logout user
      logout()
      throw err
    }
  }

  const logout = async () => {
    isLoading.value = true
    
    try {
      if (token.value) {
        await authAPI.logout()
      }
    } catch (err) {
      console.error('Logout error:', err)
    } finally {
      // Clear all auth data
      user.value = null
      token.value = null
      currentRefreshToken.value = null
      error.value = null
      
      // Clear localStorage
      localStorage.removeItem('auth_token')
      localStorage.removeItem('refresh_token')
      localStorage.removeItem('user_data')
      
      isLoading.value = false
    }
  }

  const loadUserFromStorage = () => {
    // Try to restore auth state from localStorage
    const storedToken = localStorage.getItem('auth_token')
    const storedRefreshToken = localStorage.getItem('refresh_token')
    const storedUser = localStorage.getItem('user_data')

    if (storedToken && storedRefreshToken && storedUser) {
      token.value = storedToken
      currentRefreshToken.value = storedRefreshToken
      try {
        user.value = JSON.parse(storedUser)
      } catch (err) {
        console.error('Failed to parse stored user data:', err)
        logout()
      }
    }
  }

  const updateUser = (updatedUser: Partial<User>) => {
    if (user.value) {
      user.value = { ...user.value, ...updatedUser }
      localStorage.setItem('user_data', JSON.stringify(user.value))
    }
  }

  const clearError = () => {
    error.value = null
  }

  // Initialize auth state when store is created
  loadUserFromStorage()

  return {
    // State
    user,
    token,
    refreshTokenValue: currentRefreshToken,
    isLoading,
    error,
    
    // Getters
    isAuthenticated,
    isCustomer,
    isAdmin,
    fullName,
    
    // Actions
    login,
    register,
    refreshToken: refreshAuthToken,
    logout,
    loadUserFromStorage,
    updateUser,
    clearError
  }
})
