import * as THREE from 'three'
import { MaterialLibrary, type MaterialOption, type CustomizationState } from './MaterialLibrary'
import { ProceduralHouseGenerator } from './ProceduralHouseGenerator'

export interface CustomizationChange {
  id: string
  type: 'material' | 'furniture' | 'lighting' | 'layout'
  target: string // room ID, furniture ID, etc.
  property: string // color, material, position, etc.
  oldValue: any
  newValue: any
  cost: number
  timestamp: number
}

export class RealTimeCustomizer {
  private scene: THREE.Scene
  private houseModel: THREE.Group
  private materialLibrary: MaterialLibrary
  private customizationState: CustomizationState
  private changeHistory: CustomizationChange[] = []
  private materialCache: Map<string, THREE.Material> = new Map()
  private raycaster: THREE.Raycaster
  private mouse: THREE.Vector2
  private camera: THREE.Camera
  private renderer: THREE.WebGLRenderer

  constructor(
    scene: THREE.Scene,
    houseModel: THREE.Group,
    camera: THREE.Camera,
    renderer: THREE.WebGLRenderer
  ) {
    this.scene = scene
    this.houseModel = houseModel
    this.camera = camera
    this.renderer = renderer
    this.materialLibrary = new MaterialLibrary()
    this.raycaster = new THREE.Raycaster()
    this.mouse = new THREE.Vector2()
    
    this.customizationState = {
      walls: {},
      floors: {},
      ceilings: {},
      furniture: {},
      lighting: {},
      layout: {},
      totalCost: 0
    }

    this.setupEventListeners()
  }

  private setupEventListeners() {
    // Mouse interaction for selecting objects to customize
    const canvas = this.renderer.domElement
    
    canvas.addEventListener('click', (event) => {
      this.handleMouseClick(event)
    })

    canvas.addEventListener('mousemove', (event) => {
      this.handleMouseMove(event)
    })
  }

  private handleMouseClick(event: MouseEvent) {
    this.updateMousePosition(event)
    
    this.raycaster.setFromCamera(this.mouse, this.camera)
    const intersects = this.raycaster.intersectObjects(this.houseModel.children, true)
    
    if (intersects.length > 0) {
      const clickedObject = intersects[0].object
      this.selectObject(clickedObject)
    }
  }

  private handleMouseMove(event: MouseEvent) {
    this.updateMousePosition(event)
    
    this.raycaster.setFromCamera(this.mouse, this.camera)
    const intersects = this.raycaster.intersectObjects(this.houseModel.children, true)
    
    // Update cursor based on hoverable objects
    const canvas = this.renderer.domElement
    if (intersects.length > 0) {
      const hoveredObject = intersects[0].object
      if (this.isCustomizable(hoveredObject)) {
        canvas.style.cursor = 'pointer'
      } else {
        canvas.style.cursor = 'default'
      }
    } else {
      canvas.style.cursor = 'default'
    }
  }

  private updateMousePosition(event: MouseEvent) {
    const canvas = this.renderer.domElement
    const rect = canvas.getBoundingClientRect()
    
    this.mouse.x = ((event.clientX - rect.left) / rect.width) * 2 - 1
    this.mouse.y = -((event.clientY - rect.top) / rect.height) * 2 + 1
  }

  private selectObject(object: THREE.Object3D) {
    if (!this.isCustomizable(object)) return
    
    // Highlight selected object
    this.highlightObject(object)
    
    // Emit selection event
    this.emitObjectSelected(object)
  }

  private isCustomizable(object: THREE.Object3D): boolean {
    // Check if object can be customized based on its name or type
    const name = object.name.toLowerCase()
    return name.includes('wall') || 
           name.includes('floor') || 
           name.includes('furniture') ||
           name.includes('door') ||
           name.includes('window')
  }

  private highlightObject(object: THREE.Object3D) {
    // Remove previous highlights
    this.removeAllHighlights()
    
    // Add highlight to selected object
    if (object instanceof THREE.Mesh) {
      const edges = new THREE.EdgesGeometry(object.geometry)
      const line = new THREE.LineSegments(
        edges,
        new THREE.LineBasicMaterial({ color: 0x00ff00, linewidth: 2 })
      )
      line.name = 'highlight'
      object.add(line)
    }
  }

  private removeAllHighlights() {
    this.houseModel.traverse((child) => {
      const highlight = child.getObjectByName('highlight')
      if (highlight) {
        child.remove(highlight)
      }
    })
  }

