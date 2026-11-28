package com.futurehome.service.impl;

import com.futurehome.dto.PresetRequest;
import com.futurehome.entity.Preset;
import com.futurehome.repository.PresetRepository;
import com.futurehome.service.PresetService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class PresetServiceImpl implements PresetService {

    @Autowired
    private PresetRepository presetRepository;

    private ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public List<Preset> getPublicPresets(String category, String style) {
        Pageable pageable = PageRequest.of(0, 100); // Default limit
        
        if (category != null && style != null) {
            return presetRepository.findByCategoryAndStyleAndIsPublicTrueOrderByDownloadCountDescCreatedAtDesc(
                category, style, pageable).getContent();
        } else if (category != null) {
            return presetRepository.findByCategoryAndIsPublicTrueOrderByDownloadCountDescCreatedAtDesc(
                category, pageable).getContent();
        } else if (style != null) {
            return presetRepository.findByStyleAndIsPublicTrueOrderByDownloadCountDescCreatedAtDesc(
                style, pageable).getContent();
        } else {
            return presetRepository.findByIsPublicTrueOrderByDownloadCountDescCreatedAtDesc(pageable).getContent();
        }
    }

    @Override
    public List<Preset> getUserPresets(Long userId, String category, String style) {
        Pageable pageable = PageRequest.of(0, 100);
        List<Preset> userPresets = presetRepository.findByAuthorIdOrderByCreatedAtDesc(userId, pageable).getContent();
        
        // Filter by category and style if provided
        return userPresets.stream()
            .filter(preset -> category == null || category.equals(preset.getCategory()))
            .filter(preset -> style == null || style.equals(preset.getStyle()))
            .collect(Collectors.toList());
    }

    @Override
    public List<Preset> getPresetsForUser(Long userId, String category, String style) {
        List<Preset> allPresets = new ArrayList<>();
        
        // Get user's own presets
        allPresets.addAll(getUserPresets(userId, category, style));
        
        // Get public presets
        allPresets.addAll(getPublicPresets(category, style));
        
        // Remove duplicates and sort by creation date (most recent first)
        return allPresets.stream()
            .distinct()
            .sorted((p1, p2) -> p2.getCreatedAt().compareTo(p1.getCreatedAt()))
            .collect(Collectors.toList());
    }

    @Override
    public Optional<Preset> getPresetById(Long presetId) {
        return presetRepository.findById(presetId);
    }

    @Override
    public Preset createPreset(Long authorId, String name, String description, String style, 
                              String category, List<String> tags, Map<String, Object> customizations, 
                              String thumbnail, Double estimatedCost, Boolean isPublic) {
        
        Preset preset = new Preset();
        preset.setAuthorId(authorId);
        preset.setName(name);
        preset.setDescription(description);
        preset.setStyle(style);
        preset.setCategory(category);
        preset.setThumbnail(thumbnail);
        preset.setEstimatedCost(BigDecimal.valueOf(estimatedCost != null ? estimatedCost : 0.0));
        preset.setIsPublic(isPublic != null ? isPublic : false);

        // Convert tags list to JSON string
        try {
            if (tags != null && !tags.isEmpty()) {
                preset.setTags(objectMapper.writeValueAsString(tags));
            }
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to serialize tags to JSON", e);
        }

        // Convert customizations map to JSON string
        try {
            if (customizations != null) {
                preset.setCustomizations(objectMapper.writeValueAsString(customizations));
            } else {
                preset.setCustomizations("{}");
            }
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to serialize customizations to JSON", e);
        }

        return presetRepository.save(preset);
    }

    @Override
    public Optional<Preset> updatePreset(Long presetId, Long userId, PresetRequest request) {
        Optional<Preset> existingPreset = presetRepository.findById(presetId);
        
        if (!existingPreset.isPresent()) {
            return Optional.empty();
        }
        
        Preset preset = existingPreset.get();
        
        // Check if user owns this preset
        if (!preset.getAuthorId().equals(userId)) {
            return Optional.empty();
        }
        
        // Update fields from request
        if (request.getName() != null) {
            preset.setName(request.getName());
        }
        if (request.getDescription() != null) {
            preset.setDescription(request.getDescription());
        }
        if (request.getStyle() != null) {
            preset.setStyle(request.getStyle());
        }
        if (request.getCategory() != null) {
            preset.setCategory(request.getCategory());
        }
        if (request.getThumbnail() != null) {
            preset.setThumbnail(request.getThumbnail());
        }
        if (request.getEstimatedCost() != null) {
            preset.setEstimatedCost(BigDecimal.valueOf(request.getEstimatedCost()));
        }
        if (request.getIsPublic() != null) {
            preset.setIsPublic(request.getIsPublic());
        }
        
        // Update tags if provided
        if (request.getTags() != null) {
            try {
                preset.setTags(objectMapper.writeValueAsString(request.getTags()));
            } catch (JsonProcessingException e) {
                throw new RuntimeException("Failed to serialize tags to JSON", e);
            }
        }
        
        // Update customizations if provided
        if (request.getCustomizations() != null) {
            try {
                preset.setCustomizations(objectMapper.writeValueAsString(request.getCustomizations()));
            } catch (JsonProcessingException e) {
                throw new RuntimeException("Failed to serialize customizations to JSON", e);
            }
        }
        
        Preset savedPreset = presetRepository.save(preset);
        return Optional.of(savedPreset);
    }

    @Override
    public boolean deletePreset(Long presetId, Long userId) {
        Optional<Preset> preset = presetRepository.findById(presetId);
        
        if (!preset.isPresent() || !preset.get().getAuthorId().equals(userId)) {
            return false;
        }
        
        presetRepository.deleteById(presetId);
        return true;
    }

    @Override
    public List<Preset> searchPresets(String query, Long userId, int page, int size) {
        // Search in public presets by name
        List<Preset> searchResults = presetRepository.searchPublicPresetsByName(query);
        
        // Add user's own presets that match the query
        if (userId != null) {
            Pageable pageable = PageRequest.of(0, 1000); // Get all user presets
            List<Preset> userPresets = presetRepository.findByAuthorIdOrderByCreatedAtDesc(userId, pageable)
                .getContent()
                .stream()
                .filter(preset -> preset.getName().toLowerCase().contains(query.toLowerCase()) ||
                               (preset.getDescription() != null && preset.getDescription().toLowerCase().contains(query.toLowerCase())))
                .collect(Collectors.toList());
                
            searchResults.addAll(userPresets);
        }
        
        // Remove duplicates, apply pagination
        return searchResults.stream()
            .distinct()
            .skip((long) page * size)
            .limit(size)
            .collect(Collectors.toList());
    }

    @Override
    public List<Preset> getFeaturedPresets(int limit) {
        Pageable pageable = PageRequest.of(0, limit);
        return presetRepository.findTopRatedPresets(pageable);
    }

    @Override
    public List<Preset> getPresetsByCategory(String category, Long userId) {
        return getPresetsForUser(userId, category, null);
    }

    @Override
    public List<Preset> getPresetsByStyle(String style, Long userId) {
        return getPresetsForUser(userId, null, style);
    }

    @Override
    public List<Preset> getUserRecentPresets(Long userId, int limit) {
        Pageable pageable = PageRequest.of(0, limit);
        return presetRepository.findByAuthorIdOrderByCreatedAtDesc(userId, pageable).getContent();
    }
}