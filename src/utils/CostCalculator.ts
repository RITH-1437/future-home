export interface CostItem {
  id: string
  name: string
  category: 'material' | 'furniture' | 'lighting' | 'labor' | 'other'
  quantity: number
  unitPrice: number
  totalPrice: number
  description?: string
  specifications?: string[]
  supplier?: string
  estimatedDelivery?: number // days
  isCustom?: boolean
}

export interface CostBreakdown {
  materials: CostItem[]
  furniture: CostItem[]
  lighting: CostItem[]
  labor: CostItem[]
  other: CostItem[]
  subtotal: number
  tax: number
  shipping: number
  installation: number
  total: number
  savings?: number
  originalTotal?: number
}

export interface CostCalculatorSettings {
  taxRate: number // percentage
  shippingRate: number // percentage or flat rate
  installationRate: number // percentage
  laborRate: number // per hour
  markup: number // percentage
  currency: string
  region: string
}

export class CostCalculator {
  private settings: CostCalculatorSettings
  private items: Map<string, CostItem> = new Map()

  constructor(settings: Partial<CostCalculatorSettings> = {}) {
    this.settings = {
      taxRate: 8.25, // Default tax rate
      shippingRate: 5.0, // Default shipping rate
      installationRate: 15.0, // Default installation rate
      laborRate: 75, // Default labor rate per hour
      markup: 20.0, // Default markup percentage
      currency: 'USD',
      region: 'US',
      ...settings
    }
  }

  // Add or update a cost item
  addItem(item: Omit<CostItem, 'totalPrice'>): void {
    const costItem: CostItem = {
      ...item,
      totalPrice: item.quantity * item.unitPrice
    }
    this.items.set(item.id, costItem)
  }

  // Remove a cost item
  removeItem(itemId: string): void {
    this.items.delete(itemId)
  }

  // Update item quantity
  updateQuantity(itemId: string, quantity: number): void {
    const item = this.items.get(itemId)
    if (item) {
      item.quantity = quantity
      item.totalPrice = quantity * item.unitPrice
    }
  }

  // Update item unit price
  updateUnitPrice(itemId: string, unitPrice: number): void {
    const item = this.items.get(itemId)
    if (item) {
      item.unitPrice = unitPrice
      item.totalPrice = item.quantity * unitPrice
    }
  }

  // Get all items by category
  getItemsByCategory(category: CostItem['category']): CostItem[] {
    return Array.from(this.items.values()).filter(item => item.category === category)
  }

  // Calculate subtotal for a category
  getCategorySubtotal(category: CostItem['category']): number {
    return this.getItemsByCategory(category).reduce((total, item) => total + item.totalPrice, 0)
  }

  // Calculate total materials cost
  getMaterialsCost(): number {
    return this.getCategorySubtotal('material')
  }

  // Calculate total furniture cost
  getFurnitureCost(): number {
    return this.getCategorySubtotal('furniture')
  }

  // Calculate total lighting cost
  getLightingCost(): number {
    return this.getCategorySubtotal('lighting')
  }

  // Calculate total labor cost
  getLaborCost(): number {
    const baseLaborCost = this.getCategorySubtotal('labor')
    const totalProjectValue = this.getMaterialsCost() + this.getFurnitureCost() + this.getLightingCost()
    const installationCost = totalProjectValue * (this.settings.installationRate / 100)
    return baseLaborCost + installationCost
  }

  // Calculate subtotal (before taxes and fees)
  getSubtotal(): number {
    return Array.from(this.items.values()).reduce((total, item) => total + item.totalPrice, 0)
  }

  // Calculate tax amount
  getTaxAmount(): number {
    const subtotal = this.getSubtotal()
    return subtotal * (this.settings.taxRate / 100)
  }

  // Calculate shipping amount
  getShippingAmount(): number {
    const subtotal = this.getSubtotal()
    return subtotal * (this.settings.shippingRate / 100)
  }

