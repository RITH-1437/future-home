import apiClient from './client'
import type { Message, MessageStatus, SendMessageData } from '@/types/message'

interface ApiEnvelope<T> {
  success: boolean
  data: T
  message?: string
  error?: string
}

export const messagesAPI = {
  async createMessage(payload: SendMessageData): Promise<Message> {
    const response = await apiClient.post<ApiEnvelope<Message>>('/messages', payload)
    return response.data.data
  },

  async getMessages(status?: MessageStatus): Promise<Message[]> {
    const response = await apiClient.get<ApiEnvelope<Message[]>>('/admin/messages', {
      params: status ? { status: status.toUpperCase() } : undefined
    })
    return response.data.data || []
  },

  async replyToMessage(id: number, reply: string): Promise<Message> {
    const response = await apiClient.patch<ApiEnvelope<Message>>(`/admin/messages/${id}/reply`, {
      reply
    })
    return response.data.data
  },

  async resolveMessage(id: number): Promise<Message> {
    const response = await apiClient.patch<ApiEnvelope<Message>>(`/admin/messages/${id}/resolve`)
    return response.data.data
  }
}
