package com.futurehome.service;

import com.futurehome.dto.PresetRequest;
import com.futurehome.entity.Preset;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface PresetService {
    
    /**
     * Get public presets with optional filters
     */
    List<Preset> getPublicPresets(String category, String style);
    
    /**
     * Get user's private presets with optional filters
     */
    List<Preset> getUserPresets(Long userId, String category, String style);
    
    /**
     * Get both public presets and user's private presets
     */
    List<Preset> getPresetsForUser(Long userId, String category, String style);
    
    /**
     * Get preset by ID
     */
    Optional<Preset> getPresetById(Long presetId);
    
    /**
     * Create a new preset
     */
    Preset createPreset(
        Long authorId,
        String name,
        String description,
        String style,
        String category,
        List<String> tags,
        Map<String, Object> customizations,
        String thumbnail,
        Double estimatedCost,
        Boolean isPublic
    );
    
    /**
     * Update existing preset
     */
    Optional<Preset> updatePreset(Long presetId, Long userId, PresetRequest request);
    
    /**
     * Delete preset by ID and user ID
     */
    boolean deletePreset(Long presetId, Long userId);
    
    /**
     * Search presets by keyword
     */
    List<Preset> searchPresets(String query, Long userId, int page, int size);
    
    /**
     * Get featured/popular presets
     */
    List<Preset> getFeaturedPresets(int limit);
    
    /**
     * Get presets by category
     */
    List<Preset> getPresetsByCategory(String category, Long userId);
    
    /**
     * Get presets by style
     */
    List<Preset> getPresetsByStyle(String style, Long userId);
    
    /**
     * Get user's recent presets
     */
    List<Preset> getUserRecentPresets(Long userId, int limit);
}