  private emitObjectSelected(object: THREE.Object3D) {
    const event = new CustomEvent('objectSelected', {
      detail: {
        object,
        position: object.position,
        name: object.name,
        type: this.getObjectType(object)
      }
    })
    
    this.renderer.domElement.dispatchEvent(event)
  }

  private getObjectType(object: THREE.Object3D): string {
    const name = object.name.toLowerCase()
    if (name.includes('wall')) return 'wall'
    if (name.includes('floor')) return 'floor'
    if (name.includes('ceiling')) return 'ceiling'
    if (name.includes('furniture')) return 'furniture'
    if (name.includes('door')) return 'door'
    if (name.includes('window')) return 'window'
    return 'unknown'
  }

  public applyMaterial(targetId: string, materialId: string, roomId?: string): boolean {
    try {
      const material = this.materialLibrary.getMaterialById(materialId)
      if (!material) {
        console.error('Material not found:', materialId)
        return false
      }

      // Get or create Three.js material
      const threeMaterial = this.getOrCreateThreeMaterial(material)
      
      // Find target objects in the scene
      const targets = this.findTargetObjects(targetId, roomId)
      
      if (targets.length === 0) {
        console.warn('No target objects found for:', targetId)
        return false
      }

      // Apply material to targets
      targets.forEach(target => {
        if (target instanceof THREE.Mesh) {
          const oldMaterial = target.material
          target.material = threeMaterial
          
          // Record the change
          this.recordChange({
            id: `${targetId}_${Date.now()}`,
            type: 'material',
            target: targetId,
            property: 'material',
            oldValue: oldMaterial,
            newValue: threeMaterial,
            cost: material.price,
            timestamp: Date.now()
          })
        }
      })

      // Update customization state
      switch (material.category) {
        case 'wall':
          this.customizationState.walls[roomId || 'all'] = material
          break
        case 'floor':
          this.customizationState.floors[roomId || 'all'] = material
          break
        case 'furniture':
          this.customizationState.furniture[targetId] = material
          break
      }

      // Update total cost
      this.updateTotalCost()
      
      return true
    } catch (error) {
      console.error('Failed to apply material:', error)
      return false
    }
  }

  private getOrCreateThreeMaterial(materialOption: MaterialOption): THREE.Material {
    const cacheKey = materialOption.id
    
    if (this.materialCache.has(cacheKey)) {
      return this.materialCache.get(cacheKey)!
    }

    const material = this.materialLibrary.createThreeMaterial(materialOption)
    this.materialCache.set(cacheKey, material)
    
    return material
  }

  private findTargetObjects(targetId: string, roomId?: string): THREE.Object3D[] {
    const targets: THREE.Object3D[] = []
    
    this.houseModel.traverse((child) => {
      const name = child.name.toLowerCase()
      const targetName = targetId.toLowerCase()
      
      // Match by name or type
      if (name.includes(targetName) || child.userData.type === targetId) {
        // Filter by room if specified
        if (!roomId || child.userData.room === roomId || name.includes(roomId)) {
          targets.push(child)
        }
      }
    })
    
    return targets
  }

  public previewMaterial(targetId: string, materialId: string, roomId?: string): () => void {
    const material = this.materialLibrary.getMaterialById(materialId)
    if (!material) return () => {}

    const threeMaterial = this.getOrCreateThreeMaterial(material)
    const targets = this.findTargetObjects(targetId, roomId)
    const originalMaterials: Array<{ object: THREE.Mesh; material: THREE.Material }> = []

    // Apply preview material and store originals
    targets.forEach(target => {
      if (target instanceof THREE.Mesh) {
        originalMaterials.push({ object: target, material: target.material as THREE.Material })
        target.material = threeMaterial
      }
    })

    // Return cleanup function
    return () => {
      originalMaterials.forEach(({ object, material }) => {
        object.material = material
      })
    }
  }

  public changePaintColor(roomId: string, color: string): boolean {
    try {
      // Create custom paint material
      const customMaterial: MaterialOption = {
        id: `custom_paint_${roomId}_${Date.now()}`,
        name: 'Custom Paint',
        category: 'wall',
        type: 'paint',
        color,
        properties: { roughness: 0.9, metalness: 0.0 },
        price: 20,
        preview: this.generateColorPreview(color),
        description: `Custom ${color} paint`
      }

      this.materialLibrary.addCustomMaterial(customMaterial)
      return this.applyMaterial('wall', customMaterial.id, roomId)
    } catch (error) {
      console.error('Failed to change paint color:', error)
      return false
    }
  }

