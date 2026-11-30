import * as THREE from 'three'
import { OrbitControls } from 'three/examples/jsm/controls/OrbitControls.js'
import { GLTFLoader } from 'three/examples/jsm/loaders/GLTFLoader.js'

export interface SceneConfig {
  canvas: HTMLCanvasElement
  container: HTMLElement
  enableShadows?: boolean
  backgroundColor?: number | string
  cameraPosition?: THREE.Vector3
  autoRotate?: boolean
  enableVR?: boolean
}

export class ThreeSceneManager {
  public scene: THREE.Scene
  public camera: THREE.PerspectiveCamera
  public renderer: THREE.WebGLRenderer
  public controls: OrbitControls
  public mixer?: THREE.AnimationMixer
  private animationId?: number
  private config: SceneConfig

  constructor(config: SceneConfig) {
    this.config = config
    this.scene = new THREE.Scene()
    this.camera = new THREE.PerspectiveCamera()
    this.renderer = new THREE.WebGLRenderer()
    this.controls = new OrbitControls(this.camera, this.renderer.domElement)
    
    this.init()
  }

  private init() {
    this.setupRenderer()
    this.setupCamera()
    this.setupControls()
    this.setupLighting()
    this.startAnimationLoop()
  }

  private setupRenderer() {
    const { canvas, container, enableShadows = true, backgroundColor = 0x87CEEB } = this.config

    this.renderer = new THREE.WebGLRenderer({
      canvas,
      antialias: true,
      alpha: true,
      powerPreference: 'high-performance'
    })

    this.renderer.setSize(container.clientWidth, container.clientHeight)
    this.renderer.setPixelRatio(Math.min(window.devicePixelRatio, 2))
    
    if (enableShadows) {
      this.renderer.shadowMap.enabled = true
      this.renderer.shadowMap.type = THREE.PCFSoftShadowMap
    }

    this.renderer.outputColorSpace = THREE.SRGBColorSpace
    this.renderer.toneMapping = THREE.ACESFilmicToneMapping
    this.renderer.toneMappingExposure = 1.2

    this.scene.background = new THREE.Color(backgroundColor)

    // VR support
    if (this.config.enableVR) {
      this.renderer.xr.enabled = true
    }
  }

  private setupCamera() {
    const { container, cameraPosition = new THREE.Vector3(15, 10, 15) } = this.config

    this.camera = new THREE.PerspectiveCamera(
      75,
      container.clientWidth / container.clientHeight,
      0.1,
      1000
    )

    this.camera.position.copy(cameraPosition)
  }

  private setupControls() {
    const { autoRotate = true } = this.config

    this.controls = new OrbitControls(this.camera, this.renderer.domElement)
    this.controls.enableDamping = true
    this.controls.dampingFactor = 0.05
    this.controls.autoRotate = autoRotate
    this.controls.autoRotateSpeed = 1.0
    this.controls.maxPolarAngle = Math.PI / 2 - 0.1 // Prevent going below ground
    this.controls.minDistance = 5
    this.controls.maxDistance = 50
    this.controls.enableZoom = true
    this.controls.enablePan = true
  }

  private setupLighting() {
    // Ambient light for overall illumination
    const ambientLight = new THREE.AmbientLight(0x404040, 0.6)
    this.scene.add(ambientLight)

    // Main directional light (sun)
    const directionalLight = new THREE.DirectionalLight(0xffffff, 1)
    directionalLight.position.set(50, 50, 50)
    directionalLight.castShadow = true
    
    // Optimize shadow map
    directionalLight.shadow.mapSize.width = 2048
    directionalLight.shadow.mapSize.height = 2048
    directionalLight.shadow.camera.near = 0.5
    directionalLight.shadow.camera.far = 500
    directionalLight.shadow.camera.left = -50
    directionalLight.shadow.camera.right = 50
    directionalLight.shadow.camera.top = 50
    directionalLight.shadow.camera.bottom = -50
    
    this.scene.add(directionalLight)

    // Additional point lights for better interior lighting
    const pointLight1 = new THREE.PointLight(0xffffff, 0.8, 30)
    pointLight1.position.set(0, 8, 0)
    this.scene.add(pointLight1)

    const pointLight2 = new THREE.PointLight(0xffffff, 0.6, 25)
    pointLight2.position.set(10, 8, 5)
    this.scene.add(pointLight2)

    const pointLight3 = new THREE.PointLight(0xffffff, 0.6, 25)
    pointLight3.position.set(-10, 8, -5)
    this.scene.add(pointLight3)
  }

