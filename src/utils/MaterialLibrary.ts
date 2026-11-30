import * as THREE from 'three'

export interface MaterialOption {
  id: string
  name: string
  category: 'wall' | 'floor' | 'ceiling' | 'furniture' | 'fixture'
  type: 'paint' | 'wood' | 'tile' | 'carpet' | 'marble' | 'metal' | 'fabric' | 'glass'
  color: string
  texture?: string
  normalMap?: string
  roughnessMap?: string
  metallicMap?: string
  properties: {
    roughness: number
    metalness: number
    bumpScale?: number
    envMapIntensity?: number
    emissive?: string
    emissiveIntensity?: number
  }
  price: number
  preview: string
  description?: string
}

export interface CustomizationState {
  walls: { [roomId: string]: MaterialOption }
  floors: { [roomId: string]: MaterialOption }
  ceilings: { [roomId: string]: MaterialOption }
  furniture: { [itemId: string]: MaterialOption }
  lighting: { [fixtureId: string]: LightingOption }
  layout: { [roomId: string]: RoomLayout }
  totalCost: number
}

export interface LightingOption {
  id: string
  name: string
  type: 'ambient' | 'directional' | 'point' | 'spot'
  intensity: number
  color: string
  position?: THREE.Vector3
  price: number
  preview: string
}

export interface RoomLayout {
  walls: WallConfig[]
  windows: WindowConfig[]
  doors: DoorConfig[]
  furniture: FurnitureConfig[]
}

export interface WallConfig {
  id: string
  start: THREE.Vector2
  end: THREE.Vector2
  height: number
  thickness: number
  material?: string
}

export interface WindowConfig {
  id: string
  wallId: string
  position: number // position along wall (0-1)
  width: number
  height: number
  style: 'standard' | 'bay' | 'french' | 'sliding'
  material?: string
  price: number
}

export interface DoorConfig {
  id: string
  wallId: string
  position: number
  width: number
  height: number
  style: 'standard' | 'sliding' | 'french' | 'pocket'
  material?: string
  price: number
}

export interface FurnitureConfig {
  id: string
  type: 'sofa' | 'table' | 'chair' | 'bed' | 'cabinet' | 'tv' | 'plant' | 'artwork'
  position: THREE.Vector3
  rotation: THREE.Euler
  scale: THREE.Vector3
  material?: string
  color?: string
  price: number
}

export class MaterialLibrary {
  private materials: MaterialOption[] = []
  private textureLoader: THREE.TextureLoader

  constructor() {
    this.textureLoader = new THREE.TextureLoader()
    this.initializeMaterials()
  }

