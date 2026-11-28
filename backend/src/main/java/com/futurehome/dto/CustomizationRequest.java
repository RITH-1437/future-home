package com.futurehome.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import java.util.Map;
import java.util.List;

public class CustomizationRequest {
    
    @NotBlank(message = "Name is required")
    private String name;
    
    @NotNull(message = "Customization state is required")
    @JsonProperty("customizationState")
    private Map<String, Object> customizationState;
    
    @NotNull(message = "Change history is required")
    @JsonProperty("changeHistory")
    private List<Map<String, Object>> changeHistory;
    
    @NotNull(message = "Total cost is required")
    @PositiveOrZero(message = "Total cost must be positive or zero")
    @JsonProperty("totalCost")
    private Double totalCost;
    
    private Map<String, Object> metadata;

    // Default constructor
    public CustomizationRequest() {}

    // Getters and setters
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
}