  private startAnimationLoop() {
    const animate = () => {
      this.animationId = requestAnimationFrame(animate)
      
      this.controls.update()
      
      if (this.mixer) {
        this.mixer.update(0.016) // Assuming 60fps
      }
      
      this.renderer.render(this.scene, this.camera)
    }
    
    animate()
  }

  public async loadGLTFModel(url: string, onProgress?: (progress: number) => void): Promise<THREE.Group> {
    return new Promise((resolve, reject) => {
      const loader = new GLTFLoader()
      
      loader.load(
        url,
        (gltf) => {
          const model = gltf.scene
          
          // Enable shadows for all meshes
          model.traverse((child) => {
            if (child instanceof THREE.Mesh) {
              child.castShadow = true
              child.receiveShadow = true
              
              // Improve material properties
              if (child.material instanceof THREE.MeshStandardMaterial) {
                child.material.envMapIntensity = 1
              }
            }
          })

          // Setup animations if any
          if (gltf.animations && gltf.animations.length > 0) {
            this.mixer = new THREE.AnimationMixer(model)
            gltf.animations.forEach((clip) => {
              const action = this.mixer!.clipAction(clip)
              action.play()
            })
          }

          // Auto-scale and center the model
          this.scaleAndCenterModel(model)
          
          this.scene.add(model)
          resolve(model)
        },
        (progress) => {
          if (onProgress && progress.total > 0) {
            const percentage = Math.round((progress.loaded / progress.total) * 100)
            onProgress(percentage)
          }
        },
        (error) => {
          console.error('Error loading GLTF model:', error)
          reject(error)
        }
      )
    })
  }

  public scaleAndCenterModel(model: THREE.Object3D, targetSize = 20) {
    const box = new THREE.Box3().setFromObject(model)
    const size = box.getSize(new THREE.Vector3())
    const center = box.getCenter(new THREE.Vector3())
    
    // Scale to fit target size
    const maxDim = Math.max(size.x, size.y, size.z)
    const scale = targetSize / maxDim
    model.scale.setScalar(scale)
    
    // Center the model
    model.position.sub(center.multiplyScalar(scale))
  }

  public addModel(model: THREE.Object3D) {
    this.scene.add(model)
  }

  public removeModel(model: THREE.Object3D) {
    this.scene.remove(model)
  }

  public resetCamera() {
    const { cameraPosition = new THREE.Vector3(15, 10, 15) } = this.config
    this.camera.position.copy(cameraPosition)
    this.controls.target.set(0, 0, 0)
    this.controls.update()
  }

  public focusOnObject(object: THREE.Object3D, distance = 20) {
    const box = new THREE.Box3().setFromObject(object)
    const center = box.getCenter(new THREE.Vector3())
    const size = box.getSize(new THREE.Vector3())
    
    const maxDim = Math.max(size.x, size.y, size.z)
    const fov = this.camera.fov * (Math.PI / 180)
    const cameraDistance = Math.abs(maxDim / (2 * Math.tan(fov / 2))) * distance / 10
    
    const direction = new THREE.Vector3()
    this.camera.getWorldDirection(direction)
    
    const newPosition = center.clone().sub(direction.multiplyScalar(cameraDistance))
    this.camera.position.copy(newPosition)
    this.controls.target.copy(center)
    this.controls.update()
  }

  public handleResize() {
    const { container } = this.config
    
    this.camera.aspect = container.clientWidth / container.clientHeight
    this.camera.updateProjectionMatrix()
    this.renderer.setSize(container.clientWidth, container.clientHeight)
    this.renderer.setPixelRatio(Math.min(window.devicePixelRatio, 2))
  }