  private generateColorPreview(color: string): string {
    return `data:image/svg+xml;base64,${btoa(`
      <svg width="64" height="64" viewBox="0 0 64 64" fill="none" xmlns="http://www.w3.org/2000/svg">
        <rect width="64" height="64" fill="${color}"/>
      </svg>
    `)}`
  }

  public changeFlooringMaterial(roomId: string, materialId: string): boolean {
    return this.applyMaterial('floor', materialId, roomId)
  }

  public addFurniture(furnitureConfig: any): boolean {
    try {
      // Create furniture geometry based on config
      const furniture = this.createFurnitureModel(furnitureConfig)
      furniture.position.set(
        furnitureConfig.position.x,
        furnitureConfig.position.y,
        furnitureConfig.position.z
      )
      furniture.rotation.set(
        furnitureConfig.rotation.x,
        furnitureConfig.rotation.y,
        furnitureConfig.rotation.z
      )
      furniture.scale.set(
        furnitureConfig.scale.x,
        furnitureConfig.scale.y,
        furnitureConfig.scale.z
      )
      furniture.name = furnitureConfig.instanceId
      furniture.userData = { type: 'furniture', ...furnitureConfig }

      this.houseModel.add(furniture)

      // Record change
      this.recordChange({
        id: furnitureConfig.instanceId,
        type: 'furniture',
        target: furnitureConfig.instanceId,
        property: 'added',
        oldValue: null,
        newValue: furnitureConfig,
        cost: furnitureConfig.price,
        timestamp: Date.now()
      })

      this.updateTotalCost()
      return true
    } catch (error) {
      console.error('Failed to add furniture:', error)
      return false
    }
  }

  private createFurnitureModel(config: any): THREE.Group {
    const furniture = new THREE.Group()
    
    // Create simple geometry based on furniture type
    let geometry: THREE.BufferGeometry
    let material: THREE.Material

    switch (config.type) {
      case 'sofa':
        geometry = new THREE.BoxGeometry(
          config.dimensions.width,
          config.dimensions.height,
          config.dimensions.depth
        )
        material = new THREE.MeshStandardMaterial({
          color: config.color,
          roughness: 0.8,
          metalness: 0.1
        })
        break

      case 'table':
        // Table top
        const topGeometry = new THREE.BoxGeometry(
          config.dimensions.width,
          0.1,
          config.dimensions.depth
        )
        const topMaterial = new THREE.MeshStandardMaterial({
          color: config.color,
          roughness: 0.6,
          metalness: 0.0
        })
        const top = new THREE.Mesh(topGeometry, topMaterial)
        top.position.y = config.dimensions.height - 0.05
        furniture.add(top)

        // Table legs
        const legGeometry = new THREE.CylinderGeometry(0.05, 0.05, config.dimensions.height - 0.1)
        const legMaterial = new THREE.MeshStandardMaterial({ color: config.color })
        
        const legPositions = [
          [-config.dimensions.width/2 + 0.1, (config.dimensions.height - 0.1)/2, -config.dimensions.depth/2 + 0.1],
          [config.dimensions.width/2 - 0.1, (config.dimensions.height - 0.1)/2, -config.dimensions.depth/2 + 0.1],
          [-config.dimensions.width/2 + 0.1, (config.dimensions.height - 0.1)/2, config.dimensions.depth/2 - 0.1],
          [config.dimensions.width/2 - 0.1, (config.dimensions.height - 0.1)/2, config.dimensions.depth/2 - 0.1]
        ]

        legPositions.forEach(pos => {
          const leg = new THREE.Mesh(legGeometry, legMaterial)
          leg.position.set(pos[0], pos[1], pos[2])
          furniture.add(leg)
        })

        return furniture

      case 'chair':
        geometry = new THREE.BoxGeometry(
          config.dimensions.width,
          config.dimensions.height,
          config.dimensions.depth
        )
        material = new THREE.MeshStandardMaterial({
          color: config.color,
          roughness: 0.8,
          metalness: 0.0
        })
        break

      default:
        geometry = new THREE.BoxGeometry(
          config.dimensions.width,
          config.dimensions.height,
          config.dimensions.depth
        )
        material = new THREE.MeshStandardMaterial({
          color: config.color || '#8B4513',
          roughness: 0.7,
          metalness: 0.0
        })
    }

    const mesh = new THREE.Mesh(geometry, material)
    mesh.castShadow = true
    mesh.receiveShadow = true
    furniture.add(mesh)

    return furniture
  }