  private initializeMaterials() {
    // Wall Paint Materials
    this.materials.push(
      {
        id: 'wall_white_classic',
        name: 'Classic White',
        category: 'wall',
        type: 'paint',
        color: '#FFFFFF',
        properties: { roughness: 0.9, metalness: 0.0 },
        price: 15,
        preview: 'data:image/svg+xml;base64,PHN2ZyB3aWR0aD0iNjQiIGhlaWdodD0iNjQiIHZpZXdCb3g9IjAgMCA2NCA2NCIgZmlsbD0ibm9uZSIgeG1sbnM9Imh0dHA6Ly93d3cudzMub3JnLzIwMDAvc3ZnIj4KPHJlY3Qgd2lkdGg9IjY0IiBoZWlnaHQ9IjY0IiBmaWxsPSIjRkZGRkZGIi8+Cjwvc3ZnPgo=',
        description: 'Timeless white paint perfect for any room'
      },
      {
        id: 'wall_blue_ocean',
        name: 'Ocean Blue',
        category: 'wall',
        type: 'paint',
        color: '#4A90E2',
        properties: { roughness: 0.9, metalness: 0.0 },
        price: 18,
        preview: 'data:image/svg+xml;base64,PHN2ZyB3aWR0aD0iNjQiIGhlaWdodD0iNjQiIHZpZXdCb3g9IjAgMCA2NCA2NCIgZmlsbD0ibm9uZSIgeG1sbnM9Imh0dHA6Ly93d3cudzMub3JnLzIwMDAvc3ZnIj4KPHJlY3Qgd2lkdGg9IjY0IiBoZWlnaHQ9IjY0IiBmaWxsPSIjNEE5MEUyIi8+Cjwvc3ZnPgo=',
        description: 'Calming ocean blue for bedrooms and studies'
      },
      {
        id: 'wall_green_sage',
        name: 'Sage Green',
        category: 'wall',
        type: 'paint',
        color: '#87A96B',
        properties: { roughness: 0.9, metalness: 0.0 },
        price: 18,
        preview: 'data:image/svg+xml;base64,PHN2ZyB3aWR0aD0iNjQiIGhlaWdodD0iNjQiIHZpZXdCb3g9IjAgMCA2NCA2NCIgZmlsbD0ibm9uZSIgeG1sbnM9Imh0dHA6Ly93d3cudzMub3JnLzIwMDAvc3ZnIj4KPHJlY3Qgd2lkdGg9IjY0IiBoZWlnaHQ9IjY0IiBmaWxsPSIjODdBOTZCIi8+Cjwvc3ZnPgo=',
        description: 'Natural sage green for a peaceful atmosphere'
      },
      {
        id: 'wall_charcoal_modern',
        name: 'Modern Charcoal',
        category: 'wall',
        type: 'paint',
        color: '#36454F',
        properties: { roughness: 0.8, metalness: 0.1 },
        price: 22,
        preview: 'data:image/svg+xml;base64,PHN2ZyB3aWR0aD0iNjQiIGhlaWdodD0iNjQiIHZpZXdCb3g9IjAgMCA2NCA2NCIgZmlsbD0ibm9uZSIgeG1sbnM9Imh0dHA6Ly93d3cudzMub3JnLzIwMDAvc3ZnIj4KPHJlY3Qgd2lkdGg9IjY0IiBoZWlnaHQ9IjY0IiBmaWxsPSIjMzY0NTRGIi8+Cjwvc3ZnPgo=',
        description: 'Sophisticated charcoal for modern spaces'
      }
    )

    // Floor Materials
    this.materials.push(
      {
        id: 'floor_oak_hardwood',
        name: 'Oak Hardwood',
        category: 'floor',
        type: 'wood',
        color: '#D2691E',
        properties: { roughness: 0.7, metalness: 0.0 },
        price: 85,
        preview: 'data:image/svg+xml;base64,PHN2ZyB3aWR0aD0iNjQiIGhlaWdodD0iNjQiIHZpZXdCb3g9IjAgMCA2NCA2NCIgZmlsbD0ibm9uZSIgeG1sbnM9Imh0dHA6Ly93d3cudzMub3JnLzIwMDAvc3ZnIj4KPHJlY3Qgd2lkdGg9IjY0IiBoZWlnaHQ9IjY0IiBmaWxsPSIjRDI2OTFFI Igwcm9zc2hhdGNoaW5nPSJ1cmwoI3BhdHRlcm4pIi8+CjxkZWZzPgo8cGF0dGVybiBpZD0icGF0dGVybiIgcGF0dGVyblVuaXRzPSJ1c2VyU3BhY2VPblVzZSIgd2lkdGg9IjgiIGhlaWdodD0iNCI+CjxyZWN0IHdpZHRoPSI4IiBoZWlnaHQ9IjQiIGZpbGw9IiNEMjY5MUUiLz4KPHN2ZyB3aWR0aD0iOCIgaGVpZ2h0PSI0Ij4KPGxpbmUgeDE9IjAiIHkxPSIyIiB4Mj0iOCIgeTI9IjIiIHN0cm9rZT0iI0I0NTkwOCIgc3Ryb2tlLXdpZHRoPSIwLjUiLz4KPC9zdmc+CjwvcGF0dGVybj4KPC9kZWZzPgo8L3N2Zz4K',
        description: 'Premium oak hardwood flooring'
      },
      {
        id: 'floor_marble_white',
        name: 'Carrara Marble',
        category: 'floor',
        type: 'marble',
        color: '#F8F8FF',
        properties: { roughness: 0.2, metalness: 0.1 },
        price: 120,
        preview: 'data:image/svg+xml;base64,PHN2ZyB3aWR0aD0iNjQiIGhlaWdodD0iNjQiIHZpZXdCb3g9IjAgMCA2NCA2NCIgZmlsbD0ibm9uZSIgeG1sbnM9Imh0dHA6Ly93d3cudzMub3JnLzIwMDAvc3ZnIj4KPHJlY3Qgd2lkdGg9IjY0IiBoZWlnaHQ9IjY0IiBmaWxsPSIjRjhGOEZGIi8+Cjwvc3ZnPgo=',
        description: 'Elegant Carrara marble for luxury spaces'
      },
      {
        id: 'floor_tile_ceramic',
        name: 'Ceramic Tile',
        category: 'floor',
        type: 'tile',
        color: '#F0F0F0',
        properties: { roughness: 0.3, metalness: 0.0 },
        price: 45,
        preview: 'data:image/svg+xml;base64,PHN2ZyB3aWR0aD0iNjQiIGhlaWdodD0iNjQiIHZpZXdCb3g9IjAgMCA2NCA2NCIgZmlsbD0ibm9uZSIgeG1sbnM9Imh0dHA6Ly93d3cudzMub3JnLzIwMDAvc3ZnIj4KPHJlY3Qgd2lkdGg9IjY0IiBoZWlnaHQ9IjY0IiBmaWxsPSIjRjBGMEYwIi8+Cjwvc3ZnPgo=',
        description: 'Durable ceramic tile flooring'
      },
      {
        id: 'floor_carpet_beige',
        name: 'Luxe Carpet',
        category: 'floor',
        type: 'carpet',
        color: '#F5F5DC',
        properties: { roughness: 0.95, metalness: 0.0 },
        price: 35,
        preview: 'data:image/svg+xml;base64,PHN2ZyB3aWR0aD0iNjQiIGhlaWdodD0iNjQiIHZpZXdCb3g9IjAgMCA2NCA2NCIgZmlsbD0ibm9uZSIgeG1sbnM9Imh0dHA6Ly93d3cudzMub3JnLzIwMDAvc3ZnIj4KPHJlY3Qgd2lkdGg9IjY0IiBoZWlnaHQ9IjY0IiBmaWxsPSIjRjVGNURDIi8+Cjwvc3ZnPgo=',
        description: 'Soft luxurious carpet for comfort'
      }
    )

    // Furniture Materials
    this.materials.push(
      {
        id: 'furniture_leather_brown',
        name: 'Rich Leather',
        category: 'furniture',
        type: 'fabric',
        color: '#8B4513',
        properties: { roughness: 0.6, metalness: 0.1 },
        price: 200,
        preview: 'data:image/svg+xml;base64,PHN2ZyB3aWR0aD0iNjQiIGhlaWdodD0iNjQiIHZpZXdCb3g9IjAgMCA2NCA2NCIgZmlsbD0ibm9uZSIgeG1sbnM9Imh0dHA6Ly93d3cudzMub3JnLzIwMDAvc3ZnIj4KPHJlY3Qgd2lkdGg9IjY0IiBoZWlnaHQ9IjY0IiBmaWxsPSIjOEI0NTEzIi8+Cjwvc3ZnPgo=',
        description: 'Premium leather upholstery'
      },
      {
        id: 'furniture_fabric_blue',
        name: 'Velvet Blue',
        category: 'furniture',
        type: 'fabric',
        color: '#4169E1',
        properties: { roughness: 0.9, metalness: 0.0 },
        price: 150,
        preview: 'data:image/svg+xml;base64,PHN2ZyB3aWR0aD0iNjQiIGhlaWdodD0iNjQiIHZpZXdCb3g9IjAgMCA2NCA2NCIgZmlsbD0ibm9uZSIgeG1sbnM9Imh0dHA6Ly93d3cudzMub3JnLzIwMDAvc3ZnIj4KPHJlY3Qgd2lkdGg9IjY0IiBoZWlnaHQ9IjY0IiBmaWxsPSIjNDE2OUUxIi8+Cjwvc3ZnPgo=',
        description: 'Luxurious blue velvet fabric'
      }
    )
  }

