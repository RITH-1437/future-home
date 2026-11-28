package com.futurehome.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.futurehome.dto.CustomizationRequest;
import com.futurehome.entity.Customization;
import com.futurehome.repository.CustomizationRepository;
import com.futurehome.service.CustomizationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@Transactional
public class CustomizationServiceImpl implements CustomizationService {

    @Autowired
    private CustomizationRepository customizationRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @Override
    @Transactional(readOnly = true)
    public Optional<Customization> getUserCustomization(Long houseId, Long userId) {
        return customizationRepository.findTopByHouseIdAndUserIdOrderByUpdatedAtDesc(houseId, userId);
    }

    @Override
    public Customization saveCustomization(
            Long houseId, 
            Long userId, 
            String name,
            Map<String, Object> customizationState,
            List<Map<String, Object>> changeHistory,
            Double totalCost,
            Map<String, Object> metadata) {
        
        try {
            // Check if customization already exists for this house and user
            Optional<Customization> existing = customizationRepository.findByHouseIdAndUserId(houseId, userId);
            
            Customization customization;
            if (existing.isPresent()) {
                // Update existing customization
                customization = existing.get();
                customization.setName(name);
                customization.setUpdatedAt(LocalDateTime.now());
            } else {
                // Create new customization
                customization = new Customization();
                customization.setHouseId(houseId);
                customization.setUserId(userId);
                customization.setName(name);
                customization.setCreatedAt(LocalDateTime.now());
                customization.setUpdatedAt(LocalDateTime.now());
            }
            
            // Convert objects to JSON strings
            customization.setCustomizationState(objectMapper.writeValueAsString(customizationState));
            customization.setChangeHistory(objectMapper.writeValueAsString(changeHistory));
            customization.setTotalCost(BigDecimal.valueOf(totalCost));
            customization.setMetadata(objectMapper.writeValueAsString(metadata));
            customization.setIsActive(true);
            
            return customizationRepository.save(customization);
            
        } catch (Exception e) {
            throw new RuntimeException("Failed to save customization: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Customization> updateCustomization(Long customizationId, Long userId, CustomizationRequest request) {
        try {
            Optional<Customization> optionalCustomization = customizationRepository.findById(customizationId);
            
            if (optionalCustomization.isEmpty()) {
                return Optional.empty();
            }
            
            Customization customization = optionalCustomization.get();
            
            // Check ownership
            if (!customization.getUserId().equals(userId)) {
                return Optional.empty();
            }
            
            // Update fields
            if (request.getName() != null) {
                customization.setName(request.getName());
            }
            
            if (request.getCustomizationState() != null) {
                customization.setCustomizationState(objectMapper.writeValueAsString(request.getCustomizationState()));
            }
            
            if (request.getChangeHistory() != null) {
                customization.setChangeHistory(objectMapper.writeValueAsString(request.getChangeHistory()));
            }
            
            if (request.getTotalCost() != null) {
                customization.setTotalCost(BigDecimal.valueOf(request.getTotalCost()));
            }
            
            if (request.getMetadata() != null) {
                customization.setMetadata(objectMapper.writeValueAsString(request.getMetadata()));
            }
            
            customization.setUpdatedAt(LocalDateTime.now());
            
            Customization saved = customizationRepository.save(customization);
            return Optional.of(saved);
            
        } catch (Exception e) {
            throw new RuntimeException("Failed to update customization: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean deleteCustomization(Long customizationId, Long userId) {
        try {
            Optional<Customization> optionalCustomization = customizationRepository.findById(customizationId);
            
            if (optionalCustomization.isEmpty()) {
                return false;
            }
            
            Customization customization = optionalCustomization.get();
            
            // Check ownership
            if (!customization.getUserId().equals(userId)) {
                return false;
            }
            
            customizationRepository.delete(customization);
            return true;
            
        } catch (Exception e) {
            throw new RuntimeException("Failed to delete customization: " + e.getMessage(), e);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<Customization> getUserCustomizations(Long userId) {
        return customizationRepository.findByUserIdOrderByUpdatedAtDesc(userId);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Customization> getCustomizationById(Long customizationId) {
        return customizationRepository.findById(customizationId);
    }
}