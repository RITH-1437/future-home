<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import AdminLayout from '@/components/layouts/AdminLayout.vue'
import { messagesAPI } from '@/api/messages'
import type { Message } from '@/types/message'

const messages = ref<Message[]>([])
const loading = ref(true)
const error = ref('')
const replyError = ref('')
const selectedMessage = ref<Message | null>(null)
const showReplyModal = ref(false)
const replyText = ref('')
const savingReply = ref(false)
const resolvingId = ref<number | null>(null)

const stats = computed(() => ({
  total: messages.value.length,
  pending: messages.value.filter(m => m.status === 'pending').length,
  replied: messages.value.filter(m => m.status === 'replied').length,
  resolved: messages.value.filter(m => m.status === 'resolved').length
}))

const getApiErrorMessage = (err: any, fallback: string): string =>
  err.response?.data?.error || err.response?.data?.message || fallback

const loadMessages = async () => {
  loading.value = true
  error.value = ''

  try {
    messages.value = await messagesAPI.getMessages()
  } catch (err: any) {
    error.value = getApiErrorMessage(err, 'Failed to load messages.')
  } finally {
    loading.value = false
  }
}

const replaceMessage = (updated: Message) => {
  const index = messages.value.findIndex(message => message.id === updated.id)
  if (index !== -1) {
    messages.value[index] = updated
  }
}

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
  replyError.value = ''
  showReplyModal.value = true
}

const closeReplyModal = () => {
  showReplyModal.value = false
  selectedMessage.value = null
  replyText.value = ''
  replyError.value = ''
}

const sendReply = async () => {
  if (!selectedMessage.value || !replyText.value.trim() || savingReply.value) return

  savingReply.value = true
  replyError.value = ''

  try {
    const updated = await messagesAPI.replyToMessage(
      selectedMessage.value.id,
      replyText.value.trim()
    )
    replaceMessage(updated)
    closeReplyModal()
  } catch (err: any) {
    replyError.value = getApiErrorMessage(err, 'Failed to send the reply.')
  } finally {
    savingReply.value = false
  }
}

const markAsResolved = async (id: number) => {
  if (resolvingId.value !== null) return

  resolvingId.value = id
  error.value = ''

  try {
    replaceMessage(await messagesAPI.resolveMessage(id))
  } catch (err: any) {
    error.value = getApiErrorMessage(err, 'Failed to resolve the message.')
  } finally {
    resolvingId.value = null
  }
}

onMounted(loadMessages)
</script>

<template>
  <AdminLayout>
    <div>
      <div class="mb-8">
        <h1 class="text-3xl font-bold mb-2">Messages</h1>
        <p class="text-gray-600 dark:text-gray-400">Customer inquiries and communication</p>
      </div>

      <!-- Error banner -->
      <div
        v-if="error"
        role="alert"
        class="mb-6 bg-red-50 dark:bg-red-900/30 border border-red-200 dark:border-red-800 text-red-700 dark:text-red-300 px-4 py-3 rounded-lg"
      >
        {{ error }}
      </div>

      <!-- Stats -->
      <div class="grid grid-cols-1 md:grid-cols-4 gap-4 mb-8">
        <div class="card">
          <p class="text-sm text-gray-600 dark:text-gray-400 mb-1">Total Messages</p>
          <p class="text-2xl font-bold">{{ stats.total }}</p>
        </div>
        <div class="card">
          <p class="text-sm text-gray-600 dark:text-gray-400 mb-1">Pending</p>
          <p class="text-2xl font-bold text-yellow-600">{{ stats.pending }}</p>
        </div>
        <div class="card">
          <p class="text-sm text-gray-600 dark:text-gray-400 mb-1">Replied</p>
          <p class="text-2xl font-bold text-blue-600">{{ stats.replied }}</p>
        </div>
        <div class="card">
          <p class="text-sm text-gray-600 dark:text-gray-400 mb-1">Resolved</p>
          <p class="text-2xl font-bold text-green-600">{{ stats.resolved }}</p>
        </div>
      </div>

      <!-- Loading -->
      <div v-if="loading" class="card text-center py-12 text-gray-600 dark:text-gray-400">
        Loading messages...
      </div>

      <!-- Messages List -->
      <div v-else class="space-y-4">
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
                <span class="mx-2">&lt;{{ message.senderEmail }}&gt;</span>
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
              Your Reply &middot; {{ formatDate(message.repliedAt!) }}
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
              :disabled="resolvingId === message.id"
            >
              {{ resolvingId === message.id ? 'Resolving...' : 'Mark as Resolved' }}
            </button>
          </div>
        </div>
      </div>

      <!-- No Messages -->
      <div v-if="!loading && messages.length === 0" class="text-center py-12">
        <div class="text-6xl mb-4">&#128233;</div>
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
          <button type="button" @click="closeReplyModal" aria-label="Close reply modal" class="w-11 h-11 flex items-center justify-center rounded-full text-2xl hover:bg-gray-100 dark:hover:bg-gray-800 text-gray-600 dark:text-gray-300">x</button>
        </div>

        <div v-if="selectedMessage" class="space-y-4">
          <!-- Original Message -->
          <div class="bg-gray-50 dark:bg-gray-700/50 rounded-lg p-4">
            <div class="text-sm font-semibold mb-2">Original Message:</div>
            <div class="text-sm text-gray-600 dark:text-gray-400 mb-2">
              {{ selectedMessage.senderName }} &lt;{{ selectedMessage.senderEmail }}&gt; &middot; {{ formatDate(selectedMessage.createdAt) }}
            </div>
            <p class="text-gray-700 dark:text-gray-300">{{ selectedMessage.content }}</p>
          </div>

          <!-- Reply Error -->
          <div
            v-if="replyError"
            role="alert"
            class="bg-red-50 dark:bg-red-900/30 border border-red-200 dark:border-red-800 text-red-700 dark:text-red-300 px-4 py-3 rounded-lg"
          >
            {{ replyError }}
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
            <button type="button" @click="sendReply" class="btn-primary flex-1 min-h-[44px]" :disabled="savingReply || !replyText.trim()">
              {{ savingReply ? 'Sending...' : 'Send Reply' }}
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
