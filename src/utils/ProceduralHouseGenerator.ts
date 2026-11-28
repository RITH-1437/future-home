import * as THREE from 'three'

export interface HouseConfig {
  width?: number
  depth?: number
  height?: number
  floors?: number
  roofType?: 'flat' | 'gabled' | 'hip' | 'shed'
  rooms?: RoomConfig[]
  style?: 'modern' | 'traditional' | 'cottage' | 'luxury'
}

export interface RoomConfig {
  name: string
  width: number
  depth: number
  height?: number
  position: { x: number, z: number }
  color?: string
  furniture?: FurnitureConfig[]
}

export interface FurnitureConfig {
  type: 'sofa' | 'table' | 'chair' | 'bed' | 'cabinet' | 'tv'
  position: { x: number, y: number, z: number }
  rotation?: { x: number, y: number, z: number }
  scale?: { x: number, y: number, z: number }
  color?: string
}

export class ProceduralHouseGenerator {
  private scene: THREE.Scene
  private materials: { [key: string]: THREE.Material }

  constructor(scene: THREE.Scene) {
    this.scene = scene
    this.materials = this.createMaterials()
  }

  private createMaterials(): { [key: string]: THREE.Material } {
    return {
      // Wall materials
      wallExterior: new THREE.MeshStandardMaterial({
        color: 0xD2B48C,
        roughness: 0.8,
        metalness: 0.1
      }),
      wallInterior: new THREE.MeshStandardMaterial({
        color: 0xF5F5DC,
        roughness: 0.9,
        metalness: 0.0
      }),
      
      // Floor materials
      floorWood: new THREE.MeshStandardMaterial({
        color: 0x8B4513,
        roughness: 0.7,
        metalness: 0.0
      }),
      floorTile: new THREE.MeshStandardMaterial({
        color: 0xF0F0F0,
        roughness: 0.3,
        metalness: 0.0
      }),
      
      // Roof materials
      roof: new THREE.MeshStandardMaterial({
        color: 0x8B0000,
        roughness: 0.9,
        metalness: 0.0
      }),
      
      // Window/Door materials
      window: new THREE.MeshStandardMaterial({
        color: 0x87CEEB,
        transparent: true,
        opacity: 0.7,
        roughness: 0.1,
        metalness: 0.9
      }),
      door: new THREE.MeshStandardMaterial({
        color: 0x654321,
        roughness: 0.8,
        metalness: 0.1
      }),
      
      // Furniture materials
      furnitureWood: new THREE.MeshStandardMaterial({
        color: 0x8B4513,
        roughness: 0.6,
        metalness: 0.0
      }),
      furnitureFabric: new THREE.MeshStandardMaterial({
        color: 0x4169E1,
        roughness: 0.9,
        metalness: 0.0
      }),
      furnitureMetal: new THREE.MeshStandardMaterial({
        color: 0xC0C0C0,
        roughness: 0.3,
        metalness: 0.8
      })
    }
  }

  public generateHouse(config: HouseConfig = {}): THREE.Group {
    const house = new THREE.Group()
    house.name = 'ProceduralHouse'

    const {
      width = 16,
      depth = 12,
      height = 6,
      floors = 1,
      roofType = 'gabled',
      style = 'modern'
    } = config

    // Create foundation
    const foundation = this.createFoundation(width, depth, 0.5)
    house.add(foundation)

    // Create floors
    for (let floor = 0; floor < floors; floor++) {
      const floorY = floor * height
      
      // Floor slab
      const floorSlab = this.createFloor(width - 1, depth - 1, floorY)
      house.add(floorSlab)
      
      // Walls
      const walls = this.createWalls(width, depth, height, floorY)
      house.add(walls)
      
      // Windows and doors (only on ground floor for now)
      if (floor === 0) {
        const openings = this.createOpenings(width, depth, height, floorY)
        house.add(openings)
      }
    }

    // Ceiling for top floor
    const ceiling = this.createCeiling(width - 1, depth - 1, floors * height)
    house.add(ceiling)

    // Roof
    const roof = this.createRoof(width, depth, floors * height, roofType)
    house.add(roof)

    // Interior rooms
    if (config.rooms) {
      const rooms = this.createRooms(config.rooms, height)
      house.add(rooms)
    } else {
      const defaultRooms = this.createDefaultRooms(width, depth, height)
      house.add(defaultRooms)
    }

    return house
  }

