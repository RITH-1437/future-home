<template>
  <component
    :is="iconComponent"
    :class="className"
    v-bind="$attrs"
  />
</template>

<script setup lang="ts">
import { computed } from 'vue'
import {
  HomeIcon,
  EyeIcon,
  ViewColumnsIcon,
  Squares2X2Icon,
  BuildingOfficeIcon,
  PlusIcon,
  MinusIcon,
  ArrowPathIcon,
  CameraIcon,
  ArrowsPointingOutIcon,
  ArrowsPointingInIcon,
  ExclamationTriangleIcon,
  MagnifyingGlassIcon,
  HeartIcon,
  ChatBubbleLeftRightIcon,
  UserIcon,
  Cog6ToothIcon,
  ShoppingCartIcon,
  DocumentTextIcon,
  BanknotesIcon,
  MapPinIcon,
  StarIcon,
  CheckCircleIcon,
  XMarkIcon,
  InformationCircleIcon,
  ArrowLeftIcon,
  ArrowRightIcon,
  ChevronDownIcon,
  ChevronUpIcon,
  Bars3Icon,
  XCircleIcon,
  PlayIcon,
  PauseIcon,
  SunIcon,
  MoonIcon
} from '@heroicons/vue/24/outline'

interface Props {
  name: string
  size?: 'xs' | 'sm' | 'md' | 'lg' | 'xl'
  class?: string
}

const props = withDefaults(defineProps<Props>(), {
  size: 'md'
})

const iconMap = {
  // Navigation & UI
  home: HomeIcon,
  eye: EyeIcon,
  'view-columns': ViewColumnsIcon,
  'view-grid': Squares2X2Icon,
  'building-office': BuildingOfficeIcon,
  
  // Actions
  plus: PlusIcon,
  minus: MinusIcon,
  refresh: ArrowPathIcon,
  camera: CameraIcon,
  maximize: ArrowsPointingOutIcon,
  minimize: ArrowsPointingInIcon,
  search: MagnifyingGlassIcon,
  
  // Status & Feedback
  'exclamation-triangle': ExclamationTriangleIcon,
  'check-circle': CheckCircleIcon,
  'x-mark': XMarkIcon,
  'information-circle': InformationCircleIcon,
  'x-circle': XCircleIcon,
  
  // User & Social
  heart: HeartIcon,
  'chat-bubble': ChatBubbleLeftRightIcon,
  user: UserIcon,
  star: StarIcon,
  
  // E-commerce
  'shopping-cart': ShoppingCartIcon,
  banknotes: BanknotesIcon,
  
  // Content
  document: DocumentTextIcon,
  'map-pin': MapPinIcon,
  
  // Navigation
  'arrow-left': ArrowLeftIcon,
  'arrow-right': ArrowRightIcon,
  'chevron-down': ChevronDownIcon,
  'chevron-up': ChevronUpIcon,
  
  // Menu
  bars: Bars3Icon,
  
  // Settings
  settings: Cog6ToothIcon,
  
  // Media
  play: PlayIcon,
  pause: PauseIcon,
  
  // Theme
  sun: SunIcon,
  moon: MoonIcon
}

const iconComponent = computed(() => {
  return iconMap[props.name as keyof typeof iconMap] || InformationCircleIcon
})

const sizeClasses = {
  xs: 'w-3 h-3',
  sm: 'w-4 h-4', 
  md: 'w-5 h-5',
  lg: 'w-6 h-6',
  xl: 'w-8 h-8'
}

const className = computed(() => {
  const sizeClass = sizeClasses[props.size]
  return `${sizeClass} ${props.class || ''}`
})
</script>