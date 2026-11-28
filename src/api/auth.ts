import apiClient from './client'

// Authentication API
export interface LoginRequest {
  email: string
  password: string
}

export interface RegisterRequest {
  firstName: string
  lastName: string
  email: string
  password: string
  phone?: string
}

export interface AuthResponse {
  token: string
  refreshToken: string
  type: string
  expiresIn: number
  user: {
    id: number
    email: string
    firstName: string
    lastName: string
    role: string
    status: string
    emailVerified: boolean
    avatarUrl?: string
    createdAt: string
  }
}

export const authAPI = {
  async login(data: LoginRequest): Promise<AuthResponse> {
    const response = await apiClient.post('/auth/login', data)
    return response.data
  },

  async register(data: RegisterRequest): Promise<AuthResponse> {
    const response = await apiClient.post('/auth/register', data)
    return response.data
  },

  async refreshToken(refreshToken: string): Promise<AuthResponse> {
    const response = await apiClient.post('/auth/refresh', null, {
      params: { refreshToken }
    })
    return response.data
  },

  async logout(): Promise<void> {
    await apiClient.post('/auth/logout')
  }
}