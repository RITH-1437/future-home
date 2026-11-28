package com.futurehome.controller;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.futurehome.dto.PresetRequest;
import com.futurehome.dto.PresetResponse;
import com.futurehome.entity.Preset;
import com.futurehome.entity.User;
import com.futurehome.service.PresetService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
// removed redundant class-level mapping
@CrossOrigin(origins = "*")
public class PresetController {

    @Autowired
    private PresetService presetService;

    @Autowired
    private ObjectMapper objectMapper;

    /**
     * Get all presets with optional filters
     */
    @GetMapping("/presets")
    public ResponseEntity<?> getPresets(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String style,
            @RequestParam(name = "public", required = false) Boolean isPublic,
            @AuthenticationPrincipal User user) {
        try {
            List<Preset> presets;
            
            if (isPublic != null && isPublic) {
                // Get only public presets
                presets = presetService.getPublicPresets(category, style);
            } else if (isPublic != null && !isPublic) {
                // Get only user's private presets
                presets = presetService.getUserPresets(user.getId(), category, style);
            } else {
                // Get both public presets and user's private presets
                presets = presetService.getPresetsForUser(user.getId(), category, style);
            }
            
            List<PresetResponse> presetResponses = presets.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
            
            return ResponseEntity.ok(new ApiResponse<>(true, presetResponses, null));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ApiResponse<>(false, null, "Failed to retrieve presets: " + e.getMessage()));
        }
    }

    /**
     * Get preset by ID
     */
    @GetMapping("/presets/{presetId}")
    public ResponseEntity<?> getPreset(@PathVariable Long presetId, @AuthenticationPrincipal User user) {
        try {
            Optional<Preset> preset = presetService.getPresetById(presetId);
            
            if (preset.isPresent()) {
                Preset p = preset.get();
                // Check if user can access this preset (public or owned by user)
                if (p.getIsPublic() || p.getAuthorId().equals(user.getId())) {
                    PresetResponse response = convertToResponse(p);
                    return ResponseEntity.ok(new ApiResponse<>(true, response, null));
                } else {
                    return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(new ApiResponse<>(false, null, "Access denied to this preset"));
                }
            } else {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ApiResponse<>(false, null, "Preset not found"));
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ApiResponse<>(false, null, "Failed to retrieve preset: " + e.getMessage()));
        }
    }

    /**
     * Create new preset
     */
    @PostMapping("/presets")
    public ResponseEntity<?> createPreset(
            @Valid @RequestBody PresetRequest request,
            @AuthenticationPrincipal User user) {
        try {
            Preset preset = presetService.createPreset(
                user.getId(),
                request.getName(),
                request.getDescription(),
                request.getStyle(),
                request.getCategory(),
                request.getTags(),
                request.getCustomizations(),
                request.getThumbnail(),
                request.getEstimatedCost(),
                request.getIsPublic() != null ? request.getIsPublic() : false
            );
            
            PresetResponse response = convertToResponse(preset);
            return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>(true, response, null));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ApiResponse<>(false, null, "Failed to create preset: " + e.getMessage()));
        }
    }

    /**
     * Update existing preset
     */
    @PutMapping("/presets/{presetId}")
    public ResponseEntity<?> updatePreset(
            @PathVariable Long presetId,
            @Valid @RequestBody PresetRequest request,
            @AuthenticationPrincipal User user) {
        try {
            Optional<Preset> updated = presetService.updatePreset(presetId, user.getId(), request);
            
            if (updated.isPresent()) {
                PresetResponse response = convertToResponse(updated.get());
                return ResponseEntity.ok(new ApiResponse<>(true, response, null));
            } else {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ApiResponse<>(false, null, "Preset not found or access denied"));
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ApiResponse<>(false, null, "Failed to update preset: " + e.getMessage()));
        }
    }

    /**
     * Delete preset
     */
    @DeleteMapping("/presets/{presetId}")
    public ResponseEntity<?> deletePreset(@PathVariable Long presetId, @AuthenticationPrincipal User user) {
        try {
            boolean deleted = presetService.deletePreset(presetId, user.getId());
            
            if (deleted) {
                return ResponseEntity.ok(new ApiResponse<>(true, null, "Preset deleted successfully"));
            } else {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ApiResponse<>(false, null, "Preset not found or access denied"));
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ApiResponse<>(false, null, "Failed to delete preset: " + e.getMessage()));
        }
    }

    /**
     * Search presets by keyword
     */
    @GetMapping("/presets/search")
    public ResponseEntity<?> searchPresets(
            @RequestParam String query,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @AuthenticationPrincipal User user) {
        try {
            List<Preset> presets = presetService.searchPresets(query, user.getId(), page, size);
            
            List<PresetResponse> presetResponses = presets.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
            
            return ResponseEntity.ok(new ApiResponse<>(true, presetResponses, null));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ApiResponse<>(false, null, "Failed to search presets: " + e.getMessage()));
        }
    }

    /**
     * Get popular/featured presets
     */
    @GetMapping("/presets/featured")
    public ResponseEntity<?> getFeaturedPresets(@RequestParam(defaultValue = "10") int limit) {
        try {
            List<Preset> presets = presetService.getFeaturedPresets(limit);
            
            List<PresetResponse> presetResponses = presets.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
            
            return ResponseEntity.ok(new ApiResponse<>(true, presetResponses, null));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ApiResponse<>(false, null, "Failed to retrieve featured presets: " + e.getMessage()));
        }
    }

    /**
     * Convert Preset entity to response DTO
     */
    private PresetResponse convertToResponse(Preset preset) {
        PresetResponse response = new PresetResponse();
        response.setId(preset.getId());
        response.setName(preset.getName());
        response.setDescription(preset.getDescription());
        response.setStyle(preset.getStyle());
        response.setCategory(preset.getCategory());
        response.setThumbnail(preset.getThumbnail());
        response.setEstimatedCost(preset.getEstimatedCost().doubleValue());
        response.setIsPublic(preset.getIsPublic());
        response.setAuthorId(preset.getAuthorId());
        response.setCreatedAt(preset.getCreatedAt());
        response.setUpdatedAt(preset.getUpdatedAt());
        
        // Convert JSON strings to objects
        try {
            if (preset.getTags() != null) {
                List<String> tags = objectMapper.readValue(
                    preset.getTags(), 
                    new TypeReference<List<String>>() {}
                );
                response.setTags(tags);
            }
            
            if (preset.getCustomizations() != null) {
                Map<String, Object> customizations = objectMapper.readValue(
                    preset.getCustomizations(), 
                    new TypeReference<Map<String, Object>>() {}
                );
                response.setCustomizations(customizations);
            }
        } catch (Exception e) {
            // Handle JSON parsing errors - set empty objects as fallback
            response.setTags(List.of());
            response.setCustomizations(Map.of());
        }
        
        return response;
    }

    /**
     * Generic API Response wrapper
     */
    public static class ApiResponse<T> {
        private boolean success;
        private T data;
        private String error;
        private String message;

        public ApiResponse(boolean success, T data, String errorOrMessage) {
            this.success = success;
            this.data = data;
            if (success) {
                this.message = errorOrMessage;
            } else {
                this.error = errorOrMessage;
            }
        }

        // Getters and setters
        public boolean isSuccess() { return success; }
        public void setSuccess(boolean success) { this.success = success; }
        public T getData() { return data; }
        public void setData(T data) { this.data = data; }
        public String getError() { return error; }
        public void setError(String error) { this.error = error; }
        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }
    }
}