  private createFoundation(width: number, depth: number, height: number): THREE.Mesh {
    const geometry = new THREE.BoxGeometry(width + 1, height, depth + 1)
    const material = new THREE.MeshStandardMaterial({
      color: 0x696969,
      roughness: 0.9,
      metalness: 0.1
    })
    const foundation = new THREE.Mesh(geometry, material)
    foundation.position.set(0, -height / 2, 0)
    foundation.receiveShadow = true
    foundation.name = 'Foundation'
    return foundation
  }

  private createFloor(width: number, depth: number, y: number): THREE.Mesh {
    const geometry = new THREE.PlaneGeometry(width, depth)
    const floor = new THREE.Mesh(geometry, this.materials.floorWood)
    floor.rotation.x = -Math.PI / 2
    floor.position.set(0, y, 0)
    floor.receiveShadow = true
    floor.name = 'Floor'
    return floor
  }

  private createCeiling(width: number, depth: number, y: number): THREE.Mesh {
    const geometry = new THREE.PlaneGeometry(width, depth)
    const material = new THREE.MeshStandardMaterial({
      color: 0xFFFFFF,
      roughness: 0.8,
      metalness: 0.0
    })
    const ceiling = new THREE.Mesh(geometry, material)
    ceiling.rotation.x = Math.PI / 2
    ceiling.position.set(0, y, 0)
    ceiling.receiveShadow = true
    ceiling.name = 'Ceiling'
    return ceiling
  }

  private createWalls(width: number, depth: number, height: number, y: number): THREE.Group {
    const walls = new THREE.Group()
    walls.name = 'Walls'

    const wallThickness = 0.2

    // Front wall
    const frontWall = new THREE.Mesh(
      new THREE.BoxGeometry(width, height, wallThickness),
      this.materials.wallExterior
    )
    frontWall.position.set(0, y + height / 2, depth / 2)
    frontWall.castShadow = true
    frontWall.receiveShadow = true
    walls.add(frontWall)

    // Back wall
    const backWall = new THREE.Mesh(
      new THREE.BoxGeometry(width, height, wallThickness),
      this.materials.wallExterior
    )
    backWall.position.set(0, y + height / 2, -depth / 2)
    backWall.castShadow = true
    backWall.receiveShadow = true
    walls.add(backWall)

    // Left wall
    const leftWall = new THREE.Mesh(
      new THREE.BoxGeometry(wallThickness, height, depth),
      this.materials.wallExterior
    )
    leftWall.position.set(-width / 2, y + height / 2, 0)
    leftWall.castShadow = true
    leftWall.receiveShadow = true
    walls.add(leftWall)

    // Right wall
    const rightWall = new THREE.Mesh(
      new THREE.BoxGeometry(wallThickness, height, depth),
      this.materials.wallExterior
    )
    rightWall.position.set(width / 2, y + height / 2, 0)
    rightWall.castShadow = true
    rightWall.receiveShadow = true
    walls.add(rightWall)

    return walls
  }

  private createOpenings(width: number, depth: number, height: number, y: number): THREE.Group {
    const openings = new THREE.Group()
    openings.name = 'Openings'

    // Front door
    const door = new THREE.Mesh(
      new THREE.PlaneGeometry(1.5, 3),
      this.materials.door
    )
    door.position.set(0, y + 1.5, depth / 2 + 0.05)
    door.name = 'FrontDoor'
    openings.add(door)

    // Windows
    const windowPositions = [
      { x: -4, z: depth / 2 + 0.05 }, // Front left
      { x: 4, z: depth / 2 + 0.05 },  // Front right
      { x: width / 2 + 0.05, z: 2 },  // Right side
      { x: -width / 2 - 0.05, z: -2 } // Left side
    ]

    windowPositions.forEach((pos, index) => {
      const window = new THREE.Mesh(
        new THREE.PlaneGeometry(2, 2),
        this.materials.window
      )
      window.position.set(pos.x, y + 4, pos.z)
      if (Math.abs(pos.x) > Math.abs(pos.z)) {
        window.rotation.y = pos.x > 0 ? Math.PI / 2 : -Math.PI / 2
      }
      window.name = `Window${index + 1}`
      openings.add(window)
    })

    return openings
  }

