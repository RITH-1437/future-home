<script setup lang="ts">
import { ref } from 'vue'
import AdminLayout from '@/components/layouts/AdminLayout.vue'
import type { Message } from '@/types/message'

const messages = ref<Message[]>([
  {
    id: 1,
    senderId: 1,
    senderName: 'John Doe',
    subject: 'Question about Modern Villa',
    content: 'Hi, I am interested in the Modern Villa with Pool. Can you tell me more about the financing options?',
    status: 'pending',
    houseId: 1,
    createdAt: '2026-02-23T10:30:00',
  },
  {
    id: 2,
    senderId: 2,
    senderName: 'Jane Smith',
    subject: 'Location inquiry',
    content: 'Is the Luxury Penthouse close to downtown? What about parking options?',
    status: 'pending',
    houseId: 2,
    createdAt: '2026-02-22T14:20:00',
  },
  {
    id: 3,
    senderId: 3,
    senderName: 'Bob Johnson',
    subject: 'Thank you',
    content: 'Thank you for the quick response! I am very happy with my purchase.',
    status: 'resolved',
    createdAt: '2026-02-20T09:15:00',
    reply: 'You are welcome! Enjoy your new home!',
    repliedAt: '2026-02-20T10:00:00'
  }
])

const selectedMessage = ref<Message | null>(null)
const showReplyModal = ref(false)
const replyText = ref('')

const formatDate = (date: string) => {
  return new Date(date).toLocaleDateString('en-US', {
    year: 'numeric',
    month: 'short',
    day: 'numeric',
    hour: '2-digit',
    minute: '2-digit'
  })
}

const getStatusColor = (status: string) => {
  const colors: Record<string, string> = {
    pending: 'bg-yellow-100 text-yellow-800 dark:bg-yellow-900/30 dark:text-yellow-400',
    replied: 'bg-blue-100 text-blue-800 dark:bg-blue-900/30 dark:text-blue-400',
    resolved: 'bg-green-100 text-green-800 dark:bg-green-900/30 dark:text-green-400'
  }
  return colors[status] || colors.pending
}

const openReplyModal = (message: Message) => {
  selectedMessage.value = message
  replyText.value = message.reply || ''
  showReplyModal.value = true
}

const closeReplyModal = () => {
  showReplyModal.value = false
  selectedMessage.value = null
  replyText.value = ''
}

const sendReply = () => {
  if (!selectedMessage.value || !replyText.value.trim()) return

  selectedMessage.value.reply = replyText.value
  selectedMessage.value.status = 'replied'
  selectedMessage.value.repliedAt = new Date().toISOString()
  
  alert('Reply sent!')
  closeReplyModal()
}

const markAsResolved = (id: number) => {
  const message = messages.value.find(m => m.id === id)
  if (message) {
    message.status = 'resolved'
  }
}

</script>