  // Calculate installation amount
  getInstallationAmount(): number {
    const materialsFurnitureCost = this.getMaterialsCost() + this.getFurnitureCost() + this.getLightingCost()
    return materialsFurnitureCost * (this.settings.installationRate / 100)
  }

  // Calculate total cost including all fees
  getTotalCost(): number {
    const subtotal = this.getSubtotal()
    const tax = this.getTaxAmount()
    const shipping = this.getShippingAmount()
    const installation = this.getInstallationAmount()
    return subtotal + tax + shipping + installation
  }

  // Get complete cost breakdown
  getCostBreakdown(): CostBreakdown {
    const materials = this.getItemsByCategory('material')
    const furniture = this.getItemsByCategory('furniture')
    const lighting = this.getItemsByCategory('lighting')
    const labor = this.getItemsByCategory('labor')
    const other = this.getItemsByCategory('other')

    return {
      materials,
      furniture,
      lighting,
      labor,
      other,
      subtotal: this.getSubtotal(),
      tax: this.getTaxAmount(),
      shipping: this.getShippingAmount(),
      installation: this.getInstallationAmount(),
      total: this.getTotalCost()
    }
  }

  // Calculate cost for material changes
  calculateMaterialCost(materialId: string, area: number, roomType: string): CostItem {
    const materialPrices: Record<string, { price: number; unit: string; installation: number }> = {
      'paint-premium': { price: 45, unit: 'sqft', installation: 3.50 },
      'paint-standard': { price: 25, unit: 'sqft', installation: 2.50 },
      'wallpaper-luxury': { price: 85, unit: 'sqft', installation: 8.50 },
      'wood-oak': { price: 125, unit: 'sqft', installation: 12.00 },
      'wood-pine': { price: 75, unit: 'sqft', installation: 8.00 },
      'tile-ceramic': { price: 35, unit: 'sqft', installation: 15.00 },
      'tile-porcelain': { price: 65, unit: 'sqft', installation: 18.00 },
      'marble-carrara': { price: 185, unit: 'sqft', installation: 25.00 },
      'granite-standard': { price: 155, unit: 'sqft', installation: 22.00 },
      'carpet-luxury': { price: 95, unit: 'sqft', installation: 4.50 },
      'hardwood-oak': { price: 145, unit: 'sqft', installation: 14.00 },
      'vinyl-luxury': { price: 55, unit: 'sqft', installation: 6.00 }
    }

    const material = materialPrices[materialId]
    if (!material) {
      throw new Error(`Material ${materialId} not found in pricing database`)
    }

    // Apply room-specific multipliers
    const roomMultipliers: Record<string, number> = {
      bathroom: 1.25, // Waterproofing, special prep
      kitchen: 1.15, // Grease protection, special prep
      bedroom: 1.0,
      living: 1.0,
      dining: 1.0
    }

    const multiplier = roomMultipliers[roomType] || 1.0
    const unitPrice = (material.price + material.installation) * multiplier

    return {
      id: `material-${materialId}-${Date.now()}`,
      name: this.getMaterialName(materialId),
      category: 'material',
      quantity: area,
      unitPrice,
      totalPrice: area * unitPrice,
      description: `${this.getMaterialName(materialId)} for ${roomType}`,
      specifications: [
        `Coverage: ${area} sq ft`,
        `Installation included`,
        `Room type: ${roomType}`
      ]
    }
  }