  private createRoof(width: number, depth: number, y: number, type: string): THREE.Group {
    const roof = new THREE.Group()
    roof.name = 'Roof'

    switch (type) {
      case 'gabled':
        const roofGeometry = new THREE.ConeGeometry(Math.max(width, depth) * 0.7, 4, 4)
        const roofMesh = new THREE.Mesh(roofGeometry, this.materials.roof)
        roofMesh.position.set(0, y + 2, 0)
        roofMesh.rotation.y = Math.PI / 4
        roofMesh.castShadow = true
        roof.add(roofMesh)
        break
      
      case 'flat':
        const flatRoof = new THREE.Mesh(
          new THREE.PlaneGeometry(width, depth),
          this.materials.roof
        )
        flatRoof.rotation.x = -Math.PI / 2
        flatRoof.position.set(0, y + 0.2, 0)
        flatRoof.receiveShadow = true
        roof.add(flatRoof)
        break
      
      default:
        // Default to gabled
        const defaultRoofGeometry = new THREE.ConeGeometry(Math.max(width, depth) * 0.7, 4, 4)
        const defaultRoofMesh = new THREE.Mesh(defaultRoofGeometry, this.materials.roof)
        defaultRoofMesh.position.set(0, y + 2, 0)
        defaultRoofMesh.rotation.y = Math.PI / 4
        defaultRoofMesh.castShadow = true
        roof.add(defaultRoofMesh)
    }

    return roof
  }

  private createDefaultRooms(width: number, depth: number, height: number): THREE.Group {
    const rooms = new THREE.Group()
    rooms.name = 'Rooms'

    // Interior walls for room division
    const wallMaterial = this.materials.wallInterior

    // Vertical divider (separating living area from bedrooms)
    const verticalWall = new THREE.Mesh(
      new THREE.PlaneGeometry(depth - 2, height - 0.2),
      wallMaterial
    )
    verticalWall.position.set(width / 4, height / 2 + 0.1, 0)
    verticalWall.rotation.y = Math.PI / 2
    rooms.add(verticalWall)

    // Horizontal divider (separating bedrooms)
    const horizontalWall = new THREE.Mesh(
      new THREE.PlaneGeometry(width / 2, height - 0.2),
      wallMaterial
    )
    horizontalWall.position.set(-width / 8, height / 2 + 0.1, -depth / 4)
    rooms.add(horizontalWall)

    // Add some basic furniture
    const furniture = this.createBasicFurniture(width, depth, height)
    rooms.add(furniture)

    return rooms
  }

  private createRooms(roomConfigs: RoomConfig[], floorHeight: number): THREE.Group {
    const rooms = new THREE.Group()
    rooms.name = 'CustomRooms'

    roomConfigs.forEach((roomConfig, index) => {
      const room = this.createRoom(roomConfig, floorHeight)
      room.name = `Room_${roomConfig.name}_${index}`
      rooms.add(room)
    })

    return rooms
  }

