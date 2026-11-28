package com.futurehome.service;

import com.futurehome.dto.CustomizationRequest;
import com.futurehome.entity.Customization;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface CustomizationService {
    
    /**
     * Get user customization for a specific house
     */
    Optional<Customization> getUserCustomization(Long houseId, Long userId);
    
    /**
     * Save a new customization or update existing one
     */
    Customization saveCustomization(
        Long houseId, 
        Long userId, 
        String name,
        Map<String, Object> customizationState,
        List<Map<String, Object>> changeHistory,
        Double totalCost,
        Map<String, Object> metadata
    );
    
    /**
     * Update existing customization
     */
    Optional<Customization> updateCustomization(
        Long customizationId, 
        Long userId, 
        CustomizationRequest request
    );
    
    /**
     * Delete customization by ID and user ID
     */
    boolean deleteCustomization(Long customizationId, Long userId);
    
    /**
     * Get all customizations for a user
     */
    List<Customization> getUserCustomizations(Long userId);
    
    /**
     * Get customization by ID (for sharing functionality)
     */
    Optional<Customization> getCustomizationById(Long customizationId);
}