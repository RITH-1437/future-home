package com.futurehome.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;
import java.util.Map;

public class CostCalculationRequest {
    
    @NotNull(message = "Customizations are required")
    private Map<String, Object> customizations;
    
    @JsonProperty("houseId")
    private Long houseId;
    
    private String region = "US";

    // Default constructor
    public CostCalculationRequest() {}

    // Getters and setters
    public Map<String, Object> getCustomizations() {
        return customizations;
    }

    public void setCustomizations(Map<String, Object> customizations) {
        this.customizations = customizations;
    }

    public Long getHouseId() {
        return houseId;
    }

    public void setHouseId(Long houseId) {
        this.houseId = houseId;
    }

    public String getRegion() {
        return region;
    }

    public void setRegion(String region) {
        this.region = region;
    }
}