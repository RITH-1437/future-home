import * as THREE from 'three'

export interface RoomInfo {
  id: string
  name: string
  description: string
  position: THREE.Vector3
  area?: number
  features?: string[]
  color?: string
}

export interface Hotspot {
  id: string
  room: RoomInfo
  position: THREE.Vector3
  screenPosition: { x: number; y: number }
  visible: boolean
}

export interface ModelLoadProgress {
  loaded: number
  total: number
  percentage: number
}

export interface ThreeDConfig {
  enableShadows?: boolean
  backgroundColor?: number | string
  cameraPosition?: THREE.Vector3
  autoRotate?: boolean
  enableVR?: boolean
  enableControls?: boolean
}

export interface ModelMetadata {
  id: number
  name: string
  format: 'gltf' | 'obj' | 'fbx'
  size: number
  url: string
  thumbnail?: string
  rooms?: RoomInfo[]
  animations?: string[]
}

export interface VRControllerState {
  connected: boolean
  position: THREE.Vector3
  rotation: THREE.Euler
  buttons: { [key: string]: boolean }
}

export interface PerformanceMetrics {
  fps: number
  drawCalls: number
  triangles: number
  points: number
  lines: number
  memory: {
    geometries: number
    textures: number
    total: number
  }
}

export type ViewerMode = 'gallery' | '3d' | 'vr'
export type CameraMode = 'orbit' | 'flythrough' | 'walkthrough'
export type RenderQuality = 'low' | 'medium' | 'high' | 'ultra'

// Customization-related types
export interface CustomizationHistoryItem {
  id: string
  description: string
  timestamp: number
  type: CustomizationChangeType
  state?: any
  costDelta: number
  stats?: {
    materialsCount?: number
    furnitureCount?: number
    lightsCount?: number
  }
}

export type CustomizationChangeType = 
  | 'material' | 'furniture' | 'lighting' | 'layout' 
  | 'color' | 'texture' | 'position' | 'scale' | 'rotation'
  | 'add' | 'remove' | 'modify'

export interface CustomizationPreset {
  id: string
  name: string
  description?: string
  style: string
  category: string
  tags: string[]
  customizations: any
  thumbnail: string
  estimatedCost: number
  isPublic?: boolean
  createdAt: number
  updatedAt: number
  author: string
}

export interface ComparisonSnapshot {
  id: string
  type: 'before' | 'after'
  imageUrl: string
  timestamp: number
  cost: number
  stats?: {
    materialsCount?: number
    furnitureCount?: number
    lightsCount?: number
  }
}

// Customization data structure
export interface Customization {
  id: number
  houseId: number
  userId: number
  name: string
  customizationState: Record<string, any>
  changeHistory: CustomizationHistoryItem[]
  totalCost: number
  metadata: Record<string, any>
  createdAt: Date
  updatedAt: Date
}

// Cost breakdown structure
export interface CostBreakdown {
  items: CostItem[]
  subtotal: number
  tax: number
  shipping: number
  installation: number
  total: number
  currency: string
  region: string
  breakdown: {
    materials: number
    furniture: number
    lighting: number
    labor: number
  }
}

export interface CostItem {
  id: string
  name: string
  category: 'material' | 'furniture' | 'lighting' | 'labor'
  quantity: number
  unitPrice: number
  totalPrice: number
  description?: string
}

// Share link structure
export interface ShareLink {
  id: number
  token: string
  customizationId: number
  expiresAt: Date
  createdAt: Date
}

export interface ChangeItem {
  id: string
  type: 'addition' | 'removal' | 'modification'
  title: string
  description: string
  costImpact: number
}