  // Calculate cost for furniture items
  calculateFurnitureCost(furnitureType: string, style: string, material: string): CostItem {
    const basePrices: Record<string, number> = {
      sofa: 1200,
      chair: 450,
      table: 800,
      bed: 950,
      dresser: 650,
      nightstand: 275,
      bookshelf: 380,
      desk: 520,
      cabinet: 750,
      ottoman: 190
    }

    const styleMultipliers: Record<string, number> = {
      modern: 1.2,
      traditional: 1.0,
      luxury: 2.5,
      minimalist: 0.9,
      rustic: 1.1,
      industrial: 1.15
    }

    const materialMultipliers: Record<string, number> = {
      wood: 1.0,
      metal: 0.8,
      fabric: 0.9,
      leather: 1.6,
      glass: 1.3,
      marble: 2.2
    }

    const basePrice = basePrices[furnitureType] || 500
    const styleMultiplier = styleMultipliers[style] || 1.0
    const materialMultiplier = materialMultipliers[material] || 1.0
    
    const unitPrice = basePrice * styleMultiplier * materialMultiplier

    return {
      id: `furniture-${furnitureType}-${Date.now()}`,
      name: `${style} ${furnitureType}`,
      category: 'furniture',
      quantity: 1,
      unitPrice,
      totalPrice: unitPrice,
      description: `${style} style ${furnitureType} in ${material}`,
      specifications: [
        `Style: ${style}`,
        `Material: ${material}`,
        `Delivery included`
      ],
      estimatedDelivery: 14
    }
  }

  // Calculate cost for lighting fixtures
  calculateLightingCost(lightType: string, quantity: number, smart: boolean = false): CostItem {
    const basePrices: Record<string, number> = {
      'ceiling-light': 180,
      'pendant-light': 220,
      'chandelier': 850,
      'wall-sconce': 145,
      'floor-lamp': 195,
      'table-lamp': 125,
      'track-lighting': 320,
      'recessed-light': 85,
      'under-cabinet': 65,
      'accent-light': 95
    }

    const basePrice = basePrices[lightType] || 150
    const smartMultiplier = smart ? 1.8 : 1.0
    const installationCost = lightType.includes('ceiling') || lightType.includes('wall') ? 125 : 0
    
    const unitPrice = (basePrice * smartMultiplier) + installationCost

    return {
      id: `lighting-${lightType}-${Date.now()}`,
      name: `${smart ? 'Smart ' : ''}${this.getLightingName(lightType)}`,
      category: 'lighting',
      quantity,
      unitPrice,
      totalPrice: quantity * unitPrice,
      description: `${smart ? 'Smart ' : ''}${this.getLightingName(lightType)}${installationCost > 0 ? ' with installation' : ''}`,
      specifications: [
        smart ? 'Smart controls enabled' : 'Standard controls',
        installationCost > 0 ? 'Professional installation included' : 'Easy self-install',
        'Energy efficient LED'
      ]
    }
  }

  // Calculate cost difference between two states
  calculateCostDifference(beforeItems: CostItem[], afterItems: CostItem[]): number {
    const beforeTotal = beforeItems.reduce((sum, item) => sum + item.totalPrice, 0)
    const afterTotal = afterItems.reduce((sum, item) => sum + item.totalPrice, 0)
    return afterTotal - beforeTotal
  }

  // Apply discount or promotion
  applyDiscount(discountPercentage: number): number {
    const total = this.getTotalCost()
    return total * (1 - discountPercentage / 100)
  }

  // Get cost estimate range (low, medium, high)
  getCostEstimateRange(): { low: number; medium: number; high: number } {
    const baseTotal = this.getTotalCost()
    return {
      low: baseTotal * 0.85, // 15% lower
      medium: baseTotal,
      high: baseTotal * 1.25 // 25% higher
    }
  }

  // Format currency
  formatCurrency(amount: number): string {
    return new Intl.NumberFormat('en-US', {
      style: 'currency',
      currency: this.settings.currency
    }).format(amount)
  }

  // Update settings
  updateSettings(newSettings: Partial<CostCalculatorSettings>): void {
    this.settings = { ...this.settings, ...newSettings }
  }

  // Get current settings
  getSettings(): CostCalculatorSettings {
    return { ...this.settings }
  }

  // Clear all items
  clear(): void {
    this.items.clear()
  }

  // Export items for saving/loading
  exportItems(): CostItem[] {
    return Array.from(this.items.values())
  }

  // Import items from saved data
  importItems(items: CostItem[]): void {
    this.clear()
    items.forEach(item => {
      this.items.set(item.id, item)
    })
  }

