package com.futurehome.controller;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.futurehome.dto.CustomizationRequest;
import com.futurehome.dto.CustomizationResponse;
import com.futurehome.dto.CostCalculationRequest;
import com.futurehome.dto.CostCalculationResponse;
import com.futurehome.dto.ShareLinkRequest;
import com.futurehome.dto.ShareLinkResponse;
import com.futurehome.entity.Customization;
import com.futurehome.entity.User;
import com.futurehome.service.CustomizationService;
import com.futurehome.service.CostCalculationService;
import com.futurehome.service.ShareLinkService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.Map;
import java.util.List;
import java.util.Optional;

@RestController
// removed redundant class-level mapping
@CrossOrigin(origins = "*")
public class CustomizationController {

    @Autowired
    private CustomizationService customizationService;

    @Autowired
    private CostCalculationService costCalculationService;

    @Autowired
    private ShareLinkService shareLinkService;

    @Autowired
    private ObjectMapper objectMapper;

    /**
     * Get house customization data for the authenticated user
     */
    @GetMapping("/houses/{houseId}/customizations")
    public ResponseEntity<?> getHouseCustomization(
            @PathVariable Long houseId,
            @AuthenticationPrincipal User user) {
        try {
            Optional<Customization> customization = customizationService.getUserCustomization(houseId, user.getId());
            
            if (customization.isPresent()) {
                CustomizationResponse response = convertToResponse(customization.get());
                return ResponseEntity.ok(new ApiResponse<>(true, response, null));
            } else {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ApiResponse<>(false, null, "No customization found for this house"));
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ApiResponse<>(false, null, "Failed to retrieve customization: " + e.getMessage()));
        }
    }

    /**
     * Save house customization for the authenticated user
     */
    @PostMapping("/houses/{houseId}/customizations")
    public ResponseEntity<?> saveCustomization(
            @PathVariable Long houseId,
            @Valid @RequestBody CustomizationRequest request,
            @AuthenticationPrincipal User user) {
        try {
            Customization customization = customizationService.saveCustomization(
                houseId, 
                user.getId(), 
                request.getName(),
                request.getCustomizationState(),
                request.getChangeHistory(),
                request.getTotalCost(),
                request.getMetadata()
            );
            
            CustomizationResponse response = convertToResponse(customization);
            return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>(true, response, null));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ApiResponse<>(false, null, "Failed to save customization: " + e.getMessage()));
        }
    }

    /**
     * Update existing customization
     */
    @PutMapping("/customizations/{customizationId}")
    public ResponseEntity<?> updateCustomization(
            @PathVariable Long customizationId,
            @Valid @RequestBody CustomizationRequest request,
            @AuthenticationPrincipal User user) {
        try {
            Optional<Customization> updated = customizationService.updateCustomization(
                customizationId, 
                user.getId(), 
                request
            );
            
            if (updated.isPresent()) {
                CustomizationResponse response = convertToResponse(updated.get());
                return ResponseEntity.ok(new ApiResponse<>(true, response, null));
            } else {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ApiResponse<>(false, null, "Customization not found or access denied"));
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ApiResponse<>(false, null, "Failed to update customization: " + e.getMessage()));
        }
    }

    /**
     * Delete customization
     */
    @DeleteMapping("/customizations/{customizationId}")
    public ResponseEntity<?> deleteCustomization(
            @PathVariable Long customizationId,
            @AuthenticationPrincipal User user) {
        try {
            boolean deleted = customizationService.deleteCustomization(customizationId, user.getId());
            
            if (deleted) {
                return ResponseEntity.ok(new ApiResponse<>(true, null, "Customization deleted successfully"));
            } else {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ApiResponse<>(false, null, "Customization not found or access denied"));
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ApiResponse<>(false, null, "Failed to delete customization: " + e.getMessage()));
        }
    }

    /**
     * Calculate cost for customizations
     */
    @PostMapping("/calculate-cost")
    public ResponseEntity<?> calculateCost(
            @Valid @RequestBody CostCalculationRequest request,
            @AuthenticationPrincipal User user) {
        try {
            CostCalculationResponse costBreakdown = costCalculationService.calculateCost(
                request.getCustomizations(),
                request.getHouseId(),
                request.getRegion() != null ? request.getRegion() : "US"
            );
            
            return ResponseEntity.ok(new ApiResponse<>(true, costBreakdown, null));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ApiResponse<>(false, null, "Failed to calculate cost: " + e.getMessage()));
        }
    }

    /**
     * Create shareable link for customization
     */
    @PostMapping("/customizations/{customizationId}/share")
    public ResponseEntity<?> createShareLink(
            @PathVariable Long customizationId,
            @Valid @RequestBody ShareLinkRequest request,
            @AuthenticationPrincipal User user) {
        try {
            ShareLinkResponse shareLink = shareLinkService.createShareLink(
                customizationId, 
                user.getId(), 
                request.getExpiresIn() != null ? request.getExpiresIn() : 30
            );
            
            if (shareLink != null) {
                return ResponseEntity.ok(new ApiResponse<>(true, shareLink, null));
            } else {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ApiResponse<>(false, null, "Customization not found or access denied"));
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ApiResponse<>(false, null, "Failed to create share link: " + e.getMessage()));
        }
    }

    /**
     * Access shared customization via token
     */
    @GetMapping("/shared/{token}")
    public ResponseEntity<?> getSharedCustomization(@PathVariable String token) {
        try {
            Optional<Customization> customization = shareLinkService.getSharedCustomization(token);
            
            if (customization.isPresent()) {
                CustomizationResponse response = convertToResponse(customization.get());
                return ResponseEntity.ok(new ApiResponse<>(true, response, null));
            } else {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ApiResponse<>(false, null, "Shared customization not found or expired"));
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ApiResponse<>(false, null, "Failed to retrieve shared customization: " + e.getMessage()));
        }
    }

    /**
     * Convert Customization entity to response DTO
     */
    private CustomizationResponse convertToResponse(Customization customization) {
        CustomizationResponse response = new CustomizationResponse();
        response.setId(customization.getId());
        response.setHouseId(customization.getHouseId());
        response.setUserId(customization.getUserId());
        response.setName(customization.getName());
        
        // Convert JSON strings to objects
        try {
            Map<String, Object> customizationState = objectMapper.readValue(
                customization.getCustomizationState(), 
                new TypeReference<Map<String, Object>>() {}
            );
            response.setCustomizationState(customizationState);
            
            List<Map<String, Object>> changeHistory = objectMapper.readValue(
                customization.getChangeHistory(), 
                new TypeReference<List<Map<String, Object>>>() {}
            );
            response.setChangeHistory(changeHistory);
            
            Map<String, Object> metadata = objectMapper.readValue(
                customization.getMetadata(), 
                new TypeReference<Map<String, Object>>() {}
            );
            response.setMetadata(metadata);
        } catch (Exception e) {
            // Handle JSON parsing errors - set empty objects as fallback
            response.setCustomizationState(Map.of());
            response.setChangeHistory(List.of());
            response.setMetadata(Map.of());
        }
        
        response.setTotalCost(customization.getTotalCost().doubleValue());
        response.setCreatedAt(customization.getCreatedAt());
        response.setUpdatedAt(customization.getUpdatedAt());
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