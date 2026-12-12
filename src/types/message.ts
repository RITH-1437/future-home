export type MessageStatus = 'pending' | 'replied' | 'resolved'

export interface Message {
  id: number
  senderName: string
  senderEmail: string
  subject: string
  content: string
  status: MessageStatus
  houseId?: number
  createdAt: string
  updatedAt?: string
  reply?: string
  repliedAt?: string
}

export interface SendMessageData {
  senderName: string
  senderEmail: string
  subject: string
  content: string
  houseId?: number
}