  public removeFurniture(instanceId: string): boolean {
    try {
      const furniture = this.houseModel.getObjectByName(instanceId)
      if (furniture) {
        this.houseModel.remove(furniture)
        
        // Record change
        this.recordChange({
          id: instanceId,
          type: 'furniture',
          target: instanceId,
          property: 'removed',
          oldValue: furniture.userData,
          newValue: null,
          cost: -furniture.userData.price || 0,
          timestamp: Date.now()
        })

        this.updateTotalCost()
        return true
      }
      return false
    } catch (error) {
      console.error('Failed to remove furniture:', error)
      return false
    }
  }

  public updateFurniture(instanceId: string, updates: Partial<any>): boolean {
    try {
      const furniture = this.houseModel.getObjectByName(instanceId)
      if (!furniture) return false

      // Apply updates
      if (updates.position) {
        furniture.position.set(updates.position.x, updates.position.y, updates.position.z)
      }
      if (updates.rotation) {
        furniture.rotation.set(updates.rotation.x, updates.rotation.y, updates.rotation.z)
      }
      if (updates.scale) {
        furniture.scale.set(updates.scale.x, updates.scale.y, updates.scale.z)
      }
      if (updates.color) {
        furniture.traverse((child) => {
          if (child instanceof THREE.Mesh && child.material instanceof THREE.Material) {
            (child.material as any).color.setStyle(updates.color)
          }
        })
      }

      // Update userData
      furniture.userData = { ...furniture.userData, ...updates }

      // Record change
      this.recordChange({
        id: instanceId,
        type: 'furniture',
        target: instanceId,
        property: 'updated',
        oldValue: furniture.userData,
        newValue: updates,
        cost: 0,
        timestamp: Date.now()
      })

      return true
    } catch (error) {
      console.error('Failed to update furniture:', error)
      return false
    }
  }

  private recordChange(change: CustomizationChange) {
    this.changeHistory.push(change)
    
    // Emit change event
    const event = new CustomEvent('customizationChanged', {
      detail: { change, history: this.changeHistory }
    })
    this.renderer.domElement.dispatchEvent(event)
  }

  private updateTotalCost() {
    const totalCost = this.changeHistory.reduce((sum, change) => sum + change.cost, 0)
    this.customizationState.totalCost = Math.max(0, totalCost)
    
    // Emit cost update event
    const event = new CustomEvent('costUpdated', {
      detail: { totalCost: this.customizationState.totalCost }
    })
    this.renderer.domElement.dispatchEvent(event)
  }

  public getCustomizationState(): CustomizationState {
    return { ...this.customizationState }
  }

  public loadCustomizationState(state: Partial<CustomizationState>) {
    // Apply loaded state to the house model
    Object.entries(state.walls || {}).forEach(([roomId, material]) => {
      this.applyMaterial('wall', material.id, roomId)
    })

    Object.entries(state.floors || {}).forEach(([roomId, material]) => {
      this.applyMaterial('floor', material.id, roomId)
    })

    // Load furniture
    Object.entries(state.furniture || {}).forEach(([instanceId, furnitureConfig]) => {
      this.addFurniture({ ...furnitureConfig, instanceId })
    })

    this.customizationState = { ...this.customizationState, ...state }
  }

  public resetToOriginal() {
    // Remove all customizations and restore original state
    this.changeHistory.forEach(change => {
      if (change.type === 'furniture' && change.property === 'added') {
        this.removeFurniture(change.target)
      }
    })

    this.changeHistory = []
    this.customizationState = {
      walls: {},
      floors: {},
      ceilings: {},
      furniture: {},
      lighting: {},
      layout: {},
      totalCost: 0
    }

    this.updateTotalCost()
  }

  public exportConfiguration(): string {
    return JSON.stringify({
      state: this.customizationState,
      history: this.changeHistory,
      timestamp: Date.now()
    })
  }

  public importConfiguration(configJson: string): boolean {
    try {
      const config = JSON.parse(configJson)
      this.loadCustomizationState(config.state)
      this.changeHistory = config.history || []
      return true
    } catch (error) {
      console.error('Failed to import configuration:', error)
      return false
    }
  }

  public dispose() {
    // Clean up resources
    this.materialCache.forEach(material => {
      material.dispose()
    })
    this.materialCache.clear()
    
    this.materialLibrary.dispose()
    this.removeAllHighlights()
  }
}

export default RealTimeCustomizer