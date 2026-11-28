export interface Message {
  id: number
  senderId: number
  senderName: string
  subject: string
  content: string
  status: 'pending' | 'replied' | 'resolved'
  houseId?: number
  createdAt: string
  reply?: string
  repliedAt?: string
}

export interface SendMessageData {
  subject: string
  content: string
  houseId?: number
}
