package com.futurehome.controller;

import com.futurehome.dto.CreateHouseRequest;
import com.futurehome.dto.UpdateHouseRequest;
import com.futurehome.entity.House;
import com.futurehome.entity.HouseImage;
import com.futurehome.entity.User;
import com.futurehome.service.HouseService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * House Management Controller
 * Handles all house-related API endpoints
 */
@RestController
@RequestMapping("/houses")
public class HouseController {

    @Autowired
    private HouseService houseService;

    private Long extractUserId(Authentication authentication) {
        if (authentication == null) {
            throw new IllegalStateException("Authentication required");
        }
        Object principal = authentication.getPrincipal();
        if (principal instanceof User user) {
            return user.getId();
        }
        return Long.parseLong(authentication.getName());
    }

    /**
     * Create a new house listing
     */
    @PostMapping
    public ResponseEntity<Map<String, Object>> createHouse(
            @Valid @RequestBody CreateHouseRequest request,
            Authentication authentication) {
        
        try {
            Long userId = extractUserId(authentication);
            House house = houseService.createHouse(request, userId);
            
            Map<String, Object> response = new HashMap<>();
            response.put("message", "House created successfully");
            response.put("house", house);
            
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
            
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("error", "Failed to create house: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
    }

    /**
     * Update an existing house listing
     */
    @PutMapping("/{houseId}")
    public ResponseEntity<Map<String, Object>> updateHouse(
            @PathVariable Long houseId,
            @Valid @RequestBody UpdateHouseRequest request,
            Authentication authentication) {
        
        try {
            Long userId = extractUserId(authentication);
            House house = houseService.updateHouse(houseId, request, userId);
            
            Map<String, Object> response = new HashMap<>();
            response.put("message", "House updated successfully");
            response.put("house", house);
            
            return ResponseEntity.ok(response);
            
        } catch (RuntimeException e) {
            Map<String, Object> response = new HashMap<>();
            response.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
    }

    /**
     * Get house by ID
     */
    @GetMapping("/{houseId}")
    public ResponseEntity<Map<String, Object>> getHouse(@PathVariable Long houseId) {
        try {
            Optional<House> house = houseService.getHouseById(houseId);
            
            if (house.isPresent()) {
                // Increment view count
                houseService.incrementViewCount(houseId);
                
                Map<String, Object> response = new HashMap<>();
                response.put("house", house.get());
                
                // Include house images
                List<HouseImage> images = houseService.getHouseImages(houseId);
                response.put("images", images);
                
                return ResponseEntity.ok(response);
            } else {
                Map<String, Object> response = new HashMap<>();
                response.put("error", "House not found");
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
            }
            
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("error", "Failed to get house: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * Get house by UUID
     */
    @GetMapping("/uuid/{uuid}")
    public ResponseEntity<Map<String, Object>> getHouseByUuid(@PathVariable String uuid) {
        try {
            Optional<House> house = houseService.getHouseByUuid(uuid);
            
            if (house.isPresent()) {
                // Increment view count
                houseService.incrementViewCount(house.get().getId());
                
                Map<String, Object> response = new HashMap<>();
                response.put("house", house.get());
                
                // Include house images
                List<HouseImage> images = houseService.getHouseImages(house.get().getId());
                response.put("images", images);
                
                return ResponseEntity.ok(response);
            } else {
                Map<String, Object> response = new HashMap<>();
                response.put("error", "House not found");
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
            }
            
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("error", "Failed to get house: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * Get house by slug
     */
    @GetMapping("/slug/{slug}")
    public ResponseEntity<Map<String, Object>> getHouseBySlug(@PathVariable String slug) {
        try {
            Optional<House> house = houseService.getHouseBySlug(slug);
            
            if (house.isPresent()) {
                // Increment view count
                houseService.incrementViewCount(house.get().getId());
                
                Map<String, Object> response = new HashMap<>();
                response.put("house", house.get());
                
                // Include house images
                List<HouseImage> images = houseService.getHouseImages(house.get().getId());
                response.put("images", images);
                
                return ResponseEntity.ok(response);
            } else {
                Map<String, Object> response = new HashMap<>();
                response.put("error", "House not found");
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
            }
            
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("error", "Failed to get house: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * Get all available houses with pagination and sorting
     */
    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllHouses(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "createdAt") String sort,
            @RequestParam(defaultValue = "desc") String direction) {
        
        try {
            Page<House> houses = houseService.getAllAvailableHouses(page, size, sort, direction);
            
            Map<String, Object> response = new HashMap<>();
            response.put("houses", houses.getContent());
            response.put("currentPage", houses.getNumber());
            response.put("totalItems", houses.getTotalElements());
            response.put("totalPages", houses.getTotalPages());
            response.put("hasNext", houses.hasNext());
            response.put("hasPrevious", houses.hasPrevious());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("error", "Failed to get houses: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * Search houses with advanced filters
     */
    @GetMapping("/search")
    public ResponseEntity<Map<String, Object>> searchHouses(
            @RequestParam(required = false) String propertyType,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) Integer bedrooms,
            @RequestParam(required = false) BigDecimal bathrooms,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) String state,
            @RequestParam(required = false) Integer minSquareFeet,
            @RequestParam(required = false) Integer maxSquareFeet,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "createdAt") String sort,
            @RequestParam(defaultValue = "desc") String direction) {
        
        try {
            House.PropertyType propType = null;
            if (propertyType != null && !propertyType.isEmpty()) {
                try {
                    propType = House.PropertyType.valueOf(propertyType.toUpperCase());
                } catch (IllegalArgumentException e) {
                    Map<String, Object> response = new HashMap<>();
                    response.put("error", "Invalid property type: " + propertyType);
                    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
                }
            }
            
            Page<House> houses = houseService.searchHousesWithFilters(
                propType, minPrice, maxPrice, bedrooms, bathrooms,
                city, state, minSquareFeet, maxSquareFeet,
                page, size, sort, direction);
            
            Map<String, Object> response = new HashMap<>();
            response.put("houses", houses.getContent());
            response.put("currentPage", houses.getNumber());
            response.put("totalItems", houses.getTotalElements());
            response.put("totalPages", houses.getTotalPages());
            response.put("hasNext", houses.hasNext());
            response.put("hasPrevious", houses.hasPrevious());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("error", "Failed to search houses: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * Search houses by text
     */
    @GetMapping("/search/text")
    public ResponseEntity<Map<String, Object>> searchHousesByText(
            @RequestParam String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "createdAt") String sort,
            @RequestParam(defaultValue = "desc") String direction) {
        
        try {
            Page<House> houses = houseService.searchByText(q, page, size, sort, direction);
            
            Map<String, Object> response = new HashMap<>();
            response.put("houses", houses.getContent());
            response.put("currentPage", houses.getNumber());
            response.put("totalItems", houses.getTotalElements());
            response.put("totalPages", houses.getTotalPages());
            response.put("hasNext", houses.hasNext());
            response.put("hasPrevious", houses.hasPrevious());
            response.put("searchQuery", q);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("error", "Failed to search houses: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * Get user's houses
     */
    @GetMapping("/my-houses")
    public ResponseEntity<Map<String, Object>> getUserHouses(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "createdAt") String sort,
            @RequestParam(defaultValue = "desc") String direction,
            Authentication authentication) {
        
        try {
            Long userId = extractUserId(authentication);
            Page<House> houses = houseService.getUserHouses(userId, page, size, sort, direction);
            
            Map<String, Object> response = new HashMap<>();
            response.put("houses", houses.getContent());
            response.put("currentPage", houses.getNumber());
            response.put("totalItems", houses.getTotalElements());
            response.put("totalPages", houses.getTotalPages());
            response.put("hasNext", houses.hasNext());
            response.put("hasPrevious", houses.hasPrevious());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("error", "Failed to get user houses: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * Get featured houses
     */
    @GetMapping("/featured")
    public ResponseEntity<Map<String, Object>> getFeaturedHouses(
            @RequestParam(defaultValue = "10") int limit) {
        
        try {
            List<House> houses = houseService.getFeaturedHouses(limit);
            
            Map<String, Object> response = new HashMap<>();
            response.put("houses", houses);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("error", "Failed to get featured houses: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * Get recent houses
     */
    @GetMapping("/recent")
    public ResponseEntity<Map<String, Object>> getRecentHouses(
            @RequestParam(defaultValue = "10") int limit) {
        
        try {
            List<House> houses = houseService.getRecentHouses(limit);
            
            Map<String, Object> response = new HashMap<>();
            response.put("houses", houses);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("error", "Failed to get recent houses: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * Get houses with 3D models
     */
    @GetMapping("/3d")
    public ResponseEntity<Map<String, Object>> getHousesWith3D(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        try {
            Page<House> houses = houseService.getHousesWith3D(page, size);
            
            Map<String, Object> response = new HashMap<>();
            response.put("houses", houses.getContent());
            response.put("currentPage", houses.getNumber());
            response.put("totalItems", houses.getTotalElements());
            response.put("totalPages", houses.getTotalPages());
            response.put("hasNext", houses.hasNext());
            response.put("hasPrevious", houses.hasPrevious());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("error", "Failed to get 3D houses: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * Get similar houses
     */
    @GetMapping("/{houseId}/similar")
    public ResponseEntity<Map<String, Object>> getSimilarHouses(
            @PathVariable Long houseId,
            @RequestParam(defaultValue = "5") int limit) {
        
        try {
            List<House> houses = houseService.getSimilarHouses(houseId, limit);
            
            Map<String, Object> response = new HashMap<>();
            response.put("houses", houses);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("error", "Failed to get similar houses: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * Toggle featured status (Admin only)
     */
    @PutMapping("/{houseId}/featured")
    public ResponseEntity<Map<String, Object>> toggleFeatured(
            @PathVariable Long houseId,
            Authentication authentication) {
        
        try {
            Long userId = extractUserId(authentication);
            House house = houseService.toggleFeatured(houseId, userId);
            
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Featured status updated successfully");
            response.put("house", house);
            
            return ResponseEntity.ok(response);
            
        } catch (RuntimeException e) {
            Map<String, Object> response = new HashMap<>();
            response.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
        }
    }

    /**
     * Change house status
     */
    @PutMapping("/{houseId}/status")
    public ResponseEntity<Map<String, Object>> changeStatus(
            @PathVariable Long houseId,
            @RequestParam String status,
            Authentication authentication) {
        
        try {
            House.HouseStatus houseStatus;
            try {
                houseStatus = House.HouseStatus.valueOf(status.toUpperCase());
            } catch (IllegalArgumentException e) {
                Map<String, Object> response = new HashMap<>();
                response.put("error", "Invalid status: " + status);
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
            }
            
            Long userId = extractUserId(authentication);
            House house = houseService.changeStatus(houseId, houseStatus, userId);
            
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Status updated successfully");
            response.put("house", house);
            
            return ResponseEntity.ok(response);
            
        } catch (RuntimeException e) {
            Map<String, Object> response = new HashMap<>();
            response.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
    }

    /**
     * Delete house (soft delete)
     */
    @DeleteMapping("/{houseId}")
    public ResponseEntity<Map<String, Object>> deleteHouse(
            @PathVariable Long houseId,
            Authentication authentication) {
        
        try {
            Long userId = extractUserId(authentication);
            houseService.deleteHouse(houseId, userId);
            
            Map<String, Object> response = new HashMap<>();
            response.put("message", "House deleted successfully");
            
            return ResponseEntity.ok(response);
            
        } catch (RuntimeException e) {
            Map<String, Object> response = new HashMap<>();
            response.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
    }

    // House Image Management Endpoints

    /**
     * Get house images
     */
    @GetMapping("/{houseId}/images")
    public ResponseEntity<Map<String, Object>> getHouseImages(@PathVariable Long houseId) {
        try {
            List<HouseImage> images = houseService.getHouseImages(houseId);
            
            Map<String, Object> response = new HashMap<>();
            response.put("images", images);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("error", "Failed to get house images: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * Add house image
     */
    @PostMapping("/{houseId}/images")
    public ResponseEntity<Map<String, Object>> addHouseImage(
            @PathVariable Long houseId,
            @RequestParam String imageUrl,
            @RequestParam(required = false) String altText,
            @RequestParam(required = false) String imageType,
            @RequestParam(required = false) String roomType,
            Authentication authentication) {
        
        try {
            HouseImage.ImageType imgType = null;
            if (imageType != null && !imageType.isEmpty()) {
                try {
                    imgType = HouseImage.ImageType.valueOf(imageType.toUpperCase());
                } catch (IllegalArgumentException e) {
                    Map<String, Object> response = new HashMap<>();
                    response.put("error", "Invalid image type: " + imageType);
                    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
                }
            }
            
            Long userId = extractUserId(authentication);
            HouseImage houseImage = houseService.addHouseImage(houseId, imageUrl, altText, imgType, roomType, userId);
            
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Image added successfully");
            response.put("image", houseImage);
            
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
            
        } catch (RuntimeException e) {
            Map<String, Object> response = new HashMap<>();
            response.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
    }

    /**
     * Set primary image
     */
    @PutMapping("/{houseId}/images/{imageId}/primary")
    public ResponseEntity<Map<String, Object>> setPrimaryImage(
            @PathVariable Long houseId,
            @PathVariable Long imageId,
            Authentication authentication) {
        
        try {
            Long userId = extractUserId(authentication);
            HouseImage houseImage = houseService.setPrimaryImage(imageId, userId);
            
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Primary image updated successfully");
            response.put("image", houseImage);
            
            return ResponseEntity.ok(response);
            
        } catch (RuntimeException e) {
            Map<String, Object> response = new HashMap<>();
            response.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
    }

    /**
     * Delete house image
     */
    @DeleteMapping("/{houseId}/images/{imageId}")
    public ResponseEntity<Map<String, Object>> deleteHouseImage(
            @PathVariable Long houseId,
            @PathVariable Long imageId,
            Authentication authentication) {
        
        try {
            Long userId = extractUserId(authentication);
            houseService.deleteHouseImage(imageId, userId);
            
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Image deleted successfully");
            
            return ResponseEntity.ok(response);
            
        } catch (RuntimeException e) {
            Map<String, Object> response = new HashMap<>();
            response.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
    }

    // Statistics Endpoints

    /**
     * Get price statistics
     */
    @GetMapping("/statistics/prices")
    public ResponseEntity<Map<String, Object>> getPriceStatistics() {
        try {
            Map<String, Object> response = new HashMap<>();
            response.put("minPrice", houseService.getMinPrice());
            response.put("maxPrice", houseService.getMaxPrice());
            response.put("averagePrice", houseService.getAveragePrice());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("error", "Failed to get price statistics: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * Get house count by status
     */
    @GetMapping("/statistics/status")
    public ResponseEntity<Map<String, Object>> getStatusStatistics() {
        try {
            Map<String, Object> response = new HashMap<>();
            for (House.HouseStatus status : House.HouseStatus.values()) {
                response.put(status.name().toLowerCase(), houseService.countHousesByStatus(status));
            }
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("error", "Failed to get status statistics: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * Get house count by property type
     */
    @GetMapping("/statistics/property-types")
    public ResponseEntity<Map<String, Object>> getPropertyTypeStatistics() {
        try {
            Map<String, Object> response = new HashMap<>();
            for (House.PropertyType type : House.PropertyType.values()) {
                response.put(type.name().toLowerCase(), houseService.countHousesByPropertyType(type));
            }
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("error", "Failed to get property type statistics: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
}