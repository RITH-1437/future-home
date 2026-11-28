package com.futurehome.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.util.List;
import java.util.Map;

public class PresetRequest {
    
    @NotBlank(message = "Name is required")
    @Size(min = 1, max = 100, message = "Name must be between 1 and 100 characters")
    private String name;
    
    @Size(max = 500, message = "Description must not exceed 500 characters")
    private String description;
    
    @NotBlank(message = "Style is required")
    private String style;
    
    @NotBlank(message = "Category is required")
    private String category;
    
    @NotNull(message = "Tags are required")
    private List<String> tags;
    
    @NotNull(message = "Customizations are required")
    private Map<String, Object> customizations;
    
    private String thumbnail;
    
    @NotNull(message = "Estimated cost is required")
    @PositiveOrZero(message = "Estimated cost must be positive or zero")
    @JsonProperty("estimatedCost")
    private Double estimatedCost;
    
    @JsonProperty("isPublic")
    private Boolean isPublic = false;

    // Default constructor
    public PresetRequest() {}

    // Getters and setters
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getStyle() {
        return style;
    }

    public void setStyle(String style) {
        this.style = style;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public List<String> getTags() {
        return tags;
    }

    public void setTags(List<String> tags) {
        this.tags = tags;
    }

    public Map<String, Object> getCustomizations() {
        return customizations;
    }

    public void setCustomizations(Map<String, Object> customizations) {
        this.customizations = customizations;
    }

    public String getThumbnail() {
        return thumbnail;
    }

    public void setThumbnail(String thumbnail) {
        this.thumbnail = thumbnail;
    }

    public Double getEstimatedCost() {
        return estimatedCost;
    }

    public void setEstimatedCost(Double estimatedCost) {
        this.estimatedCost = estimatedCost;
    }

    public Boolean getIsPublic() {
        return isPublic;
    }

    public void setIsPublic(Boolean isPublic) {
        this.isPublic = isPublic;
    }
}