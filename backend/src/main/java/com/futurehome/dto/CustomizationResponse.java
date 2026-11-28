package com.futurehome.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.List;

public class CustomizationResponse {
    
    private Long id;
    
    @JsonProperty("houseId")
    private Long houseId;
    
    @JsonProperty("userId") 
    private Long userId;
    
    private String name;
    
    @JsonProperty("customizationState")
    private Map<String, Object> customizationState;
    
    @JsonProperty("changeHistory")
    private List<Map<String, Object>> changeHistory;
    
    @JsonProperty("totalCost")
    private Double totalCost;
    
    private Map<String, Object> metadata;
    
    @JsonProperty("createdAt")
    private LocalDateTime createdAt;
    
    @JsonProperty("updatedAt")
    private LocalDateTime updatedAt;

    // Default constructor
    public CustomizationResponse() {}

    // Getters and setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getHouseId() {
        return houseId;
    }

    public void setHouseId(Long houseId) {
        this.houseId = houseId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Map<String, Object> getCustomizationState() {
        return customizationState;
    }

    public void setCustomizationState(Map<String, Object> customizationState) {
        this.customizationState = customizationState;
    }

    public List<Map<String, Object>> getChangeHistory() {
        return changeHistory;
    }

    public void setChangeHistory(List<Map<String, Object>> changeHistory) {
        this.changeHistory = changeHistory;
    }

    public Double getTotalCost() {
        return totalCost;
    }

    public void setTotalCost(Double totalCost) {
        this.totalCost = totalCost;
    }

    public Map<String, Object> getMetadata() {
        return metadata;
    }

    public void setMetadata(Map<String, Object> metadata) {
        this.metadata = metadata;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}