  public dispose() {
    if (this.animationId) {
      cancelAnimationFrame(this.animationId)
    }
    
    this.renderer.dispose()
    this.controls.dispose()
    
    // Dispose all geometries and materials
    this.scene.traverse((object) => {
      if (object instanceof THREE.Mesh) {
        object.geometry.dispose()
        
        if (Array.isArray(object.material)) {
          object.material.forEach(material => material.dispose())
        } else {
          object.material.dispose()
        }
      }
    })
  }

  public createSampleHouse(): THREE.Group {
    const house = new THREE.Group()

    // Ground
    const groundGeometry = new THREE.PlaneGeometry(30, 30)
    const groundMaterial = new THREE.MeshLambertMaterial({ 
      color: 0x90EE90,
      side: THREE.DoubleSide
    })
    const ground = new THREE.Mesh(groundGeometry, groundMaterial)
    ground.rotation.x = -Math.PI / 2
    ground.receiveShadow = true
    this.scene.add(ground)

    // Main house structure
    const houseGeometry = new THREE.BoxGeometry(16, 6, 12)
    const houseMaterial = new THREE.MeshStandardMaterial({ 
      color: 0xD2B48C,
      roughness: 0.8,
      metalness: 0.1
    })
    const houseMain = new THREE.Mesh(houseGeometry, houseMaterial)
    houseMain.position.set(0, 3, 0)
    houseMain.castShadow = true
    houseMain.receiveShadow = true
    house.add(houseMain)

    // Roof
    const roofGeometry = new THREE.ConeGeometry(12, 4, 4)
    const roofMaterial = new THREE.MeshStandardMaterial({ 
      color: 0x8B4513,
      roughness: 0.9,
      metalness: 0.0
    })
    const roof = new THREE.Mesh(roofGeometry, roofMaterial)
    roof.position.set(0, 8, 0)
    roof.rotation.y = Math.PI / 4
    roof.castShadow = true
    house.add(roof)

    // Windows
    const windowGeometry = new THREE.PlaneGeometry(2, 2)
    const windowMaterial = new THREE.MeshStandardMaterial({ 
      color: 0x87CEEB, 
      transparent: true, 
      opacity: 0.7,
      roughness: 0.1,
      metalness: 0.9
    })

    // Front windows
    const positions: Array<{ pos: [number, number, number]; rot: [number, number, number] }> = [
      { pos: [-4, 4, 6.1], rot: [0, 0, 0] },
      { pos: [4, 4, 6.1], rot: [0, 0, 0] },
      { pos: [8.1, 4, 2], rot: [0, Math.PI / 2, 0] },
      { pos: [-8.1, 4, -2], rot: [0, Math.PI / 2, 0] }
    ]

    positions.forEach(({ pos, rot }) => {
      const window = new THREE.Mesh(windowGeometry, windowMaterial)
      window.position.set(...pos)
      window.rotation.set(...rot)
      house.add(window)
    })

    // Door
    const doorGeometry = new THREE.PlaneGeometry(1.5, 3)
    const doorMaterial = new THREE.MeshStandardMaterial({ 
      color: 0x8B4513,
      roughness: 0.8,
      metalness: 0.1
    })
    const door = new THREE.Mesh(doorGeometry, doorMaterial)
    door.position.set(0, 1.5, 6.1)
    house.add(door)

    // Interior walls
    this.addInteriorWalls(house)

    return house
  }

  private addInteriorWalls(house: THREE.Group) {
    const wallMaterial = new THREE.MeshStandardMaterial({ 
      color: 0xF5F5DC, 
      transparent: true, 
      opacity: 0.8,
      roughness: 0.9,
      metalness: 0.0
    })

    // Vertical wall
    const wall1Geometry = new THREE.PlaneGeometry(12, 6)
    const wall1 = new THREE.Mesh(wall1Geometry, wallMaterial)
    wall1.position.set(6, 3, 0)
    wall1.rotation.y = Math.PI / 2
    house.add(wall1)

    // Horizontal wall
    const wall2Geometry = new THREE.PlaneGeometry(16, 6)
    const wall2 = new THREE.Mesh(wall2Geometry, wallMaterial)
    wall2.position.set(0, 3, -3)
    house.add(wall2)
  }
}

export default ThreeSceneManager