  // Helper methods
  private getMaterialName(materialId: string): string {
    const names: Record<string, string> = {
      'paint-premium': 'Premium Paint',
      'paint-standard': 'Standard Paint',
      'wallpaper-luxury': 'Luxury Wallpaper',
      'wood-oak': 'Oak Wood Paneling',
      'wood-pine': 'Pine Wood Paneling',
      'tile-ceramic': 'Ceramic Tile',
      'tile-porcelain': 'Porcelain Tile',
      'marble-carrara': 'Carrara Marble',
      'granite-standard': 'Standard Granite',
      'carpet-luxury': 'Luxury Carpet',
      'hardwood-oak': 'Oak Hardwood Flooring',
      'vinyl-luxury': 'Luxury Vinyl Plank'
    }
    return names[materialId] || 'Custom Material'
  }

  private getLightingName(lightType: string): string {
    const names: Record<string, string> = {
      'ceiling-light': 'Ceiling Light',
      'pendant-light': 'Pendant Light',
      'chandelier': 'Chandelier',
      'wall-sconce': 'Wall Sconce',
      'floor-lamp': 'Floor Lamp',
      'table-lamp': 'Table Lamp',
      'track-lighting': 'Track Lighting',
      'recessed-light': 'Recessed Light',
      'under-cabinet': 'Under-Cabinet Light',
      'accent-light': 'Accent Light'
    }
    return names[lightType] || 'Custom Light Fixture'
  }
}

// Utility functions for cost calculations
export const calculateRoomArea = (length: number, width: number): number => {
  return length * width
}

export const calculateWallArea = (length: number, height: number, openings: { width: number; height: number }[] = []): number => {
  const totalArea = length * height
  const openingArea = openings.reduce((sum, opening) => sum + (opening.width * opening.height), 0)
  return Math.max(0, totalArea - openingArea)
}

export const calculateCeilingArea = (rooms: { length: number; width: number }[]): number => {
  return rooms.reduce((total, room) => total + (room.length * room.width), 0)
}

// Predefined cost templates for quick estimates
export const CostTemplates = {
  modernLivingRoom: {
    name: 'Modern Living Room',
    items: [
      { type: 'furniture', id: 'sofa', style: 'modern', material: 'fabric' },
      { type: 'furniture', id: 'chair', style: 'modern', material: 'fabric', quantity: 2 },
      { type: 'furniture', id: 'table', style: 'modern', material: 'glass' },
      { type: 'lighting', id: 'ceiling-light', smart: true },
      { type: 'lighting', id: 'floor-lamp', quantity: 2 },
      { type: 'material', id: 'paint-premium', area: 400 },
      { type: 'material', id: 'hardwood-oak', area: 250 }
    ]
  },
  luxuryBedroom: {
    name: 'Luxury Bedroom',
    items: [
      { type: 'furniture', id: 'bed', style: 'luxury', material: 'leather' },
      { type: 'furniture', id: 'nightstand', style: 'luxury', material: 'wood', quantity: 2 },
      { type: 'furniture', id: 'dresser', style: 'luxury', material: 'wood' },
      { type: 'lighting', id: 'chandelier', smart: true },
      { type: 'lighting', id: 'table-lamp', quantity: 2 },
      { type: 'material', id: 'wallpaper-luxury', area: 350 },
      { type: 'material', id: 'carpet-luxury', area: 200 }
    ]
  },
  industrialKitchen: {
    name: 'Industrial Kitchen',
    items: [
      { type: 'material', id: 'tile-porcelain', area: 100 },
      { type: 'material', id: 'paint-standard', area: 300 },
      { type: 'lighting', id: 'pendant-light', quantity: 3, smart: true },
      { type: 'lighting', id: 'under-cabinet', quantity: 4 },
      { type: 'furniture', id: 'cabinet', style: 'industrial', material: 'metal', quantity: 6 }
    ]
  }
}