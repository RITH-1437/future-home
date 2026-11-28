package com.futurehome.service;

import com.futurehome.dto.CostCalculationResponse;
import java.util.Map;

public interface CostCalculationService {
    
    /**
     * Calculate cost breakdown for given customizations
     */
    CostCalculationResponse calculateCost(
        Map<String, Object> customizations, 
        Long houseId, 
        String region
    );
    
    /**
     * Get base pricing for a region
     */
    Map<String, Double> getRegionPricing(String region);
    
    /**
     * Calculate material costs
     */
    Double calculateMaterialCost(String materialId, Double area, String roomType);
    
    /**
     * Calculate furniture costs  
     */
    Double calculateFurnitureCost(String furnitureType, String style, String material);
    
    /**
     * Calculate lighting costs
     */
    Double calculateLightingCost(String lightType, Integer quantity, Boolean smart);
    
    /**
     * Calculate installation and labor costs
     */
    Double calculateLaborCost(Map<String, Object> customizations, String region);
}