  private createRoom(config: RoomConfig, floorHeight: number): THREE.Group {
    const room = new THREE.Group()
    
    // Room walls
    const wallHeight = config.height || floorHeight - 0.2
    const wallThickness = 0.1

    // Create room boundaries (interior walls)
    const walls = [
      // Front wall
      {
        size: [config.width, wallHeight, wallThickness],
        position: [config.position.x, wallHeight / 2 + 0.1, config.position.z + config.depth / 2]
      },
      // Back wall
      {
        size: [config.width, wallHeight, wallThickness],
        position: [config.position.x, wallHeight / 2 + 0.1, config.position.z - config.depth / 2]
      },
      // Left wall
      {
        size: [wallThickness, wallHeight, config.depth],
        position: [config.position.x - config.width / 2, wallHeight / 2 + 0.1, config.position.z]
      },
      // Right wall
      {
        size: [wallThickness, wallHeight, config.depth],
        position: [config.position.x + config.width / 2, wallHeight / 2 + 0.1, config.position.z]
      }
    ]

    walls.forEach((wall, index) => {
      const wallMesh = new THREE.Mesh(
        new THREE.BoxGeometry(...wall.size as [number, number, number]),
        this.materials.wallInterior
      )
      wallMesh.position.set(...wall.position as [number, number, number])
      wallMesh.name = `${config.name}_Wall_${index}`
      room.add(wallMesh)
    })

    // Add furniture if specified
    if (config.furniture) {
      config.furniture.forEach((furnitureConfig, index) => {
        const furniture = this.createFurniture(furnitureConfig)
        furniture.name = `${config.name}_${furnitureConfig.type}_${index}`
        room.add(furniture)
      })
    }

    return room
  }

  private createBasicFurniture(width: number, depth: number, height: number): THREE.Group {
    const furniture = new THREE.Group()
    furniture.name = 'BasicFurniture'

    // Living room sofa
    const sofa = this.createSofa()
    sofa.position.set(2, 0.4, 2)
    furniture.add(sofa)

    // Coffee table
    const coffeeTable = this.createTable(2, 0.5, 1)
    coffeeTable.position.set(2, 0.25, 0)
    furniture.add(coffeeTable)

    // Dining table
    const diningTable = this.createTable(3, 0.8, 1.5)
    diningTable.position.set(-2, 0.4, 2)
    furniture.add(diningTable)

    // Chairs
    for (let i = 0; i < 4; i++) {
      const chair = this.createChair()
      const angle = (i / 4) * Math.PI * 2
      const radius = 2
      chair.position.set(
        -2 + Math.cos(angle) * radius,
        0.4,
        2 + Math.sin(angle) * radius
      )
      chair.rotation.y = angle + Math.PI
      furniture.add(chair)
    }

    // Bed in bedroom
    const bed = this.createBed()
    bed.position.set(-4, 0.3, -2)
    furniture.add(bed)

    return furniture
  }

  private createFurniture(config: FurnitureConfig): THREE.Group {
    let furniture: THREE.Group

    switch (config.type) {
      case 'sofa':
        furniture = this.createSofa()
        break
      case 'table':
        furniture = this.createTable(2, 0.8, 1)
        break
      case 'chair':
        furniture = this.createChair()
        break
      case 'bed':
        furniture = this.createBed()
        break
      case 'cabinet':
        furniture = this.createCabinet()
        break
      case 'tv':
        furniture = this.createTV()
        break
      default:
        furniture = new THREE.Group()
    }

    furniture.position.set(config.position.x, config.position.y, config.position.z)
    
    if (config.rotation) {
      furniture.rotation.set(config.rotation.x, config.rotation.y, config.rotation.z)
    }
    
    if (config.scale) {
      furniture.scale.set(config.scale.x, config.scale.y, config.scale.z)
    }

    return furniture
  }

  private createSofa(): THREE.Group {
    const sofa = new THREE.Group()
    
    // Main body
    const body = new THREE.Mesh(
      new THREE.BoxGeometry(3, 0.6, 1),
      this.materials.furnitureFabric
    )
    body.position.set(0, 0.3, 0)
    sofa.add(body)

    // Backrest
    const backrest = new THREE.Mesh(
      new THREE.BoxGeometry(3, 1, 0.2),
      this.materials.furnitureFabric
    )
    backrest.position.set(0, 0.8, -0.4)
    sofa.add(backrest)

    // Armrests
    const armrest1 = new THREE.Mesh(
      new THREE.BoxGeometry(0.2, 0.8, 1),
      this.materials.furnitureFabric
    )
    armrest1.position.set(-1.4, 0.7, 0)
    sofa.add(armrest1)

    const armrest2 = new THREE.Mesh(
      new THREE.BoxGeometry(0.2, 0.8, 1),
      this.materials.furnitureFabric
    )
    armrest2.position.set(1.4, 0.7, 0)
    sofa.add(armrest2)

    return sofa
  }

