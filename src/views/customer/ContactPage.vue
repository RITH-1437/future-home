<script setup lang="ts">
import { ref } from 'vue'
import { RouterLink } from 'vue-router'
import MainLayout from '@/components/layouts/MainLayout.vue'
import { messagesAPI } from '@/api/messages'

const form = ref({
  name: '',
  email: '',
  subject: '',
  message: ''
})

const success = ref(false)
const error = ref('')
const sending = ref(false)

const handleSubmit = async () => {
  error.value = ''
  success.value = false

  if (!form.value.name || !form.value.email || !form.value.subject || !form.value.message) {
    error.value = 'Please fill in all fields'
    return
  }

  sending.value = true

  try {
    await messagesAPI.createMessage({
      senderName: form.value.name.trim(),
      senderEmail: form.value.email.trim(),
      subject: form.value.subject.trim(),
      content: form.value.message.trim()
    })

    success.value = true
    form.value = { name: '', email: '', subject: '', message: '' }
  } catch (err: any) {
    error.value =
      err.response?.data?.error ||
      err.response?.data?.message ||
      'Failed to send your message. Please try again.'
  } finally {
    sending.value = false
  }
}
</script>

<template>
  <MainLayout>
    <!-- Page header -->
    <div class="bg-gradient-to-br from-slate-900 via-blue-950 to-sky-900 text-white py-16 relative overflow-hidden">
      <div class="absolute inset-0 opacity-[0.04]" style="background-image: linear-gradient(rgba(148,219,255,1) 1px, transparent 1px), linear-gradient(90deg, rgba(148,219,255,1) 1px, transparent 1px); background-size: 60px 60px; pointer-events:none;"></div>
      <div class="max-w-5xl mx-auto px-4 sm:px-6 lg:px-8 relative z-10 text-center">
        <span class="inline-flex items-center gap-2 bg-sky-500/10 border border-sky-500/20 text-sky-300 px-4 py-1.5 rounded-full text-sm font-semibold mb-4 backdrop-blur-sm">
          💬 Get In Touch
        </span>
        <h1 class="text-4xl md:text-5xl font-extrabold tracking-tight mb-3">Contact Us</h1>
        <p class="text-lg text-slate-300">Have questions? We'd love to hear from you.</p>
      </div>
    </div>

    <!-- Main Content -->
    <div class="bg-slate-50 dark:bg-gray-950 min-h-[60vh]">
      <div class="max-w-5xl mx-auto px-4 sm:px-6 lg:px-8 py-16">
        <div class="grid grid-cols-1 md:grid-cols-2 gap-8">
          <!-- Contact Form -->
          <div class="card">
            <h2 class="text-2xl font-bold mb-6 dark:text-white text-gray-900">Send us a message</h2>
            
            <form @submit.prevent="handleSubmit" class="space-y-4">
              <!-- Success Message -->
              <div v-if="success" role="status" aria-live="polite" class="bg-green-50 dark:bg-green-900/30 border border-green-200 dark:border-green-800 text-green-700 dark:text-green-300 px-4 py-3 rounded-lg">
                Message sent successfully! We'll get back to you soon.
              </div>

              <!-- Error Message -->
              <div v-if="error" role="alert" class="bg-red-50 dark:bg-red-900/30 border border-red-200 dark:border-red-800 text-red-700 dark:text-red-300 px-4 py-3 rounded-lg">
                {{ error }}
              </div>

              <div>
                <label for="contact-name" class="block text-sm font-medium mb-2 dark:text-gray-200 text-gray-700">Your Name</label>
                <input id="contact-name" v-model="form.name" type="text" autocomplete="name" required class="input-field" />
              </div>

              <div>
                <label for="contact-email" class="block text-sm font-medium mb-2 dark:text-gray-200 text-gray-700">Email Address</label>
                <input id="contact-email" v-model="form.email" type="email" autocomplete="email" required class="input-field" />
              </div>

              <div>
                <label for="contact-subject" class="block text-sm font-medium mb-2 dark:text-gray-200 text-gray-700">Subject</label>
                <input id="contact-subject" v-model="form.subject" type="text" required class="input-field" />
              </div>

              <div>
                <label for="contact-message" class="block text-sm font-medium mb-2 dark:text-gray-200 text-gray-700">Message</label>
                <textarea id="contact-message" v-model="form.message" rows="5" required class="input-field"></textarea>
              </div>

              <button type="submit" class="btn-primary w-full min-h-[44px]" :disabled="sending" :aria-busy="sending">
                {{ sending ? 'Sending...' : 'Send Message' }}
              </button>
            </form>
          </div>

          <!-- Contact Info -->
          <div class="space-y-6">
            <div class="card">
              <div class="flex items-start space-x-4">
                <div class="text-3xl">📧</div>
                <div>
                  <h3 class="font-semibold text-lg mb-1 dark:text-white text-gray-900">Email</h3>
                  <p class="text-gray-600 dark:text-gray-400">info@futurehome.com</p>
                  <p class="text-gray-600 dark:text-gray-400">support@futurehome.com</p>
                </div>
              </div>
            </div>

            <div class="card">
              <div class="flex items-start space-x-4">
                <div class="text-3xl">📱</div>
                <div>
                  <h3 class="font-semibold text-lg mb-1 dark:text-white text-gray-900">Phone</h3>
                  <p class="text-gray-600 dark:text-gray-400">+1 (555) 123-4567</p>
                  <p class="text-gray-600 dark:text-gray-400">Mon-Fri 9am-6pm EST</p>
                </div>
              </div>
            </div>

            <div class="card">
              <div class="flex items-start space-x-4">
                <div class="text-3xl">📍</div>
                <div>
                  <h3 class="font-semibold text-lg mb-1 dark:text-white text-gray-900">Office</h3>
                  <p class="text-gray-600 dark:text-gray-400">123 Real Estate Avenue</p>
                  <p class="text-gray-600 dark:text-gray-400">City, State 12345</p>
                </div>
              </div>
            </div>

            <div class="card bg-primary-50 dark:bg-primary-900/40 border-2 border-primary-200 dark:border-primary-800">
              <h3 class="font-semibold text-lg mb-2 dark:text-white text-gray-900">Need immediate assistance?</h3>
              <p class="text-sm text-gray-700 dark:text-gray-300 mb-4">
                Our customer support team is ready to help you find your dream home.
              </p>
              <RouterLink to="/houses" class="btn-primary">
                Browse Houses
              </RouterLink>
            </div>
          </div>
        </div>
      </div>
    </div>
  </MainLayout>
</template>