<template>
  <AdminLayout>
    <div>
      <div class="mb-8">
        <h1 class="text-3xl font-bold mb-2">Messages</h1>
        <p class="text-gray-600 dark:text-gray-400">Customer inquiries and communication</p>
      </div>

      <!-- Stats -->
      <div class="grid grid-cols-1 md:grid-cols-3 gap-4 mb-8">
        <div class="card">
          <p class="text-sm text-gray-600 dark:text-gray-400 mb-1">Total Messages</p>
          <p class="text-2xl font-bold">{{ messages.length }}</p>
        </div>
        <div class="card">
          <p class="text-sm text-gray-600 dark:text-gray-400 mb-1">Pending</p>
          <p class="text-2xl font-bold text-yellow-600">
            {{ messages.filter(m => m.status === 'pending').length }}
          </p>
        </div>
        <div class="card">
          <p class="text-sm text-gray-600 dark:text-gray-400 mb-1">Resolved</p>
          <p class="text-2xl font-bold text-green-600">
            {{ messages.filter(m => m.status === 'resolved').length }}
          </p>
        </div>
      </div>

      <!-- Messages List -->
      <div class="space-y-4">
        <div v-for="message in messages" :key="message.id" class="card">
          <div class="flex items-start justify-between mb-4">
            <div class="flex-1">
              <div class="flex items-center gap-3 mb-2">
                <h3 class="text-xl font-bold">{{ message.subject }}</h3>
                <span :class="['px-3 py-1 rounded-full text-xs font-semibold uppercase', getStatusColor(message.status)]">
                  {{ message.status }}
                </span>
              </div>
              <div class="text-sm text-gray-600 dark:text-gray-400 mb-3">
                <span class="font-semibold">From:</span> {{ message.senderName }}
                <span class="mx-2">•</span>
                <span>{{ formatDate(message.createdAt) }}</span>
              </div>
            </div>
          </div>

          <!-- Message Content -->
          <div class="bg-gray-50 dark:bg-gray-700/50 rounded-lg p-4 mb-4">
            <p class="text-gray-700 dark:text-gray-300">{{ message.content }}</p>
          </div>

          <!-- Reply (if exists) -->
          <div v-if="message.reply" class="bg-blue-50 dark:bg-blue-900/30 rounded-lg p-4 mb-4 border-l-4 border-blue-500">
            <div class="text-sm text-blue-800 dark:text-blue-400 font-semibold mb-2">
              Your Reply • {{ formatDate(message.repliedAt!) }}
            </div>
            <p class="text-gray-700 dark:text-gray-300">{{ message.reply }}</p>
          </div>

          <!-- Actions -->
          <div class="flex gap-3">
            <button @click="openReplyModal(message)" class="btn-primary flex-1">
              {{ message.reply ? 'Edit Reply' : 'Reply' }}
            </button>
            <button
              v-if="message.status !== 'resolved'"
              @click="markAsResolved(message.id)"
              class="btn-secondary flex-1"
            >
              Mark as Resolved
            </button>
          </div>
        </div>
      </div>

      <!-- No Messages -->
      <div v-if="messages.length === 0" class="text-center py-12">
        <div class="text-6xl mb-4">✉️</div>
        <h3 class="text-2xl font-bold mb-2">No Messages</h3>
        <p class="text-gray-600 dark:text-gray-400">
          You don't have any messages yet
        </p>
      </div>
    </div>

    <!-- Reply Modal -->
    <div v-if="showReplyModal" role="dialog" aria-modal="true" aria-labelledby="reply-modal-title" class="fixed inset-0 bg-black/50 flex items-center justify-center z-50 p-4">
      <div class="card max-w-2xl w-full">
        <div class="flex justify-between items-center mb-6">
          <h2 id="reply-modal-title" class="text-2xl font-bold">Reply to Message</h2>
          <button type="button" @click="closeReplyModal" aria-label="Close reply modal" class="w-11 h-11 flex items-center justify-center rounded-full text-2xl hover:bg-gray-100 dark:hover:bg-gray-800 text-gray-600 dark:text-gray-300">×</button>
        </div>

        <div v-if="selectedMessage" class="space-y-4">
          <!-- Original Message -->
          <div class="bg-gray-50 dark:bg-gray-700/50 rounded-lg p-4">
            <div class="text-sm font-semibold mb-2">Original Message:</div>
            <div class="text-sm text-gray-600 dark:text-gray-400 mb-2">
              {{ selectedMessage.senderName }} • {{ formatDate(selectedMessage.createdAt) }}
            </div>
            <p class="text-gray-700 dark:text-gray-300">{{ selectedMessage.content }}</p>
          </div>

          <!-- Reply Input -->
          <div>
            <label for="reply-message-text" class="block text-sm font-medium mb-2">Your Reply</label>
            <textarea
              id="reply-message-text"
              v-model="replyText"
              rows="6"
              class="input-field"
              placeholder="Type your reply here..."
            ></textarea>
          </div>

          <!-- Actions -->
          <div class="flex gap-3">
            <button type="button" @click="sendReply" class="btn-primary flex-1 min-h-[44px]" :disabled="!replyText.trim()">
              Send Reply
            </button>
            <button type="button" @click="closeReplyModal" class="btn-secondary flex-1 min-h-[44px]">
              Cancel
            </button>
          </div>
        </div>
      </div>
    </div>
  </AdminLayout>
</template>
