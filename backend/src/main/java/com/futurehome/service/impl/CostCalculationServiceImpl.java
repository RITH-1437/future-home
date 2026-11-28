package com.futurehome.service.impl;

import com.futurehome.dto.CostCalculationResponse;
import com.futurehome.service.CostCalculationService;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class CostCalculationServiceImpl implements CostCalculationService {

    // Base pricing configurations by region
    private final Map<String, Map<String, Double>> regionPricing = Map.of(
        "US", Map.of(
            "taxRate", 8.25,
            "currency", 1.0,
            "laborMultiplier", 1.0,
            "shippingRate", 0.05,
            "installationRate", 0.15
        ),
        "CA", Map.of(
            "taxRate", 12.0,
            "currency", 1.35, // CAD conversion rate
            "laborMultiplier", 1.2,
            "shippingRate", 0.06,
            "installationRate", 0.18
        ),
        "UK", Map.of(
            "taxRate", 20.0,
            "currency", 0.82, // GBP conversion rate
            "laborMultiplier", 1.4,
            "shippingRate", 0.08,
            "installationRate", 0.20
        ),
        "AU", Map.of(
            "taxRate", 10.0,
            "currency", 1.5, // AUD conversion rate
            "laborMultiplier", 1.3,
            "shippingRate", 0.07,
            "installationRate", 0.17
        )
    );

    // Material pricing database
    private final Map<String, Map<String, Double>> materialPrices;
    
    // Furniture pricing database  
    private final Map<String, Map<String, Double>> furniturePrices;
    
    // Lighting pricing database
    private final Map<String, Map<String, Object>> lightingPrices;
    
    public CostCalculationServiceImpl() {
        // Initialize material prices
        materialPrices = new HashMap<>();
        materialPrices.put("wall_paint_standard", Map.of("basePrice", 25.0, "coverage", 350.0, "unit", 1.0));
        materialPrices.put("wall_paint_premium", Map.of("basePrice", 45.0, "coverage", 350.0, "unit", 1.0));
        materialPrices.put("wall_wallpaper_basic", Map.of("basePrice", 15.0, "coverage", 25.0, "unit", 1.0));
        materialPrices.put("wall_wallpaper_designer", Map.of("basePrice", 35.0, "coverage", 25.0, "unit", 1.0));
        materialPrices.put("wall_wood_paneling", Map.of("basePrice", 8.0, "coverage", 1.0, "unit", 1.0));
        materialPrices.put("floor_hardwood_oak", Map.of("basePrice", 12.0, "coverage", 1.0, "unit", 1.0));
        materialPrices.put("floor_hardwood_maple", Map.of("basePrice", 15.0, "coverage", 1.0, "unit", 1.0));
        materialPrices.put("floor_laminate", Map.of("basePrice", 4.5, "coverage", 1.0, "unit", 1.0));
        materialPrices.put("floor_vinyl_luxury", Map.of("basePrice", 6.0, "coverage", 1.0, "unit", 1.0));
        materialPrices.put("floor_tile_ceramic", Map.of("basePrice", 3.5, "coverage", 1.0, "unit", 1.0));
        materialPrices.put("floor_tile_marble", Map.of("basePrice", 18.0, "coverage", 1.0, "unit", 1.0));
        materialPrices.put("ceiling_paint_flat", Map.of("basePrice", 22.0, "coverage", 400.0, "unit", 1.0));
        materialPrices.put("ceiling_textured", Map.of("basePrice", 35.0, "coverage", 300.0, "unit", 1.0));
        
        // Initialize furniture prices
        furniturePrices = new HashMap<>();
        furniturePrices.put("chair_dining", Map.of("modern_wood", 150.0, "classic_leather", 280.0, "contemporary_fabric", 200.0));
        furniturePrices.put("sofa_sectional", Map.of("modern_fabric", 1200.0, "classic_leather", 2500.0, "contemporary_velvet", 1800.0));
        furniturePrices.put("table_dining", Map.of("modern_glass", 800.0, "classic_wood", 1200.0, "contemporary_metal", 600.0));
        furniturePrices.put("bed_queen", Map.of("modern_platform", 600.0, "classic_traditional", 900.0, "contemporary_upholstered", 750.0));
        furniturePrices.put("dresser", Map.of("modern_minimalist", 500.0, "classic_carved", 800.0, "contemporary_lacquer", 650.0));
        furniturePrices.put("nightstand", Map.of("modern_floating", 150.0, "classic_wood", 200.0, "contemporary_glass", 180.0));
        
        // Initialize lighting prices
        lightingPrices = new HashMap<>();
        lightingPrices.put("ceiling_light", Map.of("basePrice", 120.0, "smartPrice", 180.0, "installationMultiplier", 1.0));
        lightingPrices.put("pendant_light", Map.of("basePrice", 200.0, "smartPrice", 320.0, "installationMultiplier", 1.2));
        lightingPrices.put("chandelier", Map.of("basePrice", 800.0, "smartPrice", 1200.0, "installationMultiplier", 2.0));
        lightingPrices.put("wall_sconce", Map.of("basePrice", 80.0, "smartPrice", 140.0, "installationMultiplier", 0.8));
        lightingPrices.put("floor_lamp", Map.of("basePrice", 150.0, "smartPrice", 220.0, "installationMultiplier", 0.3));
        lightingPrices.put("table_lamp", Map.of("basePrice", 60.0, "smartPrice", 100.0, "installationMultiplier", 0.1));
    }

    @Override
    @SuppressWarnings("unchecked")
    public CostCalculationResponse calculateCost(Map<String, Object> customizations, Long houseId, String region) {
        Map<String, Double> regionConfig = regionPricing.getOrDefault(region, regionPricing.get("US"));
        
        List<CostCalculationResponse.CostItem> items = new ArrayList<>();
        CostCalculationResponse.CostBreakdown breakdown = new CostCalculationResponse.CostBreakdown();
        
        double materialsTotal = 0.0;
        double furnitureTotal = 0.0;
        double lightingTotal = 0.0;
        double laborTotal = 0.0;
        
        // Process materials
        if (customizations.containsKey("materials")) {
            Map<String, Object> materials = (Map<String, Object>) customizations.get("materials");
            for (Map.Entry<String, Object> entry : materials.entrySet()) {
                String materialId = entry.getKey();
                Map<String, Object> materialData = (Map<String, Object>) entry.getValue();
                
                Double area = (Double) materialData.getOrDefault("area", 100.0);
                String roomType = (String) materialData.getOrDefault("roomType", "living");
                
                Double cost = calculateMaterialCost(materialId, area, roomType);
                materialsTotal += cost;
                
                items.add(createCostItem(materialId, "Materials - " + materialId, "material", 1, cost, cost));
            }
        }
        
        // Process furniture
        if (customizations.containsKey("furniture")) {
            Map<String, Object> furniture = (Map<String, Object>) customizations.get("furniture");
            for (Map.Entry<String, Object> entry : furniture.entrySet()) {
                Map<String, Object> furnitureData = (Map<String, Object>) entry.getValue();
                
                String type = (String) furnitureData.getOrDefault("type", "chair");
                String style = (String) furnitureData.getOrDefault("style", "modern");
                String material = (String) furnitureData.getOrDefault("material", "wood");
                Integer quantity = (Integer) furnitureData.getOrDefault("quantity", 1);
                
                Double unitCost = calculateFurnitureCost(type, style, material);
                Double totalCost = unitCost * quantity;
                furnitureTotal += totalCost;
                
                items.add(createCostItem(entry.getKey(), "Furniture - " + type, "furniture", quantity, unitCost, totalCost));
            }
        }
        
        // Process lighting
        if (customizations.containsKey("lighting")) {
            Map<String, Object> lighting = (Map<String, Object>) customizations.get("lighting");
            for (Map.Entry<String, Object> entry : lighting.entrySet()) {
                Map<String, Object> lightData = (Map<String, Object>) entry.getValue();
                
                String type = (String) lightData.getOrDefault("type", "ceiling_light");
                Integer quantity = (Integer) lightData.getOrDefault("quantity", 1);
                Boolean smart = (Boolean) lightData.getOrDefault("smart", false);
                
                Double unitCost = calculateLightingCost(type, quantity, smart) / quantity;
                Double totalCost = unitCost * quantity;
                lightingTotal += totalCost;
                
                items.add(createCostItem(entry.getKey(), "Lighting - " + type, "lighting", quantity, unitCost, totalCost));
            }
        }
        
        // Calculate labor costs
        laborTotal = calculateLaborCost(customizations, region);
        if (laborTotal > 0) {
            items.add(createCostItem("labor", "Installation & Labor", "labor", 1, laborTotal, laborTotal));
        }
        
        // Calculate totals
        double subtotal = materialsTotal + furnitureTotal + lightingTotal + laborTotal;
        double tax = subtotal * (regionConfig.get("taxRate") / 100.0);
        double shipping = subtotal * regionConfig.get("shippingRate");
        double installation = (materialsTotal + lightingTotal) * regionConfig.get("installationRate");
        double total = subtotal + tax + shipping + installation;
        
        // Apply currency conversion
        double currencyMultiplier = regionConfig.get("currency");
        subtotal *= currencyMultiplier;
        tax *= currencyMultiplier;
        shipping *= currencyMultiplier;
        installation *= currencyMultiplier;
        total *= currencyMultiplier;
        
        // Set breakdown
        breakdown.setMaterials(materialsTotal * currencyMultiplier);
        breakdown.setFurniture(furnitureTotal * currencyMultiplier);
        breakdown.setLighting(lightingTotal * currencyMultiplier);
        breakdown.setLabor(laborTotal * currencyMultiplier);
        
        // Build response
        CostCalculationResponse response = new CostCalculationResponse();
        response.setItems(items);
        response.setSubtotal(subtotal);
        response.setTax(tax);
        response.setShipping(shipping);
        response.setInstallation(installation);
        response.setTotal(total);
        response.setCurrency(getCurrency(region));
        response.setRegion(region);
        response.setBreakdown(breakdown);
        
        return response;
    }

    @Override
    public Map<String, Double> getRegionPricing(String region) {
        return regionPricing.getOrDefault(region, regionPricing.get("US"));
    }

    @Override
    public Double calculateMaterialCost(String materialId, Double area, String roomType) {
        Map<String, Double> materialConfig = materialPrices.get(materialId);
        if (materialConfig == null) {
            return 50.0; // Default price for unknown materials
        }
        
        Double basePrice = materialConfig.get("basePrice");
        Double coverage = materialConfig.get("coverage");
        
        // Calculate quantity needed
        double quantity = Math.ceil(area / coverage);
        
        // Apply room type multiplier
        double roomMultiplier = switch (roomType.toLowerCase()) {
            case "kitchen" -> 1.3;
            case "bathroom" -> 1.4;
            case "bedroom" -> 1.0;
            case "living" -> 1.1;
            default -> 1.0;
        };
        
        return basePrice * quantity * roomMultiplier;
    }

    @Override
    public Double calculateFurnitureCost(String furnitureType, String style, String material) {
        Map<String, Double> furnitureConfig = furniturePrices.get(furnitureType);
        if (furnitureConfig == null) {
            return 300.0; // Default price for unknown furniture
        }
        
        String key = style.toLowerCase() + "_" + material.toLowerCase();
        return furnitureConfig.getOrDefault(key, 300.0);
    }

    @Override
    public Double calculateLightingCost(String lightType, Integer quantity, Boolean smart) {
        Map<String, Object> lightConfig = lightingPrices.get(lightType);
        if (lightConfig == null) {
            return 100.0 * quantity; // Default price for unknown lighting
        }
        
        Double basePrice = (Double) lightConfig.get("basePrice");
        Double smartPrice = (Double) lightConfig.get("smartPrice");
        Double installationMultiplier = (Double) lightConfig.get("installationMultiplier");
        
        double unitPrice = smart ? smartPrice : basePrice;
        double installationCost = unitPrice * installationMultiplier * 0.5; // 50% of product cost for installation
        
        return (unitPrice + installationCost) * quantity;
    }

    @Override
    @SuppressWarnings("unchecked")
    public Double calculateLaborCost(Map<String, Object> customizations, String region) {
        Map<String, Double> regionConfig = regionPricing.getOrDefault(region, regionPricing.get("US"));
        double laborMultiplier = regionConfig.get("laborMultiplier");
        
        double baseLaborCost = 0.0;
        
        // Add labor for materials installation
        if (customizations.containsKey("materials")) {
            Map<String, Object> materials = (Map<String, Object>) customizations.get("materials");
            baseLaborCost += materials.size() * 150.0; // $150 per material type
        }
        
        // Add labor for furniture assembly
        if (customizations.containsKey("furniture")) {
            Map<String, Object> furniture = (Map<String, Object>) customizations.get("furniture");
            baseLaborCost += furniture.size() * 100.0; // $100 per furniture piece
        }
        
        // Add labor for lighting installation
        if (customizations.containsKey("lighting")) {
            Map<String, Object> lighting = (Map<String, Object>) customizations.get("lighting");
            for (Object lightData : lighting.values()) {
                Map<String, Object> light = (Map<String, Object>) lightData;
                Integer quantity = (Integer) light.getOrDefault("quantity", 1);
                baseLaborCost += quantity * 80.0; // $80 per light installation
            }
        }
        
        return baseLaborCost * laborMultiplier;
    }
    
    private CostCalculationResponse.CostItem createCostItem(String id, String name, String category, 
                                                           Integer quantity, Double unitPrice, Double totalPrice) {
        CostCalculationResponse.CostItem item = new CostCalculationResponse.CostItem();
        item.setId(id);
        item.setName(name);
        item.setCategory(category);
        item.setQuantity(quantity);
        item.setUnitPrice(unitPrice);
        item.setTotalPrice(totalPrice);
        return item;
    }
    
    private String getCurrency(String region) {
        return switch (region) {
            case "CA" -> "CAD";
            case "UK" -> "GBP";
            case "AU" -> "AUD";
            default -> "USD";
        };
    }
}