  private createTable(width: number, height: number, depth: number): THREE.Group {
    const table = new THREE.Group()
    
    // Tabletop
    const top = new THREE.Mesh(
      new THREE.BoxGeometry(width, 0.1, depth),
      this.materials.furnitureWood
    )
    top.position.set(0, height, 0)
    table.add(top)

    // Legs
    const legPositions = [
      [-width/2 + 0.1, height/2, -depth/2 + 0.1],
      [width/2 - 0.1, height/2, -depth/2 + 0.1],
      [-width/2 + 0.1, height/2, depth/2 - 0.1],
      [width/2 - 0.1, height/2, depth/2 - 0.1]
    ]

    legPositions.forEach(pos => {
      const leg = new THREE.Mesh(
        new THREE.BoxGeometry(0.1, height, 0.1),
        this.materials.furnitureWood
      )
      leg.position.set(...pos as [number, number, number])
      table.add(leg)
    })

    return table
  }

  private createChair(): THREE.Group {
    const chair = new THREE.Group()
    
    // Seat
    const seat = new THREE.Mesh(
      new THREE.BoxGeometry(0.6, 0.1, 0.6),
      this.materials.furnitureWood
    )
    seat.position.set(0, 0.5, 0)
    chair.add(seat)

    // Backrest
    const backrest = new THREE.Mesh(
      new THREE.BoxGeometry(0.6, 0.8, 0.1),
      this.materials.furnitureWood
    )
    backrest.position.set(0, 0.9, -0.25)
    chair.add(backrest)

    // Legs
    const legPositions = [
      [-0.25, 0.25, -0.25],
      [0.25, 0.25, -0.25],
      [-0.25, 0.25, 0.25],
      [0.25, 0.25, 0.25]
    ]

    legPositions.forEach(pos => {
      const leg = new THREE.Mesh(
        new THREE.CylinderGeometry(0.03, 0.03, 0.5),
        this.materials.furnitureWood
      )
      leg.position.set(...pos as [number, number, number])
      chair.add(leg)
    })

    return chair
  }

  private createBed(): THREE.Group {
    const bed = new THREE.Group()
    
    // Mattress
    const mattress = new THREE.Mesh(
      new THREE.BoxGeometry(2, 0.3, 3),
      this.materials.furnitureFabric
    )
    mattress.position.set(0, 0.4, 0)
    bed.add(mattress)

    // Bed frame
    const frame = new THREE.Mesh(
      new THREE.BoxGeometry(2.2, 0.2, 3.2),
      this.materials.furnitureWood
    )
    frame.position.set(0, 0.1, 0)
    bed.add(frame)

    // Headboard
    const headboard = new THREE.Mesh(
      new THREE.BoxGeometry(2.2, 1, 0.2),
      this.materials.furnitureWood
    )
    headboard.position.set(0, 0.8, -1.5)
    bed.add(headboard)

    return bed
  }

  private createCabinet(): THREE.Group {
    const cabinet = new THREE.Group()
    
    // Main body
    const body = new THREE.Mesh(
      new THREE.BoxGeometry(1.5, 2, 0.6),
      this.materials.furnitureWood
    )
    body.position.set(0, 1, 0)
    cabinet.add(body)

    return cabinet
  }

  private createTV(): THREE.Group {
    const tv = new THREE.Group()
    
    // Screen
    const screen = new THREE.Mesh(
      new THREE.BoxGeometry(1.5, 0.9, 0.1),
      new THREE.MeshStandardMaterial({ color: 0x000000 })
    )
    screen.position.set(0, 1.2, 0)
    tv.add(screen)

    // Stand
    const stand = new THREE.Mesh(
      new THREE.BoxGeometry(0.8, 0.1, 0.3),
      this.materials.furnitureMetal
    )
    stand.position.set(0, 0.8, 0)
    tv.add(stand)

    return tv
  }

  public dispose(): void {
    // Dispose of materials
    Object.values(this.materials).forEach(material => {
      material.dispose()
    })
  }
}

export default ProceduralHouseGenerator