  public getMaterials(): MaterialOption[] {
    return [...this.materials]
  }

  public getMaterialsByCategory(category: MaterialOption['category']): MaterialOption[] {
    return this.materials.filter(material => material.category === category)
  }

  public getMaterialById(id: string): MaterialOption | undefined {
    return this.materials.find(material => material.id === id)
  }

  public createThreeMaterial(materialOption: MaterialOption): THREE.Material {
    const { color, properties, texture, normalMap, roughnessMap, metallicMap } = materialOption

    let material: THREE.Material

    switch (materialOption.type) {
      case 'paint':
        material = new THREE.MeshLambertMaterial({
          color: new THREE.Color(color),
          ...properties
        })
        break

      case 'metal':
        material = new THREE.MeshStandardMaterial({
          color: new THREE.Color(color),
          metalness: properties.metalness,
          roughness: properties.roughness,
          envMapIntensity: properties.envMapIntensity || 1
        })
        break

      case 'glass':
        material = new THREE.MeshPhysicalMaterial({
          color: new THREE.Color(color),
          metalness: 0,
          roughness: 0,
          transmission: 0.9,
          transparent: true,
          opacity: 0.8,
          ior: 1.5
        })
        break

      default:
        material = new THREE.MeshStandardMaterial({
          color: new THREE.Color(color),
          roughness: properties.roughness,
          metalness: properties.metalness
        })
    }

    // Apply textures if available
    if (texture && material instanceof THREE.MeshStandardMaterial) {
      const standardMaterial = material as THREE.MeshStandardMaterial
      this.textureLoader.load(texture, (tex) => {
        standardMaterial.map = tex
        standardMaterial.needsUpdate = true
      })
    }

    if (normalMap && material instanceof THREE.MeshStandardMaterial) {
      const standardMaterial = material as THREE.MeshStandardMaterial
      this.textureLoader.load(normalMap, (tex) => {
        standardMaterial.normalMap = tex
        standardMaterial.needsUpdate = true
      })
    }

    if (roughnessMap && material instanceof THREE.MeshStandardMaterial) {
      const standardMaterial = material as THREE.MeshStandardMaterial
      this.textureLoader.load(roughnessMap, (tex) => {
        standardMaterial.roughnessMap = tex
        standardMaterial.needsUpdate = true
      })
    }

    if (metallicMap && material instanceof THREE.MeshStandardMaterial) {
      const standardMaterial = material as THREE.MeshStandardMaterial
      this.textureLoader.load(metallicMap, (tex) => {
        standardMaterial.metalnessMap = tex
        standardMaterial.needsUpdate = true
      })
    }

    return material
  }

  public addCustomMaterial(material: MaterialOption): void {
    this.materials.push(material)
  }

  public updateMaterialPrice(id: string, newPrice: number): void {
    const material = this.getMaterialById(id)
    if (material) {
      material.price = newPrice
    }
  }

  public calculateTotalCost(customization: CustomizationState): number {
    let total = 0

    // Calculate wall costs
    Object.values(customization.walls).forEach(material => {
      total += material.price
    })

    // Calculate floor costs
    Object.values(customization.floors).forEach(material => {
      total += material.price
    })

    // Calculate furniture costs
    Object.values(customization.furniture).forEach(material => {
      total += material.price
    })

    // Calculate lighting costs
    Object.values(customization.lighting).forEach(lighting => {
      total += lighting.price
    })

    return total
  }

  public dispose(): void {
    // Clean up textures and materials if needed
    this.materials.forEach(_materialOption => {
      // Dispose any loaded textures
      // This would be implemented when textures are actually loaded
    })
  }
}

export default MaterialLibrary