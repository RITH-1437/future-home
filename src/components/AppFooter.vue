<script setup lang="ts">
import { RouterLink } from 'vue-router'
</script>

<template>
  <footer class="bg-gray-800 dark:bg-gray-900 text-white mt-auto">
    <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-12">
      <div class="grid grid-cols-1 md:grid-cols-4 gap-8">
        <!-- About -->
        <div>
          <h3 class="text-lg font-semibold mb-4">🏠 Future Home</h3>
          <p class="text-gray-400 text-sm">
            Smart Real Estate Customization & Installment Platform. Find your dream home with flexible payment options.
          </p>
        </div>

        <!-- Quick Links -->
        <div>
          <h3 class="text-lg font-semibold mb-4">Quick Links</h3>
          <ul class="space-y-2 text-sm">
            <li><RouterLink to="/" class="text-gray-400 hover:text-white transition">Home</RouterLink></li>
            <li><RouterLink to="/houses" class="text-gray-400 hover:text-white transition">Browse Houses</RouterLink></li>
            <li><RouterLink to="/contact" class="text-gray-400 hover:text-white transition">Contact Us</RouterLink></li>
          </ul>
        </div>

        <!-- Features -->
        <div>
          <h3 class="text-lg font-semibold mb-4">Features</h3>
          <ul class="space-y-2 text-sm text-gray-400">
            <li>✓ Smart Customization</li>
            <li>✓ Installment Payments</li>
            <li>✓ Interactive Maps</li>
            <li>✓ Secure Transactions</li>
          </ul>
        </div>

        <!-- Contact -->
        <div>
          <h3 class="text-lg font-semibold mb-4">Contact</h3>
          <ul class="space-y-2 text-sm text-gray-400">
            <li>📧 info@futurehome.com</li>
            <li>📱 +1 (555) 123-4567</li>
            <li>📍 123 Real Estate Ave, City</li>
          </ul>
        </div>
      </div>

      <div class="border-t border-gray-700 mt-8 pt-8 text-center text-sm text-gray-400">
        <p>&copy; {{ new Date().getFullYear() }} Future Home. All rights reserved.</p>
      </div>
    </div>
  </footer>
</template>
